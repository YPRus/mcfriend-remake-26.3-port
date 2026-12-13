/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.entity.МирЗагружен;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.class_310;
import net.minecraft.class_8710;

@Environment(value=EnvType.CLIENT)
public final class МирЗагруженКлиент {
    private static Object сказано;

    private МирЗагруженКлиент() {
    }

    public static void тик(class_310 игра) {
        if (игра.field_1724 == null || игра.field_1687 == null) {
            сказано = null;
            return;
        }
        if (сказано == игра.field_1687 || игра.field_1755 != null || !ClientPlayNetworking.canSend(МирЗагружен.TYPE)) {
            return;
        }
        сказано = игра.field_1687;
        ClientPlayNetworking.send((class_8710)new МирЗагружен());
    }
}

