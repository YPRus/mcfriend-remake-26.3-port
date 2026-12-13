/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.donila.friend.home.Placed;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={LevelChunk.class})
public abstract class ChunkBlockChange {
    @Inject(method={"setBlockState"}, at={@At(value="RETURN")})
    private void mcfriend$сменился(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> cir) {
        Level Level;
        BlockState было = (BlockState)cir.getReturnValue();
        if (было != null && было.getBlock() != state.getBlock() && (Level = ((LevelChunk)(Object)this).getLevel()) instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)Level;
            Placed.сменился(server, pos, было, state);
        }
    }
}

