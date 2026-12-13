/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Task;
import net.donila.friend.task.Threat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public final class Faint
implements Task {
    static final int RANK = 60;
    static final int ПОСЛЕ_УДАРА = 200;
    private long очнулсяОтУдара = -1L;
    private boolean лежит;
    private int падает = -1;
    static final int ПАДАЕТ_ДОЛЬШЕ = 60;
    private boolean убегает;
    private long прочьВ = -1L;
    private long спокойноС = -1L;
    static final double УГРОЗА_БЛИЖЕ = 12.0;
    static final int ПРОЧЬ = 14;
    static final int СПОКОЙНО = 60;
    static final double ВПЛОТНУЮ = 3.0;
    private Burrow нора;
    private boolean неСпрятаться;

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean лежит(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Faint)) return false;
        Faint обморок = (Faint)task;
        if (!обморок.лежит) return false;
        if (обморок.убегает) return false;
        return true;
    }

    @Override
    public String name() {
        return "обморок";
    }

    @Override
    public int rank() {
        return 60;
    }

    @Override
    public String doing() {
        return "лежит без сил";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.обморокСохранён()) {
            if (who.meters().value("энергия") < 3.0 && who.isAlive() && !who.isSleeping()) {
                return true;
            }
            who.обморокСохранён(false);
        }
        if (who.meters().value("энергия") > 0.0 || who.isSleeping() || !who.isAlive()) {
            return false;
        }
        if (this.очнулсяОтУдара >= 0L && who.level().getGameTime() - this.очнулсяОтУдара < 200L) {
            return false;
        }
        return who.isInWater() || who.onGround() && !who.onClimbable();
    }

    @Override
    public void begin(BoryaEntity who) {
        boolean дальше = who.обморокСохранён();
        who.обморокСохранён(false);
        this.лежит = false;
        this.убегает = false;
        this.спокойноС = -1L;
        who.stop();
        if (!дальше && !who.isInWater() && Remark.сказать(who, Lines.ПАДАЮ, this)) {
            this.падает = 0;
            McFriend.LOGGER.info("Боря: силы кончаются — «падаю»");
            return;
        }
        this.упасть(who, дальше);
    }

    private void упасть(BoryaEntity who, boolean дальше) {
        this.падает = -1;
        this.лежит = true;
        who.bubble().спит(true);
        who.setPose(Pose.SLEEPING);
        if (дальше) {
            McFriend.LOGGER.info("Боря: перезашли — лежу в обмороке дальше");
            return;
        }
        long сейчас = who.level().getGameTime();
        who.diary().write(сейчас, "обморок", "упал в обморок", "", 1, this.name(), who.isInWater() ? "кончились силы в воде" : "кончились силы");
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            мир.getServer().getPlayerList().broadcastSystemMessage((Component)Component.translatable((String)(who.isInWater() ? "mcfriend.faint.water" : "mcfriend.faint")), false);
        }
        McFriend.LOGGER.info("Боря: ОБМОРОК — силы кончились{}", (who.isInWater() ? " в воде" : ""));
    }

    @Override
    public void tick(BoryaEntity who) {
        Mob угроза;
        if (this.падает >= 0) {
            Vec3 стоит = who.getDeltaMovement();
            who.setDeltaMovement(0.0, стоит.y, 0.0);
            if (++this.падает < 60 && who.bubble().моя(this) && !who.isInWater()) {
                return;
            }
            this.упасть(who, false);
            return;
        }
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        if (this.лежит && !this.убегает && !who.нораОткрыть().isEmpty() && who.meters().value("энергия") >= 3.0) {
            Burrow.открыть(who, мир, this);
            return;
        }
        if (this.нора != null && this.нора.лёг && this.нора.шаг != Burrow.Шаг.ЛЕЖИТ) {
            this.нора.tick(who, мир);
            if (!who.hasPose(Pose.SLEEPING)) {
                who.setPose(Pose.SLEEPING);
            }
            return;
        }
        boolean вНоре = !who.нораОткрыть().isEmpty() || this.нора != null && this.нора.шаг == Burrow.Шаг.ЛЕЖИТ;
        Mob Mob = угроза = !вНоре && (who.tickCount % 10 == 0 || this.убегает) ? Faint.угроза(who) : null;
        if (this.убегает) {
            if (this.нора != null) {
                this.прятаться(who, мир, угроза);
            } else {
                this.убегать(who, мир, угроза);
            }
            return;
        }
        if (угроза != null) {
            this.убегает = true;
            this.спокойноС = -1L;
            who.setPose(Pose.STANDING);
            who.bubble().спит(false);
            who.diary().write(who.level().getGameTime(), "обморок", "встал от угрозы", "", 1, this.name(), угроза.getType().getDescription().getString());
            if ((double)угроза.distanceTo((Entity)who) >= 3.0 && !this.неСпрятаться) {
                this.нора = Burrow.найти(who, мир);
            }
            if (this.нора != null) {
                McFriend.LOGGER.info("Боря: в обмороке — рядом {}, встаю и прячусь: {}", угроза.getType().getDescription().getString(), this.нора);
                return;
            }
            McFriend.LOGGER.info("Боря: в обмороке — рядом {}, встаю и бегу", угроза.getType().getDescription().getString());
            this.прочь(who, угроза);
            return;
        }
        if (!who.hasPose(Pose.SLEEPING)) {
            who.setPose(Pose.SLEEPING);
        }
        Vec3 v = who.getDeltaMovement();
        who.setDeltaMovement(0.0, v.y, 0.0);
    }

    private void прятаться(BoryaEntity who, ServerLevel мир, Mob угроза) {
        if (угроза != null && (double)угроза.distanceTo((Entity)who) < 2.0 && !this.нора.лёг) {
            McFriend.LOGGER.info("Боря: прятался — {} настиг, бегу", угроза.getType().getDescription().getString());
            this.нора = null;
            this.прочь(who, угроза);
            return;
        }
        if (!this.нора.tick(who, мир)) {
            McFriend.LOGGER.info("Боря: спрятаться не вышло — {}", this.нора);
            this.нора = null;
            this.неСпрятаться = true;
            who.stop();
            return;
        }
        if (this.нора.лёг) {
            this.убегает = false;
            who.удирает(false);
            who.bubble().спит(true);
            who.setPose(Pose.SLEEPING);
        }
    }

    private void убегать(BoryaEntity who, ServerLevel мир, Mob угроза) {
        long сейчас = who.level().getGameTime();
        if (угроза != null) {
            this.спокойноС = -1L;
            if (сейчас - this.прочьВ >= 40L) {
                this.прочь(who, угроза);
            }
            return;
        }
        if (this.спокойноС < 0L) {
            this.спокойноС = сейчас;
        }
        if (сейчас - this.спокойноС < 60L || !who.onGround() && !who.isInWater()) {
            return;
        }
        if (!this.неСпрятаться) {
            this.нора = Burrow.найти(who, мир);
            if (this.нора != null) {
                McFriend.LOGGER.info("Боря: отбежал — прячусь: {}", this.нора);
                return;
            }
        }
        this.убегает = false;
        who.удирает(false);
        who.stop();
        who.bubble().спит(true);
        who.setPose(Pose.SLEEPING);
        McFriend.LOGGER.info("Боря: угрозы нет — снова падаю");
    }

    private void прочь(BoryaEntity who, Mob угроза) {
        Vec3 от = who.position().subtract(угроза.position());
        Vec3 куда = от.horizontalDistanceSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : от.normalize();
        BlockPos цель = BlockPos.containing((double)(who.getX() + куда.x * 14.0), (double)who.getY(), (double)(who.getZ() + куда.z * 14.0));
        who.удирает(true);
        who.WalkTo(цель);
        this.прочьВ = who.level().getGameTime();
    }

    private static Mob угроза(BoryaEntity who) {
        return who.level().getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(12.0), Threat::угроза).stream().min(Comparator.comparingDouble(arg_0 -> ((BoryaEntity)who).distanceToSqr(arg_0))).orElse(null);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return who.meters().value("энергия") >= 3.0 && who.нораОткрыть().isEmpty() || !who.isAlive();
    }

    @Override
    public void end(BoryaEntity who) {
        boolean выспался;
        Object object;
        this.падает = -1;
        this.нора = null;
        this.неСпрятаться = false;
        if (!who.нораОткрыть().isEmpty() && (object = who.level()) instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)object;
            for (BlockPos где : who.нораОткрыть()) {
                мир.destroyBlock(где, true, (Entity)who, 512);
                who.подобрать(где);
            }
            who.нораОткрыть(List.of());
        }
        // Сбрасываем бегство до раннего выхода: иначе прерванный обморок
        // оставлял who.удирает(true) навсегда (Боря всё время бежит и
        // считает обстановку опасной).
        if (this.убегает) {
            this.убегает = false;
            who.удирает(false);
        }
        if (!this.лежит) {
            return;
        }
        this.лежит = false;
        who.setPose(Pose.STANDING);
        who.bubble().спит(false);
        long сейчас = who.level().getGameTime();
        boolean bl = выспался = who.meters().value("энергия") >= 3.0;
        if (!выспался) {
            this.очнулсяОтУдара = сейчас;
            if (who.isAlive()) {
                Remark.сказать(who, Lines.УДАРИЛИ_СОННОГО, null, Set.of("в обмороке"));
            }
        }
        if (выспался) {
            Remark.сказать(who, Lines.ОЧНУЛСЯ, null);
        }
        who.diary().write(сейчас, "обморок", выспался ? "очнулся" : "очнулся от удара", "", 1, this.name(), String.format(Locale.ROOT, "энергия %.1f", who.meters().value("энергия")));
        McFriend.LOGGER.info("Боря: очнулся{} — энергия {}", (выспался ? "" : " раньше времени"), String.format(Locale.ROOT, "%.1f", who.meters().value("энергия")));
    }
}

