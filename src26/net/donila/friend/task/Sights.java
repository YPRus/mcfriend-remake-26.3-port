/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Threat;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BaseTorchBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LevelChunk;

public final class Sights {
    private static final int LIMIT = 256;
    static final double ПОЛЕ = 60.0;
    private static final double НЕБО_ДАЛЬ = 96.0;
    private static final int ЯРКО = 10;
    private static final int ПРИМЕТ_ВИДА = 12;

    private Sights() {
    }

    static boolean живое(Entity кто) {
        return кто.isAlive() && (кто instanceof Animal || Lines.знаем(кто)) && !Threat.угроза(кто) && !Lines.боится(кто);
    }

    static boolean видно(Entity who, Entity кого) {
        return Sights.видно(who, who.getEyePosition(), кого);
    }

    public static boolean видитТебя(Entity who, Entity ты) {
        return Sights.видно(who, ты);
    }

    static BlockPos откудаВидно(BoryaEntity who, Entity ты) {
        return Spots.near((BlockGetter)who.level(), Spots.of(who.level()), ты.blockPosition(), 2, 4, 4, 3, who.blockPosition(), who.getBbHeight(), место -> Sights.видноОттуда((Entity)who, место, ты));
    }

    public static boolean передГлазами(Entity who, Vec3 точка) {
        Vec3 до = точка.subtract(who.getEyePosition());
        double длина = до.length();
        if (длина < 0.01) {
            return true;
        }
        return who.getViewVector(1.0f).dot(до) / длина >= Math.cos(Math.toRadians(60.0));
    }

    static boolean видит(Entity who, Entity кого) {
        return Sights.передГлазами(who, кого.getBoundingBox().getCenter()) && Sights.видно(who, кого);
    }

    static boolean видитЧасть(Entity who, Entity кого) {
        if (кого.level() != who.level()) {
            return false;
        }
        Vec3 глаза = who.getEyePosition();
        for (Vec3 точка : Sights.точки(кого.getBoundingBox())) {
            if (!Sights.передГлазами(who, точка) || !Sights.видноТочку(who, глаза, точка)) continue;
            return true;
        }
        return false;
    }

    static boolean видноЧасть(Entity who, Entity кого) {
        if (кого.level() != who.level()) {
            return false;
        }
        Vec3 глаза = who.getEyePosition();
        for (Vec3 точка : Sights.точки(кого.getBoundingBox())) {
            if (!Sights.видноТочку(who, глаза, точка)) continue;
            return true;
        }
        return false;
    }

    static boolean видитЧастьСпереди(Entity who, Entity кого) {
        if (кого.level() != who.level()) {
            return false;
        }
        Vec3 глаза = who.getEyePosition();
        double смотритX = -Math.sin(Math.toRadians(who.getYHeadRot()));
        double смотритZ = Math.cos(Math.toRadians(who.getYHeadRot()));
        for (Vec3 точка : Sights.точки(кого.getBoundingBox())) {
            double dx = точка.x - глаза.x;
            double dz = точка.z - глаза.z;
            boolean спереди = dx * dx + dz * dz < 1.0E-4 || смотритX * dx + смотритZ * dz >= 0.0;
            if (!спереди || !Sights.видноТочку(who, глаза, точка)) continue;
            return true;
        }
        return false;
    }

    private static List<Vec3> точки(AABB коробка) {
        AABB внутри = коробка.deflate(0.1);
        Vec3 середина = коробка.getCenter();
        ArrayList<Vec3> точки = new ArrayList<Vec3>();
        точки.add(середина);
        точки.add(new Vec3(середина.x, внутри.maxY, середина.z));
        for (double x : new double[]{внутри.minX, внутри.maxX}) {
            for (double y : new double[]{внутри.minY, внутри.maxY}) {
                for (double z : new double[]{внутри.minZ, внутри.maxZ}) {
                    точки.add(new Vec3(x, y, z));
                }
            }
        }
        return точки;
    }

    static boolean видитТочку(Entity who, Vec3 точка) {
        return Sights.передГлазами(who, точка) && Sights.видноКлетку(who, BlockPos.containing((Position)точка));
    }

    static boolean видноОттуда(Entity who, BlockPos стоять, Entity кого) {
        return Sights.видно(who, new Vec3((double)стоять.getX() + 0.5, (double)((float)стоять.getY() + who.getEyeHeight()), (double)стоять.getZ() + 0.5), кого);
    }

    private static boolean видно(Entity who, Vec3 от, Entity кого) {
        if (кого.level() != who.level()) {
            return false;
        }
        return Sights.видноТочку(who, от, кого.getEyePosition());
    }

    static boolean видноТочку(Entity who, Vec3 от, Vec3 до) {
        if (от.distanceToSqr(до) > 16384.0) {
            return false;
        }
        Level мир = who.level();
        Boolean заслонило = (Boolean)BlockGetter.traverseBlocks((Vec3)от, (Vec3)до, CollisionContext.of((Entity)who), (тело, клетка) -> {
            BlockState блок = мир.getBlockState(клетка);
            if (Sights.сквозной(блок)) {
                return null;
            }
            return блок.getVisualShape((BlockGetter)мир, клетка, тело).clip(от, до, клетка) != null ? Boolean.TRUE : null;
        }, тело -> Boolean.FALSE);
        return заслонило == false;
    }

    static boolean небоВидно(Entity who, Vec3 куда) {
        return Sights.открыто(who, куда, 96.0);
    }

    static boolean открыто(Entity who, Vec3 куда, double даль) {
        Level мир = who.level();
        Vec3 от = who.getEyePosition();
        Vec3 до = от.add(куда.normalize().scale(даль));
        int верх = мир.getMaxY() + 1;
        Boolean заслонило = (Boolean)BlockGetter.traverseBlocks((Vec3)от, (Vec3)до, CollisionContext.of((Entity)who), (тело, клетка) -> {
            if (клетка.getY() >= верх || !мир.isInWorldBounds(клетка)) {
                return Boolean.FALSE;
            }
            BlockState блок = мир.getBlockState(клетка);
            if (Sights.сквозной(блок)) {
                return null;
            }
            return блок.getVisualShape((BlockGetter)мир, клетка, тело).clip(от, до, клетка) != null ? Boolean.TRUE : null;
        }, тело -> Boolean.FALSE);
        return заслонило == false;
    }

    static double открытоНа(Entity who, Vec3 куда, double даль) {
        Level мир = who.level();
        Vec3 от = who.getEyePosition();
        Vec3 до = от.add(куда.normalize().scale(даль));
        int верх = мир.getMaxY() + 1;
        return (Double)BlockGetter.traverseBlocks((Vec3)от, (Vec3)до, CollisionContext.of((Entity)who), (тело, клетка) -> {
            if (клетка.getY() >= верх || !мир.isInWorldBounds(клетка)) {
                return даль;
            }
            BlockState блок = мир.getBlockState(клетка);
            if (Sights.сквозной(блок)) {
                return null;
            }
            BlockHitResult попал = блок.getVisualShape((BlockGetter)мир, клетка, тело).clip(от, до, клетка);
            return попал != null ? Double.valueOf(попал.getLocation().distanceTo(от)) : null;
        }, тело -> даль);
    }

    static boolean видноКлетку(Entity who, BlockPos где) {
        return Sights.видноДоКлетки(who, где, Vec3.atCenterOf((Vec3i)где));
    }

    public static boolean видноВКлетке(Entity who, BlockPos где) {
        Vec3[] точки;
        Vec3 с = Vec3.atCenterOf((Vec3i)где);
        for (Vec3 точка : точки = new Vec3[]{с, с.add(0.0, 0.45, 0.0), с.add(0.45, 0.2, 0.0), с.add(-0.45, 0.2, 0.0), с.add(0.0, 0.2, 0.45), с.add(0.0, 0.2, -0.45)}) {
            if (!Sights.видноДоКлетки(who, где, точка)) continue;
            return true;
        }
        return false;
    }

    private static boolean видноДоКлетки(Entity who, BlockPos где, Vec3 до) {
        Level мир = who.level();
        Vec3 от = who.getEyePosition();
        if (от.distanceToSqr(до) > 2304.0) {
            return false;
        }
        Boolean заслонило = (Boolean)BlockGetter.traverseBlocks((Vec3)от, (Vec3)до, CollisionContext.of((Entity)who), (тело, клетка) -> {
            if (клетка.equals(где)) {
                return Boolean.FALSE;
            }
            BlockState блок = мир.getBlockState(клетка);
            if (Sights.сквозной(блок)) {
                return null;
            }
            return блок.getVisualShape((BlockGetter)мир, клетка, тело).clip(от, до, клетка) != null ? Boolean.TRUE : null;
        }, тело -> Boolean.FALSE);
        return заслонило == false;
    }

    static Примета примета(BlockState state) {
        if (state.getBlock().builtInRegistryHolder().is(BlockTags.LEAVES)) {
            return Примета.ЛИСТВА;
        }
        if ((state.getBlock() == Blocks.WATER)) {
            return Примета.ВОДА;
        }
        if (state.getLightEmission() >= 10) {
            return Примета.СВЕТ;
        }
        if (state.getBlock().builtInRegistryHolder().is(BlockTags.SMALL_FLOWERS) || state.getBlock().builtInRegistryHolder().is(BlockTags.FLOWERS) || (state.getBlock() == Blocks.RED_MUSHROOM) || (state.getBlock() == Blocks.BROWN_MUSHROOM)) {
            return Примета.ЦВЕТОК;
        }
        if (Sights.руда(state)) {
            return Примета.РУДА;
        }
        return Sights.curious(state) ? Примета.ВЕЩЬ : null;
    }

    private static boolean руда(BlockState state) {
        return state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.COAL) || state.getBlock().builtInRegistryHolder().is(BlockTags.IRON_ORES) || state.getBlock().builtInRegistryHolder().is(BlockTags.COPPER_ORES) || state.getBlock().builtInRegistryHolder().is(BlockTags.GOLD_ORES) || state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.REDSTONE) || state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.LAPIS) || state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.DIAMOND) || state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.EMERALD) || (state.getBlock() == Blocks.NETHER_QUARTZ_ORE) || (state.getBlock() == Blocks.ANCIENT_DEBRIS);
    }

    static List<Приметное> приметное(Level level, Entity who, int radius, int height, RandomSource жребий) {
        Примета[] все = Примета.values();
        ArrayList<List<Приметное>> по = new ArrayList<List<Приметное>>();
        int[] всего = new int[все.length];
        for (int i = 0; i < все.length; ++i) {
            по.add(new ArrayList());
        }
        BlockPos centre = who.blockPosition();
        int minX = centre.getX() - radius;
        int maxX = centre.getX() + radius;
        int minZ = centre.getZ() - radius;
        int maxZ = centre.getZ() + radius;
        int minY = Math.max(level.getMinY(), centre.getY() - height);
        int maxY = Math.min(level.getMaxY() + 1 - 1, centre.getY() + height);
        for (int cx = minX >> 4; cx <= maxX >> 4; ++cx) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; ++cz) {
                LevelChunk LevelChunk = level.getChunkSource().getChunkNow(cx, cz);
                if (LevelChunk == null) continue;
                for (int sy = minY >> 4; sy <= maxY >> 4; ++sy) {
                    LevelChunkSection section;
                    int index = LevelChunk.getSectionIndexFromSectionY(sy);
                    if (index < 0 || index >= LevelChunk.getSections().length || (section = LevelChunk.getSection(index)).hasOnlyAir() || !section.maybeHas(state -> Sights.примета(state) != null)) continue;
                    int x0 = Math.max(minX, SectionPos.sectionToBlockCoord((int)cx));
                    int x1 = Math.min(maxX, SectionPos.sectionToBlockCoord((int)cx) + 15);
                    int y0 = Math.max(minY, SectionPos.sectionToBlockCoord((int)sy));
                    int y1 = Math.min(maxY, SectionPos.sectionToBlockCoord((int)sy) + 15);
                    int z0 = Math.max(minZ, SectionPos.sectionToBlockCoord((int)cz));
                    int z1 = Math.min(maxZ, SectionPos.sectionToBlockCoord((int)cz) + 15);
                    for (int y = y0; y <= y1; ++y) {
                        for (int x = x0; x <= x1; ++x) {
                            for (int z = z0; z <= z1; ++z) {
                                Примета вид = Sights.примета(section.getBlockState(x & 0xF, y & 0xF, z & 0xF));
                                if (вид == null) continue;
                                int i = вид.ordinal();
                                List взяли = (List)по.get(i);
                                Приметное это = new Приметное(вид, new BlockPos(x, y, z));
                                int n = i;
                                всего[n] = всего[n] + 1;
                                if (взяли.size() < 12) {
                                    взяли.add(это);
                                    continue;
                                }
                                int куда = жребий.nextInt(всего[i]);
                                if (куда >= 12) continue;
                                взяли.set(куда, это);
                            }
                        }
                    }
                }
            }
        }
        ArrayList<Приметное> вышло = new ArrayList<Приметное>();
        for (List<Приметное> list : по) {
            вышло.addAll(list);
        }
        return вышло;
    }

    static boolean сквозной(BlockState блок) {
        Block b = блок.getBlock();
        return b instanceof TransparentBlock || b instanceof IronBarsBlock || b instanceof FenceBlock || b instanceof FenceGateBlock || b instanceof WallBlock;
    }

    static List<Thing> around(Level level, Entity who, int radius, int height) {
        ArrayList<Thing> found = new ArrayList<Thing>();
        BlockPos centre = who.blockPosition();
        AABB AABB = new AABB(centre).inflate((double)radius, (double)height, (double)radius);
        for (Mob живой : level.getEntitiesOfClass(Mob.class, AABB, кто -> Sights.живое((Entity)кто) && !Lines.издалека((Entity)кто))) {
            found.add(new Thing(живой.getType().getDescription().getString(), null, (Entity)живой));
        }
        int minX = centre.getX() - radius;
        int maxX = centre.getX() + radius;
        int minZ = centre.getZ() - radius;
        int maxZ = centre.getZ() + radius;
        int minY = Math.max(level.getMinY(), centre.getY() - height);
        int maxY = Math.min(level.getMaxY() + 1 - 1, centre.getY() + height);
        for (int cx = minX >> 4; cx <= maxX >> 4; ++cx) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; ++cz) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (int sy = minY >> 4; sy <= maxY >> 4; ++sy) {
                    LevelChunkSection section;
                    int index = chunk.getSectionIndexFromSectionY(sy);
                    if (index < 0 || index >= chunk.getSections().length || (section = chunk.getSection(index)).hasOnlyAir() || !section.maybeHas(Sights::curious) || !Sights.scan(section, found, Math.max(minX, SectionPos.sectionToBlockCoord((int)cx)), Math.min(maxX, SectionPos.sectionToBlockCoord((int)cx) + 15), Math.max(minY, SectionPos.sectionToBlockCoord((int)sy)), Math.min(maxY, SectionPos.sectionToBlockCoord((int)sy) + 15), Math.max(minZ, SectionPos.sectionToBlockCoord((int)cz)), Math.min(maxZ, SectionPos.sectionToBlockCoord((int)cz) + 15))) continue;
                    return found;
                }
            }
        }
        return found;
    }

    private static boolean scan(LevelChunkSection section, List<Thing> found, int x0, int x1, int y0, int y1, int z0, int z1) {
        for (int y = y0; y <= y1; ++y) {
            for (int x = x0; x <= x1; ++x) {
                for (int z = z0; z <= z1; ++z) {
                    BlockState state = section.getBlockState(x & 0xF, y & 0xF, z & 0xF);
                    if (!Sights.curious(state)) continue;
                    found.add(new Thing(state.getBlock().getName().getString(), new BlockPos(x, y, z), null));
                    if (found.size() < 256) continue;
                    return true;
                }
            }
        }
        return false;
    }

    static boolean curious(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof AbstractChestBlock || block instanceof AbstractFurnaceBlock || block instanceof CraftingTableBlock || block instanceof BaseTorchBlock) {
            return true;
        }
        if (block instanceof BedBlock) {
            return state.getValue((Property)BedBlock.PART) == BedPart.HEAD;
        }
        if (block instanceof DoorBlock) {
            return state.getValue((Property)DoorBlock.HALF) == DoubleBlockHalf.LOWER;
        }
        return false;
    }

    static enum Примета {
        СВЕТ("на свет"),
        ЦВЕТОК("на цветок"),
        РУДА("на руду"),
        ВЕЩЬ("на вещь"),
        ЛИСТВА("на листву"),
        ВОДА("на воду");

        final String словами;

        private Примета(String словами) {
            this.словами = словами;
        }
    }

    record Приметное(Примета вид, BlockPos где) {
    }

    record Thing(String what, BlockPos cell, Entity animal) {
        Vec3 point() {
            return this.animal != null ? this.animal.getEyePosition() : Vec3.atCenterOf((Vec3i)this.cell);
        }

        BlockPos where() {
            return this.animal != null ? this.animal.blockPosition() : this.cell;
        }

        Object key() {
            return this.animal != null ? this.animal.getUUID() : this.cell;
        }

        boolean still(Entity who, double reach) {
            return this.animal == null || this.animal.isAlive() && !this.animal.isRemoved() && (double)this.animal.distanceTo(who) <= reach;
        }
    }
}

