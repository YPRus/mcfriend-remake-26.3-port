/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.EnumSet;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.perception.Eyes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class MineGoal
extends Goal {
    static final double REACH = 3.2;
    private static final int SWING_TICKS = 6;
    private static final int GIVE_UP_TICKS = 100;
    private final FriendEntity friend;
    private BlockPos target;
    private double progress;
    private int walkedTicks;
    private int sinceSwing;

    public MineGoal(FriendEntity friend) {
        this.friend = friend;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public boolean canUse() {
        if (!this.friend.hasPickaxe()) {
            return false;
        }
        BlockPos wanted = this.friend.getMiningTarget();
        if (wanted == null) {
            return false;
        }
        if (!this.friend.canWalkTo(wanted)) {
            this.friend.forgetMiningTarget(wanted);
            return false;
        }
        return true;
    }

    public boolean canContinueToUse() {
        if (this.target == null || !this.friend.hasPickaxe()) {
            return false;
        }
        if (!Eyes.isOre(this.friend.level().getBlockState(this.target))) {
            return false;
        }
        return this.walkedTicks < 100;
    }

    public void start() {
        this.target = this.friend.getMiningTarget();
        this.progress = 0.0;
        this.walkedTicks = 0;
        this.sinceSwing = 0;
    }

    public void stop() {
        this.clearCracks();
        if (this.target != null && this.walkedTicks >= 100) {
            this.friend.forgetMiningTarget(this.target);
        }
        this.target = null;
        this.friend.getNavigation().stop();
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void tick() {
        if (this.target == null) {
            return;
        }
        Vec3 centre = Vec3.atCenterOf((Vec3i)this.target);
        this.friend.getLookControl().setLookAt(centre.x, centre.y, centre.z);
        double distance = this.friend.getEyePosition().distanceTo(centre);
        if (distance > 3.2) {
            double toCurrent;
            BlockPos current = this.friend.getMiningTarget();
            if (current != null && !current.equals(this.target) && (toCurrent = this.friend.getEyePosition().distanceTo(Vec3.atCenterOf((Vec3i)current))) < distance) {
                this.clearCracks();
                this.target = current;
                this.progress = 0.0;
                this.walkedTicks = 0;
                this.friend.getNavigation().stop();
                return;
            }
            ++this.walkedTicks;
            this.progress = 0.0;
            this.clearCracks();
            if (this.friend.getNavigation().isStuck()) {
                this.friend.forgetMiningTarget(this.target);
                this.target = null;
                return;
            }
            if (this.friend.getNavigation().isDone()) {
                this.friend.getNavigation().moveTo(centre.x, centre.y, centre.z, 1.0);
            }
            return;
        }
        this.friend.getNavigation().stop();
        BlockState state = this.friend.level().getBlockState(this.target);
        if (++this.sinceSwing >= 6) {
            this.sinceSwing = 0;
            this.friend.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            SoundType sound = state.getSoundType();
            this.friend.level().playSound(null, this.target, sound.getHitSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0f) / 8.0f, sound.getPitch() * 0.5f);
            this.spitChips(state);
        }
        this.progress += this.stepFor(state);
        this.friend.level().destroyBlockProgress(this.friend.getId(), this.target, Math.min(9, (int)(this.progress * 10.0)));
        if (this.progress >= 1.0) {
            this.friend.level().destroyBlock(this.target, true, (Entity)this.friend, 512);
            this.friend.onMined(this.target);
            this.clearCracks();
            this.target = null;
        }
    }

    private double stepFor(BlockState state) {
        float hardness = state.getDestroySpeed((BlockGetter)this.friend.level(), this.target);
        if (hardness < 0.0f) {
            return 0.0;
        }
        if (hardness == 0.0f) {
            return 1.0;
        }
        ItemStack tool = this.friend.getItemBySlot(EquipmentSlot.MAINHAND);
        float speed = tool.getDestroySpeed(state);
        boolean right = tool.isCorrectToolForDrops(state);
        return (double)(speed / hardness) / (right ? 30.0 : 100.0);
    }

    private void spitChips(BlockState state) {
        Level Level = this.friend.level();
        if (!(Level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level = (ServerLevel)Level;
        Vec3 centre = Vec3.atCenterOf((Vec3i)this.target);
        Vec3 toFriend = this.friend.getEyePosition().subtract(centre);
        Direction face = Direction.getApproximateNearest((double)toFriend.x, (double)toFriend.y, (double)toFriend.z);
        Vec3 spot = centre.add((double)face.getStepX() * 0.55, (double)face.getStepY() * 0.55, (double)face.getStepZ() * 0.55);
        level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, state), spot.x, spot.y, spot.z, 6, 0.12, 0.12, 0.12, 0.02);
    }

    private void clearCracks() {
        if (this.target != null) {
            this.friend.level().destroyBlockProgress(this.friend.getId(), this.target, -1);
        }
    }

    public static boolean isPickaxe(ItemStack stack) {
        return stack.typeHolder().is(ItemTags.PICKAXES);
    }
}

