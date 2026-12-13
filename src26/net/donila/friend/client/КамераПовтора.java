/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

@Environment(value=EnvType.CLIENT)
public final class КамераПовтора {
    private static boolean вкл;
    private static double даль;

    private КамераПовтора() {
    }

    public static void init() {
        ClientCommandRegistrationCallback.EVENT.register((команды, среда) -> команды.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommands.literal((String)"камера").executes(с -> {
            вкл = !вкл;
            ((FabricClientCommandSource)с.getSource()).sendFeedback((Component)Component.literal((String)(вкл ? "Камера за Ходоком: вкл, " + (int)даль + " бл. Режим наблюдателя: /gamemode spectator" : "Камера за Ходоком: выкл")));
            return 1;
        })).then(ClientCommands.argument((String)"даль", (ArgumentType)DoubleArgumentType.doubleArg((double)2.0, (double)40.0)).executes(с -> {
            даль = DoubleArgumentType.getDouble((CommandContext)с, (String)"даль");
            вкл = true;
            ((FabricClientCommandSource)с.getSource()).sendFeedback((Component)Component.literal((String)("Камера за Ходоком: вкл, " + (int)даль + " бл")));
            return 1;
        }))));
        ClientTickEvents.END_CLIENT_TICK.register(КамераПовтора::тик);
    }

    private static void тик(Minecraft mc) {
        if (!вкл || mc.player == null || mc.level == null) {
            return;
        }
        Entity актёр = null;
        double ближе = Double.MAX_VALUE;
        for (Entity e : mc.level.entitiesForRendering()) {
            double д;
            if (!(e instanceof WalkerEntity) || e instanceof BoryaEntity || !((д = e.distanceToSqr((Entity)mc.player)) < ближе)) continue;
            ближе = д;
            актёр = e;
        }
        if (актёр == null) {
            return;
        }
        Vec3 середина = актёр.position().add(0.0, (double)актёр.getBbHeight() * 0.8, 0.0);
        Vec3 глаза = середина.subtract(mc.player.getViewVector(1.0f).scale(даль));
        mc.player.setPos(глаза.x, глаза.y - (double)mc.player.getEyeHeight(), глаза.z);
        mc.player.setDeltaMovement(Vec3.ZERO);
    }

    static {
        даль = 6.0;
    }
}

