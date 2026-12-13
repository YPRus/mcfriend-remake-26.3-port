/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Проверка;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1576;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2902;
import net.minecraft.class_3218;

final class ПроверкаЛёжа {
    static final int X = -48;
    static final int Z = -240;
    static final List<Проверка.Пункт> ПУНКТЫ = List.of(new Проверка.Пункт("Без сознания: лежит, как упал", "Боря без сознания у тебя под ногами, в 10 блоках за ним стоит кадавр: это он его уложил. У тебя в руке 3 алмаза и доски. Брось Боре алмаз и пару досок, ударь его пару раз, походи вокруг. Потом напиши /боря очнись.", "Пока лежит, тело и голова не поворачиваются ни к кадавру, ни на брошенное, ни на тебя. Руки и ноги не покачиваются. Алмаз и доски лежат рядом, он их не подбирает. Очнулся: кадавр пропадает, Боря встаёт, оглядывается как обычно и подбирает алмаз.", ПроверкаЛёжа::лёжа));

    private ПроверкаЛёжа() {
    }

    private static int земля(class_3218 мир, int x, int z) {
        мир.method_8497(x >> 4, z >> 4);
        return мир.method_8624(class_2902.class_2903.field_13203, x, z);
    }

    private static Проверка.Сцена лёжа(Проверка.Сцена с) {
        class_3218 мир = с.мир;
        int y = ПроверкаЛёжа.земля(мир, -45, -240);
        с.наМесте(new class_2338(-45, y, -240), 90.0f);
        for (class_1429 зверь : мир.method_18467(class_1429.class, new class_238(-72.0, (double)(y - 16), -264.0, -24.0, (double)(y + 16), -216.0))) {
            зверь.method_31472();
        }
        с.ты.method_31548().method_5447(с.ты.method_31548().field_7545, new class_1799((class_1935)class_1802.field_8477, 3));
        с.ты.method_31548().method_7394(new class_1799((class_1935)class_1802.field_8118, 16));
        class_1576[] кадавры = new class_1576[]{null};
        return с.потом(б -> б.method_5859(-47.5, ПроверкаЛёжа.земля(мир, -48, -240), -239.5)).когда(б -> кадавры[0] != null && !б.погиб(), б -> {
            кадавры[0].method_31472();
            McFriend.LOGGER.info("ПРОВЕРКА | лёжа: очнулся — кадавр прочь");
        }).через(20, б -> {
            class_1576 кадавр = (class_1576)class_1299.field_6071.method_5883((class_1937)мир);
            if (кадавр == null) {
                return;
            }
            кадавры[0] = кадавр;
            кадавр.method_5808(-57.5, (double)ПроверкаЛёжа.земля(мир, -58, -240), -239.5, 270.0f, 0.0f);
            кадавр.method_5977(true);
            кадавр.method_5803(true);
            мир.method_8649((class_1297)кадавр);
            б.method_6033(1.0f);
            б.method_5643(б.method_48923().method_48812((class_1309)кадавр), 100.0f);
            McFriend.LOGGER.info("ПРОВЕРКА | лёжа: кадавр уложил Борю, без сознания {}", (Object)б.погиб());
        });
    }
}

