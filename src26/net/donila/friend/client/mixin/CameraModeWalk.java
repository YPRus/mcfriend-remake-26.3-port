package net.donila.friend.client.mixin;

import net.donila.friend.client.camera.БоряКамера;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Настоящий игрок остаётся на месте, пока камера смотрит глазами Бори.
 *
 * <p>{@code LocalPlayer#aiStep} читает {@code input.keyPresses} напрямую (прыжок,
 * приседание, импульс вперёд), поэтому обнуления в конце тика недостаточно —
 * ввод нужно гасить до того, как он будет применён. Мышь при этом продолжает
 * вращать обзор, так что камерой можно осматриваться.
 */
@Environment(value = EnvType.CLIENT)
@Mixin(value = LocalPlayer.class)
public abstract class CameraModeWalk {
    @Shadow
    public ClientInput input;

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void mcfriend$стоять(CallbackInfo ci) {
        if (БоряКамера.активно() && this.input != null) {
            this.input.keyPresses = Input.EMPTY;
        }
    }
}
