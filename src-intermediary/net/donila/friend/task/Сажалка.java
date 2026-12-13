/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.Роща;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_3218;

final class Сажалка {
    static final double РУКА = 4.0;
    static final int ПАУЗА = 12;
    static final int К_ЛУНКЕ = 400;
    private final List<Роща.Лунка> план = new ArrayList<Роща.Лунка>();
    private Роща.Лунка сейчас;
    private int пауза;
    private int начал;
    private int посадил;
    private final Посылка посылка = new Посылка();

    Сажалка() {
    }

    void начать(class_3218 мир, BoryaEntity who, Роща роща) {
        this.сброс();
        this.план.addAll(роща.план(мир, who, who.method_59922()));
        McFriend.LOGGER.info("Боря: роща — сажать {} лунок, саженцев с собой {}", (Object)this.план.size(), (Object)Роща.вМешке(who));
    }

    boolean пусто() {
        return this.план.isEmpty() && this.сейчас == null;
    }

    int посадил() {
        return this.посадил;
    }

    void сброс() {
        this.план.clear();
        this.сейчас = null;
        this.пауза = 0;
        this.посадил = 0;
        this.посылка.сброс();
    }

    void стоп(BoryaEntity who) {
        if (this.посылка.идёт(who)) {
            who.stop();
        }
    }

    boolean тик(class_3218 мир, BoryaEntity who, Роща роща) {
        class_243 куда;
        if (this.пауза > 0) {
            --this.пауза;
            return false;
        }
        if (this.сейчас == null) {
            if (this.план.isEmpty()) {
                return true;
            }
            this.сейчас = this.план.remove(0);
            this.начал = who.field_6012;
            this.посылка.сброс();
        }
        class_2338 ц = this.сейчас.где().get(0);
        class_243 class_2432 = куда = this.сейчас.где().size() > 1 ? class_243.method_24954((class_2382)ц).method_1031(1.0, 0.5, 1.0) : class_243.method_24953((class_2382)ц);
        if (who.method_33571().method_1022(куда) > 4.0) {
            if (who.field_6012 - this.начал > 400) {
                McFriend.LOGGER.info("Боря: роща — до лунки {} не дошёл, следующая", (Object)ц.method_23854());
                this.сейчас = null;
                return false;
            }
            this.посылка.к(who, ц, куда, 1.5);
            return false;
        }
        this.стоп(who);
        if (роща.посадить(мир, who, this.сейчас)) {
            ++this.посадил;
        }
        this.сейчас = null;
        this.пауза = 12;
        return false;
    }
}

