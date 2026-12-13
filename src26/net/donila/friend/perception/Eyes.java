/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.perception;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.FriendEntity;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

public final class Eyes {
    private static final int RADIUS = 6;
    private static final double FIELD_OF_VIEW = 0.5;
    private static final int MIN_LIGHT = 5;

    private Eyes() {
    }

    public static boolean isOre(BlockState state) {
        return state.getBlock().builtInRegistryHolder().is(ConventionalBlockTags.ORES);
    }

    public static Vec3 gaze(FriendEntity friend) {
        return net.minecraft.world.entity.Entity.calculateViewVector(friend.getXRot(), friend.getYHeadRot());
    }

    public static List<Sighting> look(FriendEntity friend) {
        ArrayList<Sighting> seen = new ArrayList<Sighting>();
        for (Sighting sighting : Eyes.inspect(friend)) {
            if (sighting.verdict() != Verdict.SEEN) continue;
            seen.add(sighting);
        }
        return seen;
    }

    public static List<Sighting> inspect(FriendEntity friend) {
        Level level = friend.level();
        BlockPos center = friend.blockPosition();
        Vec3 eye = friend.getEyePosition();
        Vec3 look = Eyes.gaze(friend);
        ArrayList<Sighting> result = new ArrayList<Sighting>();
        for (BlockPos pos : BlockPos.betweenClosed((BlockPos)center.offset(-6, -6, -6), (BlockPos)center.offset(6, 6, 6))) {
            BlockState state = level.getBlockState(pos);
            if (!Eyes.isOre(state)) continue;
            BlockPos here = pos.immutable();
            Block block = state.getBlock();
            Vec3 target = Vec3.atCenterOf((Vec3i)here);
            double distance = eye.distanceTo(target);
            BlockPos air = Eyes.exposedFace(level, here);
            if (air == null) {
                result.add(new Sighting(here, block, Verdict.BURIED, distance));
                continue;
            }
            Vec3 toTarget = target.subtract(eye).normalize();
            if (look.dot(toTarget) < 0.5) {
                result.add(new Sighting(here, block, Verdict.OUT_OF_VIEW, distance));
                continue;
            }
            BlockHitResult hit = level.clip(new ClipContext(eye, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)friend));
            if (hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(here)) {
                result.add(new Sighting(here, block, Verdict.BLOCKED, distance));
                continue;
            }
            if (level.getMaxLocalRawBrightness(air) < 5) {
                result.add(new Sighting(here, block, Verdict.TOO_DARK, distance));
                continue;
            }
            result.add(new Sighting(here, block, Verdict.SEEN, distance));
        }
        return result;
    }

    private static BlockPos exposedFace(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos side = pos.relative(dir);
            if (!level.getBlockState(side).isAir()) continue;
            return side.immutable();
        }
        return null;
    }

    public record Sighting(BlockPos pos, Block block, Verdict verdict, double distance) {
    }

    public static enum Verdict {
        SEEN,
        BURIED,
        OUT_OF_VIEW,
        BLOCKED,
        TOO_DARK;

    }
}

