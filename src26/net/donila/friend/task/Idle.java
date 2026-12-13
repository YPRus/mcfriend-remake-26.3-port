/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Shelter;
import net.donila.friend.task.Spots;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

final class Idle {
    private final boolean голова;
    private static final double LOOK_DISTANCE = 8.0;
    private static final float TURN_MOST = 135.0f;
    private static final float PITCH_MOST = 35.0f;
    private static final float PITCH_STEP = 4.0f;
    private static final double STEP_SPEED = 0.8;
    private static final double STEP_DONE = 0.25;
    private static final double STEP_SLOW_FROM = 0.8;
    private static final double STEP_SLOWEST = 0.4;
    private static final int STEP_LIMIT = 40;
    private static final int AFTER_STEP_MIN = 8;
    private static final int AFTER_STEP_MAX = 20;
    private int nextTurn;
    private boolean looking;
    private float yaw;
    private float pitch;
    private float shownPitch;
    private BlockPos step;
    private int stepTicks;
    private Spots.Columns columns;

    Idle() {
        this(true);
    }

    Idle(boolean голова) {
        this.голова = голова;
    }

    void reset(BoryaEntity who, Spots.Columns columns) {
        this.columns = columns;
        this.looking = false;
        this.step = null;
        this.nextTurn = this.interval(who);
    }

    boolean stepping() {
        return this.step != null;
    }

    void halt() {
        this.step = null;
        this.looking = false;
    }

    void tick(BoryaEntity who, boolean mayStep) {
        if (who.eyes().оглядывается()) {
            this.step = null;
            this.looking = false;
            return;
        }
        if (this.step != null) {
            this.shuffle(who);
            return;
        }
        if (--this.nextTurn <= 0) {
            this.nextTurn = this.interval(who);
            if (mayStep && who.getRandom().nextDouble() < Settings.get().idleStepAsideChance()) {
                ServerLevel мир;
                Level Level;
                BlockPos spot = Spots.aside((BlockGetter)who.level(), this.columns, (Entity)who);
                if (!(spot == null || !who.погода().вСухомУДождя() || (Level = who.level()) instanceof ServerLevel && Shelter.сухо(мир = (ServerLevel)Level, spot))) {
                    spot = null;
                }
                if (spot != null) {
                    this.step = spot;
                    this.stepTicks = 0;
                    this.shuffle(who);
                    return;
                }
            }
            this.turn(who);
        }
        if (!this.looking || !this.голова) {
            return;
        }
        this.shownPitch += Mth.clamp((float)(this.pitch - this.shownPitch), (float)-4.0f, (float)4.0f);
        Vec3 eye = who.getEyePosition();
        Gaze.at((Mob)who, eye.add(Vec3.directionFromRotation((float)this.shownPitch, (float)this.yaw).scale(8.0)));
    }

    private void turn(BoryaEntity who) {
        this.yaw = who.yBodyRot + (who.getRandom().nextFloat() * 2.0f - 1.0f) * 135.0f;
        this.pitch = (who.getRandom().nextFloat() - who.getRandom().nextFloat()) * 35.0f;
        if (!this.looking) {
            this.shownPitch = who.getXRot();
            this.looking = true;
        }
    }

    private void shuffle(BoryaEntity who) {
        double dz;
        Vec3 centre = Vec3.atBottomCenterOf((Vec3i)this.step);
        double dx = centre.x - who.getX();
        double gap = Math.sqrt(dx * dx + (dz = centre.z - who.getZ()) * dz);
        if (gap <= 0.25 || ++this.stepTicks > 40) {
            this.step = null;
            this.looking = false;
            this.nextTurn = 8 + who.getRandom().nextInt(13);
            return;
        }
        double speed = 0.8 * Mth.clamp((double)(gap / 0.8), (double)0.4, (double)1.0);
        who.getMoveControl().setWantedPosition(centre.x, centre.y, centre.z, speed);
        if (this.голова) {
            who.getLookControl().setLookAt(centre.x, who.getEyeY(), centre.z);
        }
    }

    private int interval(BoryaEntity who) {
        Settings settings = Settings.get();
        int least = settings.idleLookAroundMinTicks();
        int most = settings.idleLookAroundMaxTicks();
        return least + who.getRandom().nextInt(most - least + 1);
    }
}

