/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Follow;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.ЗапасБлоков;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.ПодбираетРуду;
import net.donila.friend.task.Разглядывает;
import net.donila.friend.task.Теснота;
import net.donila.friend.task.Уверенность;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1301;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_1972;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_3610;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_6880;
import net.minecraft.class_7923;

public final class ПодЗемлёй {
    public static volatile boolean намёкСейчас;
    static final double ДАЛЬ = 16.0;
    static final double ТЫ_ДАЛЬШЕ = 16.0;
    static final long ВИД_РАЗ_В = 2400L;
    static final long УГОЛЬ_РАЗ_В = 3600L;
    static final long МНОГО_РАЗ_В = 2400L;
    static final double ЖИЛА = 3.0;
    static final int ПОЛНО = 3;
    static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
    static final int ТЕМНО = 3;
    private final Map<Руда, Long> назвалВ = new EnumMap<Руда, Long>(Руда.class);
    private final Set<Руда> называл = EnumSet.noneOf(Руда.class);
    private final Set<class_2338> названные = new HashSet<class_2338>();
    private final Set<class_2338> тыЛомал = new HashSet<class_2338>();
    static final int ЖИЛА_ДАЛЬ = 8;
    static final int ЖИЛА_БЛОКОВ = 64;
    static final long ЛАВА_РАЗ_В = 1200L;
    private long лаваВ = -1200L;
    private long многоВ = -2400L;
    private Показ ждёт;
    public static volatile boolean последняяЛаваПод;
    static final double ОБРОНИЛ = 10.0;
    static final long ПОМНИТ_ВЫКОПАЛ = 6000L;
    static final long НАВЕРХУ = 40L;
    private final List<Выкопал> выкопал = new ArrayList<Выкопал>();
    private class_1542 обронил;
    private final Set<UUID> недостал = new HashSet<UUID>();
    private final Map<class_1792, Integer> твоя = new LinkedHashMap<class_1792, Integer>();
    private long тыНаверхуС = -1L;
    static final double ОТДАТЬ_ИЩЕТ = 64.0;
    private final Map<UUID, Long> слушал = new HashMap<UUID, Long>();
    static final long СЛУШАТЬ_РАЗ_В = 400L;
    private long слушалВ = -400L;
    static final double ЗА_СТЕНОЙ = 8.0;
    static final int МНОГО_ЗЛЫХ = 3;
    private class_1308 слышен;
    static final double НАЗВАТЬ = 0.6666666666666666;
    static final long ТЕМНОТА_РАЗ_В = 1800L;
    static final double ТЕМНОТА_БЛИЖЕ = 16.0;
    static final long ТЕМНОТА_ПОМНИТ = 6000L;
    private final Map<String, Long> темнотаВид = new HashMap<String, Long>();
    private final Map<UUID, Long> темнотаПро = new HashMap<UUID, Long>();
    private class_243 тыГде;
    private class_243 тыШёл = class_243.field_1353;
    static final double ИДЁШЬ = 0.4;
    static final double ЗВЕРЬ_ДАЛЬ = 12.0;
    static final long СПОКОЙНО = 100L;
    private Встреча встреча;
    private final Map<class_2960, String> вспомнить = new LinkedHashMap<class_2960, String>();
    private long злойЖдёмВ = -4611686018427387904L;
    static final long ПРИМЕТА_РАЗ_В = 2400L;
    static final long ГРАВИЙ_РАЗ_В = 1200L;
    static final int КАПЛИ_ДАЛЬ = 8;
    static final int ЛАВА_СЛЫШНО = 8;
    private final Map<String, Long> приметаВ = new HashMap<String, Long>();
    private final Set<class_2338> капалоГде = new HashSet<class_2338>();
    static final double НАВЕРХУ_С = 3.0;
    static final double ВНИЗУ_ДО = -2.0;
    static final double ПОД_НОГАМИ = 4.0;

    public static Руда руда(class_2680 state) {
        if (state.method_26164(class_3481.field_29193)) {
            return Руда.УГОЛЬ;
        }
        if (state.method_26164(class_3481.field_28988)) {
            return Руда.ЖЕЛЕЗО;
        }
        if (state.method_26164(class_3481.field_28990)) {
            return Руда.КРАСНАЯ;
        }
        if (state.method_26164(class_3481.field_28991)) {
            return Руда.ЛАЗУРИТ;
        }
        if (state.method_26164(class_3481.field_23062)) {
            return Руда.ЗОЛОТО;
        }
        if (state.method_26164(class_3481.field_29194)) {
            return Руда.ИЗУМРУД;
        }
        if (state.method_26164(class_3481.field_28989)) {
            return Руда.АЛМАЗ;
        }
        return null;
    }

    public Показ ждёт() {
        return this.ждёт;
    }

    public Показ взять() {
        Показ п = this.ждёт;
        this.ждёт = null;
        return п;
    }

    public boolean показГоден(BoryaEntity who, double отМеста) {
        Показ п = this.ждёт;
        if (п == null) {
            return false;
        }
        boolean много = п.нужно().contains("много");
        if (!много && ПодЗемлёй.руда(who.method_37908().method_8320(п.где())) == null) {
            McFriend.LOGGER.info("Боря: под землёй — руды {} уже нет, молчу про неё", (Object)п.где().method_23854());
            this.ждёт = null;
            return false;
        }
        if (п.откуда() != null && who.method_19538().method_1022(п.откуда()) > отМеста) {
            McFriend.LOGGER.info("Боря: под землёй — ушёл от места, где заметил руду {}, дальше {} бл, молчу про неё", (Object)п.где().method_23854(), (Object)((int)отМеста));
            this.ждёт = null;
            return false;
        }
        return true;
    }

    public Показ взятьСейчас(BoryaEntity who) {
        Показ п = this.взять();
        if (п == null || п.нужно().contains("много")) {
            return п;
        }
        class_1937 мир = who.method_37908();
        class_2338 блок = ПодЗемлёй.ближнийВЖиле(мир, who, п.где());
        HashMap<String, String> слова = new HashMap<String, String>(п.слова());
        if (слова.containsKey("где")) {
            слова.put("где", ПодЗемлёй.где(who, блок));
        }
        return new Показ(блок, class_243.method_24953((class_2382)блок), п.вид(), п.нужно(), Map.copyOf(слова), п.когда(), п.взгляд(), п.голос(), п.откуда());
    }

    static class_2338 ближнийВЖиле(class_1937 мир, BoryaEntity who, class_2338 где) {
        Руда какая = ПодЗемлёй.руда(мир.method_8320(где));
        if (какая == null) {
            return где;
        }
        class_243 глаза = who.method_33571();
        class_2338 лучшая = где;
        double ближе = class_243.method_24953((class_2382)где).method_1025(глаза);
        int r = (int)Math.ceil(3.0);
        class_2338.class_2339 к = new class_2338.class_2339();
        for (int dx = -r; dx <= r; ++dx) {
            for (int dy = -r; dy <= r; ++dy) {
                for (int dz = -r; dz <= r; ++dz) {
                    double д;
                    к.method_10103(где.method_10263() + dx, где.method_10264() + dy, где.method_10260() + dz);
                    if (к.method_10262((class_2382)где) > 9.0 || ПодЗемлёй.руда(мир.method_8320((class_2338)к)) != какая || !((д = class_243.method_24953((class_2382)к).method_1025(глаза)) < ближе) || !ПодЗемлёй.видит(мир, who, (class_2338)к)) continue;
                    ближе = д;
                    лучшая = к.method_10062();
                }
            }
        }
        return лучшая;
    }

    public static void подключить() {
        AttackBlockCallback.EVENT.register((ты, мир, рука, где, сторона) -> {
            if (мир instanceof class_3218) {
                class_3218 сервер = (class_3218)мир;
                if (!ты.method_7325()) {
                    Руда какая;
                    if (мир.method_8320(где.method_10084()).method_27852(class_2246.field_10255)) {
                        for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, ты.method_5829().method_1014(16.0))) {
                            боря.подЗемлёй().гравийНад(боря, где.method_10084());
                        }
                    }
                    if ((какая = ПодЗемлёй.руда(мир.method_8320(где))) != null) {
                        Set<class_2338> жила = ПодЗемлёй.жила(мир, где, какая);
                        for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, new class_238(где).method_1014(18.0))) {
                            боря.подЗемлёй().тыЛомаешь(боря, где, жила);
                        }
                    }
                }
            }
            return class_1269.field_5811;
        });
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
            for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, ты.method_5829().method_1014(16.0))) {
                боря.подЗемлёй().тыСломал(боря, ты, где);
                боря.подЗемлёй().тыВыкопал(сервер, где, что);
            }
        });
    }

    void тыЛомаешь(BoryaEntity who, class_2338 где, Set<class_2338> жила) {
        this.тыЛомал.addAll(жила);
        Показ п = this.ждёт;
        if (п != null && !п.нужно().contains("много") && жила.stream().anyMatch(б -> б.method_10262((class_2382)п.где()) <= 9.0)) {
            this.ждёт = null;
            McFriend.LOGGER.info("Боря: под землёй — ты начал ломать руду {}, молчу про неё", (Object)где.method_23854());
        }
    }

    boolean лаваПоказ(class_3218 мир, BoryaEntity who, class_2338 где, Кирка.Решение какая) {
        long сейчас = мир.method_8510();
        Руда рл = ПодЗемлёй.руда(мир.method_8320(где));
        if (рл == null || this.ждёт != null || сейчас - this.лаваВ < 1200L || this.названные.stream().anyMatch(н -> н.method_10262((class_2382)где) <= 9.0) || ПодЗемлёй.ты(who) == null) {
            return false;
        }
        this.ждёт = new Показ(где.method_10062(), class_243.method_24953((class_2382)где), какая == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА, ПодЗемлёй.лаваМетки(мир, какая, где), Map.of("где", ПодЗемлёй.где(who, где), "руда", рл.название), сейчас, null, null, who.method_19538());
        this.назвал(сейчас, рл, где);
        this.лаваВ = сейчас;
        McFriend.LOGGER.info("Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю, говорю сразу", new Object[]{рл.метка, где.method_23854(), какая == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"});
        return true;
    }

    static Set<String> лаваМетки(class_3218 мир, Кирка.Решение какая, class_2338 где) {
        boolean под;
        последняяЛаваПод = под = какая == Кирка.Решение.ЛАВА_У && Кирка.жилаНадЛавой(мир, где);
        McFriend.LOGGER.info("Боря: под землёй — лава у жилы {}: {}", (Object)где.method_23854(), (Object)(под ? "под ней" : "сбоку"));
        return под ? Set.of("под") : Set.of();
    }

    boolean тыЛомалЖилу(class_2338 где) {
        return this.тыЛомал.stream().anyMatch(н -> н.method_10262((class_2382)где) <= 9.0);
    }

    static Set<class_2338> жила(class_1937 мир, class_2338 где, Руда какая) {
        HashSet<class_2338> жила = new HashSet<class_2338>();
        ArrayDeque<class_2338> очередь = new ArrayDeque<class_2338>();
        жила.add(где.method_10062());
        очередь.add(где.method_10062());
        int r = (int)Math.ceil(3.0);
        while (!очередь.isEmpty() && жила.size() < 64) {
            class_2338 б = (class_2338)очередь.poll();
            for (int dx = -r; dx <= r; ++dx) {
                for (int dy = -r; dy <= r; ++dy) {
                    for (int dz = -r; dz <= r; ++dz) {
                        class_2338 к = б.method_10069(dx, dy, dz);
                        if (к.method_10262((class_2382)б) > 9.0 || к.method_10262((class_2382)где) > 64.0 || жила.contains(к) || ПодЗемлёй.руда(мир.method_8320(к)) != какая) continue;
                        жила.add(к);
                        очередь.add(к);
                    }
                }
            }
        }
        return жила;
    }

    void тыСломал(BoryaEntity who, class_1657 ты, class_2338 где) {
        if (!ПодЗемлёй.свободен(who) || !Теснота.подЗемлёй(who.method_37908(), who.method_24515())) {
            return;
        }
        class_1937 мир = who.method_37908();
        class_243 глаза = who.method_33571();
        class_2338 лучшая = null;
        Руда какая = null;
        for (class_2350 d : class_2350.values()) {
            class_2338 к = где.method_10093(d);
            Руда р = ПодЗемлёй.руда(мир.method_8320(к));
            if (р == null || какая != null && какая.цена >= р.цена || class_243.method_24953((class_2382)к).method_1022(глаза) > 16.0 || !ПодЗемлёй.видит(мир, who, к)) continue;
            лучшая = к;
            какая = р;
        }
        if (лучшая == null || who.кирка().мояЖила(лучшая) || !this.можноНазвать(мир.method_8510(), какая, лучшая)) {
            return;
        }
        Set<String> нужно = Set.of(какая.метка);
        Set<String> есть = this.называл.contains((Object)какая) ? Set.of(какая.метка, "снова") : Set.of(какая.метка);
        who.смотретьПокаГоворит(class_243.method_24953(лучшая), this);
        if (Remark.сказать(who, Lines.ШАХТА_ВСКРЫЛ, this, есть, нужно)) {
            this.назвал(мир.method_8510(), какая, лучшая);
            who.кирка().показал(who, лучшая, какая);
            McFriend.LOGGER.info("Боря: под землёй — ты вскрыл руду: {} в {}", (Object)какая.метка, (Object)лучшая.method_23854());
        }
    }

    public void tick(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        if (who.field_6012 % 10 == 0) {
            this.искатьОброненное(мир, who);
            this.следитьНаверху(мир, who);
        }
        if (who.field_6012 % 10 == 0) {
            this.следитьЗаТобой(who);
        }
        if (who.field_6012 % 20 == 0) {
            this.живое(мир, who);
            this.темнотаБлиже(who);
        }
        if (who.field_6012 % 40 != 0) {
            return;
        }
        this.приметы(мир, who);
        if (this.ждёт != null && мир.method_8510() - this.ждёт.когда() > 600L) {
            this.ждёт = null;
        }
        this.названные.removeIf(к -> к.method_10262((class_2382)who.method_24515()) > 4096.0);
        this.тыЛомал.removeIf(к -> к.method_10262((class_2382)who.method_24515()) > 4096.0);
        if (this.ждёт != null || this.встреча != null || who.постройки().естьВстреча() || !ПодЗемлёй.свободен(who) || !Теснота.подЗемлёй((class_1937)мир, who.method_24515())) {
            return;
        }
        class_1657 ты = мир.method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
        if (ты == null) {
            return;
        }
        this.осмотреть(мир, who);
    }

    private void осмотреть(class_3218 мир, BoryaEntity who) {
        Enum р2;
        Enum какая;
        class_243 глаза = who.method_33571();
        class_2338 центр = class_2338.method_49638((class_2374)глаза);
        int r = 16;
        ArrayList<class_2338> видно = new ArrayList<class_2338>();
        class_2338.class_2339 к = new class_2338.class_2339();
        for (int dx = -r; dx <= r; ++dx) {
            for (int dy = -r; dy <= r; ++dy) {
                for (int dz = -r; dz <= r; ++dz) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    к.method_10103(центр.method_10263() + dx, центр.method_10264() + dy, центр.method_10260() + dz);
                    if (ПодЗемлёй.руда(мир.method_8320((class_2338)к)) == null || !ПодЗемлёй.видит((class_1937)мир, who, (class_2338)к)) continue;
                    видно.add(к.method_10062());
                }
            }
        }
        if (видно.isEmpty()) {
            return;
        }
        видно.sort(Comparator.comparingDouble(р -> class_243.method_24953((class_2382)р).method_1025(глаза)));
        ArrayList<class_2338> жилы = new ArrayList<class_2338>();
        for (class_2338 р3 : видно) {
            if (!жилы.stream().noneMatch(ж -> ж.method_10262((class_2382)р3) <= 9.0)) continue;
            жилы.add(р3);
        }
        жилы.removeIf(ж -> this.названные.stream().anyMatch(н -> н.method_10262((class_2382)ж) <= 9.0));
        жилы.removeIf(ж -> this.тыЛомал.stream().anyMatch(н -> н.method_10262((class_2382)ж) <= 9.0));
        class_1657 тыВШахте = Кирка.ты(мир, who, 64.0);
        HashMap решено = new HashMap();
        жилы.removeIf(ж -> {
            Кирка.Решение р = Кирка.вместоПоказа(мир, who, тыВШахте, ж);
            if (р != null) {
                решено.put(ж, р);
            }
            return р == Кирка.Решение.ДОБУДЕТ || р == Кирка.Решение.МОЛЧА;
        });
        if (жилы.isEmpty()) {
            return;
        }
        long сейчас = мир.method_8510();
        if (сейчас - this.лаваВ >= 1200L) {
            Iterator рл;
            class_2338 уЛавы = null;
            какая = null;
            for (class_2338 ж2 : жилы) {
                р2 = (Кирка.Решение)((Object)решено.get(ж2));
                if (р2 != Кирка.Решение.ЛАВА_У && р2 != Кирка.Решение.ЛАВА_ЗА || уЛавы != null && !(class_243.method_24953((class_2382)ж2).method_1025(глаза) < class_243.method_24953((class_2382)уЛавы).method_1025(глаза))) continue;
                уЛавы = ж2;
                какая = р2;
            }
            Object object = рл = уЛавы == null ? null : ПодЗемлёй.руда(мир.method_8320(уЛавы));
            if (рл != null) {
                this.ждёт = new Показ(уЛавы, class_243.method_24953(уЛавы), какая == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА, ПодЗемлёй.лаваМетки(мир, (Кирка.Решение)какая, уЛавы), Map.of("где", ПодЗемлёй.где(who, уЛавы), "руда", ((Руда)((Object)рл)).название), сейчас, null, null, who.method_19538());
                this.назвал(сейчас, (Руда)((Object)рл), уЛавы);
                this.лаваВ = сейчас;
                McFriend.LOGGER.info("Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю", new Object[]{((Руда)((Object)рл)).метка, уЛавы.method_23854(), какая == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"});
                return;
            }
        }
        if (жилы.size() >= 3 && сейчас - this.многоВ >= 2400L) {
            class_2338 ближняя = ПодЗемлёй.ближняя(жилы, глаза);
            this.ждёт = new Показ(ближняя, class_243.method_24953((class_2382)ближняя), Lines.ШАХТА_ЗАМЕТИЛ, Set.of("много"), Map.of(), сейчас, null, null, who.method_19538());
            this.многоВ = сейчас;
            this.названные.addAll(жилы);
            return;
        }
        class_2338 лучшая = null;
        какая = null;
        for (class_2338 ж2 : жилы) {
            р2 = ПодЗемлёй.руда(мир.method_8320(ж2));
            if (р2 == null || какая != null && ((Руда)какая).цена >= ((Руда)р2).цена) continue;
            лучшая = ж2;
            какая = р2;
        }
        boolean другаяРядом = видно.stream().anyMatch(р -> ПодЗемлёй.руда(мир.method_8320(р)) != Руда.УГОЛЬ);
        if (какая == null || какая == Руда.УГОЛЬ && (жилы.size() > 1 || другаяРядом) || who.кирка().мояЖила(лучшая) || !this.можноНазвать(сейчас, (Руда)какая, лучшая)) {
            return;
        }
        Кирка.Решение решение = (Кирка.Решение)((Object)решено.get(лучшая));
        if (решение == Кирка.Решение.ЛАВА_У || решение == Кирка.Решение.ЛАВА_ЗА) {
            this.ждёт = new Показ(лучшая, class_243.method_24953((class_2382)лучшая), решение == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА, ПодЗемлёй.лаваМетки(мир, решение, лучшая), Map.of("где", ПодЗемлёй.где(who, лучшая), "руда", ((Руда)какая).название), сейчас, null, null, who.method_19538());
            this.назвал(сейчас, (Руда)какая, лучшая);
            McFriend.LOGGER.info("Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю", new Object[]{((Руда)какая).метка, лучшая.method_23854(), решение == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"});
            return;
        }
        class_2680 какЕсть = мир.method_8320(лучшая);
        if (Кирка.былаБы(who, какЕсть) && (намёкСейчас || who.method_59922().method_43048(5) == 0)) {
            намёкСейчас = false;
            this.ждёт = new Показ(лучшая, class_243.method_24953((class_2382)лучшая), Lines.ШАХТА_НЕ_ВЗЯТЬ, Set.of(), Map.of("где", ПодЗемлёй.где(who, лучшая), "руда", ((Руда)какая).название, "кирка", Кирка.какаяНужна(какЕсть)), сейчас, null, null, who.method_19538());
            this.назвал(сейчас, (Руда)какая, лучшая);
            McFriend.LOGGER.info("Боря: под землёй — {} в {}: была бы у меня {}", new Object[]{((Руда)какая).метка, лучшая.method_23854(), Кирка.какаяНужна(какЕсть)});
            return;
        }
        this.ждёт = ПодЗемлёй.темно((class_1937)мир, лучшая) ? new Показ(лучшая, class_243.method_24953((class_2382)лучшая), Lines.ШАХТА_ЗАМЕТИЛ, Set.of("в темноте"), Map.of("где", ПодЗемлёй.где(who, лучшая), "руда", ((Руда)какая).название), сейчас, ((Руда)какая).взгляд, ((Руда)какая).голос, who.method_19538()) : new Показ(лучшая, class_243.method_24953((class_2382)лучшая), Lines.ШАХТА_ЗАМЕТИЛ, Set.of(((Руда)какая).метка), Map.of("где", ПодЗемлёй.где(who, лучшая)), сейчас, null, null, who.method_19538());
        this.назвал(сейчас, (Руда)какая, лучшая);
        McFriend.LOGGER.info("Боря: под землёй — заметил руду: {} в {}, жил {}", new Object[]{((Руда)какая).метка, лучшая.method_23854(), жилы.size()});
    }

    private boolean можноНазвать(long сейчас, Руда какая, class_2338 где) {
        if (this.названные.stream().anyMatch(н -> н.method_10262((class_2382)где) <= 9.0)) {
            return false;
        }
        if (какая.всегда()) {
            return true;
        }
        Long было = this.назвалВ.get((Object)какая);
        return было == null || сейчас - было >= (какая == Руда.УГОЛЬ ? 3600L : 2400L);
    }

    private void назвал(long сейчас, Руда какая, class_2338 где) {
        this.назвалВ.put(какая, сейчас);
        this.называл.add(какая);
        this.названные.add(где);
    }

    void недостал(class_1542 e) {
        if (this.недостал.size() > 64) {
            this.недостал.clear();
        }
        this.недостал.add(e.method_5667());
    }

    static boolean рудное(class_1799 s) {
        class_1747 блок;
        if (s.method_31574(class_1802.field_8713) || s.method_31574(class_1802.field_33400) || s.method_31574(class_1802.field_33402) || s.method_31574(class_1802.field_8725) || s.method_31574(class_1802.field_8759) || s.method_31574(class_1802.field_8687) || s.method_31574(class_1802.field_8477)) {
            return true;
        }
        class_1792 class_17922 = s.method_7909();
        return class_17922 instanceof class_1747 && ПодЗемлёй.руда((блок = (class_1747)class_17922).method_7711().method_9564()) != null;
    }

    void тыВыкопал(class_3218 мир, class_2338 где, class_2680 что) {
        if (ПодЗемлёй.руда(что) == null) {
            return;
        }
        this.выкопал.add(new Выкопал(где.method_10062(), мир.method_8510()));
        while (this.выкопал.size() > 64) {
            this.выкопал.remove(0);
        }
    }

    public class_1542 обронил() {
        return this.обронил != null && this.обронил.method_5805() ? this.обронил : null;
    }

    private boolean изВыкопанного(class_1542 e) {
        for (Выкопал в : this.выкопал) {
            double dx = e.method_23317() - ((double)в.где().method_10263() + 0.5);
            double dz = e.method_23321() - ((double)в.где().method_10260() + 0.5);
            double dy = e.method_23318() - (double)в.где().method_10264();
            if (!(dx * dx + dz * dz <= 6.25) || !(dy >= -3.0) || !(dy <= 1.5)) continue;
            return true;
        }
        return false;
    }

    private void искатьОброненное(class_3218 мир, BoryaEntity who) {
        long сейчас = мир.method_8510();
        this.выкопал.removeIf(в -> сейчас - в.когда() > 6000L);
        this.обронил = null;
        if (this.выкопал.isEmpty() || !ПодЗемлёй.свободен(who) || !Теснота.подЗемлёй((class_1937)мир, who.method_24515())) {
            return;
        }
        class_1657 ты = мир.method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
        if (ты == null) {
            return;
        }
        class_1542 лучшая = null;
        for (class_1542 e2 : мир.method_8390(class_1542.class, who.method_5829().method_1014(16.0), e -> e.method_5805() && e.method_24921() == null && ПодЗемлёй.рудное(e.method_6983()))) {
            if ((double)e2.method_5739((class_1297)ты) < 10.0 || this.недостал.contains(e2.method_5667()) || !Pickup.лежит(e2) || !this.изВыкопанного(e2) || !ПодЗемлёй.видитВещь((class_1937)мир, who, e2) || лучшая != null && !(e2.method_5858((class_1297)who) < лучшая.method_5858((class_1297)who))) continue;
            лучшая = e2;
        }
        this.обронил = лучшая;
    }

    private static boolean видитВещь(class_1937 мир, BoryaEntity who, class_1542 e) {
        class_243 вещь = e.method_19538().method_1031(0.0, 0.2, 0.0);
        return мир.method_17742(new class_3959(who.method_33571(), вещь, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)who)).method_17783() == class_239.class_240.field_1333;
    }

    public void подобрал(BoryaEntity who, Drops.Taken взял) {
        if (взял.from() != null || !ПодЗемлёй.рудное(взял.what()) || !(who.tasks().current() instanceof ПодбираетРуду)) {
            return;
        }
        this.твоя.merge(взял.what().method_7909(), взял.what().method_7947(), Integer::sum);
        McFriend.LOGGER.info("Боря: под землёй — подобрал твою руду: {} ×{}, отдам на выходе", (Object)взял.what().method_7964().getString(), (Object)взял.what().method_7947());
    }

    public int твоей(class_1792 что) {
        return this.твоя.getOrDefault(что, 0);
    }

    public boolean естьТвоя() {
        return !this.твоя.isEmpty();
    }

    static class_1657 тыДляРуды(BoryaEntity who) {
        return who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 64.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
    }

    private void следитьНаверху(class_3218 мир, BoryaEntity who) {
        class_1657 ты;
        class_1657 class_16572 = ты = this.твоя.isEmpty() ? null : ПодЗемлёй.тыДляРуды(who);
        if (ты == null || Теснота.подЗемлёй((class_1937)мир, ты.method_24515()) || Where.вШахте(мир, ты.method_24515())) {
            this.тыНаверхуС = -1L;
            return;
        }
        if (this.тыНаверхуС < 0L) {
            this.тыНаверхуС = мир.method_8510();
        }
    }

    public boolean пораОтдать(BoryaEntity who) {
        return !this.твоя.isEmpty() && this.тыНаверхуС >= 0L && who.method_37908().method_8510() - this.тыНаверхуС >= 40L && ПодЗемлёй.тыДляРуды(who) != null;
    }

    int отдать(BoryaEntity who, class_1657 ты) {
        int бросил = 0;
        for (Map.Entry<class_1792, Integer> е : this.твоя.entrySet()) {
            class_1799 взял;
            int осталось = е.getValue();
            while (осталось > 0 && !(взял = Toss.take(who.bag(), new class_1799((class_1935)е.getKey()), Math.min(осталось, е.getKey().method_7882()))).method_7960()) {
                осталось -= взял.method_7947();
                бросил += взял.method_7947();
                Toss.toss((class_1309)who, взял, ты.method_19538());
            }
        }
        this.твоя.clear();
        this.тыНаверхуС = -1L;
        if (бросил > 0) {
            Remark.сказать(who, Lines.ШАХТА_ОТДАЮ, this);
            McFriend.LOGGER.info("Боря: вышли наверх — отдал тебе руду, что подобрал за тобой: {} шт.", (Object)бросил);
        }
        return бросил;
    }

    public void save(class_2487 tag) {
        class_2499 список = new class_2499();
        for (Map.Entry<class_1792, Integer> entry : this.твоя.entrySet()) {
            class_2487 class_24872 = new class_2487();
            class_24872.method_10582("id", class_7923.field_41178.method_10221((Object)entry.getKey()).toString());
            class_24872.method_10569("n", entry.getValue().intValue());
            список.add((Object)class_24872);
        }
        tag.method_10566("ШахтаТвояРуда", (class_2520)список);
        class_2487 вспомнить = new class_2487();
        for (Map.Entry<class_2960, String> entry : this.вспомнить.entrySet()) {
            вспомнить.method_10582(entry.getKey().toString(), entry.getValue());
        }
        tag.method_10566("ШахтаВспомнить", (class_2520)вспомнить);
        class_2487 class_24873 = new class_2487();
        for (Map.Entry<String, Long> е : this.темнотаВид.entrySet()) {
            class_24873.method_10544(е.getKey(), е.getValue().longValue());
        }
        tag.method_10566("ШахтаТемнота", (class_2520)class_24873);
    }

    public void load(class_2487 tag) {
        this.темнотаВид.clear();
        class_2487 темнота = tag.method_10562("ШахтаТемнота");
        for (String вид : темнота.method_10541()) {
            this.темнотаВид.put(вид, темнота.method_10537(вид));
        }
        this.вспомнить.clear();
        class_2487 вспомнить = tag.method_10562("ШахтаВспомнить");
        for (String ключ : вспомнить.method_10541()) {
            class_2960 вид = class_2960.method_12829((String)ключ);
            if (вид == null) continue;
            this.вспомнить.put(вид, вспомнить.method_10558(ключ));
        }
        this.твоя.clear();
        for (class_2520 т : tag.method_10554("ШахтаТвояРуда", 10)) {
            class_2487 к = (class_2487)т;
            class_2960 id = class_2960.method_12829((String)к.method_10558("id"));
            if (id == null || !class_7923.field_41178.method_10250(id) || к.method_10550("n") <= 0) continue;
            this.твоя.merge((class_1792)class_7923.field_41178.method_10223(id), к.method_10550("n"), Integer::sum);
        }
    }

    static class_1657 ты(BoryaEntity who) {
        return who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
    }

    public static boolean слушаетСам(BoryaEntity who) {
        return Теснота.подЗемлёй(who.method_37908(), who.method_24515()) && ПодЗемлёй.ты(who) != null;
    }

    public class_1308 услышал(BoryaEntity who) {
        class_3218 мир;
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218) || (мир = (class_3218)class_19372).method_8510() - this.слушалВ < 400L || !ПодЗемлёй.свободен(who) || !ПодЗемлёй.слушаетСам(who) || who.bubble().говорит()) {
            return null;
        }
        long сейчас = мир.method_8510();
        this.слушал.values().removeIf(когда -> сейчас - когда > 600L);
        this.темнотаПро.values().removeIf(когда -> сейчас - когда > 6000L);
        this.слышен = who.враги().слышуНевидного(who, м -> !this.слушал.containsKey(м.method_5667()) && !this.темнотаПро.containsKey(м.method_5667()));
        return this.слышен;
    }

    class_1308 взятьУслышанного() {
        class_1308 м = this.слышен;
        this.слышен = null;
        return м != null && м.method_5805() ? м : null;
    }

    void слушает(BoryaEntity who, class_1308 м) {
        long сейчас = who.method_37908().method_8510();
        this.слушал.put(м.method_5667(), сейчас);
        this.слушалВ = сейчас;
    }

    static boolean небоится(BoryaEntity who, class_1308 м) {
        boolean дерётся = (Fight.всегда || OpenSkills.бой()) && !who.method_5752().contains("mcfriend.без_драки");
        return дерётся && Уверенность.осилит(who, м);
    }

    static String ктоЭто(class_1308 м) {
        Set<String> про = Enemies.про(м);
        if (про.contains("утопленник")) {
            return "утопленник";
        }
        for (String к : List.of("зомби", "скелет", "паук")) {
            if (!про.contains(к)) continue;
            return к;
        }
        return null;
    }

    static boolean сказатьПроЗлого(BoryaEntity who, class_1308 м, Object чья, boolean вТемноте, boolean небоится) {
        class_2960 вид;
        if (м.method_5864() == class_1299.field_38095) {
            return false;
        }
        HashSet<String> есть = new HashSet<String>();
        HashSet<String> нужно = new HashSet<String>();
        String кто = ПодЗемлёй.ктоЭто(м);
        есть.add("кто-то");
        if (вТемноте) {
            есть.add("в темноте");
            нужно.add("в темноте");
            if (who.подЗемлёй().тыИдёшьК(м)) {
                есть.add("туда");
            }
        } else {
            if (who.враги().слышноНевидных() >= 3) {
                есть.add("много");
                нужно.add("много");
            }
            if ((double)м.method_5739((class_1297)who) <= 8.0) {
                есть.add("за стеной");
            }
        }
        class_2960 class_29602 = вид = небоится ? Lines.ШАХТА_СЛЫШУ_НЕ_БОЮСЬ : Lines.ШАХТА_СЛЫШУ_БОЮСЬ;
        if (кто != null && who.method_59922().method_43058() < 0.6666666666666666) {
            HashSet<String> сНим = new HashSet<String>(нужно);
            сНим.add(кто);
            if (Lines.сМетками(вид, сНим)) {
                есть.add(кто);
                нужно = сНим;
            }
        }
        who.смотретьПокаГоворит(м.method_33571(), чья);
        return Remark.сказать(who, вид, чья, есть, нужно);
    }

    static boolean вТемноте(BoryaEntity who, class_1308 м) {
        return м != null && ПодЗемлёй.слушаетСам(who) && ПодЗемлёй.темноВ(who.method_37908(), class_2338.method_49638((class_2374)м.method_33571()));
    }

    static boolean вТемнотеСказал(BoryaEntity who, class_1308 м, Object чья) {
        return ПодЗемлёй.вТемноте(who, м) && who.подЗемлёй().предупредить(who, м, чья);
    }

    public void сказалПро(class_1308 м) {
        this.темнотаПро.put(м.method_5667(), м.method_37908().method_8510());
    }

    boolean предупредить(BoryaEntity who, class_1308 м, Object чья) {
        long сейчас = who.method_37908().method_8510();
        this.темнотаПро.values().removeIf(когда -> сейчас - когда > 6000L);
        if (this.темнотаПро.containsKey(м.method_5667())) {
            return false;
        }
        double даль = ПодЗемлёй.доВас(who, м);
        String вид = ПодЗемлёй.видЗлого(м);
        if (даль > 16.0) {
            McFriend.LOGGER.info("Боря: под землёй вижу злого в темноте — {} в {} бл, дальше {}: молчу, подойдёт — скажу", new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), 16});
            return false;
        }
        Long было = this.темнотаВид.get(вид);
        if (было != null && сейчас - было < 1800L) {
            this.темнотаПро.put(м.method_5667(), сейчас);
            McFriend.LOGGER.info("Боря: под землёй вижу злого в темноте — {} в {} бл: про {} говорил {} с назад, молчу", new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), вид, (сейчас - было) / 20L});
            return false;
        }
        boolean небоится = ПодЗемлёй.небоится(who, м);
        if (!ПодЗемлёй.сказатьПроЗлого(who, м, чья, true, небоится)) {
            return false;
        }
        this.темнотаПро.put(м.method_5667(), сейчас);
        this.темнотаВид.put(вид, сейчас);
        McFriend.LOGGER.info("Боря: под землёй вижу злого в темноте, тебе не видно — {} в {} бл, {}", new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), небоится ? "не боюсь" : "тревожно"});
        return true;
    }

    long проВидРано(BoryaEntity who, class_1308 м) {
        Long было = this.темнотаВид.get(ПодЗемлёй.видЗлого(м));
        long сейчас = who.method_37908().method_8510();
        return было != null && сейчас - было < 1800L ? (сейчас - было) / 20L : -1L;
    }

    void проВидСказал(BoryaEntity who, class_1308 м) {
        this.темнотаВид.put(ПодЗемлёй.видЗлого(м), who.method_37908().method_8510());
    }

    private static double доВас(BoryaEntity who, class_1308 м) {
        class_1657 ты = ПодЗемлёй.ты(who);
        return Math.min((double)м.method_5739((class_1297)who), ты == null ? Double.MAX_VALUE : (double)м.method_5739((class_1297)ты));
    }

    static String видЗлого(class_1308 м) {
        String кто = ПодЗемлёй.ктоЭто(м);
        if (кто != null) {
            return кто;
        }
        String группа = Enemies.группа(м);
        return группа != null ? группа : class_7923.field_41177.method_10221((Object)м.method_5864()).method_12832();
    }

    private void темнотаБлиже(BoryaEntity who) {
        if (!ПодЗемлёй.слушаетСам(who) || who.bubble().говорит() || who.method_6113() || who.вОбмороке() || who.погиб()) {
            return;
        }
        Enemies враги = who.враги();
        for (class_1308 м : враги.злые()) {
            if (!м.method_5805() || !враги.замечен(м) || !враги.видит(м) || this.темнотаПро.containsKey(м.method_5667()) || !(ПодЗемлёй.доВас(who, м) <= 16.0) || !ПодЗемлёй.вТемноте(who, м) || !this.предупредить(who, м, this)) continue;
            return;
        }
    }

    private void следитьЗаТобой(BoryaEntity who) {
        class_1657 ты = ПодЗемлёй.ты(who);
        if (ты == null) {
            this.тыГде = null;
            this.тыШёл = class_243.field_1353;
            return;
        }
        class_243 где = ты.method_19538();
        this.тыШёл = this.тыГде == null ? class_243.field_1353 : new class_243(где.field_1352 - this.тыГде.field_1352, 0.0, где.field_1350 - this.тыГде.field_1350);
        this.тыГде = где;
    }

    boolean тыИдёшьК(class_1308 м) {
        if (this.тыГде == null || this.тыШёл.method_1033() < 0.4) {
            return false;
        }
        class_243 к = new class_243(м.method_23317() - this.тыГде.field_1352, 0.0, м.method_23321() - this.тыГде.field_1350);
        return к.method_1033() > 0.01 && this.тыШёл.method_1026(к) / (this.тыШёл.method_1033() * к.method_1033()) >= 0.5;
    }

    public static boolean первуюОставить(BoryaEntity who, class_1297 зверь) {
        return зверь != null && Теснота.подЗемлёй(who.method_37908(), who.method_24515()) && Lines.знаем(зверь) && who.met().встреч(Lines.имя(зверь)) == 0;
    }

    public Встреча встреча() {
        return this.встреча;
    }

    Встреча взятьВстречу() {
        Встреча в = this.встреча;
        this.встреча = null;
        return в;
    }

    void прервана(class_2960 вид, String метка) {
        this.вспомнить.put(вид, метка);
        McFriend.LOGGER.info("Боря: под землёй — первую встречу ({}) перебили, вспомню, когда будет спокойно", (Object)вид.method_12832());
    }

    void состоялась(class_2960 вид) {
        this.вспомнить.remove(вид);
    }

    static String меткаВспомнить(class_2960 вид) {
        return switch (вид.method_12832()) {
            case "bat" -> "летучая мышь";
            case "glow_squid" -> "спрут";
            case "axolotl" -> "аксолотль";
            default -> "общее";
        };
    }

    static class_2960 пещера(class_1937 мир, class_2338 где) {
        class_6880 биом = мир.method_23753(где);
        if (биом.method_40225(class_1972.field_29218)) {
            return Lines.ШАХТА_ПЫШНАЯ;
        }
        if (биом.method_40225(class_1972.field_28107)) {
            return Lines.ШАХТА_КАРСТОВАЯ;
        }
        return null;
    }

    static class_1297 виденЗверь(class_3218 мир, BoryaEntity who) {
        class_1308 ближний = null;
        class_1308 ближнийНовый = null;
        double ближе = Double.MAX_VALUE;
        double ближеНовый = Double.MAX_VALUE;
        for (class_1308 м2 : мир.method_8390(class_1308.class, who.method_5829().method_1014(12.0), м -> м.method_5805() && !(м instanceof class_1569) && Lines.знаем((class_1297)м))) {
            double даль = м2.method_5858((class_1297)who);
            if (даль > 144.0 || даль >= ближе && даль >= ближеНовый || !ПодЗемлёй.видноЕго((class_1937)мир, who, (class_1297)м2)) continue;
            if (who.met().встреч(Lines.имя((class_1297)м2)) == 0 && даль < ближеНовый) {
                ближеНовый = даль;
                ближнийНовый = м2;
            }
            if (!(даль < ближе)) continue;
            ближе = даль;
            ближний = м2;
        }
        return ближнийНовый != null ? ближнийНовый : ближний;
    }

    static boolean видноЕго(class_1937 мир, BoryaEntity who, class_1297 кто) {
        class_243 глаза = who.method_33571();
        class_238 коробка = кто.method_5829();
        class_243 середина = коробка.method_1005();
        for (class_243 точка : List.of(середина, new class_243(середина.field_1352, коробка.field_1325 - 0.05, середина.field_1350), кто.method_33571())) {
            if (мир.method_17742(new class_3959(глаза, точка, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)who)).method_17783() != class_239.class_240.field_1333) continue;
            return true;
        }
        return false;
    }

    private static boolean видноЕщё(class_3218 мир, BoryaEntity who, class_2960 вид) {
        if (Lines.ШАХТА_ПЫШНАЯ.equals((Object)вид) || Lines.ШАХТА_КАРСТОВАЯ.equals((Object)вид)) {
            return вид.equals((Object)ПодЗемлёй.пещера((class_1937)мир, who.method_24515()));
        }
        for (class_1308 м2 : мир.method_8390(class_1308.class, who.method_5829().method_1014(16.0), м -> м.method_5805() && вид.equals((Object)Lines.имя((class_1297)м)))) {
            if (!ПодЗемлёй.видноЕго((class_1937)мир, who, (class_1297)м2)) continue;
            return true;
        }
        return false;
    }

    private void живое(class_3218 мир, BoryaEntity who) {
        this.встреча = null;
        if (!ПодЗемлёй.свободен(who) || !Теснота.подЗемлёй((class_1937)мир, who.method_24515()) || ПодЗемлёй.ты(who) == null) {
            return;
        }
        class_1308 злой = who.враги().злойРядом((class_1297)who, 16.0);
        if (злой != null) {
            if (мир.method_8510() - this.злойЖдёмВ >= 100L) {
                this.злойЖдёмВ = мир.method_8510();
                McFriend.LOGGER.info("Боря: под землёй злой рядом — «впервые» подождёт ({} в {} бл)", (Object)злой.method_5864().method_5897().getString(), (Object)String.format(Locale.ROOT, "%.1f", Float.valueOf(злой.method_5739((class_1297)who))));
            }
            return;
        }
        long сейчас = мир.method_8510();
        class_2960 пещера = ПодЗемлёй.пещера((class_1937)мир, who.method_24515());
        if (пещера != null && who.met().встреч(пещера) == 0 && !Разглядывает.целиВПещере(who, пещера).isEmpty()) {
            this.встреча = new Встреча(Как.ПЕРВАЯ, пещера, Lines.ШАХТА_ПЫШНАЯ.equals((Object)пещера) ? "пышная" : "карстовая", null);
            return;
        }
        Встреча место = who.постройки().встреча(мир, who);
        if (место != null) {
            this.встреча = место;
            return;
        }
        class_1297 зверь = ПодЗемлёй.виденЗверь(мир, who);
        if (зверь != null) {
            class_2960 вид = Lines.имя(зверь);
            if (who.met().встреч(вид) == 0) {
                this.встреча = new Встреча(Как.ПЕРВАЯ, вид, ПодЗемлёй.меткаВспомнить(вид), зверь);
                return;
            }
            if (who.said().можно(вид, сейчас) && !who.bubble().говорит()) {
                if (Follow.наХоду(who)) {
                    this.сказатьНаХоду(who, зверь, вид);
                    return;
                }
                if (who.tasks().current() instanceof Follow) {
                    this.встреча = new Встреча(Как.СТОЯ, вид, ПодЗемлёй.меткаВспомнить(вид), зверь);
                    return;
                }
            }
        }
        if (!this.вспомнить.isEmpty() && who.враги().тихо() >= 100L && !who.bubble().говорит()) {
            for (Map.Entry<class_2960, String> е : this.вспомнить.entrySet()) {
                if (ПодЗемлёй.видноЕщё(мир, who, е.getKey())) continue;
                this.встреча = new Встреча(Как.ВСПОМИНАЕТ, е.getKey(), е.getValue(), null);
                return;
            }
        }
    }

    private void сказатьНаХоду(BoryaEntity who, class_1297 зверь, class_2960 вид) {
        Lines.Фраза фраза = Lines.про(зверь, who.met(), who.method_59922());
        if (фраза.пусто()) {
            return;
        }
        long сейчас = who.method_37908().method_8510();
        who.said().сказал(вид, сейчас);
        who.met().встретил(вид);
        who.eyes().глянуть(зверь.method_33571());
        who.bubble().сказатьСЛицом(фраза, who.tasks().current(), вид.method_12832());
        McFriend.LOGGER.info("Боря: под землёй на ходу — {}: «{}»", (Object)вид.method_12832(), (Object)фраза.текст());
    }

    private void приметы(class_3218 мир, BoryaEntity who) {
        if (!ПодЗемлёй.свободен(who) || who.bubble().говорит() || !Теснота.подЗемлёй((class_1937)мир, who.method_24515()) || ПодЗемлёй.ты(who) == null) {
            return;
        }
        long сейчас = мир.method_8510();
        this.капалоГде.removeIf(к -> к.method_10262((class_2382)who.method_24515()) > 4096.0);
        for (boolean лава : new boolean[]{true, false}) {
            class_2338 потолок;
            String метка;
            String string = метка = лава ? "лава сверху" : "вода сверху";
            if (сейчас - this.приметаВ.getOrDefault(метка, -2400L) < 2400L || лава && ПодЗемлёй.лаваТебеВидна(мир, who) || (потолок = this.капли(мир, who, лава)) == null) continue;
            this.капалоГде.add(потолок);
            this.сказатьПримету(who, метка, new class_243((double)потолок.method_10263() + 0.5, (double)потолок.method_10264() - 0.05, (double)потолок.method_10260() + 0.5));
            return;
        }
        if (сейчас - this.приметаВ.getOrDefault("лава звук", -2400L) >= 2400L && ПодЗемлёй.лаваЗаСтеной(мир, who) && !ПодЗемлёй.лаваТебеВидна(мир, who)) {
            who.eyes().оглянуться(who.method_33571().method_1019(who.method_5720().method_1021(-4.0)), 30);
            this.сказатьПримету(who, "лава звук", null);
        }
    }

    private class_2338 капли(class_3218 мир, BoryaEntity who, boolean лава) {
        class_2338 я = who.method_24515();
        class_243 глаза = who.method_33571();
        class_2338 лучший = null;
        double ближе = Double.MAX_VALUE;
        for (int dx = -8; dx <= 8; ++dx) {
            for (int dz = -8; dz <= 8; ++dz) {
                for (int dy = 1; dy <= 8; ++dy) {
                    class_243 капля;
                    double даль;
                    class_3610 жидкость;
                    class_2680 что;
                    class_2338 потолок = я.method_10069(dx, dy, dz);
                    if (this.капалоГде.contains(потолок) || (что = мир.method_8320(потолок)).method_26215() || !что.method_26227().method_15769() || что.method_26164(class_3481.field_15490) || !что.method_26234((class_1922)мир, потолок) || (жидкость = мир.method_8316(потолок.method_10084())).method_15769()) continue;
                    if (лава) {
                        if (!жидкость.method_15767(class_3486.field_15518)) continue;
                    } else if (!жидкость.method_15767(class_3486.field_15517)) continue;
                    class_2680 под = мир.method_8320(потолок.method_10074());
                    if (!под.method_26227().method_15769() || под.method_26234((class_1922)мир, потолок.method_10074()) || (даль = (капля = new class_243((double)потолок.method_10263() + 0.5, (double)потолок.method_10264() - 0.05, (double)потолок.method_10260() + 0.5)).method_1025(глаза)) >= ближе || мир.method_17742(new class_3959(глаза, капля, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)who)).method_17783() != class_239.class_240.field_1333) continue;
                    ближе = даль;
                    лучший = потолок;
                }
            }
        }
        return лучший;
    }

    private static boolean лаваЗаСтеной(class_3218 мир, BoryaEntity who) {
        class_2338 я = who.method_24515();
        class_243 глаза = who.method_33571();
        for (class_2338 к : class_2338.method_10097((class_2338)я.method_10069(-8, -8, -8), (class_2338)я.method_10069(8, 8, 8))) {
            class_243 над;
            if (!мир.method_8316(к).method_15767(class_3486.field_15518) || !мир.method_8320(к.method_10084()).method_26215() || class_243.method_24953((class_2382)к).method_1022(глаза) > 8.0 || мир.method_17742(new class_3959(глаза, над = class_243.method_24953((class_2382)к.method_10084()), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)who)).method_17783() == class_239.class_240.field_1333) continue;
            return true;
        }
        return false;
    }

    private static boolean лаваТебеВидна(class_3218 мир, BoryaEntity who) {
        class_1657 ты = ПодЗемлёй.ты(who);
        if (ты == null || ты.method_37908() != мир) {
            return false;
        }
        class_2338 я = who.method_24515();
        class_243 егоГлаза = who.method_33571();
        class_243 твоиГлаза = ты.method_33571();
        for (class_2338 к : class_2338.method_10097((class_2338)я.method_10069(-8, -8, -8), (class_2338)я.method_10069(8, 8, 8))) {
            class_243 верх;
            if (!мир.method_8316(к).method_15767(class_3486.field_15518) || !мир.method_8320(к.method_10084()).method_26215() || class_243.method_24953((class_2382)к).method_1022(егоГлаза) > 8.0 || мир.method_17742(new class_3959(твоиГлаза, верх = new class_243((double)к.method_10263() + 0.5, (double)к.method_10264() + 0.95, (double)к.method_10260() + 0.5), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)ты)).method_17783() != class_239.class_240.field_1333) continue;
            return true;
        }
        return false;
    }

    void гравийНад(BoryaEntity who, class_2338 гравий) {
        long сейчас = who.method_37908().method_8510();
        if (сейчас - this.приметаВ.getOrDefault("гравий", -1200L) < 1200L || !ПодЗемлёй.свободен(who) || who.bubble().говорит() || !Теснота.подЗемлёй(who.method_37908(), who.method_24515()) || ПодЗемлёй.ты(who) == null) {
            return;
        }
        this.сказатьПримету(who, "гравий", class_243.method_24953((class_2382)гравий));
    }

    private void сказатьПримету(BoryaEntity who, String метка, class_243 куда) {
        if (куда != null) {
            who.смотретьПокаГоворит(куда, this);
        }
        if (Remark.сказать(who, Lines.ШАХТА_ПРИМЕТА, this, Set.of(метка), Set.of(метка))) {
            this.приметаВ.put(метка, who.method_37908().method_8510());
            McFriend.LOGGER.info("Боря: под землёй примета — {}", (Object)метка);
        }
    }

    public static boolean камень(class_1799 s) {
        return s.method_31574(class_1802.field_20412) || s.method_31574(class_1802.field_20391) || s.method_31574(class_1802.field_20401) || s.method_31574(class_1802.field_20407) || s.method_31574(class_1802.field_20394) || s.method_31574(class_1802.field_27021) || s.method_31574(class_1802.field_29025) || s.method_31574(class_1802.field_28866) || s.method_31574(class_1802.field_8110) || s.method_31574(class_1802.field_8831);
    }

    public static boolean судитьКамень(class_1542 e) {
        return ПодЗемлёй.камень(e.method_6983()) && Теснота.подЗемлёй(e.method_37908(), e.method_24515());
    }

    public static boolean лишнийКамень(BoryaEntity who, class_1542 e) {
        return ПодЗемлёй.судитьКамень(e) && ЗапасБлоков.всего(who) >= 128;
    }

    static boolean свободен(BoryaEntity who) {
        if (who.method_6113() || who.вОбмороке() || who.ordered() || who.неДоРазговоров()) {
            return false;
        }
        Task дело = who.tasks().current();
        return дело == null || дело instanceof NothingToDo || дело instanceof Follow || дело instanceof Блоки;
    }

    static boolean видит(class_1937 мир, BoryaEntity who, class_2338 руда) {
        class_243 глаза = who.method_33571();
        for (class_2350 d : class_2350.values()) {
            class_243 чутьДо;
            class_3965 удар;
            class_243 грань;
            class_243 кГлазам;
            class_2338 перед = руда.method_10093(d);
            class_2680 что = мир.method_8320(перед);
            if (!что.method_26215() && !что.method_26227().method_15767(class_3486.field_15517) || (кГлазам = глаза.method_1020(грань = class_243.method_24953((class_2382)руда).method_1031((double)d.method_10148() * 0.5, (double)d.method_10164() * 0.5, (double)d.method_10165() * 0.5))).method_1026(new class_243((double)d.method_10148(), (double)d.method_10164(), (double)d.method_10165())) <= 0.0 || кГлазам.method_1033() > 16.0 || (удар = мир.method_17742(new class_3959(глаза, чутьДо = грань.method_1019(new class_243((double)d.method_10148(), (double)d.method_10164(), (double)d.method_10165()).method_1021(0.05)), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)who))).method_17783() != class_239.class_240.field_1333 || ПодЗемлёй.лаваНаЛуче(мир, глаза, чутьДо)) continue;
            return true;
        }
        return false;
    }

    static boolean лаваНаЛуче(class_1937 мир, class_243 от, class_243 до) {
        double длина = от.method_1022(до);
        int шагов = Math.max(1, (int)Math.ceil(длина / 0.2));
        class_2338.class_2339 к = new class_2338.class_2339();
        for (int i = 1; i <= шагов; ++i) {
            class_243 т = от.method_35590(до, (double)i / (double)шагов);
            к.method_10103(class_3532.method_15357((double)т.field_1352), class_3532.method_15357((double)т.field_1351), class_3532.method_15357((double)т.field_1350));
            if (!мир.method_8316((class_2338)к).method_15767(class_3486.field_15518)) continue;
            return true;
        }
        return false;
    }

    static boolean темноВ(class_1937 мир, class_2338 где) {
        return Math.max(мир.method_8314(class_1944.field_9282, где), мир.method_8314(class_1944.field_9284, где)) <= 3;
    }

    static boolean темно(class_1937 мир, class_2338 руда) {
        int свет = 0;
        for (class_2350 d : class_2350.values()) {
            class_2338 перед = руда.method_10093(d);
            if (!мир.method_8320(перед).method_26215()) continue;
            свет = Math.max(свет, Math.max(мир.method_8314(class_1944.field_9282, перед), мир.method_8314(class_1944.field_9284, перед)));
        }
        return свет <= 3;
    }

    static String где(BoryaEntity who, class_2338 руда) {
        double выше = (double)руда.method_10264() + 0.5 - who.method_23318();
        double вбок = Math.hypot((double)руда.method_10263() + 0.5 - who.method_23317(), (double)руда.method_10260() + 0.5 - who.method_23321());
        if (выше >= 3.0) {
            return "наверху";
        }
        if (выше <= -2.0) {
            return "внизу";
        }
        if (выше <= -0.5 && ПодЗемлёй.верхОткрыт(who.method_37908(), руда)) {
            return вбок <= 4.0 ? "под ногами" : "на полу";
        }
        return "на стене";
    }

    static boolean верхОткрыт(class_1937 мир, class_2338 руда) {
        class_2338 над = руда.method_10084();
        return мир.method_8320(над).method_26220((class_1922)мир, над).method_1110();
    }

    private static class_2338 ближняя(List<class_2338> что, class_243 к) {
        class_2338 лучшая = что.get(0);
        for (class_2338 р : что) {
            if (!(class_243.method_24953((class_2382)р).method_1025(к) < class_243.method_24953((class_2382)лучшая).method_1025(к))) continue;
            лучшая = р;
        }
        return лучшая;
    }

    public static enum Руда {
        УГОЛЬ("уголь", 1, "уголь", "обычный", "спокойно"),
        ЖЕЛЕЗО("железо", 3, "железо", "радость", "радость"),
        КРАСНАЯ("красная пыль", 4, "красная руда", "обычный", "спокойно"),
        ЛАЗУРИТ("лазурит", 4, "лазурит", "обычный", "спокойно"),
        ЗОЛОТО("золото", 5, "золото", "радость", "радость"),
        ИЗУМРУД("изумруд", 8, "изумруд", "удивление", "радость"),
        АЛМАЗ("алмаз", 9, "алмазы", "удивление", "радость");

        public final String метка;
        final int цена;
        public final String название;
        public final String взгляд;
        public final String голос;

        private Руда(String метка, int цена, String название, String взгляд, String голос) {
            this.метка = метка;
            this.цена = цена;
            this.название = название;
            this.взгляд = взгляд;
            this.голос = голос;
        }

        boolean всегда() {
            return this == АЛМАЗ || this == ИЗУМРУД;
        }
    }

    public record Показ(class_2338 где, class_243 точка, class_2960 вид, Set<String> нужно, Map<String, String> слова, long когда, String взгляд, String голос, class_243 откуда) {
    }

    public record Встреча(Как как, class_2960 вид, String метка, class_1297 моб, Set<String> есть, Set<String> нужно) {
        public Встреча(Как как, class_2960 вид, String метка, class_1297 моб) {
            this(как, вид, метка, моб, Set.of(), Set.of());
        }
    }

    private record Выкопал(class_2338 где, long когда) {
    }

    public static enum Как {
        ПЕРВАЯ,
        СТОЯ,
        ВСПОМИНАЕТ;

    }
}

