/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Carved;
import net.donila.friend.move.Danger;
import net.donila.friend.move.Move;
import net.donila.friend.move.Terrain;
import net.donila.friend.move.Tools;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;

public final class Moves {
    public static final double NO_WAY = 1000000.0;
    public static final double MAX_FALL = 3.0;
    public static final int WATER_FALL = 16;
    public static final double JUMP_HEIGHT = 1.25;
    private static final double SHAFT_DOOR = 40.0;
    private static final int SHAFT_DEPTH = 4;
    public static final double PLACE_COST = 20.0;
    public static final double STEP_OUT_COST = 3.0;
    public static volatile boolean ТЕЧЕНИЕ_ВДОЛЬ_ХОДА = true;
    public static volatile double ДОЛЯ_ТЕЧЕНИЯ = 0.3333333333333333;
    public static volatile boolean ВОДА_ЧИНИТЬ = true;
    private static final double SWEEP_SPEED = 0.07;
    private static final double HALF_CELL = 0.5;
    private static final double CLIMB_UP = 8.5034;
    private static final double CLIMB_DOWN = 6.6667;
    private static final double CLIMB_STEP = 6.0;
    private static final int СТОЛБ_ВВЕРХ = 32;
    private static final int СТОЛБ_ВНИЗ = 48;
    private static final int MAX_JUMP = 4;
    private static final double LONGEST_JUMP = 4.8;
    public static final double AIR_WALK = 0.818;
    public static final double AIR_RUN = 1.1385;
    private static final double TAKEOFF_EDGE = 0.7;
    private static final double LAND_EDGE = 0.7;
    private static final int LOOK_DOWN = 3;
    private static final double JUMP_APEX = 1.2521;
    public static final double REACH = 3.2;
    private static final double HEAD_SLACK = 0.0;
    private static final double SHAKY_COST = 20.0;
    private static final double NARROW_LAND = 20.0;
    private static final double NARROW_STEP = 8.0;
    private static final double RISK_LENGTH = 3.0;
    private static final double RISK_DEPTH = 5.0;
    private static final double DEADLY_DEPTH = 15.0;
    private static final double RISK_COST = 40.0;
    private static final double DEADLY_COST = 120.0;
    private static final double FOOTHOLD = 0.1;
    private static final double REACH_SLACK = 0.25;
    private static final double OPEN_COST = 6.0;
    private static final double SWIM_COST = 5.0;
    private static final double WADE_COST = 8.77;
    private static final double CURRENT = 2.23;
    private static final double ACROSS = 2.94;
    private static final double ALONG_ENOUGH = 0.5;
    private static final double FEAR = 40.0;
    public static final double DETOUR = 30.0;
    public static final double ПОД_СЕБЯ_БЫСТРО = 30.0;
    private static volatile double fear = 40.0;
    private static volatile boolean fearOnEntry = true;
    private static volatile double detour = 30.0;
    private static final double SWIM_UP = 8.43;
    private static final double SWIM_DOWN = 5.5;
    private static final double BANK_COST = 5.0;
    private static final double BANK_LIP = 0.2;
    private static final double BANK_TOP = 1.2;
    private static final double ПОД_СТРУЁЙ = 10.0;
    private static final double WILD_TAX = 2.0;
    private static final double MADE_TAX = 30.0;

    private Moves() {
    }

    public static void from(BlockGetter level, BlockPos at, Body body, List<Move> out) {
        int was = out.size();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Moves.straight(level, at, side, body, out);
        }
        Moves.diagonals(level, at, body, out);
        Moves.parkour(level, at, body, out);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Moves.climb(level, at, side, body, out);
        }
        Moves.ladder(level, at, body, out);
        Moves.swim(level, at, body, out);
        Moves.laying(level, at, body, out);
        Moves.stepOut(level, at, body, out);
        Moves.underfoot(level, at, body, out);
        Moves.dryShaft(level, at, body, out);
        Moves.swept(level, at, out, was);
        Moves.подСтруёйБезРаботы(level, at, body, out, was);
        if (body.fearsWater()) {
            Moves.dry(level, at, out, was);
        }
    }

    private static void подСтруёйБезРаботы(BlockGetter level, BlockPos at, Body body, List<Move> out, int was) {
        if (!(ВОДА_ЧИНИТЬ && out.size() != was && Terrain.wet(level, at) && Terrain.wet(level, at.above()) && Terrain.подСтруёй(level, at, level.getBlockState(at)))) {
            return;
        }
        ArrayList<BlockPos> ломает = new ArrayList<BlockPos>();
        for (int i = out.size() - 1; i >= was; --i) {
            boolean работа;
            Move move = out.get(i);
            Move.Kind вид = move.kind();
            boolean bl = работа = вид == Move.Kind.DIG || вид == Move.Kind.DRY_SHAFT || Moves.placed(move) != null || !move.breaks().isEmpty();
            if (!работа && вид != Move.Kind.JUMP && вид != Move.Kind.DROP) {
                ломает.clear();
                Moves.broken(level, move.from(), move.to(), body.height(), body.width(), вид, ломает);
                boolean bl2 = работа = !ломает.isEmpty();
            }
            if (!работа) continue;
            out.remove(i);
        }
    }

    private static void dryShaft(BlockGetter level, BlockPos at, Body body, List<Move> out) {
        Digging digs = body.digging();
        if (!(digs.allowed() && digs.shaft() && Moves.wet(level, at))) {
            return;
        }
        BlockPos below = at.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
            return;
        }
        Set<BlockPos> walls = Set.copyOf(Moves.shaftWalls(level, at));
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        Set<BlockPos> осушено = Set.of(at.immutable(), at.above().immutable());
        ArrayList<BlockPos> вскопано = new ArrayList<BlockPos>(4);
        double cost = (double)walls.size() * 20.0 + 40.0;
        for (int depth = 1; depth <= 4; ++depth) {
            BlockPos cell = at.below(depth).immutable();
            double dig = Moves.price(new Carved(level, Set.copyOf(вскопано), walls, dirt, осушено), cell, digs);
            if (dig >= 1000000.0) {
                return;
            }
            вскопано.add(cell);
            Carved dug = new Carved(level, Set.copyOf(вскопано), walls, dirt, осушено);
            if (!Terrain.standable(dug, cell, body.height()) || Moves.wet(dug, cell) || Moves.lavaBelow(level, cell)) {
                return;
            }
            cost += dig + (depth > 1 ? body.walkCost() : 0.0);
            if (!Moves.onward(dug, cell, body)) continue;
            out.add(new Move(at, cell, cost, Move.Kind.DRY_SHAFT).breaking(List.copyOf(вскопано)));
            return;
        }
    }

    private static boolean lavaBelow(BlockGetter level, BlockPos cell) {
        for (int down = 1; down <= 2; ++down) {
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    if (!level.getFluidState(cell.offset(dx, -down, dz)).is(FluidTags.LAVA)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean onward(BlockGetter level, BlockPos at, Body body) {
        ArrayList<Move> next = new ArrayList<Move>();
        Moves.from(level, at, body, next);
        for (Move move : next) {
            List<BlockPos> cells;
            if (move.to().getY() > at.getY()) continue;
            if (move.kind() == Move.Kind.JUMP || move.kind() == Move.Kind.DROP || move.kind() == Move.Kind.DRY_SHAFT) {
                cells = move.breaks();
            } else {
                cells = new ArrayList<BlockPos>(3);
                Moves.broken(level, move.from(), move.to(), body.height(), body.width(), move.kind(), cells);
            }
            if (!cells.isEmpty() && !Terrain.standable(new Carved(level, Set.copyOf(cells)), move.to(), body.height())) continue;
            return true;
        }
        return false;
    }

    public static List<BlockPos> shaftWalls(BlockGetter level, BlockPos at) {
        ArrayList<BlockPos> walls = new ArrayList<BlockPos>(13);
        for (int up = -1; up <= 1; ++up) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos cell = at.above(up).relative(side);
                if (level.getFluidState(cell).isEmpty()) continue;
                walls.add(cell.immutable());
            }
        }
        BlockPos roof = at.above(2);
        if (!level.getFluidState(roof).isEmpty()) {
            walls.add(roof.immutable());
        }
        return walls;
    }

    private static void dry(BlockGetter level, BlockPos at, List<Move> out, int was) {
        if (Moves.wet(level, at)) {
            return;
        }
        for (int i = out.size() - 1; i >= was; --i) {
            Move move = out.get(i);
            if (move.kind() != Move.Kind.SWIM && !Moves.wet(level, move.to())) continue;
            if (Terrain.pocket(level, at)) {
                return;
            }
            out.remove(i);
        }
    }

    private static boolean wet(BlockGetter level, BlockPos feet) {
        return level.getFluidState(feet).getType().isSame((Fluid)Fluids.WATER) || level.getFluidState(feet.above()).getType().isSame((Fluid)Fluids.WATER);
    }

    private static void laying(BlockGetter level, BlockPos at, Body body, List<Move> out) {
        Laying laying = body.laying();
        if (!laying.allowed() || laying.state() == null) {
            return;
        }
        if (Moves.canReplace(level, at.below())) {
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            double wet;
            Carved after;
            BlockPos ahead = at.relative(side);
            BlockPos under = ahead.below();
            if (!Moves.canReplace(level, under) || !Moves.canReplace(level, ahead) || !Terrain.standable(after = new Carved(level, Set.of(), Set.of(under.immutable()), laying.state()), ahead, body.height()) || !Moves.headroom(after, at, ahead, body) || (wet = Moves.intoWater(level, at, ahead, body)) >= 1000000.0) continue;
            Moves.offer(out, new Move(at, ahead, body.walkCost() + 20.0 + wet, Move.Kind.BRIDGE));
        }
        if (!body.canJump() || Terrain.wet(level, at)) {
            return;
        }
        BlockPos up = at.above();
        BlockPos over = up.above();
        if (Moves.canReplace(level, at) && Moves.canReplace(level, up) && Moves.canReplace(level, over)) {
            Carved after = new Carved(level, Set.of(), Set.of(at.immutable()), laying.state());
            double wet = Moves.intoWater(level, at, up, body);
            if (Terrain.standable(after, up, body.height()) && wet < 1000000.0) {
                Moves.offer(out, new Move(at, up, body.jumpCost() + 20.0 + wet, Move.Kind.PILLAR));
            }
        }
    }

    private static double intoWater(BlockGetter level, BlockPos from, BlockPos to, Body body) {
        double wet = Moves.wetExtra(level, from, to, body);
        return wet >= 1000000.0 ? 1000000.0 : wet + Moves.entryToll(level, from, to, body);
    }

    private static void stepOut(BlockGetter level, BlockPos at, Body body, List<Move> out) {
        Laying laying = body.laying();
        if (!laying.allowed() || laying.state() == null) {
            return;
        }
        if (!Terrain.wet(level, at) || Terrain.wet(level, at.above())) {
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Move exit;
            Carved after;
            BlockPos cell = at.relative(side);
            BlockPos up = cell.above();
            if (!Terrain.wet(level, cell) || !Moves.canReplace(level, cell) || Terrain.wet(level, up) || Moves.leanOn(level, cell, at) == null || !Terrain.standable(after = new Carved(level, Set.of(), Set.of(cell.immutable()), laying.state()), up, body.height()) || !Terrain.fits(after, at.above(), body.height()) || !Moves.headroom(after, at, up, body) || (exit = Moves.classify(after, at, up, side, body, body.walkCost(), Move.Kind.WALK)) == null) continue;
            out.add(new Move(at, up, exit.cost() + 3.0, Move.Kind.STEP_OUT));
        }
    }

    public static BlockPos leanOn(BlockGetter level, BlockPos cell, BlockPos from) {
        BlockPos below = cell.below();
        if (Moves.leanable(level, below)) {
            return below;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos wall = cell.relative(side);
            if (wall.equals(from) || !Moves.leanable(level, wall)) continue;
            return wall;
        }
        return null;
    }

    private static boolean leanable(BlockGetter level, BlockPos cell) {
        BlockState state = level.getBlockState(cell);
        return !state.canBeReplaced() && !Terrain.unknown(state);
    }

    private static boolean canReplace(BlockGetter level, BlockPos cell) {
        return level.getBlockState(cell).canBeReplaced();
    }

    public static boolean canLayWith(ItemStack stack) {
        Item item;
        if (stack.isEmpty() || !((item = stack.getItem()) instanceof BlockItem)) {
            return false;
        }
        BlockItem item2 = (BlockItem)item;
        Block block = item2.getBlock();
        if (block instanceof FallingBlock) {
            return false;
        }
        return Block.isShapeFullBlock((VoxelShape)block.defaultBlockState().getCollisionShape((BlockGetter)EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
    }

    public static BlockPos placed(Move move) {
        return switch (move.kind()) {
            case Move.Kind.BRIDGE, Move.Kind.STEP_OUT -> move.to().below();
            case Move.Kind.PILLAR -> move.from();
            default -> null;
        };
    }

    private static double слабее(double множитель) {
        return ДОЛЯ_ТЕЧЕНИЯ >= 1.0 ? множитель : 1.0 + (множитель - 1.0) * ДОЛЯ_ТЕЧЕНИЯ;
    }

    private static void swept(BlockGetter level, BlockPos at, List<Move> out, int was) {
        if (ТЕЧЕНИЕ_ВДОЛЬ_ХОДА) {
            return;
        }
        Vec3 flow = Terrain.sweep(level, at);
        if (flow.lengthSqr() < 1.0E-6) {
            return;
        }
        double length = flow.length();
        for (int i = out.size() - 1; i >= was; --i) {
            double dz;
            double dx;
            double way;
            Move move = out.get(i);
            if (move.kind() == Move.Kind.SWIM || (way = Math.sqrt((dx = (double)(move.to().getX() - move.from().getX())) * dx + (dz = (double)(move.to().getZ() - move.from().getZ())) * dz)) < 1.0E-6) continue;
            double across = Math.abs(dx * flow.z - dz * flow.x) / (way * length);
            double ticks = Moves.swimCost(level, at, move.to()) * way;
            double aside = 0.07 * Math.min(1.0, ДОЛЯ_ТЕЧЕНИЯ) * ticks * across;
            if (!(aside > 0.5)) continue;
            out.remove(i);
        }
    }

    private static void swim(BlockGetter level, BlockPos at, Body body, List<Move> out) {
        BlockPos down;
        double scared;
        if (!Terrain.wet(level, at)) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos ahead = at.relative(side);
                if (!Terrain.wet(level, ahead) || Terrain.surface(level, ahead) || !Terrain.fits(level, ahead, body.height()) || !Moves.headroom(level, at, ahead, body)) continue;
                out.add(new Move(at, ahead, Moves.swimCost(level, at, ahead) + (fearOnEntry ? Moves.entryToll(level, at, ahead, body) : fear), Move.Kind.SWIM));
            }
            return;
        }
        BlockPos up = at.above();
        double d = scared = fearOnEntry ? 0.0 : fear;
        if (Terrain.wet(level, up) && Terrain.fits(level, up, body.height()) && !Moves.высоко(level, at, 1, 32)) {
            out.add(new Move(at, up, 8.43 + scared, Move.Kind.SWIM));
        }
        if (Terrain.wet(level, down = at.below()) && Terrain.fits(level, down, body.height()) && !Moves.высоко(level, at, -1, 48)) {
            out.add(new Move(at, down, 5.5 + scared, Move.Kind.SWIM));
        }
    }

    private static boolean высоко(BlockGetter level, BlockPos at, int шаг, int предел) {
        if (!ВОДА_ЧИНИТЬ || level.getFluidState(at).isSource()) {
            return false;
        }
        BlockPos.MutableBlockPos к = at.mutable();
        for (int i = 0; i <= предел; ++i) {
            к.move(0, шаг, 0);
            if (Terrain.wet(level, (BlockPos)к)) continue;
            return false;
        }
        return true;
    }

    private static void ladder(BlockGetter level, BlockPos at, Body body, List<Move> out) {
        BlockPos floor;
        BlockPos down;
        double price;
        if (!Terrain.climbSafe(level, at)) {
            BlockPos below = at.below();
            if (Terrain.climbSafe(level, below) && Terrain.fits(level, below, body.height())) {
                out.add(new Move(at, below, 6.6667, Move.Kind.LADDER));
            }
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos rung = at.relative(side).below();
                if (!Terrain.climbTop(level, rung) || !Terrain.fits(level, rung, body.height()) || !Terrain.fits(level, at.relative(side), body.height())) continue;
                out.add(new Move(at, rung, 12.666699999999999, Move.Kind.LADDER));
            }
            return;
        }
        BlockPos up = at.above();
        if (Terrain.climbSafe(level, up) && Terrain.fits(level, up, body.height())) {
            out.add(new Move(at, up, 8.5034, Move.Kind.LADDER));
        } else if (Terrain.climbSafe(level, up) && body.digging().allowed() && (price = Moves.rungClearing(level, at, up, body)) < 1000000.0) {
            out.add(new Move(at, up, 8.5034 + price, Move.Kind.LADDER));
        }
        if (Terrain.climbTop(level, at) && body.digging().allowed()) {
            Moves.clearedExits(level, at, body, out);
        }
        if ((Terrain.climbSafe(level, down = at.below()) || Terrain.standable(level, down, body.height())) && Terrain.fits(level, down, body.height())) {
            out.add(new Move(at, down, 6.6667, Move.Kind.LADDER));
        } else if (!Terrain.climbable(level, down) && (floor = Moves.letGo(level, at, body)) != null) {
            double wet;
            double d = wet = Terrain.wet(level, floor) ? Moves.intoWater(level, at, floor, body) : 0.0;
            if (wet < 1000000.0) {
                out.add(new Move(at, floor, 6.6667 * (double)(at.getY() - floor.getY()) + wet, Move.Kind.LADDER));
            }
        }
        if (!Terrain.climbTop(level, at)) {
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos onto = up.relative(side);
            if (!Terrain.standable(level, onto, body.height()) || Terrain.climbable(level, onto) || Terrain.footHeight(level, onto) > (double)up.getY() + 0.01 || !Terrain.fits(level, up, body.height())) continue;
            out.add(new Move(at, onto, 14.5034, Move.Kind.LADDER));
        }
    }

    private static void clearedExits(BlockGetter level, BlockPos at, Body body, List<Move> out) {
        BlockPos up = at.above();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Carved after;
            BlockPos cell;
            BlockPos onto = up.relative(side);
            if (Terrain.climbable(level, onto)) continue;
            ArrayList<BlockPos> blocked = new ArrayList<BlockPos>(4);
            Moves.rungBlocked(level, at, up, onto, body.height(), blocked);
            if (blocked.isEmpty()) continue;
            double price = 0.0;
            Iterator iterator = blocked.iterator();
            while (iterator.hasNext() && !((price += Moves.price(level, cell = (BlockPos)iterator.next(), body.digging())) >= 1000000.0)) {
            }
            if ((price += Moves.fallen(level, blocked, body.digging())) >= 1000000.0 || !Terrain.standable(after = new Carved(level, Set.copyOf(blocked), Set.of(), null), onto, body.height()) || Terrain.footHeight(after, onto) > (double)up.getY() + 0.01 || !Terrain.fits(after, up, body.height())) continue;
            out.add(new Move(at, onto, 14.5034 + price, Move.Kind.LADDER));
        }
    }

    private static double rungClearing(BlockGetter level, BlockPos at, BlockPos to, Body body) {
        ArrayList<BlockPos> blocked = new ArrayList<BlockPos>(3);
        Moves.rungBlocked(level, at, to, to, body.height(), blocked);
        double price = 0.0;
        for (BlockPos cell : blocked) {
            if (!((price += Moves.price(level, cell, body.digging())) >= 1000000.0)) continue;
            return 1000000.0;
        }
        return price + Moves.fallen(level, blocked, body.digging());
    }

    static void rungBlocked(BlockGetter level, BlockPos from, BlockPos through, BlockPos to, double height, List<BlockPos> out) {
        if (to.getY() < from.getY()) {
            return;
        }
        ArrayList<BlockPos> found = new ArrayList<BlockPos>(4);
        double top = (double)to.getY() + height;
        Moves.column(level, to, to.getY(), top, found);
        if (to.getY() > from.getY()) {
            Moves.column(level, from, from.getY(), top, found);
            if (!through.equals(to) && !through.equals(from)) {
                Moves.column(level, through, through.getY(), top, found);
            }
        }
        for (BlockPos cell : found) {
            if (Terrain.climbable(level, cell) || out.contains(cell)) continue;
            out.add(cell);
        }
    }

    public static double rungFloor(BlockGetter level, BlockPos to) {
        if (Terrain.climbable(level, to) || Terrain.wet(level, to)) {
            return to.getY();
        }
        return Math.max((double)to.getY(), Terrain.footHeight(level, to));
    }

    private static BlockPos letGo(BlockGetter level, BlockPos at, Body body) {
        for (int depth = 1; depth <= 3; ++depth) {
            BlockPos feet = at.below(depth);
            if (!Terrain.fits(level, feet, body.height())) {
                return null;
            }
            if (!Terrain.standable(level, feet, body.height()) && !Terrain.wet(level, feet)) continue;
            return feet;
        }
        return null;
    }

    public static double jumpTicks(double rise) {
        return Moves.riseTicks(1.2521) + Moves.fallTicks(1.2521 - rise);
    }

    private static double airSteps(double ticks, double rise) {
        if (rise > 0.0) {
            return ticks;
        }
        return Math.ceil(ticks);
    }

    public static double riseTicks(double blocks) {
        if (blocks <= 0.0) {
            return 0.0;
        }
        double left = blocks;
        for (int ticks = 1; ticks <= 20; ++ticks) {
            double perTick = -3.92 + 4.34 * Math.pow(0.98, ticks - 1);
            if (perTick <= 0.0) {
                return ticks - 1;
            }
            if (left <= perTick) {
                return (double)(ticks - 1) + left / perTick;
            }
            left -= perTick;
        }
        return 20.0;
    }

    private static void parkour(BlockGetter level, BlockPos at, Body body, List<Move> out) {
        if (!body.canJump()) {
            return;
        }
        boolean открыто = Moves.openAllAround(level, at, body);
        if (открыто && !body.hops()) {
            return;
        }
        if (Terrain.climbable(level, at)) {
            return;
        }
        if (Terrain.wet(level, at)) {
            return;
        }
        if (Terrain.slippery(level, at)) {
            return;
        }
        double takeoff = Terrain.footHeight(level, at);
        ArrayList<BlockPos> blocked = new ArrayList<BlockPos>(4);
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) < 2 || Math.sqrt(dx * dx + dz * dz) > 4.8) continue;
                BlockPos column = at.offset(dx, 0, dz);
                int было = out.size();
                Moves.land(level, at, column, takeoff, body, blocked, out);
                if (!открыто) continue;
                for (int i = out.size() - 1; i >= было; --i) {
                    Move скачок = out.get(i);
                    if (скачок.kind() == Move.Kind.JUMP && !(Math.abs(Terrain.footHeight(level, скачок.to()) - takeoff) > 0.001)) continue;
                    out.remove(i);
                }
            }
        }
    }

    private static boolean openAllAround(BlockGetter level, BlockPos at, Body body) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (Terrain.standable(level, at.relative(side), body.height())) continue;
            return false;
        }
        return true;
    }

    private static boolean reachable(BlockPos at, BlockPos cell, Body body) {
        double dx = cell.getX() - at.getX();
        double dz = cell.getZ() - at.getZ();
        double dy = (double)cell.getY() + 0.5 - ((double)at.getY() + body.height() * 0.9);
        return dx * dx + dy * dy + dz * dz <= 10.240000000000002;
    }

    public static void corridor(BlockGetter level, BlockPos at, BlockPos landing, double height, double width, List<BlockPos> out) {
        Moves.sweep(level, at, landing, height, width, true, out);
    }

    public static void slide(BlockGetter level, BlockPos at, BlockPos landing, double height, double width, List<BlockPos> out) {
        Moves.sweep(level, at, landing, height, width, false, out);
    }

    private static void sweep(BlockGetter level, BlockPos at, BlockPos landing, double height, double width, boolean rising, List<BlockPos> out) {
        double low = Terrain.footHeight(level, at);
        double halfWidth = width / 2.0;
        double fromX = (double)at.getX() + 0.5;
        double fromZ = (double)at.getZ() + 0.5;
        double dx = (double)landing.getX() + 0.5 - fromX;
        double dz = (double)landing.getZ() + 0.5 - fromZ;
        double length = Math.sqrt(dx * dx + dz * dz);
        int steps = Math.max(1, (int)Math.ceil(length / 0.25));
        double landFloor = Terrain.footHeight(level, landing);
        double totalDrop = Math.max(0.0, low - landFloor);
        double totalTicks = rising ? 0.0 : Moves.fallTicks(totalDrop);
        long[] seen = new long[64];
        double[] lows = new double[64];
        double[] firsts = new double[64];
        double[] highs = new double[64];
        int seenCount = 0;
        double[] arcs = new double[64];
        boolean hazards = rising && landFloor < low - 0.01;
        double jumpTotal = hazards ? Math.ceil(Moves.jumpTicks(landFloor - low)) : 0.0;
        double jumpUp = hazards ? Moves.riseTicks(1.2521) : 0.0;
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
        for (int i = 0; i <= steps; ++i) {
            double part = (double)i / (double)steps;
            double cx = fromX + dx * part;
            double cz = fromZ + dz * part;
            double hereFloor = totalTicks <= 0.0 ? low : low - Moves.fallAfter(part * totalTicks);
            double top = hereFloor + height + (rising ? 1.2521 : 0.0);
            int fromCellX = (int)Math.floor(cx - halfWidth);
            int toCellX = (int)Math.floor(cx + halfWidth);
            int fromCellZ = (int)Math.floor(cz - halfWidth);
            int toCellZ = (int)Math.floor(cz + halfWidth);
            for (int x = fromCellX; x <= toCellX; ++x) {
                for (int z = fromCellZ; z <= toCellZ; ++z) {
                    double ticks;
                    long key = (long)x << 32 ^ (long)z & 0xFFFFFFFFL;
                    int known = -1;
                    for (int k = 0; k < seenCount; ++k) {
                        if (seen[k] != key) continue;
                        known = k;
                        break;
                    }
                    boolean overLanding = x == landing.getX() && z == landing.getZ();
                    double bottom = overLanding ? landFloor : hereFloor;
                    double ceiling = overLanding && !rising ? low + height : top;
                    double arc = bottom;
                    if (hazards && !overLanding && (ticks = Math.min(1.0, part + 1.0 / (double)steps) * jumpTotal) > jumpUp) {
                        arc = Math.min(bottom, Math.max(landFloor, low + 1.2521 - Moves.fallAfter(ticks - jumpUp)));
                    }
                    if (known >= 0) {
                        lows[known] = Math.min(lows[known], bottom);
                        arcs[known] = Math.min(arcs[known], arc);
                        continue;
                    }
                    if (seenCount < seen.length) {
                        seen[seenCount] = key;
                        lows[seenCount] = bottom;
                        firsts[seenCount] = bottom;
                        highs[seenCount] = ceiling;
                        arcs[seenCount] = arc;
                        ++seenCount;
                        continue;
                    }
                    Moves.intruders(level, x, z, bottom, bottom, ceiling, low, probe, out);
                }
            }
        }
        for (int k = 0; k < seenCount; ++k) {
            Moves.intruders(level, (int)(seen[k] >> 32), (int)(seen[k] & 0xFFFFFFFFL), lows[k], firsts[k], highs[k], low, probe, out);
            if (!hazards || !(arcs[k] < lows[k] - 0.01)) continue;
            int x = (int)(seen[k] >> 32);
            int z = (int)(seen[k] & 0xFFFFFFFFL);
            for (int y = (int)Math.floor(arcs[k]); y < (int)Math.floor(lows[k]); ++y) {
                probe.set(x, y, z);
                if (!Terrain.ранит(level, (BlockPos)probe) || !(Terrain.top(level, (BlockPos)probe) <= 0.0) && !((double)y + Terrain.top(level, (BlockPos)probe) > arcs[k] + 0.01)) continue;
                out.add(probe.immutable());
            }
        }
    }

    private static void intruders(BlockGetter level, int x, int z, double bottom, double first, double ceiling, double low, BlockPos.MutableBlockPos probe, List<BlockPos> out) {
        for (int y = (int)Math.floor(bottom); y <= (int)Math.floor(ceiling); ++y) {
            probe.set(x, y, z);
            if (Terrain.intrudes(level, (BlockPos)probe, first, ceiling)) {
                out.add(probe.immutable());
                continue;
            }
            if (!(bottom < first) || !Terrain.intrudes(level, (BlockPos)probe, bottom, ceiling) || !((double)y + Terrain.top(level, (BlockPos)probe) < low - 0.01)) continue;
            out.add(probe.immutable());
        }
    }

    public static double clearing(BlockGetter level, BlockPos at, BlockPos landing, Body body) {
        return Moves.clearing(level, at, landing, body, true);
    }

    public static double clearing(BlockGetter level, BlockPos at, BlockPos landing, Body body, boolean rising) {
        return Moves.clearing(level, at, landing, body, rising, new ArrayList<BlockPos>(4));
    }

    public static double clearing(BlockGetter level, BlockPos at, BlockPos landing, Body body, boolean rising, List<BlockPos> blocked) {
        blocked.clear();
        if (rising) {
            Moves.corridor(level, at, landing, body.height(), body.width(), blocked);
        } else {
            Moves.slide(level, at, landing, body.height(), body.width(), blocked);
        }
        if (blocked.isEmpty()) {
            return 0.0;
        }
        Digging digs = body.digging();
        if (!digs.allowed()) {
            return 1000000.0;
        }
        double price = 0.0;
        for (BlockPos cell : blocked) {
            if (!Moves.reachable(at, cell, body)) {
                return 1000000.0;
            }
            double ticks = Moves.price(level, cell, digs);
            if (ticks >= 1000000.0) {
                return 1000000.0;
            }
            price += ticks;
        }
        return price + Moves.fallen(level, blocked, digs);
    }

    private static void land(BlockGetter level, BlockPos at, BlockPos column, double takeoff, Body body, List<BlockPos> blocked, List<Move> out) {
        Move leap = null;
        boolean needLeap = true;
        boolean needSlip = true;
        int known = 0;
        for (int dy = 1; dy >= -3 && (needLeap || needSlip); --dy) {
            Move slip;
            BlockPos cell = new BlockPos(column.getX(), column.getY() + dy, column.getZ());
            if (!Terrain.standable(level, cell, body.height())) continue;
            known |= 1 << 1 - dy;
            if (Terrain.door(level, cell) || Terrain.shutGate(level, cell) || Terrain.climbable(level, cell)) continue;
            double rise = Terrain.footHeight(level, cell) - takeoff;
            if (needLeap && (leap = Moves.flight(level, at, cell, takeoff, rise, body, true, blocked)) != null) {
                out.add(leap);
                needLeap = false;
            }
            if (!needSlip || !(-rise > body.stepHeight()) || (slip = Moves.flight(level, at, cell, takeoff, rise, body, false, blocked)) == null) continue;
            if (leap == null || !slip.to().equals(leap.to()) || slip.cost() < leap.cost()) {
                out.add(slip);
            }
            needSlip = false;
        }
        if ((needLeap || needSlip) && body.digging().allowed()) {
            Moves.carved(level, at, column, takeoff, body, needLeap, needSlip, known, out);
        }
    }

    private static void carved(BlockGetter level, BlockPos at, BlockPos column, double takeoff, Body body, boolean needLeap, boolean needSlip, int known, List<Move> out) {
        for (int dy = 1; dy >= -3; --dy) {
            BlockPos cell = new BlockPos(column.getX(), column.getY() + dy, column.getZ());
            if ((known & 1 << 1 - dy) != 0) {
                return;
            }
            if (!Terrain.supported(level, cell)) continue;
            if (Terrain.door(level, cell) || Terrain.shutGate(level, cell) || Terrain.climbable(level, cell)) {
                return;
            }
            ArrayList<BlockPos> lift = new ArrayList<BlockPos>(3);
            Moves.column(level, cell, cell.getY(), (double)cell.getY() + body.height(), lift);
            if (lift.isEmpty()) {
                return;
            }
            double toll = 0.0;
            for (BlockPos each : lift) {
                if (!Moves.reachable(at, each, body)) {
                    return;
                }
                double ticks = Moves.price(level, each, body.digging());
                if (ticks >= 1000000.0) {
                    return;
                }
                toll += ticks;
            }
            if ((toll += Moves.fallen(level, lift, body.digging())) >= 1000000.0) {
                return;
            }
            Carved after = new Carved(level, Set.copyOf(lift));
            if (!Terrain.standable(after, cell, body.height())) {
                return;
            }
            double rise = Terrain.footHeight(after, cell) - takeoff;
            if (needLeap) {
                Moves.dug(out, Moves.flight(after, at, cell, takeoff, rise, body, true, new ArrayList<BlockPos>(4)), toll, lift);
            }
            if (needSlip && -rise > body.stepHeight()) {
                Moves.dug(out, Moves.flight(after, at, cell, takeoff, rise, body, false, new ArrayList<BlockPos>(4)), toll, lift);
            }
            return;
        }
    }

    private static void dug(List<Move> out, Move move, double toll, List<BlockPos> lift) {
        if (move == null) {
            return;
        }
        ArrayList<BlockPos> all = new ArrayList<BlockPos>(move.breaks());
        all.addAll(lift);
        out.add(new Move(move.from(), move.to(), move.cost() + toll, move.kind()).breaking(all));
    }

    private static Move flight(BlockGetter level, BlockPos at, BlockPos cell, double takeoff, double rise, Body body, boolean rising, List<BlockPos> blocked) {
        double overhead;
        double reach;
        double speed;
        if (rising && Terrain.slippery(level, cell)) {
            return null;
        }
        double aside = cell.getX() - at.getX();
        double ahead = cell.getZ() - at.getZ();
        double travel = Math.sqrt(aside * aside + ahead * ahead);
        double air = rising ? Moves.jumpTicks(rise) : Moves.fallTicks(-rise);
        double d = speed = rising ? Moves.airSpeed(body) : 1.0 / body.walkCost();
        reach = rising ? (body.honest() ? Moves.honestReach(level, at, cell, rise, travel, body) : Moves.maxReach(rise, body)) : speed * air + 0.7 + 0.7;
        if (travel > reach) {
            return null;
        }
        if (Terrain.wet(level, cell) && travel > 1.5) {
            return null;
        }
        if (!Terrain.wet(level, cell)) {
            double d3 = -rise;
            double d4 = rising ? 1.25 : 0.0;
            if (d3 + d4 > 3.0) {
                return null;
            }
        }
        if ((overhead = Moves.clearing(level, at, cell, body, rising, blocked)) >= 1000000.0) {
            return null;
        }
        double ground = Math.max(0.0, travel - speed * air);
        double entry = Moves.entryToll(level, at, cell, body);
        return new Move(at, cell, air + ground * body.walkCost() + overhead + Moves.risky(level, at, cell, travel, takeoff) + Moves.shaky(level, cell) + entry, rising ? Move.Kind.JUMP : Move.Kind.DROP).breaking(blocked);
    }

    private static double shaky(BlockGetter level, BlockPos landing) {
        BlockPos under = Terrain.support(level, landing);
        if (Terrain.uneven(level, under) || Terrain.uneven(level, landing)) {
            return 20.0;
        }
        return Terrain.narrow(level, under) || Terrain.narrow(level, landing) ? 20.0 : 0.0;
    }

    private static double perch(BlockGetter level, BlockPos to) {
        BlockPos under = Terrain.support(level, to);
        return Terrain.narrow(level, under) || Terrain.narrow(level, to) ? 8.0 : 0.0;
    }

    private static double risky(BlockGetter level, BlockPos at, BlockPos landing, double travel, double takeoff) {
        if (travel < 3.0) {
            return 0.0;
        }
        double fromX = (double)at.getX() + 0.5;
        double fromZ = (double)at.getZ() + 0.5;
        double dx = (double)landing.getX() + 0.5 - fromX;
        double dz = (double)landing.getZ() + 0.5 - fromZ;
        double worst = 0.0;
        int steps = Math.max(2, (int)Math.ceil(travel * 2.0));
        int wasX = Integer.MIN_VALUE;
        int wasZ = Integer.MIN_VALUE;
        for (int i = 1; i < steps; ++i) {
            double part = (double)i / (double)steps;
            BlockPos column = new BlockPos((int)Math.floor(fromX + dx * part), at.getY(), (int)Math.floor(fromZ + dz * part));
            if (column.getX() == wasX && column.getZ() == wasZ) continue;
            wasX = column.getX();
            wasZ = column.getZ();
            if (column.getX() == at.getX() && column.getZ() == at.getZ() || column.getX() == landing.getX() && column.getZ() == landing.getZ()) continue;
            worst = Math.max(worst, Moves.depth(level, column, takeoff));
        }
        if (worst >= 15.0) {
            return 120.0;
        }
        return worst >= 5.0 ? 40.0 : 0.0;
    }

    private static double depth(BlockGetter level, BlockPos column, double from) {
        for (int drop = 0; drop <= 16; ++drop) {
            BlockPos cell = new BlockPos(column.getX(), (int)Math.floor(from) - drop, column.getZ());
            if (Terrain.passable(level, cell)) continue;
            return Math.max(0.0, from - ((double)cell.getY() + 1.0));
        }
        return 15.0;
    }

    private static double maxReach(double rise, Body body) {
        if (rise > 1.25) {
            return 0.0;
        }
        return Moves.airSpeed(body) * Moves.airSteps(Moves.jumpTicks(rise), rise) + 0.7 + 0.7 - 0.25;
    }

    public static double airSpeed(Body body) {
        return body.airKeep() / body.walkCost();
    }

    private static double honestReach(BlockGetter level, BlockPos at, BlockPos cell, double rise, double travel, Body body) {
        if (rise > 1.25) {
            return 0.0;
        }
        double half = body.width() / 2.0;
        double ux = (double)(cell.getX() - at.getX()) / travel;
        double uz = (double)(cell.getZ() - at.getZ()) / travel;
        double takeoff = Terrain.footingReach(level, at, ux, uz);
        double landing = Terrain.footingReach(level, cell, -ux, -uz);
        return Moves.airSpeed(body) * Moves.airSteps(Moves.jumpTicks(rise), rise) + Math.max(0.0, takeoff + half - 0.1) + Math.max(0.0, landing + half - 0.1) - 0.25;
    }

    private static void straight(BlockGetter level, BlockPos at, Direction side, Body body, List<Move> out) {
        BlockPos ahead = at.relative(side);
        if (Terrain.climbSafe(level, at) || Terrain.climbSafe(level, ahead)) {
            Moves.rungStep(level, at, ahead, side, body, out);
            return;
        }
        if (Terrain.door(level, ahead) || Terrain.door(level, at) || Terrain.shutGate(level, ahead) || Terrain.shutGate(level, at)) {
            if (!Moves.door(level, at, ahead, side, body, out)) {
                Moves.descend(level, at, ahead, side, body, out);
                Moves.dig(level, at, ahead, side, body, out);
                Moves.stair(level, at, ahead, side, body, out);
            }
            return;
        }
        if (Terrain.standable(level, ahead, body.height()) && Moves.headroom(level, at, ahead, body)) {
            Moves.offer(out, Moves.classify(level, at, ahead, side, body, body.walkCost(), Move.Kind.WALK));
            Moves.stair(level, at, ahead, side, body, out);
            return;
        }
        BlockPos up = ahead.above();
        if (Terrain.standable(level, up, body.height()) && Terrain.fits(level, at.above(), body.height())) {
            Move step;
            if (Terrain.door(level, up) || Terrain.shutGate(level, up)) {
                Moves.door(level, at, up, side, body, out);
                return;
            }
            Move move = step = Moves.headroom(level, at, up, body) ? Moves.classify(level, at, up, side, body, body.walkCost(), Move.Kind.WALK) : null;
            if (step != null) {
                out.add(step);
            }
        }
        if (Terrain.fits(level, ahead, body.height())) {
            Moves.descend(level, at, ahead, side, body, out);
            return;
        }
        Moves.dig(level, at, ahead, side, body, out);
        Moves.stair(level, at, ahead, side, body, out);
    }

    private static boolean door(BlockGetter level, BlockPos at, BlockPos ahead, Direction side, Body body, List<Move> out) {
        boolean mechAhead = Terrain.mechNear(level, ahead);
        boolean mechAt = Terrain.mechNear(level, at);
        double toll = Moves.doorToll(level, at, at.relative(side.getOpposite()), side, false, body.width()) + Moves.doorToll(level, ahead, at, side, true, body.width());
        if (toll >= 1000000.0) {
            return false;
        }
        BlockGetter room = level;
        if (mechAhead || mechAt) {
            HashSet<BlockPos> off = new HashSet<BlockPos>(4);
            if (mechAhead) {
                off.add(ahead);
                off.add(ahead.above());
            }
            if (mechAt) {
                off.add(at);
                off.add(at.above());
            }
            room = new Carved(level, off);
        }
        if (!Terrain.standable(room, ahead, body.height()) || !Moves.headroom(room, at, ahead, body)) {
            return false;
        }
        double bank = Moves.bankToll(level, at, ahead);
        if (bank >= 1000000.0) {
            return false;
        }
        if (bank == 0.0 && Math.abs(Moves.rise(level, at, ahead)) > body.stepHeight()) {
            return false;
        }
        out.add(new Move(at, ahead, body.walkCost() + toll + bank, Move.Kind.DOOR));
        return true;
    }

    private static double doorToll(BlockGetter level, BlockPos cell, BlockPos from, Direction side, boolean entering, double width) {
        if (Terrain.shutGate(level, cell)) {
            return entering ? 6.0 : 0.0;
        }
        if (!Terrain.door(level, cell)) {
            return 0.0;
        }
        if (!Terrain.doorBars(level, cell, side, entering, width)) {
            return 0.0;
        }
        BlockPos mech = Terrain.mechPos(level, cell, from);
        if (mech != null) {
            if (Terrain.plate(level.getBlockState(mech))) {
                return 0.0;
            }
            return 6.0;
        }
        BlockState state = level.getBlockState(cell);
        if (!Terrain.openableDoor(state) || !Terrain.shut(state)) {
            return 1000000.0;
        }
        return 6.0;
    }

    public static void setFear(double ticks) {
        fear = ticks;
    }

    public static void setFearOnEntry(boolean once) {
        fearOnEntry = once;
    }

    public static void setDetour(double blocks) {
        detour = blocks;
    }

    public static void resetFear() {
        fear = 40.0;
        fearOnEntry = true;
        detour = 30.0;
    }

    private static double entryToll(BlockGetter level, BlockPos from, BlockPos to, Body body) {
        if (!fearOnEntry || Terrain.wet(level, from) || !Terrain.wet(level, to)) {
            return 0.0;
        }
        return detour * body.walkCost();
    }

    private static double swimCost(BlockGetter level, BlockPos from, BlockPos to) {
        double dz;
        if (ТЕЧЕНИЕ_ВДОЛЬ_ХОДА) {
            boolean глубоко = Terrain.wet(level, to.below());
            double своя = глубоко ? 5.0 : 8.77;
            Vec3 ток = Terrain.sweep(level, from).add(Terrain.sweep(level, to));
            double ddx = to.getX() - from.getX();
            double ddz = to.getZ() - from.getZ();
            double путь = Math.sqrt(ddx * ddx + ddz * ddz);
            if (ток.lengthSqr() < 1.0E-6 || путь < 1.0E-6) {
                return своя;
            }
            double вдоль = (ddx * ток.x + ddz * ток.z) / (путь * ток.length());
            double k = ДОЛЯ_ТЕЧЕНИЯ * 0.014 / (глубоко ? 0.02 : 0.0114);
            return своя / Math.max(0.2, 1.0 + k * вдоль);
        }
        Vec3 flow = Terrain.sweep(level, to);
        if (flow.lengthSqr() < 1.0E-6) {
            return Terrain.wet(level, to.below()) ? 5.0 : 8.77;
        }
        double dx = to.getX() - from.getX();
        double way = Math.sqrt(dx * dx + (dz = (double)(to.getZ() - from.getZ())) * dz);
        if (way < 1.0E-6) {
            return 5.0 * Moves.слабее(2.23);
        }
        double cos = (dx * flow.x + dz * flow.z) / (way * flow.length());
        return 5.0 * Moves.слабее(Math.abs(cos) >= 0.5 ? 2.23 : 2.94);
    }

    private static double wetExtra(BlockGetter level, BlockPos from, BlockPos to, Body body) {
        boolean here = Terrain.wet(level, from);
        boolean there = Terrain.wet(level, to);
        if (!here && !there) {
            return 0.0;
        }
        if (fearOnEntry) {
            double honest = Moves.swimCost(level, from, to) - body.walkCost();
            if (honest >= 1000000.0) {
                return 1000000.0;
            }
            return (here && there ? honest : honest / 2.0) + Moves.подСтрую(level, to);
        }
        double dearer = Moves.swimCost(level, from, to) + fear - body.walkCost();
        if (dearer >= 1000000.0) {
            return 1000000.0;
        }
        if (here && there) {
            return dearer + Moves.подСтрую(level, to);
        }
        return dearer / 2.0 + Moves.подСтрую(level, to);
    }

    private static double подСтрую(BlockGetter level, BlockPos to) {
        return ВОДА_ЧИНИТЬ && Terrain.wet(level, to) && Terrain.wet(level, to.above()) && !Terrain.wet(level, to.below()) ? 10.0 : 0.0;
    }

    private static double bankToll(BlockGetter level, BlockPos from, BlockPos to) {
        if (!Terrain.wet(level, from) || Terrain.wet(level, to)) {
            return 0.0;
        }
        double rise = Terrain.footHeight(level, to) - Terrain.footHeight(level, from);
        if (rise <= 0.2) {
            return 5.0;
        }
        return rise <= 1.2 ? 5.0 : 1000000.0;
    }

    private static boolean trapped(BlockGetter level, BlockPos from, BlockPos to) {
        return Moves.bankToll(level, from, to) >= 1000000.0;
    }

    private static void rungStep(BlockGetter level, BlockPos at, BlockPos ahead, Direction side, Body body, List<Move> out) {
        if (Terrain.climbSafe(level, at) && !Terrain.climbTop(level, at) && !Terrain.climbFoot(level, at)) {
            return;
        }
        if (!Terrain.standable(level, ahead, body.height()) || !Moves.headroom(level, at, ahead, body)) {
            return;
        }
        if (Math.abs(Moves.rise(level, at, ahead)) > body.stepHeight()) {
            return;
        }
        out.add(new Move(at, ahead, body.walkCost() + 6.0 + Moves.perch(level, ahead), Move.Kind.LADDER));
    }

    private static void descend(BlockGetter level, BlockPos at, BlockPos ahead, Direction side, Body body, List<Move> out) {
        for (int depth = 1; depth <= 16; ++depth) {
            BlockPos below = ahead.below(depth);
            BlockState state = level.getBlockState(below);
            if (Terrain.standable(level, below, body.height(), state)) {
                if ((double)depth > 3.0 && !Terrain.wet(state)) {
                    return;
                }
                if (Moves.headroom(level, at, below, body)) {
                    Moves.offer(out, Moves.classify(level, at, below, side, body, body.walkCost(), Move.Kind.WALK));
                }
                return;
            }
            if (Terrain.passable(level, below, state)) continue;
            return;
        }
    }

    private static void column(BlockGetter level, BlockPos at, double low, double high, List<BlockPos> out) {
        for (int y = (int)Math.floor(low); y <= (int)Math.floor(high); ++y) {
            BlockPos cell = new BlockPos(at.getX(), y, at.getZ());
            if (!Terrain.intrudes(level, cell, low, high)) continue;
            out.add(cell);
        }
        Moves.twins(level, out);
    }

    private static void twins(BlockGetter level, List<BlockPos> out) {
        for (int i = out.size() - 1; i >= 0; --i) {
            BlockPos twin = Terrain.doorTwin(level, out.get(i));
            if (twin == null || out.contains(twin)) continue;
            out.add(twin);
        }
    }

    private static double clearing(BlockGetter level, BlockPos at, double low, double high, Digging digs) {
        ArrayList<BlockPos> blocked = new ArrayList<BlockPos>(3);
        Moves.column(level, at, low, high, blocked);
        double price = 0.0;
        for (BlockPos cell : blocked) {
            BlockPos twin = Terrain.doorTwin(level, cell);
            if (twin != null && blocked.indexOf(twin) < blocked.indexOf(cell)) continue;
            double ticks = Moves.price(level, cell, digs);
            if (ticks >= 1000000.0) {
                return 1000000.0;
            }
            price += ticks;
        }
        return price + Moves.fallen(level, blocked, digs);
    }

    private static double price(BlockGetter level, BlockPos cell, Digging digs) {
        BlockState state = level.getBlockState(cell);
        if (Terrain.leaky(level, cell, state)) {
            return 1000000.0;
        }
        if (!digs.lets(cell, state)) {
            return 1000000.0;
        }
        double ticks = Breaking.ticks(level, cell, state, digs.kit().best(state), digs.mining(), digs.haste(), true);
        return ticks >= 1000000.0 ? ticks : ticks + Moves.tax(state);
    }

    private static double fallen(BlockGetter level, List<BlockPos> cells, Digging digs) {
        double price = 0.0;
        for (BlockPos cell : cells) {
            BlockState state;
            BlockPos up = cell.above();
            if (cells.contains(up)) continue;
            for (int i = 0; i < 32 && (state = level.getBlockState(up)).getBlock() instanceof FallingBlock; ++i) {
                if (!digs.lets(up, state)) {
                    return 1000000.0;
                }
                double ticks = Breaking.ticks(level, up, state, digs.kit().best(state), digs.mining(), digs.haste(), true);
                if (ticks >= 1000000.0) {
                    return 1000000.0;
                }
                price += ticks + Moves.tax(state);
                up = up.above();
            }
        }
        return price;
    }

    private static double tax(BlockState state) {
        if (state.getBlock().builtInRegistryHolder().is(BlockTags.BASE_STONE_OVERWORLD) || state.getBlock().builtInRegistryHolder().is(BlockTags.BASE_STONE_NETHER) || state.getBlock().builtInRegistryHolder().is(BlockTags.STONE_ORE_REPLACEABLES) || state.getBlock().builtInRegistryHolder().is(BlockTags.DEEPSLATE_ORE_REPLACEABLES) || state.getBlock().builtInRegistryHolder().is(BlockTags.DIRT) || state.getBlock().builtInRegistryHolder().is(BlockTags.SAND) || state.getBlock().builtInRegistryHolder().is(BlockTags.SNOW) || state.getBlock().builtInRegistryHolder().is(BlockTags.TERRACOTTA) || state.getBlock().builtInRegistryHolder().is(BlockTags.LEAVES) || (state.getBlock() == Blocks.GRAVEL)) {
            return 2.0;
        }
        if (state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.COAL) || state.getBlock().builtInRegistryHolder().is(BlockTags.IRON_ORES) || state.getBlock().builtInRegistryHolder().is(BlockTags.COPPER_ORES) || state.getBlock().builtInRegistryHolder().is(BlockTags.GOLD_ORES) || state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.REDSTONE) || state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.LAPIS) || state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.DIAMOND) || state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.EMERALD)) {
            return 2.0;
        }
        return 30.0;
    }

    public static void broken(BlockGetter level, BlockPos from, BlockPos to, double height, List<BlockPos> out) {
        Moves.broken(level, from, to, height, 0.6, Move.Kind.WALK, out);
    }

    public static void broken(BlockGetter level, BlockPos from, BlockPos to, double height, double width, Move.Kind kind, List<BlockPos> out) {
        if (kind == Move.Kind.DRY_SHAFT) {
            if (level.getBlockState(from).isAir() && level.getBlockState(from.above()).isAir()) {
                BlockPos cell = from.below();
                while (cell.getY() >= to.getY()) {
                    if (!level.getBlockState(cell).getCollisionShape(level, cell).isEmpty()) {
                        out.add(cell);
                        break;
                    }
                    cell = cell.below();
                }
            }
            return;
        }
        if (kind == Move.Kind.DOOR) {
            return;
        }
        if (kind == Move.Kind.LADDER) {
            Moves.rungBlocked(level, from, from, to, height, out);
            return;
        }
        if (kind == Move.Kind.JUMP || kind == Move.Kind.DROP) {
            if (kind == Move.Kind.JUMP) {
                Moves.corridor(level, from, to, height, width, out);
            } else {
                Moves.slide(level, from, to, height, width, out);
            }
            Moves.landing(level, to, height, out);
            return;
        }
        if (to.getY() < from.getY()) {
            Moves.column(level, to, Terrain.footHeight(level, to), Terrain.footHeight(level, from) + height, out);
            return;
        }
        double floor = Terrain.footHeight(level, to);
        Moves.column(level, to, floor, floor + height, out);
        if (to.getY() > from.getY()) {
            Moves.column(level, from, floor, floor + height, out);
        }
    }

    private static void landing(BlockGetter level, BlockPos to, double height, List<BlockPos> out) {
        BlockGetter after;
        if (Terrain.door(level, to) || Terrain.shutGate(level, to) || Terrain.climbable(level, to)) {
            return;
        }
        Object object = after = out.isEmpty() ? level : new Carved(level, Set.copyOf(out));
        if (Terrain.standable(after, to, height)) {
            return;
        }
        ArrayList<BlockPos> lift = new ArrayList<BlockPos>(3);
        Moves.column(after, to, to.getY(), (double)to.getY() + height, lift);
        for (BlockPos each : lift) {
            if (out.contains(each)) continue;
            out.add(each);
        }
    }

    private static void climb(BlockGetter level, BlockPos at, Direction side, Body body, List<Move> out) {
        double head;
        Digging digs = body.digging();
        if (!digs.allowed()) {
            return;
        }
        if (Terrain.climbable(level, at)) {
            return;
        }
        BlockPos ahead = at.relative(side);
        BlockPos up = ahead.above();
        if (!Terrain.supported(level, up)) {
            return;
        }
        double floor = Terrain.footHeight(level, up);
        double price = Moves.clearing(level, at, floor, head = floor + body.height(), digs);
        if (price >= 1000000.0) {
            return;
        }
        double there = Moves.clearing(level, up, floor, head, digs);
        if (there >= 1000000.0) {
            return;
        }
        if ((price += there) <= 0.0) {
            return;
        }
        double rise = floor - Terrain.footHeight(level, at);
        if (rise > 1.25) {
            return;
        }
        double cost = body.walkCost() + price + (rise > body.stepHeight() ? body.jumpCost() : 0.0);
        out.add(new Move(at, up, cost, Move.Kind.ASCEND));
    }

    private static void dig(BlockGetter level, BlockPos at, BlockPos ahead, Direction side, Body body, List<Move> out) {
        Digging digs = body.digging();
        if (!digs.allowed()) {
            return;
        }
        if (Terrain.supported(level, ahead)) {
            double floor = Terrain.footHeight(level, ahead);
            double price = Moves.clearing(level, ahead, floor, floor + body.height(), digs);
            if (price >= 1000000.0 || price <= 0.0) {
                return;
            }
            double rise = floor - Terrain.footHeight(level, at);
            if (rise > 1.25) {
                return;
            }
            double wet = Moves.intoWater(level, at, ahead, body);
            if (wet >= 1000000.0) {
                return;
            }
            double cost = body.walkCost() + price + wet + (rise > body.stepHeight() ? body.jumpCost() : 0.0);
            out.add(new Move(at, ahead, cost, Move.Kind.DIG));
            return;
        }
        for (int depth = 1; depth <= 3; ++depth) {
            BlockPos below = ahead.below(depth);
            if (!Terrain.passable(level, below)) {
                return;
            }
            if (!Terrain.supported(level, below)) continue;
            double price = Moves.clearing(level, below, Terrain.footHeight(level, below), Terrain.footHeight(level, at) + body.height(), digs);
            if (price >= 1000000.0 || price <= 0.0) {
                return;
            }
            Moves.offer(out, Moves.digging(Moves.classify(level, at, below, side, body, body.walkCost() + price, Move.Kind.WALK)));
            return;
        }
    }

    private static void stair(BlockGetter level, BlockPos at, BlockPos ahead, Direction side, Body body, List<Move> out) {
        Digging digs = body.digging();
        if (!digs.allowed()) {
            return;
        }
        BlockPos step = ahead.below();
        if (Terrain.passable(level, step)) {
            return;
        }
        if (!Terrain.supported(level, step)) {
            return;
        }
        ArrayList<BlockPos> lift = new ArrayList<BlockPos>(3);
        Moves.column(level, step, step.getY(), Terrain.footHeight(level, at) + body.height(), lift);
        if (lift.isEmpty()) {
            return;
        }
        double price = 0.0;
        for (BlockPos cell : lift) {
            if (!Moves.reachable(at, cell, body)) {
                return;
            }
            double ticks = Moves.price(level, cell, digs);
            if (ticks >= 1000000.0) {
                return;
            }
            price += ticks;
        }
        if ((price += Moves.fallen(level, lift, digs)) >= 1000000.0) {
            return;
        }
        Carved after = new Carved(level, Set.copyOf(lift));
        if (!Terrain.standable(after, step, body.height())) {
            return;
        }
        Move made = Moves.classify(after, at, step, side, body, body.walkCost() + price, Move.Kind.WALK);
        if (made != null) {
            out.add(Moves.digging(made).breaking(lift));
        }
    }

    private static void underfoot(BlockGetter level, BlockPos at, Body body, List<Move> out) {
        Digging digs = body.digging();
        if (!digs.underfoot()) {
            return;
        }
        BlockPos floor = at.below();
        if (Terrain.passable(level, floor)) {
            return;
        }
        double ticks = Moves.price(level, floor, digs);
        if (ticks >= 1000000.0) {
            return;
        }
        if (!digs.allowed() && ticks > 30.0 && !digs.own().contains(floor)) {
            return;
        }
        if (!(digs.allowed() || digs.own().contains(floor) || Moves.простор(level, floor))) {
            return;
        }
        if (!Terrain.standable(new Carved(level, Set.of(floor)), floor, body.height())) {
            return;
        }
        out.add(new Move(at, floor, body.walkCost() + ticks + 30.0 * body.walkCost(), Move.Kind.DIG).breaking(List.of(floor)));
    }

    private static boolean простор(BlockGetter level, BlockPos cell) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos рядом = cell.relative(side);
            if (!Terrain.passable(level, рядом) && !level.getBlockState(рядом).is(BlockTags.LEAVES)) continue;
            return true;
        }
        return false;
    }

    private static Move digging(Move move) {
        return move == null ? null : new Move(move.from(), move.to(), move.cost(), Move.Kind.DIG);
    }

    private static void diagonals(BlockGetter level, BlockPos at, Body body, List<Move> out) {
        for (Direction first : Direction.Plane.HORIZONTAL) {
            Direction second = first.getClockWise();
            BlockPos corner = at.relative(first).relative(second);
            if (Terrain.door(level, corner) || Terrain.door(level, at) || Terrain.door(level, at.relative(first)) || Terrain.door(level, at.relative(second)) || Terrain.shutGate(level, corner) || Terrain.shutGate(level, at.relative(first)) || Terrain.shutGate(level, at.relative(second)) || Terrain.climbable(level, corner) || Terrain.climbable(level, at) || Moves.trapped(level, at, corner) || !Terrain.standable(level, corner, body.height()) || !Terrain.fits(level, at.relative(first), body.height()) || !Terrain.fits(level, at.relative(second), body.height()) || Math.abs(Moves.rise(level, at, corner)) > body.stepHeight() || !Moves.headroom(level, at, corner, body)) continue;
            out.add(new Move(at, corner, body.diagonalCost() + Moves.wetExtra(level, at, corner, body) * 1.4142 + Moves.entryToll(level, at, corner, body), Move.Kind.DIAGONAL));
        }
    }

    private static void offer(List<Move> out, Move move) {
        if (move != null) {
            out.add(move);
        }
    }

    private static double rise(BlockGetter level, BlockPos from, BlockPos to) {
        return Terrain.footHeight(level, to) - Terrain.footHeight(level, from);
    }

    private static boolean headroom(BlockGetter level, BlockPos from, BlockPos to, Body body) {
        return Terrain.enters(level, to, Terrain.footHeight(level, from) + body.height()) && Terrain.enters(level, from, Terrain.footHeight(level, to) + body.height());
    }

    private static Move classify(BlockGetter level, BlockPos from, BlockPos to, Direction side, Body body, double base, Move.Kind flat) {
        if (Moves.trapped(level, from, to)) {
            return null;
        }
        double narrow = Moves.perch(level, to) + Moves.wetExtra(level, from, to, body) + Moves.entryToll(level, from, to, body);
        double rise = Moves.rise(level, from, to);
        double bank = Moves.bankToll(level, from, to);
        if (bank > 0.0) {
            return new Move(from, to, base + narrow + bank, flat);
        }
        if (rise > body.stepHeight()) {
            BlockPos support = Terrain.support(level, to);
            double lip = (double)support.getY() + Terrain.edgeHeight(level, support, side.getOpposite());
            double climb = lip - Terrain.footHeight(level, from);
            if (climb <= body.stepHeight()) {
                return new Move(from, to, base + narrow, flat);
            }
            if (climb > 1.25) {
                return null;
            }
            return new Move(from, to, base + body.jumpCost() + narrow, Move.Kind.ASCEND);
        }
        if (rise < -body.stepHeight()) {
            if (-rise > 3.0 && !Terrain.wet(level, to)) {
                return null;
            }
            return new Move(from, to, Math.max(base, Moves.fallTicks(-rise)) + narrow, Move.Kind.DESCEND);
        }
        return new Move(from, to, base + narrow, flat);
    }

    public static double fallAfter(double ticks) {
        double sum = 0.0;
        int whole = (int)Math.floor(ticks);
        for (int t = 1; t <= whole && t < 200; ++t) {
            sum += (Math.pow(0.98, t) - 1.0) * -3.92;
        }
        double rest = ticks - (double)whole;
        if (rest > 0.0 && whole < 200) {
            sum += rest * (Math.pow(0.98, whole + 1) - 1.0) * -3.92;
        }
        return sum;
    }

    public static double fallTicks(double blocks) {
        if (blocks <= 0.0) {
            return 0.0;
        }
        double left = blocks;
        int ticks = 0;
        while (ticks < 200) {
            double perTick;
            if (left <= (perTick = (Math.pow(0.98, ++ticks) - 1.0) * -3.92)) {
                return (double)(ticks - 1) + left / perTick;
            }
            left -= perTick;
        }
        return ticks;
    }

    public record Body(double walkCost, double stepHeight, double height, boolean canJump, double width, boolean honest, double airKeep, Digging digging, Laying laying, boolean fearsWater, boolean hops, Danger danger) {
        public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, boolean honest, double airKeep, Digging digging, Laying laying, boolean fearsWater, boolean hops) {
            this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, laying, fearsWater, hops, Danger.NONE);
        }

        public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, boolean honest, double airKeep, Digging digging, Laying laying) {
            this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, laying, false);
        }

        public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, boolean honest, double airKeep, Digging digging, Laying laying, boolean fearsWater) {
            this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, laying, fearsWater, false);
        }

        public Body(double walkCost, double stepHeight, double height, boolean canJump, double width) {
            this(walkCost, stepHeight, height, canJump, width, false, 0.818, Digging.NO, Laying.NO);
        }

        public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, double airKeep) {
            this(walkCost, stepHeight, height, canJump, width, false, airKeep, Digging.NO, Laying.NO);
        }

        public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, boolean honest, double airKeep, Digging digging) {
            this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, Laying.NO);
        }

        public Body danger(Danger with) {
            return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, this.honest, this.airKeep, this.digging, this.laying, this.fearsWater, this.hops, with);
        }

        public Body digging(Digging with) {
            return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, this.honest, this.airKeep, with, this.laying, this.fearsWater, this.hops, this.danger);
        }

        public Body laying(Laying with) {
            return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, this.honest, this.airKeep, this.digging, with, this.fearsWater, this.hops, this.danger);
        }

        public Body jumping() {
            return new Body(this.walkCost, this.stepHeight, this.height, true, this.width, this.honest, this.airKeep, this.digging, this.laying, this.fearsWater, this.hops, this.danger);
        }

        public Body afraidOfWater() {
            return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, this.honest, this.airKeep, this.digging, this.laying, true, this.hops, this.danger);
        }

        public Body hopping() {
            return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, this.honest, this.airKeep, this.digging, this.laying, this.fearsWater, true, this.danger);
        }

        public Body honestly() {
            return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, true, this.airKeep, this.digging, this.laying, this.fearsWater, this.hops, this.danger);
        }

        public double jumpCost() {
            return 3.0;
        }

        public double diagonalCost() {
            return this.walkCost * 1.4142;
        }
    }

    public record Digging(boolean allowed, ItemStack tool, double mining, double haste, Tools kit, Only only, boolean underfoot, boolean shaft, Set<BlockPos> own, Set<BlockPos> чужое) {
        public static final Digging NO = new Digging(false, ItemStack.EMPTY, 0.0, 1.0);

        public Digging(boolean allowed, ItemStack tool, double mining, double haste, Tools kit, Only only, boolean underfoot, boolean shaft, Set<BlockPos> own) {
            this(allowed, tool, mining, haste, kit, only, underfoot, shaft, own, Set.of());
        }

        public Digging(boolean allowed, ItemStack tool, double mining, double haste, Tools kit, Only only, boolean underfoot, boolean shaft) {
            this(allowed, tool, mining, haste, kit, only, underfoot, shaft, Set.of());
        }

        public Digging(boolean allowed, ItemStack tool, double mining, double haste, Tools kit, Only only, boolean underfoot) {
            this(allowed, tool, mining, haste, kit, only, underfoot, false);
        }

        public Digging(boolean allowed, ItemStack tool, double mining, double haste, Tools kit, Only only) {
            this(allowed, tool, mining, haste, kit, only, false);
        }

        public Digging(boolean allowed, ItemStack tool, double mining, double haste, Tools kit) {
            this(allowed, tool, mining, haste, kit, Only.ANY);
        }

        public Digging(boolean allowed, ItemStack tool, double mining, double haste) {
            this(allowed, tool, mining, haste, tool.isEmpty() ? Tools.BARE : Tools.of(List.of(tool), mining));
        }

        public Digging withShaft() {
            return new Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, this.underfoot, true, this.own, this.чужое);
        }

        public Digging underfootOnly() {
            return new Digging(false, this.tool, this.mining, this.haste, this.kit, this.only, true, this.shaft, this.own, this.чужое);
        }

        public Digging lastResort() {
            return new Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, true, this.shaft, this.own, this.чужое);
        }

        public Digging only(Only what) {
            return new Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, what, this.underfoot, this.shaft, this.own, this.чужое);
        }

        public Digging own(Collection<BlockPos> cells) {
            return new Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, this.underfoot, this.shaft, Set.copyOf(cells), this.чужое);
        }

        public Digging чужое(Collection<BlockPos> cells) {
            return new Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, this.underfoot, this.shaft, this.own, Set.copyOf(cells));
        }

        public boolean lets(BlockPos cell, BlockState state) {
            return !this.чужое.contains(cell) && (this.only.lets(state) || this.own.contains(cell));
        }
    }

    public record Laying(boolean allowed, ItemStack brick, BlockState state, int stock, boolean careful) {
        public static final Laying NO = new Laying(false, ItemStack.EMPTY, null, 0);

        public Laying(boolean allowed, ItemStack brick, BlockState state, int stock) {
            this(allowed, brick, state, stock, false);
        }

        public Laying(boolean allowed, ItemStack brick, BlockState state) {
            this(allowed, brick, state, Integer.MAX_VALUE);
        }

        public Laying cautious() {
            return new Laying(this.allowed, this.brick, this.state, this.stock, true);
        }
    }

    public static enum Only {
        ANY,
        NATURE,
        МЯГКОЕ;


        public boolean lets(BlockState state) {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> true;
                case 1 -> Terrain.natural(state);
                case 2 -> state.getBlock().builtInRegistryHolder().is(BlockTags.DIRT) || state.getBlock().builtInRegistryHolder().is(BlockTags.SAND) || (state.getBlock() == Blocks.GRAVEL) || (state.getBlock() == Blocks.SUSPICIOUS_GRAVEL) || (state.getBlock() == Blocks.CLAY);
            };
        }
    }
}

