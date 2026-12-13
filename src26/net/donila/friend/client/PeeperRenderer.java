/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.client.FaceLayer;
import net.donila.friend.face.Peeper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

@Environment(value=EnvType.CLIENT)
public class PeeperRenderer
extends HumanoidMobRenderer<Peeper, AvatarRenderState, PlayerModel> {
    private static final Identifier SKIN = McFriend.id("textures/entity/borya2.png");

    public PeeperRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true), 0.5f);
        this.addLayer(new FaceLayer(this));
    }

    @Override
    public BoryaRenderState createRenderState() {
        return new BoryaRenderState();
    }

    @Override
    public void extractRenderState(Peeper peeper, AvatarRenderState state, float partialTick) {
        super.extractRenderState(peeper, state, partialTick);
        BoryaRenderState faceState = (BoryaRenderState) state;
        faceState.faceEntity = peeper;
        faceState.partialTick = partialTick;
        state.showHat = true;
        state.showJacket = true;
        state.showLeftPants = true;
        state.showRightPants = true;
        state.showLeftSleeve = true;
        state.showRightSleeve = true;
    }

    @Override
    public Identifier getTextureLocation(AvatarRenderState state) {
        return SKIN;
    }
}
