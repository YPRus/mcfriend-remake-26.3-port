package net.donila.friend.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** AvAI 0.1 virtualizes any distant living non-player entity, even persistent companions. */
@Pseudo
@Mixin(targets = "com.avai.entity.virtual.EntityVirtualizationManager", remap = false)
public abstract class AvaiCompanionPersistence {
    @Inject(method = "isEligible(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"),
            cancellable = true, require = 0)
    private static void mcfriend$keepCompanionInWorld(LivingEntity entity, CallbackInfoReturnable<Boolean> result) {
        if (entity instanceof BoryaEntity) {
            result.setReturnValue(false);
        }
    }
}
