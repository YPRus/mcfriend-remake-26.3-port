package net.donila.friend.client.gui;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.BlendOp;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import java.util.List;
import java.util.Optional;
import net.donila.friend.client.mixin.GuiGraphicsStateAccessor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

/**
 * Shared 26.3 GUI submission helper.
 *
 * <p>The 1.21.1 code drew GUI art with immediate-mode OpenGL: it bound a raw texture id,
 * set a blend function, emitted a quad into a {@code BufferBuilder} and flushed it. 26.3 has no
 * immediate mode at all: every GUI quad is queued as a {@link BlitRenderState} carrying a
 * {@link RenderPipeline} (which owns the blend function), a texture setup (GPU view plus sampler),
 * the current 2D pose, texture coordinates and a vertex colour.
 *
 * <p>The three blend modes below reproduce exactly the three GL blend configurations the old
 * {@code SkillArt.квад} used, so glow (additive) and tint (multiplicative) art keeps its look.
 */
public final class GuiRender {
    private GuiRender() {}

    /** Which blend configuration a GUI quad is drawn with. */
    public enum Blend {
        /** GL ONE / ONE_MINUS_SRC_ALPHA - premultiplied alpha, the normal case. */
        NORMAL,
        /** GL ONE / ONE - additive glow. */
        ADDITIVE,
        /** GL ONE / ONE_MINUS_SRC_COLOR (colour) and ZERO / ONE (alpha) - additive light pass. */
        LIGHT,
        /** GL DST_COLOR / ONE_MINUS_SRC_ALPHA (colour) and ZERO / ONE (alpha) - multiplicative tint. */
        MULTIPLY
    }

    private static RenderPipeline additive;
    private static RenderPipeline multiply;
    private static RenderPipeline light;
    private static RenderPipeline normal;

    /** The premultiplied-alpha GUI pipeline, i.e. ONE / ONE_MINUS_SRC_ALPHA. */
    public static RenderPipeline normal() {
        if (normal == null) {
            normal = RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA;
        }
        return normal;
    }

    public static RenderPipeline additive() {
        if (additive == null) {
            additive = derive("pipeline/mcfriend_gui_additive",
                    new BlendFunction(BlendFactor.ONE, BlendFactor.ONE, BlendOp.ADD,
                            BlendFactor.ONE, BlendFactor.ONE, BlendOp.ADD));
        }
        return additive;
    }

    /** Additive light pass: colour ONE / ONE_MINUS_SRC_COLOR, alpha ZERO / ONE. */
    public static RenderPipeline light() {
        if (light == null) {
            light = derive("pipeline/mcfriend_gui_light",
                    new BlendFunction(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_COLOR, BlendOp.ADD,
                            BlendFactor.ZERO, BlendFactor.ONE, BlendOp.ADD));
        }
        return light;
    }

    public static RenderPipeline multiply() {
        if (multiply == null) {
            multiply = derive("pipeline/mcfriend_gui_multiply",
                    new BlendFunction(BlendFactor.DST_COLOR, BlendFactor.ONE_MINUS_SRC_ALPHA, BlendOp.ADD,
                            BlendFactor.ZERO, BlendFactor.ONE, BlendOp.ADD));
        }
        return multiply;
    }

    public static RenderPipeline pipeline(Blend blend) {
        return switch (blend) {
            case NORMAL -> normal();
            case ADDITIVE -> additive();
            case LIGHT -> light();
            case MULTIPLY -> multiply();
        };
    }

    /**
     * Builds a pipeline that is identical to the GUI textured pipeline except for its blend
     * configuration. The base pipeline's snippet is reused so shaders, vertex format, bind groups
     * and depth state stay exactly those of vanilla's GUI art pipeline.
     */
    private static RenderPipeline derive(String location, BlendFunction blend) {
        RenderPipeline base = RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA;
        List<ColorTargetState> targets = base.getColorTargetStates();
        ColorTargetState[] blendTargets = new ColorTargetState[targets.size()];
        for (int i = 0; i < blendTargets.length; i++) {
            ColorTargetState source = targets.get(i);
            blendTargets[i] = new ColorTargetState(Optional.of(blend), source.format(), source.writeMask());
        }
        RenderPipeline.Snippet snippet = new RenderPipeline.Snippet(
                base.getShaders(),
                Optional.ofNullable(base.getShaderDefines()),
                Optional.ofNullable(base.getBindGroupLayouts()),
                blendTargets,
                blendTargets.length,
                Optional.ofNullable(base.getDepthStencilState()),
                Optional.ofNullable(base.getPolygonMode()),
                Optional.of(base.isCull()),
                base.getVertexFormatBindings().toArray(new VertexFormat[0]),
                Optional.ofNullable(base.getPrimitiveTopology()),
                base.pushConstantSize());
        return RenderPipeline.builder(snippet).withLocation(location).build();
    }

    /** Queues one textured, coloured quad in the GUI extraction pipeline. */
    public static void quad(GuiGraphicsExtractor graphics, AbstractTexture texture, Blend blend,
            Matrix3x2fc pose, float x0, float y0, float x1, float y1,
            float u0, float v0, float u1, float v1, int argb) {
        quad(graphics, texture.getTextureView(), texture.getSampler(), blend, pose,
                x0, y0, x1, y1, u0, v0, u1, v1, argb);
    }

    /** Resolves a registered GUI texture by identifier and queues one quad with it. */
    public static void quad(GuiGraphicsExtractor graphics, net.minecraft.resources.Identifier texture, Blend blend,
            Matrix3x2fc pose, float x0, float y0, float x1, float y1,
            float u0, float v0, float u1, float v1, int argb) {
        quad(graphics, net.minecraft.client.Minecraft.getInstance().getTextureManager().getTexture(texture),
                blend, pose, x0, y0, x1, y1, u0, v0, u1, v1, argb);
    }

    /** Queues one textured, coloured quad in the GUI extraction pipeline. */
    public static void quad(GuiGraphicsExtractor graphics, GpuTextureView view, Object sampler, Blend blend,
            Matrix3x2fc pose, float x0, float y0, float x1, float y1,
            float u0, float v0, float u1, float v1, int argb) {
        com.mojang.renderpearl.api.textures.GpuSampler gpuSampler =
                (com.mojang.renderpearl.api.textures.GpuSampler) sampler;
        int ax0 = Math.round(x0);
        int ay0 = Math.round(y0);
        int ax1 = Math.round(x1);
        int ay1 = Math.round(y1);
        if (ax0 == ax1 || ay0 == ay1) {
            return;
        }
        TextureSetup setup = TextureSetup.singleTexture(view, gpuSampler);
        ScreenRectangle bounds = new ScreenRectangle(0, 0, graphics.guiWidth(), graphics.guiHeight());
        BlitRenderState state = new BlitRenderState(pipeline(blend), setup, new Matrix3x2f(pose),
                ax0, ay0, ax1, ay1, u0, u1, v0, v1, argb, null, bounds);
        ((GuiGraphicsStateAccessor) graphics).mcfriend$getGuiRenderState().addGuiElement(state);
    }

    /** A GPU texture backed by a mutable {@link NativeImage}, owned by the caller. */
    public static AbstractTexture imageTexture(String label, NativeImage image, boolean smooth) {
        return new ImageTexture(label, image, smooth);
    }

    /**
     * Replaces the pixels of a texture created by {@link #imageTexture}.
     *
     * <p>The encoder is handed a view of the image's direct buffer, so the previous image is only
     * released after the new one has been handed to the device — the same lifetime vanilla's
     * {@code DynamicTexture} keeps between {@code setPixels} and {@code upload}.
     */
    public static void updateImage(AbstractTexture texture, NativeImage image) {
        if (!(texture instanceof ImageTexture imageTexture)) {
            image.close();
            throw new IllegalArgumentException("texture was not created by imageTexture");
        }
        imageTexture.write(image);
    }

    private static final class ImageTexture extends AbstractTexture {
        private NativeImage retained;

        ImageTexture(String label, NativeImage image, boolean smooth) {
            GpuDevice device = RenderSystem.getDevice();
            this.texture = device.createTexture(label,
                    GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
                    GpuFormat.RGBA8_UNORM,
                    image.getWidth(), image.getHeight(), 1, 1);
            this.textureView = device.createTextureView(this.texture);
            this.sampler = RenderSystem.getSamplerCache()
                    .getRepeat(smooth ? FilterMode.LINEAR : FilterMode.NEAREST);
            this.write(image);
        }

        /** Uploads {@code image} and keeps it alive until the next upload or {@link #close()}. */
        void write(NativeImage image) {
            NativeImage previous = this.retained;
            this.retained = image;
            RenderSystem.getDevice().createCommandEncoder().writeToTexture(this.texture, image);
            if (previous != null) {
                previous.close();
            }
        }

        @Override
        public void close() {
            super.close();
            if (this.retained != null) {
                this.retained.close();
                this.retained = null;
            }
        }
    }
}