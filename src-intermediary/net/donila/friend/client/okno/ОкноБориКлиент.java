/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.okno;

import net.donila.friend.McFriend;
import net.donila.friend.client.okno.КамераБори;
import net.donila.friend.client.okno.МирКопия;
import net.donila.friend.client.okno.ОкноБориScreen;
import net.donila.friend.client.okno.СуществаВОкне;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориМир;
import net.donila.friend.okno.ОкноБориОткрыть;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.class_290;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_3929;
import net.minecraft.class_8710;
import org.lwjgl.glfw.GLFW;

@Environment(value=EnvType.CLIENT)
public final class ОкноБориКлиент {
    static class_304 клавиша;
    static boolean зажатаБыла;

    private ОкноБориКлиент() {
    }

    static boolean зажата(class_310 игра) {
        class_3675.class_306 кнопка = KeyBindingHelper.getBoundKeyOf((class_304)клавиша);
        long окно = игра.method_22683().method_4490();
        if (кнопка.method_1442() == class_3675.class_307.field_1672) {
            return GLFW.glfwGetMouseButton((long)окно, (int)кнопка.method_1444()) == 1;
        }
        return кнопка.method_1444() != class_3675.field_16237.method_1444() && class_3675.method_15987((long)окно, (int)кнопка.method_1444());
    }

    public static void register() {
        class_3929.method_17542(ОкноБори.ТИП, ОкноБориScreen::new);
        клавиша = KeyBindingHelper.registerKeyBinding((class_304)new class_304("key.mcfriend.borya_window", class_3675.class_307.field_1668, 72, "category.mcfriend"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean было = зажатаБыла;
            зажатаБыла = ОкноБориКлиент.зажата(client);
            boolean щёлкнули = false;
            while (клавиша.method_1436()) {
                щёлкнули = true;
            }
            if (щёлкнули && !было && client.field_1755 == null && client.field_1724 != null) {
                ClientPlayNetworking.send((class_8710)new ОкноБориОткрыть());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(ОкноБориСостояние.TYPE, (состояние, context) -> context.client().execute(() -> {
            ОкноБориScreen.состояние = состояние;
        }));
        ClientPlayNetworking.registerGlobalReceiver(ОкноБориФигура.TYPE, (фигура, context) -> context.client().execute(() -> ОкноБориScreen.фигура(фигура)));
        ClientPlayNetworking.registerGlobalReceiver(ОкноБориМир.TYPE, (мир, context) -> context.client().execute(() -> МирКопия.принять(мир)));
        ClientPlayNetworking.registerGlobalReceiver(ОкноБориСущества.TYPE, (кто, context) -> context.client().execute(() -> СуществаВОкне.принять(кто)));
        CoreShaderRegistrationCallback.EVENT.register(контекст -> контекст.register(McFriend.id("okno_mir"), class_290.field_1590, шейдер -> {
            КамераБори.шейдер = шейдер;
        }));
    }
}

