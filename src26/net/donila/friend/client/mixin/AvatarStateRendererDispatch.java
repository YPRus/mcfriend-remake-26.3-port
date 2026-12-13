package net.donila.friend.client.mixin;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes 26.3 dispatch rendering by entity type again for custom avatar-shaped renderers.
 *
 * <p>26.3 split entity rendering in two: {@code EntityRenderDispatcher#extractEntity} picks the
 * renderer from the <em>entity</em> (so a mod renderer is used for extraction), but
 * {@code EntityRenderDispatcher#submit} picks it from the <em>render state</em> and short-circuits
 * every {@code AvatarRenderState} to the vanilla per-skin {@code playerRenderers} map:
 *
 * <pre>
 * getRenderer(EntityRenderState state) {
 *     if (state instanceof AvatarRenderState avatar) return getRenderer(avatar); // playerRenderers
 *     return renderers.get(state.entityType);
 * }
 * </pre>
 *
 * <p>Any mod entity that reuses the player model therefore extracts into its own render state but is
 * then submitted by the vanilla {@link AvatarRenderer}. For Borya that meant his renderer (and with
 * it {@code FaceLayer}, his model animation and his speech bubbles) was never called: the log showed
 * "BoryaRenderer constructed" plus {@code extractRenderState} in stack traces, but no
 * {@code submit}. Restoring the type lookup for those states is exactly the pre-26.3 behaviour and
 * leaves vanilla players untouched, because their type-map entry is an {@link AvatarRenderer} too and
 * is skipped here, keeping the skin-based lookup for them.
 */
@Environment(value = EnvType.CLIENT)
@Mixin(value = EntityRenderDispatcher.class)
public abstract class AvatarStateRendererDispatch {
    @Shadow
    private Map<EntityType<?>, EntityRenderer<?, ?>> renderers;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(
        method = "getRenderer(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)Lnet/minecraft/client/renderer/entity/EntityRenderer;",
        at = @At("HEAD"),
        cancellable = true)
    private void mcfriend$поТипуСущности(EntityRenderState state, CallbackInfoReturnable<EntityRenderer> ответ) {
        if (!(state instanceof AvatarRenderState)) {
            return;
        }
        EntityType<?> тип = state.entityType;
        if (тип == null) {
            return;
        }
        EntityRenderer<?, ?> свой = this.renderers.get(тип);
        if (свой == null || свой instanceof AvatarRenderer<?>) {
            return;
        }
        ответ.setReturnValue((EntityRenderer) свой);
    }
}
