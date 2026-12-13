package net.donila.friend.client;

import net.donila.friend.debug.BoxReport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class BoxRenderer {
    private static final double FAR = 192.0;
    private static BoxReport shown = BoxReport.none();

    private BoxRenderer() {}
    public static void accept(BoxReport report) { shown = report; }
    public static void forget() { shown = BoxReport.none(); }

    public static void render(LevelRenderContext context) {
        BoxReport report = shown;
        if (!report.hasA() && !report.hasB()) return;
        Vec3 camera = context.levelState().cameraRenderState.pos;
        if (camera == null) return;
        var stack = context.poseStack();
        stack.pushPose();
        stack.translate(-camera.x, -camera.y, -camera.z);
        if (report.hasA() && report.hasB()) {
            AABB whole = whole(report.a(), report.b());
            if (whole.getCenter().distanceTo(camera) < FAR) {
                WorldDebugGeometry.filledBox(context, whole.contract(0.01, 0.01, 0.01), 0x0FFFD126);
                double[][] corners = {{whole.minX,whole.minZ},{whole.maxX,whole.minZ},
                    {whole.maxX,whole.maxZ},{whole.minX,whole.maxZ}};
                for (int i=0; i<4; i++) {
                    double[] a=corners[i], b=corners[(i+1)%4];
                    line(context,a[0],whole.minY,a[1],b[0],whole.minY,b[1]);
                    line(context,a[0],whole.maxY,a[1],b[0],whole.maxY,b[1]);
                    line(context,a[0],whole.minY,a[1],a[0],whole.maxY,a[1]);
                }
            }
        }
        if (report.hasA()) WorldDebugGeometry.filledBox(context,new AABB(report.a()).inflate(0.01),0x8C59D9FF);
        if (report.hasB()) WorldDebugGeometry.filledBox(context,new AABB(report.b()).inflate(0.01),0x8CFF7359);
        stack.popPose();
    }

    private static void line(LevelRenderContext context,double x0,double y0,double z0,double x1,double y1,double z1) {
        WorldDebugGeometry.line(context,new Vec3(x0,y0,z0),new Vec3(x1,y1,z1),0xFFFFD126,3.0f);
    }

    private static AABB whole(BlockPos a, BlockPos b) {
        return new AABB(Math.min(a.getX(),b.getX()),Math.min(a.getY(),b.getY()),Math.min(a.getZ(),b.getZ()),
            Math.max(a.getX(),b.getX())+1.0,Math.max(a.getY(),b.getY())+1.0,Math.max(a.getZ(),b.getZ())+1.0);
    }
}
