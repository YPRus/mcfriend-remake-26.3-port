/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.place;

import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.class_1269;
import net.minecraft.class_1747;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_3218;

public final class ЦелитсяВБорю {
    private ЦелитсяВБорю() {
    }

    public static void register() {
        UseBlockCallback.EVENT.register((игрок, мир, рука, куда) -> {
            class_3218 сервер;
            block4: {
                block3: {
                    if (мир.field_9236 || !(мир instanceof class_3218)) break block3;
                    сервер = (class_3218)мир;
                    if (игрок.method_5998(рука).method_7909() instanceof class_1747) break block4;
                }
                return class_1269.field_5811;
            }
            class_2338 клетка = сервер.method_8320(куда.method_17777()).method_45474() ? куда.method_17777() : куда.method_17777().method_10093(куда.method_17780());
            for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, new class_238(клетка))) {
                боря.целишьсяВ(клетка);
            }
            return class_1269.field_5811;
        });
        PlayerBlockBreakEvents.AFTER.register((мир, игрок, где, что, блок) -> {
            if (мир instanceof class_3218) {
                class_3218 сервер = (class_3218)мир;
                for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, new class_238(где).method_1014(2.0))) {
                    боря.сломалРядом(где);
                }
            }
        });
    }
}

