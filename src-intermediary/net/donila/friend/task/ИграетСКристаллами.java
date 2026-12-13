/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Постройки;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

final class ИграетСКристаллами
implements Task {
    static final int RANK = 11;
    static final int БЕГАЕТ_ТИКОВ = 160;
    static final int ИГРАЕТ_ТИКОВ = 900;
    static final int ФРАЗА_РАЗ_В = 400;
    private Как как;
    private class_1657 ты;
    private int с;
    private boolean кончил;
    private int trip = -1;
    private List<class_2338> куда = List.of();
    private int шаг;
    private class_2338 кристалл;
    static final int ТРОГАЕТ_РАЗ = 3;
    private int касаний;
    private final Map<class_2338, Integer> трогал = new HashMap<class_2338, Integer>();
    static final int ПОМНИТ_ТИКОВ = 1200;
    private int тронетВ;
    static final double ДОСТАЁТ = 2.5;
    static final double ДОШЁЛ_ДОСТАЁТ = 3.0;
    static final double С_ЗАПАСОМ = 2.2;
    private boolean дошёл;
    private final Set<class_2338> недостал = new HashSet<class_2338>();
    private int фразаВ;

    ИграетСКристаллами() {
    }

    @Override
    public String name() {
        return "играет с кристаллами";
    }

    @Override
    public String doing() {
        return this.как == Как.БЕГАЕТ ? "бегает по кристаллам" : "играет с кристаллами";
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
        if (!ПодЗемлёй.свободен(who) || who.bubble().говорит()) {
            return false;
        }
        class_1657 ты = ПодЗемлёй.ты(who);
        return ты != null && (double)who.method_5739((class_1297)ты) <= 8.0 && (who.постройки().звенеть(who) || who.постройки().играть(who));
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ты = ПодЗемлёй.ты(who);
        this.с = who.field_6012;
        this.кончил = this.ты == null;
        this.trip = -1;
        this.шаг = 0;
        this.кристалл = null;
        this.фразаВ = -400;
        if (this.кончил) {
            return;
        }
        if (who.постройки().звенеть(who)) {
            this.как = Как.БЕГАЕТ;
            this.звон(who, who.method_24515().method_10074(), 1.0f);
            boolean сказал = Remark.сказать(who, Lines.ШАХТА_ЖЕОДА, this, Set.of("зазвенел"), Set.of("зазвенел"));
            who.met().встретил(Lines.ШАХТА_ЖЕОДА);
            ArrayList<class_2338> пол = new ArrayList<class_2338>();
            for (class_2338 р : who.постройки().аметист()) {
                class_2338 ноги = р.method_10084();
                if (!(р.method_10262((class_2382)who.method_24515()) <= 49.0) || !Terrain.standable((class_1922)who.method_37908(), ноги, who.method_17682())) continue;
                пол.add(ноги);
            }
            Collections.shuffle(пол, new Random(who.method_59922().method_43055()));
            this.куда = пол.subList(0, Math.min(5, пол.size()));
            McFriend.LOGGER.info("Боря: жеода — зазвенело под лапой{}, бегаю: {} мест", (Object)(сказал ? ", сказал" : ""), (Object)this.куда.size());
            this.дальше(who);
            return;
        }
        this.как = Как.ИГРАЕТ;
        this.трогал.values().removeIf(т -> who.field_6012 - т > 1200 || т > who.field_6012);
        this.касаний = 0;
        this.недостал.clear();
        this.кристалл = this.следующий(who, null);
        boolean bl = this.кончил = this.кристалл == null;
        if (!this.кончил) {
            this.подойти(who);
            McFriend.LOGGER.info("Боря: жеода — ты стоишь, играю с кристаллом {}", (Object)this.кристалл.method_23854());
        }
    }

    private void дальше(BoryaEntity who) {
        if (this.шаг >= this.куда.size()) {
            this.кончил = true;
            return;
        }
        who.hurry(true);
        who.sendTo(this.куда.get(this.шаг++));
        this.trip = who.trip();
    }

    private class_2338 следующий(BoryaEntity who, class_2338 кроме) {
        class_2338 лучший = null;
        int когда = Integer.MAX_VALUE;
        for (class_2338 к : who.постройки().кристаллы(who)) {
            int т = this.трогал.getOrDefault(к, Integer.MIN_VALUE);
            if (к.equals((Object)кроме) || this.недостал.contains(к) || т >= когда || !this.достать(who, к)) continue;
            когда = т;
            лучший = к;
        }
        return лучший;
    }

    private boolean достать(BoryaEntity who, class_2338 к) {
        return class_243.method_24953((class_2382)к).method_1022(who.method_19538()) <= 2.5 || ИграетСКристаллами.место(who, к) != null;
    }

    private static class_2338 место(BoryaEntity who, class_2338 к) {
        class_243 середина = class_243.method_24953((class_2382)к);
        return Spots.near((class_1922)who.method_37908(), Spots.of(who.method_37908()), к, 1, 2, 2, 2, who.method_24515(), who.method_17682(), где -> class_243.method_24955((class_2382)где).method_1022(середина) <= 2.2);
    }

    private void перейти(BoryaEntity who) {
        this.касаний = 0;
        class_2338 другой = this.следующий(who, this.кристалл);
        if (другой == null) {
            return;
        }
        Gaze.отпустить(who, class_243.method_24953((class_2382)this.кристалл));
        McFriend.LOGGER.info("Боря: жеода — потрогал {} {} раза, к другому кристаллу {}", new Object[]{this.кристалл.method_23854(), 3, другой.method_23854()});
        this.кристалл = другой;
        who.присесть(false);
        this.подойти(who);
    }

    private void подойти(BoryaEntity who) {
        this.дошёл = false;
        if (class_243.method_24953((class_2382)this.кристалл).method_1022(who.method_19538()) <= 2.2) {
            who.stop();
            this.дошёл = true;
            return;
        }
        class_2338 к = ИграетСКристаллами.место(who, this.кристалл);
        if (к == null || к.equals((Object)who.method_24515())) {
            who.stop();
            this.дошёл = true;
            return;
        }
        who.hurry(false);
        who.sendTo(к);
        this.trip = who.trip();
    }

    private void недостать(BoryaEntity who, double даль) {
        this.недостал.add(this.кристалл);
        class_2338 другой = this.следующий(who, this.кристалл);
        McFriend.LOGGER.info("Боря: жеода — до кристалла {} не достать, {} бл; {}", new Object[]{this.кристалл.method_23854(), String.format(Locale.ROOT, "%.2f", даль), другой == null ? "других нет, кончил" : "к другому " + другой.method_23854()});
        if (другой == null) {
            this.кончил = true;
            return;
        }
        Gaze.отпустить(who, class_243.method_24953((class_2382)this.кристалл));
        this.кристалл = другой;
        this.касаний = 0;
        who.присесть(false);
        this.подойти(who);
    }

    private void звон(BoryaEntity who, class_2338 где, float высота) {
        float какПриХодьбе = 0.5f + who.method_59922().method_43057() * 1.2f;
        who.method_37908().method_8396(null, где, class_3417.field_26941, class_3419.field_15245, 1.0f, 1.0f);
        who.method_37908().method_8396(null, где, class_3417.field_26980, class_3419.field_15245, 1.3f, какПриХодьбе);
        McFriend.LOGGER.info("Боря: жеода — шаг по аметисту и звон в {} ({}), высота {}", new Object[]{где.method_23854(), this.как == Как.БЕГАЕТ ? "бегает" : "трогает лапой", String.format(Locale.ROOT, "%.2f", Float.valueOf(какПриХодьбе))});
    }

    @Override
    public void tick(BoryaEntity who) {
        double даль;
        if (this.кончил || this.ты == null) {
            return;
        }
        if (!this.ты.method_5805() || (double)who.method_5739((class_1297)this.ты) > 8.0) {
            this.кончил = true;
            return;
        }
        if (this.как == Как.БЕГАЕТ) {
            class_2680 под = who.method_37908().method_8320(who.method_24515().method_10074());
            if (who.field_6012 % 6 == 0 && (под.method_27852(class_2246.field_27159) || под.method_27852(class_2246.field_27160))) {
                this.звон(who, who.method_24515().method_10074(), 0.6f + who.method_59922().method_43057() * 1.2f);
            }
            if (who.trip() != this.trip || who.цельХода() == null) {
                this.дальше(who);
            }
            if (who.field_6012 - this.с > 160) {
                this.кончил = true;
            }
            return;
        }
        if (!who.постройки().тыУЖеоды(who) || who.field_6012 - this.с > 900 || !Постройки.кристалл(who.method_37908().method_8320(this.кристалл))) {
            this.кончил = true;
            return;
        }
        class_243 точка = class_243.method_24953((class_2382)this.кристалл);
        Gaze.at((class_1308)who, точка);
        class_243 глядит = who.eyes().точка();
        if (глядит == null || глядит.method_1025(точка) > 1.0E-4) {
            who.eyes().смотреть(точка, false);
        }
        if ((даль = точка.method_1022(who.method_19538())) > 2.5) {
            if (!this.дошёл && who.trip() == this.trip && who.цельХода() != null) {
                return;
            }
            this.дошёл = true;
            if (даль > 3.0) {
                this.недостать(who, даль);
                return;
            }
        }
        who.присесть(true);
        if (who.field_6012 >= this.тронетВ) {
            this.тронетВ = who.field_6012 + 25 + who.method_59922().method_43048(25);
            who.method_6104(class_1268.field_5808);
            this.звон(who, this.кристалл, 0.5f + who.method_59922().method_43057() * 1.5f);
            if (who.field_6012 - this.фразаВ >= 400 && !who.bubble().говорит()) {
                who.смотретьПокаГоворит(точка, this);
                if (Remark.сказать(who, Lines.ШАХТА_ЖЕОДА_ИГРАЕТ, this)) {
                    this.фразаВ = who.field_6012;
                }
            }
            this.трогал.put(this.кристалл, who.field_6012);
            if (++this.касаний >= 3) {
                this.перейти(who);
            }
        }
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        who.присесть(false);
        if (this.кристалл != null) {
            Gaze.отпустить(who, class_243.method_24953((class_2382)this.кристалл));
        }
        this.trip = -1;
        this.ты = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.ты == null;
    }

    private static enum Как {
        БЕГАЕТ,
        ИГРАЕТ;

    }
}

