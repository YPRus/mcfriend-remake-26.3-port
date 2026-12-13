/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Breaking;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.СамВШахту;
import net.donila.friend.task.УчитсяКопать;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1277;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_2388;
import net.minecraft.class_2390;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2449;
import net.minecraft.class_2498;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3419;
import net.minecraft.class_7923;

public final class Добывает
implements Task {
    static final int RANK = 11;
    static final double РУКА = 4.5;
    private class_2338 местоДля;
    public static volatile double стоялВ = -1.0;
    private boolean строя;
    static final int ПОМЕХ = 4;
    private int помех;
    private boolean копаетКРуде;
    static final int ДОЙТИ = 240;
    static final int ПЕРЕПОСЛАТЬ = 20;
    static final int ВЗМАХ = 6;
    static final double[] УДАЧА = new double[]{0.0, 0.25, 0.3333333333333333, 0.5};
    public static volatile int двойных;
    private static final List<Первая> ПЕРВЫЕ;
    private Шаг шаг = Шаг.ИДЁТ;
    private boolean кончил;
    private class_2338 цель;
    private class_2338 место;
    private int кЦелиС;
    private int послалВ = -1073741824;
    private int trip = -1;
    private class_2338 послалКуда;
    private double ближе = Double.MAX_VALUE;
    private class_2338 заслон;
    private final Set<Long> былТут = new HashSet<Long>();
    private class_2338 кМесту;
    private class_2338 сРуки;
    private boolean пешкомПослан;
    private final Set<Long> пешкомНет = new HashSet<Long>();
    private class_2338 пешкомНетОткуда;
    private int смен;
    private Boolean шёлПешком;
    static final int СМЕН = 2;
    private class_2338 бью;
    private double сделано;
    private int взмах;
    private int бьюС;
    private class_243 рука;

    static int вес(ПодЗемлёй.Руда какая) {
        return switch (какая) {
            default -> throw new MatchException(null, null);
            case ПодЗемлёй.Руда.УГОЛЬ -> 1;
            case ПодЗемлёй.Руда.ЖЕЛЕЗО, ПодЗемлёй.Руда.КРАСНАЯ -> 2;
            case ПодЗемлёй.Руда.ЛАЗУРИТ, ПодЗемлёй.Руда.ЗОЛОТО -> 3;
            case ПодЗемлёй.Руда.АЛМАЗ, ПодЗемлёй.Руда.ИЗУМРУД -> 6;
        };
    }

    static boolean показывает(class_1799 s) {
        for (Первая п : ПЕРВЫЕ) {
            if (!s.method_31574(п.кусок())) continue;
            return true;
        }
        return false;
    }

    private static class_2680 зажечь(class_3218 мир, class_2338 б, class_2680 s) {
        if (s.method_26204() instanceof class_2449 && !((Boolean)s.method_11654((class_2769)class_2449.field_11392)).booleanValue()) {
            s = (class_2680)s.method_11657((class_2769)class_2449.field_11392, (Comparable)Boolean.valueOf(true));
            мир.method_8652(б, s, 3);
        }
        return s;
    }

    @Override
    public String name() {
        return "добывает руду";
    }

    @Override
    public String doing() {
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (this.бью != null) {
                    yield "копает руду";
                }
                if (this.строя) {
                    yield "строит к руде";
                }
                yield "идёт к руде";
            }
            case 1 -> "глядит на вещь в руке";
        };
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        class_3218 мир;
        block10: {
            block9: {
                if (who.tasks().current() == this) {
                    return !this.кончил;
                }
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block9;
                мир = (class_3218)class_19372;
                if (ПодЗемлёй.свободен(who) && !who.method_5799() && !who.method_5765()) break block10;
            }
            return false;
        }
        if (who.свояШахта().вПоходе()) {
            return false;
        }
        if (!MineProgress.первоеКопаниеМожно()) {
            if (who.field_6012 % 200 == 0) {
                McFriend.LOGGER.info("Боря: добыча — первый раз жду, пока ты не вернёшься в игру из окна шахты");
            }
            return false;
        }
        Кирка к = who.кирка();
        if (к.жила != null && !к.докопать(мир, who)) {
            к.бросить(мир, "докапывать нельзя");
        }
        if (к.жила != null) {
            return true;
        }
        return к.найти(мир, who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кончил = false;
        this.шаг = Шаг.ИДЁТ;
        this.цель = null;
        this.место = null;
        this.строя = false;
        this.бью = null;
        this.trip = -1;
        this.кМесту = null;
        this.сРуки = null;
        this.пешкомПослан = false;
        this.пешкомНет.clear();
        this.пешкомНетОткуда = null;
        this.смен = 0;
        this.шёлПешком = null;
        this.былТут.clear();
        this.заслон = null;
        this.послалВ = -1073741824;
        this.рука = null;
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            this.кончил = true;
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        Кирка к = who.кирка();
        who.строить(true);
        if (к.жила == null) {
            class_2338 начало = к.найти(мир, who);
            if (начало == null || !к.начать(мир, who, начало)) {
                this.кончил = true;
                return;
            }
            MineProgress.первоеКопаниеБыло();
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        class_1937 class_19372;
        if (this.кончил || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        Кирка к = who.кирка();
        if (this.шаг == Шаг.ГОВОРИТ) {
            this.говорит(who);
            return;
        }
        Кирка.Жила жила = к.жила;
        if (жила == null) {
            this.кончил = true;
            return;
        }
        ++жила.тиков;
        boolean сам = к.сам();
        if (Tiredness.устал(who)) {
            if (!сам) {
                Remark.сказать(who, Lines.ШАХТА_УСТАЛ, null);
            }
            McFriend.LOGGER.info("Боря: добыча — устал посреди жилы, бросаю");
            к.бросить(мир, "устал");
            this.кончил = true;
            return;
        }
        int n = сам ? 0 : (жила.безТебя = Кирка.ты(мир, who, 24.0) == null ? жила.безТебя + 1 : 0);
        if (жила.безТебя > 600) {
            McFriend.LOGGER.info("Боря: добыча — ты дальше {} бл, без тебя копаю уже 30 с, хватит; осталось блоков {}", (Object)24, (Object)к.осталось(мир));
            к.бросить(мир, "ты ушёл, 30 секунд");
            this.кончил = true;
            return;
        }
        if (жила.блоки.stream().anyMatch(б -> who.подЗемлёй().тыЛомалЖилу((class_2338)б))) {
            McFriend.LOGGER.info("Боря: добыча — ты ломаешь эту жилу, ухожу");
            к.бросить(мир, "ты её ломаешь");
            this.кончил = true;
            return;
        }
        if (!Кирка.естьЧем(who, жила.руда())) {
            McFriend.LOGGER.info("Боря: добыча — кирки нет, жилу бросаю");
            к.бросить(мир, "кирки нет");
            this.кончил = true;
            return;
        }
        if (this.цель == null || !Кирка.рудаЛи(мир, this.цель, жила.какая)) {
            this.цель = к.следующий(мир, who, this.цель);
            this.место = null;
            this.строя = false;
            this.помех = 0;
            this.кЦелиС = who.field_6012;
            this.ближе = Double.MAX_VALUE;
            this.смен = 0;
            this.шёлПешком = null;
            this.былТут.clear();
            this.заслон = null;
            this.послалКуда = null;
            this.бью = null;
            if (this.цель == null) {
                McFriend.LOGGER.info("Боря: добыча — жила кончилась, добыл блоков {}", (Object)жила.добыто);
                к.докопал(мир);
                this.кончил = true;
                return;
            }
        }
        this.кЦели(who, мир, к);
    }

    private void кЦели(BoryaEntity who, class_3218 мир, Кирка к) {
        boolean послал;
        class_2338 закрывает;
        class_2338 рядом;
        boolean отсюда;
        class_2338 помеха;
        boolean достаёт;
        class_2338 б = this.цель;
        class_2338 тут = Кирка.гдеСтоит(мир, who);
        boolean bl = достаёт = who.method_24828() && Кирка.дотянется(мир, who, who.method_33571(), б) && (!б.equals((Object)who.method_24515().method_10074()) || Кирка.можноПодСобой(мир, б));
        if (достаёт && !this.строя && !б.equals((Object)this.сРуки) && !Кирка.дотянется(мир, who, who.method_33571(), б, 2.5)) {
            if (!б.equals((Object)this.местоДля)) {
                this.место = Кирка.гдеВстать(мир, who, б);
                this.местоДля = б.method_10062();
            }
            if (this.место != null && who.method_24515().equals((Object)this.пешкомНетОткуда) && this.пешкомНет.contains(this.место.method_10063())) {
                McFriend.LOGGER.info("Боря: добыча — к месту поближе {} у {} пешком отсюда не дойти (уже искал), бью отсюда", (Object)this.место.method_23854(), (Object)б.method_23854());
                this.сРуки = б.method_10062();
            } else {
                boolean bl2 = достаёт = this.место == null || !Кирка.близко(who, this.место, б) || тут.equals((Object)this.место);
            }
        }
        if (достаёт) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            this.бить(who, мир, к, б);
            return;
        }
        this.бью = null;
        if (this.заслон != null) {
            if (who.method_24828()) {
                class_238 class_2383 = new class_238(this.заслон);
                if (class_2383.method_49271(who.method_33571()) <= 20.25) {
                    this.кЦелиС = who.field_6012;
                    if (Burrow.выкопать(who, мир, this.заслон, this)) {
                        ++this.помех;
                        McFriend.LOGGER.info("Боря: добыча — руду {} с моей стороны закрывал блок {}: выбил его ({} из {})", new Object[]{б.method_23854(), this.заслон.method_23854(), this.помех, 4});
                        this.заслон = null;
                        this.место = null;
                        this.строя = false;
                        this.местоДля = null;
                    }
                    return;
                }
            }
            this.заслон = null;
        }
        if (who.method_24828() && this.помех < 4 && !Кирка.дотянется(мир, who, who.method_33571(), б) && (помеха = Кирка.помеха(мир, who, б)) != null) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            this.кЦелиС = who.field_6012;
            if (Burrow.выкопать(who, мир, помеха, this)) {
                ++this.помех;
                this.место = null;
                this.строя = false;
                this.местоДля = null;
                McFriend.LOGGER.info("Боря: добыча — руду {} закрывал блок {}: выкопал его ({} из {})", new Object[]{б.method_23854(), помеха.method_23854(), this.помех, 4});
            }
            return;
        }
        double до = Math.sqrt(who.method_5707(class_243.method_24953((class_2382)(this.место != null ? this.место : б))));
        if (до < this.ближе - 0.5) {
            this.ближе = до;
            this.кЦелиС = who.field_6012;
        }
        if (this.trip >= 0 && who.trip() == this.trip && who.цельХода() != null && !who.ищетДорогу() && this.былТут.add(who.method_24515().method_10063())) {
            this.кЦелиС = who.field_6012;
        }
        if (who.field_6012 - this.кЦелиС > 240) {
            McFriend.LOGGER.info("Боря: добыча — до {} не добраться за {} с, этот блок пока не трогаю", (Object)б.method_23854(), (Object)12);
            к.недостать(мир, б);
            this.цель = null;
            return;
        }
        Стоя стоя = Добывает.стоя(мир, who);
        boolean bl3 = отсюда = Кирка.дотянется(мир, who, стоя.глаза(), б) && (!б.equals((Object)стоя.опора()) || Кирка.можноПодСобой(мир, б));
        if (this.место != null && this.место.equals((Object)this.кМесту) && this.trip >= 0 && who.trip() == this.trip && Кирка.близко(who, this.место, б) && !тут.equals((Object)this.место)) {
            if (отсюда && !this.пешкомПослан) {
                who.stop();
                this.trip = -1;
                this.послалВ = -1073741824;
            } else {
                if (who.ищетДорогу()) {
                    return;
                }
                if (!who.getRoute().reached() && who.method_24828() && отсюда) {
                    McFriend.LOGGER.info("Боря: добыча — к месту вплотную {} у {} не пройти ({}), бью отсюда", new Object[]{this.место.method_23854(), б.method_23854(), who.getRoute().why()});
                    this.сРуки = б.method_10062();
                    return;
                }
            }
        }
        if (!this.строя && this.пешкомПослан && this.место != null && this.место.equals((Object)this.послалКуда) && this.trip >= 0 && who.trip() != this.trip && !who.ищетДорогу() && who.method_24828() && отсюда && !тут.equals((Object)this.место)) {
            McFriend.LOGGER.info("Боря: добыча — к месту поближе {} у {} пешком не дойти ({}), бью отсюда", new Object[]{this.место.method_23854(), б.method_23854(), who.getRoute().why()});
            if (!who.method_24515().equals((Object)this.пешкомНетОткуда)) {
                this.пешкомНет.clear();
                this.пешкомНетОткуда = who.method_24515().method_10062();
            }
            this.пешкомНет.add(this.место.method_10063());
            this.сРуки = б.method_10062();
            this.trip = -1;
            return;
        }
        if (!this.строя && this.смен >= 2 && отсюда && who.method_24828()) {
            McFriend.LOGGER.info("Боря: добыча — к {} подходил то пешком, то с копанием ({} смены): не мечусь, бью отсюда; я в {}", new Object[]{б.method_23854(), this.смен, who.method_24515().method_23854()});
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.сРуки = б.method_10062();
            this.trip = -1;
            return;
        }
        class_2338 куда = this.место;
        if (куда != null && куда.equals((Object)this.послалКуда) && this.trip >= 0 && who.trip() == this.trip && who.цельХода() != null && (this.строя || this.пешкомПослан == отсюда)) {
            return;
        }
        if (this.строя && this.место != null && this.место.equals((Object)this.послалКуда) && this.trip >= 0 && who.trip() != this.trip && !who.ищетДорогу() && who.method_24828() && !тут.equals((Object)this.место)) {
            McFriend.LOGGER.info("Боря: добыча — к точке {} у {} ходок не довёл ({}), беру другую", new Object[]{this.место.method_23854(), б.method_23854(), who.getRoute().why()});
            к.плохоеМесто(this.место);
            this.место = null;
            this.строя = false;
            this.послалКуда = null;
            this.trip = -1;
        }
        if (this.место == null && !who.method_24828() && !who.method_5799() && б.equals((Object)стоя.опора()) && отсюда) {
            return;
        }
        if (who.field_6012 - this.послалВ < 20) {
            return;
        }
        this.послалВ = who.field_6012;
        if (this.место == null) {
            this.место = Кирка.гдеВстать(мир, who, б);
            this.строя = false;
        }
        if (this.место == null) {
            this.место = Кирка.гдеСтроить(мир, who, б);
            boolean bl4 = this.строя = this.место != null;
            if (this.строя) {
                McFriend.LOGGER.info("Боря: добыча — готового места у {} нет: строю к точке {}, я в {}, блоков {}", new Object[]{б.method_23854(), this.место.method_23854(), who.method_24515().method_23854(), Burrow.блоков(who)});
            }
        }
        if (this.место == null && Кирка.местоУЛавы(мир, who, б)) {
            McFriend.LOGGER.info("Боря: добыча — у {} встать можно только ближе трёх клеток к лаве: не беру, мимо; я в {}", (Object)б.method_23854(), (Object)who.method_24515().method_23854());
            к.уЛавы(мир, б);
            this.цель = null;
            return;
        }
        if (this.место == null && this.помех < 4 && (рядом = Кирка.гдеВстатьБезЛуча(мир, who, б)) != null && !тут.equals((Object)рядом)) {
            this.место = рядом;
            this.местоДля = б.method_10062();
            return;
        }
        if (this.место == null && who.method_24828() && this.помех < 4 && (закрывает = Кирка.заслон(мир, who, б)) != null) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            McFriend.LOGGER.info("Боря: добыча — к {} ни встать, ни построить, а с моей стороны её закрывает {}: выбиваю его, я в {}", new Object[]{б.method_23854(), закрывает.method_23854(), who.method_24515().method_23854()});
            this.заслон = закрывает;
            this.кЦелиС = who.field_6012;
            return;
        }
        if (this.место == null) {
            McFriend.LOGGER.info("Боря: добыча — к {} ни встать, ни построить ({}): пока откладываю", (Object)б.method_23854(), (Object)(who.естьЧемСтроить() ? "точки рядом нет" : "строить нечем"));
            к.отложить(б);
            this.цель = null;
            return;
        }
        if (тут.equals((Object)this.место) && who.method_24828()) {
            к.плохоеМесто(this.место);
            this.место = null;
            this.строя = false;
            return;
        }
        if (this.строя) {
            who.пешком(false);
            this.пешкомПослан = false;
            if (к.сам()) {
                who.копатьЗаБлоками(true);
                this.копаетКРуде = true;
            }
            послал = who.sendToExact(this.место);
        } else {
            if (this.шёлПешком != null && this.шёлПешком != отсюда) {
                ++this.смен;
            }
            this.шёлПешком = отсюда;
            who.пешком(отсюда);
            this.пешкомПослан = отсюда;
            if (к.сам()) {
                who.копатьЗаБлоками(!отсюда);
                this.копаетКРуде = true;
            }
            послал = who.sendTo(this.место);
        }
        if (послал) {
            this.trip = who.trip();
            this.кМесту = this.место;
            this.послалКуда = this.место;
        } else {
            к.плохоеМесто(this.место);
            this.место = null;
            this.строя = false;
            this.местоДля = null;
        }
    }

    private static Стоя стоя(class_3218 мир, BoryaEntity who) {
        if (!who.method_24828()) {
            class_2338 под = who.method_24515();
            int i = 0;
            while (i <= 4) {
                double верх;
                class_265 форма = мир.method_8320(под).method_26220((class_1922)мир, под);
                if (!форма.method_1110() && (верх = (double)под.method_10264() + форма.method_1105(class_2350.class_2351.field_11052)) <= who.method_23318() + 0.01) {
                    return new Стоя(new class_243(who.method_23317(), верх + (double)who.method_5751(), who.method_23321()), под);
                }
                ++i;
                под = под.method_10074();
            }
        }
        return new Стоя(who.method_33571(), who.method_24515().method_10074());
    }

    private void бить(BoryaEntity who, class_3218 мир, Кирка к, class_2338 б) {
        class_1799 кирка;
        Кирка.Жила жила = к.жила;
        class_1657 ты = Кирка.ты(мир, who, 64.0);
        if (Кирка.подТобой(ты, б)) {
            к.недостать(мир, б);
            this.цель = null;
            return;
        }
        if (б.equals((Object)who.method_24515().method_10074())) {
            if (!Кирка.можноПодСобой(мир, б)) {
                McFriend.LOGGER.info("Боря: добыча — руда {} под ногами, а под ней лава или пусто: не бью, пока стою на ней", (Object)б.method_23854());
                к.отложить(б);
                this.цель = null;
                return;
            }
            if (!б.equals((Object)this.бью)) {
                McFriend.LOGGER.info("Боря: добыча — руда {} под ногами: бью под собой, опущусь на её место; я в {}", (Object)б.method_23854(), (Object)who.method_24515().method_23854());
            }
        }
        class_2680 s = Добывает.зажечь(мир, б, мир.method_8320(б));
        if (!б.equals((Object)this.бью)) {
            this.бью = б;
            this.сделано = 0.0;
            this.взмах = 0;
            this.бьюС = who.field_6012;
            к.другойКиркой = Кирка.хозяйкинаНеБерёт(who, s);
            who.инструментДля(s);
            к.другойКиркой = false;
        }
        if (!(кирка = who.method_6047()).method_7951(s)) {
            this.бью = null;
            return;
        }
        class_243 середина = class_243.method_24953((class_2382)б);
        Gaze.глазами(who, середина);
        who.копаетДелом();
        if (this.взмах++ % 6 == 0) {
            who.method_6104(class_1268.field_5808);
            class_2498 звук = s.method_26231();
            мир.method_8396(null, б, звук.method_10596(), class_3419.field_15245, (звук.method_10597() + 1.0f) / 8.0f, звук.method_10599() * 0.5f);
            мир.method_14199((class_2394)new class_2388(class_2398.field_11217, s), середина.field_1352, середина.field_1351, середина.field_1350, 6, 0.3, 0.3, 0.3, 0.02);
            if (s.method_26204() instanceof class_2449) {
                мир.method_14199((class_2394)class_2390.field_11188, середина.field_1352, середина.field_1351, середина.field_1350, 8, 0.45, 0.45, 0.45, 0.0);
            }
        }
        double тиков = Math.max(1.0, Breaking.ticksКакНаЗемле((class_1922)мир, б, s, (class_1309)who));
        this.сделано += 1.0 / тиков;
        мир.method_8517(who.method_5628(), б, Math.min(9, (int)(this.сделано * 10.0)));
        if (this.сделано < 1.0) {
            return;
        }
        мир.method_8517(who.method_5628(), б, -1);
        this.бью = null;
        boolean хозяйкина = КиркаХозяйки.она(кирка);
        Map<class_1792, Integer> было = Кирка.рудноеУНего(who);
        int удача = MineProgress.удача();
        if (удача > 0 && who.method_59922().method_43058() < УДАЧА[удача]) {
            for (class_1799 вещь : class_2248.method_9609((class_2680)s, (class_3218)мир, (class_2338)б, null, (class_1297)who, (class_1799)class_1799.field_8037)) {
                class_2248.method_9577((class_1937)мир, (class_2338)б, (class_1799)вещь);
            }
            мир.method_14199((class_2394)class_2398.field_11211, середина.field_1352, середина.field_1351, середина.field_1350, 14, 0.45, 0.45, 0.45, 0.0);
            ++двойных;
            McFriend.LOGGER.info("Боря: удача {} — двойная добыча в {}", (Object)удача, (Object)б.method_23854());
        }
        мир.method_8651(б, true, (class_1297)who);
        who.подобрать(б);
        ++жила.добыто;
        if (к.сам() && who.свояШахта().пол(б)) {
            к.полВыбит.add(б.method_10062());
            McFriend.LOGGER.info("Боря: добыча — руда {} была полом моего хода: выбил, пол починю, когда кончу жилу", (Object)б.method_23854());
        }
        if (кирка.method_7963()) {
            кирка.method_7970(1, (class_1309)who, class_1304.field_6173);
        }
        Map<class_1792, Integer> стало = Кирка.рудноеУНего(who);
        HashSet<class_1792> прибыло = new HashSet<class_1792>();
        for (Map.Entry<class_1792, Integer> е : стало.entrySet()) {
            int сколько = е.getValue() - было.getOrDefault(е.getKey(), 0);
            if (сколько <= 0) continue;
            к.добыл(е.getKey(), сколько);
            прибыло.add(е.getKey());
        }
        int уровень = MineProgress.добавитьОпыт(Добывает.вес(жила.какая));
        Object[] objectArray = new Object[11];
        objectArray[0] = жила.какая.метка;
        objectArray[1] = б.method_23854();
        objectArray[2] = who.field_6012 - this.бьюС;
        objectArray[3] = (int)Math.ceil(тиков);
        objectArray[4] = Добывает.вес(жила.какая);
        objectArray[5] = MineProgress.опыт();
        objectArray[6] = MineProgress.нужноОпыта();
        objectArray[7] = уровень > 0 ? ", уровень " + уровень : "";
        Object object = objectArray[8] = кирка.method_7960() ? "сломалась" : кирка.method_7936() - кирка.method_7919() + " осталось";
        objectArray[9] = КиркаХозяйки.она(кирка) ? "хозяйки" : (кирка.method_7960() ? "-" : class_7923.field_41178.method_10221((Object)кирка.method_7909()).method_12832());
        Object[] objectArray2 = new Object[1];
        стоялВ = Math.sqrt(new class_238(б).method_49271(who.method_33571()));
        objectArray2[0] = стоялВ;
        objectArray[10] = String.format(Locale.ROOT, "%.1f", objectArray2);
        McFriend.LOGGER.info("Боря: добыча — выкопал {} в {} за {} тиков (как ты: {}), +{} опыта ({} из {}{}), кирка: {}, {}, стоял в {} бл", objectArray);
        if (к.сам()) {
            СамВШахту.вСчётПохода(who, б, жила.какая);
            return;
        }
        for (Первая п : ПЕРВЫЕ) {
            if (!прибыло.contains(п.кусок()) || п.была().getAsBoolean()) continue;
            п.сказана().run();
            this.показать(who, new class_1799((class_1935)п.кусок()), п.вид());
            return;
        }
        if (хозяйкина && !кирка.method_7960() && КиркаХозяйки.осталось(кирка) <= 5 && !к.трещалаСказал) {
            к.трещалаСказал = true;
            this.показать(who, кирка, Lines.ШАХТА_КИРКА_ТРЕЩИТ);
        }
    }

    private void показать(BoryaEntity who, class_1799 вещь, class_2960 вид) {
        class_1263 class_12632;
        class_1799 вПравой = who.method_6047();
        if (!вПравой.method_7960() && (class_12632 = who.bag()) instanceof class_1277) {
            class_1277 мешок = (class_1277)class_12632;
            class_1799 не = мешок.method_5491(вПравой.method_7972());
            if (не.method_7960()) {
                who.method_6122(class_1268.field_5808, class_1799.field_8037);
            } else if (не.method_7947() != вПравой.method_7947()) {
                who.method_6122(class_1268.field_5808, не);
            }
        }
        who.stop();
        class_1799 вЛевой = who.method_6079();
        if (!вЛевой.method_7960()) {
            who.method_5673(class_1304.field_6171, who.stow(вЛевой));
        }
        if (who.method_6079().method_7960()) {
            who.method_5673(class_1304.field_6171, вещь.method_46651(1));
            who.method_5946(class_1304.field_6171, 0.0f);
            who.кирка().показано = вещь.method_7909();
        }
        who.показывать(true);
        this.рука = УчитсяКопать.гдеРука(who);
        who.eyes().смотреть(this.рука, false);
        this.шаг = Шаг.ГОВОРИТ;
        if (!Remark.сказать(who, вид, this)) {
            this.убратьПоказ(who);
        }
    }

    private void говорит(BoryaEntity who) {
        if (this.рука != null) {
            who.eyes().смотреть(this.рука, false);
        }
        if (!who.bubble().моя(this)) {
            this.убратьПоказ(who);
        }
    }

    private void убратьПоказ(BoryaEntity who) {
        Кирка.убратьПоказ(who);
        if (who.кирка().жила != null) {
            who.инструментДля(who.кирка().жила.руда());
        }
        if (this.рука != null) {
            Gaze.отпустить(who, this.рука);
        }
        this.рука = null;
        this.шаг = Шаг.ИДЁТ;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        class_1937 class_19372;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        if (this.бью != null && (class_19372 = who.method_37908()) instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            мир.method_8517(who.method_5628(), this.бью, -1);
        }
        Кирка.убратьПоказ(who);
        if (this.рука != null) {
            Gaze.отпустить(who, this.рука);
        }
        who.строить(false);
        who.пешком(false);
        if (this.копаетКРуде) {
            who.копатьЗаБлоками(false);
            this.копаетКРуде = false;
        }
        this.цель = null;
        this.место = null;
        this.строя = false;
        this.бью = null;
        this.рука = null;
        this.trip = -1;
    }

    static {
        ПЕРВЫЕ = List.of(new Первая(class_1802.field_8713, MineProgress::первыйУголь, MineProgress::первыйУгольСказан, Lines.ШАХТА_ПЕРВЫЙ_УГОЛЬ), new Первая(class_1802.field_33400, MineProgress::первоеЖелезо, MineProgress::первоеЖелезоСказано, Lines.ШАХТА_ПЕРВОЕ_ЖЕЛЕЗО), new Первая(class_1802.field_8759, MineProgress::первыйЛазурит, MineProgress::первыйЛазуритСказан, Lines.ШАХТА_ПЕРВЫЙ_ЛАЗУРИТ), new Первая(class_1802.field_33402, () -> MineProgress.перваяБыла("золото"), () -> MineProgress.перваяСказана("золото"), Lines.ШАХТА_ПЕРВОЕ_ЗОЛОТО), new Первая(class_1802.field_8725, () -> MineProgress.перваяБыла("красная"), () -> MineProgress.перваяСказана("красная"), Lines.ШАХТА_ПЕРВАЯ_КРАСНАЯ), new Первая(class_1802.field_8477, () -> MineProgress.перваяБыла("алмаз"), () -> MineProgress.перваяСказана("алмаз"), Lines.ШАХТА_ПЕРВЫЙ_АЛМАЗ), new Первая(class_1802.field_8687, () -> MineProgress.перваяБыла("изумруд"), () -> MineProgress.перваяСказана("изумруд"), Lines.ШАХТА_ПЕРВЫЙ_ИЗУМРУД));
    }

    private static enum Шаг {
        ИДЁТ,
        ГОВОРИТ;

    }

    private record Первая(class_1792 кусок, BooleanSupplier была, Runnable сказана, class_2960 вид) {
    }

    private record Стоя(class_243 глаза, class_2338 опора) {
    }
}

