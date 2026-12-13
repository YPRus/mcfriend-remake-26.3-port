/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ЛогБеты;
import net.donila.friend.debug.ОтметкаМир;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeEvents;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.donila.friend.talk.Bubble;
import net.donila.friend.task.Threat;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public final class Отметка {
    private static final double ВОКРУГ = 40.0;
    private static final AtomicInteger НОМЕР = new AtomicInteger();

    private Отметка() {
    }

    public static int следующая() {
        return НОМЕР.incrementAndGet();
    }

    public static void снимок(MinecraftServer сервер, int номер) {
        for (class_3222 игрок : сервер.method_3760().method_14571()) {
            class_3218 мир = игрок.method_51469();
            Отметка.строка(номер, String.format(Locale.ROOT, "ты: %s, %s, здоровье %.1f, режим %s; день %d, время %d, %s", Отметка.место((class_1297)игрок), мир.method_27983().method_29177(), Float.valueOf(игрок.method_6032()), игрок.field_13974.method_14257().method_8381(), мир.method_8532() / 24000L, мир.method_8532() % 24000L, мир.method_8546() ? "гроза" : (мир.method_8419() ? "дождь" : "ясно")));
        }
        int борь = 0;
        for (class_3218 мир : сервер.method_3738()) {
            for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, кто -> true)) {
                ++борь;
                Отметка.боря(номер, мир, боря);
            }
        }
        if (борь == 0) {
            Отметка.строка(номер, "Боря: рядом с тобой его нет, мир вокруг него не загружен");
        }
        ОтметкаМир.сохранить(сервер, номер);
    }

    public static void текст(int номер, String текст) {
        String слова = текст.strip().replaceAll("\\s*\\R\\s*", " / ");
        Отметка.строка(номер, (String)(слова.isEmpty() ? "окно закрыто без слов" : "написал: " + слова));
    }

    private static void боря(int номер, class_3218 мир, BoryaEntity боря) {
        HomeMemory.Дом дом = боря.дом().дом();
        StringBuilder показатели = new StringBuilder();
        for (Meter показатель : боря.meters().all()) {
            показатели.append(String.format(Locale.ROOT, " %s %.1f", показатель.name(), показатель.value()));
        }
        Отметка.строка(номер, String.format(Locale.ROOT, "Боря: %s, %s, дело «%s», здоровье %.1f,%s", Отметка.место((class_1297)боря), мир.method_27983().method_29177(), боря.tasks().now(), Float.valueOf(боря.method_6032()), показатели));
        Отметка.строка(номер, String.format(Locale.ROOT, "Боря: дом %s, у дома %s, проводы %s, по приказу %s, дорога ходов %d, бил его %s; в мешке: %s", new Object[]{дом == null ? "нет" : String.format(Locale.ROOT, "%.0f %.0f", дом.x(), дом.z()), боря.уДома(), боря.проводить(), боря.ordered(), боря.getRoute().moves().size(), Отметка.имя(боря.method_6065()), Отметка.мешок(боря)}));
        Отметка.строка(номер, Отметка.дом(мир, боря));
        long молчит = боря.bubble().молчит() / 20L;
        StringBuilder фразы = new StringBuilder();
        for (Bubble.Прозвучала ф : боря.bubble().прозвучали()) {
            фразы.append(фразы.isEmpty() ? "" : "; ").append(String.format(Locale.ROOT, "«%s» %d с назад%s", ф.текст(), (мир.method_8510() - ф.когда()) / 20L, ф.место() == null ? "" : " (" + ф.место() + ")"));
        }
        Отметка.строка(номер, String.format(Locale.ROOT, "Боря: молчит %d с; последние фразы: %s", молчит, фразы.isEmpty() ? "нет" : фразы));
        Отметка.строка(номер, "Боря: " + боря.роща().дляОтметки(мир, боря));
        Отметка.строка(номер, ЛогБеты.строка(мир, боря));
        List злые = мир.method_8390(class_1308.class, боря.method_5829().method_1014(40.0), м -> м.method_5805() && м != боря && Threat.угроза((class_1297)м));
        for (class_1308 злой : злые) {
            Отметка.строка(номер, String.format(Locale.ROOT, "злой: %s%s в %.1f бл от Бори, %s, идёт на: %s", Отметка.имя((class_1309)злой), злой.method_6109() ? " (мелкий)" : "", Float.valueOf(злой.method_5739((class_1297)боря)), Отметка.место((class_1297)злой), Отметка.имя(Threat.наКого(злой))));
        }
        if (злые.isEmpty()) {
            Отметка.строка(номер, "злых ближе 40 блоков к Боре нет");
        }
    }

    private static String дом(class_3218 мир, BoryaEntity боря) {
        String было;
        class_3222 игрок;
        class_1657 class_16572 = мир.method_18460((class_1297)боря, 512.0);
        class_3222 ты = class_16572 instanceof class_3222 ? (игрок = (class_3222)class_16572) : null;
        List<HomeGuess.Оценка> все = HomeGuess.оценить(мир, ты != null ? ты.method_24515() : боря.method_24515(), 48, ты);
        HomeEvents события = боря.событияДома();
        String string = было = события.пункт() == null ? "событий дома не было" : "последнее событие дома: «" + события.пункт().name() + "»";
        if (все.isEmpty()) {
            return "Боря: дом на F9 — построек рядом с тобой нет; " + было;
        }
        HomeGuess.Оценка о = все.get(0);
        return String.format(Locale.ROOT, "Боря: дом на F9 — %.0f %%, ступень «%s»; улики: %s; материал: %s; зон %d; %s", 100.0 * о.вероятность(), о.ступень().слово, о.словами(), о.материалом(), все.size(), было);
    }

    private static String мешок(BoryaEntity боря) {
        StringBuilder что = new StringBuilder();
        for (int i = 0; i < боря.bag().method_5439(); ++i) {
            class_1799 вещь = боря.bag().method_5438(i);
            if (вещь.method_7960()) continue;
            что.append(что.isEmpty() ? "" : ", ").append(вещь.method_7964().getString()).append(" ").append(вещь.method_7947());
        }
        return что.isEmpty() ? "пусто" : что.toString();
    }

    private static String место(class_1297 кто) {
        return String.format(Locale.ROOT, "%.1f %.1f %.1f", кто.method_23317(), кто.method_23318(), кто.method_23321());
    }

    private static String имя(class_1309 кто) {
        return кто == null ? "никто" : кто.method_5477().getString();
    }

    private static void строка(int номер, String что) {
        McFriend.LOGGER.info("ОТМЕТКА {} | {}", (Object)номер, (Object)что);
    }
}

