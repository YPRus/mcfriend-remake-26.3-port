/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.ЗапасБлоков;
import net.donila.friend.task.Посылка;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_3218;

final class ИзРощиДомой {
    static final int ДОЛЬШЕ = 2400;
    static final double ДОШЁЛ = 1.0;
    private int начал;
    private final Посылка посылка = new Посылка();

    ИзРощиДомой() {
    }

    void начать(BoryaEntity who) {
        this.начал = who.field_6012;
        this.посылка.сброс();
        McFriend.LOGGER.info("Боря: роща — посадил всё, иду домой");
    }

    boolean тик(class_3218 мир, BoryaEntity who) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null) {
            return true;
        }
        if (ЗапасБлоков.отКраяДома(дом, who.method_23317(), who.method_23321()) <= 1.0 || who.field_6012 - this.начал > 2400) {
            McFriend.LOGGER.info("Боря: роща — {}", (Object)(who.field_6012 - this.начал > 2400 ? "домой не дошёл за 2 минуты" : "дома"));
            this.стоп(who);
            return true;
        }
        class_2338 ц = class_2338.method_49637((double)дом.x(), (double)дом.низ(), (double)дом.z());
        this.посылка.к(who, ц, class_243.method_24955((class_2382)ц), 2.0);
        return false;
    }

    void стоп(BoryaEntity who) {
        if (this.посылка.идёт(who)) {
            who.stop();
        }
    }
}

