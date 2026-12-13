/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={SynchedEntityData.class})
public interface SynchedEntityDataAccess {
    @Accessor(value="itemsById")
    public SynchedEntityData.DataItem<?>[] mcfriend$все();
}

