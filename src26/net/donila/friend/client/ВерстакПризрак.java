package net.donila.friend.client;

import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public final class ВерстакПризрак {
    private static final int АЛЬФА=120;
    private static boolean ждёт;
    private static boolean печка;
    private static BlockModelResolver resolver;
    private static net.minecraft.client.resources.model.ModelManager modelManager;
    private ВерстакПризрак() {}
    public static void показ(boolean on, boolean печь) { ждёт=on; печка=печь; }
    public static void forget() { ждёт=false; }

    public static void render(LevelRenderContext context) {
        if (!ждёт) return;
        Minecraft mc=Minecraft.getInstance();
        ClientLevel level=mc.level;
        if (level==null || mc.player==null || !(mc.hitResult instanceof BlockHitResult hit)
            || hit.getType()!=HitResult.Type.BLOCK) return;
        BlockPos target=hit.getBlockPos();
        BlockPos pos=level.getBlockState(target).canBeReplaced()?target:target.relative(hit.getDirection());
        BlockState block=(печка?Blocks.FURNACE:Blocks.CRAFTING_TABLE).defaultBlockState();
        if (resolver==null || modelManager!=mc.getModelManager()) {
            modelManager=mc.getModelManager();
            resolver=new BlockModelResolver(modelManager);
        }
        BlockModelRenderState model=new BlockModelRenderState();
        resolver.update(model,block,BlockDisplayContext.create());
        var parts=model.setupModel(new Matrix4f(),false);
        int[] tints=model.tintLayers().toIntArray();
        int light=LightCoordsUtil.getLightCoords(level,pos);
        int color=можно(level,pos)?0x78FFFFFF:0x78666666;
        Vec3 camera=context.levelState().cameraRenderState.pos;
        if (camera==null) return;
        var pose=context.poseStack();
        pose.pushPose();
        pose.translate(pos.getX()-camera.x,pos.getY()-camera.y,pos.getZ()-camera.z);
        pose.translate(0.5,0.5,0.5);
        pose.scale(0.996f,0.996f,0.996f);
        pose.translate(-0.5,-0.5,-0.5);
        context.submitNodeCollector().submitBlockModel(pose,RenderTypes.translucentMovingBlock(),
            parts,tints,light,OverlayTexture.NO_OVERLAY,color);
        pose.popPose();
    }

    private static boolean можно(ClientLevel level,BlockPos pos) {
        BlockState there=level.getBlockState(pos);
        if (!(there.canBeReplaced() && there.getFluidState().isEmpty()
            && level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP))) return false;
        return level.getEntities((Entity)null,new AABB(pos),e->e instanceof Player || e instanceof BoryaEntity).isEmpty();
    }
}
