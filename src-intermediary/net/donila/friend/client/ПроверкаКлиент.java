/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import java.io.IOException;
import java.util.function.Function;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Проверка;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1132;
import net.minecraft.class_1267;
import net.minecraft.class_1928;
import net.minecraft.class_1934;
import net.minecraft.class_1940;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_32;
import net.minecraft.class_3675;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_5285;
import net.minecraft.class_5317;
import net.minecraft.class_5455;
import net.minecraft.class_7712;
import net.minecraft.class_7723;
import net.minecraft.server.MinecraftServer;

@Environment(value=EnvType.CLIENT)
public final class ПроверкаКлиент {
    private static class_304 клавиша;
    private static int вошёлТиков;
    private static final int ДАТЬ_ПРОГРУЗИТЬСЯ = 40;
    private static boolean удалитьУход;
    private static int удалитьЧерез;

    private ПроверкаКлиент() {
    }

    public static void register() {
        if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
            return;
        }
        клавиша = KeyBindingHelper.registerKeyBinding((class_304)new class_304("key.mcfriend.check", class_3675.class_307.field_1668, 79, "category.mcfriend"));
        ClientTickEvents.END_CLIENT_TICK.register(ПроверкаКлиент::тик);
        ScreenEvents.AFTER_INIT.register((игра, экран, ширина, высота) -> {
            if (экран instanceof class_442) {
                ScreenKeyboardEvents.afterKeyPress((class_437)экран).register((э, код, скан, моды) -> {
                    if (клавиша.method_1417(код, скан) && игра.field_1755 == э) {
                        if (class_437.method_25441() && class_437.method_25442()) {
                            ПроверкаКлиент.открытьУход(игра);
                        } else {
                            ПроверкаКлиент.открыть(игра);
                        }
                    }
                });
            }
        });
    }

    private static void тик(class_310 игра) {
        class_1132 идёт = игра.method_1576();
        if (идёт != null && Проверка.мусорный((MinecraftServer)идёт)) {
            удалитьУход = true;
        }
        if (удалитьУход && идёт == null && игра.field_1755 instanceof class_442 && --удалитьЧерез <= 0) {
            удалитьЧерез = 20;
            boolean bl = удалитьУход = !ПроверкаКлиент.удалитьМирУхода(игра);
        }
        while (клавиша.method_1436()) {
            if (игра.field_1755 != null || игра.field_1724 == null) continue;
            ПроверкаКлиент.поставить(игра, class_437.method_25442());
        }
        if (вошёлТиков >= 0 && игра.field_1724 != null && игра.field_1755 == null && ++вошёлТиков >= 40) {
            вошёлТиков = -1;
            ПроверкаКлиент.поставить(игра, false);
        }
    }

    private static void поставить(class_310 игра, boolean дальше) {
        class_1132 сервер = игра.method_1576();
        if (сервер != null) {
            сервер.execute(() -> Проверка.клавиша((MinecraftServer)сервер, дальше));
        }
    }

    private static void открытьУход(class_310 игра) {
        if (!ПроверкаКлиент.удалитьМирУхода(игра)) {
            return;
        }
        вошёлТиков = 0;
        class_1940 настройки = new class_1940("Боря: проверка ухода", class_1934.field_9215, false, class_1267.field_5802, true, new class_1928(), class_7712.field_40260);
        Function<class_5455, class_7723> измерения = class_5317::method_41598;
        игра.method_41735().method_41895("borya-uhod-proverka", настройки, new class_5285(20261031L, true, false), измерения, (class_437)new class_442());
    }

    private static boolean удалитьМирУхода(class_310 игра) {
        boolean bl;
        block9: {
            if (!игра.method_1586().method_230("borya-uhod-proverka")) {
                return true;
            }
            class_32.class_5143 доступ = игра.method_1586().method_27002("borya-uhod-proverka");
            try {
                доступ.method_27015();
                McFriend.LOGGER.info("ПРОВЕРКА | мусорный мир «{}» удалён", (Object)"Боря: проверка ухода");
                bl = true;
                if (доступ == null) break block9;
            }
            catch (Throwable throwable) {
                try {
                    if (доступ != null) {
                        try {
                            доступ.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException | RuntimeException беда) {
                    McFriend.LOGGER.warn("ПРОВЕРКА | мусорный мир «{}» не удалил: {}", (Object)"Боря: проверка ухода", (Object)беда.toString());
                    return false;
                }
            }
            доступ.close();
        }
        return bl;
    }

    private static void открыть(class_310 игра) {
        вошёлТиков = 0;
        if (игра.method_1586().method_230("Проверка")) {
            игра.method_41735().method_57784("Проверка", () -> игра.method_1507((class_437)new class_442()));
            return;
        }
        class_1940 настройки = new class_1940("Проверка", class_1934.field_9215, false, class_1267.field_5802, true, new class_1928(), class_7712.field_40260);
        Function<class_5455, class_7723> измерения = class_5317::method_41598;
        игра.method_41735().method_41895("Проверка", настройки, new class_5285(20261031L, true, false), измерения, (class_437)new class_442());
    }

    static {
        вошёлТиков = -1;
    }
}

