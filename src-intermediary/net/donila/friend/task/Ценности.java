/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Task;
import net.donila.friend.task.Инструменты;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.Цветы;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;

public final class Ценности {
    public static final long ПЕРЕРЫВ = 1200L;
    static final long ЖДАТЬ_СВОБОДЫ = 600L;
    static final String ЗОЛОТОЕ = "золотое яблоко";
    private final Deque<Подарок> ждут = new ArrayDeque<Подарок>();
    private final Map<String, Long> фразаВ = new HashMap<String, Long>();

    public static String метка(class_1799 s) {
        if (s.method_7960()) {
            return null;
        }
        if (s.method_31574(class_1802.field_8367)) {
            return "зачарованное яблоко";
        }
        if (s.method_31574(class_1802.field_8463)) {
            return ЗОЛОТОЕ;
        }
        if (s.method_31574(class_1802.field_8477)) {
            return "алмаз";
        }
        if (s.method_31574(class_1802.field_8687)) {
            return "изумруд";
        }
        if (s.method_31574(class_1802.field_22020)) {
            return "незерит";
        }
        if (s.method_31574(class_1802.field_8288)) {
            return "тотем";
        }
        return s.method_31574(class_1802.field_8833) ? "элитры" : null;
    }

    public void подобрал(BoryaEntity who, Drops.Taken взято) {
        Поесть п;
        Task task;
        boolean яблоко;
        String метка = Ценности.метка(взято.what());
        if (метка == null || взято.from() == null) {
            return;
        }
        boolean bl = яблоко = взято.what().method_31574(class_1802.field_8463) || взято.what().method_31574(class_1802.field_8367);
        if (яблоко && (who.голод().ждётОтвета() || (task = who.tasks().current()) instanceof Поесть && (п = (Поесть)task).просит())) {
            return;
        }
        long сейчас = who.method_37908().method_8510();
        if (Цветы.беда(who) || Инструменты.молча(who)) {
            McFriend.LOGGER.info("Боря: ценное {} от тебя — молча, беда", (Object)метка);
            return;
        }
        if (this.наПерерыве(метка, сейчас)) {
            who.eyes().выходка(9, 1.5f);
            McFriend.LOGGER.info("Боря: ценное {} от тебя — перерыв, молча и с улыбкой", (Object)метка);
            return;
        }
        this.ждут.add(new Подарок(взято.what().method_46651(1), метка, взято.from(), сейчас));
        McFriend.LOGGER.info("Боря: ценное {} от тебя — поднял, скажу", (Object)метка);
    }

    Подарок первый(BoryaEntity who) {
        long сейчас = who.method_37908().method_8510();
        while (!this.ждут.isEmpty()) {
            Подарок п = this.ждут.peek();
            if (сейчас - п.когда() > 600L || this.наПерерыве(п.метка(), сейчас) || п.от() == null || !п.от().method_5805()) {
                this.ждут.poll();
                McFriend.LOGGER.info("Боря: ценное {} — так и не сказал, молча", (Object)п.метка());
                continue;
            }
            return п;
        }
        return null;
    }

    void сказал(Подарок п, long сейчас) {
        this.ждут.remove(п);
        this.фразаВ.put(п.метка(), сейчас);
    }

    void забыть(Подарок п) {
        this.ждут.remove(п);
    }

    static class_2960 вид(Подарок п) {
        return ЗОЛОТОЕ.equals(п.метка()) ? Lines.ЕДА_ЗОЛОТО : Lines.ЦЕННОЕ;
    }

    static Set<String> метки(Подарок п) {
        return ЗОЛОТОЕ.equals(п.метка()) ? Set.of() : Set.of(п.метка());
    }

    private boolean наПерерыве(String метка, long сейчас) {
        Long было = this.фразаВ.get(метка);
        return было != null && сейчас - было < 1200L;
    }

    public void безПерерыва() {
        this.фразаВ.clear();
        this.ждут.clear();
    }

    record Подарок(class_1799 вещь, String метка, class_1657 от, long когда) {
    }
}

