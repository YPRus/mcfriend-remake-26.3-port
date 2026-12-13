/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.Цветы;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Цветок
implements Task {
    static final int RANK = 11;
    static final int СМОТРЕТЬ = 10;
    static final int ДОВЕРНУТЬСЯ = 12;
    static final int ДОЛЬШЕ = 200;
    static final int ТЫ_КАЖДЫЕ = 10;
    static final int НЕ_ВОЗВРАЩАТЬСЯ = 40;
    private static final float ВЫПАДЕТ = 0.085f;
    private Шаг шаг = Шаг.СМОТРИТ;
    private ItemEntity цветок;
    private Player ты;
    private Vec3 рука;
    private Vec3 тыБыл;
    private int с;
    private final Посылка посылка = new Посылка();
    private int взялВ;
    private int смотритС;
    private int неИдтиДо;
    private boolean кончил;
    private ItemStack былоВЛевой = ItemStack.EMPTY;
    private boolean помнюРуку;

    @Override
    public String name() {
        return "цветок";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "идёт к цветку";
            case 1 -> "смотрит на цветок";
            case 2 -> "говорит про цветок";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.цветы().ждёт(who.level().getGameTime())) {
            return Цветы.свободен(who) && !who.bubble().говорит();
        }
        return who.tickCount >= this.неИдтиДо && Follow.стоитСТобой(who) && Цветок.лежит(who) != null;
    }

    private static ItemEntity лежит(BoryaEntity who) {
        ItemEntity e = who.брошеноМне(s -> Цветы.вид(s) != null);
        return e != null && Цветы.вид(e.getItem()) != null && !who.цветокМусор(e) && Pickup.лежит(e) && !Pickup.достаёт(who, e) && (double)e.distanceTo((Entity)who) <= 8.0 ? e : null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.с = who.tickCount;
        this.кончил = false;
        this.ты = null;
        this.рука = null;
        this.тыБыл = null;
        if (who.цветы().ждёт(who.level().getGameTime())) {
            this.смотреть(who);
            return;
        }
        this.шаг = Шаг.ИДЁТ;
        this.цветок = Цветок.лежит(who);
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
                if (this.ты == null) break;
                Gaze.глазами(who, (Entity)this.ты);
            }
        }
    }

    private void идёт(BoryaEntity who) {
        if (who.цветы().ждёт(who.level().getGameTime())) {
            this.смотреть(who);
            return;
        }
        if (this.цветок == null || !this.цветок.isAlive()) {
            return;
        }
        if (this.тыПошёл(who)) {
            this.неИдтиДо = who.tickCount + 40;
            this.кончил = true;
            return;
        }
        Gaze.глазами(who, (Entity)this.цветок);
        if (Pickup.достаёт(who, this.цветок)) {
            who.stop();
            return;
        }
        this.посылка.к(who, this.цветок.blockPosition(), this.цветок.position(), 1.5);
    }

    private boolean тыПошёл(BoryaEntity who) {
        Player бросил;
        block3: {
            block2: {
                Entity entity = this.цветок.getOwner();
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
        Цветы.Подарок первый = who.цветы().первый();
        this.шаг = Шаг.СМОТРИТ;
        this.ты = первый.от();
        this.взялВ = who.tickCount;
        this.смотритС = -1;
        this.вРуку(who, первый.что());
        this.рука = Цветок.гдеРука(who);
        who.eyes().смотреть(this.рука, false);
    }

    private void вРуку(BoryaEntity who, ItemStack что) {
        // Запоминаем прежнюю левую руку один раз: щит не должен пропадать.
        if (!this.помнюРуку) {
            this.былоВЛевой = who.getOffhandItem().copy();
            this.помнюРуку = true;
        }
        who.setItemSlot(EquipmentSlot.OFFHAND, что.copyWithCount(1));
        who.setDropChance(EquipmentSlot.OFFHAND, 0.0f);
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
        if (who.tickCount - this.смотритС >= 10) {
            this.сказать(who);
        }
    }

    private void сказать(BoryaEntity who) {
        Цветы цветы = who.цветы();
        if (!цветы.ждёт(who.level().getGameTime())) {
            this.кончил = true;
            return;
        }
        Identifier запасное = цветы.первый().вид();
        Цветы.Выбор выбор = цветы.выбрать(who);
        if (выбор == null) {
            this.лицо(who, запасное);
            return;
        }
        this.вРуку(who, выбор.вРуке());
        if (this.ты != null) {
            who.eyes().смотреть((Entity)this.ты);
        }
        if (!Remark.сказать(who, выбор.вид(), this, выбор.есть())) {
            McFriend.LOGGER.info("Боря: цветок, сказать не вышло: {}", выбор.вид().getPath());
            this.лицо(who, запасное);
            return;
        }
        цветы.сказал(who, выбор);
        this.шаг = Шаг.ГОВОРИТ;
    }

    private void лицо(BoryaEntity who, Identifier вид) {
        who.цветы().забыть();
        who.eyes().выходка(Цветы.лицо(вид), 1.5f);
        this.кончил = true;
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.кончил) {
            return true;
        }
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (!(who.цветы().ждёт(who.level().getGameTime()) || this.цветок != null && this.цветок.isAlive() && who.tickCount - this.с <= 200 && !((double)this.цветок.distanceTo((Entity)who) > 12.0))) {
                    yield true;
                }
                yield false;
            }
            case 1 -> false;
            case 2 -> !who.bubble().моя(this);
        };
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.шаг == Шаг.ИДЁТ) {
            who.stop();
            Gaze.отпустить(who, this.цветок);
        }
        who.цветы().забыть();
        Цветок.убратьИзРуки(who);
        if (this.помнюРуку) {
            who.setItemSlot(EquipmentSlot.OFFHAND, this.былоВЛевой);
            who.setDropChance(EquipmentSlot.OFFHAND, ВЫПАДЕТ);
            this.былоВЛевой = ItemStack.EMPTY;
            this.помнюРуку = false;
        }
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, this.ты);
        this.цветок = null;
        this.ты = null;
        this.рука = null;
    }

    public static void убратьИзРуки(BoryaEntity who) {
        if (who.getOffhandItem().getItem() instanceof net.minecraft.world.item.BlockItem && ((net.minecraft.world.item.BlockItem)who.getOffhandItem().getItem()).getBlock().defaultBlockState().is(net.minecraft.tags.BlockTags.FLOWERS)) {
            who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085f);
        }
    }

    private static enum Шаг {
        ИДЁТ,
        СМОТРИТ,
        ГОВОРИТ;

    }
}

