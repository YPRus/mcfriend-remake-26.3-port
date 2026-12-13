/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;

@Environment(value=EnvType.CLIENT)
public class WalkerRenderer
extends HumanoidMobRenderer<WalkerEntity, AvatarRenderState, PlayerModel> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace((String)"textures/entity/player/slim/alex.png");
    private final Identifier skin;
    private final PlayerModelType типМодели;

    public WalkerRenderer(EntityRendererProvider.Context context) {
        this(context, TEXTURE);
    }

    protected WalkerRenderer(EntityRendererProvider.Context context, Identifier skin) {
        this(context, skin, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true));
    }

    protected WalkerRenderer(EntityRendererProvider.Context context, Identifier skin, PlayerModel модель) {
        this(context, skin, модель, PlayerModelType.SLIM);
    }

    protected WalkerRenderer(EntityRendererProvider.Context context, Identifier skin, PlayerModel модель, PlayerModelType типМодели) {
        super(context, модель, 0.5f);
        this.skin = skin;
        this.типМодели = типМодели;
    }

    public AvatarRenderState createRenderState() {
        return new AvatarRenderState();
    }

    public void extractRenderState(WalkerEntity entity, AvatarRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.showHat = true;
        state.showJacket = true;
        state.showLeftPants = true;
        state.showRightPants = true;
        state.showLeftSleeve = true;
        state.showRightSleeve = true;
        // 26.3 resolves avatar textures from the render state, not from EntityRenderer#getTextureLocation.
        state.skin = WalkerRenderer.фиксированнаяКожа(this.skin, this.типМодели);
    }

    /**
     * Builds the {@link PlayerSkin} a 26.3 avatar renderer samples. The mod's skins are plain
     * textures, so only the body texture and the model type carry information; cape and elytra are
     * absent, exactly like a player who has only uploaded a skin.
     */
    public static PlayerSkin фиксированнаяКожа(Identifier путь, PlayerModelType тип) {
        return PlayerSkin.insecure(new ТекстурнаяСсылка(путь), null, null, тип);
    }

    /** A {@link ClientAsset.Texture} that always resolves to one mod texture. */
    public record ТекстурнаяСсылка(Identifier id) implements ClientAsset.Texture {
        @Override
        public Identifier texturePath() {
            return this.id;
        }
    }

    public Identifier getTextureLocation(AvatarRenderState state) {
        return this.skin;
    }

    protected void setupRotations(AvatarRenderState state, PoseStack stack, float bodyRot, float scale) {
        super.setupRotations(state, stack, bodyRot, scale);
        if (state.swimAmount > 0.0f) {
            float lie = state.isInWater ? -90.0f - state.xRot : -90.0f;
            stack.rotateDegrees(Axis.XP, Mth.lerp(state.swimAmount, 0.0f, lie));
            if (state.isVisuallySwimming) stack.translate(0.0f, -1.0f, 0.3f);
        }
    }
}
