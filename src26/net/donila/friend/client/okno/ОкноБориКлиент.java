/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.okno;

import net.donila.friend.client.McFriendClient;
import net.donila.friend.client.okno.ОкноБориScreen;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориОткрыть;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориФигура;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

@Environment(value=EnvType.CLIENT)
public final class ОкноБориКлиент {
    static KeyMapping клавиша;
    static boolean зажатаБыла;

    private ОкноБориКлиент() {
    }

    static boolean зажата(Minecraft игра) {
        // 26.3 считает зажатие сам: KeyMapping.isDown() отражает текущее состояние
        // клавиши/мыши (раньше это читалось вручную через GLFW).
        return клавиша.isDown();
    }

    /** Клавиша окна Бори — нужна режиму камеры, чтобы та же кнопка выходила из него. */
    public static KeyMapping клавиша() {
        return клавиша;
    }

    public static void register() {
        MenuScreens.register(ОкноБори.ТИП, ОкноБориScreen::new);
        клавиша = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mcfriend.borya_window", InputConstants.Type.KEYBOARD, 72, McFriendClient.КАТЕГОРИЯ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean было = зажатаБыла;
            зажатаБыла = ОкноБориКлиент.зажата(client);
            boolean щёлкнули = false;
            while (клавиша.consumeClick()) {
                щёлкнули = true;
            }
            if (щёлкнули && !было && client.gui.screen() == null && client.player != null
                    && !net.donila.friend.client.camera.БоряКамера.активно()) {
                ClientPlayNetworking.send((CustomPacketPayload)new ОкноБориОткрыть());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(ОкноБориСостояние.TYPE, (состояние, context) -> context.client().execute(() -> {
            if (context.client().gui.screen() instanceof ОкноБориScreen) {
                ОкноБориScreen.состояние = состояние;
            }
        }));
        ClientPlayNetworking.registerGlobalReceiver(ОкноБориФигура.TYPE, (фигура, context) -> context.client().execute(() -> {
            if (context.client().gui.screen() instanceof ОкноБориScreen) {
                ОкноБориScreen.фигура(фигура);
            }
        }));
    }
}

