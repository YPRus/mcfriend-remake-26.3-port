/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Печка;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.ДеревянныеВещи;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;

/**
 * Готовит еду: нашёл сырое мясо или рыбу — идёт к свободной печке, кладёт
 * партию и топливо, ждёт и забирает готовое. Так игроку Боря не отдаёт
 * сырое (см. {@link Поесть#можноДать}), а сам ест приготовленное.
 */
public final class Готовит
implements Task {
    static final int RANK = 12;
    static final int ПАРТИЯ = 2;
    static final int ДОЙТИ = 1200;
    static final int ЖДАТЬ = 2400;
    static final int ИСКАТЬ_КАЖДЫЕ = 20;
    private static final Map<Item, Item> ЖАРКА = Map.of(
        Items.BEEF, Items.COOKED_BEEF,
        Items.PORKCHOP, Items.COOKED_PORKCHOP,
        Items.MUTTON, Items.COOKED_MUTTON,
        Items.CHICKEN, Items.COOKED_CHICKEN,
        Items.RABBIT, Items.COOKED_RABBIT,
        Items.COD, Items.COOKED_COD,
        Items.SALMON, Items.COOKED_SALMON);

    private final Посылка посылка = new Посылка();
    private BlockPos печка;
    private Шаг шаг = Шаг.ИДТИ;
    private long начал;
    private long ждёмС;
    private long искалВ = Long.MIN_VALUE;
    private int неВышло;
    private boolean кончил;

    static boolean сырое(ItemStack s) {
        return s != null && !s.isEmpty() && ЖАРКА.containsKey(s.getItem());
    }

    private static Item сырьяБольше(Container мешок) {
        HashMap<Item, Integer> счёт = new HashMap<Item, Integer>();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            ItemStack s = мешок.getItem(i);
            if (!Готовит.сырое(s)) continue;
            счёт.merge(s.getItem(), s.getCount(), Integer::sum);
        }
        return счёт.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);
    }

    private static boolean естьСырое(Container мешок) {
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            if (Готовит.сырое(мешок.getItem(i))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String name() {
        return "готовит еду";
    }

    @Override
    public String doing() {
        return switch (this.шаг) {
            case ИДТИ -> "идёт к печке";
            case КЛАДУ, ЖДУ -> "жарит еду";
        };
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel мир = (ServerLevel)Level;
        if (who.ordered() || who.погиб() || who.вОбмороке() || who.isSleeping()
            || who.isInWater() || who.отвечает()) {
            return false;
        }
        if (!Готовит.естьСырое(who.bag())) {
            return false;
        }
        long сейчас = мир.getGameTime();
        if (сейчас - this.искалВ < (long)ИСКАТЬ_КАЖДЫЕ) {
            return false;
        }
        this.искалВ = сейчас;
        if (!Печка.естьЧемТопить(who)) {
            return false;
        }
        BlockPos своя = this.печка;
        if (своя != null && Печка.свободнаЕда(мир, своя)) {
            return true;
        }
        BlockPos рядом = Печка.свободнаяРядомЕда(мир, who.blockPosition(), null);
        if (рядом == null) {
            this.печка = null;
            this.искалВ = сейчас + (long)ИСКАТЬ_КАЖДЫЕ * 9L;
            return false;
        }
        this.печка = рядом.immutable();
        return true;
    }

    @Override
    public void begin(BoryaEntity who) {
        ServerLevel мир = (ServerLevel)who.level();
        this.кончил = this.печка == null;
        this.шаг = Шаг.ИДТИ;
        this.посылка.сброс();
        this.неВышло = 0;
        this.начал = мир.getGameTime();
        this.ждёмС = 0L;
        if (!this.кончил) {
            McFriend.LOGGER.info("Боря: есть сырое — иду жарить в печку {}", this.печка.toShortString());
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        Level Level = who.level();
        if (this.кончил || !(Level instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        long сейчас = мир.getGameTime();
        AbstractFurnaceBlockEntity печь = Печка.тутЕда(мир, this.печка);
        if (печь == null) {
            McFriend.LOGGER.info("Боря: печка {} пропала — еду не жарю", this.печка.toShortString());
            this.кончил = true;
            return;
        }
        switch (this.шаг) {
            case ИДТИ: {
                if (this.подошёл(who)) {
                    if (this.посылка.идёт(who)) {
                        who.stop();
                    }
                    this.шаг = Шаг.КЛАДУ;
                    break;
                }
                if (сейчас - this.начал > (long)ДОЙТИ || this.неВышло > 4) {
                    McFriend.LOGGER.info("Боря: до печки {} не дошёл — еду не жарю", this.печка.toShortString());
                    this.кончил = true;
                    break;
                }
                Gaze.глазами(who, Vec3.atCenterOf((Vec3i)this.печка));
                BlockPos куда = ДеревянныеВещи.гдеВстать(мир, who, this.печка);
                if (куда == null || !this.посылка.к(who, куда, Vec3.atCenterOf((Vec3i)this.печка), 1.5)) {
                    ++this.неВышло;
                }
                break;
            }
            case КЛАДУ: {
                Gaze.глазами(who, Vec3.atCenterOf((Vec3i)this.печка));
                ItemStack вход = печь.getItem(0);
                if (!вход.isEmpty() && !Готовит.сырое(вход)) {
                    McFriend.LOGGER.info("Боря: печка {} занята не моей едой — не трогаю", this.печка.toShortString());
                    this.кончил = true;
                    break;
                }
                Item вид = вход.isEmpty() ? Готовит.сырьяБольше(who.bag()) : вход.getItem();
                if (вид == null) {
                    this.кончил = true;
                    break;
                }
                if (!Печка.топить(who, мир, печь, ПАРТИЯ) && Печка.огня(мир, печь) <= 0) {
                    McFriend.LOGGER.info("Боря: сырое есть, топить нечем — еду не жарю");
                    this.кончил = true;
                    break;
                }
                int легло = Готовит.положить(who, печь, вид, ПАРТИЯ);
                if (легло <= 0) {
                    this.кончил = true;
                    break;
                }
                who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                печь.setChanged();
                this.шаг = Шаг.ЖДУ;
                this.ждёмС = сейчас;
                McFriend.LOGGER.info("Боря: жарю {} × {} в печке {}", легло, вид, this.печка.toShortString());
                break;
            }
            case ЖДУ: {
                Gaze.глазами(who, Vec3.atCenterOf((Vec3i)this.печка));
                if ((сейчас - this.ждёмС) % 10L != 0L) {
                    break;
                }
                int взял = Готовит.забрать(who, печь);
                if (взял > 0) {
                    who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                    McFriend.LOGGER.info("Боря: забрал из печки {} готовой еды", взял);
                }
                ItemStack вход = печь.getItem(0);
                ItemStack выход = печь.getItem(2);
                if (!вход.isEmpty() && !Готовит.сырое(вход)) {
                    McFriend.LOGGER.info("Боря: в печке {} чужая еда — не трогаю", this.печка.toShortString());
                    this.кончил = true;
                    break;
                }
                if (вход.isEmpty() && выход.isEmpty()) {
                    this.кончил = true;
                    break;
                }
                if (!вход.isEmpty() && Печка.огня(мир, печь) <= 0
                    && !Печка.топить(who, мир, печь, вход.getCount()) && Печка.огня(мир, печь) <= 0) {
                    McFriend.LOGGER.info("Боря: в печке {} погасло, топить нечем — бросаю", this.печка.toShortString());
                    this.кончил = true;
                    break;
                }
                if (вход.isEmpty()) {
                    Item вид = Готовит.сырьяБольше(who.bag());
                    if (вид == null) {
                        this.кончил = true;
                        break;
                    }
                    if (!Печка.топить(who, мир, печь, ПАРТИЯ) && Печка.огня(мир, печь) <= 0) {
                        this.кончил = true;
                        break;
                    }
                    this.шаг = Шаг.КЛАДУ;
                    break;
                }
                if (сейчас - this.ждёмС > (long)ЖДАТЬ) {
                    McFriend.LOGGER.info("Боря: печка {} слишком долго греется — бросаю", this.печка.toShortString());
                    this.кончил = true;
                }
                break;
            }
        }
    }

    private boolean подошёл(BoryaEntity who) {
        double dx = who.getX() - ((double)this.печка.getX() + 0.5);
        double dz = who.getZ() - ((double)this.печка.getZ() + 0.5);
        return Math.hypot(dx, dz) <= 2.0 && Math.abs(who.getY() - (double)this.печка.getY()) < 2.5;
    }

    private static int положить(BoryaEntity who, AbstractFurnaceBlockEntity печь, Item вид, int сколько) {
        ItemStack вход = печь.getItem(0);
        if (!вход.isEmpty() && !(вход.getItem() == вид)) {
            return 0;
        }
        int место = вход.isEmpty() ? new ItemStack(вид).getMaxStackSize() : вход.getMaxStackSize() - вход.getCount();
        ItemStack взял = Toss.take(who.bag(), new ItemStack(вид), Math.min(сколько, место));
        if (взял.isEmpty()) {
            return 0;
        }
        if (вход.isEmpty()) {
            печь.setItem(0, взял);
        } else {
            вход.grow(взял.getCount());
        }
        return взял.getCount();
    }

    private static int забрать(BoryaEntity who, AbstractFurnaceBlockEntity печь) {
        ItemStack выход = печь.getItem(2);
        if (выход.isEmpty()) {
            return 0;
        }
        ItemStack остаток = who.stow(выход.copy());
        int взял = выход.getCount() - остаток.getCount();
        if (взял > 0) {
            выход.shrink(взял);
            if (выход.isEmpty()) {
                печь.setItem(2, ItemStack.EMPTY);
            }
        }
        return взял;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.посылка.идёт(who)) {
            who.stop();
        }
        if (this.печка != null) {
            Gaze.отпустить(who, Vec3.atCenterOf((Vec3i)this.печка));
            Level Level = who.level();
            if (Level instanceof ServerLevel) {
                this.собрать(who, (ServerLevel)Level);
            }
        }
        this.посылка.сброс();
    }

    /**
     * Если дело прервали (бой, приказ, сон), не бросаем еду в чужой печке:
     * готовое забираем, а непрожаренное сырьё возвращаем в мешок.
     */
    private void собрать(BoryaEntity who, ServerLevel мир) {
        AbstractFurnaceBlockEntity печь = Печка.тутЕда(мир, this.печка);
        if (печь == null) {
            return;
        }
        Готовит.забрать(who, печь);
        ItemStack вход = печь.getItem(0);
        if (!вход.isEmpty() && Готовит.сырое(вход)) {
            ItemStack остаток = who.stow(вход.copy());
            int взял = вход.getCount() - остаток.getCount();
            if (взял > 0) {
                вход.shrink(взял);
                if (вход.isEmpty()) {
                    печь.setItem(0, ItemStack.EMPTY);
                }
            }
        }
        печь.setChanged();
    }

    private static enum Шаг {
        ИДТИ,
        КЛАДУ,
        ЖДУ;

    }
}
