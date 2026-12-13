/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.donila.friend.entity.FriendEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;

public class PickUpGoal
extends Goal {
    private static final double SEARCH_RANGE = 10.0;
    private static final double GRAB_RANGE = 3.2;
    private static final int GIVE_UP_TICKS = 100;
    private static final int CANDIDATES = 3;
    private final FriendEntity friend;
    private ItemEntity target;
    private int walkedTicks;
    private int failedMoves;

    public PickUpGoal(FriendEntity friend) {
        this.friend = friend;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public boolean canUse() {
        this.target = this.nearest();
        return this.target != null;
    }

    public boolean canContinueToUse() {
        return this.target != null && this.target.isAlive() && !this.target.isRemoved() && this.walkedTicks < 100;
    }

    public void start() {
        this.walkedTicks = 0;
        this.failedMoves = 0;
    }

    public void stop() {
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
        this.friend.getLookControl().setLookAt((Entity)this.target, 30.0f, 30.0f);
        if (this.friend.distanceToSqr((Entity)this.target) <= 10.240000000000002) {
            this.friend.collect(this.target);
            this.target = null;
            return;
        }
        ++this.walkedTicks;
        if (this.friend.getNavigation().isStuck()) {
            this.target = null;
            return;
        }
        if (!this.friend.getNavigation().isDone()) {
            return;
        }
        if (!this.friend.getNavigation().moveTo((Entity)this.target, 1.1) && ++this.failedMoves > 3) {
            this.target = null;
        }
    }

    private ItemEntity nearest() {
        AABB around = this.friend.getBoundingBox().inflate(10.0, 4.0, 10.0);
        List<ItemEntity> items = this.friend.level().getEntitiesOfClass(ItemEntity.class, around, item -> item.isAlive() && !item.hasPickUpDelay() && !item.getItem().isEmpty() && this.friend.canGather(item.getItem()));
        items.sort(Comparator.comparingDouble(arg_0 -> ((FriendEntity)this.friend).distanceToSqr(arg_0)));
        int checked = 0;
        for (ItemEntity item2 : items) {
            if (checked++ >= 3) break;
            if (!this.friend.canWalkTo(item2.blockPosition())) continue;
            return item2;
        }
        return null;
    }
}

