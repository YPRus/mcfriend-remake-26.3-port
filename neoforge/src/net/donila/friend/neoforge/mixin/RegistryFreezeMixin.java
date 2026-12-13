package net.donila.friend.neoforge.mixin;

import net.donila.friend.neoforge.McFriendNeoForge;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The original mod registers entities/items/sounds in static initializers.
 * NeoForge freezes built-in registries before mod construction, so allow writes
 * while the original initializer is running.
 */
@Mixin(MappedRegistry.class)
public abstract class RegistryFreezeMixin {
    @Inject(method = "validateWrite()V", at = @At("HEAD"), cancellable = true)
    private void mcfriend$allowWrite(CallbackInfo ci) {
        if (McFriendNeoForge.registering) ci.cancel();
    }

    @Inject(method = "validateWrite(Lnet/minecraft/resources/ResourceKey;)V", at = @At("HEAD"), cancellable = true)
    private void mcfriend$allowWriteKey(ResourceKey<?> key, CallbackInfo ci) {
        if (McFriendNeoForge.registering) ci.cancel();
    }
}
