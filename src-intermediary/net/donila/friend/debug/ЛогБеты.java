/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_3218;
import net.minecraft.server.MinecraftServer;

public final class ЛогБеты {
    static final int КАЖДЫЕ = 6000;
    static final long НОВЫЙ = 1200L;

    private ЛогБеты() {
    }

    public static void подключить() {
        ServerLifecycleEvents.SERVER_STARTED.register(ЛогБеты::вошёл);
        ServerTickEvents.END_SERVER_TICK.register(ЛогБеты::тик);
    }

    static String сборка() {
        String string;
        block8: {
            InputStream в = ЛогБеты.class.getClassLoader().getResourceAsStream("assets/mcfriend/beta.txt");
            try {
                String string2 = string = в == null ? "не записана (сборка разработки)" : new String(в.readAllBytes(), StandardCharsets.UTF_8).strip();
                if (в == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (в != null) {
                        try {
                            в.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception e) {
                    return "не прочиталась: " + String.valueOf(e);
                }
            }
            в.close();
        }
        return string;
    }

    private static void вошёл(MinecraftServer сервер) {
        String версия = FabricLoader.getInstance().getModContainer("mcfriend").map(м -> м.getMetadata().getVersion().getFriendlyString()).orElse("?");
        McFriend.LOGGER.info("ВЕРСИЯ | мод {}; сборка для ребят: {}", (Object)версия, (Object)ЛогБеты.сборка());
        class_3218 верх = сервер.method_30002();
        long играли = верх.method_8510();
        McFriend.LOGGER.info("МИР | «{}», зерно {}; в нём уже играли {} мин (день {}); {}", new Object[]{сервер.method_27728().method_150(), верх.method_8412(), играли / 1200L, верх.method_8532() / 24000L + 1L, играли < 1200L ? "новый мир" : "старый мир"});
    }

    private static void тик(MinecraftServer сервер) {
        if (сервер.method_3780() % 6000 != 0) {
            return;
        }
        for (class_3218 мир : сервер.method_3738()) {
            for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, кто -> true)) {
                McFriend.LOGGER.info("СОСТОЯНИЕ | {}", (Object)ЛогБеты.строка(мир, боря));
            }
        }
    }

    public static String строка(class_3218 мир, BoryaEntity боря) {
        HomeMemory.Дом дом = боря.дом().дом();
        StringBuilder показатели = new StringBuilder();
        for (Meter показатель : боря.meters().all()) {
            показатели.append(String.format(Locale.ROOT, " %s %.0f", показатель.name(), показатель.value()));
        }
        class_1657 ты = мир.method_18460((class_1297)боря, 512.0);
        return String.format(Locale.ROOT, "Боря %.0f %.0f %.0f, %s, дело «%s»; дом в памяти: %s; показатели:%s; молчит %d с; ты %s", боря.method_23317(), боря.method_23318(), боря.method_23321(), мир.method_27983().method_29177(), боря.tasks().now(), дом == null ? "нет" : String.format(Locale.ROOT, "%s, %.0f %%, середина %.0f %.0f", дом.ступень().слово, 100.0 * дом.вероятность(), дом.x(), дом.z()), показатели, боря.bubble().молчит() / 20L, ты == null ? "далеко" : String.format(Locale.ROOT, "в %.0f бл", Float.valueOf(боря.method_5739((class_1297)ты))));
    }
}

