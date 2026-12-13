/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Zones;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Moves;
import net.donila.friend.task.Bunker;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Gaze;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.gameevent.GameEvent;

public final class Burrow {
    static final double ДОМ_БЛИЖЕ = 16.0;
    static final int СТЕНА_БЛИЖЕ = 4;
    static final int ВНИЗ_БЛИЖЕ = 2;
    static final double КОПАТЬ_ДОЛЬШЕ = 60.0;
    static final int ИДТИ_ДОЛЬШЕ = 400;
    static final int СТАВИТЬ = 5;
    static final int ВЗМАХ = 6;
    final Вид вид;
    final BlockPos стоять;
    final List<BlockPos> копать;
    final BlockPos лечь;
    final Direction вдоль;
    final List<BlockPos> закрыть;
    final List<BlockPos> открыть;
    Шаг шаг = Шаг.ИДЁТ;
    private int trip = -1;
    private int шёл;
    private int номер;
    private int пауза;
    static final double ЗЛОЙ_РЯДОМ = 5.0;
    private int толкнул;
    private long толкнутьВ;
    boolean лёг;
    private static final double ДОМ_НЕ_КОПАТЬ = 48.0;
    private static final Map<Object, Ход> ХОДЫ = new WeakHashMap<Object, Ход>();

    private Burrow(Вид вид, BlockPos стоять, List<BlockPos> копать, BlockPos лечь, Direction вдоль, List<BlockPos> закрыть, List<BlockPos> открыть) {
        this.вид = вид;
        this.стоять = стоять;
        this.копать = копать;
        this.лечь = лечь;
        this.вдоль = вдоль;
        this.закрыть = закрыть;
        this.открыть = открыть;
    }

    public String toString() {
        return switch (this.вид.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "в дом, " + this.лечь.toShortString();
            case 1 -> "ниша в стене у " + this.стоять.toShortString();
            case 2 -> "канава у " + this.стоять.toShortString();
        };
    }

    static Burrow найти(BoryaEntity who, ServerLevel мир) {
        Burrow дом = Burrow.вДом(who, мир);
        if (дом != null) {
            return дом;
        }
        return Burrow.найтиБезДома(who, мир);
    }

    static Burrow найтиБезДома(BoryaEntity who, ServerLevel мир) {
        Burrow стена = Burrow.вСтену(who, мир);
        Burrow нора = стена != null ? стена : Burrow.вниз(who, мир);
        return нора != null && нора.копаетДом(Burrow.местаДома(who, мир, 48.0)) ? null : нора;
    }

    private boolean копаетДом(Set<BlockPos> дом) {
        if (дом.isEmpty()) {
            return false;
        }
        if (дом.contains(this.стоять)) {
            return true;
        }
        for (BlockPos к : this.копать) {
            if (дом.contains(к)) {
                return true;
            }
            for (Direction сторона : Direction.values()) {
                if (!дом.contains(к.relative(сторона))) continue;
                return true;
            }
        }
        return false;
    }

    public static Set<BlockPos> местаДома(BoryaEntity who, ServerLevel мир, double радиус) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || дом.углыX().length < 3 || Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > радиус) {
            return Set.of();
        }
        double[] x = new double[дом.углыX().length];
        double[] z = new double[дом.углыZ().length];
        for (int i = 0; i < x.length; ++i) {
            x[i] = дом.углыX()[i];
            z[i] = дом.углыZ()[i];
        }
        LinkedHashSet<BlockPos> места = new LinkedHashSet<BlockPos>();
        for (BlockPos p : HomeGuess.места(мир, new Zones.Зона(x, z, дом.низ(), дом.верх(), 0), who.getBbHeight())) {
            if (мир.getBlockState(p).getBlock() instanceof DoorBlock || мир.getBlockState(p.above()).getBlock() instanceof DoorBlock) continue;
            места.add(p.immutable());
        }
        return места;
    }

    static BlockPos серединаДома(Set<BlockPos> места) {
        if (места.isEmpty()) {
            return null;
        }
        double сx = 0.0;
        double сz = 0.0;
        for (BlockPos p : места) {
            сx += (double)p.getX() + 0.5;
            сz += (double)p.getZ() + 0.5;
        }
        сx /= (double)места.size();
        сz /= (double)места.size();
        BlockPos лучше = null;
        double ближе = Double.MAX_VALUE;
        for (BlockPos p : места) {
            double даль = Math.pow((double)p.getX() + 0.5 - сx, 2.0) + Math.pow((double)p.getZ() + 0.5 - сz, 2.0);
            if (!(даль < ближе)) continue;
            ближе = даль;
            лучше = p;
        }
        return лучше;
    }

    private static Burrow вДом(BoryaEntity who, ServerLevel мир) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || дом.углыX().length < 3 || Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > 32.0) {
            return null;
        }
        double[] x = new double[дом.углыX().length];
        double[] z = new double[дом.углыZ().length];
        for (int i = 0; i < x.length; ++i) {
            x[i] = дом.углыX()[i];
            z[i] = дом.углыZ()[i];
        }
        List<BlockPos> места = HomeGuess.места(мир, new Zones.Зона(x, z, дом.низ(), дом.верх(), 0), who.getBbHeight());
        BlockPos лучше = null;
        double ближе = 256.0;
        for (BlockPos p : места) {
            double даль = p.distToCenterSqr(who.position());
            if (!(даль < ближе)) continue;
            ближе = даль;
            лучше = p;
        }
        if (лучше == null) {
            return null;
        }
        Direction вдоль = Direction.NORTH;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (!места.contains(лучше.relative(d))) continue;
            вдоль = d;
            break;
        }
        return new Burrow(Вид.ДОМ, лучше.immutable(), List.of(), лучше.immutable(), вдоль, List.of(), List.of());
    }

    private static Burrow вСтену(BoryaEntity who, ServerLevel мир) {
        BlockPos у = who.blockPosition();
        Burrow лучше = null;
        double дешевле = Double.MAX_VALUE;
        int есть = Burrow.блоков(who);
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                for (int dy = -1; dy <= 1; ++dy) {
                    BlockPos ф1 = у.offset(dx, dy, dz);
                    if (!Burrow.стоятьМожно(мир, ф1)) continue;
                    for (Direction вглубь : Direction.Plane.HORIZONTAL) {
                        double цена;
                        List<BlockPos> вокруг;
                        List<BlockPos> копать;
                        double время;
                        Direction вбок = вглубь.getClockWise();
                        BlockPos ф2 = ф1.relative(вбок);
                        BlockPos н1 = ф1.relative(вглубь);
                        BlockPos н2 = н1.relative(вбок);
                        if (!Burrow.стоятьМожно(мир, ф2) || !Burrow.никого(мир, who, List.of(ф1, ф2, ф1.above(), ф2.above())) || (время = Burrow.время(who, мир, копать = List.of(н1.above(), н1, н2.above(), н2))) < 0.0 || !Burrow.твёрдое(мир, вокруг = List.of(н1.relative(вглубь), н1.above().relative(вглубь), н2.relative(вглубь), н2.above().relative(вглубь), н1.relative(вбок.getOpposite()), н1.above().relative(вбок.getOpposite()), н2.relative(вбок), н2.above().relative(вбок), н1.above(2), н2.above(2), н1.below(), н2.below())) || !Burrow.сухо(мир, копать) || есть + Burrow.выпадет(who, мир, копать) < 4 || !((цена = время + Math.sqrt(ф1.distSqr((Vec3i)у)) * 5.0) < дешевле)) continue;
                        дешевле = цена;
                        лучше = new Burrow(Вид.СТЕНА, ф1.immutable(), копать, н1.immutable(), вбок, List.of(ф1, ф2, ф1.above(), ф2.above()), List.of(ф1.above(), ф1));
                    }
                }
            }
        }
        return лучше;
    }

    private static Burrow вниз(BoryaEntity who, ServerLevel мир) {
        BlockPos у = who.blockPosition();
        Burrow лучше = null;
        double дешевле = Double.MAX_VALUE;
        int есть = Burrow.блоков(who);
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                for (int dy = -1; dy <= 1; ++dy) {
                    BlockPos р1 = у.offset(dx, dy, dz);
                    if (!Burrow.стоятьМожно(мир, р1)) continue;
                    for (Direction вдоль : Direction.Plane.HORIZONTAL) {
                        double цена;
                        List<BlockPos> вокруг;
                        List<BlockPos> копать;
                        double время;
                        Direction вбок = вдоль.getClockWise();
                        BlockPos р2 = р1.relative(вдоль);
                        BlockPos т1 = р1.below();
                        BlockPos т2 = р2.below();
                        if (!Burrow.пусто(мир, р2) || !Burrow.пусто(мир, р2.above()) || !Burrow.никого(мир, who, List.of(р1, р2)) || (время = Burrow.время(who, мир, копать = List.of(т1, т2))) < 0.0 || !Burrow.твёрдое(мир, вокруг = List.of(т1.relative(вдоль.getOpposite()), т2.relative(вдоль), т1.relative(вбок), т1.relative(вбок.getOpposite()), т2.relative(вбок), т2.relative(вбок.getOpposite()), т1.below(), т2.below())) || !Burrow.сухо(мир, копать) || есть + Burrow.выпадет(who, мир, копать) < 2 || !((цена = время + Math.sqrt(р1.distSqr((Vec3i)у)) * 5.0) < дешевле)) continue;
                        дешевле = цена;
                        лучше = new Burrow(Вид.ВНИЗ, р1.immutable(), копать, т1.immutable(), вдоль, List.of(р1, р2), List.of(р1, р2));
                    }
                }
            }
        }
        return лучше;
    }

    boolean ниша() {
        return this.вид == Вид.СТЕНА;
    }

    static boolean вРост(BoryaEntity who) {
        BlockPos ноги = who.blockPosition();
        return who.level().getBlockState(ноги).getCollisionShape((BlockGetter)who.level(), ноги).isEmpty() && who.level().getBlockState(ноги.above()).getCollisionShape((BlockGetter)who.level(), ноги.above()).isEmpty();
    }

    void лицомКВыходу(BoryaEntity who) {
        for (Direction к : Direction.Plane.HORIZONTAL) {
            if (!this.лечь.relative(к).equals(this.стоять)) continue;
            Burrow.уложить(who, this.лечь, к);
            return;
        }
    }

    private static boolean стоятьМожно(ServerLevel мир, BlockPos p) {
        return Burrow.пусто(мир, p) && Burrow.пусто(мир, p.above()) && мир.getBlockState(p.below()).isFaceSturdy((BlockGetter)мир, p.below(), Direction.UP);
    }

    private static boolean никого(ServerLevel мир, BoryaEntity who, List<BlockPos> где) {
        for (BlockPos p : где) {
            if (мир.getEntitiesOfClass(LivingEntity.class, new AABB(p), е -> е != who).isEmpty()) continue;
            return false;
        }
        return true;
    }

    private static Mob злойВ(ServerLevel мир, BlockPos где) {
        List злые = мир.getEntitiesOfClass(Mob.class, new AABB(где), кто -> кто.isAlive() && Enemies.злой(кто));
        return злые.isEmpty() ? null : (Mob)злые.get(0);
    }

    private static boolean пусто(ServerLevel мир, BlockPos p) {
        BlockState s = мир.getBlockState(p);
        return s.getFluidState().isEmpty() && (s.isAir() || s.canBeReplaced());
    }

    private static boolean твёрдое(ServerLevel мир, List<BlockPos> где) {
        for (BlockPos p : где) {
            BlockState s = мир.getBlockState(p);
            if (s.getFluidState().isEmpty() && s.isCollisionShapeFullBlock((BlockGetter)мир, p)) continue;
            return false;
        }
        return true;
    }

    private static boolean сухо(ServerLevel мир, List<BlockPos> где) {
        for (BlockPos p : где) {
            for (Direction d : Direction.values()) {
                if (мир.getFluidState(p.relative(d)).isEmpty()) continue;
                return false;
            }
        }
        return true;
    }

    private static double время(BoryaEntity who, ServerLevel мир, List<BlockPos> где) {
        double всего = 0.0;
        for (BlockPos p : где) {
            BlockState s = мир.getBlockState(p);
            if (s.isAir() || мир.getBlockEntity(p) != null || !s.isCollisionShapeFullBlock((BlockGetter)мир, p)) {
                return -1.0;
            }
            double тиков = Breaking.ticks((BlockGetter)мир, p, s, Burrow.лучшийДля(who, s));
            if (тиков > 60.0) {
                return -1.0;
            }
            всего += тиков;
        }
        return всего;
    }

    static ItemStack лучшийДля(BoryaEntity who, BlockState s) {
        ItemStack лучше = who.getMainHandItem();
        double дешевле = Breaking.perHardness(s, лучше, 0.0, 1.0, true);
        boolean добыча = Breaking.сДобычей(s, лучше);
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack с = who.bag().getItem(i);
            double цена = Breaking.perHardness(s, с, 0.0, 1.0, true);
            boolean сДобычей = Breaking.сДобычей(s, с);
            if (!Breaking.лучшеДляДобычи(сДобычей, цена, добыча, дешевле)) continue;
            дешевле = цена;
            лучше = с;
            добыча = сДобычей;
        }
        return лучше;
    }

    private static int выпадет(BoryaEntity who, ServerLevel мир, List<BlockPos> где) {
        int всего = 0;
        for (BlockPos p : где) {
            BlockState s = мир.getBlockState(p);
            ItemStack чем = Burrow.лучшийДля(who, s);
            if (s.requiresCorrectToolForDrops() && !чем.isCorrectToolForDrops(s) || !Moves.canLayWith(new ItemStack((ItemLike)s.getBlock().asItem()))) continue;
            ++всего;
        }
        return всего;
    }

    static int блоков(BoryaEntity who) {
        int всего = Moves.canLayWith(who.getMainHandItem()) ? who.getMainHandItem().getCount() : 0;
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack с = who.bag().getItem(i);
            if (!Moves.canLayWith(с)) continue;
            всего += с.getCount();
        }
        return всего;
    }

    boolean tick(BoryaEntity who, ServerLevel мир) {
        switch (this.шаг.ordinal()) {
            case 0: {
                return this.идёт(who);
            }
            case 1: {
                return this.копает(who, мир);
            }
            case 2: {
                return this.заходит(who);
            }
            case 3: {
                return this.закрывает(who, мир);
            }
        }
        return true;
    }

    private boolean идёт(BoryaEntity who) {
        if (Burrow.дошёл(who, this.стоять)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.шаг = this.вид == Вид.ДОМ ? Шаг.ЗАХОДИТ : Шаг.КОПАЕТ;
            this.номер = 0;
            return true;
        }
        if (this.trip < 0 || who.trip() != this.trip) {
            if (this.trip >= 0 || !who.WalkTo(this.стоять)) {
                McFriend.LOGGER.info("Боря: прячусь — до {} не дойти", this);
                return false;
            }
            this.trip = who.trip();
        }
        if (++this.шёл > 400) {
            who.stop();
            McFriend.LOGGER.info("Боря: прячусь — до {} не дошёл за {} с", this, 20);
            return false;
        }
        return true;
    }

    private boolean копает(BoryaEntity who, ServerLevel мир) {
        while (this.номер < this.копать.size() && мир.getBlockState(this.копать.get(this.номер)).isAir()) {
            ++this.номер;
        }
        if (this.номер >= this.копать.size()) {
            this.шаг = this.вид == Вид.ВНИЗ ? Шаг.ЗАКРЫВАЕТ : Шаг.ЗАХОДИТ;
            this.номер = 0;
            this.trip = -1;
            this.шёл = 0;
            if (this.вид == Вид.ВНИЗ) {
                Burrow.уложить(who, this.лечь, this.вдоль);
                this.лёг = true;
            }
            return true;
        }
        BlockPos где = this.копать.get(this.номер);
        if (Burrow.выкопать(who, мир, где, this)) {
            ++this.номер;
        }
        return true;
    }

    private boolean заходит(BoryaEntity who) {
        if (Burrow.дошёл(who, this.лечь)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            who.snapTo((double)this.лечь.getX() + 0.5, this.лечь.getY(), (double)this.лечь.getZ() + 0.5, who.getYRot(), who.getXRot());
            who.setDeltaMovement(Vec3.ZERO);
            if (this.вид == Вид.ДОМ) {
                Burrow.уложить(who, this.лечь, this.вдоль);
                this.лёг = true;
                this.шаг = Шаг.ЛЕЖИТ;
            } else {
                this.шаг = Шаг.ЗАКРЫВАЕТ;
                this.номер = 0;
            }
            return true;
        }
        if (this.trip < 0 || who.trip() != this.trip) {
            if (this.trip >= 0 || !who.WalkTo(this.лечь)) {
                McFriend.LOGGER.info("Боря: прячусь — в {} не зайти", this);
                return false;
            }
            this.trip = who.trip();
        }
        if (++this.шёл > 400) {
            who.stop();
            return false;
        }
        return true;
    }

    private boolean закрывает(BoryaEntity who, ServerLevel мир) {
        if (this.пауза > 0) {
            --this.пауза;
            return true;
        }
        while (this.номер < this.закрыть.size() && !Burrow.пусто(мир, this.закрыть.get(this.номер))) {
            ++this.номер;
        }
        if (this.номер >= this.закрыть.size()) {
            who.нораОткрыть(this.открыть);
            who.нораВход(this.закрыть);
            if (!this.лёг) {
                Burrow.уложить(who, this.лечь, this.вдоль);
                this.лёг = true;
            }
            this.шаг = Шаг.ЛЕЖИТ;
            McFriend.LOGGER.info("Боря: спрятался — {}", this);
            return true;
        }
        BlockPos куда = null;
        for (int i = this.номер; i < this.закрыть.size() && куда == null; ++i) {
            BlockPos где = this.закрыть.get(i);
            if (!Burrow.пусто(мир, где) || Burrow.злойВ(мир, где) != null) continue;
            куда = где;
        }
        if (куда == null) {
            long сейчас = мир.getGameTime();
            if (this.толкнул < 2 && сейчас >= this.толкнутьВ) {
                for (int i = this.номер; i < this.закрыть.size(); ++i) {
                    Mob злой = Burrow.злойВ(мир, this.закрыть.get(i));
                    if (злой == null) continue;
                    ++this.толкнул;
                    this.толкнутьВ = сейчас + 12L;
                    Bunker.оттолкнуть(who, злой);
                    break;
                }
            }
            return true;
        }
        if (who.getBoundingBox().intersects(new AABB(куда))) {
            BlockPos своя = who.blockPosition();
            who.snapTo((double)своя.getX() + 0.5, who.getY(), (double)своя.getZ() + 0.5, who.getYRot(), who.getXRot());
            if (who.getBoundingBox().intersects(new AABB(куда))) {
                McFriend.LOGGER.info("Боря: прячусь — блок встал бы в меня, {}", this);
                return false;
            }
        }
        if (!Burrow.поставить(who, мир, куда)) {
            McFriend.LOGGER.info("Боря: закрыться нечем — лежу как есть, {}", this);
            who.нораОткрыть(this.открыть);
            who.нораВход(this.закрыть);
            // Ложимся и в аварийной ветке: иначе Foe.прячется() ждёт
            // this.лёг == true и задача висит в норе бесконечно.
            if (!this.лёг) {
                Burrow.уложить(who, this.лечь, this.вдоль);
                this.лёг = true;
            }
            this.шаг = Шаг.ЛЕЖИТ;
            return true;
        }
        this.пауза = who.hurtTime > 0 || who.враги().рядом(who, 5.0) ? 0 : 5;
        return true;
    }

    static boolean выкопать(BoryaEntity who, ServerLevel мир, BlockPos где, Object чей) {
        BlockState s = мир.getBlockState(где);
        if (s.isAir() || s.getDestroySpeed((BlockGetter)мир, где) < 0.0f) {
            мир.destroyBlockProgress(who.getId(), где, -1);
            return true;
        }
        Ход ход = Burrow.ходы(чей);
        if (!где.equals(ход.где)) {
            ход.где = где;
            ход.сделано = 0.0;
            ход.взмах = 0;
            who.инструментДля(s);
        }
        Vec3 середина = Vec3.atCenterOf((Vec3i)где);
        Gaze.глазами(who, середина);
        if (ход.взмах++ % 6 == 0) {
            who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            SoundType звук = s.getSoundType();
            мир.playSound(null, где, звук.getHitSound(), SoundSource.BLOCKS, (звук.getVolume() + 1.0f) / 8.0f, звук.getPitch() * 0.5f);
            мир.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, s), середина.x, середина.y, середина.z, 6, 0.3, 0.3, 0.3, 0.02);
        }
        double тиков = Math.max(1.0, Breaking.ticksКакНаЗемле((BlockGetter)мир, где, s, (LivingEntity)who));
        ход.сделано += 1.0 / тиков;
        мир.destroyBlockProgress(who.getId(), где, Math.min(9, (int)(ход.сделано * 10.0)));
        if (ход.сделано < 1.0) {
            return false;
        }
        мир.destroyBlockProgress(who.getId(), где, -1);
        мир.destroyBlock(где, true, (Entity)who, 512);
        who.подобрать(где);
        ход.где = null;
        return true;
    }

    private static Ход ходы(Object чей) {
        return ХОДЫ.computeIfAbsent(чей, к -> new Ход());
    }

    static boolean поставить(BoryaEntity who, ServerLevel мир, BlockPos где) {
        Container object;
        ItemStack чем;
        ItemStack itemStack = чем = Moves.canLayWith(who.getMainHandItem()) ? who.getMainHandItem() : ItemStack.EMPTY;
        if (чем.isEmpty() && (object = who.bag()) instanceof МешокБори) {
            МешокБори мешок = (МешокБори)object;
            мешок.дополнитьБлоки();
            for (int i : МешокБори.БЛОКИ) {
                if (!чем.isEmpty() || !Moves.canLayWith(мешок.getItem(i))) continue;
                чем = мешок.getItem(i);
            }
        }
        for (int i = 0; чем.isEmpty() && i < who.bag().getContainerSize(); ++i) {
            if (!Moves.canLayWith(who.bag().getItem(i))) continue;
            чем = who.bag().getItem(i);
        }
        if (чем.isEmpty()) {
            return false;
        }
        BlockState s = ((BlockItem)чем.getItem()).getBlock().defaultBlockState();
        мир.setBlock(где, s, 3);
        мир.playSound(null, где, s.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0f, 0.8f);
        мир.gameEvent((Holder)GameEvent.BLOCK_PLACE, где, GameEvent.Context.of((Entity)who, (BlockState)s));
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        Gaze.глазами(who, Vec3.atCenterOf((Vec3i)где));
        чем.shrink(1);
        return true;
    }

    static void уложить(BoryaEntity who, BlockPos где, Direction вдоль) {
        who.stop();
        who.setDeltaMovement(Vec3.ZERO);
        who.snapTo((double)где.getX() + 0.5, где.getY(), (double)где.getZ() + 0.5, net.minecraft.core.Direction.getYRot(вдоль), 0.0f);
        who.setYBodyRot(net.minecraft.core.Direction.getYRot(вдоль));
        who.setYHeadRot(net.minecraft.core.Direction.getYRot(вдоль));
    }

    private static boolean дошёл(BoryaEntity who, BlockPos где) {
        double dz;
        double dx = who.getX() - ((double)где.getX() + 0.5);
        return dx * dx + (dz = who.getZ() - ((double)где.getZ() + 0.5)) * dz <= 0.2025 && Math.abs(who.getY() - (double)где.getY()) < 1.0;
    }

    static boolean открыть(BoryaEntity who, ServerLevel мир, Object чей) {
        ArrayList<BlockPos> что = new ArrayList<BlockPos>(who.нораОткрыть());
        while (!что.isEmpty() && мир.getBlockState((BlockPos)что.get(0)).isAir()) {
            что.remove(0);
        }
        who.нораОткрыть(что);
        if (что.isEmpty()) {
            return true;
        }
        if (Burrow.выкопать(who, мир, (BlockPos)что.get(0), чей)) {
            что.remove(0);
            who.нораОткрыть(что);
        }
        return что.isEmpty();
    }

    static enum Шаг {
        ИДЁТ,
        КОПАЕТ,
        ЗАХОДИТ,
        ЗАКРЫВАЕТ,
        ЛЕЖИТ;

    }

    static enum Вид {
        ДОМ,
        СТЕНА,
        ВНИЗ;

    }

    private static final class Ход {
        BlockPos где;
        double сделано;
        int взмах;

        private Ход() {
        }
    }
}

