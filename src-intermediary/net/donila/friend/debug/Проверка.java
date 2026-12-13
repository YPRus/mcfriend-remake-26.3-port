/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ПроверкаБета;
import net.donila.friend.debug.ПроверкаБета21;
import net.donila.friend.debug.ПроверкаВторой;
import net.donila.friend.debug.ПроверкаГолод;
import net.donila.friend.debug.ПроверкаДеревня;
import net.donila.friend.debug.ПроверкаДерево;
import net.donila.friend.debug.ПроверкаДомИд;
import net.donila.friend.debug.ПроверкаДрака;
import net.donila.friend.debug.ПроверкаЕда;
import net.donila.friend.debug.ПроверкаЖелезо;
import net.donila.friend.debug.ПроверкаИнвентарь;
import net.donila.friend.debug.ПроверкаКамень;
import net.donila.friend.debug.ПроверкаЛёжа;
import net.donila.friend.debug.ПроверкаМысли;
import net.donila.friend.debug.ПроверкаПодарки;
import net.donila.friend.debug.ПроверкаПодарокМусор;
import net.donila.friend.debug.ПроверкаРоща;
import net.donila.friend.debug.ПроверкаСписок;
import net.donila.friend.debug.ПроверкаСтройка;
import net.donila.friend.debug.ПроверкаХодьба;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.Появление;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.task.Замурован;
import net.donila.friend.task.Уход;
import net.donila.friend.wood.Chops;
import net.donila.friend.wood.Trees;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1429;
import net.minecraft.class_1542;
import net.minecraft.class_1576;
import net.minecraft.class_1588;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1934;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_2668;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_2756;
import net.minecraft.class_2769;
import net.minecraft.class_2902;
import net.minecraft.class_2975;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3324;
import net.minecraft.class_3481;
import net.minecraft.class_5218;
import net.minecraft.class_5281;
import net.minecraft.class_5539;
import net.minecraft.class_5819;
import net.minecraft.class_6808;
import net.minecraft.class_7924;
import net.minecraft.server.MinecraftServer;

public final class Проверка {
    public static final long ЗЕРНО = 20261031L;
    public static final String МИР = "Проверка";
    public static final String МИР_УХОДА = "borya-uhod-proverka";
    public static final String МИР_УХОДА_ИМЯ = "Боря: проверка ухода";
    private static final class_2338 ОДНО = new class_2338(4590, 66, -3095);
    static final class_2338 РЯДОМ = new class_2338(4678, 67, -3021);
    static final class_2338 РЯДОМ_СОСЕД = new class_2338(4665, 64, -3019);
    private static final class_2338 ВДАЛИ = new class_2338(4655, 66, -3060);
    public static final List<Пункт> ДЕРЕВО = List.of(new Пункт("Одно дерево на всю округу", "Руби это дерево руками, не торопись.", "Боря один раз говорит, что деревьев нет, и стоит рядом. Брёвен не обещает. Дорубишь: молчит.", с -> с.дерево(ОДНО).встать(ОДНО)), new Пункт("Рядом есть другое дерево", "Руби это дерево руками. Потом 30 секунд не руби.", "Боря говорит одну фразу и рубит соседнее. Перестанешь рубить: отдаст брёвна.", с -> с.дерево(РЯДОМ).дерево(РЯДОМ_СОСЕД).встать(РЯДОМ)), new Пункт("Другое дерево вдали", "Руби это дерево руками. Потом 30 секунд не руби.", "Боря говорит «вон там деревья», уходит туда, рубит и приносит брёвна.", с -> с.дерево(ВДАЛИ).дерево(РЯДОМ_СОСЕД).встать(ВДАЛИ)), new Пункт("Ты убежал", "Сруби одно бревно. Когда Боря скажет про деревья, беги прочь дальше 100 блоков и не оглядывайся.", "Он всё равно срубит дерево. Потом незаметно окажется поближе, скажет, что ты убежал, и отдаст брёвна.", с -> с.дерево(ВДАЛИ).дерево(РЯДОМ_СОСЕД).встать(ВДАЛИ)), new Пункт("Кнопка нажата, ты рубишь", "«Иди за мной» уже нажата. Руби это дерево руками. Потом 30 секунд не руби.", "Боря помогает и рубит соседнее. Перестанешь рубить: отдаст брёвна и снова пойдёт за тобой.", с -> с.дерево(РЯДОМ).дерево(РЯДОМ_СОСЕД).встать(РЯДОМ).заТобой()), new Пункт("Кнопка нажата, ты ушёл, он успел", "«Иди за мной» уже нажата. Руби это дерево. Когда Боря срубит пару брёвен, уйди дальше 40 блоков.", "Он сразу бросает рубить, догоняет, отдаёт, что успел, со своей фразой и идёт за тобой.", с -> с.дерево(РЯДОМ).дерево(РЯДОМ_СОСЕД).встать(РЯДОМ).заТобой()), new Пункт("Кнопка нажата, ты ушёл, он не успел", "«Иди за мной» уже нажата. Сруби одно бревно. Когда Боря скажет про деревья, сразу уйди дальше 40 блоков.", "Он разворачивается, догоняет, говорит, что ничего не успел, и идёт за тобой.", с -> с.дерево(ВДАЛИ).дерево(РЯДОМ_СОСЕД).встать(ВДАЛИ).заТобой()));
    private static final class_2338 ПОЛЕ = new class_2338(4605, 65, -3095);
    private static final class_2338 ЯМА = new class_2338(4597, 66, -3104);
    private static final class_2338 ПЕЩЕРА = new class_2338(4373, 58, -3113);
    public static final List<Пункт> ЗАМУРОВАН = List.of(new Пункт("Ты замуровал Борю", "Боря в земляной коробке и ждёт. Кликни правой кнопкой: земля встанет в дырку. Потом обойди коробку и встань с другой стороны.", "Он возмущается и 10 секунд смотрит на тебя, хоть сквозь стену. За эти 10 секунд открой колесо: просьбы серые, «Боря замурован». Не откроешь: скажет обидное, повернётся к блоку, сломает его, выйдет и отойдёт на 5 блоков. Минуту злится.", с -> с.коробка(ПОЛЕ)), new Пункт("Замуровал и открыл", "Кликни правой кнопкой: земля встанет в дырку. Через пару секунд сломай этот блок.", "Он возмущается. Ты открыл: ломать не стал, вышел и отошёл на 5 блоков. Не злится.", с -> с.коробка(ПОЛЕ)), new Пункт("Закрыл яму сверху", "Боря на дне ямы и ждёт. Кликни правой кнопкой: земля закроет яму сверху. Стой рядом.", "Он возмущается и 10 секунд смотрит на тебя, сквозь землю. Просьбы серые. Не откроешь: скажет обидное, сломает крышу, выкопается лопатой и отойдёт на 5 блоков. Минуту злится.", с -> с.яма(ЯМА)), new Пункт("Закрыл яму и снял крышу", "Кликни правой кнопкой: земля закроет яму сверху. Через пару секунд сломай этот блок.", "Он возмущается. Ты снял крышу: обидного не говорит, сам выкапывается лопатой и отходит на 5 блоков. Не злится.", с -> с.яма(ЯМА)));
    private static final class_2338 ДОМИК = new class_2338(4625, 0, -3095);
    private static final class_2338 ПОЛЕ_ЗОМБИ = new class_2338(4650, 0, -3100);
    public static final List<Пункт> ТОПОР_И_СОН = List.of(new Пункт("Просишь дерево, топора нет", "У Бори топора нет, у тебя в руке есть. Попроси в колесе дерево. Когда попросит топор, брось ему (Q).", "«Уже бегу» не говорит, сразу просит топор. Бросил: «Поймал! Иду рубить.» и пошёл.", с -> с.дерево(РЯДОМ).дерево(РЯДОМ_СОСЕД).встать(РЯДОМ).вРуку(class_1802.field_8062)), new Пункт("Ты лёг первым", "Ночь, домик, две кровати. Боря ждёт. Кликни правой кнопкой: ляжешь в кровать перед тобой.", "Он ложится и говорит одну фразу, «Пойду спать» не говорит. Ночь пролетит. Встал: через 5–10 секунд одна утренняя фраза.", с -> с.домик(ДОМИК).кровати().ночью().подождиМеня()), new Пункт("Он лёг первым", "Ночь, домик, две кровати. Подожди, пока Боря ляжет. Потом кликни правой кнопкой: ляжешь в кровать перед тобой.", "Он говорит «Пойду спать» и ложится. Ты лёг: больше ничего не говорит. Встал: через 5–10 секунд одна утренняя фраза.", с -> с.домик(ДОМИК).кровати().ночью()), new Пункт("Брёвна, а ты в шахте", "Дома нет, дерево рядом, пещера перед тобой, на запад. Попроси в колесе дерево. Когда он пойдёт рубить, спустись в пещеру шагов на 32, до высоты 43 или ниже, и подожди внизу, пока не срубит: минуту или две. Потом вернись наверх.", "В чат: «Брёвна отдаст, когда вылезешь». Он рубит, а с брёвнами вниз не идёт. Вернулся наверх: подходит, одна фраза про брёвна, отдаёт. Про шахту молчит.", с -> с.деревоНаЗемле(4382, -3106).наМесте(ПЕЩЕРА, 90.0f)), new Пункт("Бьёшь кадавра у Бори за спиной", "В руке меч. Перед тобой кадавр, он стоит и молчит. Дальше Боря, стоит к вам спиной. Ударь кадавра.", "Пока не ударишь, Боря стоит спиной. Ударил: сразу оборачивается на крик.", с -> с.зомбиЗаСпиной(ПОЛЕ_ЗОМБИ.method_10263(), ПОЛЕ_ЗОМБИ.method_10260())), new Пункт("Строишь рядом с Борей", "В руке земля, Боря стоит перед тобой. Поставь блок рядом с ним, потом ещё и ещё. Потом прицелься в клетку, где он стоит, и кликни правой.", "Блок рядом с ним: глядит на него и молча пятится лицом к нему, в присяде. Пятился 3–5 раз: уходит на 8 блоков. Целишься в него: блок не встаёт, он пятится от тебя, и можно ставить. Старых блоков не боится.", с -> с.строишьРядом(ПОЛЕ_ЗОМБИ.method_10263(), ПОЛЕ_ЗОМБИ.method_10260())), new Пункт("Бегай и строй рядом с Борей", "В руке земля, Боря стоит в 5 блоках. Побегай вокруг него, ближе 10 блоков, потом постой. Потом поставь 3 блока подряд, не вплотную к нему, и подожди.", "Бегаешь: смотрит на тебя, 8–15 секунд, потом надоедает. Встал: через 2 секунды отводит глаза. Блок: глядит на него. 3 блока: садится в присяд и смотрит. 4 секунды без блоков: встаёт.", с -> с.бегаешьРядом(ПОЛЕ_ЗОМБИ.method_10263(), ПОЛЕ_ЗОМБИ.method_10260())));
    private static final class_2338 ОСТРОВ = new class_2338(4700, 0, -3150);
    private static final class_2338 ЗАБОР = new class_2338(4630, 0, -3070);
    private static final class_2338 ХОДИШЬ = new class_2338(4620, 0, -3080);
    private static final class_2338 НАВЕС = new class_2338(4640, 0, -3090);
    private static final class_2338 ОЗЕРО = new class_2338(4600, 0, -3150);
    public static final List<Пункт> ВОДА_И_БРЁВНА = List.of(new Пункт("Ты плывёшь, он за тобой", "Ты и Боря на берегу большой воды, «Иди за мной» уже нажата. Плыви на середину и плавай на месте минуту. Потом нырни на дно и всплыви. Потом вылези на другом берегу.", "Помнётся у края, скажет про воду и поплывёт к тебе. Подплыл: стоит на воде рядом и глядит на тебя. Кнопка выключится сама через 30 секунд, а он тебя не бросит. Не тонет. Нырнул: он наверху, не ныряет. Вылез: вылезает и подходит.", с -> с.уОзера(ОЗЕРО.method_10263(), ОЗЕРО.method_10260()).заТобой()), new Пункт("Брёвна: ты на острове за водой", "Ты на острове, вокруг вода. Боря на том берегу, дерево за ним. Попроси в колесе дерево. Жди на острове. Когда он вылезет и встанет договорить про воду, шагни от него на 1–2 блока.", "Несёт брёвна вплавь. Вылез, договорил, подошёл к тебе и отдал с обычной фразой. Про высоту и «не подойти» ни слова.", с -> с.наОстрове(ОСТРОВ.method_10263(), ОСТРОВ.method_10260()).сТопором()), new Пункт("Брёвна: ты за забором", "Вокруг тебя забор, Боря снаружи. Попроси в колесе дерево и стой.", "Приносит, встаёт у забора и через секунду бросает. Фраза без слов про высоту: «Держи, бросаю отсюда!», «Кидаю! Не урони.», «Отсюда докину. Держи!» или «Ловишь? Бросаю!». Посмотри, долетают ли брёвна: бросок низкий, на стенде упирался в забор.", с -> с.заЗабором(ЗАБОР.method_10263(), ЗАБОР.method_10260()).сТопором()), new Пункт("Брёвна: ты ходишь", "Попроси в колесе дерево. Когда он понесёт брёвна и будет в 5 блоках от тебя, иди от него шагом 3 секунды и встань.", "Идёт за тобой и не бросает издали. Встал: подходит и отдаёт с обычной фразой. Про высоту и «не подойти» ни слова.", с -> с.роща(ХОДИШЬ.method_10263() - 14, ХОДИШЬ.method_10260()).бегаешьРядом(ХОДИШЬ.method_10263(), ХОДИШЬ.method_10260()).сТопором()), new Пункт("Строишь над ним", "Идёт дождь, Боря под навесом, в руке земля. 1. Подойди и поставь блоки в пустые клетки навеса вокруг него, над его головой. 2. Потом поставь блок рядом с ним на землю, на уровне его ног.", "На 1: стоит под навесом, не пятится и под дождь не выходит. На 2: глядит на блок и пятится.", с -> с.подНавесом(НАВЕС.method_10263(), НАВЕС.method_10260())));
    public static final List<Пункт> ДРАКА = ПроверкаДрака.ПУНКТЫ;
    static final List<Пункт> СВОИ = ДРАКА;
    private static final List<ВКруге> СЕЙЧАС_ПЕРВЫЙ = Stream.of(Проверка.вКруге("ИД", ПроверкаДомИд.ПУНКТЫ, Set.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26)), Проверка.вКруге("ДВ", ПроверкаДерево.ПУНКТЫ, Set.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14)), Проверка.вКруге("КВ", ПроверкаКамень.ПУНКТЫ, Set.of(Integer.valueOf(3), Integer.valueOf(6))), Проверка.вКруге("МВ", ПроверкаМысли.ПУНКТЫ, Set.of()), Проверка.вКруге("ЛЖ", ПроверкаЛёжа.ПУНКТЫ, Set.of()), Проверка.вКруге("ЖВ", ПроверкаЖелезо.ПУНКТЫ, Set.of())).flatMap(Collection::stream).toList();
    private static final List<ВКруге> СЕЙЧАС_УХОД = Проверка.вКруге("7", ПроверкаБета.УХОД, Set.of(Integer.valueOf(1), Integer.valueOf(2), Integer.valueOf(3), Integer.valueOf(4), Integer.valueOf(5), Integer.valueOf(6), Integer.valueOf(7)));
    private static final List<ВКруге> СЕЙЧАС = Stream.of(Проверка.вставить(ПроверкаВторой.СЕЙЧАС, СЕЙЧАС_ПЕРВЫЙ, "П9").stream(), Проверка.вКруге("РЩ", ПроверкаРоща.ПУНКТЫ, Set.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20)).stream(), Stream.of(Проверка.вКруге("ЗМ", ПроверкаБета21.ЗМ, Set.of()), Проверка.вКруге("МЧ", ПроверкаБета21.МЧ, Set.of()), Проверка.вКруге("НЕ", ПроверкаБета21.НЕ, Set.of())).flatMap(Collection::stream)).flatMap(s -> s).toList();
    private static final List<Ждёт> ЖДЁТ = new ArrayList<Ждёт>();
    private static BoryaEntity боряСцены;
    private static boolean ждётПодключено;
    public static final List<Пункт> ПУНКТЫ;
    static final Set<String> СПРОСЬБОЙ;
    private static final List<String> КРУГ_ДО;

    private Проверка() {
    }

    private static List<ВКруге> вКруге(String пункт, List<Пункт> сцены, Set<Integer> проверено) {
        ArrayList<ВКруге> все = new ArrayList<ВКруге>();
        for (int i = 0; i < сцены.size(); ++i) {
            if (проверено.contains(i + 1)) continue;
            все.add(new ВКруге(пункт + "." + (i + 1), сцены.get(i).имя()));
        }
        return List.copyOf(все);
    }

    public static List<ВКруге> круг() {
        return СЕЙЧАС.stream().filter(в -> ПУНКТЫ.stream().anyMatch(х -> х.имя().equals(в.сцена()))).toList();
    }

    private static List<ВКруге> вставить(List<ВКруге> второй, List<ВКруге> первый, String после) {
        for (int i = 0; i < второй.size(); ++i) {
            if (!второй.get(i).пункт().equals(после)) continue;
            ArrayList<ВКруге> все = new ArrayList<ВКруге>(второй.subList(0, i + 1));
            все.addAll(первый);
            все.addAll(второй.subList(i + 1, второй.size()));
            return List.copyOf(все);
        }
        return Stream.concat(первый.stream(), второй.stream()).toList();
    }

    static void ждать(Predicate<BoryaEntity> когда, Consumer<BoryaEntity> что) {
        ЖДЁТ.add(new Ждёт(когда, что));
    }

    static void через(int тиков, Consumer<BoryaEntity> что) {
        long[] в = new long[]{-1L};
        Проверка.ждать(кто -> {
            long сейчас = кто.method_37908().method_8510();
            if (в[0] < 0L) {
                в[0] = сейчас + (long)тиков;
            }
            return сейчас >= в[0];
        }, что);
    }

    private static void тикЖдёт(MinecraftServer сервер) {
        if (ЖДЁТ.isEmpty() || боряСцены == null || боряСцены.method_31481()) {
            return;
        }
        for (Ждёт ждёт : List.copyOf(ЖДЁТ)) {
            if (!ждёт.когда().test(боряСцены)) continue;
            ЖДЁТ.remove(ждёт);
            ждёт.что().accept(боряСцены);
        }
    }

    public static BoryaEntity поставить(class_3218 мир, class_3222 ты, Пункт пункт) {
        BoryaEntity боря;
        Сцена сцена = new Сцена(мир, ты);
        MinecraftServer сервер = мир.method_8503();
        ЖДЁТ.clear();
        боряСцены = null;
        ПроверкаСписок.вернуть();
        if (!ждётПодключено) {
            ждётПодключено = true;
            ServerTickEvents.END_SERVER_TICK.register(Проверка::тикЖдёт);
            ServerLifecycleEvents.SERVER_STOPPING.register(вышел -> ПроверкаСписок.вернуть());
        }
        сервер.method_30002().method_29199(97000L);
        BoryaProgress.часыСдвинули(сервер.method_30002());
        сервер.method_30002().method_27910(24000, 0, false, false);
        сервер.method_30002().method_8519(0.0f);
        сервер.method_30002().method_8496(0.0f);
        мир.method_8519(0.0f);
        мир.method_8496(0.0f);
        Проверка.погодаТебе(сервер, false);
        ты.method_7336(class_1934.field_9215);
        ты.method_31548().method_5448();
        ты.method_6033(ты.method_6063());
        ты.method_7344().method_7580(20);
        Chops.забыть(ты.method_5667());
        ПроверкаГолод.безПрудов(мир);
        ПроверкаДомИд.безСледов(мир);
        ПроверкаДерево.безСледов(мир);
        ПроверкаРоща.безСледов(мир);
        ПроверкаКамень.безСледов(мир);
        ПроверкаЖелезо.безСледов(мир);
        пункт.ставит().accept(сцена);
        class_238 вокруг = ты.method_5829().method_1014(128.0);
        for (class_1588 злой : мир.method_18467(class_1588.class, вокруг)) {
            злой.method_31472();
        }
        for (class_1542 вещь : мир.method_18467(class_1542.class, вокруг)) {
            вещь.method_31472();
        }
        боряСцены = боря = сцена.новыйБоря();
        if (боря != null && !СПРОСЬБОЙ.contains(пункт.имя())) {
            боря.снаряжение().ужеПросил();
        }
        if (боря != null) {
            боря.шахта().сам().жребий(боря, false);
            боря.шахта().сам().жребийНочи(боря, false);
        }
        McFriend.LOGGER.info("ПРОВЕРКА | поставил «{}», ты {}, Боря {}", new Object[]{пункт.имя(), ты.method_24515().method_23854(), боря == null ? "не появился" : боря.method_24515().method_23854()});
        return боря;
    }

    public static void погодаТебе(MinecraftServer сервер, boolean дождь) {
        class_3324 все = сервер.method_3760();
        все.method_14581((class_2596)new class_2668(дождь ? class_2668.field_25646 : class_2668.field_25647, 0.0f));
        все.method_14581((class_2596)new class_2668(class_2668.field_25652, дождь ? 1.0f : 0.0f));
        все.method_14581((class_2596)new class_2668(class_2668.field_25653, 0.0f));
    }

    public static void клавиша(MinecraftServer сервер, boolean дальше) {
        class_3222 ты = сервер.method_3760().method_14571().stream().findFirst().orElse(null);
        if (ты == null) {
            return;
        }
        class_3218 мир = сервер.method_30002();
        if (мир.method_8412() != 20261031L) {
            ты.method_7353((class_2561)class_2561.method_43470((String)"Это не мир проверки. Выйди в главное меню и нажми клавишу там.").method_27692(class_124.field_1054), false);
            return;
        }
        boolean мусорный = Проверка.мусорный(сервер);
        if (мусорный) {
            // empty if block
        }
        if (!мусорный && Уход.ушёл((class_1937)мир)) {
            ты.method_7353((class_2561)class_2561.method_43470((String)"Боря ушёл из этого мира навсегда: сцены его тут больше не ставят.").method_27692(class_124.field_1054), false);
            return;
        }
        List<Пункт> сцены = мусорный ? ПроверкаБета.УХОД : ПУНКТЫ;
        List<ВКруге> круг = (мусорный ? СЕЙЧАС_УХОД : СЕЙЧАС).stream().filter(в -> сцены.stream().anyMatch(х -> х.имя().equals(в.сцена()))).toList();
        if (круг.isEmpty()) {
            ты.method_7353((class_2561)class_2561.method_43470((String)"Проверять клавишей пока нечего: в тест-листе нет сцен для неё.").method_27692(class_124.field_1054), false);
            return;
        }
        Path файл = сервер.method_27050(class_5218.field_24188).resolve("проверка.txt");
        int номер = Проверка.место(круг, Проверка.прочитать(файл));
        if (дальше) {
            номер = (номер + 1) % круг.size();
        }
        Проверка.записать(файл, круг, номер);
        ВКруге в2 = круг.get(номер);
        Пункт пункт = сцены.stream().filter(х -> х.имя().equals(в2.сцена())).findFirst().orElseThrow();
        if (мусорный) {
            Уход.забытьДляПроверки(мир);
        }
        Проверка.поставить(мир, ты, пункт);
        ты.method_7353((class_2561)class_2561.method_43470((String)("Пункт " + в2.пункт() + ": " + пункт.имя() + " (" + (номер + 1) + " из " + круг.size() + ")")).method_27692(class_124.field_1065), false);
        ты.method_7353((class_2561)class_2561.method_43470((String)("Сделай: " + пункт.сделать())), false);
        ты.method_7353((class_2561)class_2561.method_43470((String)("Должно быть: " + пункт.должно())), false);
        ты.method_7353((class_2561)class_2561.method_43470((String)"Клавиша: ещё раз. Shift и клавиша: следующая.").method_27692(class_124.field_1080), false);
    }

    public static boolean мусорный(MinecraftServer сервер) {
        Path папка = сервер.method_27050(class_5218.field_24188).toAbsolutePath().normalize().getFileName();
        return папка != null && МИР_УХОДА.equals(папка.toString());
    }

    private static List<String> старыйКруг() {
        int i;
        ArrayList<Object> к = new ArrayList<Object>();
        for (i = 35; i <= 39; ++i) {
            к.add("Ш" + i);
        }
        for (i = 1; i <= 9; ++i) {
            к.add("П" + i);
        }
        for (String п : "3.1 3.2 4.1 5.1 5.2 6.1 8.1 8.2 8.3 8.4 8.5 9.1 9.2 9.3 9.4 10.1 10.2 10.3 10.4 11.1 11.2 11.3 11.4 14.1 16.1".split(" ")) {
            к.add(п);
        }
        for (int i2 = 1; i2 <= 34; ++i2) {
            к.add("Ш" + i2);
        }
        return List.copyOf(к);
    }

    public static int место(List<ВКруге> круг, List<String> файл) {
        String сцена = null;
        String пункт = null;
        List<Object> порядок = List.of();
        if (файл.size() == 1 && файл.get(0).trim().matches("\\d+")) {
            int n = Integer.parseInt(файл.get(0).trim());
            String было = n >= 0 && n < КРУГ_ДО.size() ? КРУГ_ДО.get(n) : "?";
            for (int i = 0; !СЕЙЧАС_ПЕРВЫЙ.isEmpty() && i < круг.size(); ++i) {
                if (!круг.get(i).сцена().equals(СЕЙЧАС_ПЕРВЫЙ.get(0).сцена())) continue;
                McFriend.LOGGER.info("ПРОВЕРКА | старое место {} (было {}) — с первой сцены первого чата: {}", new Object[]{n, было, круг.get(i).пункт()});
                return i;
            }
            return 0;
        }
        for (String с : файл) {
            if (с.startsWith("сцена: ")) {
                сцена = с.substring(7).trim();
                continue;
            }
            if (с.startsWith("пункт: ")) {
                пункт = с.substring(7).trim();
                continue;
            }
            if (!с.startsWith("круг: ")) continue;
            порядок = List.of(с.substring(6).trim().split(";"));
        }
        for (int i = 0; сцена != null && i < круг.size(); ++i) {
            if (!круг.get(i).сцена().equals(сцена)) continue;
            return i;
        }
        int откуда = пункт == null ? -1 : порядок.indexOf(пункт);
        for (int шаг = 0; откуда >= 0 && шаг < порядок.size(); ++шаг) {
            String п = (String)порядок.get((откуда + шаг) % порядок.size());
            for (int i = 0; i < круг.size(); ++i) {
                if (!круг.get(i).пункт().equals(п)) continue;
                return i;
            }
        }
        return 0;
    }

    private static List<String> прочитать(Path файл) {
        try {
            return Files.exists(файл, new LinkOption[0]) ? Files.readAllLines(файл, StandardCharsets.UTF_8) : List.of();
        }
        catch (IOException беда) {
            return List.of();
        }
    }

    private static void записать(Path файл, List<ВКруге> круг, int номер) {
        StringBuilder порядок = new StringBuilder();
        for (ВКруге в : круг) {
            порядок.append(порядок.length() == 0 ? "" : ";").append(в.пункт());
        }
        try {
            Files.writeString(файл, (CharSequence)("сцена: " + круг.get(номер).сцена() + "\nпункт: " + круг.get(номер).пункт() + "\nкруг: " + String.valueOf(порядок) + "\n"), StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (IOException беда) {
            McFriend.LOGGER.warn("ПРОВЕРКА | не записал место в круге: {}", (Object)беда.toString());
        }
    }

    static {
        ПУНКТЫ = Stream.of(СВОИ, ПроверкаХодьба.ПУНКТЫ, ПроверкаГолод.ПУНКТЫ, ПроверкаСтройка.ПУНКТЫ, ПроверкаДрака.ПОСЛЕ, ПроверкаДрака.РЕПЛИКИ, ПроверкаГолод.ПОСЛЕ, ПроверкаГолод.РЕПЛИКИ, ПроверкаСписок.ПУНКТЫ, ПроверкаДрака.ЗА_СПИНУ, ПроверкаДрака.ПОМОЩЬ, ПроверкаВторой.ПУНКТЫ, ПроверкаГолод.ПУНКТ_49_50, ПроверкаДеревня.ПУНКТЫ, ПроверкаГолод.ПУНКТ_52, ПроверкаГолод.ПУНКТ_22, ПроверкаГолод.ПУНКТ_23, ПроверкаДрака.ОГОНЬ, ПроверкаДрака.СИЛА, ПроверкаДрака.ТОЛПА, ПроверкаПодарки.ПУНКТЫ, ПроверкаЕда.ПУНКТЫ, ПроверкаПодарокМусор.ПУНКТЫ, ПроверкаДрака.БЕТА_16, ПроверкаБета.ПУНКТЫ, ПроверкаИнвентарь.ПУНКТЫ, ПроверкаДрака.БЕТА_2, ПроверкаДрака.БЕТА_2_БЕДЫ, ПроверкаДомИд.ПУНКТЫ, ПроверкаДерево.ПУНКТЫ, ПроверкаРоща.ПУНКТЫ, ПроверкаКамень.ПУНКТЫ, ПроверкаМысли.ПУНКТЫ, ПроверкаЛёжа.ПУНКТЫ, ПроверкаБета21.ЗМ, ПроверкаБета21.МЧ, ПроверкаБета21.НЕ, ПроверкаЖелезо.ПУНКТЫ).flatMap(Collection::stream).toList();
        СПРОСЬБОЙ = Set.of("Драка: просит меч", "Драка: меч", "Не просит через стену", "Шахта: тоннель, просит меч");
        КРУГ_ДО = Проверка.старыйКруг();
    }

    public record ВКруге(String пункт, String сцена) {
    }

    public record Пункт(String имя, String сделать, String должно, Consumer<Сцена> ставит) {
    }

    private record Ждёт(Predicate<BoryaEntity> когда, Consumer<BoryaEntity> что) {
    }

    public static final class Сцена {
        public final class_3218 мир;
        public final class_3222 ты;
        private BoryaEntity боря;
        private boolean заТобой;
        private class_2338 боряВ;
        private boolean держать;
        private class_2338 кроватьБори;
        private class_2338 домикВ;
        private HomeMemory.Дом домБори;
        private Consumer<BoryaEntity> потом;
        private boolean сТопором;

        Сцена(class_3218 мир, class_3222 ты) {
            this.мир = мир;
            this.ты = ты;
        }

        public Сцена дерево(class_2338 низ) {
            this.куски(низ, 1);
            if (!this.целое(низ)) {
                for (class_2338 p : class_2338.method_10097((class_2338)низ.method_10069(-5, 0, -5), (class_2338)низ.method_10069(5, 14, 5))) {
                    class_2680 блок = this.мир.method_8320(p);
                    if (!Trees.бревно(блок) && !блок.method_26164(class_3481.field_15503) && !блок.method_26164(class_3481.field_15462)) continue;
                    this.мир.method_8652(p, class_2246.field_10124.method_9564(), 2);
                }
                ((class_2975)this.мир.method_30349().method_30530(class_7924.field_41239).method_31140(class_6808.field_35905)).method_12862((class_5281)this.мир, this.мир.method_14178().method_12129(), class_5819.method_43049((long)низ.method_10063()), низ);
                McFriend.LOGGER.info("ПРОВЕРКА | дерево {} выросло заново", (Object)низ.method_23854());
            }
            return this;
        }

        public Сцена деревоНаЗемле(int x, int z) {
            this.куски(new class_2338(x, 0, z), 1);
            int y = this.мир.method_14178().method_12129().method_16397(x, z, class_2902.class_2903.field_13195, (class_5539)this.мир, this.мир.method_14178().method_41248());
            return this.дерево(new class_2338(x, y, z));
        }

        public Сцена встать(class_2338 низ) {
            this.куски(низ, 2);
            int x = низ.method_10263() + 3;
            int z = низ.method_10260();
            double y = this.мир.method_8624(class_2902.class_2903.field_13203, x, z);
            this.ты.method_14251(this.мир, (double)x + 0.5, y, (double)z + 0.5, 90.0f, 10.0f);
            this.ты.method_18799(class_243.field_1353);
            this.ты.method_38785();
            return this;
        }

        public Сцена коробка(class_2338 центр) {
            int dx;
            this.куски(центр, 2);
            this.безЗверей(центр);
            int x = центр.method_10263();
            int z = центр.method_10260();
            int y = центр.method_10264();
            Placed отметки = Placed.of(this.мир);
            for (dx = -2; dx <= 2; ++dx) {
                for (int dz = -2; dz <= 2; ++dz) {
                    for (int h = y - 1; h <= y + 3; ++h) {
                        boolean стена = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                        boolean дырка = dx == 2 && dz == 0 && (h == y || h == y + 1);
                        boolean пусто = дырка || !стена && h >= y && h < y + 3;
                        class_2338 где = new class_2338(x + dx, h, z + dz);
                        this.мир.method_8652(где, пусто ? class_2246.field_10124.method_9564() : class_2246.field_10566.method_9564(), 3);
                        if (пусто) continue;
                        отметки.отметить(где);
                    }
                }
            }
            for (dx = 3; dx <= 4; ++dx) {
                this.мир.method_8652(new class_2338(x + dx, y - 1, z), class_2246.field_10566.method_9564(), 3);
                for (int h = y; h <= y + 1; ++h) {
                    this.мир.method_8652(new class_2338(x + dx, h, z), class_2246.field_10124.method_9564(), 3);
                }
            }
            this.ты.method_14251(this.мир, (double)x + 4.5, (double)y, (double)z + 0.5, 90.0f, 39.0f);
            this.ты.method_18799(class_243.field_1353);
            this.ты.method_38785();
            this.ты.method_31548().method_5447(this.ты.method_31548().field_7545, new class_1799((class_1935)class_1802.field_8831, 16));
            this.боряВ = new class_2338(x, y, z);
            this.держать = true;
            return this;
        }

        public Сцена яма(class_2338 центр) {
            this.куски(центр, 2);
            this.безЗверей(центр);
            int x = центр.method_10263();
            int z = центр.method_10260();
            int y = центр.method_10264();
            for (int dx = -3; dx <= 3; ++dx) {
                for (int dz = -3; dz <= 3; ++dz) {
                    for (int h = y - 4; h <= y + 4; ++h) {
                        boolean яма;
                        boolean bl = яма = dx == 0 && dz == 0 && (h == y - 1 || h == y - 2);
                        class_2248 что = h >= y || яма ? class_2246.field_10124 : (h == y - 1 ? class_2246.field_10219 : class_2246.field_10566);
                        this.мир.method_8652(new class_2338(x + dx, h, z + dz), что.method_9564(), 3);
                    }
                }
            }
            class_2338 край = new class_2338(x - 1, y, z);
            this.мир.method_8652(край, class_2246.field_10566.method_9564(), 3);
            Placed.of(this.мир).отметить(край);
            this.ты.method_14251(this.мир, (double)x + 2.5, (double)y, (double)z + 0.5, 90.0f, 24.0f);
            this.ты.method_18799(class_243.field_1353);
            this.ты.method_38785();
            this.ты.method_31548().method_5447(this.ты.method_31548().field_7545, new class_1799((class_1935)class_1802.field_8831, 16));
            this.боряВ = new class_2338(x, y - 2, z);
            this.держать = true;
            return this;
        }

        public Сцена вРуку(class_1792 что) {
            this.ты.method_31548().method_5447(this.ты.method_31548().field_7545, new class_1799((class_1935)что));
            return this;
        }

        public Сцена ночью() {
            this.мир.method_8503().method_30002().method_29199(110000L);
            BoryaProgress.часыСдвинули(this.мир.method_8503().method_30002());
            return this;
        }

        public Сцена подождиМеня() {
            this.держать = true;
            return this;
        }

        public Сцена кровати() {
            int x = this.домикВ.method_10263();
            int y = this.домикВ.method_10264();
            int z = this.домикВ.method_10260();
            this.поставитьКровать(x - 1, y, z);
            this.поставитьКровать(x + 1, y, z);
            this.кроватьБори = new class_2338(x + 1, y, z - 1);
            this.боряВ = new class_2338(x, y, z);
            this.ты.method_14251(this.мир, (double)x + 0.5, (double)y, (double)z + 1.5, 135.0f, 43.0f);
            this.ты.method_18799(class_243.field_1353);
            this.ты.method_38785();
            return this;
        }

        private void поставитьКровать(int x, int y, int z) {
            class_2680 кровать = (class_2680)class_2246.field_10069.method_9564().method_11657((class_2769)class_2244.field_11177, (Comparable)class_2350.field_11043);
            this.мир.method_8652(new class_2338(x, y, z), (class_2680)кровать.method_11657((class_2769)class_2244.field_9967, (Comparable)class_2742.field_12557), 2);
            this.мир.method_8652(new class_2338(x, y, z - 1), (class_2680)кровать.method_11657((class_2769)class_2244.field_9967, (Comparable)class_2742.field_12560), 2);
        }

        public Сцена заТобой() {
            this.заТобой = true;
            return this;
        }

        private void безЗверей(class_2338 центр) {
            for (class_1429 зверь : this.мир.method_18467(class_1429.class, new class_238(центр).method_1014(10.0))) {
                зверь.method_31472();
            }
        }

        private void куски(class_2338 где, int радиус) {
            for (int dx = -радиус; dx <= радиус; ++dx) {
                for (int dz = -радиус; dz <= радиус; ++dz) {
                    this.мир.method_8497((где.method_10263() >> 4) + dx, (где.method_10260() >> 4) + dz);
                }
            }
        }

        private boolean целое(class_2338 низ) {
            for (int y = 0; y < 4; ++y) {
                if (Trees.бревно(this.мир.method_8320(низ.method_10086(y)))) continue;
                return false;
            }
            int листьев = 0;
            for (class_2338 p : class_2338.method_10097((class_2338)низ.method_10069(-3, 2, -3), (class_2338)низ.method_10069(3, 9, 3))) {
                if (!Trees.живаяЛиства(this.мир.method_8320(p))) continue;
                ++листьев;
            }
            return листьев >= 10;
        }

        public Сцена наМесте(class_2338 где, float поворот) {
            this.куски(где, 3);
            this.ты.method_14251(this.мир, (double)где.method_10263() + 0.5, (double)где.method_10264(), (double)где.method_10260() + 0.5, поворот, 10.0f);
            this.ты.method_18799(class_243.field_1353);
            this.ты.method_38785();
            return this;
        }

        public Сцена зомбиЗаСпиной(int x, int z) {
            this.куски(new class_2338(x, 0, z), 3);
            int y = this.мир.method_8624(class_2902.class_2903.field_13203, x, z);
            this.безЗверей(new class_2338(x - 6, y, z));
            this.наМесте(new class_2338(x, y, z), 90.0f);
            this.вРуку(class_1802.field_8371);
            this.держать = true;
            return this.потом(боря -> {
                боря.method_5859((double)(x - 12) + 0.5, this.мир.method_8624(class_2902.class_2903.field_13203, x - 12, z), (double)z + 0.5);
                боря.method_36456(90.0f);
                боря.method_5636(90.0f);
                боря.method_5847(90.0f);
                class_1576 кадавр = (class_1576)class_1299.field_6071.method_5883((class_1937)this.мир);
                кадавр.method_5808((double)(x - 2) + 0.5, (double)this.мир.method_8624(class_2902.class_2903.field_13203, x - 2, z), (double)z + 0.5, -90.0f, 0.0f);
                кадавр.method_5977(true);
                кадавр.method_5971();
                кадавр.field_6191 = -2400;
                боря.method_5780("mcfriend.без_драки");
                this.мир.method_8649((class_1297)кадавр);
            });
        }

        public Сцена бегаешьРядом(int x, int z) {
            this.куски(new class_2338(x, 0, z), 3);
            int y = this.мир.method_8624(class_2902.class_2903.field_13203, x, z);
            this.безЗверей(new class_2338(x - 5, y, z));
            this.наМесте(new class_2338(x, y, z), 90.0f);
            this.ты.method_31548().method_5447(this.ты.method_31548().field_7545, new class_1799((class_1935)class_1802.field_8831, 64));
            return this.потом(боря -> боря.method_5859((double)(x - 5) + 0.5, this.мир.method_8624(class_2902.class_2903.field_13203, x - 5, z), (double)z + 0.5));
        }

        public Сцена наОстрове(int x, int z) {
            this.куски(new class_2338(x, 0, z), 3);
            int y = this.рельеф(x, z);
            for (int dx = -11; dx <= 11; ++dx) {
                for (int dz = -11; dz <= 11; ++dz) {
                    int даль = Math.max(Math.abs(dx), Math.abs(dz));
                    for (int h = y - 3; h <= y + 10; ++h) {
                        boolean вода = h >= y - 2 && h < y && даль >= 4 && даль <= 8;
                        this.мир.method_8652(new class_2338(x + dx, h, z + dz), вода ? class_2246.field_10382.method_9564() : (h < y ? class_2246.field_10340.method_9564() : class_2246.field_10124.method_9564()), 2);
                    }
                }
            }
            this.деревоНаЗемле(x, z - 15);
            this.деревоНаЗемле(x - 7, z - 15);
            this.деревоНаЗемле(x + 7, z - 15);
            this.деревоНаЗемле(x, z - 21);
            this.безЗверей(new class_2338(x, y, z));
            this.наМесте(new class_2338(x, y, z), 180.0f);
            return this.потом(боря -> боря.method_5859((double)x + 0.5, y, (double)(z - 10) + 0.5));
        }

        public Сцена уОзера(int x, int z) {
            this.куски(new class_2338(x, 0, z), 3);
            int y = this.рельеф(x, z);
            for (int dx = -22; dx <= 22; ++dx) {
                for (int dz = -22; dz <= 22; ++dz) {
                    boolean озеро = Math.max(Math.abs(dx), Math.abs(dz)) <= 18;
                    for (int h = y - 6; h <= y + 10; ++h) {
                        boolean вода = озеро && h >= y - 5 && h < y;
                        this.мир.method_8652(new class_2338(x + dx, h, z + dz), вода ? class_2246.field_10382.method_9564() : (h < y ? class_2246.field_10340.method_9564() : class_2246.field_10124.method_9564()), 2);
                    }
                }
            }
            this.безЗверей(new class_2338(x, y, z));
            this.наМесте(new class_2338(x, y, z - 20), 0.0f);
            return this.потом(боря -> боря.method_5859((double)(x + 3) + 0.5, y, (double)(z - 20) + 0.5));
        }

        public Сцена когда(Predicate<BoryaEntity> когда, Consumer<BoryaEntity> что) {
            Проверка.ждать(когда, что);
            return this;
        }

        public Сцена через(int тиков, Consumer<BoryaEntity> что) {
            Проверка.через(тиков, что);
            return this;
        }

        public Сцена поле(int x, int z, int даль) {
            this.куски(new class_2338(x, 0, z), 3);
            int y = this.мир.method_8624(class_2902.class_2903.field_13203, x, z);
            this.безЗверей(new class_2338(x - даль, y, z));
            this.наМесте(new class_2338(x, y, z), 90.0f);
            return this.потом(боря -> боря.method_5859((double)(x - даль) + 0.5, this.мир.method_8624(class_2902.class_2903.field_13203, x - даль, z), (double)z + 0.5));
        }

        public Сцена подНавесом(int x, int z) {
            int dz;
            int dx;
            this.куски(new class_2338(x, 0, z), 3);
            int y = this.рельеф(x, z);
            for (dx = -6; dx <= 6; ++dx) {
                for (dz = -6; dz <= 6; ++dz) {
                    this.мир.method_8652(new class_2338(x + dx, y - 1, z + dz), class_2246.field_10340.method_9564(), 2);
                    for (int h = y; h <= y + 6; ++h) {
                        this.мир.method_8652(new class_2338(x + dx, h, z + dz), class_2246.field_10124.method_9564(), 2);
                    }
                }
            }
            for (dx = -3; dx <= 3; ++dx) {
                for (dz = -3; dz <= 3; ++dz) {
                    int даль = Math.max(Math.abs(dx), Math.abs(dz));
                    if (даль <= 1 || даль == 3) {
                        this.мир.method_8652(new class_2338(x + dx, y + 2, z + dz), class_2246.field_10161.method_9564(), 2);
                    }
                    if (Math.abs(dx) != 3 || Math.abs(dz) != 3) continue;
                    this.мир.method_8652(new class_2338(x + dx, y, z + dz), class_2246.field_10431.method_9564(), 2);
                    this.мир.method_8652(new class_2338(x + dx, y + 1, z + dz), class_2246.field_10431.method_9564(), 2);
                }
            }
            this.безЗверей(new class_2338(x, y, z));
            this.наМесте(new class_2338(x + 5, y, z), 90.0f);
            this.ты.method_31548().method_5447(this.ты.method_31548().field_7545, new class_1799((class_1935)class_1802.field_8831, 64));
            this.мир.method_8503().method_30002().method_27910(0, 24000, true, false);
            return this.потом(боря -> боря.method_5859((double)x + 0.5, y, (double)z + 0.5));
        }

        public Сцена заЗабором(int x, int z) {
            int dz;
            int dx;
            this.куски(new class_2338(x, 0, z), 3);
            int y = this.рельеф(x, z);
            for (dx = -6; dx <= 6; ++dx) {
                for (dz = -6; dz <= 6; ++dz) {
                    this.мир.method_8652(new class_2338(x + dx, y - 1, z + dz), class_2246.field_10340.method_9564(), 2);
                    for (int h = y; h <= y + 6; ++h) {
                        this.мир.method_8652(new class_2338(x + dx, h, z + dz), class_2246.field_10124.method_9564(), 2);
                    }
                }
            }
            for (dx = -3; dx <= 3; ++dx) {
                for (dz = -3; dz <= 3; ++dz) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != 3) continue;
                    this.мир.method_8652(new class_2338(x + dx, y, z + dz), class_2246.field_10620.method_9564(), 3);
                }
            }
            this.роща(x - 14, z);
            this.безЗверей(new class_2338(x, y, z));
            this.наМесте(new class_2338(x, y, z), 90.0f);
            return this.потом(боря -> боря.method_5859((double)(x - 6) + 0.5, y, (double)z + 0.5));
        }

        public Сцена роща(int x, int z) {
            this.деревоНаЗемле(x, z);
            this.деревоНаЗемле(x, z + 7);
            this.деревоНаЗемле(x, z - 7);
            return this.деревоНаЗемле(x - 6, z);
        }

        private int рельеф(int x, int z) {
            return this.мир.method_14178().method_12129().method_16397(x, z, class_2902.class_2903.field_13195, (class_5539)this.мир, this.мир.method_14178().method_41248());
        }

        public Сцена строишьРядом(int x, int z) {
            this.куски(new class_2338(x, 0, z), 3);
            int y = this.мир.method_8624(class_2902.class_2903.field_13203, x, z);
            this.безЗверей(new class_2338(x - 3, y, z));
            this.наМесте(new class_2338(x, y, z), 90.0f);
            this.ты.method_31548().method_5447(this.ты.method_31548().field_7545, new class_1799((class_1935)class_1802.field_8831, 64));
            return this.потом(боря -> боря.method_5859((double)(x - 3) + 0.5, this.мир.method_8624(class_2902.class_2903.field_13203, x - 3, z), (double)z + 0.5));
        }

        public Сцена домик(class_2338 где) {
            return this.домик(где, 2, false);
        }

        public Сцена домик(class_2338 где, int r, boolean окна) {
            int h;
            int dz;
            int dx;
            this.куски(где, 3);
            int x = где.method_10263();
            int z = где.method_10260();
            int y = this.мир.method_14178().method_12129().method_16397(x, z, class_2902.class_2903.field_13195, (class_5539)this.мир, this.мир.method_14178().method_41248());
            class_2680 доска = class_2246.field_10161.method_9564();
            for (dx = -r - 1; dx <= r + 1; ++dx) {
                for (dz = -r - 1; dz <= r + 2; ++dz) {
                    for (h = 0; h <= 10; ++h) {
                        this.мир.method_8652(new class_2338(x + dx, y + h, z + dz), class_2246.field_10124.method_9564(), 2);
                    }
                    this.мир.method_8652(new class_2338(x + dx, y - 1, z + dz), class_2246.field_10445.method_9564(), 2);
                }
            }
            for (dx = -r; dx <= r; ++dx) {
                for (dz = -r; dz <= r; ++dz) {
                    this.мир.method_8652(new class_2338(x + dx, y + 4, z + dz), доска, 2);
                    for (h = 0; h < 4 && (Math.abs(dx) == r || Math.abs(dz) == r); ++h) {
                        boolean стекло = !(!окна || h != 1 && h != 2 || Math.abs(dx) == r && Math.abs(dz) == r);
                        this.мир.method_8652(new class_2338(x + dx, y + h, z + dz), стекло ? class_2246.field_10033.method_9564() : доска, 2);
                    }
                }
            }
            class_2680 дверь = (class_2680)class_2246.field_10149.method_9564().method_11657((class_2769)class_2323.field_10938, (Comparable)class_2350.field_11035);
            this.мир.method_8652(new class_2338(x, y, z + r), (class_2680)дверь.method_11657((class_2769)class_2323.field_10946, (Comparable)class_2756.field_12607), 2);
            this.мир.method_8652(new class_2338(x, y + 1, z + r), (class_2680)дверь.method_11657((class_2769)class_2323.field_10946, (Comparable)class_2756.field_12609), 2);
            this.домБори = new HomeMemory.Дом((double)x + 0.5, (double)z + 0.5, y, y + 4, new float[]{x - r, x + r + 1, x + r + 1, x - r}, new float[]{z - r, z - r, z + r + 1, z + r + 1}, HomeGuess.Ступень.ДОМ, 0.9, false, 0L, this.ты.method_5667());
            this.домикВ = new class_2338(x, y, z);
            return this;
        }

        public Сцена потом(Consumer<BoryaEntity> что) {
            this.потом = что;
            return this;
        }

        public Сцена сТопором() {
            this.сТопором = true;
            return this;
        }

        private BoryaEntity новыйБоря() {
            for (class_3218 уровень : this.мир.method_8503().method_3738()) {
                for (BoryaEntity старый : уровень.method_18198(ModEntities.BORYA, кто -> true)) {
                    старый.method_31472();
                }
            }
            this.боря = Появление.появиться(this.ты);
            if (this.боря != null && this.домБори != null) {
                this.боря.дом().поставить(this.домБори);
            }
            if (this.боря != null && this.потом != null) {
                this.потом.accept(this.боря);
            }
            if (this.боря != null && this.сТопором) {
                this.боря.bag().method_5447(0, new class_1799((class_1935)class_1802.field_8406));
            }
            if (this.боря != null && this.кроватьБори != null) {
                this.боря.кровать().назначить(this.боря, this.кроватьБори);
            }
            if (this.боря != null && this.заТобой) {
                this.боря.flip("ходить за мной", true);
            }
            if (this.боря != null && this.боряВ != null) {
                this.боря.method_5859((double)this.боряВ.method_10263() + 0.5, this.боряВ.method_10264(), (double)this.боряВ.method_10260() + 0.5);
            }
            if (this.боря != null && this.держать) {
                Замурован.держать(this.боря);
            }
            return this.боря;
        }
    }
}

