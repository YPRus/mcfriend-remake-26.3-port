package net.donila.friend.mixin;

import java.util.function.Function;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "tschipp.carryon.common.carry.PickupHandler", remap = false)
public abstract class CarryOnCompanionOwnership {
    @Inject(method = "tryPickupEntity(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/Entity;Ljava/util/function/Function;)Z",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void mcfriend$checkOwner(ServerPlayer player, Entity entity, Function<Entity, Boolean> check,
                                            CallbackInfoReturnable<Boolean> result) {
        if (entity instanceof BoryaEntity боря && !боря.доступен(player)) {
            result.setReturnValue(false);
        }
    }
}
