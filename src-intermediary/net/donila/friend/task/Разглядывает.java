/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.ПодЗемлёй;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_5689;
import net.minecraft.class_5691;
import net.minecraft.class_5803;

public final class Разглядывает
implements Task {
    static final int RANK = 11;
    static final int ПЕРВАЯ_НЕ_МЕНЬШЕ = 40;
    static final int ДОЛЬШЕ = 240;
    static final double ПОДОЙТИ = 2.5;
    static final double ТЫ_ПОШЁЛ = 0.6;
    static final int ОГЛЯДЫВАЕТ = 30;
    private ПодЗемлёй.Встреча встреча;
    private class_1657 ты;
    private class_243 тыГде;
    private int с;
    private boolean сказал;
    private boolean досказал;
    private boolean звучала;
    private boolean кончил;
    private int trip = -1;
    private class_243 смотрит;
    private int оглядитсяВ;
    private List<class_243> цели = List.of();
    private int цель;
    static final int ЦЕЛИ_ДАЛЬ = 10;
    static final int ЦЕЛЕЙ = 4;
    static final double ТЫ_БЛИЖЕ = 8.0;
    static final int ПЕРВАЯ_СИДИТ = 60;
    private int присел = -1;

    @Override
    public String name() {
        return "разглядывает";
    }

    @Override
    public String doing() {
        if (this.встреча == null) {
            return "";
        }
        return switch (this.встреча.как()) {
            default -> throw new MatchException(null, null);
            case ПодЗемлёй.Как.ПЕРВАЯ -> "видит впервые";
            case ПодЗемлёй.Как.СТОЯ -> "разглядывает";
            case ПодЗемлёй.Как.ВСПОМИНАЕТ -> "вспоминает";
        };
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        class_1657 ты = ПодЗемлёй.ты(who);
        return who.подЗемлёй().встреча() != null && ПодЗемлёй.свободен(who) && ты != null && (double)who.method_5739((class_1297)ты) <= 8.0 && !who.bubble().говорит();
    }

    @Override
    public void begin(BoryaEntity who) {
        Lines.Фраза фраза;
        this.встреча = who.подЗемлёй().взятьВстречу();
        this.ты = ПодЗемлёй.ты(who);
        this.с = who.field_6012;
        this.сказал = false;
        this.досказал = false;
        this.звучала = false;
        this.trip = -1;
        this.смотрит = null;
        this.оглядитсяВ = 0;
        this.цели = List.of();
        this.цель = 0;
        boolean bl = this.кончил = this.встреча == null || this.ты == null;
        if (this.кончил) {
            return;
        }
        this.тыГде = this.ты.method_19538();
        this.присел = -1;
        if (this.встреча.как() != ПодЗемлёй.Как.СТОЯ && this.встреча.моб() == null) {
            who.stop();
        }
        if ((фраза = this.фраза(who)) == null || фраза.пусто()) {
            this.засчитать(who);
            this.кончил = true;
            return;
        }
        if (this.встреча.как() == ПодЗемлёй.Как.ВСПОМИНАЕТ) {
            who.said().сказал(Lines.ШАХТА_ВСПОМНИЛ, who.method_37908().method_8510());
            who.met().встретил(Lines.ШАХТА_ВСПОМНИЛ);
        } else {
            who.said().сказал(this.встреча.вид(), who.method_37908().method_8510());
        }
        if (this.встреча.как() == ПодЗемлёй.Как.СТОЯ) {
            who.met().встретил(this.встреча.вид());
        }
        if (this.встреча.моб() != null) {
            who.смотретьПокаГоворит(this.встреча.моб().method_33571(), this);
        } else if (this.встреча.как() == ПодЗемлёй.Как.ПЕРВАЯ) {
            class_1937 class_19372;
            this.цели = Разглядывает.целиВПещере(who, this.встреча.вид());
            if (фраза.наРельсы() && (class_19372 = who.method_37908()) instanceof class_3218) {
                class_3218 мир = (class_3218)class_19372;
                List<class_243> рельсы = who.постройки().рельсы(мир, who);
                if (!рельсы.isEmpty()) {
                    this.цели = рельсы;
                }
            }
            McFriend.LOGGER.info("Боря: под землёй — {} впервые, гляжу: {}", (Object)this.встреча.вид().method_12832(), this.цели.isEmpty() ? "не на что, оглядываюсь" : this.цели.size() + ", ближний " + class_2338.method_49638((class_2374)((class_2374)this.цели.get(0))).method_23854());
            if (!this.цели.isEmpty()) {
                this.смотрит = this.цели.get(0);
                this.цель = 1;
                this.оглядитсяВ = who.field_6012 + 30;
                who.eyes().разглядывать(this.смотрит, 2);
            }
        }
        who.bubble().сказатьСЛицом(фраза, this, this.встреча.вид().method_12832());
        this.сказал = true;
        who.постройки().начато(who, this.встреча);
        McFriend.LOGGER.info("Боря: под землёй {} — {}: «{}»", new Object[]{this.doing(), this.встреча.вид().method_12832(), фраза.текст()});
    }

    private Lines.Фраза фраза(BoryaEntity who) {
        return switch (this.встреча.как()) {
            default -> throw new MatchException(null, null);
            case ПодЗемлёй.Как.ПЕРВАЯ, ПодЗемлёй.Как.СТОЯ -> {
                if (this.встреча.моб() != null && this.встреча.вид().equals((Object)Lines.имя(this.встреча.моб()))) {
                    yield Lines.про(this.встреча.моб(), who.met(), who.method_59922());
                }
                yield Lines.про(this.встреча.вид(), (class_1297)who, who.met(), who.method_59922(), this.встреча.есть(), this.встреча.нужно());
            }
            case ПодЗемлёй.Как.ВСПОМИНАЕТ -> Lines.про(Lines.ШАХТА_ВСПОМНИЛ, (class_1297)who, who.met(), who.method_59922(), Set.of(this.встреча.метка()), Set.of(this.встреча.метка()));
        };
    }

    private void засчитать(BoryaEntity who) {
        class_2960 вид = this.встреча.вид();
        if (this.встреча.как() != ПодЗемлёй.Как.СТОЯ && !who.постройки().засчитать(who, вид)) {
            who.met().встретил(вид);
        }
        who.подЗемлёй().состоялась(вид);
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean тыПошёл;
        if (this.кончил || this.ты == null) {
            return;
        }
        if (this.ты.method_37908() != who.method_37908()) {
            McFriend.LOGGER.info("Боря: под землёй — ты в другом мире, разглядывать бросаю");
            this.кончил = true;
            return;
        }
        class_1297 моб = this.встреча.моб();
        boolean bl = тыПошёл = this.ты.method_19538().method_1022(this.тыГде) > 0.6;
        if (who.bubble().чья() == this) {
            this.звучала = true;
        }
        if (this.сказал && !this.досказал && !who.bubble().моя(this)) {
            if (!this.звучала) {
                McFriend.LOGGER.info("Боря: под землёй — фразу ({}) не сказал, встреча не считается", (Object)this.встреча.вид().method_12832());
                this.кончил = true;
                return;
            }
            this.досказал = true;
            if (this.встреча.как() != ПодЗемлёй.Как.СТОЯ) {
                this.засчитать(who);
            }
        }
        if ((double)who.method_5739((class_1297)this.ты) > 8.0 && (!this.звучала || this.досказал)) {
            McFriend.LOGGER.info("Боря: под землёй — ты в {} бл, бросаю разглядывать, иду к тебе", (Object)String.format(Locale.ROOT, "%.0f", Float.valueOf(who.method_5739((class_1297)this.ты))));
            this.кончил = true;
            return;
        }
        switch (this.встреча.как()) {
            case ПЕРВАЯ: {
                boolean нагляделся;
                if (моб != null && моб.method_5805()) {
                    Gaze.at((class_1308)who, моб.method_33571());
                    if (this.подойти(who, моб) && this.присел < 0) {
                        this.присел = who.field_6012;
                    }
                } else {
                    this.оглядываться(who);
                }
                boolean bl2 = моб == null ? who.field_6012 - this.с >= 40 : (нагляделся = this.присел >= 0 && who.field_6012 - this.присел >= 60);
                if (!this.досказал || !нагляделся) break;
                this.кончил = true;
                break;
            }
            case СТОЯ: {
                if (тыПошёл || моб == null || !моб.method_5805()) {
                    this.кончил = true;
                    return;
                }
                Gaze.at((class_1308)who, моб.method_33571());
                this.подойти(who, моб);
                break;
            }
            case ВСПОМИНАЕТ: {
                if (!this.досказал) break;
                this.кончил = true;
            }
        }
    }

    private boolean подойти(BoryaEntity who, class_1297 моб) {
        if ((double)who.method_5739(моб) > 2.5) {
            if (this.trip < 0 || who.trip() != this.trip) {
                class_2338 к = Spots.near((class_1922)who.method_37908(), Spots.of(who.method_37908()), моб.method_24515(), 1, 2, 3, 2, who.method_24515(), who.method_17682());
                if (к == null) {
                    who.присесть(true);
                    return true;
                }
                who.присесть(false);
                who.sendTo(к);
                this.trip = who.trip();
            }
            return false;
        }
        who.stop();
        who.присесть(true);
        return true;
    }

    private void оглядываться(BoryaEntity who) {
        if (who.field_6012 >= this.оглядитсяВ) {
            this.оглядитсяВ = who.field_6012 + 30;
            if (!this.цели.isEmpty()) {
                this.смотрит = this.цели.get(this.цель % this.цели.size());
                ++this.цель;
            } else {
                float поворот = who.method_36454() + (who.method_59922().method_43057() - 0.5f) * 200.0f;
                double вверх = (double)who.method_59922().method_43057() * 0.8;
                class_243 куда = class_243.method_1030((float)0.0f, (float)поворот).method_1031(0.0, вверх, 0.0).method_1029().method_1021(6.0);
                this.смотрит = who.method_33571().method_1019(куда);
            }
        }
        if (this.смотрит == null) {
            return;
        }
        if (!this.цели.isEmpty()) {
            who.eyes().разглядывать(this.смотрит, 2);
        } else {
            Gaze.at((class_1308)who, this.смотрит);
        }
    }

    public static List<class_243> целиВПещере(BoryaEntity who, class_2960 вид) {
        boolean карст = Lines.ШАХТА_КАРСТОВАЯ.equals((Object)вид);
        if (!карст && !Lines.ШАХТА_ПЫШНАЯ.equals((Object)вид)) {
            List<class_243> list;
            class_1937 class_19372 = who.method_37908();
            if (class_19372 instanceof class_3218) {
                class_3218 мир = (class_3218)class_19372;
                list = who.постройки().цели(мир, who, вид);
            } else {
                list = List.of();
            }
            return list;
        }
        class_1937 мир = who.method_37908();
        class_243 глаза = who.method_33571();
        class_2338 ц = class_2338.method_49638((class_2374)глаза);
        ArrayList<class_2338> найдено = new ArrayList<class_2338>();
        class_2338.class_2339 к = new class_2338.class_2339();
        for (int dx = -10; dx <= 10; ++dx) {
            for (int dy = -10; dy <= 10; ++dy) {
                for (int dz = -10; dz <= 10; ++dz) {
                    if (dx * dx + dy * dy + dz * dz > 100) continue;
                    к.method_10103(ц.method_10263() + dx, ц.method_10264() + dy, ц.method_10260() + dz);
                    class_2680 что = мир.method_8320((class_2338)к);
                    if (!(карст ? Разглядывает.сталактит(что) : Разглядывает.цветёт(что)) || !Разглядывает.видно(мир, (class_1297)who, глаза, (class_2338)к)) continue;
                    найдено.add(к.method_10062());
                }
            }
        }
        найдено.sort(Comparator.comparingDouble(р -> class_243.method_24953((class_2382)р).method_1025(глаза)));
        ArrayList<class_243> точки = new ArrayList<class_243>();
        for (class_2338 р2 : найдено.subList(0, Math.min(4, найдено.size()))) {
            точки.add(class_243.method_24953((class_2382)р2).method_1031(0.0, карст ? -0.3 : 0.0, 0.0));
        }
        return List.copyOf(точки);
    }

    public static boolean сталактит(class_2680 что) {
        return что.method_27852(class_2246.field_28048) && что.method_11654((class_2769)class_5689.field_28050) == class_2350.field_11033 && что.method_11654((class_2769)class_5689.field_28051) == class_5691.field_28065;
    }

    public static boolean цветёт(class_2680 что) {
        return (что.method_27852(class_2246.field_28675) || что.method_27852(class_2246.field_28676)) && (Boolean)что.method_11654((class_2769)class_5803.field_28688) != false || что.method_27852(class_2246.field_28677) || что.method_27852(class_2246.field_28679) || что.method_27852(class_2246.field_28678);
    }

    static boolean видно(class_1937 мир, class_1297 who, class_243 глаза, class_2338 к) {
        class_3965 удар = мир.method_17742(new class_3959(глаза, class_243.method_24953((class_2382)к), class_3959.class_3960.field_17559, class_3959.class_242.field_1348, who));
        return удар.method_17783() == class_239.class_240.field_1333 || удар.method_17777().equals((Object)к);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.ты == null || !this.ты.method_5805() || who.field_6012 - this.с > 240;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.встреча != null && this.сказал && !this.досказал && !this.звучала) {
            who.bubble().оборвать(this);
        } else if (this.встреча != null && this.встреча.как() == ПодЗемлёй.Как.ПЕРВАЯ && this.сказал && !this.досказал) {
            who.подЗемлёй().прервана(this.встреча.вид(), this.встреча.метка());
        }
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        who.присесть(false);
        if (this.встреча != null && this.встреча.моб() != null) {
            Gaze.отпустить(who, this.встреча.моб().method_33571());
        }
        if (this.смотрит != null) {
            Gaze.отпустить(who, this.смотрит);
        }
        this.встреча = null;
        this.ты = null;
        this.смотрит = null;
        this.trip = -1;
    }
}

