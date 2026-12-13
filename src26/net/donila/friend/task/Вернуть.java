/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Получил;
import net.donila.friend.task.Снаряжение;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Вернуть
implements Task {
    static final int RANK = 11;
    static final int ЖДЁТ = 60;
    private Шаг шаг = Шаг.СМОТРИТ;
    private Player ты;
    private Vec3 рука;
    private ItemStack былоВЛевой = ItemStack.EMPTY;
    private int взялВ;
    private int смотритС;
    private boolean кинул;
    private boolean кончил;

    static boolean можно(BoryaEntity who) {
        return Получил.можно(who) || who.tasks().current() instanceof Вернуть;
    }

    @Override
    public String name() {
        return "отдаёт обратно";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.шаг == Шаг.СМОТРИТ ? "смотрит, что дали" : (this.кинул ? "отдал" : "говорит, что не умеет");
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Снаряжение.Обратно о = who.снаряжение().обратно();
        if (о == null) {
            return false;
        }
        if (who.level().getGameTime() - о.когда() > 60L) {
            who.снаряжение().вернутьПоСтарому(who);
            return false;
        }
        return Вернуть.можно(who) && !who.bubble().говорит();
    }

    @Override
    public void begin(BoryaEntity who) {
        Снаряжение.Обратно о = who.снаряжение().обратно();
        this.шаг = Шаг.СМОТРИТ;
        this.кончил = о == null;
        this.кинул = false;
        this.ты = null;
        this.рука = null;
        this.былоВЛевой = ItemStack.EMPTY;
        if (о == null) {
            return;
        }
        who.stop();
        this.ты = о.от();
        this.взялВ = who.tickCount;
        this.смотритС = -1;
        this.былоВЛевой = who.getOffhandItem();
        who.setItemSlot(EquipmentSlot.OFFHAND, о.что().copyWithCount(1));
        who.setDropChance(EquipmentSlot.OFFHAND, 0.0f);
        who.показывать(true);
        this.рука = Вернуть.гдеРука(who);
        who.eyes().смотреть(this.рука, false);
    }

    private static Vec3 гдеРука(BoryaEntity who) {
        float угол = who.yBodyRot * ((float)Math.PI / 180);
        double вперёд = 0.55;
        double влево = 0.3;
        return new Vec3(who.getX() - (double)Mth.sin((float)угол) * вперёд + (double)Mth.cos((float)угол) * влево, who.getY() + (double)who.getBbHeight() * 0.58, who.getZ() + (double)Mth.cos((float)угол) * вперёд + (double)Mth.sin((float)угол) * влево);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.шаг == Шаг.ГОВОРИТ) {
            if (!this.кинул && (who.bubble().чья() == this && Вернуть.кусокСДержи(who) || !who.bubble().моя(this))) {
                this.кинуть(who);
            }
            if (this.кинул && this.ты != null) {
                Gaze.глазами(who, (Entity)this.ты);
            }
            return;
        }
        if (this.смотритС < 0) {
            if (!who.eyes().наЦели() && who.tickCount - this.взялВ < 12) {
                return;
            }
            this.смотритС = who.tickCount;
        }
        if (who.tickCount - this.смотритС >= 10) {
            this.сказать(who);
        }
    }

    private static boolean кусокСДержи(BoryaEntity who) {
        String текст = who.bubble().текст();
        return текст != null && текст.toLowerCase(Locale.ROOT).contains("держи");
    }

    private void сказать(BoryaEntity who) {
        Снаряжение.Обратно о = who.снаряжение().обратно();
        if (о == null) {
            this.кончил = true;
            return;
        }
        who.смотретьПокаГоворит(this.рука, this);
        if (!Remark.сказать(who, Снаряжение.неУмею(о.что()), this, о.метки())) {
            this.кинуть(who);
            this.кончил = true;
            return;
        }
        this.шаг = Шаг.ГОВОРИТ;
    }

    private void кинуть(BoryaEntity who) {
        this.кинул = true;
        this.убратьИзРуки(who);
        who.swing(InteractionHand.OFF_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        who.снаряжение().вернутьСейчас(who);
    }

    private void убратьИзРуки(BoryaEntity who) {
        who.показывать(false);
        who.setItemSlot(EquipmentSlot.OFFHAND, this.былоВЛевой);
        who.setDropChance(EquipmentSlot.OFFHAND, 0.085f);
        this.былоВЛевой = ItemStack.EMPTY;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.шаг == Шаг.ГОВОРИТ && this.кинул && !who.bubble().моя(this);
    }

    @Override
    public void end(BoryaEntity who) {
        if (!this.кинул && who.снаряжение().обратно() != null) {
            this.кинуть(who);
        }
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, this.ты);
        this.ты = null;
        this.рука = null;
    }

    private static enum Шаг {
        СМОТРИТ,
        ГОВОРИТ;

    }
}

