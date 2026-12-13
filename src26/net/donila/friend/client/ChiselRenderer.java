/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.move.Breaking;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;

import net.minecraft.client.renderer.debug.DebugRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;

@Environment(value=EnvType.CLIENT)
public final class ChiselRenderer {
    private static boolean showing;

    private ChiselRenderer() {
    }

    public static void showing(boolean on) {
        showing = on;
    }

    public static void render(LevelRenderContext context) {
        BlockHitResult hit;
        Minecraft client;
        block6: {
            block5: {
                HitResult hitResult;
                if (!showing) {
                    return;
                }
                client = Minecraft.getInstance();
                if (client.level == null || client.player == null || !((hitResult = client.hitResult) instanceof BlockHitResult)) break block5;
                hit = (BlockHitResult)hitResult;
                if (client.hitResult.getType() == HitResult.Type.BLOCK) break block6;
            }
            return;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = client.level.getBlockState(pos);
        if (state.isAir()) {
            return;
        }
        double ticks = Breaking.ticks((BlockGetter)client.level, pos, state, (LivingEntity)client.player);
        String line = ticks >= 1000000.0 ? net.donila.friend.talk.Язык.т("не сломать") : String.format(net.donila.friend.talk.Язык.т("%.1f тика · %.2f сек"), ticks, ticks / 20.0);
        double top = state.getShape((BlockGetter)client.level, pos).isEmpty() ? 1.0 : state.getShape((BlockGetter)client.level, pos).max(Direction.Axis.Y);
        WorldDebugGeometry.text(context, line, new net.minecraft.world.phys.Vec3(pos.getX() + 0.5, pos.getY() + top + 0.55, pos.getZ() + 0.5), -1, 0.012f);
    }
}
