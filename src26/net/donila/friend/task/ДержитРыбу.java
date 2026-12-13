/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.Рыба;
import net.donila.friend.task.Цветы;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class ДержитРыбу
implements Task {
    static final int RANK = 11;
    static final int СМОТРЕТЬ = 60;
    static final int ГЛЯДЕТЬ = 40;
    static final int ДОВЕРНУТЬСЯ = 12;
    static final int ДОЛЬШЕ = 200;
    static final int ТЫ_КАЖДЫЕ = 10;
    static final int НЕ_ВОЗВРАЩАТЬСЯ = 40;
    static final float ПРИЩУР_СЕКУНД = 12.0f;
    private static final float ВЫПАДЕТ = 0.085f;
    private Шаг шаг = Шаг.СМОТРИТ;
    private ItemEntity рыба;
    private Player ты;
    private Vec3 рука;
    private Vec3 тыБыл;
    private int с;
    private final Посылка посылка = new Посылка();
    private int взялВ;
    private int смотритС;
    private int глядитС;
    private int неИдтиДо;
    private boolean кончил;

    @Override
    public String name() {
        return "рыба";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "идёт к рыбе";
            case 1 -> "смотрит на рыбу";
            case 2 -> "держит рыбу, глядит на тебя";
            case 3 -> "«я в деле»";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        long сейчас = who.level().getGameTime();
        if (who.рыба().естьПодарок(сейчас)) {
            return Цветы.свободен(who) && !who.bubble().говорит();
        }
        return who.tickCount >= this.неИдтиДо && who.рыба().ждёт(сейчас) && Follow.стоитСТобой(who) && ДержитРыбу.лежит(who) != null;
    }

    private static ItemEntity лежит(BoryaEntity who) {
        ItemEntity e = who.брошеноМне(Рыба::рыба);
        return e != null && Рыба.рыба(e.getItem()) && !who.цветокМусор(e) && Pickup.лежит(e) && !Pickup.достаёт(who, e) && (double)e.distanceTo((Entity)who) <= 8.0 ? e : null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.с = who.tickCount;
        this.кончил = false;
        this.ты = null;
        this.рука = null;
        this.тыБыл = null;
        if (who.рыба().естьПодарок(who.level().getGameTime())) {
            this.смотреть(who);
            return;
        }
        this.шаг = Шаг.ИДЁТ;
        this.рыба = ДержитРыбу.лежит(who);
        this.посылка.сброс();
    }

    @Override
    public void tick(BoryaEntity who) {
        switch (this.шаг.ordinal()) {
            case 0: {
                this.идёт(who);
                break;
            }
            case 1: {
                this.смотрит(who);
                break;
            }
            case 2: {
                this.глядит(who);
                break;
            }
            case 3: {
                if (this.ты == null) break;
                Gaze.глазами(who, (Entity)this.ты);
            }
        }
    }

    private void идёт(BoryaEntity who) {
        if (who.рыба().естьПодарок(who.level().getGameTime())) {
            this.смотреть(who);
            return;
        }
        if (this.рыба == null || !this.рыба.isAlive()) {
            return;
        }
        if (this.тыПошёл(who)) {
            this.неИдтиДо = who.tickCount + 40;
            this.кончил = true;
            return;
        }
        Gaze.глазами(who, (Entity)this.рыба);
        if (Pickup.достаёт(who, this.рыба)) {
            who.stop();
            return;
        }
        this.посылка.к(who, this.рыба.blockPosition(), this.рыба.position(), 1.5);
    }

    private boolean тыПошёл(BoryaEntity who) {
        Player бросил;
        block3: {
            block2: {
                Entity entity = this.рыба.getOwner();
                if (!(entity instanceof Player)) break block2;
                бросил = (Player)entity;
                if ((who.tickCount - this.с) % 10 == 0) break block3;
            }
            return false;
        }
        Vec3 где = бросил.position();
        boolean пошёл = this.тыБыл != null && где.distanceTo(this.тыБыл) > 0.5;
        this.тыБыл = где;
        return пошёл;
    }

    private void смотреть(BoryaEntity who) {
        who.stop();
        Рыба.Подарок подарок = who.рыба().подарок();
        this.шаг = Шаг.СМОТРИТ;
        this.ты = подарок.от();
        this.взялВ = who.tickCount;
        this.смотритС = -1;
        who.setItemSlot(EquipmentSlot.OFFHAND, подарок.что().copyWithCount(1));
        who.setDropChance(EquipmentSlot.OFFHAND, 0.0f);
        who.рыба().забыть();
        this.рука = ДержитРыбу.гдеРука(who);
        who.eyes().смотреть(this.рука, false);
        who.eyes().выходка(3, 12.0f);
        McFriend.LOGGER.info("Боря: держу рыбу, смотрю на неё");
    }

    private static Vec3 гдеРука(BoryaEntity who) {
        float угол = who.yBodyRot * ((float)Math.PI / 180);
        double вперёд = 0.55;
        double влево = 0.3;
        return new Vec3(who.getX() - (double)Mth.sin((float)угол) * вперёд + (double)Mth.cos((float)угол) * влево, who.getY() + (double)who.getBbHeight() * 0.58, who.getZ() + (double)Mth.cos((float)угол) * вперёд + (double)Mth.sin((float)угол) * влево);
    }

    private void смотрит(BoryaEntity who) {
        if (this.смотритС < 0) {
            if (!who.eyes().наЦели() && who.tickCount - this.взялВ < 12) {
                return;
            }
            this.смотритС = who.tickCount;
        }
        if (who.tickCount - this.смотритС < 60) {
            return;
        }
        Gaze.отпустить(who, this.рука);
        if (this.ты == null || !this.ты.isAlive() || this.ты.level() != who.level()) {
            this.сказать(who);
            return;
        }
        this.шаг = Шаг.ГЛЯДИТ;
        this.глядитС = who.tickCount;
        who.eyes().смотреть((Entity)this.ты);
    }

    private void глядит(BoryaEntity who) {
        Gaze.глазами(who, (Entity)this.ты);
        if (who.tickCount - this.глядитС >= 40) {
            this.сказать(who);
        }
    }

    private void сказать(BoryaEntity who) {
        if (!Remark.сказать(who, Lines.РЫБА_В_ДЕЛЕ, this)) {
            McFriend.LOGGER.info("Боря: рыба, «я в деле» сказать не вышло");
            this.кончил = true;
            return;
        }
        McFriend.LOGGER.info("Боря: рыба — «я в деле»");
        this.шаг = Шаг.ГОВОРИТ;
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.кончил) {
            return true;
        }
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (!(who.рыба().естьПодарок(who.level().getGameTime()) || this.рыба != null && this.рыба.isAlive() && who.tickCount - this.с <= 200 && !((double)this.рыба.distanceTo((Entity)who) > 12.0))) {
                    yield true;
                }
                yield false;
            }
            case 1, 2 -> false;
            case 3 -> !who.bubble().моя(this);
        };
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.шаг == Шаг.ИДЁТ) {
            who.stop();
            Gaze.отпустить(who, this.рыба);
        }
        who.рыба().забыть();
        if (this.шаг != Шаг.ИДЁТ) {
            who.eyes().погасить(3);
        }
        ДержитРыбу.убратьИзРуки(who);
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, this.ты);
        this.рыба = null;
        this.ты = null;
        this.рука = null;
    }

    public static void убратьИзРуки(BoryaEntity who) {
        ItemStack в = who.getOffhandItem();
        if (!в.isEmpty() && Рыба.рыба(в)) {
            who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085f);
        }
    }

    private static enum Шаг {
        ИДЁТ,
        СМОТРИТ,
        ГЛЯДИТ,
        ГОВОРИТ;

    }
}

