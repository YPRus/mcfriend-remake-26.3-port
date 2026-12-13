/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.ВерстакПоказ;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.ЗапасБлоков;
import net.donila.friend.task.ЗапасДерева;
import net.donila.friend.task.ЗапасЖелеза;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Мастерит;
import net.donila.friend.task.Мастерская;
import net.donila.friend.task.Печка;
import net.donila.friend.task.Плавильня;
import net.donila.friend.task.УВхода;
import net.donila.friend.wood.Request;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2374;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2609;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3965;
import net.minecraft.class_8710;

public final class ДелаетВещи
implements Task,
Мастерит {
    static final int RANK = 1;
    static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
    static final int У_СУНДУКА = 10;
    static final int ДОЙТИ = 1200;
    static final int ЖДАТЬ_ОТВЕТ = 1200;
    static final double К_ТЕБЕ = 3.5;
    private Шаг решено;
    private Шаг шаг;
    private boolean кончил;
    private class_2338 сундук;
    private ДеревянныеВещи.Вещь вещь;
    private ДеревянныеВещи.Ступень ступень;
    private class_2338 верстак;
    private boolean временный;
    private final List<ДеревянныеВещи.Заказ> делать = new ArrayList<ДеревянныеВещи.Заказ>();
    private int камняНадо;
    private Мастерская мастерская;
    private final List<ЖелезныеВещи.Доспех> доспехи = new ArrayList<ЖелезныеВещи.Доспех>();
    private Плавильня плавильня;
    private class_2338 печка;
    private int железаНадо;
    private boolean ставитПечку;
    private boolean просилВернуть;
    private boolean сказалСломал;
    private Ставит ставит;
    private class_2338 куда;
    private boolean уТебя;
    private long ждётДо;
    private class_1657 ты;
    private int trip = -1;
    private class_2338 послан;
    private long идтиНеРаньше;
    private int неВышло;
    private long шагС;
    private boolean уСундука;
    private class_2338 открыт;
    private long паузаДо;
    private boolean переложил;
    private class_243 тыСтоял;
    static final double ТЫ_СДВИНУЛСЯ = 3.0;

    @Override
    public String name() {
        if (this.шаг == null) {
            return "делает себе вещи";
        }
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "берёт инструмент из сундука";
            case 1 -> "берёт дерево из сундука";
            case 2 -> "ставит верстак";
            case 3 -> {
                if (this.мастерская != null && this.мастерская.сейчас() != null) {
                    yield this.мастерская.сейчас().дело();
                }
                yield "делает себе вещи";
            }
            case 4 -> "кладёт дерево в сундук";
            case 5 -> "идёт за деревом";
            case 6 -> "просит дерево";
            case 7 -> "забирает свой верстак";
            case 8 -> "берёт булыжник из сундука";
            case 9 -> "просит булыжник";
            case 10 -> "делает себе вещи";
            case 11 -> "идёт за камнем";
            case 12 -> "берёт железо из сундука";
            case 13 -> "берёт топливо из сундука";
            case 14 -> "просит железо";
            case 15 -> "ставит печку";
            case 16 -> "плавит железо";
            case 17 -> "просит вернуть";
            case 18 -> "подбирает своё у печки";
            case 19 -> "забирает свою печку";
            case 20 -> "просит булыжник";
        };
    }

    @Override
    public class_1799 мастерит() {
        return this.шаг == Шаг.ДЕЛАЕТ && this.мастерская != null ? this.мастерская.мастерит() : class_1799.field_8037;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean делаетРядомСТобой(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof ДелаетВещи)) return false;
        ДелаетВещи д = (ДелаетВещи)task;
        if (д.тыСтоял == null) return false;
        return true;
    }

    static boolean тыУшёл(BoryaEntity who) {
        ДелаетВещи д;
        block3: {
            block2: {
                Task task = who.tasks().current();
                if (!(task instanceof ДелаетВещи)) break block2;
                д = (ДелаетВещи)task;
                if (д.тыСтоял != null) break block3;
            }
            return false;
        }
        class_1657 ты = ДеревянныеВещи.тыРядом(who);
        return ты == null || ты.method_19538().method_1022(д.тыСтоял) > 3.0;
    }

    @Override
    public String doing() {
        return (this.шаг == null ? "" : this.шаг.name().toLowerCase()) + (String)(this.делать.isEmpty() ? "" : " " + String.valueOf(this.делать)) + (String)(this.доспехи.isEmpty() ? "" : " " + String.valueOf(this.доспехи)) + (String)(this.ставит == null ? "" : ", верстак: " + this.ставит.name().toLowerCase());
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        class_3218 мир;
        block6: {
            block5: {
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block5;
                мир = (class_3218)class_19372;
                if (ДеревянныеВещи.добыча() && !who.ordered() && !who.method_6113() && !who.method_5799() && !who.вОбмороке() && (!who.злится() || who.злитсяЗаПечку()) && who.дрова() == null) break block6;
            }
            return false;
        }
        Task сейчас = who.tasks().current();
        if (!(сейчас == null || сейчас instanceof NothingToDo || сейчас instanceof HomeIdle || сейчас instanceof УВхода)) {
            return false;
        }
        if (who.field_6012 % 40 != 0) {
            return false;
        }
        this.решено = this.решить(who, мир);
        return this.решено != null;
    }

    private Шаг решить(BoryaEntity who, class_3218 мир) {
        МешокБори мешок;
        class_2338 сКамнем;
        class_2338 p2;
        Iterator<ДеревянныеВещи.Заказ> железный2;
        class_2338 уличный;
        ЗапасДерева з = who.запасДерева();
        HomeMemory.Дом дом = who.дом().дом();
        List<ДеревянныеВещи.Заказ> нужны = ДеревянныеВещи.нужны(who);
        this.делать.clear();
        this.сундук = null;
        this.вещь = null;
        this.ступень = null;
        this.верстак = null;
        this.камняНадо = 0;
        this.доспехи.clear();
        this.печка = null;
        this.железаНадо = 0;
        ЖелезныеВещи.Расклад жр = null;
        if (ЖелезныеВещи.делает()) {
            who.запасЖелеза().пересчитать();
            жр = who.запасЖелеза().расклад(who, мир);
            Шаг срочно = this.железоСрочно(who, мир);
            if (срочно != null) {
                return срочно;
            }
        }
        if ((уличный = з.уличныйВерстак()) != null) {
            if (!мир.method_8477(уличный) || !мир.method_8320(уличный).method_27852(class_2246.field_9980)) {
                з.уличныйВерстак(null);
            } else if ((дом == null || ДелаетВещи.верстакДома(who, мир, дом, уличный)) && уличный.method_10262((class_2382)who.method_24515()) <= 1024.0) {
                this.верстак = уличный;
                return Шаг.УЛИЧНЫЙ;
            }
        }
        if (дом == null && ДеревянныеВещи.тыРядом(who) == null) {
            return null;
        }
        ДеревянныеВещи.Дерево вМешке = ДеревянныеВещи.вМешке(who);
        if (нужны.isEmpty()) {
            Шаг железный2;
            Шаг шаг = железный2 = жр == null ? null : this.железо(who, мир, жр, дом);
            if (железный2 != null) {
                return железный2;
            }
            if (жр != null && !жр.доспехиСейчас.isEmpty()) {
                this.доспехи.addAll(жр.доспехиСейчас);
                return this.дерево(who, мир, з, дом, вМешке);
            }
            if (!ДеревянныеВещи.наборПолон(who)) {
                return вМешке.вДосках() >= ДеревянныеВещи.досокНаНабор(who) ? Шаг.НАБОР : this.дерево(who, мир, з, дом, вМешке);
            }
            if (дом != null && who.запасБлоков().уСвоегоДома(who) && ДелаетВещи.лишнееДерево(who) > 0) {
                this.сундук = ДеревянныеВещи.сундукКуда(who, мир, ДеревянныеВещи::дерево);
                return this.сундук != null ? Шаг.ЛИШНЕЕ : null;
            }
            return жр == null ? null : this.железоПотом(who, мир, жр, дом);
        }
        if (дом != null) {
            железный2 = нужны.iterator();
            while (железный2.hasNext()) {
                ДеревянныеВещи.Заказ з1 = железный2.next();
                ДеревянныеВещи.Вещь в = з1.вещь();
                List<class_1799> мои = ДеревянныеВещи.мои(who, в);
                for (class_2338 p2 : ДеревянныеВещи.сундукиДома(who, мир)) {
                    class_1263 ящик = Box.at((class_1937)мир, p2);
                    if (ящик == null || ДеревянныеВещи.готоваяВ(ящик, в, мои, з1.ступень()).method_7960()) continue;
                    this.сундук = p2;
                    this.вещь = в;
                    this.ступень = з1.ступень();
                    return Шаг.ГОТОВОЕ;
                }
            }
        }
        Object object = железный2 = жр == null ? null : this.железо(who, мир, жр, дом);
        if (железный2 != null) {
            return железный2;
        }
        int камняУНего = ДеревянныеВещи.камняУНего(who);
        int камняНаВсе = ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(нужны));
        if (дом != null && камняНаВсе > камняУНего && (сКамнем = ДеревянныеВещи.сундукС(who, мир, ДеревянныеВещи::камень)) != null && (p2 = who.bag()) instanceof МешокБори && (мешок = (МешокБори)p2).method_27070(new class_1799((class_1935)class_1802.field_20412))) {
            this.сундук = сКамнем;
            this.камняНадо = камняНаВсе - камняУНего;
            return Шаг.КАМЕНЬ;
        }
        List<ДеревянныеВещи.Заказ> ждутЕщё = ДеревянныеВещи.ждутКамня(нужны, камняУНего);
        if (!ждутЕщё.isEmpty() && дом != null && з.лесенка() != null && who.method_24515().method_10262((class_2382)з.лесенка()) < 256.0 && Кирка.ступеньКирки() >= 1 && who.естьКирка() && ЗапасБлоков.днём(мир) && !Sleep.тыЛёг(мир, who) && who.meters().value("энергия") >= 5.0) {
            this.камняНадо = ДеревянныеВещи.камняНа(ждутЕщё);
            return Шаг.КОПАТЬ_КАМЕНЬ;
        }
        this.делать.addAll(ДеревянныеВещи.сделаетИз(who, мир, нужны, камняУНего));
        if (жр != null) {
            this.доспехи.addAll(жр.доспехиСейчас);
        }
        if (!this.пусто()) {
            return this.дерево(who, мир, з, дом, вМешке);
        }
        List<ДеревянныеВещи.Заказ> ждут = ДеревянныеВещи.ждутКамня(нужны, камняУНего);
        if (!ждут.isEmpty()) {
            boolean сам = ДеревянныеВещи.добудетСам(who, мир, ДеревянныеВещи.Ступень.КАМЕНЬ);
            if (!сам && !з.камняПросил() && ДеревянныеВещи.тыРядом(who) != null) {
                return Шаг.КАМЕНЬ_ДАЙ;
            }
            if (дом != null && сам && who.естьКирка() && ЗапасБлоков.днём(мир) && !Wood.дождь(мир, who) && !Sleep.тыЛёг(мир, who) && who.meters().value("энергия") >= 5.0) {
                this.камняНадо = ДеревянныеВещи.камняНа(ждут);
                return Шаг.КОПАТЬ_КАМЕНЬ;
            }
            if (!ДеревянныеВещи.наборПолон(who)) {
                return вМешке.вДосках() >= ДеревянныеВещи.досокНаНабор(who) ? Шаг.НАБОР : this.дерево(who, мир, з, дом, вМешке);
            }
            return жр == null ? null : this.железоПотом(who, мир, жр, дом);
        }
        return жр == null ? null : this.железоПотом(who, мир, жр, дом);
    }

    private Шаг дерево(BoryaEntity who, class_3218 мир, ЗапасДерева з, HomeMemory.Дом дом, ДеревянныеВещи.Дерево вМешке) {
        class_2338 рядом = ДелаетВещи.верстакДома(who, мир, дом);
        boolean верстакЕсть = рядом != null || ДеревянныеВещи.верстакВМешке(who);
        ДеревянныеВещи.Дерево всего = дом == null ? вМешке : вМешке.плюс(ДеревянныеВещи.вСундуках(who, мир));
        int набор = this.пусто() ? ДеревянныеВещи.досокНаНабор(who) : 0;
        int надо = ДеревянныеВещи.досокНа(this.делать, !верстакЕсть && !this.пусто(), всего.палок()) + набор + this.досокСверх();
        if (всего.вДосках() >= надо) {
            if (вМешке.вДосках() < ДеревянныеВещи.досокНа(this.делать, !верстакЕсть && !this.пусто(), вМешке.палок()) + набор + this.досокСверх()) {
                this.сундук = ДеревянныеВещи.сундукС(who, мир, ДеревянныеВещи::дерево);
                return this.сундук != null ? Шаг.ДЕРЕВО : null;
            }
            if (this.пусто()) {
                return Шаг.НАБОР;
            }
            if (рядом != null) {
                this.верстак = рядом;
                return Шаг.ДЕЛАЕТ;
            }
            return Шаг.ВЕРСТАК;
        }
        if (з.деревьевНет(мир)) {
            return !з.просилДерево() && ДеревянныеВещи.тыРядом(who) != null ? Шаг.ПРОСИТ : null;
        }
        if (!ЗапасБлоков.днём(мир) || Wood.дождь(мир, who) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 5.0) {
            return null;
        }
        if (дом == null && ДеревянныеВещи.тыРядом(who) == null) {
            return null;
        }
        return Шаг.ПОХОД;
    }

    private static class_2338 верстакДома(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом) {
        return ДеревянныеВещи.верстакРядом(мир, дом == null ? who.method_24515() : class_2338.method_49637((double)дом.x(), (double)дом.низ(), (double)дом.z()));
    }

    private static int лишнееДерево(BoryaEntity who) {
        ДеревянныеВещи.Дерево д = ДеревянныеВещи.вМешке(who);
        int держит = ДеревянныеВещи.наборСДосками() ? Math.min(д.досок(), 3) : 0;
        return Math.max(0, д.вДосках() - держит);
    }

    private static boolean верстакДома(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом, class_2338 кроме) {
        class_2338 центр = class_2338.method_49637((double)дом.x(), (double)дом.низ(), (double)дом.z());
        class_2338 в = ДеревянныеВещи.верстакРядом(мир, центр);
        return в != null && !в.equals((Object)кроме) && BoryaBed.вДоме(дом, в);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.шаг = this.решено;
        this.решено = null;
        this.кончил = false;
        this.мастерская = null;
        this.временный = false;
        this.ставит = this.шаг == Шаг.ВЕРСТАК || this.шаг == Шаг.ПЕЧКА ? Ставит.СДЕЛАТЬ : null;
        who.запасЖелеза().ставитПечку = this.ставитПечку = this.шаг == Шаг.ПЕЧКА;
        this.плавильня = this.шаг == Шаг.ПЛАВИТ && this.печка != null ? new Плавильня(this.печка) : null;
        this.просилВернуть = false;
        this.сказалСломал = false;
        this.куда = null;
        this.уТебя = false;
        this.ты = null;
        this.trip = -1;
        this.послан = null;
        this.неВышло = 0;
        this.шагС = who.method_37908().method_8510();
        this.уСундука = false;
        this.открыт = null;
        this.переложил = false;
        this.паузаДо = 0L;
        class_1657 тыТут = who.дом().дом() == null ? ДеревянныеВещи.тыРядом(who) : null;
        this.тыСтоял = тыТут == null ? null : тыТут.method_19538();
        McFriend.LOGGER.info("Боря: добыча — {} {}{}{}", new Object[]{this.шаг, this.делать, this.доспехи.isEmpty() ? "" : " " + String.valueOf(this.доспехи), this.шаг == Шаг.КАМЕНЬ ? " (камня взять " + this.камняНадо + ")" : ""});
        if (this.шаг == Шаг.ДЕЛАЕТ && this.верстак != null) {
            this.мастерская = new Мастерская(this.верстак, this.очередь());
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        class_3218 мир;
        class_1937 class_19372;
        class_1937 class_19373;
        if (this.мастерская != null) {
            this.мастерская.бросить(who);
        }
        if (this.плавильня != null) {
            this.плавильня.бросить(who);
            this.плавильня = null;
        }
        who.запасЖелеза().ставитПечку = false;
        if (this.открыт != null && (class_19373 = who.method_37908()) instanceof class_3218) {
            class_3218 мир2 = (class_3218)class_19373;
            Box.close((class_1937)мир2, this.открыт);
            this.открыт = null;
        }
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
        who.вплавь(false);
        ЗапасДерева з = who.запасДерева();
        if (з.ждётОтвета() || this.ставит == Ставит.ЖДЁТ_ПОКАЗ) {
            з.вопрос = "";
            з.ответ = "";
            з.показКончен();
            if (this.ставит == Ставит.ЖДЁТ_ПОКАЗ) {
                this.показ(this.ты, false);
            }
        }
        if (this.временный && this.верстак != null && (class_19372 = who.method_37908()) instanceof class_3218 && (мир = (class_3218)class_19372).method_8320(this.верстак).method_27852(class_2246.field_9980)) {
            if (this.верстак.method_19770((class_2374)who.method_19538()) <= 25.0) {
                ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
            } else {
                з.уличныйВерстак(this.верстак);
            }
        }
        this.временный = false;
        this.мастерская = null;
        this.шаг = null;
        this.тыСтоял = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        class_3218 мир;
        block22: {
            block21: {
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block21;
                мир = (class_3218)class_19372;
                if (this.шаг != null) break block22;
            }
            this.кончил = true;
            return;
        }
        long сейчас = мир.method_8510();
        if (who.отвечает()) {
            return;
        }
        switch (this.шаг.ordinal()) {
            case 0: 
            case 1: 
            case 4: 
            case 8: 
            case 12: 
            case 13: {
                this.уСундука(who, мир, сейчас);
                break;
            }
            case 2: 
            case 15: {
                this.верстак(who, мир, сейчас);
                break;
            }
            case 16: {
                this.плавит(who, мир);
                break;
            }
            case 14: {
                this.попросить(who, мир, сейчас, Lines.ЖЕЛЕЗО_ДАЙ, who.запасЖелеза()::попросил, "железо");
                break;
            }
            case 20: {
                this.попросить(who, мир, сейчас, Lines.ПЕЧКА_КАМЕНЬ_ДАЙ, who.запасЖелеза()::попросилКамень, "булыжник на печку");
                break;
            }
            case 17: {
                this.верни(who, мир, сейчас);
                break;
            }
            case 18: {
                this.подобрать(who, мир, сейчас);
                break;
            }
            case 19: {
                this.уличнаяПечка(who, мир, сейчас);
                break;
            }
            case 3: {
                this.делает(who, мир);
                break;
            }
            case 5: {
                this.поход(who, мир);
                break;
            }
            case 6: {
                this.просит(who, мир, сейчас);
                break;
            }
            case 7: {
                this.уличный(who, мир, сейчас);
                break;
            }
            case 9: {
                this.проситКамень(who, мир, сейчас);
                break;
            }
            case 11: {
                who.запасДерева().копатьКамня(this.камняНадо);
                McFriend.LOGGER.info("Боря: добыча — камня не хватает на {}: иду копать себе {} камня", ДеревянныеВещи.ждутКамня(ДеревянныеВещи.нужны(who), ДеревянныеВещи.камняУНего(who)), (Object)this.камняНадо);
                this.кончил = true;
                break;
            }
            case 10: {
                boolean полон = ДеревянныеВещи.собратьНабор(who, мир);
                McFriend.LOGGER.info("Боря: добыча — набор с собой {}: верстак {}, палок {}, досок {}", new Object[]{полон ? "собран" : "собран не весь", ДеревянныеВещи.верстакВМешке(who), Box.count(who.bag(), ДеревянныеВещи::палка), Box.count(who.bag(), ДеревянныеВещи::доска)});
                this.кончил = true;
            }
        }
    }

    private void уСундука(BoryaEntity who, class_3218 мир, long сейчас) {
        if (this.сундук == null || !(мир.method_8320(this.сундук).method_26204() instanceof class_2281)) {
            this.кончил = true;
            return;
        }
        if (!this.уСундука) {
            if (!this.подойти(who, мир, this.сундук, 1.8)) {
                if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
                    McFriend.LOGGER.info("Боря: добыча — до сундука {} не дошёл", (Object)this.сундук.method_23854());
                    this.кончил = true;
                }
                return;
            }
            who.stop();
            this.trip = -1;
            Box.open((class_1937)мир, this.сундук);
            this.открыт = this.сундук;
            Gaze.глазами(who, class_243.method_24953((class_2382)this.сундук));
            this.уСундука = true;
            this.паузаДо = сейчас + 10L;
            return;
        }
        Gaze.глазами(who, class_243.method_24953((class_2382)this.сундук));
        if (сейчас < this.паузаДо) {
            return;
        }
        if (!this.переложил) {
            class_1263 ящик = Box.at((class_1937)мир, this.сундук);
            if (ящик != null) {
                switch (this.шаг.ordinal()) {
                    case 0: {
                        this.взятьГотовое(who, ящик);
                        break;
                    }
                    case 1: {
                        this.взятьДерево(who, ящик);
                        break;
                    }
                    case 4: {
                        this.положитьДерево(who, ящик);
                        break;
                    }
                    case 8: {
                        this.взятьКамень(who, ящик);
                        break;
                    }
                    case 12: {
                        this.взятьЖелезо(who, ящик);
                        break;
                    }
                    case 13: {
                        this.взятьТопливо(who, ящик);
                        break;
                    }
                }
                ящик.method_5431();
            }
            who.method_6104(class_1268.field_5808);
            this.переложил = true;
            this.паузаДо = сейчас + 10L;
            return;
        }
        Box.close((class_1937)мир, this.сундук);
        this.открыт = null;
        this.кончил = true;
    }

    private void взятьГотовое(BoryaEntity who, class_1263 ящик) {
        class_1799 готовая = ДеревянныеВещи.готоваяВ(ящик, this.вещь, ДеревянныеВещи.мои(who, this.вещь), this.ступень);
        if (готовая.method_7960()) {
            return;
        }
        class_1799 взял = готовая.method_7971(1);
        class_1799 остаток = who.stow(взял);
        if (!остаток.method_7960()) {
            готовая.method_7933(остаток.method_7947());
            return;
        }
        McFriend.LOGGER.info("Боря: добыча — взял из сундука {}", (Object)взял.method_7909());
    }

    private void взятьДерево(BoryaEntity who, class_1263 ящик) {
        boolean верстакЕсть = ДелаетВещи.верстакДома(who, (class_3218)who.method_37908(), who.дом().дом()) != null || ДеревянныеВещи.верстакВМешке(who);
        int взял = 0;
        while (ДеревянныеВещи.вМешке(who).вДосках() < ДеревянныеВещи.досокНа(this.делать, !верстакЕсть && !this.пусто(), ДеревянныеВещи.вМешке(who).палок()) + (this.пусто() ? ДеревянныеВещи.досокНаНабор(who) : 0) + this.досокСверх()) {
            int было = взял;
            for (int i = 0; i < ящик.method_5439(); ++i) {
                class_1799 s = ящик.method_5438(i);
                if (!ДеревянныеВещи.дерево(s)) continue;
                class_1799 одно = s.method_7971(1);
                class_1799 остаток = who.stow(одно);
                if (!остаток.method_7960()) {
                    s.method_7933(остаток.method_7947());
                    continue;
                }
                ++взял;
                break;
            }
            if (взял != было) continue;
            break;
        }
        McFriend.LOGGER.info("Боря: добыча — взял из сундука дерева {} шт., в мешке {}", (Object)взял, (Object)ДеревянныеВещи.вМешке(who));
    }

    private void положитьДерево(BoryaEntity who, class_1263 ящик) {
        int палокОставить = ДеревянныеВещи.наборНужен() ? 2 : 0;
        int досокОставить = ДеревянныеВещи.наборСДосками() ? 3 : 0;
        int сколько = Box.move(who.bag(), ящик, ДеревянныеВещи::бревно, Integer.MAX_VALUE);
        сколько += Box.move(who.bag(), ящик, ДеревянныеВещи::доска, Math.max(0, Box.count(who.bag(), ДеревянныеВещи::доска) - досокОставить));
        McFriend.LOGGER.info("Боря: добыча — положил в сундук дерева {} шт.", (Object)(сколько += Box.move(who.bag(), ящик, ДеревянныеВещи::палка, Math.max(0, Box.count(who.bag(), ДеревянныеВещи::палка) - палокОставить))));
    }

    private void взятьКамень(BoryaEntity who, class_1263 ящик) {
        int взял = 0;
        for (int i = 0; i < ящик.method_5439() && взял < this.камняНадо; ++i) {
            class_1799 s = ящик.method_5438(i);
            if (!ДеревянныеВещи.камень(s)) continue;
            int n = Math.min(s.method_7947(), this.камняНадо - взял);
            class_1799 остаток = who.stow(s.method_7971(n));
            взял += n - остаток.method_7947();
            if (остаток.method_7960()) continue;
            s.method_7933(остаток.method_7947());
            break;
        }
        McFriend.LOGGER.info("Боря: добыча — взял из сундука камня {} (нужно было {}), у меня {}", new Object[]{взял, this.камняНадо, ДеревянныеВещи.камняУНего(who)});
    }

    private void верстак(BoryaEntity who, class_3218 мир, long сейчас) {
        ЗапасДерева з = who.запасДерева();
        HomeMemory.Дом дом = who.дом().дом();
        switch (this.ставит.ordinal()) {
            case 0: {
                if (this.ставитПечку ? !Печка.вМешке(who) && !Печка.сделать(who, мир) : !ДеревянныеВещи.верстакВМешке(who) && !ДеревянныеВещи.сделатьВерстак(who, мир)) {
                    McFriend.LOGGER.info("Боря: добыча — {}", (Object)(this.ставитПечку ? "на печку не хватило булыжника" : "на верстак не хватило досок"));
                    this.кончил = true;
                    return;
                }
                this.ставит = Ставит.РЕШИТЬ;
                break;
            }
            case 1: {
                if (дом == null) {
                    this.куда = ДеревянныеВещи.гдеПоставить(мир, who, who.method_24515());
                    this.временный = true;
                    this.ставит = Ставит.ПОСТАВИТЬ;
                } else {
                    this.ты = ДеревянныеВещи.тыРядом(who);
                    if (this.ты != null) {
                        this.ставит = Ставит.К_ТЕБЕ;
                        this.шагС = сейчас;
                    } else {
                        this.куда = this.наУлице(who, мир, дом);
                        this.ставит = Ставит.ИДТИ;
                        this.шагС = сейчас;
                    }
                }
                if (this.ставит == Ставит.К_ТЕБЕ || this.куда != null) break;
                McFriend.LOGGER.info("Боря: добыча — некуда поставить верстак");
                this.кончил = true;
                break;
            }
            case 2: {
                if (this.ты == null || !this.ты.method_5805() || (double)this.ты.method_5739((class_1297)who) > 32.0) {
                    this.ставит = Ставит.РЕШИТЬ;
                    this.ты = null;
                    this.куда = this.наУлице(who, мир, дом);
                    Ставит ставит = this.ставит = this.куда != null ? Ставит.ИДТИ : Ставит.РЕШИТЬ;
                    if (this.куда == null) {
                        this.кончил = true;
                    }
                    return;
                }
                if (!this.подойти(who, мир, this.ты.method_24515(), 3.5)) {
                    if (сейчас - this.шагС > 1200L) {
                        this.кончил = true;
                    }
                    return;
                }
                who.stop();
                this.trip = -1;
                з.вопрос = "верстак";
                з.ответ = "";
                this.ждётДо = сейчас + 1200L;
                Remark.сказать(who, this.ставитПечку ? Lines.ПЕЧКА_ГДЕ : Lines.ВЕРСТАК_ГДЕ, this);
                McFriend.LOGGER.info("Боря: добыча — спрашиваю, где поставить {}", (Object)(this.ставитПечку ? "печку" : "верстак"));
                this.ставит = Ставит.ЖДЁТ_ОТВЕТ;
                break;
            }
            case 3: {
                if (this.ты != null) {
                    Gaze.глазами(who, this.ты.method_33571());
                }
                if ("покажу".equals(з.ответ) && this.ты != null) {
                    з.вопрос = "";
                    з.ответ = "";
                    з.ждатьПоказа(this.ты.method_5667());
                    this.показ(this.ты, true);
                    this.ждётДо = сейчас + 1200L;
                    who.ответить(this.ставитПечку ? Lines.ПЕЧКА_ПОКАЖУ : Lines.ВЕРСТАК_ПОКАЖУ, this.ты);
                    this.ты.method_7353((class_2561)class_2561.method_43471((String)(this.ставитПечку ? "mcfriend.furnace.show" : "mcfriend.table.show")), true);
                    this.ставит = Ставит.ЖДЁТ_ПОКАЗ;
                    McFriend.LOGGER.info("Боря: добыча — «Сейчас покажу»: жду твой щелчок по блоку");
                    return;
                }
                boolean где = "где хочешь".equals(з.ответ);
                if (!где && сейчас <= this.ждётДо) break;
                з.вопрос = "";
                з.ответ = "";
                if (где && this.ты != null) {
                    who.ответить(this.ставитПечку ? Lines.ПЕЧКА_ГДЕ_ХОЧЕШЬ : Lines.ВЕРСТАК_ГДЕ_ХОЧЕШЬ, this.ты);
                }
                this.куда = this.уСебя(who, мир, дом);
                this.уТебя = this.ты != null;
                this.ставит = this.куда != null ? Ставит.ИДТИ : Ставит.РЕШИТЬ;
                this.шагС = сейчас;
                McFriend.LOGGER.info("Боря: добыча — {}: ставлю у себя {}", (Object)(где ? "«Ставь где хочешь»" : "ответа нет"), (Object)this.куда);
                if (this.куда != null) break;
                this.кончил = true;
                break;
            }
            case 4: {
                class_2338 показано = з.показано();
                if (this.ты != null) {
                    Gaze.глазами(who, this.ты.method_33571());
                }
                if (показано != null) {
                    з.показКончен();
                    this.показ(this.ты, false);
                    this.куда = показано;
                    this.уТебя = true;
                    this.ставит = Ставит.ИДТИ;
                    this.шагС = сейчас;
                    McFriend.LOGGER.info("Боря: добыча — ты показал место верстаку {}", (Object)показано.method_23854());
                    break;
                }
                if (сейчас <= this.ждётДо) break;
                з.показКончен();
                this.показ(this.ты, false);
                this.куда = this.уСебя(who, мир, дом);
                this.уТебя = this.ты != null;
                this.ставит = this.куда != null ? Ставит.ИДТИ : Ставит.РЕШИТЬ;
                this.шагС = сейчас;
                if (this.куда != null) break;
                this.кончил = true;
                break;
            }
            case 5: {
                if (this.подойти(who, мир, this.куда, 2.5)) {
                    who.stop();
                    this.trip = -1;
                    this.ставит = Ставит.ПОСТАВИТЬ;
                    break;
                }
                if (сейчас - this.шагС <= 1200L && this.неВышло < 3) break;
                McFriend.LOGGER.info("Боря: добыча — до места верстака {} не дошёл", (Object)this.куда.method_23854());
                this.кончил = true;
                break;
            }
            case 6: {
                if (this.куда == null || !ДеревянныеВещи.можноПоставить(мир, who, this.куда)) {
                    this.куда = ДеревянныеВещи.гдеПоставить(мир, who, this.куда != null ? this.куда : who.method_24515());
                }
                Gaze.глазами(who, this.куда == null ? who.method_33571() : class_243.method_24953((class_2382)this.куда));
                if (this.ставитПечку) {
                    if (this.куда == null || !Печка.поставить(who, мир, this.куда)) {
                        McFriend.LOGGER.info("Боря: добыча — печку поставить не вышло");
                        this.кончил = true;
                        return;
                    }
                    who.запасЖелеза().печка(this.куда, дом != null && !BoryaBed.вДоме(дом, this.куда));
                    McFriend.LOGGER.info("Боря: добыча — поставил печку {}{}", (Object)this.куда.method_23854(), (Object)(who.запасЖелеза().уличная() ? " на улице" : ""));
                    if (this.уТебя && this.ты != null && (double)this.ты.method_5739((class_1297)who) <= 16.0) {
                        who.ответить(Lines.ПЕЧКА_ПОСТАВИЛ, this.ты);
                    }
                    this.кончил = true;
                    return;
                }
                if (this.куда == null || !ДеревянныеВещи.поставитьВерстак(who, мир, this.куда)) {
                    McFriend.LOGGER.info("Боря: добыча — верстак поставить не вышло");
                    this.кончил = true;
                    return;
                }
                this.верстак = this.куда;
                McFriend.LOGGER.info("Боря: добыча — поставил верстак {}{}", (Object)this.куда.method_23854(), (Object)(this.временный ? " на время" : ""));
                if (дом != null && !BoryaBed.вДоме(дом, this.куда)) {
                    з.уличныйВерстак(this.куда);
                }
                if (!this.временный && this.уТебя && this.ты != null && (double)this.ты.method_5739((class_1297)who) <= 16.0) {
                    who.ответить(Lines.ВЕРСТАК_ПОСТАВИЛ, this.ты);
                }
                this.шаг = Шаг.ДЕЛАЕТ;
                this.мастерская = new Мастерская(this.верстак, this.очередь());
            }
        }
    }

    private void показ(class_1657 ты, boolean on) {
        class_3222 игрок;
        if (ты instanceof class_3222 && ServerPlayNetworking.canSend((class_3222)(игрок = (class_3222)ты), ВерстакПоказ.TYPE)) {
            ServerPlayNetworking.send((class_3222)игрок, (class_8710)new ВерстакПоказ(on, this.ставитПечку));
        }
    }

    private class_2338 уСебя(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом) {
        class_2338 у;
        class_2338 кровать = who.кровать().где();
        if (кровать != null && (у = ДеревянныеВещи.гдеПоставить(мир, who, кровать)) != null && (дом == null || BoryaBed.вДоме(дом, у))) {
            return у;
        }
        return ДеревянныеВещи.гдеПоставить(мир, who, who.method_24515());
    }

    private class_2338 наУлице(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом) {
        if (дом == null) {
            return ДеревянныеВещи.гдеПоставить(мир, who, who.method_24515());
        }
        class_2338 лучшее = null;
        double лучше = Double.MAX_VALUE;
        int cx = (int)Math.floor(дом.x());
        int cz = (int)Math.floor(дом.z());
        for (int dx = -16; dx <= 16; ++dx) {
            for (int dz = -16; dz <= 16; ++dz) {
                double отКрая = ЗапасБлоков.отКраяДома(дом, (double)(cx + dx) + 0.5, (double)(cz + dz) + 0.5);
                if (отКрая < 2.0 || отКрая > 6.0) continue;
                for (int y = дом.низ() - 2; y <= дом.низ() + 2; ++y) {
                    class_2338 p = new class_2338(cx + dx, y, cz + dz);
                    double д = p.method_19770((class_2374)who.method_19538());
                    if (!(д < лучше) || BoryaBed.вДоме(дом, p) || !ДеревянныеВещи.можноПоставить(мир, who, p) || !мир.method_8311(p)) continue;
                    лучше = д;
                    лучшее = p.method_10062();
                }
            }
        }
        return лучшее;
    }

    public static class_1269 щелчок(class_1657 игрок, class_1937 level, class_1268 рука, class_3965 куда) {
        class_3218 мир;
        block6: {
            block5: {
                if (level.method_8608() || !(level instanceof class_3218)) break block5;
                мир = (class_3218)level;
                if (рука == class_1268.field_5808) break block6;
            }
            return class_1269.field_5811;
        }
        for (BoryaEntity б : мир.method_18467(BoryaEntity.class, игрок.method_5829().method_1014(64.0))) {
            class_2338 клетка;
            if (!б.запасДерева().ждётПоказа(игрок.method_5667())) continue;
            class_2338 class_23382 = клетка = мир.method_8320(куда.method_17777()).method_45474() ? куда.method_17777() : куда.method_17777().method_10093(куда.method_17780());
            if (!ДеревянныеВещи.можноПоставить(мир, б, клетка)) {
                игрок.method_7353((class_2561)class_2561.method_43471((String)(б.запасЖелеза().ставитПечку ? "mcfriend.furnace.cant" : "mcfriend.table.cant")), true);
                return class_1269.field_5812;
            }
            б.запасДерева().показал(клетка);
            игрок.method_7353((class_2561)class_2561.method_43471((String)(б.запасЖелеза().ставитПечку ? "mcfriend.furnace.shown" : "mcfriend.table.shown")), true);
            return class_1269.field_5812;
        }
        return class_1269.field_5811;
    }

    private boolean пусто() {
        return this.делать.isEmpty() && this.доспехи.isEmpty();
    }

    private int досокСверх() {
        return this.доспехи.stream().mapToInt(ЖелезныеВещи.Доспех::досокСверх).sum();
    }

    private List<ДеревянныеВещи.Изделие> очередь() {
        ArrayList<ДеревянныеВещи.Изделие> всё = new ArrayList<ДеревянныеВещи.Изделие>();
        for (ДеревянныеВещи.Заказ з : this.делать) {
            if (з.вещь() == ДеревянныеВещи.Вещь.ЛОПАТА || з.вещь() == ДеревянныеВещи.Вещь.МОТЫГА) continue;
            всё.add(з);
        }
        всё.addAll(this.доспехи);
        for (ДеревянныеВещи.Заказ з : this.делать) {
            if (з.вещь() != ДеревянныеВещи.Вещь.ЛОПАТА && з.вещь() != ДеревянныеВещи.Вещь.МОТЫГА) continue;
            всё.add(з);
        }
        return всё;
    }

    private Шаг железоСрочно(BoryaEntity who, class_3218 мир) {
        class_1657 кто;
        ЗапасЖелеза ж = who.запасЖелеза();
        if (ж.долг() > 0 && (кто = ж.должник(мир)) != null && кто.method_5805() && (double)кто.method_5739((class_1297)who) <= 16.0 && who.method_6057((class_1297)кто)) {
            return Шаг.ВЕРНИ;
        }
        class_2338 сломана = ж.сломана();
        return сломана != null && мир.method_8477(сломана) && сломана.method_10262((class_2382)who.method_24515()) <= 2304.0 ? Шаг.ПОДОБРАТЬ : null;
    }

    private static boolean топливо(class_1799 s) {
        return ЖелезныеВещи.уголь(s) || ДеревянныеВещи.бревно(s) || ДеревянныеВещи.доска(s);
    }

    private static boolean подДождём(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом, class_2338 печка) {
        return Wood.дождь(мир, who) && !BoryaBed.вДоме(дом, печка) && мир.method_8311(печка.method_10084());
    }

    static int плавить(ЖелезныеВещи.Расклад р) {
        return Math.min(Math.max(0, р.наЦель - р.слитков - р.вПечке), р.сырья);
    }

    private Шаг железо(BoryaEntity who, class_3218 мир, ЖелезныеВещи.Расклад р, HomeMemory.Дом дом) {
        class_2338 с;
        if (дом == null) {
            return null;
        }
        int приНём = р.слитков + р.сырья + р.вПечке;
        if (р.вСундуках > 0 && приНём < р.наЦель && (с = ДеревянныеВещи.сундукС(who, мир, ЖелезныеВещи::железо)) != null) {
            this.сундук = с;
            this.железаНадо = р.наЦель - приНём;
            return Шаг.ЖЕЛЕЗО;
        }
        int плавить = ДелаетВещи.плавить(р);
        if (плавить <= 0) {
            return null;
        }
        class_2338 печка = Печка.выбрать(who, мир, class_2338.method_49637((double)дом.x(), (double)дом.низ(), (double)дом.z()));
        if (печка == null) {
            return this.печкуСтавить(who, мир);
        }
        if (ДелаетВещи.подДождём(who, мир, дом, печка)) {
            return null;
        }
        class_2609 печь = Печка.тут(мир, печка);
        if (печь != null && Печка.огня(мир, печь) < (Печка.руды(печь) + плавить) * 200 && !Печка.естьЧемТопить(who)) {
            class_2338 с2 = ДеревянныеВещи.сундукС(who, мир, ДелаетВещи::топливо);
            if (с2 == null) {
                return null;
            }
            this.сундук = с2;
            this.железаНадо = плавить;
            return Шаг.ТОПЛИВО;
        }
        this.печка = печка;
        return Шаг.ПЛАВИТ;
    }

    private Шаг печкуСтавить(BoryaEntity who, class_3218 мир) {
        if (Печка.вМешке(who) || ДеревянныеВещи.камняУНего(who) >= 8) {
            return Шаг.ПЕЧКА;
        }
        class_2338 сКамнем = ДеревянныеВещи.сундукС(who, мир, ДеревянныеВещи::камень);
        if (сКамнем != null) {
            this.сундук = сКамнем;
            this.камняНадо = 8 - ДеревянныеВещи.камняУНего(who);
            return Шаг.КАМЕНЬ;
        }
        class_1657 ты = ДеревянныеВещи.тыРядом(who);
        return !who.запасЖелеза().просилКамень() && ты != null && who.method_6057((class_1297)ты) ? Шаг.ПЕЧКА_КАМЕНЬ : null;
    }

    private Шаг железоПотом(BoryaEntity who, class_3218 мир, ЖелезныеВещи.Расклад р, HomeMemory.Дом дом) {
        class_1657 ты;
        class_2338 другая;
        class_2338 своя;
        class_2609 печь;
        ЗапасЖелеза ж = who.запасЖелеза();
        if (ж.плавит() != null && дом != null && мир.method_8477(ж.плавит()) && (печь = Печка.тут(мир, ж.плавит())) != null && !ДелаетВещи.подДождём(who, мир, дом, ж.плавит())) {
            boolean готовое;
            boolean bl = готовое = Math.min(Печка.слитков(печь), ж.моёВПечке()) > 0;
            if (готовое || Печка.огня(мир, печь) > 0 || Печка.естьЧемТопить(who) || ж.топливаЗабрали() > 0) {
                this.печка = ж.плавит();
                return Шаг.ПЛАВИТ;
            }
            class_2338 с = ДеревянныеВещи.сундукС(who, мир, ДелаетВещи::топливо);
            if (с != null) {
                this.сундук = с;
                this.железаНадо = Math.max(1, Печка.руды(печь));
                return Шаг.ТОПЛИВО;
            }
        }
        if (ж.уличная() && ж.плавит() == null && дом != null && мир.method_8477(своя = ж.печка()) && Печка.тут(мир, своя) != null && своя.method_10262((class_2382)who.method_24515()) <= 1024.0 && (другая = Печка.свободнаяРядом(мир, class_2338.method_49637((double)дом.x(), (double)дом.низ(), (double)дом.z()), своя)) != null && BoryaBed.вДоме(дом, другая)) {
            this.печка = своя;
            return Шаг.УЛИЧНАЯ;
        }
        if (р.неХватает() > 0 && !ж.просил() && (ты = ДеревянныеВещи.тыРядом(who)) != null && who.method_6057((class_1297)ты)) {
            return Шаг.ЖЕЛЕЗО_ДАЙ;
        }
        return null;
    }

    private void плавит(BoryaEntity who, class_3218 мир) {
        if (this.плавильня == null || this.плавильня.тик(who, мир, this)) {
            this.плавильня = null;
            who.запасЖелеза().проверить(who, мир);
            Шаг срочно = this.железоСрочно(who, мир);
            if (срочно != null) {
                this.шаг = срочно;
                this.просилВернуть = false;
                this.сказалСломал = false;
                this.шагС = мир.method_8510();
                this.trip = -1;
                this.послан = null;
                this.неВышло = 0;
                McFriend.LOGGER.info("Боря: добыча — {} сразу, от печки", (Object)срочно);
                return;
            }
            this.кончил = true;
        }
    }

    private void попросить(BoryaEntity who, class_3218 мир, long сейчас, class_2960 вид, Runnable отметить, String что) {
        class_1657 ты = ДеревянныеВещи.тыРядом(who);
        if (ты == null || !who.method_6057((class_1297)ты)) {
            this.кончил = true;
            return;
        }
        if (!this.подойти(who, мир, ты.method_24515(), 3.5)) {
            if (сейчас - this.шагС > 1200L) {
                this.кончил = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        ЖелезныеВещи.Расклад р = вид.equals((Object)Lines.ЖЕЛЕЗО_ДАЙ) ? ЖелезныеВещи.посчитать(who, мир) : null;
        who.ответить(вид, ты, р != null && р.всего() <= 0 ? Set.of("железа нет") : Set.of());
        отметить.run();
        McFriend.LOGGER.info("Боря: железо — попросил у тебя {}{}", (Object)что, р == null ? "" : ", своего железа " + р.всего() + ", нужно " + р.нужно);
        this.кончил = true;
    }

    private void верни(BoryaEntity who, class_3218 мир, long сейчас) {
        ЗапасЖелеза ж = who.запасЖелеза();
        if (ж.долг() <= 0) {
            if (this.просилВернуть && this.ты != null) {
                who.ответить(Lines.ПЕЧКА_ВЕРНУЛ, this.ты);
                McFriend.LOGGER.info("Боря: железо — ты вернул, спасибо");
            }
            this.кончил = true;
            return;
        }
        class_1657 кто = ж.должник(мир);
        if (кто == null || !кто.method_5805()) {
            this.кончил = true;
            return;
        }
        if (!this.просилВернуть) {
            boolean рядом;
            boolean bl = рядом = (double)кто.method_5739((class_1297)who) <= 6.0 && who.method_6057((class_1297)кто);
            if (!рядом && !this.подойти(who, мир, кто.method_24515(), 3.5)) {
                if (сейчас - this.шагС > 1200L || (double)кто.method_5739((class_1297)who) > 32.0) {
                    this.кончил = true;
                }
                return;
            }
            who.stop();
            this.trip = -1;
            this.ты = кто;
            this.просилВернуть = true;
            this.ждётДо = сейчас + 200L;
            who.ответить(ж.фразаВерни(), кто);
            McFriend.LOGGER.info("Боря: железо — прошу вернуть: {} {}, жду {} с", new Object[]{ж.долг(), ж.долгЧто(), 10});
            return;
        }
        Gaze.глазами(who, кто.method_33571());
        if (сейчас > this.ждётДо) {
            class_3222 игрок;
            ж.наказать(who, мир, кто instanceof class_3222 ? (игрок = (class_3222)кто) : null);
            this.кончил = true;
        }
    }

    private void подобрать(BoryaEntity who, class_3218 мир, long сейчас) {
        ЗапасЖелеза ж = who.запасЖелеза();
        class_2338 где = ж.сломана();
        if (где == null) {
            this.кончил = true;
            return;
        }
        if (!this.подойти(who, мир, ДеревянныеВещи.гдеВстать(мир, who, где), 1.6)) {
            if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
                McFriend.LOGGER.info("Боря: железо — до сломанной печки {} не дошёл", (Object)где.method_23854());
                ж.сломануЗабыть();
                this.кончил = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        if (!this.сказалСломал) {
            this.сказалСломал = true;
            class_1657 кто = ж.сломалКто(мир);
            if (кто != null && кто.method_5805() && (double)кто.method_5739((class_1297)who) <= 16.0 && who.method_6057((class_1297)кто)) {
                who.ответить(Lines.ПЕЧКА_СЛОМАЛ, кто);
                return;
            }
        }
        Gaze.глазами(who, class_243.method_24953((class_2382)где));
        who.method_6104(class_1268.field_5808);
        ж.подобратьСЗемли(who, мир);
        this.кончил = true;
    }

    private void уличнаяПечка(BoryaEntity who, class_3218 мир, long сейчас) {
        ЗапасЖелеза ж = who.запасЖелеза();
        if (this.печка == null || Печка.тут(мир, this.печка) == null) {
            ж.печка(null, false);
            this.кончил = true;
            return;
        }
        if (!this.подойти(who, мир, this.печка, 2.5)) {
            if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
                this.кончил = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        Gaze.глазами(who, class_243.method_24953((class_2382)this.печка));
        if (Печка.забрать(who, мир, this.печка)) {
            McFriend.LOGGER.info("Боря: железо — забрал свою печку с улицы {}", (Object)this.печка.method_23854());
        }
        ж.печка(null, false);
        this.кончил = true;
    }

    private void взятьЖелезо(BoryaEntity who, class_1263 ящик) {
        int взял = 0;
        block0: for (int круг = 0; круг < 2 && взял < this.железаНадо; ++круг) {
            for (int i = 0; i < ящик.method_5439() && взял < this.железаНадо; ++i) {
                class_1799 s = ящик.method_5438(i);
                if (круг == 0 ? !ЖелезныеВещи.слиток(s) : !ЖелезныеВещи.сырьё(s)) continue;
                int n = Math.min(s.method_7947(), this.железаНадо - взял);
                class_1799 остаток = who.stow(s.method_7971(n));
                взял += n - остаток.method_7947();
                if (остаток.method_7960()) continue;
                s.method_7933(остаток.method_7947());
                круг = 2;
                continue block0;
            }
        }
        int угля = this.взятьУголь(who, ящик, ЖелезныеВещи.угляНа(ЖелезныеВещи.сырьяУНего(who)) - ЖелезныеВещи.угляУНего(who));
        who.запасЖелеза().пересчитать();
        McFriend.LOGGER.info("Боря: железо — взял из сундука железа {} (нужно было {}), угля {}; у меня слитков {}, сырья {}", new Object[]{взял, this.железаНадо, угля, ЖелезныеВещи.слитковУНего(who), ЖелезныеВещи.сырьяУНего(who)});
    }

    private int взятьУголь(BoryaEntity who, class_1263 ящик, int надо) {
        int взял = 0;
        for (int i = 0; i < ящик.method_5439() && взял < надо; ++i) {
            class_1799 s = ящик.method_5438(i);
            if (!ЖелезныеВещи.уголь(s)) continue;
            int n = Math.min(s.method_7947(), надо - взял);
            class_1799 остаток = who.stow(s.method_7971(n));
            взял += n - остаток.method_7947();
            if (остаток.method_7960()) continue;
            s.method_7933(остаток.method_7947());
            break;
        }
        return взял;
    }

    private void взятьТопливо(BoryaEntity who, class_1263 ящик) {
        int угля = this.взятьУголь(who, ящик, ЖелезныеВещи.угляНа(this.железаНадо) - ЖелезныеВещи.угляУНего(who));
        int дерева = 0;
        if (ЖелезныеВещи.угляУНего(who) <= 0) {
            int досок = ЖелезныеВещи.досокНаПлавку(this.железаНадо);
            block0: for (int i = 0; i < ящик.method_5439() && ДеревянныеВещи.вМешке(who).вДосках() < досок; ++i) {
                class_1799 s = ящик.method_5438(i);
                while (!s.method_7960() && (ДеревянныеВещи.бревно(s) || ДеревянныеВещи.доска(s)) && ДеревянныеВещи.вМешке(who).вДосках() < досок) {
                    class_1799 остаток = who.stow(s.method_7971(1));
                    if (!остаток.method_7960()) {
                        s.method_7933(остаток.method_7947());
                        i = ящик.method_5439();
                        continue block0;
                    }
                    ++дерева;
                }
            }
        }
        McFriend.LOGGER.info("Боря: железо — взял из сундука топливо: угля {}, дерева {} (на {} руды)", new Object[]{угля, дерева, this.железаНадо});
    }

    private void делает(BoryaEntity who, class_3218 мир) {
        if (this.мастерская == null) {
            this.кончил = true;
            return;
        }
        if (!this.мастерская.тик(who, мир, this)) {
            return;
        }
        McFriend.LOGGER.info("Боря: добыча — за верстаком {}: сделал {}{}", new Object[]{this.мастерская.шаг(), this.мастерская.сделал, this.мастерская.почему.isEmpty() ? "" : ", " + this.мастерская.почему});
        if (this.временный && this.верстак != null) {
            ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
            this.временный = false;
        }
        this.мастерская = null;
        this.кончил = true;
    }

    private void поход(BoryaEntity who, class_3218 мир) {
        HomeMemory.Дом дом = who.дом().дом();
        List<ДеревянныеВещи.Заказ> нужны = ДеревянныеВещи.наДерево(who, мир);
        ДеревянныеВещи.Дерево есть = ДеревянныеВещи.своё(who, мир, 0);
        int брёвен = Math.max(1, ДеревянныеВещи.брёвенСебе(who, мир, нужны, 0));
        class_2338 откуда = дом == null ? who.method_24515() : class_2338.method_49637((double)дом.x(), (double)дом.низ(), (double)дом.z());
        Request р = new Request(who.method_5667(), откуда);
        р.себе = true;
        р.сколько = брёвен;
        р.переменБыло = who.запасДерева().перемен();
        who.дрова(р);
        р.идуОткуда = who.method_19538();
        McFriend.LOGGER.info("Боря: добыча — иду за деревом себе: {} брёвен (нужно {}, есть досок {})", new Object[]{брёвен, нужны, есть.вДосках()});
        this.кончил = true;
    }

    private void просит(BoryaEntity who, class_3218 мир, long сейчас) {
        class_1657 ты = ДеревянныеВещи.тыРядом(who);
        if (ты == null) {
            this.кончил = true;
            return;
        }
        if (!this.подойти(who, мир, ты.method_24515(), 3.5)) {
            if (сейчас - this.шагС > 1200L) {
                this.кончил = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        who.ответить(Lines.ИНСТР_ДЕРЕВА_НЕТ, ты);
        who.запасДерева().попросилДерево();
        McFriend.LOGGER.info("Боря: добыча — деревьев нет, попросил у тебя дерево");
        this.кончил = true;
    }

    private void проситКамень(BoryaEntity who, class_3218 мир, long сейчас) {
        class_1657 ты = ДеревянныеВещи.тыРядом(who);
        if (ты == null || !who.method_6057((class_1297)ты)) {
            this.кончил = true;
            return;
        }
        if (!this.подойти(who, мир, ты.method_24515(), 3.5)) {
            if (сейчас - this.шагС > 1200L) {
                this.кончил = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        who.ответить(Lines.КАМЕНЬ_ДАЙ, ты);
        who.запасДерева().попросилКамень();
        McFriend.LOGGER.info("Боря: добыча — {}: попросил у тебя булыжник", (Object)(Кирка.ступеньКирки() < 1 ? "навыка кирки нет" : "камня рядом нет"));
        this.кончил = true;
    }

    private void уличный(BoryaEntity who, class_3218 мир, long сейчас) {
        if (this.верстак == null || !мир.method_8320(this.верстак).method_27852(class_2246.field_9980)) {
            who.запасДерева().уличныйВерстак(null);
            this.кончил = true;
            return;
        }
        if (!this.подойти(who, мир, this.верстак, 2.5)) {
            if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
                this.кончил = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        Gaze.глазами(who, class_243.method_24953((class_2382)this.верстак));
        ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
        who.запасДерева().уличныйВерстак(null);
        McFriend.LOGGER.info("Боря: добыча — забрал свой верстак с улицы {}", (Object)this.верстак.method_23854());
        this.кончил = true;
    }

    private boolean подойти(BoryaEntity who, class_3218 мир, class_2338 куда, double близко) {
        boolean ушла;
        double dz;
        double dx = who.method_23317() - ((double)куда.method_10263() + 0.5);
        if (Math.hypot(dx, dz = who.method_23321() - ((double)куда.method_10260() + 0.5)) <= близко && Math.abs(who.method_23318() - (double)куда.method_10264()) < 2.5) {
            return true;
        }
        long сейчас = мир.method_8510();
        boolean идёт = this.trip >= 0 && who.trip() == this.trip;
        boolean bl = ушла = this.послан == null || this.послан.method_10262((class_2382)куда) > 9.0;
        if ((!идёт || ушла) && сейчас >= this.идтиНеРаньше) {
            who.вплавь(true);
            if (who.sendTo(куда)) {
                this.trip = who.trip();
                this.послан = куда;
            } else {
                ++this.неВышло;
            }
            this.идтиНеРаньше = сейчас + 20L;
        }
        return false;
    }

    static enum Шаг {
        ГОТОВОЕ,
        ДЕРЕВО,
        ВЕРСТАК,
        ДЕЛАЕТ,
        ЛИШНЕЕ,
        ПОХОД,
        ПРОСИТ,
        УЛИЧНЫЙ,
        КАМЕНЬ,
        КАМЕНЬ_ДАЙ,
        НАБОР,
        КОПАТЬ_КАМЕНЬ,
        ЖЕЛЕЗО,
        ТОПЛИВО,
        ЖЕЛЕЗО_ДАЙ,
        ПЕЧКА,
        ПЛАВИТ,
        ВЕРНИ,
        ПОДОБРАТЬ,
        УЛИЧНАЯ,
        ПЕЧКА_КАМЕНЬ;

    }

    private static enum Ставит {
        СДЕЛАТЬ,
        РЕШИТЬ,
        К_ТЕБЕ,
        ЖДЁТ_ОТВЕТ,
        ЖДЁТ_ПОКАЗ,
        ИДТИ,
        ПОСТАВИТЬ;

    }
}

