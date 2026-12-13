package net.donila.friend.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Shared 26.3 debug primitives submitted during Fabric's collect-submits phase. */
final class WorldDebugGeometry {
    private WorldDebugGeometry() {}

    static void filledBox(LevelRenderContext context, AABB box, int argb) {
        PoseStack pose = context.poseStack();
        context.submitNodeCollector().submitCustomGeometry(pose, RenderTypes.debugQuads(),
            (matrix, out) -> {
                double x0=box.minX, y0=box.minY, z0=box.minZ;
                double x1=box.maxX, y1=box.maxY, z1=box.maxZ;
                quad(out,matrix,x0,y0,z0,x1,y0,z0,x1,y1,z0,x0,y1,z0,argb);
                quad(out,matrix,x1,y0,z1,x0,y0,z1,x0,y1,z1,x1,y1,z1,argb);
                quad(out,matrix,x0,y0,z1,x0,y0,z0,x0,y1,z0,x0,y1,z1,argb);
                quad(out,matrix,x1,y0,z0,x1,y0,z1,x1,y1,z1,x1,y1,z0,argb);
                quad(out,matrix,x0,y1,z0,x1,y1,z0,x1,y1,z1,x0,y1,z1,argb);
                quad(out,matrix,x0,y0,z1,x1,y0,z1,x1,y0,z0,x0,y0,z0,argb);
            });
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose,
                             double ax,double ay,double az,double bx,double by,double bz,
                             double cx,double cy,double cz,double dx,double dy,double dz,int color) {
        vertex(out,pose,ax,ay,az,color); vertex(out,pose,bx,by,bz,color);
        vertex(out,pose,cx,cy,cz,color); vertex(out,pose,dx,dy,dz,color);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose,double x,double y,double z,int color) {
        out.addVertex(pose,(float)x,(float)y,(float)z).setColor(color);
    }

    static void line(LevelRenderContext context, Vec3 a, Vec3 b, int color, float width) {
        line(context, a, b, color, width, false);
    }

    static void line(LevelRenderContext context, Vec3 a, Vec3 b, int color, float width, boolean depthTest) {
        context.submitNodeCollector().submitCustomGeometry(context.poseStack(),
            depthTest ? RenderTypes.linesTranslucent() : RenderTypes.linesTranslucentNoDepthWrite(),
            (pose,out) -> {
                Vec3 delta=b.subtract(a).normalize();
                out.addVertex(pose,(float)a.x,(float)a.y,(float)a.z).setColor(color)
                    .setNormal(pose,(float)delta.x,(float)delta.y,(float)delta.z).setLineWidth(width);
                out.addVertex(pose,(float)b.x,(float)b.y,(float)b.z).setColor(color)
                    .setNormal(pose,(float)delta.x,(float)delta.y,(float)delta.z).setLineWidth(width);
            });
    }

    static void text(LevelRenderContext context, String message, Vec3 at, int color, float scale) {
        Vec3 camera = context.levelState().cameraRenderState.pos;
        if (camera == null) return;
        var font = Minecraft.getInstance().font;
        var text = Component.literal(message).getVisualOrderText();
        PoseStack pose = context.poseStack();
        pose.pushPose();
        pose.translate(at.x-camera.x, at.y-camera.y, at.z-camera.z);
        pose.rotate(context.levelState().cameraRenderState.orientation);
        pose.scale(scale, -scale, scale);
        context.submitNodeCollector().submitText(pose, -font.width(text)/2f, 0, text, true,
            Font.DisplayMode.NORMAL, 0xF000F0, color, 0, 0);
        pose.popPose();
    }
}
