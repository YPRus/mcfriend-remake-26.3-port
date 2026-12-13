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
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.ПодЗемлёй;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

public final class Разглядывает
implements Task {
    static final int RANK = 11;
    static final int ПЕРВАЯ_НЕ_МЕНЬШЕ = 40;
    static final int ДОЛЬШЕ = 240;
    static final double ПОДОЙТИ = 2.5;
    static final double ТЫ_ПОШЁЛ = 0.6;
    static final int ОГЛЯДЫВАЕТ = 30;
    private ПодЗемлёй.Встреча встреча;
    private Player ты;
    private Vec3 тыГде;
    private int с;
    private boolean сказал;
    private boolean досказал;
    private boolean звучала;
    private boolean кончил;
    private int trip = -1;
    private Vec3 смотрит;
    private int оглядитсяВ;
    private List<Vec3> цели = List.of();
    private int цель;
    static final int ЦЕЛИ_ДАЛЬ = 10;
    static final int ЦЕЛЕЙ = 4;
    static final double ТЫ_БЛИЖЕ = 8.0;
    static final int ПЕРВАЯ_СИДИТ = 60;
    private int присел = -1;

    @Override
    public String name() {
        return "разглядывает";
    }

    @Override
    public String doing() {
        if (this.встреча == null) {
            return "";
        }
        return switch (this.встреча.как()) {
            default -> throw new MatchException(null, null);
            case ПодЗемлёй.Как.ПЕРВАЯ -> "видит впервые";
            case ПодЗемлёй.Как.СТОЯ -> "разглядывает";
            case ПодЗемлёй.Как.ВСПОМИНАЕТ -> "вспоминает";
        };
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        Player ты = ПодЗемлёй.ты(who);
        return who.подЗемлёй().встреча() != null && ПодЗемлёй.свободен(who) && ты != null && (double)who.distanceTo((Entity)ты) <= 8.0 && !who.bubble().говорит();
    }

    @Override
    public void begin(BoryaEntity who) {
        Lines.Фраза фраза;
        this.встреча = who.подЗемлёй().взятьВстречу();
        this.ты = ПодЗемлёй.ты(who);
        this.с = who.tickCount;
        this.сказал = false;
        this.досказал = false;
        this.звучала = false;
        this.trip = -1;
        this.смотрит = null;
        this.оглядитсяВ = 0;
        this.цели = List.of();
        this.цель = 0;
        boolean bl = this.кончил = this.встреча == null || this.ты == null;
        if (this.кончил) {
            return;
        }
        this.тыГде = this.ты.position();
        this.присел = -1;
        if (this.встреча.как() != ПодЗемлёй.Как.СТОЯ && this.встреча.моб() == null) {
            who.stop();
        }
        if ((фраза = this.фраза(who)) == null || фраза.пусто()) {
            this.засчитать(who);
            this.кончил = true;
            return;
        }
        if (this.встреча.как() == ПодЗемлёй.Как.ВСПОМИНАЕТ) {
            who.said().сказал(Lines.ШАХТА_ВСПОМНИЛ, who.level().getGameTime());
            who.met().встретил(Lines.ШАХТА_ВСПОМНИЛ);
        } else {
            who.said().сказал(this.встреча.вид(), who.level().getGameTime());
        }
        if (this.встреча.как() == ПодЗемлёй.Как.СТОЯ) {
            who.met().встретил(this.встреча.вид());
        }
        if (this.встреча.моб() != null) {
            who.смотретьПокаГоворит(this.встреча.моб().getEyePosition(), this);
        } else if (this.встреча.как() == ПодЗемлёй.Как.ПЕРВАЯ) {
            Level Level;
            this.цели = Разглядывает.целиВПещере(who, this.встреча.вид());
            if (фраза.наРельсы() && (Level = who.level()) instanceof ServerLevel) {
                ServerLevel мир = (ServerLevel)Level;
                List<Vec3> рельсы = who.постройки().рельсы(мир, who);
                if (!рельсы.isEmpty()) {
                    this.цели = рельсы;
                }
            }
            McFriend.LOGGER.info("Боря: под землёй — {} впервые, гляжу: {}", this.встреча.вид().getPath(), this.цели.isEmpty() ? "не на что, оглядываюсь" : this.цели.size() + ", ближний " + BlockPos.containing((Position)((Position)this.цели.get(0))).toShortString());
            if (!this.цели.isEmpty()) {
                this.смотрит = this.цели.get(0);
                this.цель = 1;
                this.оглядитсяВ = who.tickCount + 30;
                who.eyes().разглядывать(this.смотрит, 2);
            }
        }
        who.bubble().сказатьСЛицом(фраза, this, this.встреча.вид().getPath());
        this.сказал = true;
        who.постройки().начато(who, this.встреча);
        McFriend.LOGGER.info("Боря: под землёй {} — {}: «{}»", new Object[]{this.doing(), this.встреча.вид().getPath(), фраза.текст()});
    }

    private Lines.Фраза фраза(BoryaEntity who) {
        return switch (this.встреча.как()) {
            default -> throw new MatchException(null, null);
            case ПодЗемлёй.Как.ПЕРВАЯ, ПодЗемлёй.Как.СТОЯ -> {
                if (this.встреча.моб() != null && this.встреча.вид().equals(Lines.имя(this.встреча.моб()))) {
                    yield Lines.про(this.встреча.моб(), who.met(), who.getRandom());
                }
                yield Lines.про(this.встреча.вид(), (Entity)who, who.met(), who.getRandom(), this.встреча.есть(), this.встреча.нужно());
            }
            case ПодЗемлёй.Как.ВСПОМИНАЕТ -> Lines.про(Lines.ШАХТА_ВСПОМНИЛ, (Entity)who, who.met(), who.getRandom(), Set.of(this.встреча.метка()), Set.of(this.встреча.метка()));
        };
    }

    private void засчитать(BoryaEntity who) {
        Identifier вид = this.встреча.вид();
        if (this.встреча.как() != ПодЗемлёй.Как.СТОЯ && !who.постройки().засчитать(who, вид)) {
            who.met().встретил(вид);
        }
        who.подЗемлёй().состоялась(вид);
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean тыПошёл;
        if (this.кончил || this.ты == null) {
            return;
        }
        if (this.ты.level() != who.level()) {
            McFriend.LOGGER.info("Боря: под землёй — ты в другом мире, разглядывать бросаю");
            this.кончил = true;
            return;
        }
        Entity моб = this.встреча.моб();
        boolean bl = тыПошёл = this.ты.position().distanceTo(this.тыГде) > 0.6;
        if (who.bubble().чья() == this) {
            this.звучала = true;
        }
        if (this.сказал && !this.досказал && !who.bubble().моя(this)) {
            if (!this.звучала) {
                McFriend.LOGGER.info("Боря: под землёй — фразу ({}) не сказал, встреча не считается", this.встреча.вид().getPath());
                this.кончил = true;
                return;
            }
            this.досказал = true;
            if (this.встреча.как() != ПодЗемлёй.Как.СТОЯ) {
                this.засчитать(who);
            }
        }
        if ((double)who.distanceTo((Entity)this.ты) > 8.0 && (!this.звучала || this.досказал)) {
            McFriend.LOGGER.info("Боря: под землёй — ты в {} бл, бросаю разглядывать, иду к тебе", String.format(Locale.ROOT, "%.0f", Float.valueOf(who.distanceTo((Entity)this.ты))));
            this.кончил = true;
            return;
        }
        switch (this.встреча.как()) {
            case ПЕРВАЯ: {
                boolean нагляделся;
                if (моб != null && моб.isAlive()) {
                    Gaze.at((Mob)who, моб.getEyePosition());
                    if (this.подойти(who, моб) && this.присел < 0) {
                        this.присел = who.tickCount;
                    }
                } else {
                    this.оглядываться(who);
                }
                нагляделся = моб == null ? who.tickCount - this.с >= 40 : (this.присел >= 0 && who.tickCount - this.присел >= 60);
                if (!this.досказал || !нагляделся) break;
                this.кончил = true;
                break;
            }
            case СТОЯ: {
                if (тыПошёл || моб == null || !моб.isAlive()) {
                    this.кончил = true;
                    return;
                }
                Gaze.at((Mob)who, моб.getEyePosition());
                this.подойти(who, моб);
                break;
            }
            case ВСПОМИНАЕТ: {
                if (!this.досказал) break;
                this.кончил = true;
            }
        }
    }

    private boolean подойти(BoryaEntity who, Entity моб) {
        if ((double)who.distanceTo(моб) > 2.5) {
            if (this.trip < 0 || who.trip() != this.trip) {
                BlockPos к = Spots.near((BlockGetter)who.level(), Spots.of(who.level()), моб.blockPosition(), 1, 2, 3, 2, who.blockPosition(), who.getBbHeight());
                if (к == null) {
                    who.присесть(true);
                    return true;
                }
                who.присесть(false);
                who.WalkTo(к);
                this.trip = who.trip();
            }
            return false;
        }
        who.stop();
        who.присесть(true);
        return true;
    }

    private void оглядываться(BoryaEntity who) {
        if (who.tickCount >= this.оглядитсяВ) {
            this.оглядитсяВ = who.tickCount + 30;
            if (!this.цели.isEmpty()) {
                this.смотрит = this.цели.get(this.цель % this.цели.size());
                ++this.цель;
            } else {
                float поворот = who.getYRot() + (who.getRandom().nextFloat() - 0.5f) * 200.0f;
                double вверх = (double)who.getRandom().nextFloat() * 0.8;
                Vec3 куда = Vec3.directionFromRotation((float)0.0f, (float)поворот).add(0.0, вверх, 0.0).normalize().scale(6.0);
                this.смотрит = who.getEyePosition().add(куда);
            }
        }
        if (this.смотрит == null) {
            return;
        }
        if (!this.цели.isEmpty()) {
            who.eyes().разглядывать(this.смотрит, 2);
        } else {
            Gaze.at((Mob)who, this.смотрит);
        }
    }

    public static List<Vec3> целиВПещере(BoryaEntity who, Identifier вид) {
        boolean карст = Lines.ШАХТА_КАРСТОВАЯ.equals(вид);
        if (!карст && !Lines.ШАХТА_ПЫШНАЯ.equals(вид)) {
            List<Vec3> list;
            Level Level = who.level();
            if (Level instanceof ServerLevel) {
                ServerLevel мир = (ServerLevel)Level;
                list = who.постройки().цели(мир, who, вид);
            } else {
                list = List.of();
            }
            return list;
        }
        Level мир = who.level();
        Vec3 глаза = who.getEyePosition();
        BlockPos ц = BlockPos.containing((Position)глаза);
        ArrayList<BlockPos> найдено = new ArrayList<BlockPos>();
        BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos();
        for (int dx = -10; dx <= 10; ++dx) {
            for (int dy = -10; dy <= 10; ++dy) {
                for (int dz = -10; dz <= 10; ++dz) {
                    if (dx * dx + dy * dy + dz * dz > 100) continue;
                    к.set(ц.getX() + dx, ц.getY() + dy, ц.getZ() + dz);
                    BlockState что = мир.getBlockState((BlockPos)к);
                    if (!(карст ? Разглядывает.сталактит(что) : Разглядывает.цветёт(что)) || !Разглядывает.видно(мир, (Entity)who, глаза, (BlockPos)к)) continue;
                    найдено.add(к.immutable());
                }
            }
        }
        найдено.sort(Comparator.comparingDouble(р -> Vec3.atCenterOf((Vec3i)р).distanceToSqr(глаза)));
        ArrayList<Vec3> точки = new ArrayList<Vec3>();
        for (BlockPos р2 : найдено.subList(0, Math.min(4, найдено.size()))) {
            точки.add(Vec3.atCenterOf((Vec3i)р2).add(0.0, карст ? -0.3 : 0.0, 0.0));
        }
        return List.copyOf(точки);
    }

    public static boolean сталактит(BlockState что) {
        return (что.getBlock() == Blocks.POINTED_DRIPSTONE) && что.getValue((Property)PointedDripstoneBlock.TIP_DIRECTION) == Direction.DOWN && что.getValue((Property)PointedDripstoneBlock.THICKNESS) == SpeleothemThickness.TIP;
    }

    public static boolean цветёт(BlockState что) {
        return ((что.getBlock() == Blocks.CAVE_VINES) || (что.getBlock() == Blocks.CAVE_VINES_PLANT)) && (Boolean)что.getValue((Property)CaveVines.BERRIES) != false || (что.getBlock() == Blocks.SPORE_BLOSSOM) || (что.getBlock() == Blocks.FLOWERING_AZALEA) || (что.getBlock() == Blocks.AZALEA);
    }

    static boolean видно(Level мир, Entity who, Vec3 глаза, BlockPos к) {
        BlockHitResult удар = мир.clip(new ClipContext(глаза, Vec3.atCenterOf((Vec3i)к), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, who));
        return удар.getType() == HitResult.Type.MISS || удар.getBlockPos().equals(к);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.ты == null || !this.ты.isAlive() || who.tickCount - this.с > 240;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.встреча != null && this.сказал && !this.досказал && !this.звучала) {
            who.bubble().оборвать(this);
        } else if (this.встреча != null && this.встреча.как() == ПодЗемлёй.Как.ПЕРВАЯ && this.сказал && !this.досказал) {
            who.подЗемлёй().прервана(this.встреча.вид(), this.встреча.метка());
        }
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        who.присесть(false);
        if (this.встреча != null && this.встреча.моб() != null) {
            Gaze.отпустить(who, this.встреча.моб().getEyePosition());
        }
        if (this.смотрит != null) {
            Gaze.отпустить(who, this.смотрит);
        }
        this.встреча = null;
        this.ты = null;
        this.смотрит = null;
        this.trip = -1;
    }
}

