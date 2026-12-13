/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Set;
import java.util.stream.Collectors;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.ПодЗемлёй;
import net.minecraft.class_1297;
import net.minecraft.class_1301;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;

public final class ПоказываетРуду
implements Task {
    static final int RANK = 11;
    static final int НА_ХОДУ = 30;
    static final int ТЫ_СТОИШЬ = 30;
    static final double ТЫ_ПОШЁЛ = 0.6;
    static final int ПЕРЕВОДИТ = 40;
    static final int ДОЛЬШЕ = 200;
    static final int ПОСЛЕ_ФРАЗЫ = 120;
    static final double ОТ_РУДЫ = 5.0;
    private ПодЗемлёй.Показ показ;
    private class_1657 ты;
    private int с;
    private int договорилВ = -1;
    private boolean кончил;
    private class_243 тыГде;
    private int тыСтоишьС;
    private class_2338 кРуде;
    private int trip = -1;
    private boolean наТебя;
    private int перевестиВ;

    @Override
    public String name() {
        return "показывает руду";
    }

    @Override
    public String doing() {
        return this.кРуде != null ? "подошёл к руде" : "глядит на руду";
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
        return who.подЗемлёй().ждёт() != null && ПодЗемлёй.свободен(who) && ПоказываетРуду.твой(who) != null && !who.bubble().говорит() && !who.тебяНеВидит(this) && who.подЗемлёй().показГоден(who, 5.0);
    }

    private static class_1657 твой(BoryaEntity who) {
        return who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
    }

    @Override
    public void begin(BoryaEntity who) {
        Set<String> нужно;
        this.показ = who.подЗемлёй().взятьСейчас(who);
        this.ты = ПоказываетРуду.твой(who);
        this.с = who.field_6012;
        this.кончил = this.показ == null || this.ты == null;
        this.кРуде = null;
        this.trip = -1;
        this.наТебя = false;
        this.перевестиВ = who.field_6012 + 40;
        this.договорилВ = -1;
        if (this.кончил) {
            return;
        }
        this.тыГде = this.ты.method_19538();
        this.тыСтоишьС = who.field_6012;
        who.stop();
        who.присесть(true);
        who.смотретьПокаГоворит(this.показ.точка(), this);
        who.bubble().неДальше(this, who.method_19538(), 5.0);
        Set<String> set = нужно = this.показ.нужно().contains("под") ? this.показ.нужно().stream().filter(м -> !"под".equals(м)).collect(Collectors.toUnmodifiableSet()) : this.показ.нужно();
        if (!Remark.сказать(who, this.показ.вид(), this, this.показ.нужно(), нужно, this.показ.слова(), this.показ.взгляд(), this.показ.голос())) {
            who.bubble().безМеста(this);
            this.кончил = true;
            return;
        }
        who.кирка().показал(who, this.показ.где(), ПодЗемлёй.руда(who.method_37908().method_8320(this.показ.где())));
        McFriend.LOGGER.info("Боря: под землёй — показываю руду {}, {}", this.показ.нужно(), (Object)this.показ.где().method_23854());
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean уРуды;
        boolean лава;
        boolean идёшь;
        if (this.кончил || this.показ == null || this.ты == null) {
            return;
        }
        int сейчас = who.field_6012;
        if (this.договорилВ < 0 && !who.bubble().моя(this)) {
            this.договорилВ = сейчас;
        }
        class_243 точка = this.показ.точка();
        boolean bl = идёшь = this.ты.method_19538().method_1022(this.тыГде) > 0.6;
        if (идёшь) {
            this.тыГде = this.ты.method_19538();
            this.тыСтоишьС = сейчас;
            if (this.кРуде != null || сейчас - this.с >= 30 && !who.bubble().моя(this)) {
                this.кончил = true;
                return;
            }
        }
        boolean bl2 = лава = Lines.ШАХТА_ЛАВА_У.equals((Object)this.показ.вид()) || Lines.ШАХТА_ЛАВА_ЗА.equals((Object)this.показ.вид());
        if (!(this.кРуде != null || идёшь || лава || сейчас - this.тыСтоишьС < 30 || who.bubble().говорит())) {
            this.кРуде = this.клеткаУРуды(who);
            if (this.кРуде == null) {
                this.кончил = true;
                return;
            }
            who.присесть(false);
            who.sendTo(this.кРуде);
            this.trip = who.trip();
        }
        boolean bl3 = уРуды = this.кРуде != null && who.method_19538().method_1022(class_243.method_24955((class_2382)this.кРуде)) <= 1.2;
        if (this.кРуде != null && !уРуды) {
            Gaze.at((class_1308)who, точка);
            return;
        }
        if (уРуды) {
            who.присесть(true);
            if (сейчас >= this.перевестиВ) {
                this.наТебя = !this.наТебя;
                this.перевестиВ = сейчас + 40;
            }
            Gaze.at((class_1308)who, this.наТебя ? this.ты.method_33571() : точка);
            return;
        }
        who.присесть(true);
        Gaze.at((class_1308)who, точка);
    }

    private class_2338 клеткаУРуды(BoryaEntity who) {
        class_2338 руда = this.показ.где();
        class_243 центр = class_243.method_24953((class_2382)руда);
        class_2338 лучшая = null;
        double лучшаяКРуде = Double.MAX_VALUE;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dy = -2; dy <= 1; ++dy) {
                for (int dz = -2; dz <= 2; ++dz) {
                    class_2338 к = руда.method_10069(dx, dy, dz);
                    if (к.equals((Object)руда) || !Terrain.standable((class_1922)who.method_37908(), к, who.method_17682())) continue;
                    double кРуде = class_243.method_24955((class_2382)к).method_1031(0.0, 0.5, 0.0).method_1022(центр);
                    if (лучшая != null && !(кРуде < лучшаяКРуде - 0.01) && (!(кРуде < лучшаяКРуде + 0.01) || !(к.method_10262((class_2382)who.method_24515()) < лучшая.method_10262((class_2382)who.method_24515())))) continue;
                    лучшая = к;
                    лучшаяКРуде = кРуде;
                }
            }
        }
        return лучшая;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.ты == null || !this.ты.method_5805() || (double)who.method_5739((class_1297)this.ты) > 16.0 || who.field_6012 - this.с > 200 && this.договорилВ >= 0 && who.field_6012 - this.договорилВ > 120;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        who.присесть(false);
        if (this.показ != null) {
            Gaze.отпустить(who, this.показ.точка());
        }
        this.показ = null;
        this.ты = null;
        this.кРуде = null;
        this.trip = -1;
    }
}

