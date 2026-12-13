/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.okno.МирВокругБори;
import net.donila.friend.okno.ОкноБори;
import net.minecraft.class_2338;
import net.minecraft.class_2394;
import net.minecraft.class_2596;
import net.minecraft.class_2673;
import net.minecraft.class_2675;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class ЧастицыОкну {
    static final double У_БОРИ = 30.0;
    static final double ИГРА_ЧАСТИЦЫ = 32.0;
    static final double ИГРА_СОБЫТИЯ = 64.0;

    private ЧастицыОкну() {
    }

    public static <T extends class_2394> void частицы(class_3218 мир, T что, double x, double y, double z, int сколько, double dx, double dy, double dz, double скорость) {
        for (class_3222 игрок : мир.method_18456()) {
            if (!ЧастицыОкну.смотрит(игрок, мир, x, y, z, 32.0)) continue;
            игрок.field_13987.method_14364((class_2596)new class_2675(что, true, x, y, z, (float)dx, (float)dy, (float)dz, (float)скорость, сколько));
        }
    }

    public static void событие(class_3218 мир, int вид, class_2338 где, int данные) {
        for (class_3222 игрок : мир.method_18456()) {
            if (!ЧастицыОкну.смотрит(игрок, мир, (double)где.method_10263() + 0.5, (double)где.method_10264() + 0.5, (double)где.method_10260() + 0.5, 64.0)) continue;
            игрок.field_13987.method_14364((class_2596)new class_2673(вид, где, данные, false));
        }
    }

    private static boolean смотрит(class_3222 игрок, class_3218 мир, double x, double y, double z, double играШлёт) {
        Object боря;
        ОкноБори окно;
        Object object = игрок.field_7512;
        if (!(object instanceof ОкноБори) || !((object = (окно = (ОкноБори)((Object)object)).чей()) instanceof BoryaEntity) || (боря = object).method_37908() != мир) {
            return false;
        }
        return боря.method_5649(x, y, z) <= 900.0 && игрок.method_5649(x, y, z) > играШлёт * играШлёт && МирВокругБори.видноБоре((BoryaEntity)боря, x, y, z);
    }
}

