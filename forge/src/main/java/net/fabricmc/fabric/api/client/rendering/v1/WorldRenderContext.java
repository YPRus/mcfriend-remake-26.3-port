package net.fabricmc.fabric.api.client.rendering.v1;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;

public final class WorldRenderContext {
    private final PoseStack poseStack;
    private final Camera camera;
    private final ClientLevel level;
    private final MultiBufferSource consumers;
    private final float tickDelta;

    public WorldRenderContext(PoseStack poseStack, Camera camera, ClientLevel level, MultiBufferSource consumers, float tickDelta) {
        this.poseStack = poseStack;
        this.camera = camera;
        this.level = level;
        this.consumers = consumers;
        this.tickDelta = tickDelta;
    }

    public PoseStack matrixStack() { return poseStack; }
    public Camera camera() { return camera; }
    public ClientLevel world() { return level; }
    public MultiBufferSource consumers() { return consumers; }
    public float tickDelta() { return tickDelta; }
}
