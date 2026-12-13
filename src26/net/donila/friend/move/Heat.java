/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.donila.friend.move.Hazard;
import net.donila.friend.move.Snapshot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LevelChunk;

public final class Heat
implements Hazard {
    public static final int REACH = 3;
    public static final int MARGIN = 5;
    public static final int COLD = 6;
    private static final int AHEAD_TICKS = 60;
    private static final double[] TOLL = new double[]{100.0, 20.0, 8.0, 3.0};
    public static final Heat NONE = new Heat(null, null, false);
    private static final Predicate<BlockState> HOT = Heat::hot;
    private static final byte[] COLD_FIELD = new byte[0];
    private static final long[] NOTHING = new long[0];
    private final BlockGetter level;
    private final Sections sections;
    private final int dropOff;
    private final int steps;
    private final Map<Long, long[]> sources = new HashMap<Long, long[]>();
    private final Set<Long> future = new HashSet<Long>();
    private final Map<Long, byte[]> fields = new HashMap<Long, byte[]>();

    private Heat(BlockGetter level, Sections sections, boolean ultraWarm) {
        this.level = level;
        this.sections = sections;
        this.dropOff = ultraWarm ? 1 : 2;
        this.steps = Math.max(1, 60 / (ultraWarm ? 10 : 30));
    }

    public static Heat of(BlockGetter level) {
        Level live;
        if (level instanceof Snapshot) {
            Snapshot snapshot = (Snapshot)level;
            return new Heat(level, snapshot::section, snapshot.ultraWarm());
        }
        if (level instanceof Level && !(live = (Level)level).isClientSide()) {
            return new Heat(level, (x, y, z) -> Heat.section(live, x, y, z), live.environmentAttributes().getDimensionValue(net.minecraft.world.attribute.EnvironmentAttributes.WATER_EVAPORATES).booleanValue());
        }
        return NONE;
    }

    private static LevelChunkSection section(Level level, int sectionX, int sectionY, int sectionZ) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(sectionX, sectionZ);
        if (!(chunk instanceof LevelChunk)) {
            return null;
        }
        LevelChunk full = chunk;
        LevelChunkSection[] all = full.getSections();
        int index = full.getSectionIndexFromSectionY(sectionY);
        if (index < 0 || index >= all.length) {
            return null;
        }
        LevelChunkSection section = all[index];
        return section == null || section.hasOnlyAir() ? null : section;
    }

    private static boolean hot(BlockState state) {
        return state.getFluidState().is(FluidTags.LAVA) || (state.getBlock() == Blocks.FIRE) || (state.getBlock() == Blocks.SOUL_FIRE);
    }

    public int at(BlockPos pos) {
        if (this.sections == null) {
            return 6;
        }
        byte[] field = this.field(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
        if (field == COLD_FIELD) {
            return 6;
        }
        return field[Heat.index(pos.getX() & 0xF, pos.getY() & 0xF, pos.getZ() & 0xF)];
    }

    @Override
    public int body(BlockPos feet) {
        return Math.min(this.at(feet), this.at(feet.above()));
    }

    @Override
    public double toll(BlockPos feet, double walkCost) {
        int heat = this.body(feet);
        return heat > 3 ? 0.0 : TOLL[heat] * walkCost;
    }

    private static int index(int x, int y, int z) {
        return y << 8 | z << 4 | x;
    }

    private byte[] field(int sectionX, int sectionY, int sectionZ) {
        long key = SectionPos.asLong((int)sectionX, (int)sectionY, (int)sectionZ);
        byte[] known = this.fields.get(key);
        if (known != null) {
            return known;
        }
        int pad = 6;
        int size = 16 + 2 * pad;
        int baseX = (sectionX << 4) - pad;
        int baseY = (sectionY << 4) - pad;
        int baseZ = (sectionZ << 4) - pad;
        byte[] far = null;
        byte[] open = null;
        IntArrayList[] wave = null;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dy = -1; dy <= 1; ++dy) {
                for (int dz = -1; dz <= 1; ++dz) {
                    for (long packed : this.sources(sectionX + dx, sectionY + dy, sectionZ + dz)) {
                        int i;
                        byte start;
                        int x = BlockPos.getX((long)packed) - baseX;
                        int y = BlockPos.getY((long)packed) - baseY;
                        int z = BlockPos.getZ((long)packed) - baseZ;
                        if (x < 0 || y < 0 || z < 0 || x >= size || y >= size || z >= size) continue;
                        if (far == null) {
                            far = new byte[size * size * size];
                            open = new byte[far.length];
                            Arrays.fill(far, (byte)6);
                            wave = new IntArrayList[6];
                            for (int i2 = 0; i2 <= 5; ++i2) {
                                wave[i2] = new IntArrayList();
                            }
                        }
                        if ((start = this.future.contains(packed) ? (byte)1 : 0) >= far[i = (y * size + z) * size + x]) continue;
                        far[i] = start;
                        wave[start].add(i);
                    }
                }
            }
        }
        if (far == null) {
            this.fields.put(key, COLD_FIELD);
            return COLD_FIELD;
        }
        BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();
        for (int level = 0; level < 5; ++level) {
            IntArrayList now = wave[level];
            for (int k = 0; k < now.size(); ++k) {
                int i = now.getInt(k);
                if (far[i] != level) continue;
                int x = i % size;
                int z = i / size % size;
                int y = i / (size * size);
                for (int ox = -1; ox <= 1; ++ox) {
                    for (int oy = -1; oy <= 1; ++oy) {
                        for (int oz = -1; oz <= 1; ++oz) {
                            int n;
                            int nx = x + ox;
                            int ny = y + oy;
                            int nz = z + oz;
                            if (nx < 0 || ny < 0 || nz < 0 || nx >= size || ny >= size || nz >= size || far[n = (ny * size + nz) * size + nx] <= level + 1) continue;
                            if (open[n] == 0) {
                                cell.set(baseX + nx, baseY + ny, baseZ + nz);
                                BlockState state = this.level.getBlockState((BlockPos)cell);
                                open[n] = (byte)(state.getCollisionShape(this.level, (BlockPos)cell).isEmpty() ? 1 : 2);
                            }
                            if (open[n] != 1) continue;
                            far[n] = (byte)(level + 1);
                            wave[level + 1].add(n);
                        }
                    }
                }
            }
        }
        byte[] field = null;
        for (int y = 0; y < 16; ++y) {
            for (int z = 0; z < 16; ++z) {
                for (int x = 0; x < 16; ++x) {
                    byte heat = far[((y + pad) * size + (z + pad)) * size + (x + pad)];
                    if (heat >= 6) continue;
                    if (field == null) {
                        field = new byte[4096];
                        Arrays.fill(field, (byte)6);
                    }
                    field[Heat.index((int)x, (int)y, (int)z)] = heat;
                }
            }
        }
        byte[] made = field == null ? COLD_FIELD : field;
        this.fields.put(key, made);
        return made;
    }

    private long[] sources(int sectionX, int sectionY, int sectionZ) {
        long key = SectionPos.asLong((int)sectionX, (int)sectionY, (int)sectionZ);
        long[] known = this.sources.get(key);
        if (known != null) {
            return known;
        }
        LevelChunkSection section = this.sections.at(sectionX, sectionY, sectionZ);
        if (section == null || !section.maybeHas(HOT)) {
            this.sources.put(key, NOTHING);
            return NOTHING;
        }
        LongArrayList found = new LongArrayList();
        ArrayList<Flow> flows = new ArrayList<Flow>();
        int baseX = sectionX << 4;
        int baseY = sectionY << 4;
        int baseZ = sectionZ << 4;
        BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();
        for (int y = 0; y < 16; ++y) {
            for (int z = 0; z < 16; ++z) {
                for (int x = 0; x < 16; ++x) {
                    BlockState state = section.getBlockState(x, y, z);
                    if (!Heat.hot(state)) continue;
                    cell.set(baseX + x, baseY + y, baseZ + z);
                    FluidState fluid = state.getFluidState();
                    if (!fluid.is(FluidTags.LAVA)) {
                        found.add(cell.asLong());
                        continue;
                    }
                    if (this.buried((BlockPos)cell)) continue;
                    found.add(cell.asLong());
                    flows.add(new Flow(cell.immutable(), fluid.isSource() ? 8 : fluid.getAmount(), fluid.isSource()));
                }
            }
        }
        this.spread(flows, found);
        long[] made = found.toLongArray();
        this.sources.put(key, made);
        return made;
    }

    private boolean buried(BlockPos cell) {
        for (Direction side : Direction.values()) {
            if (this.level.getFluidState(cell.relative(side)).is(FluidTags.LAVA)) continue;
            return false;
        }
        return true;
    }

    private void spread(List<Flow> flows, LongArrayList found) {
        HashSet<Long> seen = new HashSet<Long>();
        List<Flow> frontier = flows;
        for (int step = 0; step < this.steps && !frontier.isEmpty(); ++step) {
            ArrayList<Flow> next = new ArrayList<Flow>();
            for (Flow flow : frontier) {
                int left;
                BlockPos below = flow.pos().below();
                boolean falls = this.holds(below);
                if (falls) {
                    this.reach(below, 8, seen, found, next);
                }
                if (falls && !flow.source() || (left = flow.amount() - this.dropOff) <= 0) continue;
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    BlockPos aside = flow.pos().relative(side);
                    if (!this.holds(aside)) continue;
                    this.reach(aside, left, seen, found, next);
                }
            }
            frontier = next;
        }
    }

    private void reach(BlockPos pos, int amount, Set<Long> seen, LongArrayList found, List<Flow> next) {
        long packed = pos.asLong();
        if (!seen.add(packed)) {
            return;
        }
        found.add(packed);
        this.future.add(packed);
        next.add(new Flow(pos, amount, false));
    }

    private boolean holds(BlockPos pos) {
        BlockState state = this.level.getBlockState(pos);
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        return state.canBeReplaced((Fluid)Fluids.LAVA);
    }

    @FunctionalInterface
    private static interface Sections {
        public LevelChunkSection at(int var1, int var2, int var3);
    }

    private record Flow(BlockPos pos, int amount, boolean source) {
    }
}

