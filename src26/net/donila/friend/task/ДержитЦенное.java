/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Цветы;
import net.donila.friend.task.Ценности;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class ДержитЦенное
implements Task {
    static final int RANK = 11;
    private static final float ВЫПАДЕТ = 0.085f;
    private Шаг шаг = Шаг.СМОТРИТ;
    private Ценности.Подарок подарок;
    private Player ты;
    private Vec3 рука;
    private ItemStack былоВЛевой = ItemStack.EMPTY;
    private boolean держит;
    private int взялВ;
    private int смотритС;
    private boolean кончил;

    @Override
    public String name() {
        return "ценное";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.шаг == Шаг.СМОТРИТ ? "смотрит, что дали" : "говорит про ценное";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() instanceof ДержитЦенное) {
            return true;
        }
        return (Цветы.свободен(who) || Follow.самСтоит(who)) && !who.bubble().говорит() && who.ценности().первый(who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.шаг = Шаг.СМОТРИТ;
        this.кончил = false;
        this.держит = false;
        this.былоВЛевой = ItemStack.EMPTY;
        this.подарок = who.ценности().первый(who);
        if (this.подарок == null) {
            this.кончил = true;
            return;
        }
        who.stop();
        this.ты = this.подарок.от();
        this.взялВ = who.tickCount;
        this.смотритС = -1;
        this.былоВЛевой = who.getOffhandItem();
        who.setItemSlot(EquipmentSlot.OFFHAND, this.подарок.вещь().copyWithCount(1));
        who.setDropChance(EquipmentSlot.OFFHAND, 0.0f);
        this.держит = true;
        who.показывать(true);
        this.рука = ДержитЦенное.гдеРука(who);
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
        if (this.кончил) {
            return;
        }
        if (this.шаг == Шаг.ГОВОРИТ) {
            if (this.ты != null) {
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
        if (who.tickCount - this.смотритС < 10) {
            return;
        }
        if (this.ты != null) {
            who.eyes().смотреть((Entity)this.ты);
        }
        Ценности ц = who.ценности();
        if (!Remark.сказать(who, Ценности.вид(this.подарок), this, Ценности.метки(this.подарок), Ценности.метки(this.подарок))) {
            ц.забыть(this.подарок);
            this.кончил = true;
            return;
        }
        ц.сказал(this.подарок, who.level().getGameTime());
        this.шаг = Шаг.ГОВОРИТ;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.шаг == Шаг.ГОВОРИТ && !who.bubble().моя(this);
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.держит) {
            this.держит = false;
            who.показывать(false);
            who.setItemSlot(EquipmentSlot.OFFHAND, this.былоВЛевой);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085f);
            this.былоВЛевой = ItemStack.EMPTY;
        }
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, this.ты);
        this.ты = null;
        this.рука = null;
        this.подарок = null;
    }

    private static enum Шаг {
        СМОТРИТ,
        ГОВОРИТ;

    }
}

