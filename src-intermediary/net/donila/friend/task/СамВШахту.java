/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Surface;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Вылазка;
import net.donila.friend.task.Добывает;
import net.donila.friend.task.ЗапасБлоков;
import net.donila.friend.task.ЗлойВШахте;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Лаз;
import net.donila.friend.task.Лишнее;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.РудуТебе;
import net.donila.friend.task.СвояШахта;
import net.donila.friend.task.Трасса;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1540;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_2388;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_2902;
import net.minecraft.class_3218;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_7923;
import net.minecraft.class_9334;

public final class СамВШахту
implements Task {
    static final int RANK = 2;
    public static final String ИМЯ = "в своей шахте";
    private static final int ПЕРЕГОН = 6;
    private static final int ВЗМАХ = 6;
    private static final int ИСКАТЬ_ЗА_ТИК = 1000;
    private static final int ДОЙТИ = 300;
    private static final int НЕ_ДОШЁЛ = 3;
    private static final double ТЫ_РЯДОМ = 60.0;
    private static final double ОТ_ДОМА = 36.0;
    private static final double ОТ_ДОМА_ДО = 64.0;
    private static final double БЕЗ_ДОМА_ОТ = 6.0;
    private static final double БЕЗ_ДОМА_ДО = 24.0;
    private static final double ГОЛОДЕН = 3.0;
    private boolean кончил;
    private String что = "";
    private int trip = -1;
    private class_2338 иду;
    private int послалВ;
    private int неДошёл;
    private Трасса поиск;
    private final Deque<class_2338> план = new ArrayDeque<class_2338>();
    private int безТрассы;
    private class_2338 кандидат;
    private final Set<Long> плохиеМеста = new HashSet<Long>();
    private final List<class_2338> неДойти = new ArrayList<class_2338>();
    private static final double НЕ_ДОЙТИ_РЯДОМ = 12.0;
    private static final int НЕ_ДОЙТИ_МЕСТ = 4;
    private long местаПохода = -1L;
    private Set<Long> назад;
    private ArrayDeque<class_2338> назадОчередь;
    private long назадПоход = -1L;
    private boolean назадГотов;
    private int назадТиков;
    private static final int НАЗАД_КЛЕТОК = 40000;
    private static final int НАЗАД_ЗА_ТИК = 500;
    private long голоденС = -1L;
    private static final long ГОЛОДЕН_ЖДАТЬ = 600L;
    private Добывает добыча;
    private Кирка.Жила добычаЖила;
    private int добычаС;
    private int добычаБыло;
    public static volatile boolean безДобычиНаСтенде;
    private static final int ДОБЫЧА_НЕ_ДОЛЬШЕ = 4800;
    private class_2338 бью;
    private double сделано;
    private int взмах;
    private int осмотрелНа = -2;
    private boolean выбираюсь;
    private Лаз лазПоиск;
    private final Deque<class_2338> лаз = new ArrayDeque<class_2338>();
    private int ходыВ = -1000;
    private int лазНеРаньше;
    private int лазСбоев;
    private boolean лазКопает;
    private int лазаНет;
    private boolean безЛаза;
    private int наЭтаже = -1;
    private Вылазка вылазка;
    private final Set<class_2338> дошёл = new HashSet<class_2338>();
    private class_2338 окноСмотрел;
    private boolean упёрлась;
    private final boolean[] этажПройден = new boolean[3];
    private class_2338 осмотрелТут;
    private int мостик;
    private boolean подложил;
    private static final int МОСТИК = 10;
    private static final int ПУСТО_НА_ЭТАЖЕ = 100;
    private int пустых;
    private class_2338 прерванГде;
    private int прерванЭтаж = -1;
    private boolean прерванВПещере;
    private long согналиВ = -4611686018427387904L;
    public static volatile boolean БЕЗ_МНОГО_ЗЛЫХ;
    private static final int ОТ_ЗЛЫХ_НЕ_ДОЛЬШЕ = 200;
    private static final int ОТ_ЗЛЫХ_НЕ_ЧАЩЕ = 200;
    private class_2338 отЗлыхКуда;
    private int отЗлыхС;
    private class_1308 отЗлыхОт;
    private static final double ОТ_ЗЛЫХ_ДЕРЖИТ = 24.0;
    private int отЗлыхНеРаньше;
    private boolean отЗлыхНазад;
    private static final int ОТ_ЗЛЫХ_НАЗАД = 1200;
    private class_2338 рудаНеВзял;
    static final int ОБОРАЧИВАЕТСЯ = 30;
    static final long ОБОРАЧИВАЕТСЯ_НЕ_ЧАЩЕ = 400L;
    static final int ГЛЯНУЛ = 20;
    private final Map<UUID, Long> слушал = new HashMap<UUID, Long>();
    private long обернулсяВ = -4611686018427387904L;
    private int слушаетДо = -1073741824;
    private class_243 глянулКуда;
    private int глянулДо;
    private static final int БЕЗ_ДЕЛА = 400;
    private static final int БЕЗ_ДЕЛА_НА_ХОДУ = 1800;
    private static final double ДЕЛО_ШАГОВ = 4.0;
    private int делоВ;
    private int местоВ;
    private class_243 делоГде;
    private int застрял;
    private static final double ГОСТЬ_БЛИЖЕ = 10.0;
    private static final double ГОСТЬ_РЯДОМ = 24.0;
    private static final double ГОСТЬ_ОТОШЁЛ = 12.0;
    private static final int ГОСТЬ_ЖДАТЬ = 100;
    private class_243 тыБыл;
    private int уходит;
    private static final String[] НЕ_ВХОД;
    private static final int[] НАЗАД_ШАГИ;
    private class_2338 кСтупени;
    private boolean кСтупениВход;
    private class_2338 жарДля;
    private boolean жарТам;
    private String плохоПочему = "";
    private class_2338 плохоГде;
    private static final int СРЫВОВ = 2;
    private boolean поЛестнице;
    private int срывов;
    private int дошёлДо = -1;
    private int вышеВсего = Integer.MAX_VALUE;
    private int безПодъёма;
    private static final int НЕ_ПОДНИМАЮСЬ = 600;
    public static volatile boolean БЕЗ_СТОРОЖА_ПОДЪЁМА;
    private class_2338 неЧинится;
    private class_2338 чиню;
    private class_2338 крайСказал;
    private static final int ПОЛ_НЕ_ДОЛЬШЕ = 1200;
    private static final int ПОЛ_БЛОК = 8;
    private int полС = -1;
    private int полСтавилВ = -1073741824;
    private static final int ИЗНОС_КАМНЯ = 4;
    private int камней;
    public static volatile boolean НАВЕРХУ_ПО_СТАРОМУ;
    private int камня = 2;
    private class_2338 кКраюОткуда;
    private int кКраюСтоит;
    private boolean ямуСказал;
    private static final int КРАЙ_ВБОК = 3;
    private static final int КРАЙ_ВВЕРХ = 6;
    private static final int К_КРАЮ_РАЗ = 5;
    private static final double ДОНЕСТИ_ДО = 8.0;
    private static final int НЕСТИ_НЕ_ДОЛЬШЕ = 1800;
    private long несуС = -1L;
    private long несуПоход = -1L;
    private final Посылка кТебе = new Посылка();

    @Override
    public String name() {
        return ИМЯ;
    }

    @Override
    public int rank() {
        return 2;
    }

    @Override
    public String doing() {
        return this.что;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        class_3218 мир;
        block6: {
            block5: {
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block5;
                мир = (class_3218)class_19372;
                if (!who.method_6113() && !who.вОбмороке()) break block6;
            }
            return false;
        }
        СвояШахта.Поход п = who.свояШахта().поход();
        if (п == null || Tiredness.отдыхает(who)) {
            return false;
        }
        if (п.шаг == СвояШахта.Шаг.ПРИ_ВСТРЕЧЕ) {
            return мир.method_8510() >= п.неРаньше && СамВШахту.ты(мир, who, п) != null;
        }
        return true;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кончил = false;
        this.что = "";
        this.trip = -1;
        this.иду = null;
        this.неДошёл = 0;
        this.поиск = null;
        this.план.clear();
        if (this.отЗлыхКуда != null && (who.field_6012 - this.отЗлыхС > 200 || who.field_6012 < this.отЗлыхС)) {
            this.отЗлыхКуда = null;
            this.отЗлыхОт = null;
        }
        if (this.отЗлыхНазад && (who.field_6012 - this.отЗлыхС > 1200 || who.field_6012 < this.отЗлыхС)) {
            this.отЗлыхНазад = false;
        }
        this.лазПоиск = null;
        this.лаз.clear();
        this.лазНеРаньше = 0;
        this.лазСбоев = 0;
        this.камня = 2;
        if (who.свояШахта().поход() == null || who.свояШахта().поход().шаг != СвояШахта.Шаг.НАВЕРХ) {
            this.безЛаза = false;
            this.лазаНет = 0;
        }
        this.безТрассы = 0;
        this.кандидат = null;
        this.добыча = null;
        this.добычаЖила = null;
        this.бью = null;
        this.осмотрелНа = -2;
        this.выбираюсь = false;
        this.кСтупени = null;
        this.наЭтаже = -1;
        this.упёрлась = false;
        this.осмотрелТут = null;
        this.окноСмотрел = null;
        this.уходит = 0;
        this.делоГде = null;
        this.застрял = 0;
        this.поЛестнице = false;
        this.срывов = 0;
        this.дошёлДо = -1;
        this.неЧинится = null;
        this.чиню = null;
        this.кТебе.сброс();
        if (this.вылазка != null) {
            this.вылазка.назад = true;
        }
        Arrays.fill(this.этажПройден, false);
        СвояШахта.Поход п = who.свояШахта().поход();
        if (п == null || п.начат != this.несуПоход) {
            this.несуС = -1L;
        }
        if (п != null) {
            McFriend.LOGGER.info("Боря: своя шахта — берусь за поход: шаг {}, руды {} из {} ({}/{}/{}), ступеней {}", new Object[]{п.шаг, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2], who.свояШахта().ступени().size()});
        }
    }

    @Override
    public void end(BoryaEntity who) {
        class_1937 class_19372;
        this.прерванГде = who.method_24515().method_10062();
        this.прерванЭтаж = this.наЭтаже >= 0 ? this.наЭтаже : who.свояШахта().этажГде(who);
        boolean bl = this.прерванВПещере = this.вылазка != null;
        if (this.добыча != null) {
            this.добыча.end(who);
            this.добыча = null;
            this.добычаЖила = null;
        }
        this.полС = -1;
        who.кирка().самОт = null;
        this.стоять(who);
        who.пешком(false);
        if (this.бью != null && (class_19372 = who.method_37908()) instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            мир.method_8517(who.method_5628(), this.бью, -1);
        }
        this.бью = null;
        this.поиск = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || who.свояШахта().поход() == null;
    }

    @Override
    public void tick(BoryaEntity who) {
        String пора;
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        СвояШахта ш = who.свояШахта();
        СвояШахта.Поход п = ш.поход();
        if (п == null) {
            this.кончил = true;
            return;
        }
        СвояШахта.Согнали согнали = ш.взятьСогнали();
        if (согнали != null && (п.шаг == СвояШахта.Шаг.ВНИЗ || п.шаг == СвояШахта.Шаг.НАВЕРХ)) {
            this.послеОпасности(who, мир, ш, п, согнали);
        }
        if (ш.наверхСам() && п.шаг == СвояШахта.Шаг.НАВЕРХ && !this.выбираюсь) {
            this.вылазка = null;
            this.выбираюсь = true;
            this.послалВ = who.field_6012 - 20;
        }
        ш.окно(this.вылазка == null ? null : this.вылазка.окно);
        if (п.шаг != СвояШахта.Шаг.НАВЕРХ) {
            this.вышеВсего = Integer.MAX_VALUE;
            this.безПодъёма = 0;
        }
        if (п.шаг != СвояШахта.Шаг.ВНИЗ) {
            this.отЗлыхКуда = null;
        } else if (this.отЗлых(who, мир, ш, п)) {
            return;
        }
        if (this.слушает(who, мир)) {
            return;
        }
        if (п.шаг == СвояШахта.Шаг.ВНИЗ) {
            this.гость(who, мир, п);
            this.сторож(who, мир, ш, п);
        }
        if (!(п.шаг != СвояШахта.Шаг.ВНИЗ && п.шаг != СвояШахта.Шаг.МЕСТО || (пора = this.пораДомой(who, мир, п)) == null || this.добыча != null && СамВШахту.терпит(пора))) {
            this.домой(who, мир, ш, п, пора);
        }
        if ((п.шаг == СвояШахта.Шаг.ВНИЗ || п.шаг == СвояШахта.Шаг.МЕСТО) && this.голоденС >= 0L && this.ждётЕды(who, мир)) {
            this.стоять(who);
            this.что = "хочет есть, в шахту пока не идёт";
            this.дело(who);
            return;
        }
        switch (п.шаг) {
            case МЕСТО: {
                this.место(who, мир, ш, п);
                break;
            }
            case ВНИЗ: {
                this.вниз(who, мир, ш, п);
                break;
            }
            case НАВЕРХ: {
                this.наверх(who, мир, ш, п);
                break;
            }
            case ОТДАТЬ: 
            case ПРИ_ВСТРЕЧЕ: {
                this.отдать(who, мир, ш, п);
            }
        }
    }

    private boolean отЗлых(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
        class_1308 от;
        if (БЕЗ_МНОГО_ЗЛЫХ) {
            return false;
        }
        if (this.отЗлыхНазад) {
            от = this.отЗлыхОт;
            if (this.вылазка == null || ш.место(who.method_24515()) || от == null || !от.method_5805() || от.method_37908() != мир || от.method_5858((class_1297)who) > 576.0 || ЗлойВШахте.заСтеной(who, от) || who.field_6012 - this.отЗлыхС > 1200) {
                this.отЗлыхНазад = false;
            } else {
                int стенБыло = ш.стены().size();
                if (who.field_6012 % 5 == 0 && ЗлойВШахте.заложить(who, мир, от)) {
                    McFriend.LOGGER.info("Боря: своя шахта — уходил от злых из пещеры{}; я в {}", (Object)(ш.стены().size() > стенБыло ? " и проход за собой заложил" : ": до меня они уже не дойдут"), (Object)who.method_24515().method_23854());
                    this.отЗлыхНазад = false;
                    this.стоять(who);
                    return true;
                }
                this.вылазка.назад = true;
                this.дело(who);
                return false;
            }
        }
        if (this.отЗлыхКуда != null) {
            от = this.отЗлыхОт;
            if (от == null || !от.method_5805() || от.method_37908() != мир || от.method_5858((class_1297)who) > 576.0 || ЗлойВШахте.заСтеной(who, от)) {
                this.отЗлыхОт = от = ЗлойВШахте.многоЗлых(who, мир);
            }
            if (от == null) {
                McFriend.LOGGER.info("Боря: своя шахта — отходил от злых, а они ушли или до меня не дойдут: дальше своим ходом; я в {}", (Object)who.method_24515().method_23854());
                this.отЗлыхКуда = null;
                return false;
            }
            this.дело(who);
            boolean дошёл = who.method_24515().method_19771((class_2382)this.отЗлыхКуда, 1.5) && !this.иду(who);
            int стенБыло = ш.стены().size();
            if ((дошёл || who.field_6012 % 5 == 0) && ЗлойВШахте.заложить(who, мир, от)) {
                McFriend.LOGGER.info("Боря: своя шахта — отошёл от злых{}; я в {}", (Object)(ш.стены().size() > стенБыло ? " и ход заложил" : ": до меня они уже не дойдут"), (Object)who.method_24515().method_23854());
                this.стоять(who);
                this.отЗлыхКуда = null;
                return true;
            }
            if (дошёл && who.field_6012 - this.отЗлыхС <= 200) {
                int k = ш.гдеЯ(who);
                if (k < 0) {
                    k = ш.ближняя(who);
                }
                if (k > 0) {
                    this.отЗлыхКуда = ш.ступени().get(k - 1);
                    дошёл = false;
                }
            }
            if (дошёл || who.field_6012 - this.отЗлыхС > 200) {
                this.неЗаложил(who, мир, ш, от, дошёл ? "поднялся до входа, а заложить ход не вышло" : "отхожу дольше десяти секунд, а заложить ход не вышло");
                return false;
            }
            this.что = "отходит от злых";
            this.идти(who, this.отЗлыхКуда, true);
            return true;
        }
        if (who.field_6012 % 10 != 0 || who.field_6012 < this.отЗлыхНеРаньше) {
            return false;
        }
        от = ЗлойВШахте.многоЗлых(who, мир);
        if (от == null) {
            return false;
        }
        int сколько = ЗлойВШахте.злыхРядом(who);
        McFriend.LOGGER.info("Боря: своя шахта — злых рядом {}, ближний {} в {} бл, на меня ещё никто не идёт: в пещеру не выхожу; я в {}, на ступени {} из {}", new Object[]{сколько, от.method_5864().method_5897().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(от.method_5739((class_1297)who))), who.method_24515().method_23854(), ш.гдеЯ(who), ш.ступени().size()});
        this.кончитьДобычу(who, мир, п, "рядом злые");
        this.дело(who);
        if (ЗлойВШахте.заложить(who, мир, от)) {
            this.стоять(who);
            return true;
        }
        class_2338 куда = ЗлойВШахте.кудаБежать(who, мир, от, true);
        if (куда == null && this.вылазка != null && !ш.место(who.method_24515())) {
            this.вылазка.назад = true;
            this.отЗлыхНазад = true;
            this.отЗлыхОт = от;
            this.отЗлыхС = who.field_6012;
            McFriend.LOGGER.info("Боря: своя шахта — злых рядом {}, я в пещере, свой ход далеко: дальше не иду, по своим точкам назад к окну {}; я в {}", new Object[]{сколько, this.вылазка.окно.method_23854(), who.method_24515().method_23854()});
            return false;
        }
        if (куда == null) {
            this.неЗаложил(who, мир, ш, от, "тут не заложить, и своего хода рядом нет");
            return false;
        }
        this.отЗлыхКуда = куда;
        this.отЗлыхОт = от;
        this.отЗлыхС = who.field_6012;
        this.стоять(who);
        this.что = "отходит от злых";
        this.идти(who, куда, true);
        return true;
    }

    private void неЗаложил(BoryaEntity who, class_3218 мир, СвояШахта ш, class_1308 от, String почему) {
        class_2338 где = от.method_24515();
        ш.опасно(где);
        ш.согнал(где, List.of(), мир.method_8510());
        this.отЗлыхКуда = null;
        this.отЗлыхНеРаньше = who.field_6012 + 200;
        McFriend.LOGGER.info("Боря: своя шахта — злых рядом несколько, {}: место запомнил, туда не пойду; злой в {}, я в {}", new Object[]{почему, где.method_23854(), who.method_24515().method_23854()});
    }

    static boolean слушаетСам(BoryaEntity who) {
        return who.tasks().current() instanceof СамВШахту || ЗлойВШахте.свои(who);
    }

    private boolean слушает(BoryaEntity who, class_3218 мир) {
        if (this.глянулКуда != null && who.field_6012 >= this.глянулДо) {
            Gaze.отпустить(who, this.глянулКуда);
            this.глянулКуда = null;
        }
        if (who.field_6012 < this.слушаетДо) {
            this.что = "обернулся на звук";
            return true;
        }
        if (ПодЗемлёй.слушаетСам(who)) {
            return false;
        }
        Enemies враги = who.враги();
        class_1308 м = враги.услышан(who);
        if (м == null) {
            return false;
        }
        враги.оглянулся(м);
        long сейчас = мир.method_8510();
        this.слушал.values().removeIf(когда -> сейчас - когда > 600L);
        boolean знает = this.слушал.containsKey(м.method_5667());
        class_243 где = м.method_33571();
        double даль = м.method_5739((class_1297)who);
        boolean близко = даль < 8.0;
        String кто = м.method_5864().method_5897().getString();
        if (!знает && сейчас - this.обернулсяВ >= 400L && who.method_24828() && !who.method_5799() && !who.method_6101()) {
            this.слушал.put(м.method_5667(), сейчас);
            this.обернулсяВ = сейчас;
            this.слушаетДо = who.field_6012 + 30;
            who.стоятьНаЗвук(30);
            who.eyes().выходка(близко ? 5 : 15, 1.0f);
            if (близко) {
                who.eyes().вздрогнуть(где, 30);
            } else {
                who.eyes().оглянуться(где, 30);
            }
            this.что = "обернулся на звук";
            McFriend.LOGGER.info("Боря: своя шахта — услышал злого — {} в {} бл: встал, оборачиваюсь{}", new Object[]{кто, String.format(Locale.ROOT, "%.1f", даль), близко ? " рывком" : ""});
            return true;
        }
        if (знает) {
            this.слушал.put(м.method_5667(), сейчас);
        }
        if (близко) {
            who.eyes().выходка(5, 1.0f);
        }
        this.глянулКуда = Gaze.вПределахЗрачков(who, где);
        this.глянулДо = who.field_6012 + 20;
        who.eyes().глянуть(this.глянулКуда);
        McFriend.LOGGER.info("Боря: своя шахта — услышал злого — {} в {} бл: гляжу на ходу", (Object)кто, (Object)String.format(Locale.ROOT, "%.1f", даль));
        return false;
    }

    private void дело(BoryaEntity who) {
        this.делоВ = who.field_6012;
        this.местоВ = who.field_6012;
        this.делоГде = who.method_19538();
        this.застрял = 0;
    }

    private void сторож(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
        boolean ходит;
        if (this.делоГде == null || this.поиск != null) {
            int было = this.застрял;
            this.дело(who);
            this.застрял = this.поиск != null ? 0 : было;
            return;
        }
        if (who.method_19538().method_1022(this.делоГде) > 4.0) {
            this.местоВ = who.field_6012;
            this.делоГде = who.method_19538();
        }
        boolean стоит = who.field_6012 - this.местоВ >= 400;
        boolean bl = ходит = who.field_6012 - this.делоВ >= 1800;
        if (!стоит && !ходит) {
            return;
        }
        ++this.застрял;
        McFriend.LOGGER.info("Боря: своя шахта — застрял ({} раз): {} с без дела ({}), делал «{}», шёл к {}, я в {}, на ступени {} из {}, низ {}, трасса {} ступеней, жила {}, вылазка {}", new Object[]{this.застрял, (who.field_6012 - this.делоВ) / 20, стоит ? "на одном месте" : "на ходу", this.что, this.иду == null ? "—" : this.иду.method_23854(), who.method_24515().method_23854(), ш.гдеЯ(who), ш.ступени().size(), ш.есть() ? ш.низ().method_23854() : "—", this.план.size(), this.добыча != null, this.вылазка != null});
        if (this.застрял >= 2) {
            this.домой(who, мир, ш, п, "застрял");
            return;
        }
        this.кончитьДобычу(who, мир, п, "застрял");
        this.стоять(who);
        this.иду = null;
        this.неДошёл = 0;
        this.план.clear();
        this.осмотрелНа = -2;
        this.осмотрелТут = null;
        this.наЭтаже = -1;
        if (this.вылазка != null) {
            this.вылазка.назад = true;
        }
        this.делоВ = who.field_6012;
        this.местоВ = who.field_6012;
        this.делоГде = who.method_19538();
    }

    private void гость(BoryaEntity who, class_3218 мир, СвояШахта.Поход п) {
        class_1657 ты;
        if (who.field_6012 % 10 != 0 || !п.бросил.isEmpty()) {
            return;
        }
        class_1657 class_16572 = ты = п.чей == null ? null : мир.method_18470(п.чей);
        if (ты == null || !ты.method_5805() || ты.method_7325()) {
            this.уходит = 0;
            return;
        }
        double даль = ты.method_5739((class_1297)who);
        if (!п.гость) {
            if (даль <= 10.0 && Where.подЗемлёй(мир, who.method_24515()) && Where.подЗемлёй(мир, ты.method_24515())) {
                п.гость = true;
                this.тыБыл = ты.method_19538();
                this.уходит = 0;
                who.ответить(Lines.САМ_В_ШАХТУ_ТЫ_ПРИШЁЛ, ты);
                McFriend.LOGGER.info("Боря: своя шахта — ты пришёл ко мне ({} бл): рад, копаю дальше; уйдёшь — пойду с тобой", (Object)((int)даль));
            }
            return;
        }
        if (даль <= 24.0 || this.тыБыл == null) {
            this.тыБыл = ты.method_19538();
            this.уходит = 0;
            return;
        }
        if (ты.method_19538().method_1022(this.тыБыл) < 12.0) {
            this.уходит = 0;
            return;
        }
        this.уходит += 10;
        if (this.уходит >= 100) {
            п.бросил = "ты уходишь";
            п.заМной = true;
            who.ответить(Lines.САМ_В_ШАХТУ_Я_С_ТОБОЙ, ты);
            McFriend.LOGGER.info("Боря: своя шахта — ты уходишь ({} бл от меня): иду с тобой, отдам, что накопал ({} из {})", new Object[]{(int)даль, п.всего(), п.норма});
        }
    }

    private static boolean терпит(String пора) {
        return "норма".equals(пора) || "20 минут".equals(пора);
    }

    private String пораДомой(BoryaEntity who, class_3218 мир, СвояШахта.Поход п) {
        if (!п.бросил.isEmpty()) {
            return п.бросил;
        }
        if (п.набрал()) {
            return "норма";
        }
        if (мир.method_8510() - п.начат >= 24000L) {
            return "20 минут";
        }
        if (Tiredness.устал(who)) {
            return "устал";
        }
        if (!who.естьКирка()) {
            return "нет кирки";
        }
        if (who.meters().value("сытость") < 3.0) {
            if (Where.подЗемлёй(мир, who.method_24515())) {
                return "голоден";
            }
            if (this.ждётЕды(who, мир) && мир.method_8510() - this.голоденС >= 600L) {
                McFriend.LOGGER.info("Боря: своя шахта — {} с голоден, еды с собой нет: в шахту не пойду", (Object)30L);
                return "голоден";
            }
        } else {
            this.голоденС = -1L;
        }
        if (who.method_6032() <= who.method_6063() / 2.0f) {
            return "мало здоровья";
        }
        return null;
    }

    private boolean ждётЕды(BoryaEntity who, class_3218 мир) {
        if (who.meters().value("сытость") >= 3.0 || Where.подЗемлёй(мир, who.method_24515()) || СамВШахту.естьЕда(who)) {
            this.голоденС = -1L;
            return false;
        }
        if (this.голоденС < 0L) {
            this.голоденС = мир.method_8510();
            McFriend.LOGGER.info("Боря: своя шахта — голоден (сытость {}), еды с собой нет: в шахту пока не иду, жду еды", (Object)String.format(Locale.ROOT, "%.1f", who.meters().value("сытость")));
        }
        return true;
    }

    private static boolean естьЕда(BoryaEntity who) {
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            class_1799 s = who.bag().method_5438(i);
            if (!s.method_57826(class_9334.field_50075) || s.method_31574(class_1802.field_8463) || s.method_31574(class_1802.field_8367)) continue;
            return true;
        }
        return false;
    }

    private void домой(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, String почему) {
        п.бросил = почему;
        п.шаг = ш.есть() ? СвояШахта.Шаг.НАВЕРХ : СвояШахта.Шаг.ОТДАТЬ;
        this.кончитьДобычу(who, мир, п, почему);
        who.кирка().самОт = null;
        this.поиск = null;
        this.план.clear();
        this.неДошёл = 0;
        this.иду = null;
        this.наЭтаже = -1;
        this.поЛестнице = false;
        this.срывов = 0;
        this.дошёлДо = -1;
        this.неЧинится = null;
        this.чиню = null;
        if (this.вылазка != null) {
            this.вылазка.назад = true;
        }
        if (this.бью != null) {
            мир.method_8517(who.method_5628(), this.бью, -1);
            this.бью = null;
        }
        McFriend.LOGGER.info("Боря: своя шахта — домой ({}): руды {} из {} ({}/{}/{}), прошло {} с, я в {}", new Object[]{почему, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2], (мир.method_8510() - п.начат) / 20L, who.method_24515().method_23854()});
    }

    private void послеОпасности(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, СвояШахта.Согнали с) {
        Object что;
        boolean домЗаСтеной;
        int этаж;
        if (мир.method_8510() - this.согналиВ >= 600L) {
            ++п.согнали;
        }
        this.согналиВ = мир.method_8510();
        class_2338 я = who.method_24515();
        boolean былВПещере = this.прерванВПещере || this.вылазка != null;
        this.вылазка = null;
        class_2338 где = this.прерванГде != null ? this.прерванГде : я;
        Кирка к = who.кирка();
        if (к.жила != null) {
            class_2338 было = к.самОт;
            к.самОт = было != null ? было : я.method_10062();
            к.бросить(мир, "опасное место");
            к.самОт = было;
        }
        int стенаНа = -1;
        class_2338 стенаКлетка = с.стена().isEmpty() ? null : с.стена().get(0);
        block0: for (int i = 0; i < ш.ступени().size() && стенаНа < 0; ++i) {
            class_2338 ст = ш.ступени().get(i);
            for (class_2338 кл : с.стена()) {
                if (ст.method_10263() != кл.method_10263() || ст.method_10260() != кл.method_10260() || кл.method_10264() < ст.method_10264() || кл.method_10264() > ст.method_10264() + 2) continue;
                стенаНа = i;
                стенаКлетка = кл;
                continue block0;
            }
        }
        int ступень = ш.гдеЯ(who);
        int n = этаж = ступень < 0 ? ш.этажГде(who) : -1;
        if (ступень < 0) {
            ступень = этаж >= 0 && ш.этаж(этаж).начат() ? ш.ступени().indexOf(ш.этаж(этаж).площадка()) : ш.ближняя(who);
        }
        boolean bl = домЗаСтеной = стенаНа >= 0 && (стенаНа < ступень || стенаНа == ступень && стенаКлетка.method_10264() >= я.method_10264());
        if (!домЗаСтеной && стенаНа < 0 && стенаКлетка != null && этаж >= 0 && ш.этаж(этаж).начат()) {
            СвояШахта.Этаж э = ш.этаж(этаж);
            class_2338 п0 = э.площадка();
            boolean bl2 = домЗаСтеной = э.коридорГде(стенаКлетка) >= 0 && э.коридорГде(стенаКлетка) == э.коридорГде(я) && стенаКлетка.method_19455((class_2382)п0) < я.method_19455((class_2382)п0);
        }
        if (домЗаСтеной) {
            int коридор;
            int брошено;
            this.камня = 2;
            ЗлойВШахте.ходЗлых(who, мир, this.камня);
            int n2 = брошено = стенаНа >= 1 ? ш.обрезать(стенаНа - 1) : 0;
            if (этаж >= 0 && стенаНа < 0 && (коридор = ш.этаж(этаж).коридорГде(я)) >= 0) {
                ш.этаж(этаж).закрыть(коридор);
            }
            McFriend.LOGGER.info("Боря: своя шахта — тут опасно (злой был в {}), он между мной и выходом: домой, наверх выберусь сам{}; согнали {} раз за поход; я в {}", new Object[]{с.злой().method_23854(), брошено > 0 ? ", лестницу от стены вниз бросаю (ступеней " + брошено + ")" : "", п.согнали, я.method_23854()});
            this.вылазка = null;
            if (п.шаг == СвояШахта.Шаг.ВНИЗ) {
                this.домой(who, мир, ш, п, "злые");
            }
            this.вылазка = null;
            this.выбираюсь = true;
            ш.наверхСам(true);
            this.послалВ = who.field_6012 - 20;
            return;
        }
        int ниже = -1;
        for (int i = ступень + 1; стенаНа < 0 && !былВПещере && this.прерванЭтаж < 0 && i < ш.ступени().size() && ниже < 0; ++i) {
            if (!ш.ступени().get(i).method_19771((class_2382)с.злой(), 8.0)) continue;
            ниже = i;
        }
        if (стенаНа >= 0 || ниже >= 0) {
            int до = стенаНа >= 0 ? Math.max(0, стенаНа - 1) : Math.max(0, ступень);
            int брошено = ш.обрезать(до);
            this.план.clear();
            this.поиск = null;
            this.упёрлась = false;
            this.безТрассы = 0;
            что = "лестницу ниже ступени " + до + " бросаю (ступеней " + брошено + "), новую поведу в сторону";
        } else if (былВПещере) {
            что = "в ту пещеру больше не загляну";
        } else if (this.прерванЭтаж >= 0 && ш.этаж(this.прерванЭтаж).начат()) {
            СвояШахта.Этаж э = ш.этаж(this.прерванЭтаж);
            int коридор = э.коридорГде(где);
            if (коридор < 0) {
                СвояШахта.Забой з = э.следующий();
                int n3 = коридор = з == null ? -1 : з.коридор();
            }
            if (коридор >= 0) {
                э.закрыть(коридор);
            }
            что = коридор < 0 ? "этаж " + (this.прерванЭтаж + 1) + " и так кончен" : "коридор этажа " + (this.прерванЭтаж + 1) + (коридор == 0 ? " вправо" : " влево") + " от лестницы бросаю, " + (э.следующий() == null ? "этаж кончен" : "копаю в другую сторону");
        } else {
            что = "туда больше не пойду";
        }
        McFriend.LOGGER.info("Боря: своя шахта — тут опасно (злой был в {}): {}; согнали {} раз за поход; я в {}", new Object[]{с.злой().method_23854(), что, п.согнали, я.method_23854()});
        if (п.согнали >= 3 && п.шаг == СвояШахта.Шаг.ВНИЗ) {
            this.домой(who, мир, ш, п, "злые");
        }
    }

    private void место(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
        if (ш.есть()) {
            п.шаг = СвояШахта.Шаг.ВНИЗ;
            return;
        }
        if (this.местаПохода != п.начат) {
            this.местаПохода = п.начат;
            this.плохиеМеста.clear();
            this.неДойти.clear();
        }
        if (!this.назадСчитан(who, мир, п)) {
            this.что = "ищет место для шахты";
            this.стоять(who);
            return;
        }
        if (this.кандидат == null) {
            this.кандидат = this.найтиМесто(who, мир);
            if (this.кандидат == null) {
                McFriend.LOGGER.info("Боря: своя шахта — места для входа нет (смотрел {} мест, не дошёл до {})", (Object)this.плохиеМеста.size(), (Object)this.неДойти.size());
                this.назад = null;
                this.домой(who, мир, ш, п, "нет места");
                return;
            }
            this.неДошёл = 0;
            HomeMemory.Дом дом = who.дом().дом();
            McFriend.LOGGER.info("Боря: своя шахта — место входа {}, от края дома {}", (Object)this.кандидат.method_23854(), (Object)(дом == null ? "дома нет" : String.format(Locale.ROOT, "%.0f бл", ЗапасБлоков.отКраяДома(дом, (double)this.кандидат.method_10263() + 0.5, (double)this.кандидат.method_10260() + 0.5))));
        }
        this.что = "ищет место для шахты";
        if (who.method_5707(class_243.method_24955((class_2382)this.кандидат)) > 6.25) {
            this.идти(who, this.кандидат, false);
            if (this.неДошёл >= 6) {
                McFriend.LOGGER.info("Боря: своя шахта — до места {} не дойти (я в {}): рядом с ним больше не ищу; таких мест {}", new Object[]{this.кандидат.method_23854(), who.method_24515().method_23854(), this.неДойти.size() + 1});
                this.плохиеМеста.add(this.кандидат.method_10063());
                this.неДойти.add(this.кандидат);
                this.кандидат = null;
                this.иду = null;
                this.неДошёл = 0;
                if (this.неДойти.size() >= 4) {
                    McFriend.LOGGER.info("Боря: своя шахта — места для входа нет: не дошёл до {} мест", (Object)this.неДойти.size());
                    this.домой(who, мир, ш, п, "нет места");
                }
            }
            return;
        }
        this.стоять(who);
        if (this.поиск == null) {
            this.поиск = new Трасса(мир, who, ш, this.кандидат, -1, -58);
        }
        if (!this.поиск.шаг(1000)) {
            return;
        }
        List<class_2338> путь = this.поиск.путь();
        int узлов = this.поиск.узлов();
        boolean доДна = this.поиск.доЦели();
        this.поиск = null;
        if (путь == null || путь.isEmpty() || путь.get(путь.size() - 1).method_10264() > СвояШахта.ЭТАЖИ[0]) {
            McFriend.LOGGER.info("Боря: своя шахта — от {} лестницу не проложить (узлов {}): ищу другое место", (Object)this.кандидат.method_23854(), (Object)узлов);
            this.плохиеМеста.add(this.кандидат.method_10063());
            this.кандидат = null;
            if (this.плохиеМеста.size() >= 8) {
                this.домой(who, мир, ш, п, "нет места");
            }
            return;
        }
        ш.основать(this.кандидат);
        this.назад = null;
        this.план.clear();
        this.план.addAll(путь);
        п.шаг = СвояШахта.Шаг.ВНИЗ;
        McFriend.LOGGER.info("Боря: своя шахта — вход в {}, лестница {}: ступеней {}, поворотов {}, узлов поиска {}", new Object[]{this.кандидат.method_23854(), доДна ? "до дна" : "до высоты " + путь.get(путь.size() - 1).method_10264() + " (до дна не пройти)", путь.size(), СамВШахту.повороты(this.кандидат, путь), узлов});
        this.кандидат = null;
    }

    private static int повороты(class_2338 от, List<class_2338> путь) {
        int повороты = 0;
        int было = -1;
        class_2338 прошлая = от;
        for (class_2338 с : путь) {
            int сторона = Трасса.сторона(прошлая, с);
            if (было >= 0 && сторона != было) {
                ++повороты;
            }
            было = сторона;
            прошлая = с;
        }
        return повороты;
    }

    private class_2338 найтиМесто(BoryaEntity who, class_3218 мир) {
        Set<Long> назад = this.назад;
        class_2338 место = this.найтиМесто(who, мир, назад);
        if (назад == null) {
            return место;
        }
        class_2338 безПравила = this.найтиМесто(who, мир, null);
        if (место == null) {
            McFriend.LOGGER.info("Боря: своя шахта — мест входа, откуда дойду назад пешком, нет (клеток обхода {}): беру, как раньше, {}", (Object)назад.size(), (Object)(безПравила == null ? "и так места нет" : безПравила.method_23854()));
            return безПравила;
        }
        if (!место.equals((Object)безПравила)) {
            McFriend.LOGGER.info("Боря: своя шахта — место входа {} вместо ближнего {}: от ближнего пешком назад не дойти", (Object)место.method_23854(), (Object)(безПравила == null ? "—" : безПравила.method_23854()));
        }
        return место;
    }

    private class_2338 найтиМесто(BoryaEntity who, class_3218 мир, Set<Long> назад) {
        int[] счёт = new int[НЕ_ВХОД.length];
        class_2338 место = this.найтиМесто(who, мир, true, счёт, назад);
        if (место != null) {
            return место;
        }
        int[] проще = new int[НЕ_ВХОД.length];
        место = this.найтиМесто(who, мир, false, проще, назад);
        McFriend.LOGGER.info("Боря: своя шахта — хорошего места для входа нет ({}); {}", (Object)СамВШахту.почемуНет(счёт), (Object)(место == null ? "и попроще нет (" + СамВШахту.почемуНет(проще) + ")" : "беру попроще, на сыпучем или под листвой: " + место.method_23854()));
        return место;
    }

    private boolean назадСчитан(BoryaEntity who, class_3218 мир, СвояШахта.Поход п) {
        if (this.назадПоход == п.начат && this.назадГотов) {
            return true;
        }
        HomeMemory.Дом дом = who.дом().дом();
        class_2338 я = who.method_24515();
        int cx = дом != null ? (int)Math.floor(дом.x()) : я.method_10263();
        int cz = дом != null ? (int)Math.floor(дом.z()) : я.method_10260();
        int размах = (дом != null ? 96 : 24) + 8;
        double рост = who.method_17682();
        if (this.назадПоход != п.начат || this.назадОчередь == null) {
            this.назадПоход = п.начат;
            this.назадГотов = false;
            this.назадТиков = 0;
            this.назад = new HashSet<Long>();
            this.назадОчередь = new ArrayDeque();
            if (Terrain.standable((class_1922)мир, я, рост) && this.назад.add(я.method_10063())) {
                this.назадОчередь.add(я);
            }
            for (int dx = -4; дом != null && dx <= 4; ++dx) {
                for (int dz = -4; dz <= 4; ++dz) {
                    for (int dy = -1; dy <= 1; ++dy) {
                        class_2338 к = class_2338.method_49637((double)(дом.x() + (double)dx), (double)(дом.низ() + dy), (double)(дом.z() + (double)dz));
                        if (!(Math.hypot((double)к.method_10263() + 0.5 - дом.x(), (double)к.method_10260() + 0.5 - дом.z()) <= 3.5) || !мир.method_22340(к) || Terrain.wet((class_1922)мир, к) || !Terrain.standable((class_1922)мир, к, рост) || !this.назад.add(к.method_10063())) continue;
                        this.назадОчередь.add(к);
                    }
                }
            }
        }
        ArrayDeque<class_2338> очередь = this.назадОчередь;
        Set<Long> были = this.назад;
        int взято = 0;
        ++this.назадТиков;
        while (!очередь.isEmpty() && были.size() < 40000 && взято++ < 500) {
            class_2338 сюда = очередь.poll();
            for (class_2350 сторона : class_2350.class_2353.field_11062) {
                for (int dy : НАЗАД_ШАГИ) {
                    class_2338 оттуда = сюда.method_10093(сторона).method_10086(dy);
                    if (Math.abs(оттуда.method_10263() - cx) > размах || Math.abs(оттуда.method_10260() - cz) > размах || были.contains(оттуда.method_10063()) || !мир.method_22340(оттуда) || Terrain.wet((class_1922)мир, оттуда) || !Terrain.standable((class_1922)мир, оттуда, рост)) continue;
                    boolean пусто = true;
                    for (int y = 2; y <= dy + 1 && пусто; ++y) {
                        class_2338 над = сюда.method_10086(y);
                        пусто = мир.method_8320(над).method_26220((class_1922)мир, над).method_1110();
                    }
                    if (!пусто) continue;
                    были.add(оттуда.method_10063());
                    очередь.add(оттуда);
                }
            }
        }
        if (!очередь.isEmpty() && были.size() < 40000) {
            return false;
        }
        McFriend.LOGGER.info("Боря: своя шахта — откуда дойду назад пешком: клеток {}{}, сосчитано за {} тиков", new Object[]{были.size(), очередь.isEmpty() ? "" : " (больше не считаю)", this.назадТиков});
        this.назадГотов = true;
        this.назадОчередь = null;
        return true;
    }

    private static String почемуНет(int[] счёт) {
        StringBuilder с = new StringBuilder();
        for (int i = 1; i < счёт.length; ++i) {
            if (счёт[i] <= 0) continue;
            с.append(с.length() == 0 ? "" : ", ").append(НЕ_ВХОД[i]).append(' ').append(счёт[i]);
        }
        return с.length() == 0 ? "клеток в кольце нет" : "клеток: " + String.valueOf(с);
    }

    private class_2338 найтиМесто(BoryaEntity who, class_3218 мир, boolean строго, int[] счёт, Set<Long> назад) {
        HomeMemory.Дом дом = who.дом().дом();
        class_2338 я = who.method_24515();
        int cx = дом != null ? (int)Math.floor(дом.x()) : я.method_10263();
        int cz = дом != null ? (int)Math.floor(дом.z()) : я.method_10260();
        int размах = дом != null ? 96 : 24;
        class_2338 лучшее = null;
        double лучше = Double.MAX_VALUE;
        class_2338.class_2339 p = new class_2338.class_2339();
        for (int dx = -размах; dx <= размах; dx += 2) {
            for (int dz = -размах; dz <= размах; dz += 2) {
                double край;
                double даль;
                int x = cx + dx;
                int z = cz + dz;
                p.method_10103(x, я.method_10264(), z);
                if (дом == null ? (даль = Math.hypot(dx, dz)) < 6.0 || даль > 24.0 : (край = ЗапасБлоков.отКраяДома(дом, (double)x + 0.5, (double)z + 0.5)) < 36.0 || край > 64.0) continue;
                if (!мир.method_8477((class_2338)p)) {
                    счёт[9] = счёт[9] + 1;
                    continue;
                }
                int y = мир.method_8624(class_2902.class_2903.field_13203, x, z);
                p.method_10103(x, y, z);
                double даль2 = p.method_10262((class_2382)я);
                if (даль2 >= лучше) continue;
                if (this.плохиеМеста.contains(p.method_10063())) {
                    счёт[7] = счёт[7] + 1;
                    continue;
                }
                boolean тотЖеБерег = false;
                for (class_2338 н : this.неДойти) {
                    if (!(Math.hypot(н.method_10263() - x, н.method_10260() - z) < 12.0)) continue;
                    тотЖеБерег = true;
                    break;
                }
                if (тотЖеБерег) {
                    счёт[8] = счёт[8] + 1;
                    continue;
                }
                int почему = СамВШахту.вход(мир, who, (class_2338)p, строго);
                if (почему != 0) {
                    int n = почему;
                    счёт[n] = счёт[n] + 1;
                    continue;
                }
                if (назад != null && !назад.contains(p.method_10063())) {
                    счёт[10] = счёт[10] + 1;
                    continue;
                }
                лучшее = p.method_10062();
                лучше = даль2;
            }
        }
        return лучшее;
    }

    private static int вход(class_3218 мир, BoryaEntity who, class_2338 ноги, boolean строго) {
        boolean природное;
        class_2338 пол = ноги.method_10074();
        class_2680 земля = мир.method_8320(пол);
        boolean bl = природное = Terrain.natural(земля) || земля.method_26164(class_3481.field_36265) || земля.method_27852(class_2246.field_9979) || земля.method_27852(class_2246.field_10344);
        if (!природное || !земля.method_26206((class_1922)мир, пол, class_2350.field_11036) || земля.method_26164(class_3481.field_15503)) {
            return 1;
        }
        if (строго && земля.method_26204() instanceof class_2346) {
            return 2;
        }
        if (строго && !мир.method_8311(ноги)) {
            return 3;
        }
        if (!Terrain.standable((class_1922)мир, ноги, who.method_17682())) {
            return 4;
        }
        if (Placed.of(мир).естьРядом(ноги, 3)) {
            return 5;
        }
        for (class_2338 к : class_2338.method_10097((class_2338)ноги.method_10069(-4, -3, -4), (class_2338)ноги.method_10069(4, 1, 4))) {
            if (мир.method_8316(к).method_15769()) continue;
            return 6;
        }
        return 0;
    }

    private void вниз(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
        int низ;
        boolean конец;
        int этаж;
        if (!ш.есть()) {
            п.шаг = СвояШахта.Шаг.МЕСТО;
            return;
        }
        if (this.добывать(who, мир, ш, п)) {
            this.поЛестнице = false;
            return;
        }
        if (this.вылазка != null) {
            this.поЛестнице = false;
            this.вылазка(who, мир, ш, п);
            return;
        }
        int я = ш.гдеЯ(who);
        int n = this.наЭтаже >= 0 ? this.наЭтаже : (этаж = я < 0 ? ш.этажГде(who) : -1);
        if (этаж >= 0 && this.этаж(who, мир, ш, п, этаж, я)) {
            this.поЛестнице = false;
            return;
        }
        if (я < 0) {
            this.сорвался(who);
            if (this.кЛестнице(who, мир, ш)) {
                this.домой(who, мир, ш, п, "до шахты не дойти");
            }
            return;
        }
        this.выбираюсь = false;
        this.кСтупени = null;
        if (я != this.осмотрелНа) {
            this.осмотрелНа = я;
            if (this.вПещеру(who, мир, ш, п)) {
                return;
            }
        }
        class_2338 ступень = ш.ступени().get(я);
        int пояс = СвояШахта.пояс(ступень.method_10264());
        п.перенестиВниз(пояс);
        boolean bl = конец = я == ш.ступени().size() - 1 && (ступень.method_10264() <= -58 || this.упёрлась);
        if (п.надо(пояс) && (СвояШахта.высотаЭтажа(пояс, ступень.method_10264()) || конец)) {
            boolean новый;
            СвояШахта.Этаж э = ш.этаж(пояс);
            boolean bl2 = !э.начат() ? ступень.method_10264() == СвояШахта.ЭТАЖИ[пояс] || конец : (!э.площадка().equals((Object)ступень) && э.следующий() == null && (пояс == 2 ? ступень.method_10264() > э.площадка().method_10264() : ступень.method_10264() < э.площадка().method_10264()) ? true : (новый = false));
            if (новый) {
                int вдоль = я > 0 ? Трасса.сторона(ш.ступени().get(я - 1), ступень) : 0;
                ш.начатьЭтаж(пояс, ступень, Math.max(0, вдоль));
                this.этажПройден[пояс] = false;
                McFriend.LOGGER.info("Боря: своя шахта — начинаю этаж пояса {} на высоте {} от площадки {}", new Object[]{пояс + 1, ступень.method_10264(), ступень.method_23854()});
            }
            if (э.начат() && э.площадка().equals((Object)ступень) && !this.этажПройден[пояс]) {
                if (э.следующий() != null) {
                    this.наЭтаже = пояс;
                    this.пустых = 0;
                    return;
                }
                this.этажПройден[пояс] = true;
            }
        }
        if (я < (низ = ш.ступени().size() - 1)) {
            if (я > this.дошёлДо) {
                this.дошёлДо = я;
                this.срывов = 0;
                this.дело(who);
            }
            if (this.чинить(who, мир, ш, п, я, я + 1)) {
                return;
            }
            this.что = "спускается";
            this.поЛестнице = true;
            this.идти(who, ш.ступени().get(Math.min(низ, я + 6)), this.срывов < 2);
            if (this.неДошёл >= 6 || this.срывов >= 6) {
                this.домой(who, мир, ш, п, "лестницу завалило");
            }
            return;
        }
        if (ш.низ().method_10264() <= -58 || this.упёрлась) {
            int последний = СвояШахта.пояс(ш.низ().method_10264());
            СвояШахта.Этаж нижний = ш.этаж(последний);
            if (п.надо(последний) && нижний.начат() && нижний.следующий() == null) {
                int выше = нижний.площадка().method_10264() + 5;
                int к = -1;
                for (int i = ш.ступени().size() - 1; i >= 0 && СвояШахта.пояс(выше) == последний && выше <= ш.низ().method_10264() + 20; --i) {
                    if (ш.ступени().get(i).method_10264() != выше) continue;
                    к = i;
                    break;
                }
                if (к >= 0) {
                    this.что = "поднимается на этаж выше";
                    this.идти(who, ш.ступени().get(к), true);
                    return;
                }
            }
            this.домой(who, мир, ш, п, this.упёрлась ? "лестница упёрлась" : "дно");
            return;
        }
        this.копатьСтупень(who, мир, ш, п);
    }

    private boolean вПещеру(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
        class_2338 я = who.method_24515();
        if (я.equals((Object)this.окноСмотрел) || !п.надо(СвояШахта.пояс(я.method_10264())) || !ш.место(я) || !Where.подЗемлёй(мир, я)) {
            return false;
        }
        if (!БЕЗ_МНОГО_ЗЛЫХ && ЗлойВШахте.многоЗлых(who, мир) != null) {
            return false;
        }
        this.окноСмотрел = я.method_10062();
        class_2338 куда = Вылазка.дальше(мир, who, ш, я, this.дошёл, true);
        if (куда == null) {
            return false;
        }
        this.вылазка = new Вылазка(я, who.field_6012);
        this.вылазка.путь.add(куда);
        this.неДошёл = 0;
        this.осмотрелТут = null;
        McFriend.LOGGER.info("Боря: своя шахта — из {} виден проход в пещеру, где я не был: загляну (первая точка {})", (Object)я.method_23854(), (Object)куда.method_23854());
        return true;
    }

    private void вылазка(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
        boolean тут;
        Вылазка в = this.вылазка;
        class_2338 я = who.method_24515();
        if (!в.назад) {
            String хватит;
            String string = !п.надо(СвояШахта.пояс(в.окно.method_10264())) ? "доля пояса набрана" : (who.field_6012 - в.начал > 3600 ? "три минуты прошли" : (хватит = в.длина() > 48.0 ? "далеко от шахты" : null));
            if (хватит != null) {
                McFriend.LOGGER.info("Боря: своя шахта — из пещеры назад ({}); точек пути {}, руды {} из {}", new Object[]{хватит, в.путь.size(), п.всего(), п.норма});
                в.назад = true;
            }
        }
        this.что = в.назад ? "возвращается из пещеры" : "осматривает пещеру";
        class_2338 цель = в.путь.isEmpty() ? в.окно : в.путь.get(в.путь.size() - 1);
        boolean bl = тут = Math.abs(я.method_10264() - цель.method_10264()) <= 1 && who.method_5707(class_243.method_24955((class_2382)цель)) <= 1.6900000000000002;
        if (!тут) {
            this.идти(who, цель, true);
            if (this.неДошёл >= 3) {
                this.неДошёл = 0;
                this.иду = null;
                if (в.путь.isEmpty()) {
                    McFriend.LOGGER.info("Боря: своя шахта — из пещеры к окну {} не пройти; я в {}", (Object)в.окно.method_23854(), (Object)я.method_23854());
                    this.вылазка = null;
                } else {
                    ш.крошка(в.путь.get(в.путь.size() - 1));
                    в.путь.remove(в.путь.size() - 1);
                }
            }
            return;
        }
        this.неДошёл = 0;
        if (в.путь.isEmpty()) {
            McFriend.LOGGER.info("Боря: своя шахта — вернулся из пещеры в свой ход {}; руды {} из {}", new Object[]{в.окно.method_23854(), п.всего(), п.норма});
            this.вылазка = null;
            this.осмотрелНа = -2;
            this.осмотрелТут = null;
            return;
        }
        if (в.назад) {
            ш.крошка(цель);
            в.путь.remove(в.путь.size() - 1);
            return;
        }
        ш.крошка(цель);
        this.дело(who);
        class_2338 дальше = Вылазка.дальше(мир, who, ш, я, this.дошёл, false);
        if (дальше == null) {
            в.путь.remove(в.путь.size() - 1);
            return;
        }
        в.путь.add(дальше);
    }

    private boolean кЛестнице(BoryaEntity who, class_3218 мир, СвояШахта ш) {
        boolean наверху = Surface.outside(мир, who.method_24515());
        if (this.выбираюсь && !наверху) {
            this.что = "выбирается наверх";
            if (!this.иду(who) && who.field_6012 - this.послалВ >= 20) {
                who.пешком(false);
                if (who.выбратьсяНаверх()) {
                    this.trip = who.trip();
                    this.послалВ = who.field_6012;
                }
            }
            return false;
        }
        if (this.выбираюсь) {
            this.выбираюсь = false;
            this.неДошёл = 0;
            this.кСтупени = null;
        }
        if (this.кСтупени == null || !ш.место(this.кСтупени)) {
            int ближняя = наверху ? 0 : ш.ближняя(who);
            this.кСтупени = ш.ступени().get(ближняя);
            this.кСтупениВход = ближняя == 0;
        }
        this.что = this.кСтупениВход ? "идёт к своей шахте" : "возвращается на лестницу";
        this.идти(who, this.кСтупени, false);
        if (this.неДошёл >= 3) {
            this.кСтупени = null;
            if (наверху) {
                return true;
            }
            McFriend.LOGGER.info("Боря: своя шахта — до лестницы отсюда не дойти, выбираюсь наверх и пойду к входу; я в {}", (Object)who.method_24515().method_23854());
            this.выбираюсь = true;
            this.неДошёл = 0;
            this.стоять(who);
        }
        return false;
    }

    private boolean этаж(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, int пояс, int наСтупени) {
        СвояШахта.Забой з;
        boolean нижеНекуда;
        СвояШахта.Этаж э = ш.этаж(пояс);
        if (!э.начат()) {
            this.наЭтаже = -1;
            return false;
        }
        this.наЭтаже = пояс;
        class_2338 я = who.method_24515();
        if (!я.equals((Object)this.осмотрелТут)) {
            this.осмотрелТут = я.method_10062();
            if (this.вПещеру(who, мир, ш, п)) {
                return true;
            }
        }
        boolean bl = нижеНекуда = пояс == СвояШахта.пояс(ш.низ().method_10264()) && (ш.низ().method_10264() <= -58 || this.упёрлась);
        if (this.пустых >= 100 && !this.этажПройден[пояс] && !нижеНекуда) {
            McFriend.LOGGER.info("Боря: своя шахта — этаж пояса {} не даёт нужной руды ({} блоков камня подряд): иду ниже; руды {} из {} ({}/{}/{})", new Object[]{пояс + 1, this.пустых, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2]});
            this.этажПройден[пояс] = true;
        }
        СвояШахта.Забой забой = з = п.надо(пояс) && !this.этажПройден[пояс] ? э.следующий() : null;
        if (з == null) {
            this.этажПройден[пояс] = true;
            if (наСтупени >= 0) {
                this.наЭтаже = -1;
                this.неДошёл = 0;
                this.мостик = 0;
                McFriend.LOGGER.info("Боря: своя шахта — с этажа {} вернулся на лестницу; руды {} из {} ({}/{}/{})", new Object[]{пояс + 1, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2]});
                return false;
            }
            this.что = "возвращается на лестницу";
            this.идти(who, э.площадка(), true);
            return true;
        }
        String string = this.что = з.ветка() < 0 ? "копает коридор" : "копает ветку";
        if (!(я.equals((Object)з.от()) || я.method_10264() == з.от().method_10264() && who.method_5707(class_243.method_24955((class_2382)з.от())) <= 0.48999999999999994)) {
            this.идти(who, з.от(), true);
            if (this.неДошёл >= 6) {
                this.упёрся(э, з, "к забою не пройти");
            }
            return true;
        }
        Placed твоё = Placed.of(мир);
        if (this.жарко(мир, з.к())) {
            this.упёрся(э, з, "лава ближе трёх клеток");
            return true;
        }
        for (int i = 1; i >= 0; --i) {
            class_2338 к = з.к().method_10086(i);
            class_2680 s = мир.method_8320(к);
            if (!s.method_26227().method_15769()) {
                this.упёрся(э, з, "вода или лава");
                return true;
            }
            if (Трасса.пусто(мир, к, s)) {
                if (!Трасса.вредит(s)) continue;
                this.упёрся(э, з, "опасное");
                return true;
            }
            if (!Трасса.ломается(мир, who, ш, твоё, к, s)) {
                this.упёрся(э, з, "нельзя ломать");
                return true;
            }
            this.стоять(who);
            if (ПодЗемлёй.руда(s) != null) {
                this.бить(who, мир, п, к, s);
            } else {
                this.копнуть(who, мир, к, s);
            }
            return true;
        }
        class_2338 пол = з.к().method_10074();
        class_2680 подНогами = мир.method_8320(пол);
        if (!подНогами.method_26227().method_15769()) {
            this.упёрся(э, з, "под ходом вода или лава");
            return true;
        }
        if (!подНогами.method_26206((class_1922)мир, пол, class_2350.field_11036)) {
            if (!Трасса.пусто(мир, пол, подНогами)) {
                this.упёрся(э, з, "под ходом не пол");
                return true;
            }
            if (this.мостик >= 10) {
                this.упёрся(э, з, "провал длиннее 10 блоков");
                this.мостик = 0;
                return true;
            }
            this.стоять(who);
            if (!Burrow.поставить(who, мир, пол)) {
                this.упёрся(э, з, "провал, а блоков нет");
                return true;
            }
            ++this.мостик;
            this.подложил = true;
            return true;
        }
        if (!this.подложил) {
            this.мостик = 0;
        }
        this.подложил = false;
        ш.прошёл(пояс, з);
        this.дело(who);
        return true;
    }

    private boolean жарко(class_3218 мир, class_2338 ноги) {
        if (!ноги.equals((Object)this.жарДля)) {
            Heat жар = Heat.of((class_1922)мир);
            this.жарДля = ноги.method_10062();
            this.жарТам = Math.min(Трасса.жарПосле(мир, жар, ноги), Трасса.жарПосле(мир, жар, ноги.method_10084())) <= 3;
        }
        return this.жарТам;
    }

    private void упёрся(СвояШахта.Этаж э, СвояШахта.Забой з, String почему) {
        McFriend.LOGGER.info("Боря: своя шахта — {} упёрся в {}: {}", new Object[]{з.ветка() < 0 ? "коридор" : "ветка", з.к().method_23854(), почему});
        э.упёрся(з);
        this.неДошёл = 0;
        this.иду = null;
    }

    private void копатьСтупень(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
        class_2338 след;
        class_2338 низ = ш.низ();
        if (this.план.isEmpty()) {
            this.стоять(who);
            this.что = "думает, куда копать";
            if (this.поиск == null) {
                List<class_2338> ступени = ш.ступени();
                int сторона = ступени.size() >= 2 ? Трасса.сторона(ступени.get(ступени.size() - 2), низ) : -1;
                this.поиск = new Трасса(мир, who, ш, низ, сторона, -58);
            }
            if (!this.поиск.шаг(1000)) {
                return;
            }
            List<class_2338> путь = this.поиск.путь();
            int узлов = this.поиск.узлов();
            this.поиск = null;
            if (путь == null || путь.isEmpty()) {
                McFriend.LOGGER.info("Боря: своя шахта — от {} лестницу дальше не проложить (узлов {}): тут её конец", (Object)низ.method_23854(), (Object)узлов);
                this.упёрлась = true;
                this.осмотрелНа = -2;
                return;
            }
            this.безТрассы = 0;
            this.план.addAll(путь);
            McFriend.LOGGER.info("Боря: своя шахта — трасса от {}: ещё ступеней {}, поворотов {}, узлов поиска {}", new Object[]{низ.method_23854(), путь.size(), СамВШахту.повороты(низ, путь), узлов});
        }
        if (Трасса.сторона(низ, след = this.план.peekFirst()) < 0 || след.method_10264() > низ.method_10264() || низ.method_10264() - след.method_10264() > 1) {
            this.план.clear();
            return;
        }
        this.что = "копает лестницу";
        switch (this.готовить(who, мир, ш, п, низ, след).ordinal()) {
            case 2: {
                this.переложить(who, this.плохоГде, this.плохоПочему);
                return;
            }
            case 1: {
                return;
            }
        }
        ш.добавить(след);
        this.план.pollFirst();
        this.дело(who);
    }

    private static String вокруг(class_3218 мир, BoryaEntity who, СвояШахта ш) {
        class_2338 я = who.method_24515();
        StringBuilder с = new StringBuilder("ноги ").append(я.method_23854()).append(", на земле ").append(who.method_24828());
        for (int dy = 2; dy >= -2; --dy) {
            с.append(" | y").append(dy > 0 ? "+" : "").append(dy).append(":");
            for (int dz = -1; dz <= 1; ++dz) {
                с.append(dz == -1 ? " " : " / ");
                for (int dx = -1; dx <= 1; ++dx) {
                    class_2338 к = я.method_10069(dx, dy, dz);
                    class_2680 s = мир.method_8320(к);
                    String имя = s.method_26215() ? "." : class_7923.field_41175.method_10221((Object)s.method_26204()).method_12832();
                    с.append(dx == -1 ? "" : " ").append(ш.место(к) ? "(С)" : "").append(имя);
                }
            }
        }
        с.append(" | рядом:");
        int рядом = 0;
        for (class_1297 кто : мир.method_8335((class_1297)who, who.method_5829().method_1014(2.0))) {
            с.append(' ').append(class_7923.field_41177.method_10221((Object)кто.method_5864()).method_12832()).append('@').append(кто.method_24515().method_23854());
            if (++рядом < 8) continue;
            break;
        }
        if (рядом == 0) {
            с.append(" никого");
        }
        if (who.method_5854() != null) {
            с.append(" | сидит в ").append(class_7923.field_41177.method_10221((Object)who.method_5854().method_5864()).method_12832());
        }
        return с.toString();
    }

    private Ступень нельзя(class_2338 где, String почему) {
        this.плохоГде = где;
        this.плохоПочему = почему;
        return Ступень.НЕЛЬЗЯ;
    }

    private Ступень готовить(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, class_2338 от, class_2338 след) {
        return this.готовить(who, мир, ш, п, от, след, false);
    }

    private Ступень готовить(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, class_2338 от, class_2338 след, boolean запас) {
        int выше;
        Placed твоё = Placed.of(мир);
        int n = выше = след.method_10264() < от.method_10264() || запас ? 2 : 1;
        if (this.жарко(мир, след)) {
            return this.нельзя(след, "лава ближе трёх клеток");
        }
        ArrayList<class_2338> клетки = new ArrayList<class_2338>(4);
        if (след.method_10264() > от.method_10264()) {
            клетки.add(от.method_10086(2));
        }
        for (int i = выше; i >= 0; --i) {
            клетки.add(след.method_10086(i));
        }
        for (class_2338 к : клетки) {
            class_2680 s = мир.method_8320(к);
            if (!s.method_26227().method_15769()) {
                return this.нельзя(к, "вода или лава");
            }
            if (Трасса.пусто(мир, к, s)) {
                if (!Трасса.вредит(s)) continue;
                return this.нельзя(к, "опасное");
            }
            if (!Трасса.ломается(мир, who, ш, твоё, к, s, this.лазКопает)) {
                return this.нельзя(к, "нельзя ломать");
            }
            this.стоять(who);
            if (ПодЗемлёй.руда(s) != null) {
                this.бить(who, мир, п, к, s);
            } else {
                this.копнуть(who, мир, к, s);
            }
            return Ступень.РАБОТАЮ;
        }
        class_2338 верх = след.method_10086(выше);
        if (!мир.method_18467(class_1540.class, new class_238((double)след.method_10263(), (double)след.method_10264(), (double)след.method_10260(), (double)след.method_10263() + 1.0, (double)след.method_10264() + 16.0, (double)след.method_10260() + 1.0)).isEmpty()) {
            this.стоять(who);
            return Ступень.РАБОТАЮ;
        }
        class_2338 над = верх.method_10084();
        class_2680 сверху = мир.method_8320(над);
        if (сверху.method_26204() instanceof class_2346 && class_2346.method_10128((class_2680)мир.method_8320(верх)) && Трасса.ломается(мир, who, ш, твоё, над, сверху, this.лазКопает)) {
            this.стоять(who);
            this.копнуть(who, мир, над, сверху);
            return Ступень.РАБОТАЮ;
        }
        class_2338 пол = след.method_10074();
        class_2680 подНогами = мир.method_8320(пол);
        if (!подНогами.method_26227().method_15769()) {
            return this.нельзя(пол, "под ступенью вода или лава");
        }
        if (!подНогами.method_26206((class_1922)мир, пол, class_2350.field_11036)) {
            if (!Трасса.пусто(мир, пол, подНогами)) {
                return this.нельзя(пол, "под ступенью не пол");
            }
            if (who.method_5829().method_994(new class_238(пол)) && !БЕЗ_СТОРОЖА_ПОДЪЁМА) {
                if (who.method_24515().equals((Object)от) || who.гдеСтоит().equals((Object)от)) {
                    if (!who.method_24515().equals((Object)от) && !от.equals((Object)this.крайСказал)) {
                        this.крайСказал = от;
                        McFriend.LOGGER.info("Боря: своя шахта — стою на краю своей ступени {}, серединой над {}: встаю на середину", (Object)от.method_23854(), (Object)who.method_24515().method_23854());
                    }
                    this.стоять(who);
                    class_243 v = who.method_18798();
                    who.method_18800(0.0, v.field_1351, 0.0);
                    who.method_5808((double)от.method_10263() + 0.5, who.method_23318(), (double)от.method_10260() + 0.5, who.method_36454(), who.method_36455());
                } else {
                    this.идти(who, от, true);
                }
                return Ступень.РАБОТАЮ;
            }
            this.стоять(who);
            if (БЕЗ_СТОРОЖА_ПОДЪЁМА && who.method_5829().method_994(new class_238(пол))) {
                if (who.method_24515().equals((Object)от)) {
                    class_243 v = who.method_18798();
                    who.method_18800(0.0, v.field_1351, 0.0);
                    who.method_5808((double)от.method_10263() + 0.5, who.method_23318(), (double)от.method_10260() + 0.5, who.method_36454(), who.method_36455());
                } else {
                    this.идти(who, от, true);
                }
                return Ступень.РАБОТАЮ;
            }
            if (!Burrow.поставить(who, мир, пол)) {
                McFriend.LOGGER.info("Боря: своя шахта — под ступень {} нечего подложить", (Object)след.method_23854());
                this.домой(who, мир, ш, п, "нет блоков");
            }
            return Ступень.РАБОТАЮ;
        }
        return Ступень.ГОТОВА;
    }

    private boolean чинить(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п, int от, int к) {
        class_2338 тут = ш.ступени().get(от);
        class_2338 след = ш.ступени().get(к);
        if (!who.method_24515().method_19771((class_2382)тут, 1.5)) {
            return false;
        }
        switch (this.готовить(who, мир, ш, п, тут, след).ordinal()) {
            case 1: {
                if (!след.equals((Object)this.чиню)) {
                    this.чиню = след;
                    McFriend.LOGGER.info("Боря: своя шахта — ступень {} не пройти: чиню её; я на ступени {}", (Object)след.method_23854(), (Object)тут.method_23854());
                }
                this.что = "чинит лестницу";
                return true;
            }
            case 2: {
                if (!след.equals((Object)this.неЧинится)) {
                    this.неЧинится = след;
                    McFriend.LOGGER.info("Боря: своя шахта — ступень {} не починить: {} в {}", new Object[]{след.method_23854(), this.плохоПочему, this.плохоГде.method_23854()});
                }
                return false;
            }
        }
        return false;
    }

    private void сорвался(BoryaEntity who) {
        if (!this.поЛестнице) {
            return;
        }
        this.поЛестнице = false;
        ++this.срывов;
        McFriend.LOGGER.info("Боря: своя шахта — сошёл с лестницы, не дойдя ({} раз подряд); я в {}", (Object)this.срывов, (Object)who.method_24515().method_23854());
    }

    private void переложить(BoryaEntity who, class_2338 где, String почему) {
        McFriend.LOGGER.info("Боря: своя шахта — ступень не выкопать, {} в {}: ищу трассу заново", (Object)почему, (Object)где.method_23854());
        this.план.clear();
    }

    private boolean добывать(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
        if (безДобычиНаСтенде) {
            return false;
        }
        Кирка к = who.кирка();
        if (this.добыча == null && this.чинитьПол(who, мир, ш)) {
            return true;
        }
        if (this.добыча == null) {
            boolean злыеЕсть;
            class_2338 начало;
            class_2338 я = who.method_24515();
            if (ш.место(я) || this.вылазка != null && this.дошёл.contains(я)) {
                к.самОт = я.method_10062();
            }
            if (к.самОт == null) {
                return false;
            }
            if (к.жила != null) {
                if (!к.докопать(мир, who)) {
                    к.бросить(мир, "докапывать нельзя");
                } else if (!СамВШахту.рядом(к.жила, к.самОт)) {
                    к.докопал(мир);
                }
            }
            class_2338 class_23382 = начало = к.жила != null ? null : к.найти(мир, who);
            if (!(БЕЗ_МНОГО_ЗЛЫХ || к.жила == null && начало == null || ЗлойВШахте.многоЗлых(who, мир) == null)) {
                class_2338 ближний;
                class_2338 class_23383 = ближний = начало != null ? начало : к.следующий(мир, who, null);
                if (ближний == null || !ближний.equals((Object)this.рудаНеВзял)) {
                    this.рудаНеВзял = ближний == null ? null : ближний.method_10062();
                    McFriend.LOGGER.info("Боря: своя шахта — руда в {}, а злых рядом {}: не беру", (Object)(ближний == null ? "—" : ближний.method_23854()), (Object)ЗлойВШахте.злыхРядом(who));
                }
                if (к.жила != null) {
                    к.бросить(мир, "рядом злые");
                } else if (ближний != null) {
                    к.недостать(мир, ближний);
                }
                return false;
            }
            boolean bl = злыеЕсть = (к.жила != null || начало != null) && ЗлойВШахте.злойУ(who, who.method_24515(), 32.0) != null;
            if (!(ш.опасные().isEmpty() && !злыеЕсть || к.жила == null && начало == null)) {
                class_1308 злой;
                class_2338 ближний = начало != null ? начало : к.следующий(мир, who, null);
                class_1308 class_13082 = злой = ближний != null && злыеЕсть ? ЗлойВШахте.злойУ(who, ближний, 10.0) : null;
                if (ближний != null && (злой != null || ш.опасноБлиже(ближний, 10.0))) {
                    McFriend.LOGGER.info("Боря: своя шахта — руда в {} у {}: не беру", (Object)ближний.method_23854(), злой != null ? "злого (" + злой.method_5864().method_5897().getString() + " в " + злой.method_24515().method_23854() + ")" : "опасного места");
                    if (к.жила != null) {
                        к.бросить(мир, злой != null ? "рядом злой" : "у опасного места");
                    } else {
                        к.недостать(мир, ближний);
                    }
                    return false;
                }
            }
            if (к.жила == null && начало == null) {
                return false;
            }
            this.стоять(who);
            this.добыча = new Добывает();
            this.добыча.begin(who);
            this.добычаЖила = к.жила;
            this.добычаС = who.field_6012;
            int n = this.добычаБыло = к.жила == null ? 0 : к.жила.добыто;
            if (this.добычаЖила != null) {
                class_2338 где = начало != null ? начало : к.следующий(мир, who, null);
                McFriend.LOGGER.info("Боря: своя шахта — вижу руду: {} в {}, жила {} бл; я в {}, смотрю от {}{}", new Object[]{this.добычаЖила.какая.метка, где == null ? "—" : где.method_23854(), this.добычаЖила.блоки.size(), я.method_23854(), к.самОт.method_23854(), начало == null ? " (докапываю прежнюю, осталось " + к.осталось(мир) + ")" : ""});
            }
        }
        if (Лишнее.забит(who) && Лишнее.выкинуть(who).method_7960()) {
            п.бросил = "мешок полон";
            this.кончитьДобычу(who, мир, п, "мешок полон");
            return true;
        }
        int было = п.всего();
        this.добыча.tick(who);
        this.что = this.добыча.doing();
        this.дело(who);
        if (п.всего() > было) {
            this.пустых = 0;
        }
        if (this.добыча.done(who)) {
            this.кончитьДобычу(who, мир, п, null);
        } else if (who.field_6012 - this.добычаС > 4800) {
            this.кончитьДобычу(who, мир, п, "долго");
        }
        return true;
    }

    private boolean чинитьПол(BoryaEntity who, class_3218 мир, СвояШахта ш) {
        class_2338 место;
        Кирка к = who.кирка();
        if (к.полВыбит.isEmpty()) {
            this.полС = -1;
            return false;
        }
        к.полВыбит.removeIf(п -> мир.method_8320(п).method_26206((class_1922)мир, п, class_2350.field_11036));
        if (к.полВыбит.isEmpty()) {
            this.полС = -1;
            return false;
        }
        if (this.полС < 0) {
            this.полС = who.field_6012;
            McFriend.LOGGER.info("Боря: своя шахта — чиню пол своего хода: выбито {} бл, я в {}", (Object)к.полВыбит.size(), (Object)who.method_24515().method_23854());
        }
        if (who.field_6012 - this.полС > 1200) {
            McFriend.LOGGER.info("Боря: своя шахта — пол своего хода за {} с не починил, оставляю: {} бл, я в {}", new Object[]{60, к.полВыбит.size(), who.method_24515().method_23854()});
            к.полВыбит.clear();
            this.полС = -1;
            this.стоять(who);
            return false;
        }
        this.что = "чинит свой ход";
        this.дело(who);
        class_2338 я = Кирка.гдеСтоит(мир, who);
        if (who.method_24828() && ш.место(я) && !к.полВыбит.contains(я.method_10074())) {
            class_243 глаза = who.method_33571();
            for (class_2338 п2 : к.полВыбит) {
                class_238 клетка = new class_238(п2);
                if (клетка.method_49271(глаза) > 20.25 || who.method_5829().method_994(клетка)) continue;
                this.стоять(who);
                if (who.field_6012 - this.полСтавилВ < 8) {
                    return true;
                }
                class_2680 там = мир.method_8320(п2);
                if (!там.method_26227().method_15769() || !Трасса.пусто(мир, п2, там)) {
                    McFriend.LOGGER.info("Боря: своя шахта — выбитый пол в {} не поставить: там {}", (Object)п2.method_23854(), (Object)там.method_26204());
                    к.полВыбит.remove(п2);
                    return true;
                }
                if (!Burrow.поставить(who, мир, п2)) {
                    McFriend.LOGGER.info("Боря: своя шахта — выбитый пол в {} нечем заделать, оставляю {} бл", (Object)п2.method_23854(), (Object)к.полВыбит.size());
                    к.полВыбит.clear();
                    this.полС = -1;
                    return false;
                }
                this.полСтавилВ = who.field_6012;
                к.полВыбит.remove(п2);
                McFriend.LOGGER.info("Боря: своя шахта — поставил блок на место выбитого пола в {}, осталось {}; я в {}", new Object[]{п2.method_23854(), к.полВыбит.size(), я.method_23854()});
                return true;
            }
        }
        if ((место = СамВШахту.уДыры(who, мир, ш, к.полВыбит)) == null) {
            McFriend.LOGGER.info("Боря: своя шахта — к выбитому полу не подойти, оставляю: {} бл, я в {}", (Object)к.полВыбит.size(), (Object)я.method_23854());
            к.полВыбит.clear();
            this.полС = -1;
            return false;
        }
        this.идти(who, место, false);
        return true;
    }

    private static class_2338 уДыры(BoryaEntity who, class_3218 мир, СвояШахта ш, Set<class_2338> дыры) {
        class_2338 лучшая = null;
        double лучше = Double.MAX_VALUE;
        double рука = 16.0;
        class_2338 я = who.method_24515();
        for (class_2338 п : дыры) {
            for (class_2338 к : class_2338.method_10097((class_2338)п.method_10069(-4, -3, -4), (class_2338)п.method_10069(4, 4, 4))) {
                double д;
                if (!ш.место(к) || дыры.contains(к.method_10074()) || к.equals((Object)п) || (д = к.method_10262((class_2382)я)) >= лучше || new class_238(п).method_49271(Кирка.глазаВ(who, к)) > рука || !Terrain.standable((class_1922)мир, к, who.method_17682())) continue;
                лучше = д;
                лучшая = к.method_10062();
            }
        }
        return лучшая;
    }

    private static boolean рядом(Кирка.Жила жила, class_2338 от) {
        for (class_2338 б : жила.блоки) {
            if (!(б.method_10262((class_2382)от) <= 256.0)) continue;
            return true;
        }
        return false;
    }

    private void кончитьДобычу(BoryaEntity who, class_3218 мир, СвояШахта.Поход п, String почему) {
        if (this.добыча == null) {
            return;
        }
        Кирка к = who.кирка();
        Кирка.Жила жила = this.добычаЖила;
        if (почему != null && к.жила != null) {
            к.бросить(мир, почему);
        }
        this.добыча.end(who);
        this.добыча = null;
        this.добычаЖила = null;
        if (жила != null) {
            int[] счёт = Кирка.осталосьОткрыто(мир, who, жила);
            McFriend.LOGGER.info("Боря: своя шахта — с жилой всё ({}): взял {} из {} бл, осталось {}, открытых {} (у лавы или воды {}){}; в счёте похода {} из {}", new Object[]{жила.какая.метка, жила.добыто - this.добычаБыло, жила.блоки.size(), счёт[0], счёт[1], счёт[2], почему == null ? "" : " (" + почему + ")", п.всего(), п.норма});
            if (счёт[1] > 0) {
                int разобрано = 0;
                for (class_2338 б : жила.блоки) {
                    if (разобрано >= 12) break;
                    if (!Кирка.рудаЛи(мир, б, жила.какая) || !Кирка.открыт(мир, б)) continue;
                    ++разобрано;
                    McFriend.LOGGER.info("Боря: своя шахта — остался открытый блок: {} в {}; я в {}: {}", new Object[]{жила.какая.метка, б.method_23854(), who.method_24515().method_23854(), Кирка.почемуОстался(мир, who, б)});
                }
            }
        }
        this.иду = null;
        this.неДошёл = 0;
        this.осмотрелНа = -2;
        this.осмотрелТут = null;
    }

    static void вСчётПохода(BoryaEntity who, class_2338 б, ПодЗемлёй.Руда какая) {
        СвояШахта.Поход п = who.свояШахта().поход();
        if (п == null) {
            return;
        }
        int пояс = СвояШахта.пояс(б.method_10264());
        boolean вСчёт = п.вСчёт(пояс, какая);
        if (вСчёт) {
            п.выкопал(пояс, какая);
        }
        McFriend.LOGGER.info("Боря: своя шахта — выкопал {} в {} (пояс {}: {} из {}{}); всего {} из {}", new Object[]{какая.метка, б.method_23854(), пояс + 1, п.добыто[пояс], п.доля[пояс], вСчёт ? "" : ", сверх счёта", п.всего(), п.норма});
    }

    private void бить(BoryaEntity who, class_3218 мир, СвояШахта.Поход п, class_2338 б, class_2680 s) {
        class_1799 кирка;
        if (!б.equals((Object)this.бью)) {
            this.новыйУдар(who, мир, б);
            Кирка к = who.кирка();
            к.другойКиркой = Кирка.хозяйкинаНеБерёт(who, s);
            who.инструментДля(s);
            к.другойКиркой = false;
        }
        if (!(кирка = who.method_6047()).method_7951(s)) {
            this.бью = null;
            return;
        }
        if (this.сделано == 0.0 && Лишнее.забит(who) && Лишнее.выкинуть(who).method_7960()) {
            п.бросил = "мешок полон";
            return;
        }
        if (!this.удар(who, мир, б, s)) {
            return;
        }
        Map<class_1792, Integer> было = Кирка.рудноеУНего(who);
        class_243 середина = class_243.method_24953((class_2382)б);
        int удача = MineProgress.удача();
        if (удача > 0 && who.method_59922().method_43058() < Добывает.УДАЧА[удача]) {
            for (class_1799 class_17992 : class_2248.method_9609((class_2680)s, (class_3218)мир, (class_2338)б, null, (class_1297)who, (class_1799)class_1799.field_8037)) {
                class_2248.method_9577((class_1937)мир, (class_2338)б, (class_1799)class_17992);
            }
            мир.method_14199((class_2394)class_2398.field_11211, середина.field_1352, середина.field_1351, середина.field_1350, 14, 0.45, 0.45, 0.45, 0.0);
        }
        мир.method_8651(б, true, (class_1297)who);
        who.подобрать(б);
        if (кирка.method_7963()) {
            кирка.method_7970(1, (class_1309)who, class_1304.field_6173);
        }
        for (Map.Entry entry : Кирка.рудноеУНего(who).entrySet()) {
            int сколько = (Integer)entry.getValue() - было.getOrDefault(entry.getKey(), 0);
            if (сколько <= 0) continue;
            who.кирка().добыл((class_1792)entry.getKey(), сколько);
        }
        ПодЗемлёй.Руда какая = ПодЗемлёй.руда(s);
        int n = СвояШахта.пояс(б.method_10264());
        boolean вСчёт = п.вСчёт(n, какая);
        if (вСчёт) {
            п.выкопал(n, какая);
            this.пустых = 0;
        }
        MineProgress.добавитьОпыт(Добывает.вес(какая));
        McFriend.LOGGER.info("Боря: своя шахта — выкопал {} в {} (пояс {}: {} из {}{}); всего {} из {}", new Object[]{какая.метка, б.method_23854(), n + 1, п.добыто[n], п.доля[n], вСчёт ? "" : ", сверх счёта", п.всего(), п.норма});
    }

    private void копнуть(BoryaEntity who, class_3218 мир, class_2338 где, class_2680 s) {
        if (!где.equals((Object)this.бью)) {
            this.новыйУдар(who, мир, где);
            who.инструментДля(s);
        }
        float твёрдость = s.method_26214((class_1922)мир, где);
        if (!this.удар(who, мир, где, s)) {
            return;
        }
        if (this.наЭтаже >= 0) {
            ++this.пустых;
        }
        boolean взять = СамВШахту.блокДляСтройки(s) && Burrow.блоков(who) < 128 && !Лишнее.забит(who);
        мир.method_8651(где, взять, (class_1297)who);
        if (взять) {
            who.подобрать(где);
        }
        class_1799 чем = who.method_6047();
        if (твёрдость > 0.0f && чем.method_7963() && ++this.камней % 4 == 0) {
            чем.method_7970(1, (class_1309)who, class_1304.field_6173);
        }
    }

    private static boolean блокДляСтройки(class_2680 s) {
        return s.method_26164(class_3481.field_25806) || s.method_27852(class_2246.field_10445) || s.method_27852(class_2246.field_29031) || s.method_27852(class_2246.field_10566) || s.method_27852(class_2246.field_10219) || s.method_27852(class_2246.field_10253);
    }

    private void новыйУдар(BoryaEntity who, class_3218 мир, class_2338 где) {
        if (this.бью != null) {
            мир.method_8517(who.method_5628(), this.бью, -1);
        }
        this.бью = где.method_10062();
        this.сделано = 0.0;
        this.взмах = 0;
    }

    private boolean удар(BoryaEntity who, class_3218 мир, class_2338 где, class_2680 s) {
        class_243 середина = class_243.method_24953((class_2382)где);
        Gaze.глазами(who, середина);
        who.копаетДелом();
        if (this.взмах++ % 6 == 0) {
            who.method_6104(class_1268.field_5808);
            class_2498 звук = s.method_26231();
            мир.method_8396(null, где, звук.method_10596(), class_3419.field_15245, (звук.method_10597() + 1.0f) / 8.0f, звук.method_10599() * 0.5f);
            мир.method_14199((class_2394)new class_2388(class_2398.field_11217, s), середина.field_1352, середина.field_1351, середина.field_1350, 6, 0.3, 0.3, 0.3, 0.02);
        }
        double тиков = Math.max(1.0, Breaking.ticksКакНаЗемле((class_1922)мир, где, s, (class_1309)who));
        this.сделано += 1.0 / тиков;
        мир.method_8517(who.method_5628(), где, Math.min(9, (int)(this.сделано * 10.0)));
        if (this.сделано < 1.0) {
            return false;
        }
        мир.method_8517(who.method_5628(), где, -1);
        this.бью = null;
        this.сделано = 0.0;
        this.дело(who);
        return true;
    }

    private void наверх(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
        int этаж;
        if (this.вылазка != null) {
            this.вылазка.назад = true;
            this.вылазка(who, мир, ш, п);
            return;
        }
        this.что = "поднимается из шахты";
        if (!ш.есть()) {
            п.шаг = СвояШахта.Шаг.ОТДАТЬ;
            return;
        }
        int я = ш.гдеЯ(who);
        if (я == 0 || Surface.outside(мир, who.method_24515()) && who.method_24515().method_19771((class_2382)ш.вход(), 6.0)) {
            п.шаг = СвояШахта.Шаг.ОТДАТЬ;
            this.выбираюсь = false;
            McFriend.LOGGER.info("Боря: своя шахта — вышел наверх в {}", (Object)who.method_24515().method_23854());
            return;
        }
        if (!this.выбираюсь && this.добыча == null && this.чинитьПол(who, мир, ш)) {
            return;
        }
        if (this.выбираюсь) {
            boolean наЗемле;
            class_2338 тут = who.method_24515();
            boolean небо = WalkerEntity.выбрался((class_1937)мир, тут);
            int земля = небо ? Where.рельеф(мир, тут.method_10263(), тут.method_10260(), class_2902.class_2903.field_13195) : 0;
            boolean bl = наЗемле = небо && (НАВЕРХУ_ПО_СТАРОМУ || (double)земля - who.method_23318() <= 0.5);
            if (!наЗемле && this.лазом(who, мир, ш, п)) {
                return;
            }
            boolean лезет = this.иду(who);
            if (небо) {
                class_2338 край;
                int доЗемли = земля - тут.method_10264();
                if (!наЗемле && лезет) {
                    if (!this.ямуСказал) {
                        this.ямуСказал = true;
                        McFriend.LOGGER.info("Боря: своя шахта — над головой небо, а лаз не докопан (до земли {} бл): лезу дальше; я в {}", (Object)доЗемли, (Object)тут.method_23854());
                    }
                    return;
                }
                class_2338 class_23382 = край = наЗемле || this.кКраюСтоит >= 5 ? null : СамВШахту.край(мир, тут);
                if (край == null) {
                    п.шаг = СвояШахта.Шаг.ОТДАТЬ;
                    this.выбираюсь = false;
                    this.кКраюОткуда = null;
                    this.кКраюСтоит = 0;
                    this.ямуСказал = false;
                    McFriend.LOGGER.info("Боря: своя шахта — выбрался наверх не по лестнице, в {}; до земли тут {} бл, ходок {}{}", new Object[]{тут.method_23854(), Math.max(0, доЗемли), лезет ? "ещё лез" : "встал", наЗемле ? "" : ", края рядом нет или не взять"});
                    return;
                }
                if (who.field_6012 - this.послалВ >= 20) {
                    who.пешком(false);
                    this.кКраюСтоит = тут.equals((Object)this.кКраюОткуда) ? this.кКраюСтоит + 1 : 0;
                    this.кКраюОткуда = тут;
                    if (who.выбратьсяНаверх(край)) {
                        this.trip = who.trip();
                        this.послалВ = who.field_6012;
                        McFriend.LOGGER.info("Боря: своя шахта — лаз не докопан: над головой небо, а до земли {} бл — долезаю до края {}; я в {}, раз с этого места {}", new Object[]{доЗемли, край.method_23854(), тут.method_23854(), this.кКраюСтоит + 1});
                    }
                }
                return;
            }
            this.кКраюОткуда = null;
            this.кКраюСтоит = 0;
            this.ямуСказал = false;
            if (!лезет && who.field_6012 - this.послалВ >= 20) {
                who.пешком(false);
                if (who.выбратьсяНаверх()) {
                    this.trip = who.trip();
                    this.послалВ = who.field_6012;
                }
            }
            return;
        }
        int n = этаж = я < 0 ? ш.этажГде(who) : -1;
        if (этаж >= 0 && ш.этаж(этаж).начат()) {
            this.поЛестнице = false;
            this.идти(who, ш.этаж(этаж).площадка(), true);
        } else if (я < 0) {
            this.сорвался(who);
            if (this.кСтупени == null || !ш.место(this.кСтупени)) {
                this.кСтупени = СамВШахту.ближняяЦелая(who, мир, ш);
            }
            this.идти(who, this.кСтупени, false);
        } else {
            this.кСтупени = null;
            if (this.дошёлДо < 0 || я < this.дошёлДо) {
                this.дошёлДо = я;
                this.срывов = 0;
            }
            if (я < this.вышеВсего) {
                this.вышеВсего = я;
                this.безПодъёма = 0;
            }
            if (!БЕЗ_СТОРОЖА_ПОДЪЁМА && ++this.безПодъёма > 600) {
                McFriend.LOGGER.info("Боря: своя шахта — {} с иду по своей лестнице, а выше ступени {} не поднялся: выбираюсь сам; я в {}", new Object[]{30, this.вышеВсего, who.method_24515().method_23854()});
                McFriend.LOGGER.info("Боря: своя шахта — что вокруг (сторож подъёма): {}", (Object)СамВШахту.вокруг(мир, who, ш));
                this.безПодъёма = 0;
                this.выбираюсь = true;
                this.кСтупени = null;
                this.неДошёл = 0;
                this.срывов = 0;
                this.поЛестнице = false;
                this.стоять(who);
                return;
            }
            if (this.чинить(who, мир, ш, п, я, я - 1)) {
                return;
            }
            this.поЛестнице = true;
            this.идти(who, ш.ступени().get(Math.max(0, я - 6)), this.срывов < 2);
        }
        if (this.неДошёл >= (я < 0 && этаж < 0 ? 3 : 6) || this.срывов >= 6) {
            McFriend.LOGGER.info("Боря: своя шахта — по лестнице наверх не пройти, выбираюсь сам; я в {}", (Object)who.method_24515().method_23854());
            McFriend.LOGGER.info("Боря: своя шахта — что вокруг (не пройти): {}", (Object)СамВШахту.вокруг(мир, who, ш));
            this.выбираюсь = true;
            this.кСтупени = null;
            this.неДошёл = 0;
            this.срывов = 0;
            this.поЛестнице = false;
            this.стоять(who);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean лазом(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
        Ступень ступень;
        if (this.безЛаза) {
            return false;
        }
        class_2338 тут = who.method_24515();
        if (who.field_6012 - this.ходыВ >= 40) {
            this.ходыВ = who.field_6012;
            ЗлойВШахте.ходЗлых(who, мир, this.камня);
        }
        if (this.лаз.isEmpty() && this.лазПоиск == null) {
            if (!ЗлойВШахте.ходыЕсть()) {
                this.камня = 2;
                this.лазСбоев = 0;
                return false;
            }
            this.стоять(who);
            if (who.field_6012 < this.лазНеРаньше) {
                this.что = "ждёт в укрытии";
                return true;
            }
            this.ходыВ = who.field_6012;
            ЗлойВШахте.ходЗлых(who, мир, this.камня);
            if (!ЗлойВШахте.ходыЕсть()) {
                return false;
            }
            this.лазПоиск = ЗлойВШахте.лаз(who, мир);
        }
        if (this.лазПоиск != null) {
            this.что = "думает, куда копать";
            if (!this.лазПоиск.шаг(1000)) {
                return true;
            }
            List<class_2338> путь = this.лазПоиск.путь();
            int узлов = this.лазПоиск.узлов();
            boolean доЗемли = this.лазПоиск.доЗемли();
            this.лазПоиск = null;
            if (путь == null || путь.isEmpty()) {
                if (this.камня > 1) {
                    this.камня = 1;
                    McFriend.LOGGER.info("Боря: своя шахта — лаза наверх с двумя блоками камня до хода злых нет (узлов {}): тесно, держу один блок; я в {}", (Object)узлов, (Object)тут.method_23854());
                    return true;
                }
                this.камня = 2;
                if (++this.лазаНет >= 3) {
                    this.безЛаза = true;
                    ш.запретить(Set.of());
                    McFriend.LOGGER.info("Боря: своя шахта — лаза наверх в обход хода злых нет третий раз подряд (узлов {}): выбираюсь напрямик, как умеет ходок; я в {}", (Object)узлов, (Object)тут.method_23854());
                    return false;
                }
                this.лазНеРаньше = who.field_6012 + 200;
                McFriend.LOGGER.info("Боря: своя шахта — лаза наверх в обход хода злых нет (узлов {}, раз {}): камня рядом нет, жду в укрытии, через 10 с попробую снова; я в {}", new Object[]{узлов, this.лазаНет, тут.method_23854()});
                return true;
            }
            this.лазаНет = 0;
            int подСебя = 0;
            for (class_2338 к : путь) {
                if (к.method_10263() != тут.method_10263() || к.method_10260() != тут.method_10260() || к.method_10264() >= тут.method_10264()) continue;
                ++подСебя;
            }
            this.лаз.addAll(путь);
            class_2338 конец = путь.get(путь.size() - 1);
            McFriend.LOGGER.info("Боря: своя шахта — лаз наверх в обход хода злых: клеток {}, под себя {}, {} {}, узлов поиска {}, камня до хода держу {} бл; я в {}", new Object[]{путь.size(), подСебя, доЗемли ? "выйдет на землю в" : "пока до", конец.method_23854(), узлов, this.камня, тут.method_23854()});
        }
        class_2338 след = this.лаз.peekFirst();
        while (след != null && тут.equals((Object)след)) {
            this.лаз.pollFirst();
            this.лазСбоев = 0;
            след = this.лаз.peekFirst();
        }
        if (след == null) {
            return true;
        }
        this.что = "копает лаз наверх";
        if (след.method_10263() == тут.method_10263() && след.method_10260() == тут.method_10260() && след.method_10264() == тут.method_10264() - 1) {
            class_2680 s = мир.method_8320(след);
            if (!s.method_26227().method_15769()) {
                this.лазЗаново(who, след, "под ногами вода или лава");
                return true;
            }
            if (Трасса.пусто(мир, след, s)) {
                return true;
            }
            if (!Трасса.ломается(мир, who, ш, Placed.of(мир), след, s, true)) {
                this.лазЗаново(who, след, "под ногами нельзя ломать");
                return true;
            }
            this.стоять(who);
            if (ПодЗемлёй.руда(s) != null) {
                this.бить(who, мир, п, след, s);
            } else {
                this.копнуть(who, мир, след, s);
            }
            return true;
        }
        if (Трасса.сторона(тут, след) < 0 || Math.abs(след.method_10264() - тут.method_10264()) > 1) {
            this.лазЗаново(who, тут, "сошёл с лаза");
            return true;
        }
        if (this.иду(who)) {
            return true;
        }
        boolean запас = false;
        Iterator<class_2338> дальше = this.лаз.iterator();
        дальше.next();
        if (дальше.hasNext()) {
            запас = дальше.next().method_10264() > след.method_10264();
        }
        this.лазКопает = true;
        try {
            ступень = this.готовить(who, мир, ш, п, тут, след, запас);
        }
        finally {
            this.лазКопает = false;
        }
        switch (ступень.ordinal()) {
            case 2: {
                this.лазЗаново(who, this.плохоГде, this.плохоПочему);
                return true;
            }
            case 1: {
                return true;
            }
        }
        if (след.equals((Object)this.иду) && this.неДошёл >= 3) {
            this.лазЗаново(who, след, "на готовую ступень не встал");
            return true;
        }
        this.идти(who, след, true);
        return true;
    }

    private void лазЗаново(BoryaEntity who, class_2338 где, String почему) {
        this.лаз.clear();
        this.лазПоиск = null;
        this.стоять(who);
        ++this.лазСбоев;
        McFriend.LOGGER.info("Боря: своя шахта — лаз наверх заново ({} раз подряд): {} в {}; я в {}", new Object[]{this.лазСбоев, почему, где == null ? "—" : где.method_23854(), who.method_24515().method_23854()});
        if (this.лазСбоев >= 4) {
            this.лазСбоев = 0;
            this.лазНеРаньше = who.field_6012 + 200;
        }
    }

    private static class_2338 край(class_3218 мир, class_2338 тут) {
        class_2338 лучший = null;
        double ближе = Double.MAX_VALUE;
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dz = -3; dz <= 3; ++dz) {
                double даль;
                if (dx == 0 && dz == 0) continue;
                int x = тут.method_10263() + dx;
                int z = тут.method_10260() + dz;
                int верх = мир.method_8624(class_2902.class_2903.field_13203, x, z);
                class_2338 клетка = new class_2338(x, верх, z);
                int ниже = Where.нижеРельефа(мир, клетка);
                if (верх < тут.method_10264() - 3 || верх > тут.method_10264() + 6 || ниже > 0 || ниже < -1 || !СамВШахту.встать(мир, клетка) || !((даль = клетка.method_10262((class_2382)тут)) < ближе)) continue;
                ближе = даль;
                лучший = клетка;
            }
        }
        return лучший;
    }

    private static boolean встать(class_3218 мир, class_2338 клетка) {
        class_2338 под = клетка.method_10074();
        return !мир.method_8320(под).method_26220((class_1922)мир, под).method_1110() && мир.method_8316(под).method_15769() && СамВШахту.свободно(мир, клетка) && СамВШахту.свободно(мир, клетка.method_10084());
    }

    private static boolean свободно(class_3218 мир, class_2338 клетка) {
        return мир.method_8320(клетка).method_26220((class_1922)мир, клетка).method_1110() && мир.method_8316(клетка).method_15769();
    }

    private static class_2338 ближняяЦелая(BoryaEntity who, class_3218 мир, СвояШахта ш) {
        class_2338 лучшая = null;
        double ближе = Double.MAX_VALUE;
        for (class_2338 с : ш.ступени()) {
            double даль = who.method_5649((double)с.method_10263() + 0.5, с.method_10264(), (double)с.method_10260() + 0.5);
            if (!(даль < ближе) || !Terrain.standable((class_1922)мир, с, who.method_17682())) continue;
            ближе = даль;
            лучшая = с;
        }
        return лучшая != null ? лучшая : ш.ступени().get(ш.ближняя(who));
    }

    private void отдать(BoryaEntity who, class_3218 мир, СвояШахта ш, СвояШахта.Поход п) {
        this.что = "несёт руду";
        boolean руда = !who.кирка().своя(who).isEmpty();
        class_1657 ты = СамВШахту.ты(мир, who, п);
        if (ты != null && руда && (double)who.method_5739((class_1297)ты) > 8.0) {
            if (this.несуС < 0L) {
                this.несуС = мир.method_8510();
                this.несуПоход = п.начат;
                this.кТебе.сброс();
                McFriend.LOGGER.info("Боря: своя шахта — несу руду тебе: до тебя {} бл", (Object)((int)who.method_5739((class_1297)ты)));
            }
            if (мир.method_8510() - this.несуС <= 1800L) {
                who.пешком(false);
                if (this.кТебе.пора(who, ты.method_19538(), 2.0)) {
                    class_2338 к = Spots.near((class_1922)мир, Spots.of((class_1937)мир), ты.method_24515(), 1, 2, 2, 2, who.method_24515(), who.method_17682());
                    this.кТебе.кТебе(who, к != null ? к : ты.method_24515(), ты.method_19538(), 2.0);
                }
                return;
            }
            McFriend.LOGGER.info("Боря: своя шахта — до тебя с рудой не дошёл за {} с (осталось {} бл): несу, как будто тебя нет рядом", (Object)((мир.method_8510() - this.несуС) / 20L), (Object)((int)who.method_5739((class_1297)ты)));
            ты = null;
        }
        this.стоять(who);
        if (this.кТебе.идёт(who)) {
            who.stop();
        }
        this.несуС = -1L;
        if (ты != null) {
            if (руда) {
                РудуТебе.нажал(who, ты);
            }
            if (п.заМной && !who.шахта().нельзяЗаТобой()) {
                who.flip("ходить за мной", true);
            }
            McFriend.LOGGER.info("Боря: своя шахта — поход кончен ({}), ты рядом: {}; руды {} из {} ({}/{}/{}), за {} с", new Object[]{п.бросил.isEmpty() ? "норма" : п.бросил, руда ? "отдаю тебе" : "отдавать нечего", п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2], (мир.method_8510() - п.начат) / 20L});
            ш.кончить(false);
            this.кончил = true;
            return;
        }
        if (who.дом().дом() != null || !руда) {
            McFriend.LOGGER.info("Боря: своя шахта — поход кончен ({}), тебя рядом нет: {}; руды {} из {} ({}/{}/{}), за {} с", new Object[]{п.бросил.isEmpty() ? "норма" : п.бросил, руда ? "несу домой в сундук" : "нести нечего", п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2], (мир.method_8510() - п.начат) / 20L});
            ш.кончить(п.заМной);
            this.кончил = true;
            return;
        }
        if (п.шаг != СвояШахта.Шаг.ПРИ_ВСТРЕЧЕ) {
            McFriend.LOGGER.info("Боря: своя шахта — поход кончен ({}), ни тебя, ни дома: ношу руду с собой, отдам при встрече", (Object)(п.бросил.isEmpty() ? "норма" : п.бросил));
        }
        п.шаг = СвояШахта.Шаг.ПРИ_ВСТРЕЧЕ;
        п.неРаньше = мир.method_8510() + 100L;
        this.кончил = true;
    }

    private static class_1657 ты(class_3218 мир, BoryaEntity who, СвояШахта.Поход п) {
        class_1657 ты = п.чей == null ? null : мир.method_18470(п.чей);
        return ты != null && ты.method_5805() && !ты.method_7325() && (double)ты.method_5739((class_1297)who) <= 60.0 ? ты : null;
    }

    private boolean иду(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip && who.цельХода() != null;
    }

    private void стоять(BoryaEntity who) {
        if (this.иду(who)) {
            who.stop();
        }
        this.trip = -1;
        this.иду = null;
    }

    private void идти(BoryaEntity who, class_2338 куда, boolean пешком) {
        boolean туда = куда.equals((Object)this.иду);
        if (!туда) {
            this.неДошёл = 0;
        }
        if (туда && this.иду(who) && who.field_6012 - this.послалВ <= 300) {
            return;
        }
        if (туда && who.field_6012 - this.послалВ < 20) {
            return;
        }
        if (туда) {
            ++this.неДошёл;
        }
        who.пешком(пешком && this.неДошёл < 3);
        if (who.sendTo(куда)) {
            if (!туда) {
                СвояШахта ш = who.свояШахта();
                McFriend.LOGGER.info("Боря: своя шахта — иду ({}) к {}, я в {}, на ступени {} из {}, низ {}", new Object[]{this.что, куда.method_23854(), who.method_24515().method_23854(), ш.гдеЯ(who), ш.ступени().size(), ш.есть() ? ш.низ().method_23854() : "—"});
            }
            this.trip = who.trip();
            this.иду = куда.method_10062();
            this.послалВ = who.field_6012;
        }
    }

    static {
        НЕ_ВХОД = new String[]{"годится", "не земля", "песок или гравий", "под листвой", "не встать", "твои блоки рядом", "вода или лава рядом", "уже смотрел", "рядом с местом, куда не дошёл", "мир не загружен", "оттуда пешком назад не дойти"};
        НАЗАД_ШАГИ = new int[]{0, -1, 1, 2, 3};
    }

    private static enum Ступень {
        ГОТОВА,
        РАБОТАЮ,
        НЕЛЬЗЯ;

    }
}

