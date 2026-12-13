/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wood;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LevelChunk;

public final class Trees {
    private static final int БРЁВЕН_МАКС = 400;
    private static final int ВБОК = 12;
    private static final int ЛИСТВЫ_МИН = 4;
    private static final int УЛЕЙ = 4;
    private static final int КРОНА = 6;

    private Trees() {
    }

    public static boolean бревно(BlockState s) {
        return s.getBlock().builtInRegistryHolder().is(BlockTags.LOGS);
    }

    public static boolean живаяЛиства(BlockState s) {
        return s.getBlock() instanceof LeavesBlock && s.hasProperty((Property)LeavesBlock.PERSISTENT) && (Boolean)s.getValue((Property)LeavesBlock.PERSISTENT) == false;
    }

    public static Дерево разглядеть(ServerLevel мир, BlockPos бревно, StringBuilder почему) {
        return Trees.разглядеть(мир, бревно, почему, false);
    }

    public static Дерево разглядеть(ServerLevel мир, BlockPos бревно, StringBuilder почему, boolean начатое) {
        BlockPos б2;
        BlockState первое = мир.getBlockState(бревно);
        if (!Trees.бревно(первое)) {
            return Trees.отказ(почему, "не бревно");
        }
        Block порода = первое.getBlock();
        LongOpenHashSet видел = new LongOpenHashSet();
        ArrayDeque<BlockPos> очередь = new ArrayDeque<BlockPos>();
        ArrayList<BlockPos> брёвна = new ArrayList<BlockPos>();
        очередь.add(бревно.immutable());
        видел.add(бревно.asLong());
        while (!очередь.isEmpty()) {
            BlockPos б3 = (BlockPos)очередь.poll();
            брёвна.add(б3);
            if (брёвна.size() > 400) {
                return Trees.отказ(почему, "брёвен больше 400 — не дерево");
            }
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dy = -1; dy <= 1; ++dy) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        BlockPos с = б3.offset(dx, dy, dz);
                        if (Math.abs(с.getX() - бревно.getX()) > 12 || Math.abs(с.getZ() - бревно.getZ()) > 12 || !видел.add(с.asLong()) || !мир.isInWorldBounds(с) || !мир.getBlockState(с).is(порода)) continue;
                        очередь.add(с);
                    }
                }
            }
        }
        брёвна.sort(Comparator.comparingInt((BlockPos б) -> б.getY()).thenComparingInt(б -> б.getX()).thenComparingInt(б -> б.getZ()));
        BlockPos низ = (BlockPos)брёвна.get(0);
        BlockState под = мир.getBlockState(низ.below());
        boolean висит = под.isAir() || под.getBlock() instanceof LiquidBlock;
        Placed отметки = Placed.of(мир);
        boolean твоё = false;
        int листвы = 0;
        for (BlockPos б4 : брёвна) {
            if (отметки.есть(б4)) {
                return Trees.отказ(почему, "бревно поставил игрок: " + б4.toShortString());
            }
            твоё |= отметки.выросло(б4);
            for (Direction к : Direction.values()) {
                BlockPos с = б4.relative(к);
                if (отметки.есть(с) && !мир.getBlockState(с).is(BlockTags.SAPLINGS) && !Trees.факел(мир.getBlockState(с))) {
                    return Trees.отказ(почему, "к дереву прижат блок игрока: " + с.toShortString());
                }
                if (!Trees.живаяЛиства(мир.getBlockState(с))) continue;
                ++листвы;
            }
        }
        if (листвы < 4 && !начатое) {
            return Trees.отказ(почему, висит ? "ствол не на земле, живой листвы " + листвы + " — остатки" : "живой листвы у брёвен " + листвы + " — не дерево");
        }
        BlockPos наКроне = Trees.твоёНаКроне(мир, отметки, брёвна);
        if (наКроне != null) {
            return Trees.отказ(почему, "на кроне твоя постройка: " + наКроне.toShortString());
        }
        if (Trees.вПостройке(мир, брёвна) && Trees.касаетсяПостройки(мир, брёвна)) {
            return Trees.отказ(почему, "в постройке игры");
        }
        if (Trees.улейРядом(мир, брёвна)) {
            return Trees.отказ(почему, "рядом улей");
        }
        boolean гигант = false;
        Iterator iterator = брёвна.iterator();
        while (iterator.hasNext() && (б2 = (BlockPos)iterator.next()).getY() <= низ.getY() + 3) {
            if (!мир.getBlockState(б2.east()).is(порода) || !мир.getBlockState(б2.south()).is(порода) || !мир.getBlockState(б2.east().south()).is(порода)) continue;
            гигант = true;
            низ = б2;
            break;
        }
        return new Дерево(низ, порода, List.copyOf(брёвна), гигант, твоё);
    }

    private static BlockPos твоёНаКроне(ServerLevel мир, Placed отметки, List<BlockPos> брёвна) {
        int x0 = Integer.MAX_VALUE;
        int y0 = Integer.MAX_VALUE;
        int z0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int y1 = Integer.MIN_VALUE;
        int z1 = Integer.MIN_VALUE;
        LongOpenHashSet свои = new LongOpenHashSet();
        for (BlockPos б : брёвна) {
            x0 = Math.min(x0, б.getX());
            y0 = Math.min(y0, б.getY());
            z0 = Math.min(z0, б.getZ());
            x1 = Math.max(x1, б.getX());
            y1 = Math.max(y1, б.getY());
            z1 = Math.max(z1, б.getZ());
            свои.add(б.asLong());
        }
        int д = 7;
        BlockPos центр = new BlockPos((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2);
        int радиус = Math.max(Math.max(x1 - x0, y1 - y0), z1 - z0) / 2 + д + 1;
        for (long к : отметки.рядом(центр, радиус)) {
            BlockState s;
            BlockPos твоё = BlockPos.of((long)к);
            if (твоё.getX() < x0 - д || твоё.getX() > x1 + д || твоё.getY() < y0 - д || твоё.getY() > y1 + д || твоё.getZ() < z0 - д || твоё.getZ() > z1 + д || (s = мир.getBlockState(твоё)).isAir() || s.getBlock().builtInRegistryHolder().is(BlockTags.SAPLINGS) || Trees.факел(s)) continue;
            for (Direction сторона : Direction.values()) {
                BlockPos с = твоё.relative(сторона);
                if (отметки.есть(с) || !Trees.живаяЛиства(мир.getBlockState(с)) || !Trees.держится(мир, с, свои)) continue;
                return твоё;
            }
        }
        return null;
    }

    private static boolean держится(ServerLevel мир, BlockPos лист, LongOpenHashSet свои) {
        LongOpenHashSet видел = new LongOpenHashSet();
        ArrayDeque<BlockPos> очередь = new ArrayDeque<BlockPos>();
        ArrayDeque<Integer> шаги = new ArrayDeque<Integer>();
        видел.add(лист.asLong());
        очередь.add(лист);
        шаги.add(0);
        while (!очередь.isEmpty()) {
            BlockPos б = (BlockPos)очередь.poll();
            int шаг = (Integer)шаги.poll();
            for (Direction сторона : Direction.values()) {
                BlockPos с = б.relative(сторона);
                if (свои.contains(с.asLong())) {
                    return true;
                }
                if (шаг + 1 >= 6 || !видел.add(с.asLong()) || !мир.isInWorldBounds(с) || !(мир.getBlockState(с).getBlock() instanceof LeavesBlock)) continue;
                очередь.add(с);
                шаги.add(шаг + 1);
            }
        }
        return false;
    }

    private static Дерево отказ(StringBuilder почему, String что) {
        if (почему != null) {
            почему.setLength(0);
            почему.append(что);
        }
        return null;
    }

    private static boolean вПостройке(ServerLevel мир, List<BlockPos> брёвна) {
        for (BlockPos б : брёвна) {
            if (!Structures.естьЧасть(мир, б)) continue;
            return true;
        }
        return false;
    }

    private static boolean касаетсяПостройки(ServerLevel мир, List<BlockPos> брёвна) {
        for (BlockPos б : брёвна) {
            for (Direction к : Direction.values()) {
                if (!Trees.стройка(мир.getBlockState(б.relative(к)))) continue;
                return true;
            }
        }
        return false;
    }

    static boolean стройка(BlockState s) {
        return !s.isAir() && !s.getBlock().builtInRegistryHolder().is(BlockTags.LOGS) && !s.getBlock().builtInRegistryHolder().is(BlockTags.LEAVES) && !s.canBeReplaced() && !s.getBlock().builtInRegistryHolder().is(BlockTags.DIRT) && !s.getBlock().builtInRegistryHolder().is(BlockTags.SAND) && !s.getBlock().builtInRegistryHolder().is(BlockTags.BASE_STONE_OVERWORLD) && !s.getBlock().builtInRegistryHolder().is(BlockTags.SAPLINGS) && !s.getBlock().builtInRegistryHolder().is(BlockTags.FLOWERS) && !s.getBlock().builtInRegistryHolder().is(BlockTags.CROPS) && s.getFluidState().isEmpty() && !(s.getBlock() == Blocks.GRAVEL) && !(s.getBlock() == Blocks.FARMLAND) && !(s.getBlock() == Blocks.DIRT_PATH) && !(s.getBlock() == Blocks.SNOW_BLOCK) && !(s.getBlock() == Blocks.ICE) && !(s.getBlock() == Blocks.VINE) && !(s.getBlock() == Blocks.COCOA) && !(s.getBlock() == Blocks.BEE_NEST);
    }

    static boolean факел(BlockState s) {
        return (s.getBlock() == Blocks.TORCH) || (s.getBlock() == Blocks.WALL_TORCH) || (s.getBlock() == Blocks.SOUL_TORCH) || (s.getBlock() == Blocks.SOUL_WALL_TORCH);
    }

    private static boolean улейРядом(ServerLevel мир, List<BlockPos> брёвна) {
        BlockPos низ = брёвна.get(0);
        BlockPos верх = брёвна.get(брёвна.size() - 1);
        int x0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z0 = Integer.MAX_VALUE;
        int z1 = Integer.MIN_VALUE;
        for (BlockPos б : брёвна) {
            x0 = Math.min(x0, б.getX());
            x1 = Math.max(x1, б.getX());
            z0 = Math.min(z0, б.getZ());
            z1 = Math.max(z1, б.getZ());
        }
        for (BlockPos с : BlockPos.betweenClosed((int)(x0 - 4 - 2), (int)(низ.getY() - 1), (int)(z0 - 4 - 2), (int)(x1 + 4 + 2), (int)(верх.getY() + 4), (int)(z1 + 4 + 2))) {
            if (!мир.isInWorldBounds(с) || !мир.getBlockState(с).is(BlockTags.BEEHIVES)) continue;
            return true;
        }
        return false;
    }

    public record Дерево(BlockPos низ, Block порода, List<BlockPos> брёвна, boolean гигант, boolean твоё) {
        public int осталось(ServerLevel мир) {
            int n = 0;
            for (BlockPos б : this.брёвна) {
                if (!мир.getBlockState(б).is(this.порода)) continue;
                ++n;
            }
            return n;
        }

        public AABB рамка() {
            AABB р = new AABB(this.низ);
            for (BlockPos б : this.брёвна) {
                р = р.minmax(new AABB(б));
            }
            return р.inflate(4.0, 3.0, 4.0);
        }
    }

    public static final class Поиск {
        static final int ЗА_ТИК = 12;
        private final BlockPos центр;
        private final int радиус;
        private final List<ChunkPos> куски = new ArrayList<ChunkPos>();
        private int следующий;
        private final LongOpenHashSet стволы = new LongOpenHashSet();
        private final List<Дерево> найдено = new ArrayList<Дерево>();
        private final Map<String, Integer> негодные = new TreeMap<String, Integer>();

        public Поиск(BlockPos центр, int радиус) {
            this.центр = центр.immutable();
            this.радиус = радиус;
            int к = (радиус >> 4) + 1;
            ChunkPos середина = ChunkPos.containing(центр);
            for (int dx = -к; dx <= к; ++dx) {
                for (int dz = -к; dz <= к; ++dz) {
                    this.куски.add(new ChunkPos(середина.x() + dx, середина.z() + dz));
                }
            }
            this.куски.sort(Comparator.comparingDouble(ч -> Math.hypot(ч.getMiddleBlockX() - центр.getX(), ч.getMiddleBlockZ() - центр.getZ())));
        }

        public boolean шаг(ServerLevel мир) {
            for (int n = 0; n < 12 && this.следующий < this.куски.size(); ++n) {
                this.кусок(мир, this.куски.get(this.следующий++));
            }
            return this.готов();
        }

        public boolean готов() {
            return this.следующий >= this.куски.size();
        }

        public List<Дерево> найдено() {
            return this.найдено;
        }

        public String негодные() {
            return this.негодные.toString();
        }

        private void кусок(ServerLevel мир, ChunkPos ч) {
            LevelChunk кусок = мир.getChunkSource().getChunkNow(ч.x(), ч.z());
            if (кусок == null) {
                return;
            }
            LevelChunkSection[] секции = кусок.getSections();
            for (int i = 0; i < секции.length; ++i) {
                LevelChunkSection секция = секции[i];
                if (секция == null || секция.hasOnlyAir() || !секция.maybeHas(Trees::бревно)) continue;
                int y0 = SectionPos.sectionToBlockCoord((int)кусок.getSectionYFromSectionIndex(i));
                for (int y = 0; y < 16; ++y) {
                    for (int z = 0; z < 16; ++z) {
                        for (int x = 0; x < 16; ++x) {
                            BlockPos где;
                            BlockState s = секция.getBlockState(x, y, z);
                            if (!Trees.бревно(s) || Math.hypot((где = new BlockPos(ч.getMinBlockX() + x, y0 + y, ч.getMinBlockZ() + z)).getX() - this.центр.getX(), где.getZ() - this.центр.getZ()) > (double)this.радиус || мир.getBlockState(где.below()).is(s.getBlock())) continue;
                            this.ствол(мир, где);
                        }
                    }
                }
            }
        }

        private void ствол(ServerLevel мир, BlockPos где) {
            if (this.стволы.contains(где.asLong())) {
                return;
            }
            StringBuilder почему = new StringBuilder();
            Дерево д = Trees.разглядеть(мир, где, почему);
            if (д == null) {
                this.стволы.add(где.asLong());
                this.негодные.merge(почему.toString().replaceAll(":.*$", ""), 1, Integer::sum);
                return;
            }
            for (BlockPos б : д.брёвна()) {
                if (мир.getBlockState(б.below()).is(д.порода())) continue;
                this.стволы.add(б.asLong());
            }
            this.найдено.add(д);
        }
    }
}

