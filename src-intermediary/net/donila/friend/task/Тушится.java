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
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;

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
    private class_2338 куда;
    private boolean подДождь;
    private int с;
    private int искалВ = -1073741824;
    private class_2338 нашёл;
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
        if (!who.method_5809() || who.method_5799() || who.method_5771() || who.method_6113() || who.вОбмороке() || who.method_5765() || who.field_6012 < this.неИскатьДо) {
            return false;
        }
        Task дело = who.tasks().current();
        if (дело instanceof Fight || who.дерётсяСейчас() || дело instanceof Foe && !(foe = (Foe)дело).провожают() || дело instanceof Faint || дело instanceof Fallen || дело instanceof Замурован || who.враги().нацелился(who) != null || who.враги().ближний(who, 8.0) != null) {
            return false;
        }
        if (who.field_6012 - this.искалВ >= 5) {
            this.искалВ = who.field_6012;
            this.нашёл = Тушится.куда(who);
        }
        return this.нашёл != null;
    }

    static class_2338 куда(BoryaEntity who) {
        class_1937 мир = who.method_37908();
        double рост = who.method_17682();
        boolean дождь = мир.method_8419();
        class_2338 старт = who.method_24515();
        PriorityQueue<Путь> очередь = new PriorityQueue<Путь>((а, б) -> Double.compare(а.блоков(), б.блоков()));
        HashMap<class_2338, Double> лучше = new HashMap<class_2338, Double>();
        очередь.add(new Путь(старт, 0.0));
        лучше.put(старт, 0.0);
        while (!очередь.isEmpty()) {
            Путь п = (Путь)очередь.poll();
            class_2338 где = п.где();
            if (п.блоков() > лучше.getOrDefault(где, (Double)Double.MAX_VALUE)) continue;
            if (п.блоков() > 0.0 && (Terrain.wet((class_1922)мир, где) || дождь && мир.method_8520(где.method_10084()))) {
                return где;
            }
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    class_2338 рядом;
                    boolean наискось;
                    if (dx == 0 && dz == 0) continue;
                    boolean bl = наискось = dx != 0 && dz != 0;
                    if (наискось && (!Тушится.свободно(мир, где.method_10069(dx, 0, 0)) || !Тушится.свободно(мир, где.method_10069(0, 0, dz)))) continue;
                    double блоков = п.блоков() + (наискось ? НАИСКОСЬ : 1.0);
                    class_2338 class_23382 = рядом = блоков <= 8.0 ? Тушится.следующая(мир, где.method_10069(dx, 0, dz), рост) : null;
                    if (рядом == null || !(блоков < лучше.getOrDefault(рядом, (Double)Double.MAX_VALUE))) continue;
                    лучше.put(рядом, блоков);
                    очередь.add(new Путь(рядом, блоков));
                }
            }
        }
        return null;
    }

    private static boolean свободно(class_1937 мир, class_2338 клетка) {
        return Terrain.passable((class_1922)мир, клетка) && Terrain.passable((class_1922)мир, клетка.method_10084());
    }

    private static class_2338 следующая(class_1937 мир, class_2338 клетка, double рост) {
        if (Тушится.годится(мир, клетка, рост)) {
            return клетка;
        }
        if (Terrain.passable((class_1922)мир, клетка.method_10086(2)) && Тушится.годится(мир, клетка.method_10084(), рост)) {
            return клетка.method_10084();
        }
        if (!Terrain.passable((class_1922)мир, клетка)) {
            return null;
        }
        for (int вниз = 1; вниз <= 3; ++вниз) {
            class_2338 ниже = клетка.method_10087(вниз);
            if (Тушится.годится(мир, ниже, рост)) {
                return ниже;
            }
            if (Terrain.passable((class_1922)мир, ниже)) continue;
            return null;
        }
        return null;
    }

    private static boolean годится(class_1937 мир, class_2338 ноги, double рост) {
        return Terrain.wet((class_1922)мир, ноги) && Terrain.passable((class_1922)мир, ноги.method_10084()) || Terrain.standable((class_1922)мир, ноги, рост);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.с = who.field_6012;
        this.кончил = false;
        class_2338 class_23382 = this.куда = this.нашёл != null ? this.нашёл : Тушится.куда(who);
        if (this.куда == null) {
            this.кончил = true;
            return;
        }
        this.подДождь = !Terrain.wet((class_1922)who.method_37908(), this.куда);
        who.вплавь(true);
        if (!who.sendTo(this.куда)) {
            this.кончил = true;
            this.неИскатьДо = who.field_6012 + 60;
            return;
        }
        McFriend.LOGGER.info("Боря: горю — бегу {} {}", (Object)(this.подДождь ? "под дождь" : "в воду"), (Object)this.куда.method_23854());
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!who.method_5809()) {
            McFriend.LOGGER.info("Боря: потушился за {} тиков{}", (Object)(who.field_6012 - this.с), (Object)(who.method_5799() ? ", в воде" : ""));
            this.кончил = true;
            return;
        }
        if (who.field_6012 - this.с > 160) {
            McFriend.LOGGER.info("Боря: горю — к {} не добежал за {} с, бросаю", (Object)this.куда.method_23854(), (Object)8);
            this.кончил = true;
            this.неИскатьДо = who.field_6012 + 60;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || !who.method_5809();
    }

    @Override
    public void end(BoryaEntity who) {
        who.вплавь(false);
        who.stop();
        this.куда = null;
        this.нашёл = null;
    }

    private record Путь(class_2338 где, double блоков) {
    }
}

