/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.perception.Eyes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.debug.DebugRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(value=EnvType.CLIENT)
public final class EyesDebugRenderer {
    private static final double MAX_DISTANCE = 48.0;
    private static final long RECOUNT_EVERY_MS = 100L;
    private static final double FIELD_OF_VIEW = 0.5;
    private static final double CONE_LENGTH = 3.0;
    private static final double AXIS_LENGTH = 4.5;
    private static final int CONE_SEGMENTS = 16;

    private static boolean enabled = false;
    private static final Map<Integer, List<Eyes.Sighting>> CACHE = new HashMap<Integer, List<Eyes.Sighting>>();
    private static long lastRecount = 0L;

    private EyesDebugRenderer() {
    }

    public static void toggle() {
        enabled = !enabled;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void render(LevelRenderContext context) {
        if (!enabled) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        PoseStack stack = context.poseStack();
        if (client.level == null || stack == null) {
            return;
        }
        Vec3 camera = context.levelState().cameraRenderState.pos;

        if (System.currentTimeMillis() - lastRecount >= 100L) {
            lastRecount = System.currentTimeMillis();
            CACHE.clear();
        }
        stack.pushPose();
        stack.translate(-camera.x, -camera.y, -camera.z);
        for (Entity entity : client.level.entitiesForRendering()) {
            FriendEntity friend;
            if (!(entity instanceof FriendEntity) || (friend = (FriendEntity)entity).distanceToSqr(camera) > 2304.0) continue;
            List<Eyes.Sighting> sightings = CACHE.computeIfAbsent(friend.getId(), id -> Eyes.inspect(friend));
            for (Eyes.Sighting sighting : sightings) {
                float[] rgb = EyesDebugRenderer.colorOf(sighting.verdict());
                AABB AABB = new AABB(sighting.pos()).inflate(0.002);
                WorldDebugGeometry.filledBox(context, AABB, ((int)(0.35f*255)<<24) | ((int)(rgb[0]*255)<<16) | ((int)(rgb[1]*255)<<8) | (int)(rgb[2]*255));
            }
            EyesDebugRenderer.drawViewCone(context, friend.getEyePosition(), Eyes.gaze(friend));
        }
        stack.popPose();
    }

    private static void drawViewCone(LevelRenderContext context, Vec3 eye, Vec3 look) {
        Vec3 axis = look.normalize();
        Vec3 helper = Math.abs(axis.y) > 0.99 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 right = axis.cross(helper).normalize();
        Vec3 up = axis.cross(right).normalize();
        double cos = 0.5;
        double sin = Math.sqrt(1.0 - cos * cos);
        ArrayList<Vec3> rim = new ArrayList<Vec3>(16);
        for (int i = 0; i < 16; ++i) {
            double angle = Math.PI * 2 * (double)i / 16.0;
            Vec3 direction = axis.scale(cos).add(right.scale(sin * Math.cos(angle))).add(up.scale(sin * Math.sin(angle)));
            rim.add(eye.add(direction.scale(3.0)));
        }
        for (int i=0; i<rim.size(); i++) {
            WorldDebugGeometry.line(context, eye, rim.get(i), 0xD9FFF259, 2.0f);
            WorldDebugGeometry.line(context, rim.get(i), rim.get((i+1)%rim.size()), 0xD9FFF259, 2.0f);
        }
        WorldDebugGeometry.line(context, eye, eye.add(axis.scale(4.5)), 0xD9FFF259, 2.0f);
    }

    private static float[] colorOf(Eyes.Verdict verdict) {
        float[] fArray;
        switch (verdict) {
            default: {
                throw new MatchException(null, null);
            }
            case SEEN: {
                float[] fArray2 = new float[3];
                fArray2[0] = 0.2f;
                fArray2[1] = 1.0f;
                fArray = fArray2;
                fArray2[2] = 0.3f;
                break;
            }
            case BURIED: {
                float[] fArray3 = new float[3];
                fArray3[0] = 0.5f;
                fArray3[1] = 0.5f;
                fArray = fArray3;
                fArray3[2] = 0.5f;
                break;
            }
            case OUT_OF_VIEW: {
                float[] fArray4 = new float[3];
                fArray4[0] = 0.25f;
                fArray4[1] = 0.6f;
                fArray = fArray4;
                fArray4[2] = 1.0f;
                break;
            }
            case BLOCKED: {
                float[] fArray5 = new float[3];
                fArray5[0] = 1.0f;
                fArray5[1] = 0.55f;
                fArray = fArray5;
                fArray5[2] = 0.1f;
                break;
            }
            case TOO_DARK: {
                float[] fArray6 = new float[3];
                fArray6[0] = 0.7f;
                fArray6[1] = 0.25f;
                fArray = fArray6;
                fArray6[2] = 0.95f;
            }
        }
        return fArray;
    }
}
