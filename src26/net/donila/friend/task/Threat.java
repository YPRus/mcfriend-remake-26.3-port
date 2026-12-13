/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Optional;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public final class Threat {
    private static final double ТАРАН = 2.0;

    private Threat() {
    }

    public static boolean угроза(Entity кто) {
        Optional куда;
        NeutralMob нейтральный;
        Mob моб;
        if (!(кто instanceof Mob) || !(моб = (Mob)кто).isAlive()) {
            return false;
        }
        if (Threat.наНас((Entity)Threat.цель(моб))) {
            return true;
        }
        if (моб instanceof NeutralMob && (нейтральный = (NeutralMob)моб).isAngry()) {
            ServerLevel мир;
            Level Level;
            if (моб.level().getDifficulty() == net.minecraft.world.Difficulty.HARD && (Level = моб.level()) instanceof ServerLevel && ((ServerLevel)Level).getGameRules().get((net.minecraft.world.level.gamerules.GameRule<Boolean>)net.minecraft.world.level.gamerules.GameRules.UNIVERSAL_ANGER).booleanValue()) {
                return true;
            }
            net.minecraft.world.entity.EntityReference наСсылка = нейтральный.getPersistentAngerTarget(); UUID на = наСсылка == null ? null : наСсылка.getUUID();
            if (на != null && (Level = моб.level()) instanceof ServerLevel && Threat.наНас((мир = (ServerLevel)Level).getEntity(на))) {
                return true;
            }
        }
        return (куда = Threat.память(моб.getBrain(), MemoryModuleType.RAM_TARGET)).isPresent() && !моб.level().getEntities((Entity)моб, new AABB((Vec3)куда.get(), (Vec3)куда.get()).inflate(2.0), Threat::наНас).isEmpty();
    }

    public static boolean занят(Mob кто) {
        return Threat.цель(кто) != null || Threat.память(кто.getBrain(), MemoryModuleType.RAM_TARGET).isPresent();
    }

    public static LivingEntity наКого(Mob кто) {
        return Threat.цель(кто);
    }

    private static LivingEntity цель(Mob кто) {
        LivingEntity цель = кто.getTarget();
        if (цель != null && цель.isAlive()) {
            return цель;
        }
        return Threat.память(кто.getBrain(), MemoryModuleType.ATTACK_TARGET).filter(LivingEntity::isAlive).orElse(null);
    }

    private static <U> Optional<U> память(Brain<?> мозг, MemoryModuleType<U> какая) {
        return мозг.hasMemoryValue(какая) ? мозг.getMemory(какая) : Optional.empty();
    }

    private static boolean наНас(Entity кто) {
        return кто instanceof Player || кто instanceof BoryaEntity;
    }
}

