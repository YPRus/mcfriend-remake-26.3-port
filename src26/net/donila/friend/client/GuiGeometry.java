package net.donila.friend.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.client.mixin.GuiGraphicsStateAccessor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

/** Queues colored GUI quads in the 26.3 extraction pipeline. */
public final class GuiGeometry {
    private GuiGeometry() {}

    public static final class Builder {
        private final List<Vertex> vertices = new ArrayList<>();

        public void vertex(float x, float y, int color) {
            vertices.add(new Vertex(x, y, color));
        }

        public void submit(GuiGraphicsExtractor graphics) {
            if (vertices.isEmpty()) return;
            Matrix3x2f pose = new Matrix3x2f(graphics.pose());
            ScreenRectangle bounds = new ScreenRectangle(0, 0, graphics.guiWidth(), graphics.guiHeight());
            ((GuiGraphicsStateAccessor) graphics).mcfriend$getGuiRenderState()
                    .addGuiElement(new QuadState(pose, List.copyOf(vertices), bounds));
        }
    }

    private record Vertex(float x, float y, int color) {}

    private record QuadState(Matrix3x2fc pose, List<Vertex> vertices, ScreenRectangle bounds)
            implements GuiElementRenderState {
        @Override
        public void buildVertices(VertexConsumer consumer) {
            for (Vertex vertex : vertices) {
                consumer.addVertexWith2DPose(pose, vertex.x(), vertex.y()).setColor(vertex.color());
            }
        }

        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }

        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }
    }
}
