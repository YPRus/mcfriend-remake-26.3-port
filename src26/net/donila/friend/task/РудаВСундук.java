/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.ПодЗемлёй;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;

public final class РудаВСундук
implements Task {
    static final int RANK = 1;
    static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
    static final int НЕТ_СУНДУКА = 200;
    static final double ДАЛЬ = 64.0;
    static final int ДОЙТИ = 1200;
    static final int У_СУНДУКА = 10;
    static final int СУНДУКОВ = 4;
    private BlockPos решено;
    private long смотрелВ = -4611686018427387904L;
    private boolean кончил;
    private BlockPos сундук;
    private BlockPos открыт;
    private int шаг;
    private long паузаДо;
    private long с;
    private int trip = -1;
    private int послалВ = -1073741824;
    private int сундуков;
    private int положено;

    @Override
    public String name() {
        return "кладёт руду в сундук";
    }

    @Override
    public String doing() {
        return this.сундук == null ? "" : "сундук " + this.сундук.toShortString();
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Level Level;
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        if (!Кирка.умеет() || who.ordered() || who.isSleeping() || who.isInWater() || who.вОбмороке() || !((Level = who.level()) instanceof ServerLevel)) {
            return false;
        }
        ServerLevel мир = (ServerLevel)Level;
        Task сейчас = who.tasks().current();
        if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle)) {
            return false;
        }
        long t = мир.getGameTime();
        if (t - this.смотрелВ < 40L) {
            return this.решено != null;
        }
        this.смотрелВ = t;
        this.решено = null;
        if (who.дом().дом() == null || !who.запасБлоков().уСвоегоДома(who) || РудаВСундук.нести(who).isEmpty()) {
            return false;
        }
        this.решено = РудаВСундук.сундук(who, мир);
        if (this.решено == null) {
            this.смотрелВ = t + 200L;
        }
        return this.решено != null;
    }

    static Map<Item, Integer> нести(BoryaEntity who) {
        LinkedHashMap<Item, Integer> есть = new LinkedHashMap<Item, Integer>();
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            ItemStack s = мешок.getItem(i);
            if (!ПодЗемлёй.рудное(s)) continue;
            есть.merge(s.getItem(), s.getCount(), Integer::sum);
        }
        есть.replaceAll((что, n) -> n - who.подЗемлёй().твоей((Item)что));
        есть.values().removeIf(n -> n <= 0);
        ЖелезныеВещи.оставитьСебе(who, есть);
        return есть;
    }

    static BlockPos сундук(BoryaEntity who, ServerLevel мир) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > 88.0) {
            return null;
        }
        Map<Item, Integer> руда = РудаВСундук.нести(who);
        if (руда.isEmpty()) {
            return null;
        }
        int cx = Mth.floor((double)дом.x());
        int cz = Mth.floor((double)дом.z());
        BlockPos лучший = null;
        int лучшийРод = Integer.MAX_VALUE;
        double ближе = 4096.0;
        for (BlockPos p : net.donila.friend.box.Сундуки.вРядом(мир, cx, cz, 24, дом.низ() - 1, дом.верх() + 1)) {
            int род;
            Container ящик;
            double d;
            if (Box.trapped((Level)мир, p) || !BoryaBed.вДоме(дом, p)
                || (d = who.distanceToSqr(Vec3.atCenterOf((Vec3i)p))) > 4096.0
                || (ящик = Box.at((Level)мир, p)) == null
                || !РудаВСундук.местоЕсть(ящик, руда)
                || (род = РудаВСундук.род(ящик, руда)) >= лучшийРод && (род != лучшийРод || !(d < ближе))) {
                continue;
            }
            лучший = p.immutable();
            лучшийРод = род;
            ближе = d;
        }
        return лучший;
    }

    static int род(Container ящик, Map<Item, Integer> руда) {
        int род = 2;
        for (int i = 0; i < ящик.getContainerSize(); ++i) {
            ItemStack s = ящик.getItem(i);
            if (s.isEmpty()) continue;
            if (руда.containsKey(s.getItem())) {
                return 0;
            }
            if (!ПодЗемлёй.рудное(s)) continue;
            род = 1;
        }
        return род;
    }

    static boolean местоЕсть(Container ящик, Map<Item, Integer> руда) {
        for (int i = 0; i < ящик.getContainerSize(); ++i) {
            ItemStack s = ящик.getItem(i);
            if (!s.isEmpty() && (!руда.containsKey(s.getItem()) || s.getCount() >= s.getMaxStackSize())) continue;
            return true;
        }
        return false;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кончил = this.решено == null;
        this.сундук = this.решено;
        this.решено = null;
        this.шаг = 0;
        this.с = who.level().getGameTime();
        this.trip = -1;
        this.послалВ = -1073741824;
        this.сундуков = 1;
        this.положено = 0;
        if (!this.кончил) {
            McFriend.LOGGER.info("Боря: дома — несу руду в сундук {}: {}", this.сундук.toShortString(), РудаВСундук.нести(who));
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        Level Level;
        if (this.кончил || !((Level = who.level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        long сейчас = мир.getGameTime();
        if (this.сундук == null || !(мир.getBlockState(this.сундук).getBlock() instanceof ChestBlock)) {
            this.дальше(who, мир);
            return;
        }
        if (this.шаг == 0) {
            double dz;
            double dx = who.getX() - ((double)this.сундук.getX() + 0.5);
            if (Math.hypot(dx, dz = who.getZ() - ((double)this.сундук.getZ() + 0.5)) <= 1.8 && Math.abs(who.getY() - (double)this.сундук.getY()) < 2.5) {
                this.стоп(who);
                Box.open((Level)мир, this.сундук);
                this.открыт = this.сундук;
                Gaze.глазами(who, Vec3.atCenterOf((Vec3i)this.сундук));
                this.шаг = 1;
                this.паузаДо = сейчас + 10L;
                return;
            }
            if (сейчас - this.с > 1200L) {
                McFriend.LOGGER.info("Боря: дома — до сундука {} с рудой не дошёл", this.сундук.toShortString());
                this.кончил = true;
                return;
            }
            if (who.tickCount - this.послалВ >= 20) {
                this.послалВ = who.tickCount;
                if (who.WalkTo(this.сундук)) {
                    this.trip = who.trip();
                }
            }
            return;
        }
        Gaze.глазами(who, Vec3.atCenterOf((Vec3i)this.сундук));
        if (сейчас < this.паузаДо) {
            return;
        }
        if (this.шаг == 1) {
            Container ящик = Box.at((Level)мир, this.сундук);
            int n = ящик == null ? 0 : РудаВСундук.положить(who, ящик);
            this.положено += n;
            McFriend.LOGGER.info("Боря: дома — положил руду в сундук {}: {} шт.", this.сундук.toShortString(), n);
            who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            this.шаг = 2;
            this.паузаДо = сейчас + 10L;
            return;
        }
        this.закрыть(мир);
        this.дальше(who, мир);
    }

    private void дальше(BoryaEntity who, ServerLevel мир) {
        this.закрыть(мир);
        if (this.сундуков >= 4 || РудаВСундук.нести(who).isEmpty()) {
            this.кончил = true;
            return;
        }
        BlockPos другой = РудаВСундук.сундук(who, мир);
        if (другой == null || другой.equals(this.сундук)) {
            this.кончил = true;
            return;
        }
        this.сундук = другой;
        ++this.сундуков;
        this.шаг = 0;
        this.с = мир.getGameTime();
        this.послалВ = -1073741824;
    }

    static int положить(BoryaEntity who, Container ящик) {
        Map<Item, Integer> нести = РудаВСундук.нести(who);
        Container мешок = who.bag();
        int положил = 0;
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            ItemStack кладу;
            ItemStack не;
            int сколько;
            int легло;
            Integer можно;
            ItemStack s = мешок.getItem(i);
            Integer n = можно = s.isEmpty() ? null : нести.get(s.getItem());
            if (можно == null || можно <= 0 || (легло = (сколько = Math.min(можно, s.getCount())) - (не = HopperBlockEntity.addItem((Container)мешок, (Container)ящик, (ItemStack)(кладу = s.copyWithCount(сколько)), (Direction)Direction.UP)).getCount()) <= 0) continue;
            s.shrink(легло);
            мешок.setItem(i, s.isEmpty() ? ItemStack.EMPTY : s);
            нести.put(кладу.getItem(), можно - легло);
            who.кирка().отдал(кладу.getItem(), легло);
            положил += легло;
        }
        ящик.setChanged();
        мешок.setChanged();
        return положил;
    }

    private void стоп(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
    }

    private void закрыть(ServerLevel мир) {
        if (this.открыт != null) {
            Box.close((Level)мир, this.открыт);
            this.открыт = null;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        this.стоп(who);
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            this.закрыть(мир);
        }
        this.сундук = null;
        this.смотрелВ = who.level().getGameTime();
    }
}

