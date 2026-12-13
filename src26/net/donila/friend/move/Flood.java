/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.donila.friend.move.Hazard;
import net.donila.friend.move.Terrain;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.tags.FluidTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LevelChunk;

public final class Flood
implements Hazard {
    public static final int CLEAR = 3;
    public static final int COLD = 4;
    private static final int RADIUS = 8;
    private static final int AHEAD_TICKS = 40;
    public static final Flood NONE = new Flood(Map.of());
    private static final double[] TOLL = new double[]{10.0, 5.0, 2.0};
    private final Map<Long, Byte> levels;

    private Flood(Map<Long, Byte> levels) {
        this.levels = levels;
    }

    public boolean flowing() {
        return !this.levels.isEmpty();
    }

    public static Hazard wet(final BlockGetter level) {
        return new Hazard(){

            @Override
            public int body(BlockPos feet) {
                return Terrain.wet(level, feet) || Terrain.wet(level, feet.above()) ? 0 : 4;
            }

            @Override
            public double toll(BlockPos feet, double walkCost) {
                return 0.0;
            }
        };
    }

    @Override
    public int body(BlockPos feet) {
        return Math.min(this.at(feet), this.at(feet.above()));
    }

    @Override
    public double toll(BlockPos feet, double walkCost) {
        int level = this.body(feet);
        return level >= 3 ? 0.0 : TOLL[level] * walkCost;
    }

    private int at(BlockPos pos) {
        Byte level = this.levels.get(pos.asLong());
        return level == null ? 4 : (int)level.byteValue();
    }

    public static Flood around(ServerLevel level, BlockPos centre) {
        ArrayList<BlockPos> flowing = new ArrayList<BlockPos>();
        BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();
        int fromX = centre.getX() - 8 >> 4;
        int toX = centre.getX() + 8 >> 4;
        int fromY = centre.getY() - 8 >> 4;
        int toY = centre.getY() + 8 >> 4;
        int fromZ = centre.getZ() - 8 >> 4;
        int toZ = centre.getZ() + 8 >> 4;
        for (int sx = fromX; sx <= toX; ++sx) {
            for (int sz = fromZ; sz <= toZ; ++sz) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(sx, sz);
                if (!(chunk instanceof LevelChunk)) continue;
                LevelChunk full = chunk;
                for (int sy = fromY; sy <= toY; ++sy) {
                    LevelChunkSection section;
                    int index = full.getSectionIndexFromSectionY(sy);
                    if (index < 0 || index >= full.getSections().length || (section = full.getSections()[index]) == null || section.hasOnlyAir() || !section.maybeHas(state -> state.getFluidState().is(FluidTags.WATER))) continue;
                    int baseX = SectionPos.sectionToBlockCoord((int)sx);
                    int baseY = SectionPos.sectionToBlockCoord((int)sy);
                    int baseZ = SectionPos.sectionToBlockCoord((int)sz);
                    for (int y = 0; y < 16; ++y) {
                        for (int z = 0; z < 16; ++z) {
                            for (int x = 0; x < 16; ++x) {
                                FluidState fluid = section.getBlockState(x, y, z).getFluidState();
                                if (!fluid.is(FluidTags.WATER)) continue;
                                cell.set(baseX + x, baseY + y, baseZ + z);
                                if (Math.abs(cell.getX() - centre.getX()) > 8 || Math.abs(cell.getY() - centre.getY()) > 8 || Math.abs(cell.getZ() - centre.getZ()) > 8 || !level.getFluidTicks().hasScheduledTick((BlockPos)cell, Fluids.WATER) && !level.getFluidTicks().hasScheduledTick((BlockPos)cell, Fluids.FLOWING_WATER) || !Flood.moves(level, (BlockPos)cell, fluid)) continue;
                                flowing.add(cell.immutable());
                            }
                        }
                    }
                }
            }
        }
        if (flowing.isEmpty()) {
            return NONE;
        }
        HashMap<Long, Byte> levels = new HashMap<Long, Byte>();
        ArrayList<BlockPos> wave = new ArrayList<BlockPos>();
        for (BlockPos pos : flowing) {
            if (levels.put(pos.asLong(), (byte)0) != null) continue;
            wave.add(pos);
        }
        Flood.spread(level, flowing, levels, wave);
        for (int step = 1; step <= 2 && !wave.isEmpty(); ++step) {
            ArrayList<BlockPos> next = new ArrayList<BlockPos>();
            for (BlockPos from : wave) {
                for (int ox = -1; ox <= 1; ++ox) {
                    for (int oy = -1; oy <= 1; ++oy) {
                        for (int oz = -1; oz <= 1; ++oz) {
                            BlockState state2;
                            BlockPos to = from.offset(ox, oy, oz);
                            long key = to.asLong();
                            if (levels.containsKey(key) || !(state2 = level.getBlockState(to)).getCollisionShape((BlockGetter)level, to).isEmpty()) continue;
                            levels.put(key, (byte)step);
                            next.add(to);
                        }
                    }
                }
            }
            wave = next;
        }
        return new Flood(levels);
    }

    private static void spread(ServerLevel level, List<BlockPos> flowing, Map<Long, Byte> levels, List<BlockPos> wave) {
        ArrayList<Flow> frontier = new ArrayList<Flow>();
        Iterator<BlockPos> iterator = flowing.iterator();
        while (iterator.hasNext()) {
            BlockPos pos;
            FluidState fluid = level.getFluidState(pos = iterator.next());
            frontier.add(new Flow(pos, fluid.isSource() ? 8 : fluid.getAmount(), fluid.isSource()));
        }
        for (int step = 0; step < 8 && !frontier.isEmpty(); ++step) {
            ArrayList<Flow> next = new ArrayList<Flow>();
            for (Flow flow : frontier) {
                int left;
                BlockPos below = flow.pos().below();
                boolean falls = Flood.holds(level, below);
                if (falls) {
                    Flood.reach(below, 8, levels, wave, next);
                }
                if (falls && !flow.source() || (left = flow.amount() - 1) <= 0) continue;
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    BlockPos aside = flow.pos().relative(side);
                    if (!Flood.holds(level, aside)) continue;
                    Flood.reach(aside, left, levels, wave, next);
                }
            }
            frontier = next;
        }
    }

    private static void reach(BlockPos pos, int amount, Map<Long, Byte> levels, List<BlockPos> wave, List<Flow> next) {
        if (levels.containsKey(pos.asLong())) {
            return;
        }
        levels.put(pos.asLong(), (byte)0);
        wave.add(pos);
        next.add(new Flow(pos, amount, false));
    }

    private static boolean moves(ServerLevel level, BlockPos pos, FluidState fluid) {
        if (Flood.holds(level, pos.below())) {
            return true;
        }
        if (!fluid.isSource() && fluid.getAmount() <= 1) {
            return false;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!Flood.holds(level, pos.relative(side))) continue;
            return true;
        }
        return false;
    }

    private static boolean holds(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getFluidState().isEmpty() && state.canBeReplaced((Fluid)Fluids.WATER);
    }

    private record Flow(BlockPos pos, int amount, boolean source) {
    }
}

