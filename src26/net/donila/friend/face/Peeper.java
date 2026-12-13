/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;

import java.util.List;
import net.donila.friend.face.Eyes;
import net.donila.friend.face.Faced;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

public class Peeper
extends PathfinderMob
implements Faced {
    private static final EntityDataAccessor<CompoundTag> FACE = SynchedEntityData.defineId(Peeper.class, (EntityDataSerializer)net.donila.friend.entity.NbtTrackedData.COMPOUND);
    private final Eyes eyes = new Eyes((Mob)this, FACE);

    public Peeper(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setCustomName((Component)Component.literal((String)"Лупоглазыч"));
        this.setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    public Eyes eyes() {
        return this.eyes;
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FACE, Eyes.начало());
    }

    protected void initGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    public void tick() {
        super.tick();
        this.eyes.tick();
    }

    @Override
    protected void actuallyHurt(net.minecraft.server.level.ServerLevel level, DamageSource source, float amount) {
        super.actuallyHurt(level, source, amount);
        this.eyes.ударили(source);
    }

    public int getHeadRotSpeed() {
        return this.eyes.getHeadRotSpeed();
    }

    public int getMaxHeadRotation() {
        return this.eyes.getMaxHeadYRot();
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (this.eyes == null) {
            return;
        }
        this.eyes.число(data);
    }

    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> entries) {
        super.onSyncedDataUpdated(entries);
        if (this.eyes == null) {
            return;
        }
        this.eyes.числа(entries);
    }

    public boolean isPushable() {
        return false;
    }
}
