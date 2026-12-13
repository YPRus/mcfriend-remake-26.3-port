/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.HashSet;
import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Проверка;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.СвояШахта;
import net.minecraft.class_1308;
import net.minecraft.class_1569;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_7923;

final class ЗаписьСцены {
    private static final int ВБОК_X = 18;
    private static final int ВБОК_Z = 14;
    private static final int ВНИЗ = 6;
    private static final int ВВЕРХ = 32;
    private static int сцен;
    private static Writer файл;
    private static class_2338 угол;
    private static int dx;
    private static int dy;
    private static int dz;
    private static char[] было;
    private static int запретовБыло;
    private static long начало;

    private ЗаписьСцены() {
    }

    static void начать(class_3218 мир, BoryaEntity б) {
        String путь = System.getenv("SAM_ZAPIS");
        if (путь == null || путь.isBlank()) {
            return;
        }
        ЗаписьСцены.закрыть();
        ++сцен;
        try {
            Path куда = Path.of(путь.trim() + "-" + сцен + ".jsonl", new String[0]);
            if (куда.getParent() != null) {
                Files.createDirectories(куда.getParent(), new FileAttribute[0]);
            }
            файл = Files.newBufferedWriter(куда, StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | запись сцены: файл {} не открыть: {}", (Object)путь, (Object)e.toString());
            файл = null;
            return;
        }
        class_2338 я = б.method_24515();
        угол = new class_2338(я.method_10263() - 18, я.method_10264() - 6, я.method_10260() - 14);
        dx = 37;
        dy = 39;
        dz = 29;
        было = new char[dx * dy * dz];
        запретовБыло = -1;
        начало = мир.method_8510();
        ЗаписьСцены.строка(String.format(Locale.ROOT, "{\"вид\":\"шапка\",\"угол\":[%d,%d,%d],\"размер\":[%d,%d,%d],\"z\":%d}", угол.method_10263(), угол.method_10264(), угол.method_10260(), dx, dy, dz, я.method_10260()));
        ЗаписьСцены.блоки(мир, б, true);
        McFriend.LOGGER.info("ПРОВЕРКА | запись сцены {} начата: коробка от {} размером {}×{}×{}", new Object[]{сцен, угол.method_23854(), dx, dy, dz});
        Проверка.ждать(кто -> {
            ЗаписьСцены.тик(мир, кто);
            return false;
        }, кто -> {});
    }

    private static void тик(class_3218 мир, BoryaEntity б) {
        if (файл == null) {
            return;
        }
        long t = мир.method_8510() - начало;
        if (t % 2L != 0L) {
            return;
        }
        if (t % 4L == 0L) {
            ЗаписьСцены.блоки(мир, б, false);
            ЗаписьСцены.запреты(б, t);
        }
        StringBuilder с = new StringBuilder(160);
        с.append(String.format(Locale.ROOT, "{\"вид\":\"кадр\",\"t\":%d,\"б\":[%.2f,%.2f,%.2f],\"hp\":%.0f,\"дело\":\"%s\",\"злые\":[", t, б.method_23317(), б.method_23318(), б.method_23321(), Float.valueOf(б.method_6032()), б.tasks().now().replace("\\", "/").replace("\"", "'")));
        boolean первый = true;
        for (class_1308 м : мир.method_8390(class_1308.class, б.method_5829().method_1014(48.0), кто -> кто instanceof class_1569 && кто.method_5805())) {
            с.append(первый ? "" : ",").append(String.format(Locale.ROOT, "[%.2f,%.2f,%.2f,\"%s\"]", м.method_23317(), м.method_23318(), м.method_23321(), class_7923.field_41177.method_10221((Object)м.method_5864()).method_12832()));
            первый = false;
        }
        ЗаписьСцены.строка(с.append("]}").toString());
    }

    private static void блоки(class_3218 мир, BoryaEntity б, boolean все) {
        HashSet<class_2338> стены = new HashSet<class_2338>(б.свояШахта().стены());
        StringBuilder с = new StringBuilder();
        class_2338.class_2339 к = new class_2338.class_2339();
        int i = 0;
        for (int z = 0; z < dz; ++z) {
            for (int y = 0; y < dy; ++y) {
                int x = 0;
                while (x < dx) {
                    char знак;
                    к.method_10103(угол.method_10263() + x, угол.method_10264() + y, угол.method_10260() + z);
                    class_2680 блок = мир.method_8320((class_2338)к);
                    char c = стены.contains(к) && !блок.method_26215() ? (char)'W' : (!блок.method_26227().method_15769() ? (char)'~' : (знак = блок.method_26220((class_1922)мир, (class_2338)к).method_1110() ? (char)'.' : '#'));
                    if (все) {
                        ЗаписьСцены.было[i] = знак;
                    } else if (было[i] != знак) {
                        ЗаписьСцены.было[i] = знак;
                        с.append(с.length() == 0 ? "" : ",").append("[").append(i).append(",\"").append(знак).append("\"]");
                    }
                    ++x;
                    ++i;
                }
            }
        }
        if (все) {
            ЗаписьСцены.строка("{\"вид\":\"блоки\",\"t\":0,\"все\":\"" + new String(было) + "\"}");
        } else if (с.length() > 0) {
            ЗаписьСцены.строка("{\"вид\":\"блоки\",\"t\":" + (мир.method_8510() - начало) + ",\"смена\":[" + String.valueOf(с) + "]}");
        }
    }

    private static void запреты(BoryaEntity б, long t) {
        СвояШахта ш = б.свояШахта();
        int сейчас = ш.неКопать().size();
        if (сейчас == запретовБыло) {
            return;
        }
        запретовБыло = сейчас;
        StringBuilder с = new StringBuilder();
        for (class_2338 к : ш.неКопать()) {
            int x = к.method_10263() - угол.method_10263();
            int y = к.method_10264() - угол.method_10264();
            int z = к.method_10260() - угол.method_10260();
            if (x < 0 || x >= dx || y < 0 || y >= dy || z < 0 || z >= dz) continue;
            с.append(с.length() == 0 ? "" : ",").append(z * dx * dy + y * dx + x);
        }
        ЗаписьСцены.строка("{\"вид\":\"запреты\",\"t\":" + t + ",\"всего\":" + сейчас + ",\"клетки\":[" + String.valueOf(с) + "]}");
    }

    private static void строка(String что) {
        try {
            файл.write(что);
            файл.write(10);
            файл.flush();
        }
        catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | запись сцены: не пишется: {}", (Object)e.toString());
            ЗаписьСцены.закрыть();
        }
    }

    private static void закрыть() {
        if (файл != null) {
            try {
                файл.close();
            }
            catch (IOException iOException) {
                // empty catch block
            }
            файл = null;
        }
    }

    static {
        запретовБыло = -1;
    }
}

