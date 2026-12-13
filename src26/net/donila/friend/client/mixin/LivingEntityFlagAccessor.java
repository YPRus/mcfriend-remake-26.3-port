package net.donila.friend.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 26.3 replaced {@code LivingEntity#preferredHand} with the living-entity flag bit 2, read
 * back through {@code getUsedItemHand()}. The flag setter is protected, so client code that
 * mirrors a remote entity's arm pose (the Borya window copies) needs this invoker to keep
 * setting it exactly like the old public field did.
 */
@Environment(value=EnvType.CLIENT)
@Mixin(value={LivingEntity.class})
public interface LivingEntityFlagAccessor {
    @Invoker(value="setLivingEntityFlag")
    void mcfriend$setLivingEntityFlag(int flag, boolean value);
}