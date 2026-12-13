package net.donila.friend.client;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class Heads {
    private static final float MODEL_Y=1.501f;
    private Heads() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Vec3 где(Entity entity,float partialTick) {
        if (!(entity instanceof LivingEntity living) || living.isBaby()) return null;
        EntityRenderer renderer=Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);
        if (!(renderer instanceof LivingEntityRenderer livingRenderer)) return null;
        EntityModel model=livingRenderer.getModel();
        EntityRenderState state=(EntityRenderState)renderer.createRenderState(entity,partialTick);
        model.setupAnim(state);
        float body=Mth.rotLerp(partialTick,living.yBodyRotO,living.yBodyRot);
        PoseStack pose=new PoseStack();
        pose.translate(Mth.lerp(partialTick,living.xOld,living.getX()),
            Mth.lerp(partialTick,living.yOld,living.getY()),Mth.lerp(partialTick,living.zOld,living.getZ()));
        pose.rotateDegrees(Axis.YP,180.0f-body);
        pose.scale(-1,-1,1);
        pose.scale(living.getScale(),living.getScale(),living.getScale());
        pose.translate(0,-MODEL_Y,0);
        Best best=new Best();
        if (model instanceof HeadedModel headed) {
            visit(headed.getHead(),pose,best,false);
        } else {
            // 26.3 models expose their named parts through the root rather than AnimalModel#getHeadParts.
            visit(model.root(),pose,best,true);
        }
        return best.volume<0?null:new Vec3(best.center.x(),best.center.y(),best.center.z());
    }

    private static void visit(ModelPart part,PoseStack pose,Best best,boolean headOnly) {
        part.visit(pose,(matrix,path,index,cube)->{
            if (headOnly && !path.toLowerCase(Locale.ROOT).contains("head")) return;
            float volume=(cube.maxX-cube.minX)*(cube.maxY-cube.minY)*(cube.maxZ-cube.minZ);
            if (volume<=best.volume) return;
            best.volume=volume;
            best.center.set((cube.minX+cube.maxX)/32f,(cube.minY+cube.maxY)/32f,(cube.minZ+cube.maxZ)/32f);
            matrix.pose().transformPosition(best.center);
        });
    }
    private static final class Best {
        float volume=-1;
        final Vector3f center=new Vector3f();
    }
}
