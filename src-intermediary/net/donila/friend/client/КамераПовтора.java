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
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;

@Environment(value=EnvType.CLIENT)
public final class КамераПовтора {
    private static boolean вкл;
    private static double даль;

    private КамераПовтора() {
    }

    public static void init() {
        ClientCommandRegistrationCallback.EVENT.register((команды, среда) -> команды.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal((String)"камера").executes(с -> {
            вкл = !вкл;
            ((FabricClientCommandSource)с.getSource()).sendFeedback((class_2561)class_2561.method_43470((String)(вкл ? "Камера за Ходоком: вкл, " + (int)даль + " бл. Режим наблюдателя: /gamemode spectator" : "Камера за Ходоком: выкл")));
            return 1;
        })).then(ClientCommandManager.argument((String)"даль", (ArgumentType)DoubleArgumentType.doubleArg((double)2.0, (double)40.0)).executes(с -> {
            даль = DoubleArgumentType.getDouble((CommandContext)с, (String)"даль");
            вкл = true;
            ((FabricClientCommandSource)с.getSource()).sendFeedback((class_2561)class_2561.method_43470((String)("Камера за Ходоком: вкл, " + (int)даль + " бл")));
            return 1;
        }))));
        ClientTickEvents.END_CLIENT_TICK.register(КамераПовтора::тик);
    }

    private static void тик(class_310 mc) {
        if (!вкл || mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        class_1297 актёр = null;
        double ближе = Double.MAX_VALUE;
        for (class_1297 e : mc.field_1687.method_18112()) {
            double д;
            if (!(e instanceof WalkerEntity) || e instanceof BoryaEntity || !((д = e.method_5858((class_1297)mc.field_1724)) < ближе)) continue;
            ближе = д;
            актёр = e;
        }
        if (актёр == null) {
            return;
        }
        class_243 середина = актёр.method_19538().method_1031(0.0, (double)актёр.method_17682() * 0.8, 0.0);
        class_243 глаза = середина.method_1020(mc.field_1724.method_5720().method_1021(даль));
        mc.field_1724.method_5814(глаза.field_1352, глаза.field_1351 - (double)mc.field_1724.method_5751(), глаза.field_1350);
        mc.field_1724.method_18799(class_243.field_1353);
    }

    static {
        даль = 6.0;
    }
}

