/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.concurrent.CompletableFuture;
import net.donila.friend.move.Terrain;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;

public final class Surface {
    public static final int NEAR = 48;
    private static final int FAR = 512;
    private static final int FAR_STEP = 16;
    static final int НЕБО_РЯДОМ = 6;

    private Surface() {
    }

    public static Exit find(ServerLevel level, BlockPos from) {
        Exit near = Surface.near(level, from);
        return near != null ? near : Surface.fromMap(level, from);
    }

    public static Exit near(ServerLevel level, BlockPos from) {
        Exit небо = Surface.небоРядом(level, from);
        if (небо != null) {
            return небо;
        }
        if (Surface.open(level, from.getX(), from.getZ(), from.getY())) {
            return new Exit(Surface.top(level, from.getX(), from.getZ()), "свой столб");
        }
        for (int d = 1; d <= 48; ++d) {
            for (int dx = -d; dx <= d; ++dx) {
                for (int dz = -d; dz <= d; ++dz) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != d) continue;
                    int x = from.getX() + dx;
                    int z = from.getZ() + dz;
                    if (!level.getChunkSource().hasChunk(x >> 4, z >> 4) || !Surface.open(level, x, z, from.getY())) continue;
                    return new Exit(Surface.top(level, x, z), "сухой столб в " + d + " бл");
                }
            }
        }
        return null;
    }

    private static Exit небоРядом(ServerLevel level, BlockPos from) {
        for (int d = 1; d <= 6; ++d) {
            for (int dx = -d; dx <= d; ++dx) {
                for (int dz = -d; dz <= d; ++dz) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != d) continue;
                    int x = from.getX() + dx;
                    int z = from.getZ() + dz;
                    if (!level.getChunkSource().hasChunk(x >> 4, z >> 4)) continue;
                    for (int dy : new int[]{0, 1, -1}) {
                        BlockPos ноги = new BlockPos(x, from.getY() + dy, z);
                        if (!Surface.outside(level, ноги) || !Terrain.standable((BlockGetter)level, ноги, 1.9)) continue;
                        return new Exit(ноги, "небо рядом в " + d + " бл");
                    }
                }
            }
        }
        return null;
    }

    public static CompletableFuture<Exit> farLater(ServerLevel level, BlockPos from) {
        BlockPos at = from.immutable();
        return CompletableFuture.supplyAsync(() -> Surface.fromMap(level, at), Util.backgroundExecutor());
    }

    public static boolean outside(ServerLevel level, BlockPos feet) {
        if (!level.getFluidState(feet).isEmpty() || feet.getY() < level.getSeaLevel() - 1) {
            return false;
        }
        return feet.getY() >= level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ());
    }

    private static BlockPos top(ServerLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    private static boolean open(ServerLevel level, int x, int z, int feetY) {
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (!level.getFluidState(new BlockPos(x, top - 1, z)).isEmpty()) {
            return false;
        }
        for (int y = feetY + 1; y < top; ++y) {
            BlockPos cell = new BlockPos(x, y, z);
            if (!level.getFluidState(cell).isEmpty()) {
                return false;
            }
            for (Direction side : Direction.Plane.HORIZONTAL) {
                FluidState fluid = level.getFluidState(cell.relative(side));
                if (fluid.isEmpty() || !fluid.isSource()) continue;
                return false;
            }
        }
        return true;
    }

    private static Exit fromMap(ServerLevel level, BlockPos from) {
        ServerChunkCache source = level.getChunkSource();
        ChunkGenerator generator = source.getGenerator();
        RandomState random = source.randomState();
        int sea = level.getSeaLevel();
        for (int d = 64; d <= 512; d += 16) {
            BlockPos best = null;
            double bestGap = Double.MAX_VALUE;
            for (int dx = -d; dx <= d; dx += 16) {
                for (int dz = -d; dz <= d; dz += 16) {
                    double gap;
                    int z;
                    int x;
                    int ground;
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != d || (ground = generator.getBaseHeight(x = from.getX() + dx, z = from.getZ() + dz, Heightmap.Types.OCEAN_FLOOR_WG, (LevelHeightAccessor)level, random)) <= sea || !((gap = (double)dx * (double)dx + (double)dz * (double)dz) < bestGap)) continue;
                    bestGap = gap;
                    best = new BlockPos(x, ground, z);
                }
            }
            if (best == null) continue;
            return new Exit(best, "суша по карте мира в " + d + " бл");
        }
        return null;
    }

    public record Exit(BlockPos feet, String how) {
    }
}

