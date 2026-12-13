package net.donila.friend.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;

/** Records local-space vertices while extracting a render state, then replays them through 26.3's submission API. */
final class QueuedGeometry implements VertexConsumer {
    private record Vertex(float x, float y, float z, int color, float u, float v,
                          int overlay, int light, float nx, float ny, float nz, float width) {}
    private final List<Vertex> vertices = new ArrayList<>();
    private float x, y, z, u, v, nx, ny, nz, width = 1;
    private int color = -1, overlay, light;
    private boolean pending;

    private void flush() {
        if (pending) vertices.add(new Vertex(x, y, z, color, u, v, overlay, light, nx, ny, nz, width));
        pending = false;
    }

    @Override public VertexConsumer addVertex(float x, float y, float z) {
        flush(); this.x = x; this.y = y; this.z = z; pending = true;
        color = -1; u = v = 0; overlay = light = 0; nx = ny = 0; nz = -1; width = 1;
        return this;
    }

    @Override public VertexConsumer addVertex(PoseStack.Pose pose, float x, float y, float z) {
        return addVertex(x, y, z);
    }

    @Override public VertexConsumer setNormal(PoseStack.Pose pose, float x, float y, float z) {
        return setNormal(x, y, z);
    }

    @Override public VertexConsumer setColor(int r, int g, int b, int a) {
        color = (a << 24) | (r << 16) | (g << 8) | b; return this;
    }
    @Override public VertexConsumer setColor(int color) { this.color = color; return this; }
    @Override public VertexConsumer setUv(float u, float v) { this.u = u; this.v = v; return this; }
    @Override public VertexConsumer setUv1(int u, int v) { overlay = (v << 16) | u; return this; }
    @Override public VertexConsumer setUv2(int u, int v) { light = (v << 16) | u; return this; }
    @Override public VertexConsumer setUv3(float u, float v) { return this; }
    @Override public VertexConsumer setNormal(float x, float y, float z) { nx=x; ny=y; nz=z; return this; }
    @Override public VertexConsumer setLineWidth(float width) { this.width = width; return this; }

    boolean isEmpty() { flush(); return vertices.isEmpty(); }

    void replay(PoseStack.Pose pose, VertexConsumer out) {
        flush();
        for (Vertex v : vertices) {
            out.addVertex(pose, v.x, v.y, v.z).setColor(v.color).setUv(v.u, v.v)
                .setOverlay(v.overlay).setLight(v.light).setNormal(pose, v.nx, v.ny, v.nz)
                .setLineWidth(v.width);
        }
    }
}
