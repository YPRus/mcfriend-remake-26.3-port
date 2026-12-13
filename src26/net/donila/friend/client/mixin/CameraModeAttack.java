package net.donila.friend.client.mixin;

import net.donila.friend.client.camera.БоряКамера;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Пока включён просмотр глазами Бори, игрок не должен случайно бить, копать или
 * использовать предметы: мышь и клавиши всё ещё принадлежат настоящему игроку.
 */
@Environment(value = EnvType.CLIENT)
@Mixin(value = Minecraft.class)
public abstract class CameraModeAttack {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void mcfriend$неБить(CallbackInfoReturnable<Boolean> ответ) {
        if (БоряКамера.активно()) {
            ответ.setReturnValue(false);
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void mcfriend$неИспользовать(CallbackInfo ci) {
        if (БоряКамера.активно()) {
            ci.cancel();
        }
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void mcfriend$неЛомать(boolean ломать, CallbackInfo ci) {
        if (БоряКамера.активно()) {
            ci.cancel();
        }
    }
}
