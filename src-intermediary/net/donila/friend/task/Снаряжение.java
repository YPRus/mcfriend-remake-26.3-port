/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Follow;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Вернуть;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.Инструменты;
import net.donila.friend.task.Получил;
import net.donila.friend.task.Цветы;
import net.minecraft.class_124;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1738;
import net.minecraft.class_1740;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1829;
import net.minecraft.class_1831;
import net.minecraft.class_1834;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.class_3483;
import net.minecraft.class_3489;
import net.minecraft.class_5321;
import net.minecraft.class_6880;

public final class Снаряжение {
    public static int умеетНаСтенде;
    static final int ЖДЁТ = 600;
    static final double ПРОСИТ_БЛИЖЕ = 8.0;
    static final int УБРАТЬ_ПОСЛЕ = 40;
    private BoryaEntity.Подобрал виделПодарок;
    private long дракаВ = -4611686018427387904L;
    private long лукВзялВ = -4611686018427387904L;
    private long щитВзялВ = -4611686018427387904L;
    private int просилМеч;
    private int просилБроню;
    private long ждётС = -1L;
    private boolean ждётБроню;
    public static boolean размахНаСтенде;
    public static boolean прыжокНаСтенде;
    public static boolean лукНаСтенде;
    public static boolean щитНаСтенде;
    public static boolean скелетыНаСтенде;
    public static boolean криперНаСтенде;
    private class_1799 мечДраки = class_1799.field_8037;
    private final Инструменты инструменты = new Инструменты();
    private Получено получено;
    private Обратно обратно;

    boolean лукТолькоВзял(BoryaEntity who) {
        return who.method_37908().method_8510() == this.лукВзялВ;
    }

    public boolean щитТолькоВзял(BoryaEntity who) {
        return who.method_37908().method_8510() == this.щитВзялВ;
    }

    private boolean можно() {
        return умеетНаСтенде > 0 || OpenSkills.бой();
    }

    public static int ступеньМеча(class_1799 чем) {
        class_1792 class_17922;
        if (чем.method_7960() || !(чем.method_7909() instanceof class_1829) || !((class_17922 = чем.method_7909()) instanceof class_1831)) {
            return 0;
        }
        class_1831 t = (class_1831)class_17922;
        if (t.method_8022() == class_1834.field_8922) {
            return 1;
        }
        if (t.method_8022() == class_1834.field_8927) {
            return 2;
        }
        if (t.method_8022() == class_1834.field_8923 || t.method_8022() == class_1834.field_8929) {
            return 3;
        }
        return t.method_8022() == class_1834.field_8930 ? 4 : 5;
    }

    public static int ступеньБрони(class_1799 чем) {
        class_1792 class_17922;
        if (чем.method_7960() || !((class_17922 = чем.method_7909()) instanceof class_1738)) {
            return 0;
        }
        class_1738 броня = (class_1738)class_17922;
        class_6880 материал = броня.method_7686();
        if (материал.equals((Object)class_1740.field_7897) || материал.equals((Object)class_1740.field_7887) || материал.equals((Object)class_1740.field_7890)) {
            return 1;
        }
        if (материал.equals((Object)class_1740.field_7892) || материал.equals((Object)class_1740.field_7895)) {
            return 2;
        }
        return материал.equals((Object)class_1740.field_7889) ? 3 : 4;
    }

    private static boolean умеетМеч(int ступень) {
        return ступень > 0 && (умеетНаСтенде >= ступень || OpenSkills.открыт("fight", "м" + ступень));
    }

    static boolean умеетМечом(class_1799 меч) {
        return Снаряжение.умеетМеч(Снаряжение.ступеньМеча(меч));
    }

    static boolean умеетРазмах(BoryaEntity who) {
        return (размахНаСтенде || OpenSkills.открыт("fight", "размах")) && !Снаряжение.лучшийМеч(who).method_7960();
    }

    static boolean умеетПрыжок(BoryaEntity who) {
        return прыжокНаСтенде || OpenSkills.открыт("fight", "прыжок");
    }

    private static boolean навыкЛука() {
        return лукНаСтенде || OpenSkills.открыт("fight", "лук");
    }

    static boolean умеетЛук(BoryaEntity who) {
        return Снаряжение.навыкЛука() && !Снаряжение.найти(who, class_1802.field_8102, true).method_7960() && !Снаряжение.найти(who, class_1802.field_8107, false).method_7960();
    }

    private static boolean навыкЩита() {
        return щитНаСтенде || OpenSkills.открыт("fight", "щит");
    }

    static boolean умеетЩит() {
        return Снаряжение.навыкЩита();
    }

    static boolean навыкКрипера() {
        return криперНаСтенде || OpenSkills.открыт("fight", "крипер");
    }

    static boolean навыкСкелетов() {
        return скелетыНаСтенде || OpenSkills.открыт("fight", "скелеты");
    }

    static boolean умеетЩит(BoryaEntity who) {
        return Снаряжение.навыкЩита() && (who.method_6079().method_31574(class_1802.field_8255) || !Снаряжение.найти(who, class_1802.field_8255, false).method_7960()) && who.щитМожно();
    }

    boolean достатьЩит(BoryaEntity who) {
        this.дракаВ = who.method_37908().method_8510();
        if (who.method_6079().method_31574(class_1802.field_8255)) {
            return true;
        }
        class_1799 щит = Снаряжение.найти(who, class_1802.field_8255, false);
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439() && !щит.method_7960(); ++i) {
            if (мешок.method_5438(i) != щит) continue;
            мешок.method_5447(i, who.method_6079());
            who.method_6122(class_1268.field_5810, щит);
            this.щитВзялВ = who.method_37908().method_8510();
            return true;
        }
        return false;
    }

    private static class_1799 найти(BoryaEntity who, class_1792 что, boolean рука) {
        if (рука && who.method_6047().method_31574(что)) {
            return who.method_6047();
        }
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            if (!who.bag().method_5438(i).method_31574(что)) continue;
            return who.bag().method_5438(i);
        }
        return class_1799.field_8037;
    }

    static boolean естьСтрелы(BoryaEntity who) {
        return !Снаряжение.найти(who, class_1802.field_8107, false).method_7960();
    }

    static void минусСтрела(BoryaEntity who, class_1799 лук) {
        if (!Снаряжение.бесконечный(лук)) {
            Снаряжение.найти(who, class_1802.field_8107, false).method_7934(1);
        }
    }

    static boolean бесконечный(class_1799 лук) {
        return Чары.уровень(лук, (class_5321<class_1887>)class_1893.field_9125) > 0;
    }

    static class_1799 лучшийЛук(BoryaEntity who) {
        class_1799 лучший = who.method_6047().method_31574(class_1802.field_8102) ? who.method_6047() : class_1799.field_8037;
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            class_1799 s = who.bag().method_5438(i);
            if (!s.method_31574(class_1802.field_8102) || !лучший.method_7960() && Чары.уровень(s, (class_5321<class_1887>)class_1893.field_9103) <= Чары.уровень(лучший, (class_5321<class_1887>)class_1893.field_9103)) continue;
            лучший = s;
        }
        return лучший;
    }

    void достатьЛук(BoryaEntity who) {
        this.дракаВ = who.method_37908().method_8510();
        class_1799 лук = Снаряжение.лучшийЛук(who);
        if (лук.method_7960() || лук == who.method_6047()) {
            return;
        }
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            if (мешок.method_5438(i) != лук) continue;
            мешок.method_5447(i, who.method_6047());
            who.method_6122(class_1268.field_5808, лук);
            this.лукВзялВ = who.method_37908().method_8510();
            return;
        }
    }

    void убратьЛук(BoryaEntity who, class_1297 цель) {
        class_1799 вРуке = who.method_6047();
        if (!вРуке.method_31574(class_1802.field_8102)) {
            return;
        }
        this.вернутьМеч(who, цель);
        if (who.method_6047() != вРуке) {
            return;
        }
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            if (!мешок.method_5438(i).method_7960()) continue;
            мешок.method_5447(i, вРуке);
            who.method_6122(class_1268.field_5808, class_1799.field_8037);
            return;
        }
    }

    private static boolean умеетБроню(int ступень) {
        return ступень > 0 && (умеетНаСтенде >= ступень || OpenSkills.открыт("fight", "б" + ступень));
    }

    static boolean умеетЖелезнуюБроню() {
        return Снаряжение.умеетБроню(2);
    }

    public void ужеПросил() {
        this.просилМеч = Снаряжение.умеетМечДо();
        this.просилБроню = Снаряжение.умеетБронюДо();
    }

    private static int умеетМечДо() {
        for (int с = 5; с >= 1; --с) {
            if (!Снаряжение.умеетМеч(с)) continue;
            return с;
        }
        return 0;
    }

    private static int умеетБронюДо() {
        for (int с = 4; с >= 1; --с) {
            if (!Снаряжение.умеетБроню(с)) continue;
            return с;
        }
        return 0;
    }

    static float уронБезЧар(class_1799 меч) {
        float f;
        class_1792 class_17922 = меч.method_7909();
        if (class_17922 instanceof class_1831) {
            class_1831 t = (class_1831)class_17922;
            f = t.method_8022().method_8028() + 4.0f;
        } else {
            f = 2.0f;
        }
        return f;
    }

    public static float урон(class_1799 меч, class_1297 цель) {
        float урон = Снаряжение.уронБезЧар(меч);
        int острота = Чары.уровень(меч, (class_5321<class_1887>)class_1893.field_9118);
        if (острота > 0) {
            урон += 0.5f * (float)острота + 0.5f;
        }
        if (цель != null && цель.method_5864().method_20210(class_3483.field_49931)) {
            урон += 2.5f * (float)Чары.уровень(меч, (class_5321<class_1887>)class_1893.field_9123);
        }
        if (цель != null && цель.method_5864().method_20210(class_3483.field_48285)) {
            урон += 2.5f * (float)Чары.уровень(меч, (class_5321<class_1887>)class_1893.field_9112);
        }
        return урон;
    }

    public static float силаМеча(class_1799 меч) {
        return Снаряжение.урон(меч, null);
    }

    static double очкиМеча(class_1799 меч, class_1297 цель) {
        return Снаряжение.ступеньМеча(меч) > 0 ? 3.0 * (double)(Снаряжение.урон(меч, цель) - 3.0f) : 0.0;
    }

    static class_1799 лучшийМеч(BoryaEntity who, class_1297 цель) {
        class_1799 вРуке = who.method_6047();
        class_1799 лучший = Снаряжение.умеетМеч(Снаряжение.ступеньМеча(вРуке)) ? вРуке : class_1799.field_8037;
        float сила = лучший.method_7960() ? 0.0f : Снаряжение.урон(лучший, цель);
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            class_1799 s = who.bag().method_5438(i);
            if (!Снаряжение.умеетМеч(Снаряжение.ступеньМеча(s))) continue;
            float с = Снаряжение.урон(s, цель);
            if (!лучший.method_7960() && !(с > сила)) continue;
            лучший = s;
            сила = с;
        }
        return лучший;
    }

    static class_1799 лучшийМеч(BoryaEntity who) {
        return Снаряжение.лучшийМеч(who, null);
    }

    static boolean незеритВесь(BoryaEntity who) {
        if (!Снаряжение.естьМеч(who, 5)) {
            return false;
        }
        for (class_1304 место : class_1304.values()) {
            if (место.method_5925() != class_1304.class_1305.field_6178 || Снаряжение.ступеньБрони(who.method_6118(место)) >= 4) continue;
            return false;
        }
        return true;
    }

    private static boolean естьМеч(BoryaEntity who, int ступень) {
        if (!Снаряжение.умеетМеч(ступень)) {
            return false;
        }
        if (Снаряжение.ступеньМеча(who.method_6047()) == ступень) {
            return true;
        }
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            if (Снаряжение.ступеньМеча(who.bag().method_5438(i)) != ступень) continue;
            return true;
        }
        return false;
    }

    static double очкиБрони(class_1799 часть) {
        class_1792 class_17922 = часть.method_7909();
        if (!(class_17922 instanceof class_1738)) {
            return 0.0;
        }
        class_1738 броня = (class_1738)class_17922;
        return (double)броня.method_7687() / 2.0 + (double)броня.method_26353() / 2.0 + 0.5 * (double)Чары.уровень(часть, (class_5321<class_1887>)class_1893.field_9111);
    }

    static double бонус(BoryaEntity who, boolean стрелки, class_1297 цель) {
        double бонус = Снаряжение.очкиМеча(who.снаряжение().мечДляДраки(who, цель), цель);
        if (Снаряжение.умеетЛук(who)) {
            бонус += стрелки ? 1.0 : 3.0;
        }
        if (Снаряжение.умеетЩит(who)) {
            бонус += стрелки ? 8.0 : 6.0;
        }
        for (class_1304 место : class_1304.values()) {
            if (место.method_5925() != class_1304.class_1305.field_6178) continue;
            бонус += Снаряжение.очкиБрони(who.method_6118(место));
        }
        return бонус;
    }

    void достатьМеч(BoryaEntity who, class_1297 цель) {
        this.дракаВ = who.method_37908().method_8510();
        this.мечДраки = Снаряжение.лучшийМеч(who, цель);
        this.вРуку(who, this.мечДраки);
    }

    void вернутьМеч(BoryaEntity who, class_1297 цель) {
        if (!Снаряжение.есть(who, this.мечДраки)) {
            this.достатьМеч(who, цель);
            return;
        }
        this.дракаВ = who.method_37908().method_8510();
        this.вРуку(who, this.мечДраки);
    }

    class_1799 мечДляДраки(BoryaEntity who, class_1297 цель) {
        return who.tasks().current() instanceof Fight && Снаряжение.есть(who, this.мечДраки) ? this.мечДраки : Снаряжение.лучшийМеч(who, цель);
    }

    private static boolean есть(BoryaEntity who, class_1799 вещь) {
        if (вещь.method_7960()) {
            return false;
        }
        if (who.method_6047() == вещь) {
            return true;
        }
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            if (who.bag().method_5438(i) != вещь) continue;
            return true;
        }
        return false;
    }

    private void вРуку(BoryaEntity who, class_1799 вещь) {
        if (вещь.method_7960() || вещь == who.method_6047()) {
            return;
        }
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            if (мешок.method_5438(i) != вещь) continue;
            мешок.method_5447(i, who.method_6047());
            who.method_6122(class_1268.field_5808, вещь);
            return;
        }
    }

    void дерётся(BoryaEntity who) {
        this.дракаВ = who.method_37908().method_8510();
    }

    public boolean ждёт() {
        return this.ждётС >= 0L;
    }

    public boolean ждётБроню() {
        return this.ждётБроню;
    }

    public void покаТак(BoryaEntity who, class_1657 ты) {
        this.ждётС = -1L;
        who.ответить(Lines.БОЙ_КУЛАКАМИ, ты, Set.of(this.ждётБроню ? "броня" : "меч"));
    }

    public Инструменты инструменты() {
        return this.инструменты;
    }

    public void тик(BoryaEntity who) {
        BoryaEntity.Подобрал п;
        class_1799 вЛевой;
        this.инструменты.тик(who);
        if (!this.можно()) {
            return;
        }
        long сейчас = who.method_37908().method_8510();
        class_1799 вРуке = who.method_6047();
        if ((Снаряжение.ступеньМеча(вРуке) > 0 || вРуке.method_31574(class_1802.field_8102)) && сейчас - this.дракаВ > 40L && !(who.tasks().current() instanceof Fight)) {
            this.мечДраки = class_1799.field_8037;
            class_1263 мешок = who.bag();
            for (int i = 0; i < мешок.method_5439(); ++i) {
                if (!мешок.method_5438(i).method_7960()) continue;
                мешок.method_5447(i, вРуке);
                who.method_6122(class_1268.field_5808, class_1799.field_8037);
                break;
            }
        }
        if ((вЛевой = who.method_6079()).method_31574(class_1802.field_8255) && сейчас - this.дракаВ > 40L && !(who.tasks().current() instanceof Fight) && !(who.tasks().current() instanceof Вернуть) && !who.щитПоднят()) {
            class_1263 мешок = who.bag();
            for (int i = 0; i < мешок.method_5439(); ++i) {
                if (!мешок.method_5438(i).method_7960()) continue;
                мешок.method_5447(i, вЛевой);
                who.method_6122(class_1268.field_5810, class_1799.field_8037);
                break;
            }
        }
        if ((п = who.подобрал()) != null && п != this.виделПодарок) {
            this.виделПодарок = п;
            if (п.от() != null) {
                this.подарок(who, п.что(), п.от());
            }
        }
        this.просить(who, сейчас);
    }

    Получено получено() {
        return this.получено;
    }

    void забытьПолученное() {
        this.получено = null;
    }

    public boolean показать(BoryaEntity who, class_1799 что, class_1657 от, class_2960 вид, Set<String> метки) {
        if (!Получил.можно(who)) {
            return false;
        }
        this.получено = new Получено(что, от, вид, метки, who.method_37908().method_8510());
        return true;
    }

    static class_2960 неУмею(class_1799 что) {
        return что.method_31573(class_3489.field_42615) ? Lines.ЛОПАТА_НЕ_УМЕЮ : (что.method_31573(class_3489.field_42612) ? Lines.ДРОВА_НЕ_УМЕЮ : Lines.БОЙ_НЕ_УМЕЮ);
    }

    public void подарок(BoryaEntity who, class_1799 что, class_1657 от) {
        boolean умеет;
        if (МешокБори.лопатаНеПоСилам(что)) {
            return;
        }
        if (что.method_31574(class_1802.field_8102) || что.method_31574(class_1802.field_8107) || что.method_31574(class_1802.field_8255)) {
            this.подарокЛук(who, что, от);
            return;
        }
        int меч = Снаряжение.ступеньМеча(что);
        int броня = Снаряжение.ступеньБрони(что);
        if (меч == 0 && броня == 0) {
            if (this.ждётС >= 0L) {
                this.ждётС = who.method_37908().method_8510();
                if (Цветы.вид(что) == null && !МешокБори.блок(что) && Инструменты.род(что) == null) {
                    who.ответить(Lines.БОЙ_ДРУГОЕ, от, Set.of(this.ждётБроню ? "броня" : "меч"));
                }
            }
            return;
        }
        HashSet<String> метки = new HashSet<String>();
        метки.add(меч > 0 ? "меч" : "броня");
        метки.add(меч > 0 ? Снаряжение.видМеча(что) : Снаряжение.видБрони(что));
        if (Снаряжение.умеетМеч(4)) {
            метки.add("умеет алмазный");
        }
        boolean bl = умеет = меч > 0 ? Снаряжение.умеетМеч(меч) : Снаряжение.умеетБроню(броня);
        if (!умеет) {
            this.отдатьОбратно(who, что, от, метки);
            от.method_7353((class_2561)class_2561.method_43471((String)(меч > 0 ? "mcfriend.gear.no_sword" : "mcfriend.gear.no_armor")).method_27692(class_124.field_1080), false);
            McFriend.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", (Object)что.method_7909());
            return;
        }
        boolean просил = this.ждётС >= 0L && !this.ждётБроню;
        this.ждётС = -1L;
        if (броня > 0) {
            Снаряжение.надеть(who);
        }
        if (!просил || меч == 0 || !this.показать(who, что, от, Lines.БОЙ_ВЗЯЛ, метки)) {
            who.ответить(Lines.БОЙ_ВЗЯЛ, от, метки);
        }
        McFriend.LOGGER.info("Боря: снаряжение — ты дал {}", (Object)что.method_7909());
    }

    private void подарокЛук(BoryaEntity who, class_1799 что, class_1657 от) {
        boolean умеет;
        boolean щит = что.method_31574(class_1802.field_8255);
        boolean стрелы = что.method_31574(class_1802.field_8107);
        boolean bl = умеет = щит ? Снаряжение.навыкЩита() : Снаряжение.навыкЛука();
        Set<String> метки = Set.of(щит ? "щит" : (стрелы ? "стрелы" : "лук"));
        if (!стрелы && !умеет) {
            this.отдатьОбратно(who, что, от, метки);
            от.method_7353((class_2561)class_2561.method_43471((String)(щит ? "mcfriend.gear.no_shield" : "mcfriend.gear.no_bow")).method_27692(class_124.field_1080), false);
            McFriend.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", (Object)что.method_7909());
            return;
        }
        if (!(!умеет || стрелы && Снаряжение.найти(who, class_1802.field_8102, true).method_7960())) {
            who.ответить(Lines.БОЙ_ВЗЯЛ, от, метки);
        }
        McFriend.LOGGER.info("Боря: снаряжение — ты дал {}", (Object)что.method_7909());
    }

    private static String видМеча(class_1799 чем) {
        class_1792 class_17922 = чем.method_7909();
        if (!(class_17922 instanceof class_1831)) {
            return "";
        }
        class_1831 t = (class_1831)class_17922;
        return t.method_8022() == class_1834.field_8922 ? "деревянный" : (t.method_8022() == class_1834.field_8927 ? "каменный" : (t.method_8022() == class_1834.field_8923 ? "железный" : (t.method_8022() == class_1834.field_8929 ? "золотой" : (t.method_8022() == class_1834.field_8930 ? "алмазный" : "незеритовый"))));
    }

    private static String видБрони(class_1799 чем) {
        class_1792 class_17922 = чем.method_7909();
        if (!(class_17922 instanceof class_1738)) {
            return "";
        }
        class_1738 броня = (class_1738)class_17922;
        class_6880 материал = броня.method_7686();
        return материал.equals((Object)class_1740.field_7897) ? "кожаная" : (материал.equals((Object)class_1740.field_7887) ? "кольчужная" : (материал.equals((Object)class_1740.field_7892) ? "железная" : (материал.equals((Object)class_1740.field_7895) ? "золотая" : (материал.equals((Object)class_1740.field_7889) ? "алмазная" : (материал.equals((Object)class_1740.field_21977) ? "незеритовая" : "")))));
    }

    Обратно обратно() {
        return this.обратно;
    }

    private void отдатьОбратно(BoryaEntity who, class_1799 что, class_1657 от, Set<String> метки) {
        if (this.обратно != null) {
            this.вернутьСейчас(who);
        }
        if (Вернуть.можно(who)) {
            this.обратно = new Обратно(что.method_7972(), от, метки, who.method_37908().method_8510());
            return;
        }
        this.вернуть(who, что, от);
        who.ответить(Снаряжение.неУмею(что), от, метки);
    }

    boolean подержатьИВернуть(BoryaEntity who, class_1799 что, class_1657 от) {
        if (!Вернуть.можно(who)) {
            return false;
        }
        if (this.обратно != null) {
            this.вернутьСейчас(who);
        }
        this.обратно = new Обратно(что.method_7972(), от, Set.of(), who.method_37908().method_8510());
        return true;
    }

    void вернутьСейчас(BoryaEntity who) {
        if (this.обратно != null) {
            this.вернуть(who, this.обратно.что(), this.обратно.от());
            this.обратно = null;
        }
    }

    void вернутьПоСтарому(BoryaEntity who) {
        Обратно о = this.обратно;
        if (о != null) {
            this.вернутьСейчас(who);
            who.ответить(Снаряжение.неУмею(о.что()), о.от(), о.метки());
        }
    }

    private void вернуть(BoryaEntity who, class_1799 что, class_1657 от) {
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            class_1799 s = мешок.method_5438(i);
            if (!class_1799.method_7984((class_1799)s, (class_1799)что)) continue;
            мешок.method_5447(i, class_1799.field_8037);
            Toss.подНоги((class_1309)who, s, от.method_19538());
            return;
        }
        class_1799 вРуке = who.method_6047();
        if (class_1799.method_7984((class_1799)вРуке, (class_1799)что)) {
            who.method_6122(class_1268.field_5808, class_1799.field_8037);
            Toss.подНоги((class_1309)who, вРуке, от.method_19538());
        }
    }

    public static void надеть(BoryaEntity who) {
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            class_1792 class_17922;
            class_1799 s = мешок.method_5438(i);
            int с = Снаряжение.ступеньБрони(s);
            if (с == 0 || !Снаряжение.умеетБроню(с) || !((class_17922 = s.method_7909()) instanceof class_1738)) continue;
            class_1738 броня = (class_1738)class_17922;
            class_1304 место = броня.method_7685();
            class_1799 надето = who.method_6118(место);
            if (!(Снаряжение.очкиБрони(s) > Снаряжение.очкиБрони(надето))) continue;
            мешок.method_5447(i, надето);
            who.method_5673(место, s);
            who.method_5946(место, 2.0f);
        }
    }

    private void просить(BoryaEntity who, long сейчас) {
        if (this.ждётС >= 0L) {
            if (сейчас - this.ждётС >= 600L) {
                this.ждётС = -1L;
                class_1657 ты = who.method_37908().method_18460((class_1297)who, -1.0);
                if (!this.ждётБроню && ты != null && who.method_6057((class_1297)ты)) {
                    Remark.сказать(who, Lines.БОЙ_КУЛАКАМИ, null, Set.of("меч"));
                }
            }
            return;
        }
        if (who.field_6012 % 40 != 0 || !(who.tasks().current() instanceof NothingToDo) && !(who.tasks().current() instanceof Follow)) {
            return;
        }
        class_1657 ты = who.method_37908().method_18460((class_1297)who, 8.0);
        if (!(ты instanceof class_3222) || ты.method_7325() || !who.method_6057((class_1297)ты)) {
            return;
        }
        int меч = Снаряжение.умеетМечДо();
        if (меч > this.просилМеч && Снаряжение.лучшийМеч(who).method_7960() && !ДеревянныеВещи.добыча()) {
            this.просилМеч = меч;
            this.ждётС = сейчас;
            this.ждётБроню = false;
            who.ответить(Lines.БОЙ_ДАЙ, ты, Set.of("меч"));
            return;
        }
        int броня = Снаряжение.умеетБронюДо();
        if (броня >= 2 && броня > this.просилБроню && !Снаряжение.естьБроня(who) && !ЖелезныеВещи.делает()) {
            this.просилБроню = броня;
            this.ждётС = сейчас;
            this.ждётБроню = true;
            who.ответить(Lines.БОЙ_ДАЙ, ты, Set.of("броня"));
        }
    }

    private static boolean естьБроня(BoryaEntity who) {
        for (class_1304 место : class_1304.values()) {
            if (место.method_5925() != class_1304.class_1305.field_6178 || who.method_6118(место).method_7960()) continue;
            return true;
        }
        return false;
    }

    public void сохранить(class_2487 тег) {
        тег.method_10569("ПросилМеч", this.просилМеч);
        тег.method_10569("ПросилБроню", this.просилБроню);
        this.инструменты.сохранить(тег);
    }

    public void прочитать(class_2487 тег) {
        this.просилМеч = тег.method_10550("ПросилМеч");
        this.просилБроню = тег.method_10550("ПросилБроню");
        this.инструменты.прочитать(тег);
    }

    record Получено(class_1799 что, class_1657 от, class_2960 вид, Set<String> метки, long когда) {
    }

    record Обратно(class_1799 что, class_1657 от, Set<String> метки, long когда) {
    }
}

