/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Gaze;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;

final class Bunker {
    static final int СТАВИТЬ = 4;
    static final int СТАВИТЬ_ВПЛОТНУЮ = 2;
    static final double ВПЛОТНУЮ = 3.0;
    static final int ЖДЁТ_КЛЕТКУ = 20;
    static final int ОТТОЛКНУТЬ_РАЗ = 2;
    static final int ОТТОЛКНУТЬ_КАЖДЫЕ = 12;
    static final double НА_МЕСТЕ = 0.8;
    final BlockPos низ;
    private final List<BlockPos> надо = new ArrayList<BlockPos>();
    final List<BlockPos> поставлено = new ArrayList<BlockPos>();
    private final List<Direction> стороны = new ArrayList<Direction>();
    private int верх;
    private long ставитьВ;
    private int ждал;
    private int неНаЗемле;
    int толкнул;
    private long толкнутьВ;

    private Bunker(BlockPos низ) {
        this.низ = низ.immutable();
    }

    static Bunker вокруг(BoryaEntity who, ServerLevel мир, Mob от) {
        if (who.isInWater() || who.isInLava()) {
            return null;
        }
        BlockPos низ = who.blockPosition();
        for (int i = 0; i < 3 && Bunker.пусто(мир, низ.below()); ++i) {
            низ = низ.below();
        }
        if (Bunker.пусто(мир, низ.below()) || !низ.equals(who.blockPosition()) && !мир.getFluidState(низ).isEmpty()) {
            return null;
        }
        Bunker коробка = new Bunker(низ);
        if (!коробка.расчёт(who, мир, от) || коробка.надо.isEmpty() || Burrow.блоков(who) < коробка.надо.size()) {
            return null;
        }
        return коробка;
    }

    private static boolean пусто(ServerLevel мир, BlockPos где) {
        return мир.getBlockState(где).getCollisionShape((BlockGetter)мир, где).isEmpty();
    }

    private boolean расчёт(BoryaEntity who, ServerLevel мир, Mob от) {
        this.надо.clear();
        this.стороны.clear();
        double ноги = who.onGround() && this.низ.equals(who.blockPosition()) ? who.getY() : Terrain.footHeight((BlockGetter)мир, this.низ);
        this.верх = Mth.floor((double)(ноги + (double)who.getBbHeight() - 0.001));
        this.стороны.addAll(Direction.Plane.HORIZONTAL.stream().toList());
        if (от != null) {
            double dx = от.getX() - ((double)this.низ.getX() + 0.5);
            double dz = от.getZ() - ((double)this.низ.getZ() + 0.5);
            this.стороны.sort(Comparator.comparingDouble(к -> -((double)к.getStepX() * dx + (double)к.getStepZ() * dz)));
        }
        for (Direction сторона : this.стороны) {
            BlockPos рядом = this.низ.relative(сторона);
            for (int y = this.низ.getY(); y <= this.верх; ++y) {
                if (this.учесть(мир, new BlockPos(рядом.getX(), y, рядом.getZ()))) continue;
                return false;
            }
        }
        return this.учесть(мир, new BlockPos(this.низ.getX(), this.верх + 1, this.низ.getZ()));
    }

    private boolean учесть(ServerLevel мир, BlockPos где) {
        BlockState s = мир.getBlockState(где);
        if (s.isCollisionShapeFullBlock((BlockGetter)мир, где)) {
            return true;
        }
        if (s.isAir() || s.canBeReplaced()) {
            this.надо.add(где);
            return true;
        }
        return false;
    }

    boolean ждёт() {
        return this.ждал > 0;
    }

    boolean готов() {
        return this.надо.isEmpty();
    }

    boolean наМесте(BoryaEntity who) {
        double dx = who.getX() - ((double)this.низ.getX() + 0.5);
        double dz = who.getZ() - ((double)this.низ.getZ() + 0.5);
        double dy = who.getY() - (double)this.низ.getY();
        return dx * dx + dz * dz <= 0.6400000000000001 && dy >= -1.5 && dy <= 3.5;
    }

    void держать(BoryaEntity who) {
        Vec3 v = who.getDeltaMovement();
        who.setDeltaMovement(0.0, v.y, 0.0);
        who.snapTo((double)this.низ.getX() + 0.5, who.getY(), (double)this.низ.getZ() + 0.5, who.getYRot(), who.getXRot());
    }

    boolean строить(BoryaEntity who, ServerLevel мир) {
        long сейчас = мир.getGameTime();
        this.держать(who);
        if (сейчас < this.ставитьВ) {
            return true;
        }
        this.надо.removeIf(где -> мир.getBlockState(где).isCollisionShapeFullBlock((BlockGetter)мир, где));
        if (this.надо.isEmpty()) {
            return true;
        }
        Mob злой = who.враги().нацелился(who);
        BlockPos куда = null;
        double ближе = Double.MAX_VALUE;
        for (BlockPos где2 : this.надо) {
            double даль;
            if (Bunker.занята(who, мир, где2)) continue;
            boolean крыша = где2.getX() == this.низ.getX() && где2.getZ() == this.низ.getZ();
            double d = даль = злой == null || крыша ? 8.988465674311579E307 : злой.distanceToSqr(Vec3.atCenterOf((Vec3i)где2));
            if (куда != null && !(даль < ближе)) continue;
            куда = где2;
            ближе = даль;
        }
        if (куда == null) {
            this.оттолкнуть(who, мир, сейчас);
            return ++this.ждал < 20;
        }
        if (!who.onGround() && куда.getX() == this.низ.getX() && куда.getZ() == this.низ.getZ() && this.неНаЗемле++ < 20) {
            return true;
        }
        this.ждал = 0;
        if (!Burrow.поставить(who, мир, куда)) {
            return false;
        }
        this.надо.remove(куда);
        this.поставлено.add(куда);
        this.ставитьВ = сейчас + (long)(who.враги().рядом(who, 3.0) ? 2 : 4);
        return true;
    }

    private void оттолкнуть(BoryaEntity who, ServerLevel мир, long сейчас) {
        if (this.толкнул >= 2 || сейчас < this.толкнутьВ) {
            return;
        }
        for (BlockPos где : this.надо) {
            Iterator iterator = мир.getEntitiesOfClass(Mob.class, new AABB(где), кто -> кто.isAlive() && Enemies.злой(кто)).iterator();
            if (!iterator.hasNext()) continue;
            Mob злой = (Mob)iterator.next();
            ++this.толкнул;
            this.толкнутьВ = сейчас + 12L;
            Bunker.оттолкнуть(who, злой);
            return;
        }
    }

    static void оттолкнуть(BoryaEntity who, Mob злой) {
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        who.playSound(SoundEvents.PLAYER_ATTACK_WEAK, 1.0f, 1.0f);
        Gaze.глазами(who, (Entity)злой);
        злой.hurtOrSimulate(who.damageSources().mobAttack((LivingEntity)who), 2.0f);
        McFriend.LOGGER.info("Боря: {} мешает спрятаться — ударил, чтобы отлетел", злой.getType().getDescription().getString());
    }

    private static boolean занята(BoryaEntity who, ServerLevel мир, BlockPos где) {
        return !мир.getEntitiesOfClass(LivingEntity.class, new AABB(где), кто -> кто.isAlive() && !кто.isSpectator()).isEmpty();
    }

    List<BlockPos> чтоЛомать(BoryaEntity who, ServerLevel мир) {
        ArrayList выход = new ArrayList();
        for (int i = this.стороны.size() - 1; i >= 0 && выход.isEmpty(); --i) {
            BlockPos рядом = this.низ.relative(this.стороны.get(i));
            ArrayList<BlockPos> сторона = new ArrayList<BlockPos>();
            for (int y = this.верх; y >= this.низ.getY(); --y) {
                сторона.add(new BlockPos(рядом.getX(), y, рядом.getZ()));
            }
            if (!this.поставлено.containsAll(сторона)) continue;
            выход.addAll(сторона);
        }
        ArrayList<BlockPos> что = new ArrayList<BlockPos>(выход);
        for (BlockPos где : this.поставлено) {
            BlockState s = мир.getBlockState(где);
            if (что.contains(где) || !(Breaking.ticks((BlockGetter)мир, где, s, Burrow.лучшийДля(who, s)) <= 60.0)) continue;
            что.add(где);
        }
        return что.isEmpty() ? new ArrayList<BlockPos>(this.поставлено) : что;
    }
}

