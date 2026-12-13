/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.task.УчитсяКопать;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.Container;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;

final class Мастерская {
    static final int СТУКОВ = 3;
    static final int МЕЖДУ = 7;
    static final int ПОКАЗ = 20;
    static final int ФРАЗА_ЖДЁТ = 200;
    static final double ВПЛОТНУЮ = 2.0;
    static final int ДОЙТИ = 1200;
    private final BlockPos верстак;
    private final ArrayDeque<ДеревянныеВещи.Изделие> очередь;
    final List<ДеревянныеВещи.Изделие> сделал = new ArrayList<ДеревянныеВещи.Изделие>();
    private Шаг шаг = Шаг.ИДТИ;
    private int тиков;
    private int стуков;
    private boolean показывает;
    private ItemStack былоВЛевой = ItemStack.EMPTY;
    private ItemStack сделанная = ItemStack.EMPTY;
    private int trip = -1;
    private BlockPos послан;
    private long идтиНеРаньше;
    private long дойтиДо = -1L;
    private int неВышло;
    String почему = "";
    private Object фраза;
    private int фразуЖдёт;
    private Vec3 рука;
    boolean безФразы;

    Мастерская(BlockPos верстак, List<? extends ДеревянныеВещи.Изделие> что) {
        this.верстак = верстак.immutable();
        this.очередь = new ArrayDeque<ДеревянныеВещи.Изделие>(что);
    }

    BlockPos верстак() {
        return this.верстак;
    }

    ДеревянныеВещи.Изделие сейчас() {
        return this.очередь.peek();
    }

    ItemStack мастерит() {
        ДеревянныеВещи.Изделие з = this.очередь.peek();
        return з == null ? ItemStack.EMPTY : new ItemStack((ItemLike)з.предмет());
    }

    Шаг шаг() {
        return this.шаг;
    }

    boolean тик(BoryaEntity who, ServerLevel мир, Object чья) {
        if (this.шаг == Шаг.ГОТОВО || this.шаг == Шаг.НЕ_ВЫШЛО) {
            return true;
        }
        if (!мир.getBlockState(this.верстак).is(Blocks.CRAFTING_TABLE)) {
            return this.неВышло(who, "верстака нет");
        }
        if (who.отвечает()) {
            return false;
        }
        Vec3 центр = Vec3.atCenterOf((Vec3i)this.верстак);
        switch (this.шаг.ordinal()) {
            case 0: {
                if (this.дойтиДо < 0L) {
                    this.дойтиДо = мир.getGameTime() + 1200L;
                }
                if (this.подойти(who, мир)) {
                    if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                    }
                    this.trip = -1;
                    this.шаг = Шаг.ПОВЕРНУТЬСЯ;
                    this.тиков = 0;
                    break;
                }
                if (this.неВышло < 3 && мир.getGameTime() <= this.дойтиДо) break;
                return this.неВышло(who, "не дошёл до верстака");
            }
            case 1: {
                Gaze.глазами(who, центр);
                if (++this.тиков < 6 || !(Gaze.вбокДо((Mob)who, центр) <= 15.0) && this.тиков < 30) break;
                this.шаг = Шаг.СТУЧАТЬ;
                this.тиков = 0;
                this.стуков = 0;
                break;
            }
            case 2: {
                ItemStack вещь;
                Gaze.глазами(who, центр);
                if (this.тиков % 7 == 0 && this.стуков < 3) {
                    who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                    мир.playSound(null, this.верстак, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.7f, 0.85f + who.getRandom().nextFloat() * 0.2f);
                    ++this.стуков;
                }
                ++this.тиков;
                if (this.стуков < 3 || this.тиков < 21) break;
                ДеревянныеВещи.Изделие в = this.очередь.peek();
                if (в instanceof ДеревянныеВещи.Заказ) {
                    ДеревянныеВещи.Заказ заказ = (ДеревянныеВещи.Заказ)в;
                    вещь = ДеревянныеВещи.сделать(who, мир, заказ);
                } else {
                    вещь = ЖелезныеВещи.сделать(who, мир, (ЖелезныеВещи.Доспех)в);
                }
                if (вещь.isEmpty()) {
                    return this.неВышло(who, (в.ступень() == ДеревянныеВещи.Ступень.ЖЕЛЕЗО ? "не хватило слитков, палок или досок на " : (в.ступень() == ДеревянныеВещи.Ступень.КАМЕНЬ ? "не хватило камня или палок на " : "не хватило дерева на ")) + в.имя());
                }
                who.запасЖелеза().пересчитать();
                this.показать(who, вещь);
                this.сделанная = вещь.copy();
                ItemStack остаток = who.stow(вещь);
                if (!остаток.isEmpty()) {
                    who.drop(остаток, false, net.minecraft.util.Prediction.SERVER_ONLY);
                }
                мир.playSound(null, who.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.3f, 1.5f);
                McFriend.LOGGER.info("Боря: добыча — сделал {} у верстака {}", в.имя(), this.верстак.toShortString());
                this.фраза = null;
                this.фразуЖдёт = 0;
                if (!this.безФразы && ДеревянныеВещи.тыРядом(who) != null) {
                    Object знак = new Object();
                    List<Identifier> все = List.of(Lines.ИНСТР_СДЕЛАЛ, Lines.КАМЕНЬ_СДЕЛАЛ, Lines.ЖЕЛЕЗО_СДЕЛАЛ);
                    Identifier вид = в.ступень() == ДеревянныеВещи.Ступень.ЖЕЛЕЗО ? Lines.ЖЕЛЕЗО_СДЕЛАЛ : (в.ступень() == ДеревянныеВещи.Ступень.КАМЕНЬ ? Lines.КАМЕНЬ_СДЕЛАЛ : Lines.ИНСТР_СДЕЛАЛ);
                    long t = мир.getGameTime();
                    boolean можно = все.stream().allMatch(д -> д.equals(вид) || who.said().можно((Identifier)д, t));
                    if (можно && Remark.сказать(who, вид, знак, Set.of(), Set.of(), Map.of("вещь", в.имя()))) {
                        this.фраза = знак;
                        for (Identifier д2 : все) {
                            if (д2.equals(вид)) continue;
                            who.said().было(д2, t);
                        }
                    }
                }
                this.рука = УчитсяКопать.гдеРука(who);
                this.шаг = Шаг.ПОКАЗАТЬ;
                this.тиков = 0;
                break;
            }
            case 3: {
                boolean говорит;
                who.eyes().смотреть(this.рука, false);
                ++this.тиков;
                boolean bl = говорит = this.фраза != null && who.bubble().моя(this.фраза);
                if (говорит && who.bubble().чья() != this.фраза && ++this.фразуЖдёт >= 200) {
                    McFriend.LOGGER.info("Боря: добыча — фраза про {} не дождалась очереди за {} с: не говорю", this.очередь.peek().имя(), 10);
                    this.фразуПрочь(who);
                    говорит = false;
                }
                if (this.тиков < 20 || говорит) break;
                this.фраза = null;
                this.убратьПоказ(who);
                Мастерская.вЛапуЛучшую(who, this.сделанная);
                if (this.очередь.peek() instanceof ЖелезныеВещи.Доспех) {
                    Снаряжение.надеть(who);
                }
                this.сделанная = ItemStack.EMPTY;
                this.сделал.add(this.очередь.poll());
                if (this.очередь.isEmpty()) {
                    this.отпуститьВзгляд(who);
                    this.шаг = Шаг.ГОТОВО;
                    return true;
                }
                this.шаг = Шаг.СТУЧАТЬ;
                this.тиков = 0;
                this.стуков = 0;
                break;
            }
        }
        return false;
    }

    private boolean неВышло(BoryaEntity who, String почему) {
        this.почему = почему;
        this.шаг = Шаг.НЕ_ВЫШЛО;
        this.фразуПрочь(who);
        this.убратьПоказ(who);
        this.отпуститьВзгляд(who);
        McFriend.LOGGER.info("Боря: добыча — за верстаком не вышло: {}", почему);
        return true;
    }

    private static void вЛапуЛучшую(BoryaEntity who, ItemStack сделал) {
        ItemStack вЛапе = who.getMainHandItem();
        int ячейка = МешокБори.своя(сделал);
        if (сделал.isEmpty() || вЛапе.isEmpty() || ячейка < 0 || МешокБори.своя(вЛапе) != ячейка || МешокБори.весИнструмента(сделал) <= МешокБори.весИнструмента(вЛапе)) {
            return;
        }
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            ItemStack s = мешок.getItem(i);
            if (!ItemStack.isSameItemSameComponents((ItemStack)s, (ItemStack)сделал)) continue;
            мешок.setItem(i, вЛапе);
            who.setItemInHand(InteractionHand.MAIN_HAND, s);
            who.setDropChance(EquipmentSlot.MAINHAND, 2.0f);
            McFriend.LOGGER.info("Боря: добыча — {} в лапу вместо {}", s.getHoverName().getString(), вЛапе.getHoverName().getString());
            return;
        }
    }

    private void показать(BoryaEntity who, ItemStack вещь) {
        if (!this.показывает) {
            this.былоВЛевой = who.getOffhandItem().copy();
        }
        who.setItemSlot(EquipmentSlot.OFFHAND, вещь.copyWithCount(1));
        who.setDropChance(EquipmentSlot.OFFHAND, 0.0f);
        who.показывать(true);
        this.показывает = true;
    }

    void убратьПоказ(BoryaEntity who) {
        if (!this.показывает) {
            return;
        }
        this.показывает = false;
        who.показывать(false);
        who.setItemSlot(EquipmentSlot.OFFHAND, this.былоВЛевой);
        who.setDropChance(EquipmentSlot.OFFHAND, 0.085f);
        this.былоВЛевой = ItemStack.EMPTY;
    }

    private void фразуПрочь(BoryaEntity who) {
        if (this.фраза != null && who.bubble().моя(this.фраза) && who.bubble().чья() != this.фраза) {
            who.bubble().оборвать(this.фраза);
        }
        this.фраза = null;
    }

    private void отпуститьВзгляд(BoryaEntity who) {
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, Vec3.atCenterOf((Vec3i)this.верстак));
        this.рука = null;
    }

    void бросить(BoryaEntity who) {
        this.фразуПрочь(who);
        this.убратьПоказ(who);
        this.отпуститьВзгляд(who);
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
    }

    private boolean подойти(BoryaEntity who, ServerLevel мир) {
        boolean идёт;
        double dz;
        double dx = who.getX() - ((double)this.верстак.getX() + 0.5);
        if (Math.hypot(dx, dz = who.getZ() - ((double)this.верстак.getZ() + 0.5)) <= 2.0 && Math.abs(who.getY() - (double)this.верстак.getY()) < 2.5) {
            return true;
        }
        long сейчас = мир.getGameTime();
        boolean bl = идёт = this.trip >= 0 && who.trip() == this.trip;
        if (!идёт && сейчас >= this.идтиНеРаньше) {
            BlockPos куда = ДеревянныеВещи.гдеВстать(мир, who, this.верстак);
            if (куда != null && who.WalkTo(куда)) {
                this.trip = who.trip();
                this.послан = куда;
            } else {
                ++this.неВышло;
            }
            this.идтиНеРаньше = сейчас + 20L;
        }
        return false;
    }

    static enum Шаг {
        ИДТИ,
        ПОВЕРНУТЬСЯ,
        СТУЧАТЬ,
        ПОКАЗАТЬ,
        ГОТОВО,
        НЕ_ВЫШЛО;

    }
}

