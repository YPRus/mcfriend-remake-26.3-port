/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.mind.Settings;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Grumble;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.Вернуть;
import net.donila.friend.task.ДержитРыбу;
import net.donila.friend.task.Инструмент;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Получил;
import net.donila.friend.task.Уступает;
import net.donila.friend.task.Цветы;
import net.donila.friend.wood.Request;
import net.minecraft.class_124;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1277;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1831;
import net.minecraft.class_1834;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3489;
import net.minecraft.class_7225;

public final class Инструменты {
    public static final long ПЕРЕРЫВ = 1200L;
    static final int ВМЕСТЕ = 30;
    static final int СОБРАТЬ = 12;
    static final int ЖДЁТ_РУКИ = 60;
    static final double ПОЧТИ = 0.1;
    static final double ЗЛЫЕ_БЛИЖЕ = 16.0;
    private final List<Подарок> ждут = new ArrayList<Подарок>();
    private final List<class_1799> некуда = new ArrayList<class_1799>();
    private final List<class_1799> послеЗагрузки = new ArrayList<class_1799>();
    private class_2499 сырые;
    private final Map<Род, Long> фразаВ = new EnumMap<Род, Long>(Род.class);
    private class_7225.class_7874 реестры;
    static final int ЗАНЯТ_НЕДАВНО = 200;
    private long занятВ = -4611686018427387904L;
    public static volatile String последняяПодсказка;

    public static Род род(class_1799 s) {
        if (s.method_7960()) {
            return null;
        }
        if (s.method_31573(class_3489.field_42614)) {
            return Род.КИРКА;
        }
        if (s.method_31573(class_3489.field_42612)) {
            return Род.ТОПОР;
        }
        if (s.method_31573(class_3489.field_42615)) {
            return Род.ЛОПАТА;
        }
        if (s.method_31573(class_3489.field_42613)) {
            return Род.МОТЫГА;
        }
        return s.method_31574(class_1802.field_8378) ? Род.УДОЧКА : null;
    }

    public static boolean судить(BoryaEntity who, class_1799 s) {
        Род р = Инструменты.род(s);
        return р != null && (р != Род.ТОПОР || !Инструменты.ждётТопор(who));
    }

    static boolean ждётТопор(BoryaEntity who) {
        Request р = who.дрова();
        return р != null && р.шаг == Request.Шаг.ТОПОР && "топор".equals(р.вопрос);
    }

    static boolean молча(BoryaEntity who) {
        return Цветы.беда(who) || who.враги().рядом(who, 16.0);
    }

    boolean свободен(BoryaEntity who) {
        return !(!Цветы.свободен(who) && !Follow.самСтоит(who) || who.tasks().current() instanceof Блоки || who.tasks().current() instanceof Pickup && who.method_37908().method_8510() - this.занятВ <= 200L);
    }

    private void делоЗапомнить(BoryaEntity who) {
        Task дело = who.tasks().current();
        if (дело == null || Цветы.свободен(who) && !(дело instanceof Блоки) || дело instanceof Pickup || дело instanceof Инструмент || дело instanceof Получил || дело instanceof Вернуть || дело instanceof ДержитРыбу || дело instanceof Follow || Инструменты.переждать(who) || Инструменты.молча(who)) {
            return;
        }
        this.занятВ = who.method_37908().method_8510();
    }

    private static boolean наХоду(BoryaEntity who) {
        return who.tasks().current() instanceof Follow && !Follow.стоитСТобой(who);
    }

    private static boolean переждать(BoryaEntity who) {
        Task дело = who.tasks().current();
        return дело instanceof Grumble || дело instanceof Уступает;
    }

    private boolean наПерерыве(Род род, long сейчас) {
        Long было = this.фразаВ.get((Object)род);
        return было != null && сейчас - было < 1200L;
    }

    public void безПерерыва() {
        this.фразаВ.clear();
    }

    public void подобрал(BoryaEntity who, Drops.Taken взято) {
        Род род = Инструменты.род(взято.what());
        if (род == null || взято.from() == null || Инструменты.ждётТопор(who)) {
            return;
        }
        long сейчас = who.method_37908().method_8510();
        this.ждут.add(new Подарок(взято.what().method_46651(1), род, взято.from(), сейчас - (long)взято.возраст(), сейчас, false));
        McFriend.LOGGER.info("Боря: инструмент {} от тебя — поднял", (Object)взято.what().method_7909());
    }

    public void тик(BoryaEntity who) {
        this.реестры = who.method_56673();
        if (this.сырые != null) {
            for (int i = 0; i < this.сырые.size(); ++i) {
                class_1799.method_57360((class_7225.class_7874)this.реестры, (class_2520)this.сырые.method_10602(i)).ifPresent(this.послеЗагрузки::add);
            }
            this.сырые = null;
        }
        if (!this.послеЗагрузки.isEmpty()) {
            class_1657 ты = who.method_37908().method_18460((class_1297)who, 32.0);
            for (class_1799 s : this.послеЗагрузки) {
                Toss.подНоги((class_1309)who, s, ты != null ? ты.method_19538() : who.method_19538());
            }
            McFriend.LOGGER.info("Боря: инструменты — вышел из игры, не кинув {} шт., кинул сейчас", (Object)this.послеЗагрузки.size());
            this.послеЗагрузки.clear();
        }
        this.делоЗапомнить(who);
        if (who.field_6012 % 10 == 5) {
            this.некудаИскать(who);
        }
        if (this.ждут.isEmpty() || who.tasks().current() instanceof Инструмент) {
            return;
        }
        long сейчас = who.method_37908().method_8510();
        Подарок первый = this.ждут.get(0);
        if (Инструменты.молча(who)) {
            this.безРуки(who, Режим.МОЛЧА);
            return;
        }
        if (this.всеНаПерерыве(сейчас)) {
            this.безРуки(who, Режим.БЕЗ_РУКИ);
            return;
        }
        if (this.свободен(who) || Инструменты.переждать(who)) {
            if (сейчас - первый.взял() > 60L) {
                this.безРуки(who, Режим.БЕЗ_РУКИ);
            }
            return;
        }
        if (сейчас - первый.взял() >= 12L) {
            this.безРуки(who, Инструменты.наХоду(who) ? Режим.НА_ХОДУ : Режим.ЗАНЯТ);
        }
    }

    boolean ждётРуку(BoryaEntity who) {
        if (this.ждут.isEmpty() || Инструменты.молча(who) || Инструменты.ждётТопор(who)) {
            return false;
        }
        long сейчас = who.method_37908().method_8510();
        return сейчас - this.ждут.get(0).взял() <= 60L && !this.всеНаПерерыве(сейчас);
    }

    private boolean всеНаПерерыве(long сейчас) {
        for (Подарок п : this.пачка()) {
            if (this.наПерерыве(п.род(), сейчас)) continue;
            return false;
        }
        return true;
    }

    private List<Подарок> пачка() {
        Подарок первый = this.ждут.get(0);
        ArrayList<Подарок> пачка = new ArrayList<Подарок>();
        for (Подарок п : this.ждут) {
            if (Math.abs(п.брошен() - первый.брошен()) > 30L) continue;
            пачка.add(п);
        }
        return пачка;
    }

    void безРуки(BoryaEntity who, Режим режим) {
        Выбор выбор = this.выбрать(who, режим);
        if (выбор == null) {
            this.ждут.clear();
            return;
        }
        this.принять(who, выбор, режим);
        this.кинуть(who, выбор);
        if (выбор.вид() != null) {
            who.ответить(выбор.вид(), выбор.от(), выбор.метки());
        }
    }

    private void некудаИскать(BoryaEntity who) {
        if (Инструменты.ждётТопор(who) || Инструменты.молча(who)) {
            return;
        }
        long сейчас = who.method_37908().method_8510();
        double рука = Settings.get().pickupReach();
        for (class_1542 e : who.method_37908().method_8390(class_1542.class, who.method_5829().method_1009(рука, 0.5, рука), в -> в.method_5805() && Drops.ОТЛЕЖАВШЕЕСЯ.test((class_1542)в) && Drops.notFrom((class_1297)who).test((class_1542)в) && в.method_24921() instanceof class_1657 && Инструменты.род(в.method_6983()) != null && !who.цветокМусор((class_1542)в))) {
            class_1277 мешок;
            class_1799 лежит = e.method_6983();
            Род род = Инструменты.род(лежит);
            class_1263 class_12632 = who.bag();
            boolean влезет = !(class_12632 instanceof class_1277) || (мешок = (class_1277)class_12632).method_27070(лежит);
            if (влезет || this.наПерерыве(род, сейчас) || !((class_12632 = e.method_24921()) instanceof class_1657)) continue;
            class_1657 от = (class_1657)class_12632;
            class_1799 взял = лежит.method_7972();
            who.method_6103((class_1297)e, взял.method_7947());
            e.method_31472();
            this.некуда.add(взял);
            this.ждут.add(new Подарок(взял, род, от, сейчас - (long)e.method_6985(), сейчас, true));
            McFriend.LOGGER.info("Боря: инструмент {} от тебя — класть некуда, мешок полон: подержу и верну", (Object)взял.method_7909());
        }
    }

    private static List<class_1799> есть(BoryaEntity who, Род род) {
        ArrayList<class_1799> все = new ArrayList<class_1799>();
        if (Инструменты.род(who.method_6047()) == род) {
            все.add(who.method_6047());
        }
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            class_1799 s = who.bag().method_5438(i);
            if (Инструменты.род(s) != род) continue;
            все.add(s);
        }
        return все;
    }

    private static int вес(class_1799 s) {
        return МешокБори.весИнструмента(s);
    }

    static boolean почти(class_1799 s) {
        return s.method_7963() && s.method_7936() > 0 && (double)(s.method_7936() - s.method_7919()) < 0.1 * (double)s.method_7936();
    }

    Выбор выбрать(BoryaEntity who, Режим режим) {
        if (this.ждут.isEmpty()) {
            return null;
        }
        long сейчас = who.method_37908().method_8510();
        List<Подарок> пачка = this.пачка();
        EnumMap<Род, List> было = new EnumMap<Род, List>(Род.class);
        IdentityHashMap<Подарок, class_1799> чьё = new IdentityHashMap<Подарок, class_1799>();
        Set поднято = Collections.newSetFromMap(new IdentityHashMap());
        block0: for (Подарок п : пачка) {
            if (п.некуда()) {
                for (class_1799 s : this.некуда) {
                    if (s != п.что()) continue;
                    чьё.put(п, s);
                }
                continue;
            }
            for (class_1799 s : было.computeIfAbsent(п.род(), р -> Инструменты.есть(who, р))) {
                if (поднято.contains(s) || !class_1799.method_31577((class_1799)s, (class_1799)п.что())) continue;
                поднято.add(s);
                чьё.put(п, s);
                continue block0;
            }
        }
        for (List все : было.values()) {
            все.removeIf(поднято::contains);
        }
        IdentityHashMap<Подарок, Итог> итоги = new IdentityHashMap<Подарок, Итог>();
        ArrayList<Возврат> обратно = new ArrayList<Возврат>();
        ArrayList<class_1799> неПоСилам = new ArrayList<class_1799>();
        StringBuilder словами = new StringBuilder();
        for (Подарок п : пачка) {
            Итог итог;
            class_1799 s = (class_1799)чьё.get(п);
            if (s == null) continue;
            if (п.род() == Род.УДОЧКА) {
                итог = Итог.УДОЧКА;
            } else if (!МешокБори.поСилам(s)) {
                итог = Итог.НЕ_ПО_СИЛАМ;
                неПоСилам.add(s);
            } else if (п.некуда()) {
                итог = Итог.НЕКУДА;
            } else {
                List свои = (List)было.get((Object)п.род());
                свои.sort(Comparator.comparingInt(Инструменты::вес).reversed());
                int n = свои.size();
                int в2 = Инструменты.вес(s);
                итог = n == 0 ? Итог.СПАСИБО : (в2 > Инструменты.вес((class_1799)свои.get(0)) ? Итог.ЛУЧШЕ_В_ДЕЛЕ : (n == 1 ? Итог.ЗАПАС : (в2 > Инструменты.вес((class_1799)свои.get(1)) ? Итог.ЛУЧШЕ_ЗАПАСНОГО : Итог.ТРЕТИЙ)));
                if (итог == Итог.ТРЕТИЙ) {
                    обратно.add(new Возврат(s, false));
                } else {
                    if (n >= 2) {
                        int худший;
                        for (худший = n - 1; худший >= 0 && КиркаХозяйки.она((class_1799)свои.get(худший)); --худший) {
                        }
                        if (худший >= 0) {
                            обратно.add(new Возврат((class_1799)свои.remove(худший), false));
                        }
                    }
                    свои.add(s);
                }
            }
            if (итог == Итог.УДОЧКА || итог == Итог.НЕ_ПО_СИЛАМ || итог == Итог.НЕКУДА) {
                обратно.add(new Возврат(s, п.некуда()));
            }
            итоги.put(п, итог);
            словами.append(s.method_7909()).append(' ').append((Object)итог).append(this.наПерерыве(п.род(), сейчас) ? " (перерыв)" : "").append("; ");
        }
        class_1657 от = пачка.get(0).от();
        if (режим == Режим.МОЛЧА) {
            обратно.removeIf(в -> !в.некуда());
            неПоСилам.clear();
            return new Выбор(null, Set.of(), class_1799.field_8037, false, false, обратно, пачка, Set.of(), от, неПоСилам, словами.toString());
        }
        ArrayList<Подарок> громкие = new ArrayList<Подарок>();
        for (Подарок п : пачка) {
            if (!итоги.containsKey(п) || this.наПерерыве(п.род(), сейчас)) continue;
            громкие.add(п);
        }
        if (громкие.isEmpty()) {
            return new Выбор(null, Set.of(), class_1799.field_8037, false, false, обратно, пачка, Set.of(), от, неПоСилам, словами.toString());
        }
        LinkedHashSet<Род> роды = new LinkedHashSet<Род>();
        boolean оставил = false;
        for (Подарок п : громкие) {
            роды.add(п.род());
            оставил |= ((Итог)((Object)итоги.get(п))).оставил();
        }
        Подарок г = (Подарок)громкие.get(0);
        class_1799 его = (class_1799)чьё.get(г);
        Итог итог = (Итог)((Object)итоги.get(г));
        if (громкие.size() >= 2 && оставил) {
            return new Выбор(режим == Режим.ЗАНЯТ ? Lines.ПОДАРОК_ЗАНЯТ : Lines.ПОДАРОК_МНОГО, Set.of(), его, false, false, обратно, пачка, роды, от, неПоСилам, словами.toString());
        }
        if (режим == Режим.ЗАНЯТ && итог.оставил()) {
            return new Выбор(Lines.ПОДАРОК_ЗАНЯТ, Set.of(), его, false, false, обратно, пачка, роды, от, неПоСилам, словами.toString());
        }
        if (итог.оставил() && Инструменты.почти(его)) {
            return new Выбор(Lines.ПОДАРОК_ПОЧТИ, Set.of(), его, false, false, обратно, пачка, роды, от, неПоСилам, словами.toString());
        }
        boolean наВещь = итог.держи() && итог != Итог.ЛУЧШЕ_ЗАПАСНОГО;
        return new Выбор(Инструменты.вид(г.род(), итог), Инструменты.метки(г.род(), итог, его), его, наВещь, итог.держи(), обратно, пачка, роды, от, неПоСилам, словами.toString());
    }

    private static class_2960 вид(Род род, Итог итог) {
        return switch (итог.ordinal()) {
            default -> throw new MatchException(null, null);
            case 6 -> Lines.ПОДАРОК_УДОЧКА;
            case 7 -> Lines.ПОДАРОК_НЕКУДА;
            case 5 -> {
                if (род == Род.ЛОПАТА) {
                    yield Lines.ЛОПАТА_НЕ_УМЕЮ;
                }
                yield Lines.подарок(род.имя, "too_good");
            }
            case 0 -> Lines.подарок(род.имя, "thanks");
            case 1 -> Lines.подарок(род.имя, "spare");
            case 2 -> Lines.подарок(род.имя, "third");
            case 3 -> Lines.подарок(род.имя, "better_spare");
            case 4 -> Lines.подарок(род.имя, "better_main");
        };
    }

    private static Set<String> метки(Род род, Итог итог, class_1799 что) {
        boolean он;
        class_1792 class_17922;
        if (итог != Итог.НЕ_ПО_СИЛАМ || !((class_17922 = что.method_7909()) instanceof class_1831)) {
            return Set.of();
        }
        class_1831 t = (class_1831)class_17922;
        boolean bl = он = род == Род.ТОПОР;
        String материал = t.method_8022() == class_1834.field_8922 ? (он ? "деревянный" : "деревянная") : (t.method_8022() == class_1834.field_8927 ? (он ? "каменный" : "каменная") : (t.method_8022() == class_1834.field_8923 ? (он ? "железный" : "железная") : (t.method_8022() == class_1834.field_8929 ? (он ? "золотой" : "золотая") : (t.method_8022() == class_1834.field_8930 ? (он ? "алмазный" : "алмазная") : (он ? "незеритовый" : "незеритовая")))));
        return род == Род.ЛОПАТА ? Set.of("лопата", материал) : Set.of(материал);
    }

    void принять(BoryaEntity who, Выбор выбор, Режим режим) {
        long сейчас = who.method_37908().method_8510();
        this.ждут.removeAll(выбор.пачка());
        for (Род р : выбор.роды()) {
            this.фразаВ.put(р, сейчас);
        }
        if (выбор.вид() == null && режим != Режим.МОЛЧА) {
            who.eyes().выходка(9, 1.5f);
        }
        for (class_1799 s : выбор.неПоСилам()) {
            String ключ;
            Род р = Инструменты.род(s);
            последняяПодсказка = ключ = р == Род.ЛОПАТА ? "mcfriend.gear.no_shovel" : (р == Род.МОТЫГА ? "mcfriend.gear.no_hoe" : (р == Род.КИРКА ? (!OpenSkills.шахта() ? "mcfriend.gear.no_pickaxe_branch" : (!Кирка.умеет() ? "mcfriend.gear.no_pickaxe_learn" : "mcfriend.gear.no_pickaxe")) : "mcfriend.gear.no_axe"));
            выбор.от().method_7353((class_2561)class_2561.method_43471((String)ключ).method_27692(class_124.field_1080), false);
        }
        McFriend.LOGGER.info("Боря: инструменты, {} — {}фраза {}, обратно {} шт.", new Object[]{режим, выбор.словами(), выбор.вид() == null ? "молча" : выбор.вид().method_12832(), выбор.обратно().size()});
    }

    void кинуть(BoryaEntity who, Выбор выбор) {
        for (Возврат в : выбор.обратно()) {
            this.кинуть(who, в, выбор.от());
        }
    }

    private void кинуть(BoryaEntity who, Возврат в, class_1657 от) {
        class_243 куда;
        class_1799 s = в.что();
        class_243 class_2432 = куда = от != null ? от.method_19538() : who.method_19538();
        if (в.некуда()) {
            if (this.некуда.removeIf(x -> x == s)) {
                Toss.подНоги((class_1309)who, s, куда);
            }
            return;
        }
        class_1799 взял = this.вынуть(who, s, true);
        if (взял.method_7960()) {
            взял = this.вынуть(who, s, false);
        }
        if (!взял.method_7960()) {
            Toss.подНоги((class_1309)who, взял, куда);
        }
    }

    private class_1799 вынуть(BoryaEntity who, class_1799 s, boolean та) {
        class_1799 вРуке = who.method_6047();
        if (та ? вРуке == s : class_1799.method_31577((class_1799)вРуке, (class_1799)s)) {
            who.method_6122(class_1268.field_5808, class_1799.field_8037);
            return вРуке;
        }
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            class_1799 там = who.bag().method_5438(i);
            if (там.method_7960() || !(та ? там == s : class_1799.method_31577((class_1799)там, (class_1799)s))) continue;
            who.bag().method_5447(i, class_1799.field_8037);
            return там;
        }
        return class_1799.field_8037;
    }

    public void сохранить(class_2487 тег) {
        class_2499 вещи;
        class_2487 и = new class_2487();
        class_2487 когда = new class_2487();
        for (Map.Entry<Род, Long> одно : this.фразаВ.entrySet()) {
            когда.method_10544(одно.getKey().имя, одно.getValue().longValue());
        }
        и.method_10566("Фраза", (class_2520)когда);
        class_2499 class_24992 = вещи = this.сырые != null ? this.сырые.method_10612() : new class_2499();
        if (this.реестры != null) {
            for (class_1799 s : this.некуда) {
                if (s.method_7960()) continue;
                вещи.add((Object)s.method_57358(this.реестры));
            }
            for (class_1799 s : this.послеЗагрузки) {
                if (s.method_7960()) continue;
                вещи.add((Object)s.method_57358(this.реестры));
            }
        }
        if (!вещи.isEmpty()) {
            и.method_10566("Некуда", (class_2520)вещи);
        }
        тег.method_10566("Инструменты", (class_2520)и);
    }

    public void прочитать(class_2487 тег) {
        class_2487 и = тег.method_10562("Инструменты");
        class_2487 когда = и.method_10562("Фраза");
        this.фразаВ.clear();
        for (Род р : Род.values()) {
            if (!когда.method_10545(р.имя)) continue;
            this.фразаВ.put(р, когда.method_10537(р.имя));
        }
        this.ждут.clear();
        this.некуда.clear();
        this.послеЗагрузки.clear();
        this.сырые = и.method_10545("Некуда") ? и.method_10554("Некуда", 10).method_10612() : null;
    }

    public static enum Род {
        КИРКА("pickaxe"),
        ТОПОР("axe"),
        ЛОПАТА("shovel"),
        МОТЫГА("hoe"),
        УДОЧКА("rod");

        final String имя;

        private Род(String имя) {
            this.имя = имя;
        }
    }

    record Подарок(class_1799 что, Род род, class_1657 от, long брошен, long взял, boolean некуда) {
    }

    static enum Режим {
        РУКА,
        ЗАНЯТ,
        НА_ХОДУ,
        БЕЗ_РУКИ,
        МОЛЧА;

    }

    record Выбор(class_2960 вид, Set<String> метки, class_1799 вРуке, boolean смотретьНаВещь, boolean держи, List<Возврат> обратно, List<Подарок> пачка, Set<Род> роды, class_1657 от, List<class_1799> неПоСилам, String словами) {
    }

    static enum Итог {
        СПАСИБО,
        ЗАПАС,
        ТРЕТИЙ,
        ЛУЧШЕ_ЗАПАСНОГО,
        ЛУЧШЕ_В_ДЕЛЕ,
        НЕ_ПО_СИЛАМ,
        УДОЧКА,
        НЕКУДА;


        boolean оставил() {
            return this == СПАСИБО || this == ЗАПАС || this == ЛУЧШЕ_ЗАПАСНОГО || this == ЛУЧШЕ_В_ДЕЛЕ;
        }

        boolean держи() {
            return this == ТРЕТИЙ || this == ЛУЧШЕ_ЗАПАСНОГО || this == НЕ_ПО_СИЛАМ || this == УДОЧКА || this == НЕКУДА;
        }
    }

    record Возврат(class_1799 что, boolean некуда) {
    }
}

