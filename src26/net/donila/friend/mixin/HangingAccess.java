/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={HangingEntity.class})
public interface HangingAccess {
    @Invoker(value="setDirection")
    public void mcfriend$сторона(Direction var1);
}

