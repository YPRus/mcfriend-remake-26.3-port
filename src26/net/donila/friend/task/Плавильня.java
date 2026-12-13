/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.ЗапасЖелеза;
import net.donila.friend.task.Печка;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;

final class Плавильня {
    static final double ВПЛОТНУЮ = 2.0;
    static final int ДОЙТИ = 1200;
    static final int СМОТРЕТЬ = 10;
    private final BlockPos печка;
    private Шаг шаг = Шаг.ИДТИ;
    private int тиков;
    private int trip = -1;
    private long идтиНеРаньше;
    private long дойтиДо = -1L;
    private int неВышло;
    String почему = "";

    Плавильня(BlockPos печка) {
        this.печка = печка.immutable();
    }

    Шаг шаг() {
        return this.шаг;
    }

    boolean тик(BoryaEntity who, ServerLevel мир, Object чья) {
        if (this.шаг == Шаг.ГОТОВО || this.шаг == Шаг.НЕ_ВЫШЛО) {
            return true;
        }
        ЗапасЖелеза ж = who.запасЖелеза();
        AbstractFurnaceBlockEntity печь = Печка.тут(мир, this.печка);
        if (печь == null) {
            return this.кончить(who, Шаг.НЕ_ВЫШЛО, "печки нет");
        }
        if (ж.долг() > 0) {
            return this.кончить(who, Шаг.ГОТОВО, "ты забрал из печки");
        }
        if (who.отвечает()) {
            return false;
        }
        Vec3 центр = Vec3.atCenterOf((Vec3i)this.печка);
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
                return this.кончить(who, Шаг.НЕ_ВЫШЛО, "не дошёл до печки");
            }
            case 1: {
                Gaze.глазами(who, центр);
                if (++this.тиков < 6 || !(Gaze.вбокДо((Mob)who, центр) <= 15.0) && this.тиков < 30) break;
                this.шаг = Шаг.ПОЛОЖИТЬ;
                this.тиков = 0;
                break;
            }
            case 2: {
                Gaze.глазами(who, центр);
                ж.пересчитать();
                ЖелезныеВещи.Расклад р = ж.расклад(who, мир);
                int кладу = Math.min(Math.max(0, р.наЦель - р.слитков - р.вПечке), р.сырья);
                if (кладу > 0) {
                    boolean хватит;
                    if (ж.плавит() == null) {
                        if (!Печка.свободна(мир, this.печка)) {
                            return this.кончить(who, Шаг.НЕ_ВЫШЛО, "печка занята");
                        }
                        ж.начать(мир, this.печка);
                    }
                    if (!(хватит = Печка.топить(who, мир, печь, Печка.руды(печь) + кладу)) && Печка.огня(мир, печь) <= 0) {
                        if (ж.моёВПечке() <= 0) {
                            ж.кончить();
                        }
                        return this.кончить(who, Шаг.НЕ_ВЫШЛО, "топить нечем");
                    }
                    int легло = Печка.положитьРуду(who, печь, кладу);
                    ж.положилРуды(мир, легло);
                    who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                    мир.playSound(null, this.печка, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.5f, 1.3f);
                    McFriend.LOGGER.info("Боря: железо — положил в печку {} сырья {} (хотел {}), огня хватает: {}", new Object[]{this.печка.toShortString(), легло, кладу, хватит});
                }
                if (ж.плавит() == null) {
                    return this.кончить(who, Шаг.ГОТОВО, "плавить нечего");
                }
                this.шаг = Шаг.СТОЯТЬ;
                this.тиков = 0;
                break;
            }
            case 3: {
                boolean всё;
                Gaze.глазами(who, центр);
                ++this.тиков;
                if (this.тиков == 30 && !ж.сказалУПечки()) {
                    ж.сказалУПечки(true);
                    Remark.сказать(who, Lines.ПЕЧКА_ЖДЁТ, чья);
                }
                if (this.тиков % 10 != 0) {
                    return false;
                }
                if (ж.топливаЗабрали() > 0) {
                    boolean подложил;
                    int было = Печка.огня(мир, печь);
                    boolean хватит = Печка.топить(who, мир, печь, Печка.руды(печь));
                    boolean bl = подложил = Печка.огня(мир, печь) > было;
                    if (подложил) {
                        Remark.сказать(who, Lines.ПЕЧКА_ТОПЛИВО, чья);
                        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                        if (хватит) {
                            ж.топливоПодложил();
                        }
                    } else if (хватит) {
                        ж.топливоПодложил();
                    } else if (Печка.огня(мир, печь) <= 0) {
                        ж.долгЗаТопливо();
                        return this.кончить(who, Шаг.ГОТОВО, "топливо забрали, топить нечем");
                    }
                }
                int руды = Печка.руды(печь);
                int готово = Math.min(Печка.слитков(печь), ж.моёВПечке());
                if (руды > 0 && Печка.огня(мир, печь) <= 0 && !Печка.топить(who, мир, печь, руды) && Печка.огня(мир, печь) <= 0 && готово <= 0) {
                    return this.кончить(who, Шаг.НЕ_ВЫШЛО, "огонь погас, топить нечем");
                }
                ЖелезныеВещи.Расклад р = ж.расклад(who, мир);
                boolean хватает = р.первойЖдёт > 0 && готово + р.слитковПодНеё >= р.первойЖдёт;
                boolean bl = всё = руды <= 0 || ж.моёВПечке() <= готово;
                if (готово > 0 && (хватает || всё)) {
                    int взял = Печка.взятьСлитки(who, печь, готово);
                    ж.забралСлитки(мир, взял);
                    who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                    мир.playSound(null, who.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.3f, 1.2f);
                    McFriend.LOGGER.info("Боря: железо — взял из печки {} слитков, в печке моего ещё {}", взял, ж.моёВПечке());
                    return this.кончить(who, Шаг.ГОТОВО, "");
                }
                if (готово <= 0 && всё) {
                    ж.кончить();
                    return this.кончить(who, Шаг.ГОТОВО, "в печке моего нет");
                }
                if (!р.естьСейчас()) break;
                return this.кончить(who, Шаг.ГОТОВО, "");
            }
        }
        return false;
    }

    private boolean кончить(BoryaEntity who, Шаг чем, String почему) {
        this.почему = почему;
        this.шаг = чем;
        this.бросить(who);
        if (!почему.isEmpty()) {
            McFriend.LOGGER.info("Боря: железо — у печки {}: {}", this.печка.toShortString(), почему);
        }
        return true;
    }

    void бросить(BoryaEntity who) {
        Gaze.отпустить(who, Vec3.atCenterOf((Vec3i)this.печка));
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
    }

    private boolean подойти(BoryaEntity who, ServerLevel мир) {
        boolean идёт;
        double dz;
        double dx = who.getX() - ((double)this.печка.getX() + 0.5);
        if (Math.hypot(dx, dz = who.getZ() - ((double)this.печка.getZ() + 0.5)) <= 2.0 && Math.abs(who.getY() - (double)this.печка.getY()) < 2.5) {
            return true;
        }
        long сейчас = мир.getGameTime();
        boolean bl = идёт = this.trip >= 0 && who.trip() == this.trip;
        if (!идёт && сейчас >= this.идтиНеРаньше) {
            BlockPos куда = ДеревянныеВещи.гдеВстать(мир, who, this.печка);
            if (куда != null && who.WalkTo(куда)) {
                this.trip = who.trip();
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
        ПОЛОЖИТЬ,
        СТОЯТЬ,
        ГОТОВО,
        НЕ_ВЫШЛО;

    }
}

