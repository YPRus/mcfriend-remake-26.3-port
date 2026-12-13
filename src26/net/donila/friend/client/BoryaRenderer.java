/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.client.BoryaModel;
import net.donila.friend.client.BubbleHud;
import net.donila.friend.client.Bubbles;
import net.donila.friend.client.FaceLayer;
import net.donila.friend.client.WalkerRenderer;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

@Environment(value=EnvType.CLIENT)
public class BoryaRenderer
extends WalkerRenderer {
    private static final Identifier SKIN = McFriend.id("textures/entity/borya2.png");
    /** Counts render submissions so the layer dispatch can be traced without a debugger. */
    private static final java.util.concurrent.atomic.AtomicLong SUBMITS = new java.util.concurrent.atomic.AtomicLong();

    public BoryaRenderer(EntityRendererProvider.Context context) {
        super(context, SKIN, new BoryaModel(context.bakeLayer(ModelLayers.PLAYER_SLIM)));
        this.addLayer(new FaceLayer(this));
        net.donila.friend.McFriend.LOGGER.info("FACE | BoryaRenderer constructed, FaceLayer registered");
        this.addLayer(new HumanoidArmorLayer<>(this,
            ArmorModelSet.bake(ModelLayers.PLAYER_SLIM_ARMOR, context.getModelSet(), part -> new HumanoidModel<AvatarRenderState>(part)),
            context.getEquipmentRenderer()));
    }

    @Override
    public BoryaRenderState createRenderState() {
        return new BoryaRenderState();
    }

    @Override
    public void extractRenderState(WalkerEntity who, AvatarRenderState base, float partialTick) {
        super.extractRenderState(who, base, partialTick);
        BoryaRenderState state = (BoryaRenderState) base;
        state.faceEntity = who;
        state.showingItem = who instanceof net.donila.friend.entity.BoryaEntity borya && borya.показывает();
        var offhand = who.getOffhandItem();
        state.offhandDisplayItem = (offhand.getItem() instanceof net.minecraft.world.item.BlockItem flower && flower.getBlock().defaultBlockState().is(net.minecraft.tags.BlockTags.FLOWERS))
            || offhand.typeHolder().is(net.minecraft.tags.ItemTags.FISHES)
            || offhand.typeHolder().is(net.minecraft.tags.ItemTags.SWORDS)
            || offhand.typeHolder().is(net.minecraft.tags.ItemTags.AXES);
        state.sleeping = who.isSleeping();
        state.swimming = who.isSwimming();
        state.grounded = who.onGround();
        var mainhand = who.getMainHandItem();
        state.mainHandEmpty = mainhand.isEmpty();
        state.mainHandSword = mainhand.typeHolder().is(net.minecraft.tags.ItemTags.SWORDS);
        state.mainHandTool = mainhand.typeHolder().is(net.minecraft.tags.ItemTags.PICKAXES)
            || mainhand.typeHolder().is(net.minecraft.tags.ItemTags.AXES)
            || mainhand.typeHolder().is(net.minecraft.tags.ItemTags.SHOVELS);
        state.handSwingProgress = who.getSwingAnimation(partialTick);
        state.partialTick = partialTick;
        state.bubbleLines = BubbleHud.надГоловой() ? Bubbles.lines(who) : java.util.List.of();
        state.rightArmPose = who.isUsingItem() && who.getUseItem().is(net.minecraft.world.item.Items.BOW)
            ? HumanoidModel.ArmPose.BOW_AND_ARROW : HumanoidModel.ArmPose.EMPTY;
        state.leftArmPose = who.isUsingItem() && who.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND
            && who.getUseItem().is(net.minecraft.world.item.Items.SHIELD)
            ? HumanoidModel.ArmPose.BLOCK : HumanoidModel.ArmPose.EMPTY;
    }

    @Override
    public Vec3 getRenderOffset(AvatarRenderState state) {
        return state.isCrouching ? new Vec3(0.0, -0.125, 0.0) : super.getRenderOffset(state);
    }

    @Override
    public void submit(AvatarRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        long submit = BoryaRenderer.SUBMITS.getAndIncrement();
        if (submit < 3L || submit % 600L == 0L) {
            McFriend.LOGGER.info("FACE | render submit n={} state={} faceEntity={}", submit,
                    state.getClass().getSimpleName(), ((BoryaRenderState) state).faceEntity);
        }
        // В первом лице камеры Бори сам Боря не рисуется: иначе его голова, лицо и
        // броня закрывают весь обзор. Проверка только на клиенте и только для того
        // Бори, в глазах которого стоит камера.
        if (state instanceof BoryaRenderState свой && net.donila.friend.client.camera.БоряКамера.скрыть(свой.faceEntity)) {
            return;
        }
        super.submit(state, pose, collector, camera);
        Bubbles.submit((BoryaRenderState) state, pose, collector, camera);
    }
}
