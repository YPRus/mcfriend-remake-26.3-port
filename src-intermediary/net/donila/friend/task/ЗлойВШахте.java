/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Moves;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Лаз;
import net.donila.friend.task.СвояШахта;
import net.donila.friend.task.ХодЗлого;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1628;
import net.minecraft.class_1799;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2902;
import net.minecraft.class_3218;
import net.minecraft.class_3532;

public final class ЗлойВШахте {
    static final int ДАЛЬ = 20;
    static final int КЛЕТОК = 15000;
    static final int ШАГОВ = 40;
    static final int ШАГОВ_ОТСТАЛ = 80;
    static final int ВЕРИТ_СТЕНЕ = 200;
    static final int ДАЛЬ_ОТСТАЛ = 40;
    static final int КЛЕТОК_ОТСТАЛ = 20000;
    static final int СТЕНА_НЕ_БОЛЬШЕ = 4;
    static final int СТЕНА_ОТ = 2;
    static final int СТЕНА_ДО = 8;
    static final int РАНЬШЕ_ЗЛОГО = 3;
    static final double ХОД_ОТ = 40.0;
    static final int ПЕРЕСЧЁТ = 10;
    static final long В_КОРОБКЕ = 600L;
    static final int ОТСТУПИТЬ = 8;
    static final int ОТ_СТРЕЛКА = 3;
    static final int ОТ_СТРЕЛКА_ШАГОВ = 8;
    static final double РУДА_НЕ_БЛИЖЕ = 10.0;
    static final double ПЕЩЕРА_НЕ_БЛИЖЕ = 12.0;
    static final int СОГНАЛИ_ДОМОЙ = 3;
    static final long СОГНАЛИ_РАЗ_В = 600L;
    private static final Map<UUID, long[]> ДОСТАНЕТ = new HashMap<UUID, long[]>();
    private static final Map<UUID, Integer> ЗА_СТЕНОЙ_ДО = new HashMap<UUID, Integer>();
    private static final List<ХодЗлого> ХОДЫ = new ArrayList<ХодЗлого>();
    static final int МНОГО = 2;
    static final double МНОГО_БЛИЖЕ = 16.0;
    static final int ПЕШКОМ_ШАГОВ = 40;
    static final int ПЕШКОМ_ВНИЗ = 8;
    static final int ПЕШКОМ_КЛЕТОК = 6000;
    static final int ПЕШКОМ_ДАЛЬ = 24;
    static final int ПЕШКОМ_РАЗ_В = 20;
    public static volatile boolean ПО_ВОЗДУХУ;
    private static final Map<UUID, long[]> ПЕШКОМ;
    static final int НЕ_ОТСТУПАТЬ = 200;
    static final int НЕ_ДОШЁЛ_РАЗ = 3;
    private static final Map<UUID, long[]> ОТСТУПАЛ;

    private ЗлойВШахте() {
    }

    public static boolean свои(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return false;
        }
        class_3218 мир = (class_3218)class_19372;
        СвояШахта ш = who.свояШахта();
        СвояШахта.Поход п = ш.поход();
        if (п == null || п.шаг != СвояШахта.Шаг.ВНИЗ && п.шаг != СвояШахта.Шаг.НАВЕРХ || !ш.есть() || Foe.игрок(who, 32.0) != null) {
            return false;
        }
        class_2338 я = who.method_24515();
        return Where.подЗемлёй(мир, я) || я.method_10264() <= ш.вход().method_10264() - 3 && (ЗлойВШахте.вСвоёмХоде(ш, who) || мир.method_8624(class_2902.class_2903.field_13203, я.method_10263(), я.method_10260()) > я.method_10264() + 2);
    }

    public static class_1308 злойУ(BoryaEntity who, class_2338 где, double r) {
        if (!ЗлойВШахте.свои(who)) {
            return null;
        }
        for (class_1308 м : who.враги().злые()) {
            if (!м.method_5805() || !who.враги().знает(м) || Fight.возьмётся(who, м) || !м.method_24515().method_19771((class_2382)где, r)) continue;
            return м;
        }
        return null;
    }

    static boolean вСвоёмХоде(СвояШахта ш, BoryaEntity who) {
        return ш.место(who.method_24515()) || ш.гдеЯ(who) >= 0 || ш.этажГде(who) >= 0;
    }

    private static boolean открыта(class_3218 мир, class_2338 к) {
        return мир.method_8477(к) && мир.method_8320(к).method_26220((class_1922)мир, к).method_1110();
    }

    private static boolean пролезет(class_3218 мир, class_2338.class_2339 к) {
        if (!ЗлойВШахте.открыта(мир, (class_2338)к)) {
            return false;
        }
        int y = к.method_10264();
        boolean над = ЗлойВШахте.открыта(мир, (class_2338)к.method_33098(y + 1));
        boolean под = над || ЗлойВШахте.открыта(мир, (class_2338)к.method_33098(y - 1));
        к.method_33098(y);
        return под;
    }

    private static Поиск искать(class_3218 мир, BoryaEntity who, class_238 цель, Set<Long> закрыто, int дальше, int неБольше, int шаговНеБольше) {
        class_2338 от = who.method_24515();
        HashSet<Long> цели = new HashSet<Long>();
        class_238 коробка = цель.method_1011(0.1);
        for (int x = class_3532.method_15357((double)коробка.field_1323); x <= class_3532.method_15357((double)коробка.field_1320); ++x) {
            for (int y = class_3532.method_15357((double)коробка.field_1322); y <= class_3532.method_15357((double)коробка.field_1325); ++y) {
                for (int z = class_3532.method_15357((double)коробка.field_1321); z <= class_3532.method_15357((double)коробка.field_1324); ++z) {
                    цели.add(class_2338.method_10064((int)x, (int)y, (int)z));
                }
            }
        }
        int цx = class_3532.method_15357((double)((цель.field_1323 + цель.field_1320) / 2.0));
        int цy = class_3532.method_15357((double)цель.field_1322);
        int цz = class_3532.method_15357((double)((цель.field_1321 + цель.field_1324) / 2.0));
        PriorityQueue<Узел> очередь = new PriorityQueue<Узел>();
        HashMap<Long, Long> откуда = new HashMap<Long, Long>();
        HashMap<Long, Integer> шаги = new HashMap<Long, Integer>();
        int номер = 0;
        for (class_2338 старт : new class_2338[]{от, от.method_10084()}) {
            long к = старт.method_10063();
            if (закрыто.contains(к)) continue;
            шаги.put(к, 0);
            очередь.add(new Узел(Math.abs(старт.method_10263() - цx) + Math.abs(старт.method_10264() - цy) + Math.abs(старт.method_10260() - цz), 0, к, номер++));
        }
        class_2338.class_2339 туда = new class_2338.class_2339();
        int клеток = 0;
        while (!очередь.isEmpty()) {
            Узел у = (Узел)очередь.poll();
            if (шаги.getOrDefault(у.где, Integer.MAX_VALUE) < у.шагов) continue;
            if (цели.contains(у.где)) {
                ArrayList<class_2338> путь = new ArrayList<class_2338>();
                Long к = у.где;
                while (к != null) {
                    путь.add(class_2338.method_10092((long)к));
                    к = (Long)откуда.get(к);
                }
                Collections.reverse(путь);
                return new Поиск(Итог.ДА, путь);
            }
            if (клеток++ > неБольше) {
                return new Поиск(Итог.НЕ_ЗНАЮ, null);
            }
            int x = class_2338.method_10061((long)у.где);
            int y = class_2338.method_10071((long)у.где);
            int z = class_2338.method_10083((long)у.где);
            for (class_2350 d : class_2350.values()) {
                int nx = x + d.method_10148();
                int ny = y + d.method_10164();
                int nz = z + d.method_10165();
                if (Math.abs(nx - от.method_10263()) > дальше || Math.abs(ny - от.method_10264()) > дальше || Math.abs(nz - от.method_10260()) > дальше) continue;
                long к = class_2338.method_10064((int)nx, (int)ny, (int)nz);
                if (у.шагов + 1 > шаговНеБольше || закрыто.contains(к) || шаги.getOrDefault(к, Integer.MAX_VALUE) <= у.шагов + 1) continue;
                туда.method_10103(nx, ny, nz);
                if (!цели.contains(к) && !ЗлойВШахте.пролезет(мир, туда)) continue;
                шаги.put(к, у.шагов + 1);
                откуда.put(к, у.где);
                очередь.add(new Узел(у.шагов + 1 + Math.abs(nx - цx) + Math.abs(ny - цy) + Math.abs(nz - цz), у.шагов + 1, к, номер++));
            }
        }
        return new Поиск(Итог.НЕТ, null);
    }

    public static boolean заСтеной(BoryaEntity who, class_1308 м) {
        long[] было;
        if (м == null || !м.method_5805() || !ЗлойВШахте.свои(who)) {
            return false;
        }
        Integer верит = ЗА_СТЕНОЙ_ДО.get(м.method_5667());
        if (верит != null) {
            if (who.field_6012 < верит && верит - who.field_6012 <= 200) {
                return true;
            }
            ЗА_СТЕНОЙ_ДО.remove(м.method_5667());
        }
        if ((было = ДОСТАНЕТ.get(м.method_5667())) != null && (long)who.field_6012 >= было[0] && (long)who.field_6012 - было[0] < 10L) {
            return было[1] == 0L;
        }
        if (ДОСТАНЕТ.size() > 64) {
            ДОСТАНЕТ.clear();
        }
        Итог итог = ЗлойВШахте.искать((class_3218)((class_3218)who.method_37908()), (BoryaEntity)who, (class_238)м.method_5829(), Set.of(), (int)20, (int)15000, (int)40).итог;
        ДОСТАНЕТ.put(м.method_5667(), new long[]{who.field_6012, итог == Итог.НЕТ ? 0L : 1L});
        return итог == Итог.НЕТ;
    }

    private static int блоков(BoryaEntity who) {
        int всего = Moves.canLayWith(who.method_6047()) ? who.method_6047().method_7947() : 0;
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            class_1799 с = who.bag().method_5438(i);
            if (!Moves.canLayWith(с)) continue;
            всего += с.method_7947();
        }
        return всего;
    }

    private static List<class_2338> сечение(class_3218 мир, class_2338 клетка, class_2350.class_2351 ось) {
        ArrayList<class_2338> стена = new ArrayList<class_2338>();
        HashSet<Long> было = new HashSet<Long>();
        стена.add(клетка.method_10062());
        было.add(клетка.method_10063());
        for (int i = 0; i < стена.size(); ++i) {
            for (class_2350 d : class_2350.values()) {
                class_2338 рядом;
                if (d.method_10166() == ось || !было.add((рядом = ((class_2338)стена.get(i)).method_10093(d)).method_10063()) || !ЗлойВШахте.открыта(мир, рядом)) continue;
                стена.add(рядом);
                if (стена.size() <= 4) continue;
                return null;
            }
        }
        return стена;
    }

    private static List<class_2338> стена(class_3218 мир, BoryaEntity who, class_238 цель, int дальше, int неБольше, int шагов) {
        class_2338 с;
        Поиск путь = ЗлойВШахте.искать(мир, who, цель, Set.of(), дальше, неБольше, шагов);
        if (путь.итог == Итог.НЕТ) {
            return List.of();
        }
        if (путь.итог != Итог.ДА) {
            return null;
        }
        int есть = ЗлойВШахте.блоков(who);
        class_2338 я = who.method_24515();
        List<class_2338> лучшая = null;
        for (int i = 2; i <= Math.min(путь.путь.size() - 2, 8); ++i) {
            class_2338 к = путь.путь.get(i);
            class_2338 пред = путь.путь.get(i - 1);
            class_2350.class_2351 ось = к.method_10263() != пред.method_10263() ? class_2350.class_2351.field_11048 : (к.method_10264() != пред.method_10264() ? class_2350.class_2351.field_11052 : class_2350.class_2351.field_11051);
            List<class_2338> стена = ЗлойВШахте.сечение(мир, к, ось);
            if (стена == null || стена.size() > есть || лучшая != null && стена.size() >= лучшая.size()) continue;
            HashSet<Long> закрыто = new HashSet<Long>();
            boolean занято = false;
            for (class_2338 с2 : стена) {
                закрыто.add(с2.method_10063());
                занято |= с2.equals((Object)я) || с2.equals((Object)я.method_10084()) || !мир.method_18467(class_1309.class, new class_238(с2)).isEmpty();
            }
            if (занято || ЗлойВШахте.искать((class_3218)мир, (BoryaEntity)who, (class_238)цель, закрыто, (int)дальше, (int)неБольше, (int)шагов).итог != Итог.НЕТ) continue;
            лучшая = стена;
            if (стена.size() <= 2) break;
        }
        if (лучшая == null) {
            return null;
        }
        лучшая.sort((а, б) -> Integer.compare(а.method_10264(), б.method_10264()));
        Placed твоё = Placed.of(мир);
        ArrayList<class_2338> поставил = new ArrayList<class_2338>();
        Iterator iterator = лучшая.iterator();
        while (iterator.hasNext() && Burrow.поставить(who, мир, с = (class_2338)iterator.next())) {
            твоё.отметить(с);
            who.свояШахта().стена(с);
            поставил.add(с);
        }
        ДОСТАНЕТ.clear();
        return поставил.size() == лучшая.size() ? поставил : null;
    }

    public static boolean ходыЕсть() {
        return !ХОДЫ.isEmpty();
    }

    static Лаз лаз(BoryaEntity who, class_3218 мир) {
        class_2338 я = who.method_24515();
        ArrayList<class_243> злые = new ArrayList<class_243>();
        for (class_1308 м : who.враги().злые()) {
            if (!м.method_5805() || !who.враги().знает(м) || Fight.возьмётся(who, м) || !м.method_24515().method_19771((class_2382)я, 40.0)) continue;
            злые.add(м.method_19538());
        }
        return new Лаз(мир, who, who.свояШахта(), я, ХОДЫ, злые);
    }

    public static void ходЗлых(BoryaEntity who, class_3218 мир, int камня) {
        СвояШахта ш = who.свояШахта();
        class_2338 я = who.method_24515();
        ArrayList<class_2338> места = new ArrayList<class_2338>();
        for (class_1308 м : who.враги().злые()) {
            if (!м.method_5805() || !who.враги().знает(м) || Fight.возьмётся(who, м) || !м.method_24515().method_19771((class_2382)я, 40.0)) continue;
            места.add(м.method_24515());
        }
        for (class_2338 о : ш.опасные()) {
            if (!о.method_19771((class_2382)я, 40.0)) continue;
            места.add(о);
        }
        HashSet<class_2338> стенки = new HashSet<class_2338>();
        ArrayList<ХодЗлого> ходы = new ArrayList<ХодЗлого>();
        int клеток = 0;
        int общих = 0;
        block2: for (class_2338 место : места) {
            for (ХодЗлого был : ходы) {
                if (!был.есть(место) && !был.есть(место.method_10084())) continue;
                continue block2;
            }
            ХодЗлого ход = ХодЗлого.от(мир, место, я);
            if (ход.пуст()) continue;
            ходы.add(ход);
            if (ход.общий()) {
                ++общих;
                continue;
            }
            клеток += ход.клеток();
            ход.стенки(мир, камня, стенки);
        }
        boolean сменилось = стенки.size() != ш.неКопать().size();
        ш.запретить(стенки);
        ХОДЫ.clear();
        for (ХодЗлого ход : ходы) {
            if (ход.общий()) continue;
            ХОДЫ.add(ход);
        }
        if (сменилось) {
            McFriend.LOGGER.info("Боря: своя шахта — ход злых: мест {}, ходов {} (в одном ходе со мной {}), клеток {}; камень у хода не ломаю: {} бл, держу {} бл; я в {}", new Object[]{места.size(), ходы.size(), общих, клеток, стенки.size(), камня, я.method_23854()});
        }
    }

    private static String имя(class_1308 м) {
        return м.method_5864().method_5897().getString();
    }

    private static String даль(BoryaEntity who, class_1308 м) {
        return String.format(Locale.ROOT, "%.1f", Float.valueOf(м.method_5739((class_1297)who)));
    }

    public static boolean заложить(BoryaEntity who, class_3218 мир, class_1308 м) {
        if (м == null || !м.method_5805() || !ЗлойВШахте.свои(who)) {
            return false;
        }
        СвояШахта ш = who.свояШахта();
        Enemies враги = who.враги();
        if (враги.нацелился(who) == null && враги.стрелок(who) == null && (м.method_5858((class_1297)who) > 256.0 || ЗлойВШахте.заСтеной(who, м))) {
            ЗлойВШахте.отстали(who, мир, м);
            return true;
        }
        List<class_2338> стена = ЗлойВШахте.стена(мир, who, м.method_5829(), 20, 15000, 40);
        if (стена == null) {
            return false;
        }
        if (стена.isEmpty()) {
            McFriend.LOGGER.info("Боря: своя шахта — {} в {} бл до меня не достанет (прохода нет): не бегу; я в {}", new Object[]{ЗлойВШахте.имя(м), ЗлойВШахте.даль(who, м), who.method_24515().method_23854()});
            return true;
        }
        class_2338 где = м.method_24515();
        ш.опасно(где);
        ш.согнал(где, стена, мир.method_8510());
        ЗА_СТЕНОЙ_ДО.put(м.method_5667(), who.field_6012 + 200);
        McFriend.LOGGER.info("Боря: своя шахта — {} в {} бл, отбиться не могу: закладываю ход, блоков {}, в {}; злой в {}, я в {}", new Object[]{ЗлойВШахте.имя(м), ЗлойВШахте.даль(who, м), стена.size(), стена.get(0).method_23854(), где.method_23854(), who.method_24515().method_23854()});
        who.eyes().выходка(5, 1.0f);
        return true;
    }

    public static class_2338 кудаБежать(BoryaEntity who, class_3218 мир, class_1308 м) {
        return ЗлойВШахте.кудаБежать(who, мир, м, false);
    }

    public static class_2338 кудаБежать(BoryaEntity who, class_3218 мир, class_1308 м, boolean рядом) {
        if (м == null || !ЗлойВШахте.свои(who)) {
            return null;
        }
        long[] было = ОТСТУПАЛ.get(who.method_5667());
        if (было != null && (long)who.field_6012 < было[5] && было[5] - (long)who.field_6012 <= 200L) {
            return null;
        }
        СвояШахта ш = who.свояШахта();
        class_2338 я = who.method_24515();
        boolean стреляет = Enemies.стрелок(м) && м.method_5805() && м.method_6057((class_1297)who);
        boolean подСтрелами = рядом || стреляет;
        int последняя = ш.ступени().size() - 1;
        ArrayList<class_2338> места = new ArrayList<class_2338>();
        if (!ЗлойВШахте.вСвоёмХоде(ш, who)) {
            class_2338 окно = ш.окно();
            if (окно != null) {
                этаж = ш.этажКлетки(окно);
                int w = ш.ступени().indexOf(окно);
                if (этаж >= 0 && ш.этаж(этаж).начат()) {
                    места.add(ш.этаж(этаж).площадка());
                }
                if (w >= 0) {
                    if (подСтрелами) {
                        места.add(ш.ступени().get(Math.max(0, w - 3)));
                        места.add(ш.ступени().get(Math.min(последняя, w + 3)));
                    }
                    места.add(ш.ступени().get(Math.max(0, w - 8)));
                    места.add(ш.ступени().get(Math.min(последняя, w + 8)));
                }
                места.add(окно);
            }
            места.add(ш.ступени().get(ш.ближняя(who)));
        } else {
            int k = ш.гдеЯ(who);
            int n = этаж = k < 0 ? ш.этажГде(who) : -1;
            if (k < 0) {
                int n2 = k = этаж >= 0 && ш.этаж(этаж).начат() ? ш.ступени().indexOf(ш.этаж(этаж).площадка()) : ш.ближняя(who);
            }
            if (k < 0) {
                return null;
            }
            if (подСтрелами) {
                места.add(ш.ступени().get(Math.max(0, k - 3)));
            }
            места.add(ш.ступени().get(Math.max(0, k - 8)));
            места.add(ш.ступени().get(Math.min(последняя, k + 8)));
            if (этаж >= 0 && ш.этаж(этаж).начат()) {
                места.add(ш.этаж(этаж).площадка());
            }
        }
        ХодЗлого ход = ХодЗлого.от(мир, м.method_24515(), я);
        class_2338 цель = null;
        int дальше = -1;
        block0: for (class_2338 место : места) {
            if (место.method_19771((class_2382)я, 2.5)) continue;
            Поиск путь = ЗлойВШахте.искать(мир, who, new class_238(место).method_1011(0.2), Set.of(), 20, 15000, 40);
            if (путь.итог != Итог.ДА || подСтрелами && путь.путь.size() > 8) continue;
            for (int i = 0; i < путь.путь.size(); ++i) {
                int злому = ход.шагов(путь.путь.get(i));
                if (злому >= 0 && злому < i + 3) continue block0;
            }
            int злому = ход.шагов(место);
            int даль = злому < 0 ? Integer.MAX_VALUE : злому;
            if (даль <= дальше) continue;
            цель = место;
            дальше = даль;
        }
        if (цель == null) {
            if (стреляет) {
                McFriend.LOGGER.info("Боря: своя шахта — {} в {} бл видит меня и стреляет: своего хода рядом нет, не бегу, закрываюсь тут; я в {}", new Object[]{ЗлойВШахте.имя(м), ЗлойВШахте.даль(who, м), я.method_23854()});
            }
            return null;
        }
        McFriend.LOGGER.info(стреляет ? "Боря: своя шахта — {} в {} бл видит меня и стреляет: свой ход рядом — туда, к {}, и заложу за собой; я в {}" : (рядом ? "Боря: своя шахта — злых рядом несколько, ближний {} в {} бл: в пещеру не выхожу, отхожу в свой ход, к {}, и заложу за собой; я в {}" : "Боря: своя шахта — {} в {} бл, тут не заложить: отступаю в свой ход, к {}; я в {}"), new Object[]{ЗлойВШахте.имя(м), ЗлойВШахте.даль(who, м), цель.method_23854(), я.method_23854()});
        ОТСТУПАЛ.put(who.method_5667(), new long[]{who.field_6012, я.method_10263(), я.method_10264(), я.method_10260(), было == null ? 0L : было[4], 0L});
        return цель;
    }

    public static boolean домойОтВхода(BoryaEntity who, class_3218 мир, class_1308 м, class_2338 куда) {
        СвояШахта ш = who.свояШахта();
        if (!ш.есть() || !куда.method_19771((class_2382)ш.вход(), 2.5)) {
            return false;
        }
        СвояШахта.Поход п = ш.поход();
        if (п != null && п.шаг == СвояШахта.Шаг.ВНИЗ) {
            class_2338 где = м.method_24515();
            ш.опасно(где);
            ш.согнал(где, List.of(), мир.method_8510());
        }
        McFriend.LOGGER.info("Боря: своя шахта — {} в {} бл, отступать по своей лестнице — до самого входа ({}): бегу домой, как на земле; я в {}", new Object[]{ЗлойВШахте.имя(м), ЗлойВШахте.даль(who, м), куда.method_23854(), who.method_24515().method_23854()});
        return true;
    }

    public static class_1308 многоЗлых(BoryaEntity who, class_3218 мир) {
        if (!ЗлойВШахте.свои(who)) {
            return null;
        }
        ArrayList<class_1308> рядом = new ArrayList<class_1308>();
        for (class_1308 м2 : who.враги().злые()) {
            if (!ЗлойВШахте.вСчёт(who, мир, м2)) continue;
            рядом.add(м2);
        }
        if (рядом.size() < 2) {
            return null;
        }
        рядом.sort(Comparator.comparingDouble(м -> м.method_5858((class_1297)who)));
        return (class_1308)рядом.get(0);
    }

    private static boolean вСчёт(BoryaEntity who, class_3218 мир, class_1308 м) {
        return м.method_5805() && who.враги().знает(м) && !Fight.возьмётся(who, м) && м.method_5858((class_1297)who) <= 256.0 && Where.подЗемлёй(мир, м.method_24515()) && ЗлойВШахте.дойдёт(who, мир, м);
    }

    public static int злыхРядом(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return 0;
        }
        class_3218 мир = (class_3218)class_19372;
        int сколько = 0;
        for (class_1308 м : who.враги().злые()) {
            if (!ЗлойВШахте.вСчёт(who, мир, м)) continue;
            ++сколько;
        }
        return сколько;
    }

    static boolean дойдёт(BoryaEntity who, class_3218 мир, class_1308 м) {
        if (ПО_ВОЗДУХУ) {
            return !ЗлойВШахте.заСтеной(who, м);
        }
        if (Enemies.стрелок(м) && м.method_6057((class_1297)who)) {
            return true;
        }
        if (м instanceof class_1628) {
            return !ЗлойВШахте.заСтеной(who, м);
        }
        long[] было = ПЕШКОМ.get(м.method_5667());
        if (было != null && (long)who.field_6012 >= было[0] && (long)who.field_6012 - было[0] < 20L) {
            return было[1] != 0L;
        }
        if (ПЕШКОМ.size() > 64) {
            ПЕШКОМ.clear();
        }
        boolean да = ЗлойВШахте.пешком(мир, м.method_24515(), who.method_24515());
        ПЕШКОМ.put(м.method_5667(), new long[]{who.field_6012, да ? 1L : 0L});
        return да;
    }

    private static boolean стоять(class_3218 мир, class_2338.class_2339 к) {
        int y = к.method_10264();
        boolean да = ЗлойВШахте.открыта(мир, (class_2338)к) && ЗлойВШахте.открыта(мир, (class_2338)к.method_33098(y + 1)) && !ЗлойВШахте.открыта(мир, (class_2338)к.method_33098(y - 1));
        к.method_33098(y);
        return да;
    }

    private static boolean пешком(class_3218 мир, class_2338 от, class_2338 цель) {
        class_2338.class_2339 к = new class_2338.class_2339();
        long старт = Long.MIN_VALUE;
        for (int dy = 0; dy <= 3 && старт == Long.MIN_VALUE; ++dy) {
            if (!ЗлойВШахте.стоять(мир, к.method_10103(от.method_10263(), от.method_10264() - dy, от.method_10260()))) continue;
            старт = к.method_10063();
        }
        if (старт == Long.MIN_VALUE) {
            return false;
        }
        Long2IntOpenHashMap шаги = new Long2IntOpenHashMap();
        LongArrayFIFOQueue очередь = new LongArrayFIFOQueue();
        шаги.defaultReturnValue(-1);
        шаги.put(старт, 0);
        очередь.enqueue(старт);
        while (!очередь.isEmpty() && шаги.size() < 6000) {
            long тут = очередь.dequeueLong();
            int шагов = шаги.get(тут);
            int x = class_2338.method_10061((long)тут);
            int y = class_2338.method_10071((long)тут);
            int z = class_2338.method_10083((long)тут);
            if (Math.abs(x - цель.method_10263()) + Math.abs(z - цель.method_10260()) <= 1 && Math.abs(y - цель.method_10264()) <= 1) {
                return true;
            }
            if (шагов >= 40) continue;
            boolean вверх = ЗлойВШахте.открыта(мир, (class_2338)к.method_10103(x, y + 2, z));
            block2: for (class_2350 d : class_2350.class_2353.field_11062) {
                int nx = x + d.method_10148();
                int nz = z + d.method_10165();
                if (Math.abs(nx - от.method_10263()) > 24 || Math.abs(nz - от.method_10260()) > 24) continue;
                if (вверх && ЗлойВШахте.стоять(мир, к.method_10103(nx, y + 1, nz))) {
                    long туда = к.method_10063();
                    if (шаги.containsKey(туда)) continue;
                    шаги.put(туда, шагов + 1);
                    очередь.enqueue(туда);
                    continue;
                }
                if (!ЗлойВШахте.открыта(мир, (class_2338)к.method_10103(nx, y, nz)) || !ЗлойВШахте.открыта(мир, (class_2338)к.method_10103(nx, y + 1, nz))) continue;
                for (int вниз = 0; вниз <= 8; ++вниз) {
                    if (ЗлойВШахте.открыта(мир, (class_2338)к.method_10103(nx, y - вниз - 1, nz))) continue;
                    long туда = class_2338.method_10064((int)nx, (int)(y - вниз), (int)nz);
                    if (шаги.containsKey(туда)) continue block2;
                    шаги.put(туда, шагов + 1);
                    очередь.enqueue(туда);
                    continue block2;
                }
            }
        }
        return false;
    }

    public static void неДобежал(BoryaEntity who, class_2338 куда) {
        long[] было = ОТСТУПАЛ.get(who.method_5667());
        if (было == null || куда == null) {
            return;
        }
        class_2338 я = who.method_24515();
        boolean наМесте = я.method_19771((class_2382)new class_2338((int)было[1], (int)было[2], (int)было[3]), 1.5);
        if (!наМесте && куда.method_19771((class_2382)я, 2.5)) {
            было[4] = 0L;
            return;
        }
        было[4] = было[4] + 1L;
        if (наМесте || было[4] >= 3L) {
            было[4] = 0L;
            было[5] = who.field_6012 + 200;
            McFriend.LOGGER.info("Боря: своя шахта — отступить не вышло ({}), до точки {} далеко: не отступаю, коробка тут; я в {}", new Object[]{наМесте ? "дороги бегом нет" : "не дошёл который раз", куда.method_23854(), я.method_23854()});
        }
    }

    public static boolean наБегу(BoryaEntity who, class_3218 мир, class_1308 моб) {
        boolean рядом;
        class_1308 от;
        if (!ЗлойВШахте.свои(who)) {
            return false;
        }
        СвояШахта ш = who.свояШахта();
        Enemies враги = who.враги();
        class_1308 гонится = враги.нацелился(who);
        class_1308 class_13082 = от = гонится != null ? гонится : моб;
        if (who.field_6012 % 5 == 0 && от != null && от.method_5805() && ЗлойВШахте.заложить(who, мир, от)) {
            ш.спокойноС(-1L);
            return true;
        }
        boolean bl = рядом = моб != null && моб.method_5805() && моб.method_5858((class_1297)who) <= 100.0 && !ЗлойВШахте.заСтеной(who, моб);
        if (гонится != null || рядом || who.ранен() && враги.ближний(who, 16.0) != null) {
            ш.спокойноС(-1L);
            return false;
        }
        long сейчас = мир.method_8510();
        if (ш.спокойноС() < 0L) {
            ш.спокойноС(сейчас);
        }
        if (сейчас - ш.спокойноС() < 40L) {
            return false;
        }
        ш.спокойноС(-1L);
        ЗлойВШахте.отстали(who, мир, моб);
        return true;
    }

    private static void отстали(BoryaEntity who, class_3218 мир, class_1308 м) {
        List<class_2338> стена;
        СвояШахта ш = who.свояШахта();
        if (м == null) {
            McFriend.LOGGER.info("Боря: своя шахта — за мной никто не гонится: останавливаюсь; я в {}", (Object)who.method_24515().method_23854());
            return;
        }
        class_2338 где = м.method_24515();
        List<class_2338> list = стена = м.method_5805() ? ЗлойВШахте.стена(мир, who, м.method_5829(), 40, 20000, 80) : null;
        if (стена != null && !стена.isEmpty()) {
            ЗА_СТЕНОЙ_ДО.put(м.method_5667(), who.field_6012 + 200);
        }
        ш.опасно(где);
        ш.согнал(где, стена, мир.method_8510());
        McFriend.LOGGER.info("Боря: своя шахта — {} отстал (до него {} бл): останавливаюсь, туда больше не пойду; {}; злой в {}, я в {}", new Object[]{ЗлойВШахте.имя(м), ЗлойВШахте.даль(who, м), стена == null ? "ход за собой заложить не вышло" : (стена.isEmpty() ? "прохода ко мне и так нет" : "ход за собой заложил, блоков " + стена.size()), где.method_23854(), who.method_24515().method_23854()});
    }

    public static boolean изКоробкиНаверх(BoryaEntity who, class_3218 мир, boolean тихо) {
        if (!ЗлойВШахте.свои(who)) {
            return false;
        }
        СвояШахта ш = who.свояШахта();
        long сейчас = мир.method_8510();
        if (ш.коробкаС() < 0L || сейчас - ш.коробкаВидел() > 40L) {
            ш.коробкаС(сейчас);
        }
        ш.коробкаВидел(сейчас);
        if (тихо || сейчас - ш.коробкаС() < 600L) {
            return false;
        }
        СвояШахта.Поход п = ш.поход();
        ш.коробкаС(-1L);
        ш.опасно(who.method_24515());
        if (п.бросил.isEmpty()) {
            п.бросил = "злые";
        }
        п.шаг = СвояШахта.Шаг.НАВЕРХ;
        ш.наверхСам(true);
        McFriend.LOGGER.info("Боря: своя шахта — {} с в коробке, злые не уходят: выкапываюсь наверх и домой; руды {} из {} ({}/{}/{}), я в {}", new Object[]{30L, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2], who.method_24515().method_23854()});
        return true;
    }

    static {
        ПЕШКОМ = new HashMap<UUID, long[]>();
        ОТСТУПАЛ = new HashMap<UUID, long[]>();
    }

    private record Узел(int оценка, int шагов, long где, int номер) implements Comparable<Узел>
    {
        @Override
        public int compareTo(Узел другой) {
            return this.оценка != другой.оценка ? Integer.compare(this.оценка, другой.оценка) : Integer.compare(this.номер, другой.номер);
        }
    }

    private record Поиск(Итог итог, List<class_2338> путь) {
    }

    private static enum Итог {
        ДА,
        НЕТ,
        НЕ_ЗНАЮ;

    }
}

