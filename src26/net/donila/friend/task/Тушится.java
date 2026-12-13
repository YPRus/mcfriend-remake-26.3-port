/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashMap;
import java.util.PriorityQueue;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Task;
import net.donila.friend.task.Замурован;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public final class Тушится
implements Task {
    static final int RANK = 57;
    static final int ШАГОВ = 8;
    static final int ВНИЗ = 3;
    static final double ЗЛОЙ_БЛИЖЕ = 8.0;
    private static final double НАИСКОСЬ = Math.sqrt(2.0);
    static final int ИСКАТЬ_КАЖДЫЕ = 5;
    static final int БЕЖАТЬ = 160;
    static final int НЕ_ИСКАТЬ = 60;
    private BlockPos куда;
    private boolean подДождь;
    private int с;
    private int искалВ = -1073741824;
    private BlockPos нашёл;
    private int неИскатьДо;
    private boolean кончил;

    @Override
    public String name() {
        return "тушится";
    }

    @Override
    public int rank() {
        return 57;
    }

    @Override
    public String doing() {
        return this.подДождь ? "горит, бежит под дождь" : "горит, бежит в воду";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Foe foe;
        if (!who.isOnFire() || who.isInWater() || who.isInLava() || who.isSleeping() || who.вОбмороке() || who.isPassenger() || who.tickCount < this.неИскатьДо) {
            return false;
        }
        Task дело = who.tasks().current();
        if (дело instanceof Fight || who.дерётсяСейчас() || дело instanceof Foe && !(foe = (Foe)дело).провожают() || дело instanceof Faint || дело instanceof Fallen || дело instanceof Замурован || who.враги().нацелился(who) != null || who.враги().ближний(who, 8.0) != null) {
            return false;
        }
        if (who.tickCount - this.искалВ >= 5) {
            this.искалВ = who.tickCount;
            this.нашёл = Тушится.куда(who);
        }
        return this.нашёл != null;
    }

    static BlockPos куда(BoryaEntity who) {
        Level мир = who.level();
        double рост = who.getBbHeight();
        boolean дождь = мир.isRaining();
        BlockPos старт = who.blockPosition();
        PriorityQueue<Путь> очередь = new PriorityQueue<Путь>((а, б) -> Double.compare(а.блоков(), б.блоков()));
        HashMap<BlockPos, Double> лучше = new HashMap<BlockPos, Double>();
        очередь.add(new Путь(старт, 0.0));
        лучше.put(старт, 0.0);
        while (!очередь.isEmpty()) {
            Путь п = (Путь)очередь.poll();
            BlockPos где = п.где();
            if (п.блоков() > лучше.getOrDefault(где, (Double)Double.MAX_VALUE)) continue;
            if (п.блоков() > 0.0 && (Terrain.wet((BlockGetter)мир, где) || дождь && мир.isRainingAt(где.above()))) {
                return где;
            }
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    BlockPos рядом;
                    boolean наискось;
                    if (dx == 0 && dz == 0) continue;
                    boolean bl = наискось = dx != 0 && dz != 0;
                    if (наискось && (!Тушится.свободно(мир, где.offset(dx, 0, 0)) || !Тушится.свободно(мир, где.offset(0, 0, dz)))) continue;
                    double блоков = п.блоков() + (наискось ? НАИСКОСЬ : 1.0);
                    BlockPos blockPos = рядом = блоков <= 8.0 ? Тушится.следующая(мир, где.offset(dx, 0, dz), рост) : null;
                    if (рядом == null || !(блоков < лучше.getOrDefault(рядом, (Double)Double.MAX_VALUE))) continue;
                    лучше.put(рядом, блоков);
                    очередь.add(new Путь(рядом, блоков));
                }
            }
        }
        return null;
    }

    private static boolean свободно(Level мир, BlockPos клетка) {
        return Terrain.passable((BlockGetter)мир, клетка) && Terrain.passable((BlockGetter)мир, клетка.above());
    }

    private static BlockPos следующая(Level мир, BlockPos клетка, double рост) {
        if (Тушится.годится(мир, клетка, рост)) {
            return клетка;
        }
        if (Terrain.passable((BlockGetter)мир, клетка.above(2)) && Тушится.годится(мир, клетка.above(), рост)) {
            return клетка.above();
        }
        if (!Terrain.passable((BlockGetter)мир, клетка)) {
            return null;
        }
        for (int вниз = 1; вниз <= 3; ++вниз) {
            BlockPos ниже = клетка.below(вниз);
            if (Тушится.годится(мир, ниже, рост)) {
                return ниже;
            }
            if (Terrain.passable((BlockGetter)мир, ниже)) continue;
            return null;
        }
        return null;
    }

    private static boolean годится(Level мир, BlockPos ноги, double рост) {
        return Terrain.wet((BlockGetter)мир, ноги) && Terrain.passable((BlockGetter)мир, ноги.above()) || Terrain.standable((BlockGetter)мир, ноги, рост);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.с = who.tickCount;
        this.кончил = false;
        BlockPos blockPos = this.куда = this.нашёл != null ? this.нашёл : Тушится.куда(who);
        if (this.куда == null) {
            this.кончил = true;
            return;
        }
        this.подДождь = !Terrain.wet((BlockGetter)who.level(), this.куда);
        who.вплавь(true);
        if (!who.WalkTo(this.куда)) {
            this.кончил = true;
            this.неИскатьДо = who.tickCount + 60;
            return;
        }
        McFriend.LOGGER.info("Боря: горю — бегу {} {}", (this.подДождь ? "под дождь" : "в воду"), this.куда.toShortString());
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!who.isOnFire()) {
            McFriend.LOGGER.info("Боря: потушился за {} тиков{}", (who.tickCount - this.с), (who.isInWater() ? ", в воде" : ""));
            this.кончил = true;
            return;
        }
        if (who.tickCount - this.с > 160) {
            McFriend.LOGGER.info("Боря: горю — к {} не добежал за {} с, бросаю", this.куда.toShortString(), 8);
            this.кончил = true;
            this.неИскатьДо = who.tickCount + 60;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || !who.isOnFire();
    }

    @Override
    public void end(BoryaEntity who) {
        who.вплавь(false);
        who.stop();
        this.куда = null;
        this.нашёл = null;
    }

    private record Путь(BlockPos где, double блоков) {
    }
}

