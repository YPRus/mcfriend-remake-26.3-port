/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={LookAtPlayerGoal.class})
public interface LookAtPlayerGoalAccess {
    @Accessor(value="lookAtType")
    public Class<? extends LivingEntity> mcfriend$наКого();

    @Accessor(value="lookDistance")
    public float mcfriend$докуда();

    @Accessor(value="probability")
    public float mcfriend$часто();

    @Accessor(value="onlyHorizontal")
    public boolean mcfriend$толькоВбок();
}

