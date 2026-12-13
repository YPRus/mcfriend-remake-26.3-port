/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import net.donila.friend.McFriend;
import net.minecraft.server.level.ServerPlayer;

/**
 * Язык интерфейса и реплик.
 *
 * <p>Игра сама присылает выбранный язык клиента. Если это английский,
 * {@link #т(String)} подставляет перевод из {@code lang/ui_en.json}, а
 * {@link Lines} читает реплики из папки {@code lines_en}. Русский остаётся
 * языком по умолчанию: незнакомые строки возвращаются как есть.
 */
public final class Язык {
    private static final Gson GSON = new Gson();
    private static final ThreadLocal<String> КОД = new ThreadLocal<>();
    private static volatile Map<String, String> словарь;

    private Язык() {
    }

    public static void установить(String язык) {
        if (язык == null || язык.isBlank()) {
            return;
        }
        String новый = язык.trim().toLowerCase(Locale.ROOT);
        if (!новый.equals(код())) {
            КОД.set(новый);
            McFriend.LOGGER.info("Боря: язык интерфейса — {}", новый);
        }
    }

    public static String код() {
        String код = КОД.get();
        return код == null ? "ru_ru" : код;
    }

    public static boolean английский() {
        return английский(код());
    }

    public static boolean английский(String код) {
        return код != null && код.toLowerCase(Locale.ROOT).startsWith("en");
    }

    public static String выбрать(boolean английский) {
        String прежний = КОД.get();
        КОД.set(английский ? "en_us" : "ru_ru");
        return прежний;
    }

    public static String выбрать(ServerPlayer игрок) {
        return выбрать(игрок != null && английский(игрок.clientInformation().language()));
    }

    public static void восстановить(String прежний) {
        if (прежний == null) {
            КОД.remove();
        } else {
            КОД.set(прежний);
        }
    }

    /** Перевод строки интерфейса. Неизвестные строки не трогаем. */
    public static String т(String русский) {
        return т(русский, английский());
    }

    public static String т(String русский, boolean английский) {
        if (русский == null || русский.isEmpty() || !английский) {
            return русский;
        }
        Map<String, String> карта = словарь();
        String перевод = карта.get(русский);
        return перевод == null || перевод.isEmpty() ? русский : перевод;
    }

    private static Map<String, String> словарь() {
        Map<String, String> готовый = словарь;
        if (готовый != null) {
            return готовый;
        }
        HashMap<String, String> новый = new HashMap<>();
        try (InputStream in = Язык.class.getResourceAsStream("/assets/mcfriend/lang/ui_en.json")) {
            if (in != null) {
                Map<String, String> прочитанный = GSON.fromJson(
                    new InputStreamReader(in, StandardCharsets.UTF_8),
                    new TypeToken<Map<String, String>>() {}.getType());
                if (прочитанный != null) {
                    новый.putAll(прочитанный);
                }
            }
        } catch (Exception беда) {
            McFriend.LOGGER.warn("Боря: ui_en.json не прочитался — {}", беда.toString());
        }
        словарь = Collections.unmodifiableMap(новый);
        return словарь;
    }
}
