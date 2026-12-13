/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Инструменты;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.task.Цветы;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Получил
implements Task {
    static final int RANK = 11;
    static final int СМОТРЕТЬ = 10;
    static final int ДОВЕРНУТЬСЯ = 12;
    static final int ЖДЁТ = 60;
    private static final float ВЫПАДЕТ = 0.085f;
    private Шаг шаг = Шаг.СМОТРИТ;
    private Player ты;
    private Vec3 рука;
    private int взялВ;
    private int смотритС;
    private boolean кончил;
    private ItemStack былоВЛевой = ItemStack.EMPTY;

    static boolean можно(BoryaEntity who) {
        return Цветы.свободен(who) || Follow.самСтоит(who) || who.tasks().current() instanceof Wood || who.tasks().current() instanceof Получил;
    }

    @Override
    public String name() {
        return "получил";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.шаг == Шаг.СМОТРИТ ? "смотрит, что дали" : "говорит спасибо";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Снаряжение.Получено дали = who.снаряжение().получено();
        if (дали == null) {
            return false;
        }
        if (who.level().getGameTime() - дали.когда() > 60L) {
            who.снаряжение().забытьПолученное();
            who.ответить(дали.вид(), дали.от(), дали.метки());
            return false;
        }
        return Получил.можно(who) && !who.bubble().говорит();
    }

    @Override
    public void begin(BoryaEntity who) {
        Снаряжение.Получено дали = who.снаряжение().получено();
        this.шаг = Шаг.СМОТРИТ;
        this.кончил = дали == null;
        this.ты = null;
        this.рука = null;
        this.былоВЛевой = ItemStack.EMPTY;
        if (дали == null) {
            return;
        }
        who.stop();
        this.ты = дали.от();
        this.взялВ = who.tickCount;
        this.смотритС = -1;
        // Запоминаем, что лежало в левой руке (обычно щит): раньше показ
        // подарка затирал его безвозвратно.
        this.былоВЛевой = who.getOffhandItem().copy();
        who.setItemSlot(EquipmentSlot.OFFHAND, дали.что().copyWithCount(1));
        who.setDropChance(EquipmentSlot.OFFHAND, 0.0f);
        this.рука = Получил.гдеРука(who);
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
        if (who.tickCount - this.смотритС >= 10) {
            this.сказать(who);
        }
    }

    private void сказать(BoryaEntity who) {
        Снаряжение.Получено дали = who.снаряжение().получено();
        who.снаряжение().забытьПолученное();
        if (дали == null) {
            this.кончил = true;
            return;
        }
        if (this.ты != null) {
            who.eyes().смотреть((Entity)this.ты);
        }
        if (!Remark.сказать(who, дали.вид(), this, дали.метки())) {
            this.кончил = true;
            return;
        }
        this.шаг = Шаг.ГОВОРИТ;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.шаг == Шаг.ГОВОРИТ && !who.bubble().моя(this);
    }

    @Override
    public void end(BoryaEntity who) {
        Получил.убратьИзРуки(who);
        // Возвращаем то, что лежало в левой руке до показа подарка.
        if (!this.былоВЛевой.isEmpty()) {
            who.setItemSlot(EquipmentSlot.OFFHAND, this.былоВЛевой);
            who.setDropChance(EquipmentSlot.OFFHAND, ВЫПАДЕТ);
            this.былоВЛевой = ItemStack.EMPTY;
        }
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, this.ты);
        this.ты = null;
        this.рука = null;
    }

    public static void убратьИзРуки(BoryaEntity who) {
        ItemStack в = who.getOffhandItem();
        if (в.is(ItemTags.SWORDS) || в.is(ItemTags.AXES) || Инструменты.род(в) != null) {
            who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085f);
        }
    }

    private static enum Шаг {
        СМОТРИТ,
        ГОВОРИТ;

    }
}

