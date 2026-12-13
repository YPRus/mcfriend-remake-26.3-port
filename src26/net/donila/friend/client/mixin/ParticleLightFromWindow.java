/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.mixin;

import net.donila.friend.client.okno.МирКопия;
import net.donila.friend.client.okno.ОкноБориScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(value=EnvType.CLIENT)
@Mixin(value={Particle.class})
public abstract class ParticleLightFromWindow {
    @Shadow
    protected double x;
    @Shadow
    protected double y;
    @Shadow
    protected double z;
    @Shadow
    @Final
    protected ClientLevel level;

    /*
     * 26.3 renamed Particle#getBrightness to getLightCoords(float) and moved the light
     * packing into LightCoordsUtil. The injected body keeps the original intent: while the
     * Borya window is open, particles that belong to a chunk the client level does not have
     * are lit from the copied window world instead.
     */
    @Inject(method={"getLightCoords"}, at={@At(value="HEAD")}, cancellable=true)
    private void mcfriend$светОкна(float доля, CallbackInfoReturnable<Integer> ответ) {
        if (!(Minecraft.getInstance().gui.screen() instanceof ОкноБориScreen)) {
            return;
        }
        BlockPos где = BlockPos.containing((double)this.x, (double)this.y, (double)this.z);
        if (!this.level.hasChunkAt(где) && МирКопия.ОН.есть(где)) {
            ответ.setReturnValue(LightCoordsUtil.getLightCoords(МирКопия.ОН, где));
        }
    }
}