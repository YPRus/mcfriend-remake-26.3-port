package net.donila.friend.mixin;

import net.donila.friend.animation.SwingOverrideAccess;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.3 derives the hand-swing progress from its own swing state, which cannot be
 * assigned from outside. Borya's window renders client-side copies of entities
 * built from a network snapshot, so they need to report the progress that the
 * server sent instead of the local (always idle) swing state.
 */
@Mixin(LivingEntity.class)
public abstract class SwingOverrideMixin implements SwingOverrideAccess {
    @Unique
    private float mcfriend$swingOverride = -1.0f;

    @Override
    public void mcfriend$swingOverride(float value) {
        this.mcfriend$swingOverride = value;
    }

    @Override
    public float mcfriend$swingOverrideValue() {
        return this.mcfriend$swingOverride;
    }

    @Inject(method = "getSwingAnimation(F)F", at = @At("HEAD"), cancellable = true)
    private void mcfriend$useSwingOverride(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (this.mcfriend$swingOverride >= 0.0f) {
            cir.setReturnValue(this.mcfriend$swingOverride);
        }
    }
}
