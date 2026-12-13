/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Mob;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Gaze {
    public static final float HEAD_SLACK = 10.0f;
    static final float BODY_STEP = 9.0f;
    public static boolean ТЕЛО_У_НОГ = true;
    static final double ТА_ЖЕ_ТОЧКА = 1.0E-4;

    private Gaze() {
    }

    public static double вбокДо(Mob who, Vec3 point) {
        double dz;
        double dx = point.x - who.getX();
        if (dx * dx + (dz = point.z - who.getZ()) * dz < 1.0E-6) {
            return 0.0;
        }
        float надо = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        return Math.abs(Mth.wrapDegrees((float)(надо - who.getYHeadRot())));
    }

    public static void глазами(BoryaEntity who, Vec3 point) {
        Vec3 было = who.eyes().точка();
        if (было == null || было.distanceToSqr(point) > 1.0E-4) {
            who.eyes().смотреть(point, false);
        }
    }

    public static Vec3 вПределахЗрачков(BoryaEntity who, Vec3 point) {
        Vec3 глаза = who.getEyePosition();
        double dx = point.x - глаза.x;
        double dz = point.z - глаза.z;
        double даль = Math.hypot(dx, dz);
        if (даль < 0.001) {
            return point;
        }
        float надо = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float мимо = Mth.wrapDegrees((float)(надо - who.getYHeadRot()));
        float ход = who.eyes().ходЗрачков() * 0.9f;
        if (Math.abs(мимо) <= ход) {
            return point;
        }
        double поворот = Math.toRadians(who.getYHeadRot() + Math.copySign(ход, мимо));
        return new Vec3(глаза.x - Math.sin(поворот) * даль, point.y, глаза.z + Math.cos(поворот) * даль);
    }

    public static void глазами(BoryaEntity who, Entity кто) {
        if (who.eyes().кто() != кто) {
            who.eyes().смотреть(кто);
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static void отпустить(BoryaEntity who, Object куда) {
        boolean bl;
        if (куда == null) {
            return;
        }
        Vec3 глаза = who.eyes().точка();
        if (куда instanceof Entity) {
            Entity кто = (Entity)куда;
            if (who.eyes().кто() != кто) return;
            bl = true;
        } else {
            if (!(куда instanceof Vec3)) return;
            Vec3 точка = (Vec3)куда;
            if (глаза == null) return;
            if (!(глаза.distanceToSqr(точка) <= 1.0E-4)) return;
            bl = true;
        }
        boolean наш = bl;
        if (!наш) return;
        who.eyes().отпустить();
    }

    public static void at(Mob who, Vec3 point) {
        BoryaEntity боря;
        WalkerEntity ходок;
        if (who.hasPose(Pose.SLEEPING)) {
            return;
        }
        who.getLookControl().setLookAt(point.x, point.y, point.z);
        double dx = point.x - who.getX();
        double dz = point.z - who.getZ();
        if (dx * dx + dz * dz < 1.0E-4) {
            return;
        }
        float want = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float off = Mth.wrapDegrees((float)(want - who.yBodyRot));
        float reach = (float)who.getMaxHeadYRot() - 10.0f;
        if (Math.abs(off) <= reach) {
            return;
        }
        if (ТЕЛО_У_НОГ && who instanceof WalkerEntity && (ходок = (WalkerEntity)who).ногиВедутТело()) {
            return;
        }
        if (who instanceof BoryaEntity && (боря = (BoryaEntity)who).бежитОтЗлого()) {
            return;
        }
        float turn = Mth.clamp((float)(off - Math.copySign(reach, off)), (float)-9.0f, (float)9.0f);
        float yaw = who.yBodyRot + turn;
        who.setYBodyRot(yaw);
        who.setYRot(yaw);
    }
}

