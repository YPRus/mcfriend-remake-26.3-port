/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.home.BoryaBeds;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;

@Environment(value=EnvType.CLIENT)
public final class BedPawRenderer {
    private static final Identifier ЛАПКА = McFriend.id("textures/block/borya_paw.png");
    private static final float ПИКСЕЛЬ = 0.015625f;
    static final float ШИРЕ = 0.375f;
    static final float ДЛИНЕ = 0.328125f;
    static final float ОТ_ИЗГОЛОВЬЯ = 0.1015625f;
    static final float ВЫСОТА = 0.5665f;
    private static final double ВИДНО = 48.0;
    private static long[] кровати = new long[0];

    private BedPawRenderer() {
    }

    public static void accept(BoryaBeds пакет) {
        кровати = пакет.heads();
    }

    public static void forget() {
        кровати = new long[0];
    }

    static float[][] углы(Direction смотрит) {
        float кИзголовьюX = смотрит.getStepX();
        float кИзголовьюZ = смотрит.getStepZ();
        float поперёкX = -кИзголовьюZ;
        float поперёкZ = кИзголовьюX;
        float[][] текстура = new float[][]{{0.0f, 0.0f}, {1.0f, 0.0f}, {1.0f, 1.0f}, {0.0f, 1.0f}};
        float[][] углы = new float[4][];
        for (int i = 0; i < 4; ++i) {
            float поперёк = (текстура[i][0] - 0.5f) * 0.375f;
            float отИзголовья = 0.1015625f + текстура[i][1] * 0.328125f;
            float x = 0.5f + кИзголовьюX * (0.5f - отИзголовья) + поперёкX * поперёк;
            float z = 0.5f + кИзголовьюZ * (0.5f - отИзголовья) + поперёкZ * поперёк;
            углы[i] = new float[]{x, z, текстура[i][0], текстура[i][1]};
        }
        return углы;
    }

    public static void render(LevelRenderContext context) {
        if (кровати.length == 0) return;
        ClientLevel мир = Minecraft.getInstance().level;
        Vec3 камера = context.levelState().cameraRenderState.pos;
        if (мир == null || камера == null) return;
        PoseStack стопка = context.poseStack();
        for (long к : кровати) {
            BlockPos где = BlockPos.of(к);
            if (new Vec3(где.getX()+0.5, где.getY()+0.5, где.getZ()+0.5).distanceToSqr(камера) > 2304.0) continue;
            BlockState s = мир.getBlockState(где);
            if (!(s.getBlock() instanceof BedBlock) || s.getValue(BedBlock.PART) != BedPart.HEAD) continue;
            float[][] углы = углы(s.getValue(BedBlock.FACING));
            int свет = LightCoordsUtil.getLightCoords(мир, где);
            стопка.pushPose();
            стопка.translate(где.getX() - камера.x, где.getY() - камера.y, где.getZ() - камера.z);
            context.submitNodeCollector().submitCustomGeometry(стопка, RenderTypes.entityCutout(ЛАПКА), (поза, кисть) -> {
                for (float[] у : углы) {
                    кисть.addVertex(поза, у[0], 0.5665f, у[1]).setColor(-1)
                        .setUv(у[2], у[3]).setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(свет).setNormal(поза, 0.0f, 1.0f, 0.0f);
                }
            });
            стопка.popPose();
        }
    }
}
