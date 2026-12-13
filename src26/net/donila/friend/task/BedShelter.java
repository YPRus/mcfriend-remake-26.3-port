/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Route;
import net.donila.friend.move.Terrain;
import net.donila.friend.move.Thinker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;

public final class BedShelter {
    static final int ДАЛЬ = 50;
    static final int ЗА_ТИК = 400;
    static final int ВНИЗ = 12;
    static final int ПО_ВЫСОТЕ = 24;
    static final int ПУТЕЙ = 8;
    static final int РЯДОМ_С_НЕУДАЧЕЙ = 3;
    private Шаг шаг = Шаг.НЕ_ИЩЕТ;
    private BlockPos откуда;
    private HomeMemory.Дом дом;
    private int кольцо;
    private int вКольце;
    private final List<Место> кандидаты = new ArrayList<Место>();
    private final List<BlockPos> неудачи = new ArrayList<BlockPos>();
    private Thinker дорога;
    private Место пробуем;
    private Место нашёл;
    private int путей;
    private int столбов;
    private String итог = "";

    Место место() {
        return this.шаг == Шаг.НАШЁЛ ? this.нашёл : null;
    }

    boolean нет() {
        return this.шаг == Шаг.НЕТ;
    }

    String итог() {
        return this.итог;
    }

    void искать(BoryaEntity who, BlockPos откуда, Set<BlockPos> кроме) {
        this.бросить();
        this.откуда = откуда.immutable();
        this.дом = who.дом().дом();
        this.кольцо = 0;
        this.вКольце = 0;
        this.путей = 0;
        this.столбов = 0;
        this.кандидаты.clear();
        this.неудачи.clear();
        this.неудачи.addAll(кроме);
        this.нашёл = null;
        this.итог = "";
        this.шаг = Шаг.КОЛЬЦА;
    }

    void бросить() {
        if (this.дорога != null) {
            this.дорога.drop();
            this.дорога = null;
        }
        this.шаг = Шаг.НЕ_ИЩЕТ;
    }

    void tick(BoryaEntity who) {
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        switch (this.шаг.ordinal()) {
            case 1: {
                this.кольца(who, мир);
                break;
            }
            case 2: {
                this.ждатьДорогу(who);
                break;
            }
        }
    }

    private void кольца(BoryaEntity who, ServerLevel мир) {
        int осталось = 400;
        while (осталось > 0) {
            int длина;
            if (this.кольцо > 50) {
                this.кандидаты.sort(Comparator.comparing((Место м) -> !м.вДоме()).thenComparingDouble(Место::даль));
                this.следующий(who);
                return;
            }
            int r = this.кольцо;
            int n = длина = r == 0 ? 1 : 8 * r;
            while (this.вКольце < длина && осталось > 0) {
                int[] dxz = BedShelter.наКольце(r, this.вКольце);
                if (dxz[0] * dxz[0] + dxz[1] * dxz[1] <= 2500) {
                    ++this.столбов;
                    Место м2 = this.вСтолбе(мир, this.откуда.getX() + dxz[0], this.откуда.getZ() + dxz[1], who.getBbHeight());
                    if (м2 != null) {
                        this.кандидаты.add(м2);
                    }
                }
                ++this.вКольце;
                --осталось;
            }
            if (this.вКольце < длина) {
                return;
            }
            ++this.кольцо;
            this.вКольце = 0;
        }
    }

    private static int[] наКольце(int r, int i) {
        int[] nArray;
        if (r == 0) {
            return new int[]{0, 0};
        }
        int сторона = 2 * r;
        int грань = i / сторона;
        int шаг = i % сторона;
        switch (грань) {
            case 0: {
                int[] nArray2 = new int[2];
                nArray2[0] = -r + шаг;
                nArray = nArray2;
                nArray2[1] = -r;
                break;
            }
            case 1: {
                int[] nArray3 = new int[2];
                nArray3[0] = r;
                nArray = nArray3;
                nArray3[1] = -r + шаг;
                break;
            }
            case 2: {
                int[] nArray4 = new int[2];
                nArray4[0] = r - шаг;
                nArray = nArray4;
                nArray4[1] = r;
                break;
            }
            default: {
                int[] nArray5 = new int[2];
                nArray5[0] = -r;
                nArray = nArray5;
                nArray5[1] = r - шаг;
            }
        }
        return nArray;
    }

    private Место вСтолбе(ServerLevel мир, int x, int z, double рост) {
        if (!мир.hasChunk(x >> 4, z >> 4)) {
            return null;
        }
        int верх = мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        int низ = Math.max(верх - 12, this.откуда.getY() - 24);
        BlockPos.MutableBlockPos где = new BlockPos.MutableBlockPos();
        for (int y = Math.min(верх, this.откуда.getY() + 24); y >= низ; --y) {
            Место м;
            где.set(x, y, z);
            if (где.distSqr((Vec3i)this.откуда) > 2500.0 || (м = BedShelter.место(мир, где.immutable(), рост, this.дом, this.откуда)) == null) continue;
            return м;
        }
        return null;
    }

    static Место место(ServerLevel мир, BlockPos голова, double рост, HomeMemory.Дом дом, BlockPos откуда) {
        if (!BedShelter.клетка(мир, голова)) {
            return null;
        }
        Место наКровать = null;
        for (Direction смотрит : Direction.Plane.HORIZONTAL) {
            BlockPos встать = BedShelter.годится(мир, голова, смотрит, рост);
            if (встать == null) continue;
            Место м = new Место(голова, смотрит, встать, дом != null && BoryaBed.вДоме(дом, голова), Math.sqrt(голова.distSqr((Vec3i)откуда)));
            if (!встать.equals(голова)) {
                return м;
            }
            if (наКровать != null) continue;
            наКровать = м;
        }
        return наКровать;
    }

    public static BlockPos годится(ServerLevel мир, BlockPos голова, Direction смотрит, double рост) {
        BlockPos ноги = голова.relative(смотрит.getOpposite());
        if (!BedShelter.клетка(мир, голова) || !BedShelter.клетка(мир, ноги)) {
            return null;
        }
        for (BlockPos половина : new BlockPos[]{голова, ноги}) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos рядом = половина.relative(d);
                if (рядом.equals(голова) || рядом.equals(ноги) || !мир.getFluidState(рядом).isEmpty() || !Terrain.standable((BlockGetter)мир, рядом, рост)) continue;
                return рядом.immutable();
            }
        }
        if (BedShelter.пусто(мир, голова.above()) && BedShelter.пусто(мир, голова.above(2))) {
            return голова.immutable();
        }
        return null;
    }

    static boolean клетка(ServerLevel мир, BlockPos к) {
        BlockState s = мир.getBlockState(к);
        if (!s.getFluidState().isEmpty() || s.getBlock().builtInRegistryHolder().is(BlockTags.FIRE) || !s.isAir() && !s.canBeReplaced()) {
            return false;
        }
        BlockPos под = к.below();
        if (!мир.getBlockState(под).isFaceSturdy((BlockGetter)мир, под, Direction.UP)) {
            return false;
        }
        return BedShelter.подКрышей(мир, к) && !BedShelter.уДвери(мир, к);
    }

    static boolean подКрышей(ServerLevel мир, BlockPos к) {
        return мир.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, к).getY() > к.getY() + 1;
    }

    private static boolean уДвери(ServerLevel мир, BlockPos к) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState s = мир.getBlockState(к.relative(d));
            if (!(s.getBlock() instanceof DoorBlock) && !(s.getBlock() instanceof FenceGateBlock) && !(s.getBlock() instanceof TrapDoorBlock)) continue;
            return true;
        }
        return false;
    }

    private static boolean пусто(ServerLevel мир, BlockPos к) {
        return мир.getBlockState(к).getCollisionShape((BlockGetter)мир, к).isEmpty() && мир.getFluidState(к).isEmpty();
    }

    private void следующий(BoryaEntity who) {
        this.кандидаты.removeIf(м -> this.уНеудачи(м.голова()));
        if (this.кандидаты.isEmpty()) {
            this.кончить(String.format(Locale.ROOT, "под крышей мест нет до %d бл, столбов %d, путей %d", 50, this.столбов, this.путей));
            return;
        }
        if (this.путей >= 8) {
            this.кончить(String.format(Locale.ROOT, "до %d ближних не дойти, столбов %d", this.путей, this.столбов));
            return;
        }
        this.пробуем = this.кандидаты.remove(0);
        ++this.путей;
        this.дорога = Thinker.start(who.level(), who.blockPosition(), this.пробуем.встать(), who.body(), 0.0, false);
        this.шаг = Шаг.ПУТЬ;
    }

    private void ждатьДорогу(BoryaEntity who) {
        if (this.дорога == null || !this.дорога.ready()) {
            return;
        }
        Route ответ = this.дорога.answer();
        this.дорога = null;
        if (ответ.reached()) {
            this.нашёл = this.пробуем;
            this.шаг = Шаг.НАШЁЛ;
            McFriend.LOGGER.info("Боря: навес для кровати — {} (столбов {}, путей {})", new Object[]{this.нашёл.словами(), this.столбов, this.путей});
            return;
        }
        McFriend.LOGGER.info("Боря: навес для кровати {} — не дойти: {}", this.пробуем.голова().toShortString(), ответ.why());
        this.неудачи.add(this.пробуем.голова());
        this.следующий(who);
    }

    private boolean уНеудачи(BlockPos где) {
        for (BlockPos н : this.неудачи) {
            if (н.distManhattan((Vec3i)где) > 3) continue;
            return true;
        }
        return false;
    }

    private void кончить(String почему) {
        this.шаг = Шаг.НЕТ;
        this.итог = почему;
        McFriend.LOGGER.info("Боря: навеса для кровати нет — {}", почему);
    }

    private static enum Шаг {
        НЕ_ИЩЕТ,
        КОЛЬЦА,
        ПУТЬ,
        НАШЁЛ,
        НЕТ;

    }

    record Место(BlockPos голова, Direction смотрит, BlockPos встать, boolean вДоме, double даль) {
        BlockPos ноги() {
            return this.голова.relative(this.смотрит.getOpposite());
        }

        String словами() {
            return String.format(Locale.ROOT, "%s%s, %.0f бл от старой, встать %s", this.голова.toShortString(), this.вДоме ? " в доме" : "", this.даль, this.встать.equals(this.голова) ? "на кровать" : "рядом");
        }
    }
}

