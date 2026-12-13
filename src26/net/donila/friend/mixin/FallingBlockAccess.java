/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.item.FallingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={FallingBlockEntity.class})
public interface FallingBlockAccess {
    @Accessor(value="blockState")
    @Mutable
    public void mcfriend$блок(BlockState var1);
}

