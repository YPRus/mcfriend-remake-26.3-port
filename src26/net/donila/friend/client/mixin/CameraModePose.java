package net.donila.friend.client.mixin;

import net.donila.friend.client.camera.БоряКамера;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraModePose {
    @Shadow private Entity entity;
    @Shadow private float eyeHeightOld;
    @Shadow private float eyeHeight;

    @Inject(method = "alignWithEntity", at = @At("HEAD"))
    private void mcfriend$copyBoryaPose(float partialTick, CallbackInfo callback) {
        БоряКамера.обновитьПоложение(entity, eyeHeightOld, eyeHeight);
    }
}
