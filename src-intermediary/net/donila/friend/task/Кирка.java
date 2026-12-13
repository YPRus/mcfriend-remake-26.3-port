/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.Placed;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Добывает;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Получил;
import net.donila.friend.task.ПослеСна;
import net.donila.friend.task.Теснота;
import net.donila.friend.task.УчитсяКопать;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.class_1297;
import net.minecraft.class_1301;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2244;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_7923;

public final class Кирка {
    public static final long ВМЕСТЕ_НАДО = 12000L;
    public static final long ВМЕСТЕ_САМ = 36000L;
    public static final double ВМЕСТЕ_БЛИЖЕ = 20.0;
    public static final int РУД_НАДО = 2;
    static final long ПОМНИТ_ПОКАЗ = 24000L;
    static final int ПОКАЗАННЫХ = 32;
    static final String ЖЕЛЕЗНАЯ = "к3";
    private final List<Показанная> показал = new ArrayList<Показанная>();
    boolean окноЖдёт;
    private final Map<class_1792, Integer> своя = new LinkedHashMap<class_1792, Integer>();
    class_2338 самОт;
    static final double ПОВОДОК = 16.0;
    static final int ЖИЛА_ТИКОВ = 600;
    static final double ОТ_ТЕБЯ = 24.0;
    static final long ТЫ_ВСКРЫЛ_ЖДЁТ = 100L;
    static final long БРОСИЛ_НЕ_ТРОГАЕТ = 3600L;
    static final long НЕ_ДОСТАТЬ = 1200L;
    static final int ЛАВА_ВОКРУГ = 2;
    static final int ЛАВА_ПОД = 4;
    long грустьДо = -1L;
    Жила жила;
    final Set<class_2338> полВыбит = new LinkedHashSet<class_2338>();
    final Set<class_2338> местаУЛавы = new HashSet<class_2338>();
    boolean трещалаСказал;
    private final Map<class_2338, Long> неТрогать = new HashMap<class_2338, Long>();
    final Set<class_2338> мои = new HashSet<class_2338>();
    final Set<Long> плохиеМеста = new HashSet<Long>();
    private final List<ТыСломал> тыСломал = new ArrayList<ТыСломал>();
    private int искалВ = -1073741824;
    private class_2338 нашёл;
    public static boolean навыкНаСтенде;
    private static final boolean СТЕНД;
    boolean другойКиркой;
    private static final double[] ТОЧКИ_ГРАНИ;
    static final double БЛИЗКО = 2.5;
    static final double РУКА_СТРОЯ = 3.7;
    private String самЛог;
    private int самЛогВ = -1073741824;
    private final Map<class_2338, int[]> запретОт = new HashMap<class_2338, int[]>();
    private final Map<class_2338, Integer> отложены = new HashMap<class_2338, Integer>();
    class_1792 показано;
    private boolean послеЗагрузки = true;
    long рудуТебеВ = -1L;
    UUID рудуТебеКому;
    static final long ПРОСИТ_ЧЕРЕЗ = 1200L;
    long сломаласьВ = -1L;
    boolean просилЗаСпуск;
    private boolean былаХозяйкина;
    static final int КРОВАТЬ_РЯДОМ = 8;
    static final long КРОВАТЬ_СВЕЖАЯ = 2400L;
    static final double ТЫ_ТУТ = 8.0;
    class_2338 кроватьПослеСна;
    boolean тыБылТут;
    long проснулсяВ = -1L;
    boolean несётКровать;
    public class_2338 поблагодарилЗа;
    private boolean сказалНетВторой;

    static class_1657 ты(class_3218 мир, BoryaEntity who, double ближе) {
        return мир.method_8604(who.method_23317(), who.method_23318(), who.method_23321(), ближе, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
    }

    static boolean вместе(class_3218 мир, BoryaEntity who, class_1657 ты) {
        return ты != null && (double)who.method_5739((class_1297)ты) <= 20.0 && Where.вШахте(мир, who.method_24515()) && Where.вШахте(мир, ты.method_24515());
    }

    public static boolean умеет() {
        return MineProgress.взят("к1");
    }

    public static boolean пораУчиться() {
        if (Кирка.умеет() || !OpenSkills.шахта()) {
            return false;
        }
        long вместе = MineProgress.вместеВШахте();
        return вместе >= 36000L || вместе >= 12000L && MineProgress.рудыУчёбы().size() >= 2;
    }

    public void tick(BoryaEntity who) {
        class_1657 ты;
        class_3218 мир;
        block11: {
            block10: {
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block10;
                мир = (class_3218)class_19372;
                if (who.field_6012 % 20 == 0) break block11;
            }
            return;
        }
        if (OpenSkills.шахта() && !Кирка.умеет() && Кирка.вместе(мир, who, ты = Кирка.ты(мир, who, 20.0))) {
            boolean было = Кирка.пораУчиться();
            long стало = MineProgress.плюсВместе(20L);
            if (стало % 1200L < 20L) {
                McFriend.LOGGER.info("Боря: учёба кирке — вместе в шахте {} мин, руд {} {}", new Object[]{стало / 1200L, MineProgress.рудыУчёбы().size(), MineProgress.рудыУчёбы()});
            }
            if (!было && Кирка.пораУчиться()) {
                McFriend.LOGGER.info("Боря: учёба кирке — пора: вместе {} мин, руды {}", (Object)(стало / 1200L), MineProgress.рудыУчёбы());
            }
        }
        this.показал.removeIf(п -> мир.method_8510() - п.когда() > 24000L);
        if (!this.мои.isEmpty() && !who.шахта().заперта()) {
            this.мои.clear();
        }
        this.проситьКирку(мир, who);
        this.нетВторой(мир, who);
        if (this.послеЗагрузки) {
            this.послеЗагрузки = false;
            if (Кирка.показная(who.method_6079()) && !(who.tasks().current() instanceof Добывает)) {
                this.показано = who.method_6079().method_7909();
                Кирка.убратьПоказ(who);
            }
        }
        if (this.окноЖдёт && ПодЗемлёй.свободен(who) && !who.bubble().говорит() && (ты = Кирка.ты(мир, who, 64.0)) != null) {
            this.окноЖдёт = false;
            УчитсяКопать.послатьОкно(ты);
        }
    }

    public void показал(BoryaEntity who, class_2338 где, ПодЗемлёй.Руда какая) {
        if (где == null || какая == null || Кирка.умеет()) {
            return;
        }
        this.показал.add(new Показанная(где.method_10062(), какая, who.method_37908().method_8510()));
        while (this.показал.size() > 32) {
            this.показал.remove(0);
        }
    }

    public static void подключить() {
        PlayerBlockBreakEvents.AFTER.register((мир, ты, где, что, блок) -> {
            class_3218 сервер;
            block4: {
                block3: {
                    if (!(мир instanceof class_3218)) break block3;
                    сервер = (class_3218)мир;
                    if (!ты.method_7325()) break block4;
                }
                return;
            }
            boolean руда = Кирка.рудаЛюбая(что);
            for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, ты.method_5829().method_1014(24.0))) {
                боря.кирка().тыСломалБлок(сервер, где);
                if (!руда) continue;
                боря.кирка().тыДобыл(сервер, боря, ты, где, что);
            }
        });
    }

    static boolean рудаЛюбая(class_2680 s) {
        return s.method_26164(class_3481.field_29193) || s.method_26164(class_3481.field_28988) || s.method_26164(class_3481.field_29195) || s.method_26164(class_3481.field_23062) || s.method_26164(class_3481.field_28990) || s.method_26164(class_3481.field_28991) || s.method_26164(class_3481.field_28989) || s.method_26164(class_3481.field_29194);
    }

    void тыДобыл(class_3218 мир, BoryaEntity who, class_1657 ты, class_2338 где, class_2680 что) {
        ПодЗемлёй.Руда какая;
        if (!OpenSkills.шахта() || !Кирка.вместе(мир, who, ты)) {
            return;
        }
        if (!MineProgress.взят(ЖЕЛЕЗНАЯ)) {
            int уровень = MineProgress.добавитьОпыт(1);
            McFriend.LOGGER.info("Боря: шахта — ты добыл руду при мне, +1 опыта ({} из {}{})", new Object[]{MineProgress.опыт(), MineProgress.нужноОпыта(), уровень > 0 ? ", уровень " + уровень : ""});
        }
        if ((какая = ПодЗемлёй.руда(что)) == null || Кирка.умеет()) {
            return;
        }
        for (Показанная п : this.показал) {
            if (п.какая() != какая || !Кирка.близко(п.где(), где)) continue;
            if (MineProgress.плюсРуда(какая.метка)) {
                McFriend.LOGGER.info("Боря: учёба кирке — ты добыл руду, что я показал: {} (всего {} {})", new Object[]{какая.метка, MineProgress.рудыУчёбы().size(), MineProgress.рудыУчёбы()});
            }
            return;
        }
    }

    private static boolean близко(class_2338 показанный, class_2338 где) {
        return показанный.method_10262((class_2382)где) <= 64.0;
    }

    public void добыл(class_1792 что, int сколько) {
        if (сколько > 0) {
            this.своя.merge(что, сколько, Integer::sum);
        }
    }

    public int своя(BoryaEntity who, class_1792 что) {
        Integer n = this.своя.get(что);
        return n == null ? 0 : Math.min(n, Кирка.сколькоУНего(who, что));
    }

    public Map<class_1792, Integer> своя(BoryaEntity who) {
        LinkedHashMap<class_1792, Integer> есть = new LinkedHashMap<class_1792, Integer>();
        for (class_1792 что : this.своя.keySet()) {
            int n = this.своя(who, что);
            if (n <= 0) continue;
            есть.put(что, n);
        }
        return есть;
    }

    public void отдал(class_1792 что, int сколько) {
        Integer n = this.своя.get(что);
        if (n == null) {
            return;
        }
        if (n - сколько <= 0) {
            this.своя.remove(что);
        } else {
            this.своя.put(что, n - сколько);
        }
    }

    static int сколькоУНего(BoryaEntity who, class_1792 что) {
        int n = 0;
        if (who.method_6047().method_31574(что)) {
            n += who.method_6047().method_7947();
        }
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            if (!who.bag().method_5438(i).method_31574(что)) continue;
            n += who.bag().method_5438(i).method_7947();
        }
        return n;
    }

    boolean сам() {
        return this.самОт != null;
    }

    boolean мояЖила(class_2338 где) {
        return this.мои.stream().anyMatch(м -> м.method_10262((class_2382)где) <= 9.0);
    }

    public static int ступеньКирки() {
        if (!Кирка.какВИгре()) {
            return 5;
        }
        if (MineProgress.взят("к5")) {
            return 5;
        }
        if (MineProgress.взят("к4")) {
            return 4;
        }
        if (MineProgress.взят(ЖЕЛЕЗНАЯ)) {
            return 3;
        }
        if (MineProgress.взят("к2")) {
            return 2;
        }
        return Кирка.умеет() ? 1 : 0;
    }

    public static boolean какВИгре() {
        return !СТЕНД || навыкНаСтенде;
    }

    public static boolean хозяйкинаВДеле(BoryaEntity who) {
        return Кирка.какВИгре() && Кирка.умеет() && Кирка.естьХозяйкина(who) && !who.кирка().другойКиркой;
    }

    static boolean хозяйкинаНеБерёт(BoryaEntity who, class_2680 s) {
        return Кирка.какВИгре() && Кирка.умеет() && Кирка.естьХозяйкина(who) && !КиркаХозяйки.новая().method_7951(s);
    }

    static class_1799 эталон() {
        if (MineProgress.взят("к5")) {
            return new class_1799((class_1935)class_1802.field_22024);
        }
        if (MineProgress.взят("к4")) {
            return new class_1799((class_1935)class_1802.field_8377);
        }
        if (MineProgress.взят(ЖЕЛЕЗНАЯ)) {
            return new class_1799((class_1935)class_1802.field_8403);
        }
        if (MineProgress.взят("к2")) {
            return new class_1799((class_1935)class_1802.field_8387);
        }
        return Кирка.умеет() ? new class_1799((class_1935)class_1802.field_8647) : class_1799.field_8037;
    }

    static boolean поНавыку(class_2680 s) {
        class_1799 э = Кирка.эталон();
        return !э.method_7960() && ПодЗемлёй.руда(s) != null && э.method_7951(s);
    }

    static boolean естьЧем(BoryaEntity who, class_2680 s) {
        if (Кирка.годна(who.method_6047(), s)) {
            return true;
        }
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            if (!Кирка.годна(who.bag().method_5438(i), s)) continue;
            return true;
        }
        return false;
    }

    private static boolean годна(class_1799 к, class_2680 s) {
        return к.method_7909() instanceof class_1810 && !КиркаХозяйки.спрятана(к) && МешокБори.поСилам(к) && к.method_7951(s);
    }

    static String какаяНужна(class_2680 s) {
        if (new class_1799((class_1935)class_1802.field_8647).method_7951(s)) {
            return "деревянная кирка";
        }
        if (new class_1799((class_1935)class_1802.field_8387).method_7951(s)) {
            return "каменная кирка";
        }
        return new class_1799((class_1935)class_1802.field_8403).method_7951(s) ? "железная кирка" : "алмазная кирка";
    }

    static String какойУмеет() {
        if (MineProgress.взят("к5")) {
            return "незеритовая кирка";
        }
        if (MineProgress.взят("к4")) {
            return "алмазная кирка";
        }
        if (MineProgress.взят(ЖЕЛЕЗНАЯ)) {
            return "железная кирка";
        }
        return MineProgress.взят("к2") ? "каменная кирка" : "деревянная кирка";
    }

    static boolean былаБы(BoryaEntity who, class_2680 s) {
        return Кирка.умеет() && Кирка.поНавыку(s) && !Кирка.естьЧем(who, s);
    }

    static Решение вместоПоказа(class_3218 мир, BoryaEntity who, class_1657 ты, class_2338 б) {
        class_2680 s = мир.method_8320(б);
        if (!Кирка.поНавыку(s) || !Кирка.естьЧем(who, s) || Tiredness.устал(who) || ты == null || class_243.method_24953((class_2382)б).method_1022(ты.method_19538()) > 24.0) {
            return null;
        }
        return Кирка.решитьЖилу(мир, who, б);
    }

    static Решение решитьЖилу(class_3218 мир, BoryaEntity who, class_2338 б) {
        class_2338 к2;
        Boolean л;
        ПодЗемлёй.Руда какая = ПодЗемлёй.руда(мир.method_8320(б));
        if (какая == null) {
            return Решение.МОЛЧА;
        }
        Set<class_2338> жила = ПодЗемлёй.жила((class_1937)мир, б, какая);
        Boolean лава = null;
        Iterator<class_2338> iterator = жила.iterator();
        while (iterator.hasNext() && ((л = Кирка.лаваУ(мир, who, к2 = iterator.next())) == null || !(лава = Boolean.valueOf(л != false || лава != null && лава != false)).booleanValue())) {
        }
        if (лава != null) {
            return лава != false ? Решение.ЛАВА_У : Решение.ЛАВА_ЗА;
        }
        for (class_2338 к2 : жила) {
            if (!Кирка.водаУ(мир, к2)) continue;
            return Решение.МОЛЧА;
        }
        return Решение.ДОБУДЕТ;
    }

    static Boolean лаваУ(class_3218 мир, BoryaEntity who, class_2338 руда) {
        Boolean видна = null;
        class_243 глаза = who.method_33571();
        int лучей = 0;
        for (class_2338 к : Кирка.опасныеКлетки(мир, руда)) {
            if (!Кирка.лава(мир, к)) continue;
            if (видна == null) {
                видна = false;
            }
            if (видна.booleanValue() || лучей++ >= 24) continue;
            double верх = мир.method_8316(к).method_15763((class_1922)мир, к);
            видна = Кирка.виднаТочка(мир, who, глаза, new class_243((double)к.method_10263() + 0.5, (double)к.method_10264() + Math.max(0.05, верх - 0.05), (double)к.method_10260() + 0.5)) || Кирка.виднаТочка(мир, who, глаза, class_243.method_24953((class_2382)к));
        }
        return видна;
    }

    static List<class_2338> опасныеКлетки(class_3218 мир, class_2338 руда) {
        ArrayList<class_2338> клетки = new ArrayList<class_2338>();
        for (class_2350 d : class_2350.values()) {
            клетки.add(руда.method_10093(d));
        }
        клетки.add(руда.method_10087(2));
        return клетки;
    }

    static boolean лава(class_3218 мир, class_2338 к) {
        return мир.method_8316(к).method_15767(class_3486.field_15518);
    }

    static boolean лаваПод(class_3218 мир, class_2338 руда) {
        return Кирка.лава(мир, руда.method_10074()) || Кирка.лава(мир, руда.method_10087(2));
    }

    static boolean жилаНадЛавой(class_3218 мир, class_2338 б) {
        ПодЗемлёй.Руда какая = ПодЗемлёй.руда(мир.method_8320(б));
        if (какая == null) {
            return false;
        }
        for (class_2338 к : ПодЗемлёй.жила((class_1937)мир, б, какая)) {
            if (!Кирка.лаваПод(мир, к)) continue;
            return true;
        }
        return false;
    }

    private static boolean виднаТочка(class_3218 мир, BoryaEntity who, class_243 глаза, class_243 точка) {
        class_3965 луч = мир.method_17742(new class_3959(глаза, точка, class_3959.class_3960.field_17558, class_3959.class_242.field_1347, (class_1297)who));
        return луч.method_17783() != class_239.class_240.field_1333 && мир.method_8316(луч.method_17777()).method_15767(class_3486.field_15518);
    }

    static boolean водаУ(class_3218 мир, class_2338 руда) {
        for (class_2350 d : class_2350.values()) {
            if (!мир.method_8316(руда.method_10093(d)).method_15767(class_3486.field_15517)) continue;
            return true;
        }
        return false;
    }

    static boolean сыплетсяСверху(class_3218 мир, class_2338 руда) {
        return мир.method_8320(руда.method_10084()).method_26204() instanceof class_2346;
    }

    static boolean рудаЛи(class_3218 мир, class_2338 б, ПодЗемлёй.Руда какая) {
        return ПодЗемлёй.руда(мир.method_8320(б)) == какая;
    }

    static boolean открыт(class_3218 мир, class_2338 б) {
        for (class_2350 d : class_2350.values()) {
            class_2338 перед = б.method_10093(d);
            if (!мир.method_8320(перед).method_26220((class_1922)мир, перед).method_1110() || !мир.method_8316(перед).method_15769()) continue;
            return true;
        }
        return false;
    }

    static boolean можноПодСобой(class_3218 мир, class_2338 руда) {
        class_2338 под = руда.method_10074();
        return class_2248.method_9614((class_265)мир.method_8320(под).method_26220((class_1922)мир, под)) && мир.method_8316(под).method_15769() && !Кирка.лаваПод(мир, руда);
    }

    static boolean подТобой(class_1657 ты, class_2338 б) {
        if (ты == null) {
            return false;
        }
        class_238 тело = ты.method_5829();
        class_238 под = new class_238(тело.field_1323, тело.field_1322 - 0.6, тело.field_1321, тело.field_1320, тело.field_1322, тело.field_1324);
        return под.method_994(new class_238(б));
    }

    static boolean дотянется(class_3218 мир, BoryaEntity who, class_243 глаза, class_2338 б) {
        return Кирка.дотянется(мир, who, глаза, б, 4.5);
    }

    static boolean дотянется(class_3218 мир, BoryaEntity who, class_243 глаза, class_2338 б, double рука) {
        class_238 class_2383 = new class_238(б);
        if (class_2383.method_49271(глаза) > рука * рука) {
            return false;
        }
        for (class_2350 d : class_2350.values()) {
            class_2338 перед = б.method_10093(d);
            if (!мир.method_8320(перед).method_26220((class_1922)мир, перед).method_1110()) continue;
            class_243 нормаль = new class_243((double)d.method_10148(), (double)d.method_10164(), (double)d.method_10165());
            class_243 у = d.method_10166() == class_2350.class_2351.field_11052 ? new class_243(1.0, 0.0, 0.0) : new class_243(0.0, 1.0, 0.0);
            class_243 в = d.method_10166() == class_2350.class_2351.field_11051 ? new class_243(1.0, 0.0, 0.0) : new class_243(0.0, 0.0, 1.0);
            for (double а : ТОЧКИ_ГРАНИ) {
                for (double бб : ТОЧКИ_ГРАНИ) {
                    class_3965 луч;
                    class_243 точка = class_243.method_24953((class_2382)б).method_1019(нормаль.method_1021(0.45)).method_1019(у.method_1021(а)).method_1019(в.method_1021(бб));
                    if (глаза.method_1020(точка).method_1026(нормаль) <= 0.0 || (луч = мир.method_17742(new class_3959(глаза, точка, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)who))).method_17783() != class_239.class_240.field_1333 && !луч.method_17777().equals((Object)б)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    static class_2338 гдеСтоит(class_3218 мир, BoryaEntity who) {
        class_2338 я = who.method_24515();
        if (!who.method_24828() || Terrain.standable((class_1922)мир, я, who.method_17682())) {
            return я;
        }
        class_238 коробка = who.method_5829();
        class_2338 лучшая = null;
        double ближе = Double.MAX_VALUE;
        for (int x = class_3532.method_15357((double)(коробка.field_1323 + 0.001)); x <= class_3532.method_15357((double)(коробка.field_1320 - 0.001)); ++x) {
            for (int z = class_3532.method_15357((double)(коробка.field_1321 + 0.001)); z <= class_3532.method_15357((double)(коробка.field_1324 - 0.001)); ++z) {
                double даль;
                class_2338 клетка = new class_2338(x, я.method_10264(), z);
                if (!Terrain.standable((class_1922)мир, клетка, who.method_17682()) || !((даль = who.method_5649((double)x + 0.5, who.method_23318(), (double)z + 0.5)) < ближе)) continue;
                ближе = даль;
                лучшая = клетка;
            }
        }
        return лучшая != null ? лучшая : я;
    }

    static class_243 глазаВ(BoryaEntity who, class_2338 ноги) {
        return class_243.method_24955((class_2382)ноги).method_1031(0.0, (double)who.method_5751(), 0.0);
    }

    static class_2338 гдеВстать(class_3218 мир, BoryaEntity who, class_2338 б) {
        boolean[] уЛавы;
        Heat жар = Heat.of((class_1922)мир);
        class_2338 близко = Кирка.гдеВстать(мир, who, б, 2.5, жар, уЛавы = new boolean[1]);
        if (близко != null || уЛавы[0]) {
            return близко;
        }
        return Кирка.гдеВстать(мир, who, б, 4.2, жар, уЛавы);
    }

    static boolean местоУЛавы(class_3218 мир, BoryaEntity who, class_2338 б) {
        boolean[] уЛавы;
        Heat жар = Heat.of((class_1922)мир);
        if (Кирка.гдеВстать(мир, who, б, 2.5, жар, уЛавы = new boolean[1]) != null) {
            return false;
        }
        if (уЛавы[0]) {
            return true;
        }
        if (Кирка.гдеВстать(мир, who, б, 4.2, жар, уЛавы) != null) {
            return false;
        }
        if (уЛавы[0]) {
            return true;
        }
        boolean[] точкаУЛавы = new boolean[1];
        return Кирка.гдеСтроить(мир, who, б, who.кирка().плохиеМеста, жар, точкаУЛавы) == null && точкаУЛавы[0];
    }

    void уЛавы(class_3218 мир, class_2338 б) {
        if (this.местаУЛавы.size() > 256) {
            this.местаУЛавы.clear();
        }
        this.местаУЛавы.add(б.method_10062());
        this.недостать(мир, б);
    }

    static boolean близко(BoryaEntity who, class_2338 место, class_2338 б) {
        return new class_238(б).method_49271(Кирка.глазаВ(who, место)) <= 6.250001;
    }

    private static class_2338 гдеВстать(class_3218 мир, BoryaEntity who, class_2338 б, double дальше, Heat жар, boolean[] уЛавы) {
        boolean сыплется = Кирка.сыплетсяСверху(мир, б);
        Set<Long> плохие = who.кирка().плохиеМеста;
        class_2338 лучшая = null;
        double лучше = Double.MAX_VALUE;
        double рука = дальше * дальше;
        for (class_2338 к : class_2338.method_10097((class_2338)б.method_10069(-4, -6, -4), (class_2338)б.method_10069(4, 1, 4))) {
            boolean горячо;
            if (к.equals((Object)б) || к.method_10074().equals((Object)б) || плохие.contains(к.method_10063()) || Кирка.лава(мир, к.method_10074()) || Кирка.лава(мир, к.method_10087(2)) || сыплется && к.method_10263() == б.method_10263() && к.method_10260() == б.method_10260() && к.method_10264() < б.method_10264()) continue;
            class_243 глаза = Кирка.глазаВ(who, к);
            if (new class_238(б).method_49271(глаза) > рука) continue;
            double оценка = к.method_10262((class_2382)who.method_24515()) + 0.5 * class_243.method_24953((class_2382)б).method_1025(глаза);
            boolean bl = горячо = жар.body(к) < 3;
            if (!горячо ? оценка >= лучше : уЛавы[0]) continue;
            if (!Terrain.standable((class_1922)мир, к, who.method_17682()) || !Кирка.дотянется(мир, who, глаза, б)) continue;
            if (горячо) {
                уЛавы[0] = true;
                continue;
            }
            лучшая = к.method_10062();
            лучше = оценка;
        }
        return лучшая;
    }

    static class_2338 гдеСтроить(class_3218 мир, BoryaEntity who, class_2338 б) {
        return Кирка.гдеСтроить(мир, who, б, who.кирка().плохиеМеста);
    }

    private static class_2338 гдеСтроить(class_3218 мир, BoryaEntity who, class_2338 б, Set<Long> плохие) {
        return Кирка.гдеСтроить(мир, who, б, плохие, Heat.of((class_1922)мир), new boolean[1]);
    }

    private static class_2338 гдеСтроить(class_3218 мир, BoryaEntity who, class_2338 б, Set<Long> плохие, Heat жар, boolean[] уЛавы) {
        if (!who.естьЧемСтроить()) {
            return null;
        }
        boolean сыплется = Кирка.сыплетсяСверху(мир, б);
        int рост = class_3532.method_15386((float)who.method_17682());
        double рука = 13.690000000000001;
        ArrayList<class_2338> годные = new ArrayList<class_2338>();
        ArrayList<class_2338> горячие = new ArrayList<class_2338>();
        for (class_2338 к2 : class_2338.method_10097((class_2338)б.method_10069(-4, -6, -4), (class_2338)б.method_10069(4, 2, 4))) {
            if (к2.equals((Object)б) || к2.method_10074().equals((Object)б) || плохие.contains(к2.method_10063()) || к2.method_10263() == б.method_10263() && к2.method_10260() == б.method_10260() && к2.method_10264() > б.method_10264() || сыплется && к2.method_10263() == б.method_10263() && к2.method_10260() == б.method_10260() && к2.method_10264() < б.method_10264()) continue;
            if (new class_238(б).method_49271(Кирка.глазаВ(who, к2)) > рука || Кирка.лава(мир, к2.method_10074()) || Кирка.лава(мир, к2.method_10087(2))) continue;
            boolean пусто = true;
            for (int y = 0; y < рост && пусто; ++y) {
                class_2338 клетка = к2.method_10086(y);
                пусто = мир.method_8320(клетка).method_26220((class_1922)мир, клетка).method_1110() && мир.method_8316(клетка).method_15769();
            }
            if (!пусто || Terrain.standable((class_1922)мир, к2, who.method_17682())) continue;
            (жар.body(к2) < 3 ? горячие : годные).add(к2.method_10062());
        }
        class_2338 я = who.method_24515();
        годные.sort(Comparator.comparingDouble(к -> к.method_10262((class_2382)я) + 0.5 * class_243.method_24953((class_2382)б).method_1025(Кирка.глазаВ(who, к))));
        for (class_2338 к3 : годные) {
            if (!Кирка.дотянется(мир, who, Кирка.глазаВ(who, к3), б, 3.7)) continue;
            return к3;
        }
        for (class_2338 к4 : горячие) {
            if (!Кирка.дотянется(мир, who, Кирка.глазаВ(who, к4), б, 3.7)) continue;
            уЛавы[0] = true;
            break;
        }
        return null;
    }

    class_2338 найти(class_3218 мир, BoryaEntity who) {
        if (who.field_6012 - this.искалВ < 20 && who.field_6012 >= this.искалВ) {
            return this.нашёл;
        }
        this.искалВ = who.field_6012;
        this.нашёл = this.искать(мир, who);
        return this.нашёл;
    }

    private class_2338 искать(class_3218 мир, BoryaEntity who) {
        String итог;
        boolean сам = this.сам();
        if (!Кирка.умеет() || Tiredness.устал(who) || !сам && !Теснота.подЗемлёй((class_1937)мир, who.method_24515()) || who.method_6032() <= who.method_6063() / 2.0f) {
            return null;
        }
        class_1657 ты = Кирка.ты(мир, who, 40.0);
        if (ты == null && !сам) {
            return null;
        }
        long сейчас = мир.method_8510();
        this.неТрогать.values().removeIf(до -> до <= сейчас);
        this.снятьЗапретыПоМесту();
        this.тыСломал.removeIf(т -> сейчас - т.когда() > 100L);
        class_243 глаза = who.method_33571();
        class_2338 центр = class_2338.method_49638((class_2374)глаза);
        int r = 16;
        ArrayList<class_2338> годные = new ArrayList<class_2338>();
        class_2338.class_2339 к = new class_2338.class_2339();
        for (int dx = -r; dx <= r; ++dx) {
            for (int dy = -r; dy <= r; ++dy) {
                for (int dz = -r; dz <= r; ++dz) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    к.method_10103(центр.method_10263() + dx, центр.method_10264() + dy, центр.method_10260() + dz);
                    class_2680 s = мир.method_8320((class_2338)к);
                    if (!Кирка.поНавыку(s) || this.неТрогать.containsKey(к) || (сам ? к.method_10262((class_2382)this.самОт) > 256.0 : class_243.method_24953((class_2382)к).method_1022(ты.method_19538()) > 24.0)) continue;
                    годные.add(к.method_10062());
                }
            }
        }
        годные.sort(Comparator.comparingDouble(б -> class_243.method_24953((class_2382)б).method_1025(глаза)));
        HashSet<class_2338> мимо = new HashSet<class_2338>();
        int неВижу = 0;
        int неБерёт = 0;
        int лаваВода = 0;
        for (class_2338 б2 : годные) {
            if (мимо.contains(б2)) {
                ++лаваВода;
                continue;
            }
            class_2680 s = мир.method_8320(б2);
            if (!Кирка.естьЧем(who, s)) {
                ++неБерёт;
                continue;
            }
            if (!ПодЗемлёй.видит((class_1937)мир, who, б2)) {
                ++неВижу;
                continue;
            }
            if (who.подЗемлёй().тыЛомалЖилу(б2) || Кирка.подТобой(ты, б2) || Placed.of(мир).есть(б2) || this.тыВскрылНедавно(б2)) continue;
            Решение р = Кирка.решитьЖилу(мир, who, б2);
            if (р != Решение.ДОБУДЕТ) {
                мимо.addAll(ПодЗемлёй.жила((class_1937)мир, б2, ПодЗемлёй.руда(s)));
                ++лаваВода;
                if (сам || р != Решение.ЛАВА_У && р != Решение.ЛАВА_ЗА || !who.подЗемлёй().лаваПоказ(мир, who, б2, р)) continue;
                return null;
            }
            return б2;
        }
        if (сам && !годные.isEmpty() && !(итог = годные.size() + " бл, не вижу " + неВижу + ", у лавы или воды " + лаваВода + ", кирка не берёт " + неБерёт).equals(this.самЛог) && who.field_6012 - this.самЛогВ >= 200) {
            this.самЛог = итог;
            this.самЛогВ = who.field_6012;
            McFriend.LOGGER.info("Боря: добыча — руда не дальше {} бл от моего хода: {}; не беру; я в {}, смотрю от {}", new Object[]{16, итог, who.method_24515().method_23854(), this.самОт.method_23854()});
        }
        return null;
    }

    private boolean тыВскрылНедавно(class_2338 б) {
        for (ТыСломал т : this.тыСломал) {
            if (!(т.где().method_10262((class_2382)б) <= 3.0)) continue;
            return true;
        }
        return false;
    }

    void тыСломалБлок(class_3218 мир, class_2338 где) {
        this.тыСломал.add(new ТыСломал(где.method_10062(), мир.method_8510()));
        while (this.тыСломал.size() > 32) {
            this.тыСломал.remove(0);
        }
    }

    boolean начать(class_3218 мир, BoryaEntity who, class_2338 начало) {
        class_2680 s = мир.method_8320(начало);
        ПодЗемлёй.Руда какая = ПодЗемлёй.руда(s);
        if (какая == null) {
            return false;
        }
        this.жила = new Жила(ПодЗемлёй.жила((class_1937)мир, начало, какая), какая, s);
        this.мои.addAll(this.жила.блоки);
        this.плохиеМеста.clear();
        this.отложены.clear();
        this.нашёл = null;
        this.искалВ = -1073741824;
        McFriend.LOGGER.info("Боря: добыча — беру жилу: {} в {}, блоков {}, ты в {} бл", new Object[]{какая.метка, начало.method_23854(), this.жила.блоки.size(), String.format(Locale.ROOT, "%.0f", Math.sqrt(начало.method_19770((class_2374)who.method_19538())))});
        return true;
    }

    class_2338 следующий(class_3218 мир, BoryaEntity who, class_2338 прошлая) {
        if (this.жила == null) {
            return null;
        }
        class_1657 ты = Кирка.ты(мир, who, 64.0);
        class_243 глаза = who.method_33571();
        class_2338 лучшая = null;
        double ближе = Double.MAX_VALUE;
        for (class_2338 б : this.жила.блоки) {
            double д = class_243.method_24953((class_2382)б).method_1025(глаза);
            if (д >= ближе || !Кирка.рудаЛи(мир, б, this.жила.какая) || !Кирка.открыт(мир, б) || this.неТрогать.containsKey(б) || Кирка.подТобой(ты, б) || Placed.of(мир).есть(б) || Кирка.лаваУ(мир, who, б) != null || Кирка.водаУ(мир, б) || this.отложен(б)) continue;
            лучшая = б;
            ближе = д;
        }
        return лучшая;
    }

    int осталось(class_3218 мир) {
        if (this.жила == null) {
            return 0;
        }
        int n = 0;
        for (class_2338 б : this.жила.блоки) {
            if (!Кирка.рудаЛи(мир, б, this.жила.какая)) continue;
            ++n;
        }
        return n;
    }

    boolean докопать(class_3218 мир, BoryaEntity who) {
        return this.жила != null && (this.сам() || Кирка.ты(мир, who, 24.0) != null) && who.method_6032() > who.method_6063() / 2.0f && !Tiredness.устал(who) && Кирка.естьЧем(who, this.жила.образец) && this.осталось(мир) > 0 && this.жила.безТебя <= 600;
    }

    void бросить(class_3218 мир, String почему) {
        if (this.жила == null) {
            return;
        }
        long до = мир.method_8510() + (this.сам() ? 24000L : 3600L);
        for (class_2338 б : this.жила.блоки) {
            this.неТрогать.put(б, до);
        }
        McFriend.LOGGER.info("Боря: добыча — бросаю жилу ({}): {}, добыл {}, копал {} с", new Object[]{почему, this.жила.какая.метка, this.жила.добыто, this.жила.тиков / 20});
        this.отложены.clear();
        this.жила = null;
    }

    void докопал(class_3218 мир) {
        if (this.жила != null) {
            for (class_2338 б : this.отложены.keySet()) {
                if (!Кирка.рудаЛи(мир, б, this.жила.какая)) continue;
                this.недостать(мир, б);
            }
        }
        this.отложены.clear();
        this.жила = null;
    }

    void недостать(class_3218 мир, class_2338 б) {
        this.неТрогать.put(б.method_10062(), мир.method_8510() + (this.сам() ? 24000L : 1200L));
        if (this.сам()) {
            int[] было = this.запретОт.get(б);
            this.запретОт.put(б.method_10062(), new int[]{this.самОт.method_10263(), this.самОт.method_10264(), this.самОт.method_10260(), было == null ? 0 : было[3] + 1});
        }
    }

    private void снятьЗапретыПоМесту() {
        if (!this.сам() || this.запретОт.isEmpty()) {
            return;
        }
        for (Map.Entry<class_2338, int[]> е : this.запретОт.entrySet()) {
            int[] о = е.getValue();
            if (о[3] >= 2) continue;
            class_2338 class_23382 = new class_2338(о[0], о[1], о[2]);
            if (!(this.самОт.method_10262((class_2382)class_23382) >= 9.0)) continue;
            this.неТрогать.remove(е.getKey());
            о[3] = о[3] + 1;
            о[0] = -536870912;
        }
    }

    void отложить(class_2338 б) {
        if (this.жила != null) {
            this.отложены.put(б.method_10062(), this.жила.добыто);
        }
    }

    private boolean отложен(class_2338 б) {
        Integer было = this.отложены.get(б);
        return было != null && this.жила != null && было >= this.жила.добыто;
    }

    static class_2338 помеха(class_3218 мир, BoryaEntity who, class_2338 б) {
        class_243 глаза = who.method_33571();
        class_238 class_2383 = new class_238(б);
        if (class_2383.method_49271(глаза) > 20.25) {
            return null;
        }
        double[] сдвиги = ТОЧКИ_ГРАНИ;
        class_2338 лучшая = null;
        double ближе = Double.MAX_VALUE;
        for (class_2350 d : class_2350.values()) {
            class_2338 перед = б.method_10093(d);
            if (!мир.method_8320(перед).method_26220((class_1922)мир, перед).method_1110()) continue;
            class_243 нормаль = new class_243((double)d.method_10148(), (double)d.method_10164(), (double)d.method_10165());
            class_243 у = d.method_10166() == class_2350.class_2351.field_11052 ? new class_243(1.0, 0.0, 0.0) : new class_243(0.0, 1.0, 0.0);
            class_243 в = d.method_10166() == class_2350.class_2351.field_11051 ? new class_243(1.0, 0.0, 0.0) : new class_243(0.0, 0.0, 1.0);
            for (double а : сдвиги) {
                for (double бб : сдвиги) {
                    class_2338 к;
                    double даль;
                    class_3965 луч;
                    class_243 точка = class_243.method_24953((class_2382)б).method_1019(нормаль.method_1021(0.45)).method_1019(у.method_1021(а)).method_1019(в.method_1021(бб));
                    if (глаза.method_1020(точка).method_1026(нормаль) <= 0.0 || (луч = мир.method_17742(new class_3959(глаза, точка, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)who))).method_17783() == class_239.class_240.field_1333 || луч.method_17777().equals((Object)б) || !((даль = (к = луч.method_17777()).method_10262((class_2382)б)) < ближе) || !Кирка.годнаПомеха(мир, who, к, глаза)) continue;
                    ближе = даль;
                    лучшая = к.method_10062();
                }
            }
        }
        return лучшая;
    }

    static class_2338 заслон(class_3218 мир, BoryaEntity who, class_2338 б) {
        class_243 глаза = who.method_33571();
        class_238 class_2383 = new class_238(б);
        if (class_2383.method_49271(глаза) > 20.25) {
            return null;
        }
        class_1657 ты = Кирка.ты(мир, who, 64.0);
        class_2338 лучший = null;
        double ближе = Double.MAX_VALUE;
        for (class_2350 d : class_2350.values()) {
            double даль;
            class_3965 луч;
            class_2338 к;
            class_2680 s;
            class_243 нормаль = new class_243((double)d.method_10148(), (double)d.method_10164(), (double)d.method_10165());
            if (глаза.method_1020(class_243.method_24953((class_2382)б).method_1019(нормаль.method_1021(0.5))).method_1026(нормаль) <= 0.0 || (s = мир.method_8320(к = б.method_10093(d))).method_26220((class_1922)мир, к).method_1110() || ПодЗемлёй.руда(s) != null || Кирка.подТобой(ты, к) || !Кирка.годнаПомеха(мир, who, к, глаза) || (луч = мир.method_17742(new class_3959(глаза, class_243.method_24953((class_2382)к), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)who))).method_17783() == class_239.class_240.field_1333 || !луч.method_17777().equals((Object)к) || !((даль = class_243.method_24953((class_2382)к).method_1025(глаза)) < ближе)) continue;
            ближе = даль;
            лучший = к.method_10062();
        }
        return лучший;
    }

    private static boolean годнаПомеха(class_3218 мир, BoryaEntity who, class_2338 к, class_243 глаза) {
        class_2680 s = мир.method_8320(к);
        if (!Terrain.natural(s) || s.method_26214((class_1922)мир, к) < 0.0f || new class_238(к).method_49271(глаза) > 20.25 || who.свояШахта().пол(к) || к.equals((Object)who.method_24515().method_10074()) || Placed.of(мир).есть(к) || мир.method_8320(к.method_10084()).method_26204() instanceof class_2346) {
            return false;
        }
        for (class_2350 d : class_2350.values()) {
            if (мир.method_8316(к.method_10093(d)).method_15769()) continue;
            return false;
        }
        return true;
    }

    static class_2338 гдеВстатьБезЛуча(class_3218 мир, BoryaEntity who, class_2338 б) {
        Heat жар = Heat.of((class_1922)мир);
        class_2338 лучшая = null;
        double лучше = Double.MAX_VALUE;
        double рука = 16.0;
        for (class_2338 к : class_2338.method_10097((class_2338)б.method_10069(-4, -5, -4), (class_2338)б.method_10069(4, 1, 4))) {
            double оценка;
            if (к.equals((Object)б) || к.method_10074().equals((Object)б) || Кирка.лава(мир, к.method_10074()) || Кирка.лава(мир, к.method_10087(2)) || жар.body(к) < 3 || new class_238(б).method_49271(Кирка.глазаВ(who, к)) > рука || !((оценка = к.method_10262((class_2382)who.method_24515()) + 0.5 * class_243.method_24953((class_2382)б).method_1025(Кирка.глазаВ(who, к))) < лучше) || !Terrain.standable((class_1922)мир, к, who.method_17682())) continue;
            лучшая = к.method_10062();
            лучше = оценка;
        }
        return лучшая;
    }

    static String почемуОстался(class_3218 мир, BoryaEntity who, class_2338 б) {
        String почему = Кирка.почемуОсталсяБлок(мир, who, б);
        return who.свояШахта().пол(б) ? "в полу его хода; " + почему : почему;
    }

    private static String почемуОсталсяБлок(class_3218 мир, BoryaEntity who, class_2338 б) {
        if (Кирка.лаваУ(мир, who, б) != null || Кирка.водаУ(мир, б)) {
            return "у лавы или воды (не берёт по правилу)";
        }
        if (who.кирка().местаУЛавы.contains(б)) {
            return "у лавы или воды (не берёт по правилу): встать можно только ближе трёх клеток к лаве";
        }
        class_2338 поПравилу = null;
        double ближе = Double.MAX_VALUE;
        for (class_2338 к : class_2338.method_10097((class_2338)б.method_10069(-4, -6, -4), (class_2338)б.method_10069(4, 2, 4))) {
            class_243 глаза;
            double даль;
            if (к.equals((Object)б) || к.method_10074().equals((Object)б) || !Terrain.standable((class_1922)мир, к, who.method_17682()) || !((даль = new class_238(б).method_49271(глаза = Кирка.глазаВ(who, к))) < ближе) || !(даль <= 20.25) || !Кирка.дотянется(мир, who, глаза, б)) continue;
            ближе = даль;
            поПравилу = к.method_10062();
        }
        if (поПравилу != null) {
            return String.format(Locale.ROOT, "место есть в %s, оттуда достаёт (%.1f бл): не дошёл или место записано плохим", поПравилу.method_23854(), Math.sqrt(ближе));
        }
        if (!who.естьЧемСтроить()) {
            return "готового места нет, а строить нечем";
        }
        class_2338 точка = Кирка.гдеСтроить(мир, who, б, Set.of());
        if (точка != null) {
            return "точка для стройки есть в " + точка.method_23854() + (who.кирка().плохиеМеста.contains(точка.method_10063()) ? ": записана плохой (ходок к ней не дошёл или оттуда не достал)" : ": к ней не шёл или не дошёл");
        }
        return "ни готового места, ни точки для стройки (грань в тесной щели или под точкой лава)";
    }

    static int[] осталосьОткрыто(class_3218 мир, BoryaEntity who, Жила жила) {
        int[] счёт = new int[3];
        for (class_2338 б : жила.блоки) {
            if (!Кирка.рудаЛи(мир, б, жила.какая)) continue;
            счёт[0] = счёт[0] + 1;
            if (!Кирка.открыт(мир, б)) continue;
            счёт[1] = счёт[1] + 1;
            if (Кирка.лаваУ(мир, who, б) == null && !Кирка.водаУ(мир, б) && !who.кирка().местаУЛавы.contains(б)) continue;
            счёт[2] = счёт[2] + 1;
        }
        return счёт;
    }

    void плохоеМесто(class_2338 к) {
        this.плохиеМеста.add(к.method_10063());
    }

    static Map<class_1792, Integer> рудноеУНего(BoryaEntity who) {
        HashMap<class_1792, Integer> есть = new HashMap<class_1792, Integer>();
        if (ПодЗемлёй.рудное(who.method_6047())) {
            есть.merge(who.method_6047().method_7909(), who.method_6047().method_7947(), Integer::sum);
        }
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            class_1799 s = who.bag().method_5438(i);
            if (!ПодЗемлёй.рудное(s)) continue;
            есть.merge(s.method_7909(), s.method_7947(), Integer::sum);
        }
        return есть;
    }

    static boolean показная(class_1799 s) {
        return Добывает.показывает(s);
    }

    static void убратьПоказ(BoryaEntity who) {
        who.показывать(false);
        Получил.убратьИзРуки(who);
        Кирка к = who.кирка();
        if (к.показано != null && who.method_6079().method_31574(к.показано)) {
            who.method_5673(class_1304.field_6171, class_1799.field_8037);
            who.method_5946(class_1304.field_6171, 0.085f);
        }
        к.показано = null;
    }

    class_1657 рудуТебе(BoryaEntity who) {
        class_1657 ты = this.рудуТебеКому == null ? null : who.method_37908().method_18470(this.рудуТебеКому);
        return ты != null && ты.method_5805() && !ты.method_7325() && (double)who.method_5739((class_1297)ты) <= 64.0 ? ты : null;
    }

    static boolean естьХозяйкина(BoryaEntity who) {
        if (КиркаХозяйки.она(who.method_6047())) {
            return true;
        }
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            if (!КиркаХозяйки.она(who.bag().method_5438(i))) continue;
            return true;
        }
        return false;
    }

    public void сломалась(BoryaEntity who, class_1792 что) {
        class_1937 class_19372;
        if (!(что instanceof class_1810) || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        boolean хозяйкина = this.былаХозяйкина && !Кирка.естьХозяйкина(who);
        this.былаХозяйкина = Кирка.естьХозяйкина(who);
        this.сломаласьВ = мир.method_8510();
        if (хозяйкина) {
            this.грустьДо = мир.method_8510() + 60L;
        }
        Remark.сказать(who, хозяйкина ? Lines.ШАХТА_КИРКА_ХОЗЯЙКИ_ВСЁ : Lines.ШАХТА_КИРКА_ВСЁ, null);
        McFriend.LOGGER.info("Боря: кирка сломалась — {}", (Object)(хозяйкина ? "кирка хозяйки" : что));
    }

    private void проситьКирку(class_3218 мир, BoryaEntity who) {
        this.былаХозяйкина = Кирка.естьХозяйкина(who);
        if (!who.шахта().заперта()) {
            this.просилЗаСпуск = false;
        }
        if (this.сломаласьВ < 0L) {
            return;
        }
        if (who.естьКирка()) {
            this.сломаласьВ = -1L;
            return;
        }
        if (!Кирка.умеет() || !who.шахта().заперта() || this.просилЗаСпуск || мир.method_8510() - this.сломаласьВ < 1200L || !ПодЗемлёй.свободен(who) || who.bubble().говорит() || Кирка.ты(мир, who, 24.0) == null) {
            return;
        }
        if (Remark.сказать(who, Lines.ШАХТА_ДАЙ_КИРКУ, null, Set.of(), Set.of(), Map.of("кирка", Кирка.какойУмеет()))) {
            this.просилЗаСпуск = true;
            McFriend.LOGGER.info("Боря: кирка сломалась минуту назад, новой нет — прошу у тебя ({})", (Object)Кирка.какойУмеет());
        }
    }

    public class_2338 тыПоставилКровать(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return null;
        }
        class_3218 мир = (class_3218)class_19372;
        for (class_2338 p : Placed.of(мир).свежие(who.method_24515(), 8, мир.method_8510() - 2400L)) {
            class_2680 s = мир.method_8320(p);
            if (!(s.method_26204() instanceof class_2244)) continue;
            return ПослеСна.изголовье(p, s);
        }
        return null;
    }

    public void проснулсяВШахте(BoryaEntity who, class_3218 мир, class_2338 кровать) {
        class_1657 ты = Кирка.ты(мир, who, 512.0);
        this.кроватьПослеСна = кровать == null ? null : кровать.method_10062();
        this.тыБылТут = ты != null && (double)who.method_5739((class_1297)ты) <= 8.0;
        this.проснулсяВ = мир.method_8510();
        McFriend.LOGGER.info("Боря: сон в шахте — выспался до 7, ты {}", (Object)(ты == null ? "далеко" : String.format(Locale.ROOT, "в %.0f бл", Float.valueOf(who.method_5739((class_1297)ты)))));
    }

    private void нетВторой(class_3218 мир, BoryaEntity who) {
        if (!who.шахта().заперта() || who.method_6113() || !Sleep.тыЛёг(мир, who)) {
            this.сказалНетВторой = false;
            return;
        }
        if (this.сказалНетВторой || Sleep.кудаЛечь(мир, who) != null || who.bubble().говорит()) {
            return;
        }
        this.сказалНетВторой = Remark.сказать(who, Lines.СОН_НЕТ_ВТОРОЙ, null);
        if (this.сказалНетВторой) {
            McFriend.LOGGER.info("Боря: сон в шахте — ты лёг, а второй кровати рядом нет");
        }
    }

    public void save(class_2487 tag) {
        class_2499 список = new class_2499();
        for (Map.Entry<class_1792, Integer> е : this.своя.entrySet()) {
            class_2487 т = new class_2487();
            т.method_10582("id", class_7923.field_41178.method_10221((Object)е.getKey()).toString());
            т.method_10569("n", е.getValue().intValue());
            список.add((Object)т);
        }
        tag.method_10566("КиркаСвояРуда", (class_2520)список);
        class_2499 показал = new class_2499();
        for (Показанная п : this.показал) {
            class_2487 т = new class_2487();
            т.method_10544("где", п.где().method_10063());
            т.method_10582("руда", п.какая().name());
            т.method_10544("когда", п.когда());
            показал.add((Object)т);
        }
        tag.method_10566("КиркаПоказал", (class_2520)показал);
        tag.method_10556("КиркаОкноЖдёт", this.окноЖдёт);
        tag.method_10556("КиркаТрещала", this.трещалаСказал);
        tag.method_10544("КиркаСломалась", this.сломаласьВ);
        tag.method_10556("КиркаПросил", this.просилЗаСпуск);
        if (this.кроватьПослеСна != null) {
            tag.method_10544("КиркаКроватьСна", this.кроватьПослеСна.method_10063());
        }
        tag.method_10556("КиркаТыБылТут", this.тыБылТут);
        tag.method_10544("КиркаПроснулся", this.проснулсяВ);
        tag.method_10556("КиркаНесётКровать", this.несётКровать);
    }

    public void load(class_2487 tag) {
        class_2487 к;
        this.своя.clear();
        for (class_2520 т : tag.method_10554("КиркаСвояРуда", 10)) {
            к = (class_2487)т;
            class_2960 id = class_2960.method_12829((String)к.method_10558("id"));
            if (id == null || !class_7923.field_41178.method_10250(id) || к.method_10550("n") <= 0) continue;
            this.своя.merge((class_1792)class_7923.field_41178.method_10223(id), к.method_10550("n"), Integer::sum);
        }
        this.показал.clear();
        for (class_2520 т : tag.method_10554("КиркаПоказал", 10)) {
            к = (class_2487)т;
            try {
                this.показал.add(new Показанная(class_2338.method_10092((long)к.method_10537("где")), ПодЗемлёй.Руда.valueOf(к.method_10558("руда")), к.method_10537("когда")));
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
        this.окноЖдёт = tag.method_10577("КиркаОкноЖдёт");
        this.трещалаСказал = tag.method_10577("КиркаТрещала");
        this.сломаласьВ = tag.method_10545("КиркаСломалась") ? tag.method_10537("КиркаСломалась") : -1L;
        this.просилЗаСпуск = tag.method_10577("КиркаПросил");
        this.кроватьПослеСна = tag.method_10545("КиркаКроватьСна") ? class_2338.method_10092((long)tag.method_10537("КиркаКроватьСна")) : null;
        this.тыБылТут = tag.method_10577("КиркаТыБылТут");
        this.проснулсяВ = tag.method_10545("КиркаПроснулся") ? tag.method_10537("КиркаПроснулся") : -1L;
        this.несётКровать = tag.method_10577("КиркаНесётКровать");
    }

    static {
        СТЕНД = System.getProperty("fabric-api.gametest") != null;
        ТОЧКИ_ГРАНИ = new double[]{0.0, -0.35, 0.35};
    }

    private record Показанная(class_2338 где, ПодЗемлёй.Руда какая, long когда) {
    }

    public static enum Решение {
        ДОБУДЕТ,
        ЛАВА_ЗА,
        ЛАВА_У,
        МОЛЧА;

    }

    private record ТыСломал(class_2338 где, long когда) {
    }

    static final class Жила {
        final Set<class_2338> блоки;
        final ПодЗемлёй.Руда какая;
        final class_2680 образец;
        int тиков;
        int безТебя;
        int добыто;

        Жила(Set<class_2338> блоки, ПодЗемлёй.Руда какая, class_2680 образец) {
            this.блоки = блоки;
            this.какая = какая;
            this.образец = образец;
        }

        class_2680 руда() {
            return this.образец;
        }
    }
}

