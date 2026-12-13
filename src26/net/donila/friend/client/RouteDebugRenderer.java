package net.donila.friend.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Terrain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class RouteDebugRenderer {
    private static final Map<Long, RouteReport> ROUTES = new HashMap<>();
    private static final float[] HUMAN={0.75f,0.45f,1.0f};
    private static final float[] START={1,1,1};
    private static final float[] WALK_THROUGH={1,1,1};
    private static final float[] DIGGING={0.62f,0.42f,0.22f};
    private static int mode;
    private RouteDebugRenderer() {}
    private static long key(RouteReport report) { return ((long)report.entityId()<<8) | (report.channel()&255); }
    public static int cycle() { mode=(mode+1)%3; return mode; }
    public static void accept(RouteReport report) {
        if (report.steps().isEmpty()) ROUTES.remove(key(report));
        else { ROUTES.put(key(report),report); clock(report); }
    }
    public static void forget() { ROUTES.clear(); }
    private static void clock(RouteReport report) {
        if (mode==0 || report.cells()<=0) return;
        var client=Minecraft.getInstance();
        if (client.player==null) return;
        double perCell=(double)report.millis()*1000.0/report.cells();
        client.player.sendOverlayMessage(Component.literal(String.format(net.donila.friend.talk.Язык.т("%s  %.1f мс · %d клеток · %.0f мкс/клетка"),
            report.channel()==1?net.donila.friend.talk.Язык.т("Указка:"):net.donila.friend.talk.Язык.т("Ходок:"),
            report.millis(),report.cells(),perCell)));
    }
    public static void render(LevelRenderContext context) {
        if (mode==0 || ROUTES.isEmpty()) return;
        var level=Minecraft.getInstance().level;
        Vec3 camera=context.levelState().cameraRenderState.pos;
        if (level==null || camera==null) return;
        var pose=context.poseStack();
        pose.pushPose(); pose.translate(-camera.x,-camera.y,-camera.z);
        for (var entry:ROUTES.entrySet()) {
            Entity author=level.getEntity((int)(entry.getKey()>>8));
            if (author==null) continue;
            RouteReport report=entry.getValue();
            if (report.goal()!=null) label(context,net.donila.friend.talk.Язык.т("ЦЕЛЬ"),
                new Vec3(report.goal().getX()+0.5,report.goal().getY()+1.2,report.goal().getZ()+0.5));
            if (mode==2) for (int i=0;i<report.steps().size();i++) {
                BlockPos pos=report.steps().get(i);
                label(context,String.valueOf(i),new Vec3(pos.getX()+0.5,floor(pos)+0.35,pos.getZ()+0.5));
            }
            draw(context,report,author);
        }
        pose.popPose();
    }
    private static void label(LevelRenderContext context,String message,Vec3 where) {
        Vec3 camera=context.levelState().cameraRenderState.pos;
        context.poseStack().pushPose(); context.poseStack().translate(camera.x,camera.y,camera.z);
        WorldDebugGeometry.text(context,message,where,-1,0.025f);
        context.poseStack().popPose();
    }
    private static void draw(LevelRenderContext context,RouteReport report,Entity author) {
        List<BlockPos> steps=report.steps();
        BlockPos first=steps.isEmpty()?null:steps.get(0);
        boolean owned=report.step()>=0;
        boolean human=report.channel()==2;
        Vec3 previous=owned||first==null?author.position().add(0,0.5,0):new Vec3(first.getX()+0.5,first.getY()+0.2,first.getZ()+0.5);
        ArrayList<BlockPos> cells=new ArrayList<>(3);
        for (int i=0;i<steps.size();i++) {
            BlockPos pos=steps.get(i);
            Vec3 next=new Vec3(pos.getX()+0.5,floor(pos)+0.2,pos.getZ()+0.5);
            WorldDebugGeometry.line(context,previous,next,0xE6FFFFFF,3.0f,true);
            previous=next;
            float[] rgb=human?HUMAN:(i==0?START:colorOf(kindAt(report,i-1)));
            boolean passed=i<=report.step();
            AABB shape=human?new AABB(pos).contract(0.25,0.25,0.25):(owned?tile(pos):footing(pos));
            WorldDebugGeometry.filledBox(context,shape,color(rgb,human||!passed?0.55f:0.15f));
            if (human||i==0) continue;
            BlockPos was=steps.get(i-1);
            cells.clear();
            var level=Minecraft.getInstance().level;
            if (level==null) continue;
            Moves.broken(level,was,pos,height(),width(),Move.Kind.values()[kindAt(report,i-1)],cells);
            for (BlockPos cell:cells) outline(context,new AABB(cell).inflate(0.006),DIGGING);
            outline(context,new AABB(pos.getX()+0.18,pos.getY()+0.03,pos.getZ()+0.18,
                pos.getX()+0.82,pos.getY()+0.09,pos.getZ()+0.82),WALK_THROUGH);
            WorldDebugGeometry.line(context,
                new Vec3(was.getX()+0.5,floor(was)+0.06,was.getZ()+0.5),
                new Vec3(pos.getX()+0.5,pos.getY()+0.06,pos.getZ()+0.5),color(WALK_THROUGH,1),3.0f);
        }
        if (report.goal()!=null) WorldDebugGeometry.filledBox(context,new AABB(report.goal()).contract(0.2,0.2,0.2),0x59FFFFFF);
    }
    private static void outline(LevelRenderContext context,AABB b,float[] rgb) {
        double[][] corners={{b.minX,b.minZ},{b.maxX,b.minZ},{b.maxX,b.maxZ},{b.minX,b.maxZ}};
        for (int i=0;i<4;i++) {
            double[] a=corners[i],c=corners[(i+1)%4];
            edge(context,a[0],b.minY,a[1],c[0],b.minY,c[1],rgb);
            edge(context,a[0],b.maxY,a[1],c[0],b.maxY,c[1],rgb);
            edge(context,a[0],b.minY,a[1],a[0],b.maxY,a[1],rgb);
        }
    }
    private static void edge(LevelRenderContext context,double x0,double y0,double z0,double x1,double y1,double z1,float[] rgb) {
        WorldDebugGeometry.line(context,new Vec3(x0,y0,z0),new Vec3(x1,y1,z1),color(rgb,1),3.0f);
    }
    private static int color(float[] rgb,float alpha) {
        return ((int)(alpha*255)<<24)|((int)(rgb[0]*255)<<16)|((int)(rgb[1]*255)<<8)|(int)(rgb[2]*255);
    }
    private static int kindAt(RouteReport report,int index) { return index<0||index>=report.kinds().size()?0:report.kinds().get(index); }
    private static double floor(BlockPos pos) {
        var level=Minecraft.getInstance().level;
        return level==null?pos.getY():Terrain.footHeight(level,pos);
    }
    private static AABB tile(BlockPos pos) {
        double y=floor(pos);
        return new AABB(pos.getX()+0.2,y+0.02,pos.getZ()+0.2,pos.getX()+0.8,y+0.12,pos.getZ()+0.8);
    }
    private static AABB footing(BlockPos pos) {
        var level=Minecraft.getInstance().level;
        if (level==null) return tile(pos);
        double y=floor(pos);
        double east=Terrain.footingReach(level,pos,1,0),west=Terrain.footingReach(level,pos,-1,0);
        double south=Terrain.footingReach(level,pos,0,1),north=Terrain.footingReach(level,pos,0,-1);
        return new AABB(pos.getX()+0.5-west,y+0.02,pos.getZ()+0.5-north,
            pos.getX()+0.5+east,y+0.14,pos.getZ()+0.5+south);
    }
    private static float[] colorOf(int kind) {
        return switch(kind) {
            case 0 -> new float[]{0.25f,1,0.35f}; case 1 -> new float[]{0.3f,0.8f,1};
            case 2 -> new float[]{1,0.9f,0.2f}; case 3 -> new float[]{1,0.55f,0.15f};
            case 4 -> new float[]{1,0.2f,0.5f}; default -> new float[]{0.62f,0.42f,0.22f};
        };
    }
    private static double height() { return ModEntities.WALKER.getDimensions().height(); }
    private static double width() { return ModEntities.WALKER.getDimensions().width(); }
}
