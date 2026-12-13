package net.donila.friend.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.debug.PathReport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class PathDebugRenderer {
    private static final Map<Integer,PathReport> REPORTS = new HashMap<>();
    private static boolean enabled;
    private PathDebugRenderer() {}
    public static void toggle() { enabled = !enabled; }
    public static boolean isEnabled() { return enabled; }
    public static void accept(PathReport report) { REPORTS.put(report.entityId(), report); }
    public static void forget() { REPORTS.clear(); }

    public static void render(LevelRenderContext context) {
        if (!enabled || REPORTS.isEmpty()) return;
        var level = Minecraft.getInstance().level;
        Vec3 camera = context.levelState().cameraRenderState.pos;
        if (level == null || camera == null) return;
        var pose = context.poseStack();
        pose.pushPose();
        pose.translate(-camera.x,-camera.y,-camera.z);
        for (var entry : REPORTS.entrySet()) {
            Entity friend = level.getEntity(entry.getKey());
            if (friend == null) continue;
            PathReport report = entry.getValue();
            labels(context, report);
            boxes(context, report);
            Vec3 from = friend.position().add(0,0.6,0);
            route(context, report, from);
            attempt(context, report, from);
        }
        pose.popPose();
    }

    private static void labels(LevelRenderContext context, PathReport report) {
        if (report.target()!=null) text(context,net.donila.friend.talk.Язык.т("ЦЕЛЬ"),report.target(),-13369515);
        for (BlockPos pos:report.rejected()) text(context,net.donila.friend.talk.Язык.т("НЕТ ПУТИ"),pos,-48060);
        for (BlockPos pos:report.queued()) text(context,net.donila.friend.talk.Язык.т("в очереди"),pos,-8909);
    }
    private static void text(LevelRenderContext context,String label,BlockPos pos,int color) {
        // WorldDebugGeometry applies its own camera offset; the caller's matrix already has one.
        context.poseStack().pushPose();
        context.poseStack().translate(context.levelState().cameraRenderState.pos.x,
            context.levelState().cameraRenderState.pos.y,context.levelState().cameraRenderState.pos.z);
        WorldDebugGeometry.text(context,label,new Vec3(pos.getX()+0.5,pos.getY()+1.1,pos.getZ()+0.5),color,0.025f);
        context.poseStack().popPose();
    }
    private static void boxes(LevelRenderContext context,PathReport report) {
        for (BlockPos pos:report.rejected()) WorldDebugGeometry.filledBox(context,new AABB(pos).inflate(0.004),0x66FF2626);
        for (BlockPos pos:report.queued()) WorldDebugGeometry.filledBox(context,new AABB(pos).inflate(0.004),0x4DFFE633);
        if (report.target()!=null) WorldDebugGeometry.filledBox(context,new AABB(report.target()).inflate(0.02),0x8C33FF59);
    }
    private static void route(LevelRenderContext context,PathReport report,Vec3 from) {
        List<BlockPos> points=report.route();
        if (points.isEmpty()) {
            if (report.target()!=null) WorldDebugGeometry.line(context,from,Vec3.atCenterOf(report.target()),0xE633FF59,2.5f);
            return;
        }
        Vec3 previous=from;
        for (int i=0;i<points.size();i++) {
            BlockPos pos=points.get(i);
            Vec3 next=step(pos);
            WorldDebugGeometry.line(context,previous,next,0xE633FF59,2.5f);
            WorldDebugGeometry.filledBox(context,box(pos),i<report.nextNode()?0x2633FF59:0x7333FF59);
            previous=next;
        }
    }
    private static void attempt(LevelRenderContext context,PathReport report,Vec3 from) {
        List<BlockPos> points=report.attempt();
        if (points.isEmpty()) return;
        Vec3 previous=from;
        for (BlockPos pos:points) {
            Vec3 next=step(pos);
            WorldDebugGeometry.line(context,previous,next,0xE6FF730D,2.5f);
            previous=next;
        }
        WorldDebugGeometry.filledBox(context,box(points.get(points.size()-1)).contract(0.28,0.28,0.28),0xD9FF400D);
    }
    private static Vec3 step(BlockPos pos) { return new Vec3(pos.getX()+0.5,pos.getY()+0.15,pos.getZ()+0.5); }
    private static AABB box(BlockPos pos) {
        return new AABB(pos.getX()+0.25,pos.getY()+0.02,pos.getZ()+0.25,pos.getX()+0.75,pos.getY()+0.1,pos.getZ()+0.75);
    }
}
