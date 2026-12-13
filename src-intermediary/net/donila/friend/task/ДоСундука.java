/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.function.Consumer;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Посылка;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1937;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_3218;

final class ДоСундука {
    static final int ДОЙТИ = 1200;
    static final int ПАУЗА = 10;
    private class_2338 сундук;
    private int шаг;
    private int пауза;
    private int начал;
    private final Посылка посылка = new Посылка();

    ДоСундука() {
    }

    void начать(BoryaEntity who, class_2338 сундук) {
        this.сундук = сундук;
        this.шаг = 0;
        this.пауза = 0;
        this.начал = who.field_6012;
        this.посылка.сброс();
    }

    class_2338 сундук() {
        return this.сундук;
    }

    Итог тик(class_3218 мир, BoryaEntity who, Consumer<class_1263> дело) {
        if (this.сундук == null) {
            return Итог.НЕ_ДОШЁЛ;
        }
        if (this.шаг == 0) {
            double dz;
            double dx = who.method_23317() - ((double)this.сундук.method_10263() + 0.5);
            if (Math.hypot(dx, dz = who.method_23321() - ((double)this.сундук.method_10260() + 0.5)) <= 1.8 && Math.abs(who.method_23318() - (double)this.сундук.method_10264()) < 2.5) {
                this.стоп(who);
                if (!(мир.method_8320(this.сундук).method_26204() instanceof class_2281) || Box.at((class_1937)мир, this.сундук) == null) {
                    return Итог.НЕ_ДОШЁЛ;
                }
                Box.open((class_1937)мир, this.сундук);
                Gaze.глазами(who, class_243.method_24953((class_2382)this.сундук));
                this.шаг = 1;
                this.пауза = 10;
                return Итог.ИДЁТ;
            }
            if (who.field_6012 - this.начал > 1200) {
                return Итог.НЕ_ДОШЁЛ;
            }
            this.посылка.к(who, this.сундук, class_243.method_24953((class_2382)this.сундук), 1.5);
            return Итог.ИДЁТ;
        }
        Gaze.глазами(who, class_243.method_24953((class_2382)this.сундук));
        if (this.пауза > 0) {
            --this.пауза;
            return Итог.ИДЁТ;
        }
        if (this.шаг == 1) {
            class_1263 ящик = Box.at((class_1937)мир, this.сундук);
            if (ящик != null) {
                дело.accept(ящик);
                ящик.method_5431();
                who.bag().method_5431();
            }
            who.method_6104(class_1268.field_5808);
            this.шаг = 2;
            this.пауза = 10;
            return Итог.ИДЁТ;
        }
        Box.close((class_1937)мир, this.сундук);
        this.шаг = 3;
        return Итог.ГОТОВО;
    }

    void закрыть(class_3218 мир) {
        if (this.сундук != null && (this.шаг == 1 || this.шаг == 2)) {
            Box.close((class_1937)мир, this.сундук);
        }
        this.шаг = 0;
    }

    void стоп(BoryaEntity who) {
        if (this.посылка.идёт(who)) {
            who.stop();
        }
    }

    static enum Итог {
        ИДЁТ,
        ГОТОВО,
        НЕ_ДОШЁЛ;

    }
}

