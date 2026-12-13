/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.util.List;
import net.donila.friend.debug.Проверка;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.minecraft.class_1299;
import net.minecraft.class_1429;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1934;
import net.minecraft.class_1935;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2902;
import net.minecraft.class_3218;
import net.minecraft.class_3730;
import net.minecraft.class_5539;

public final class ПроверкаСтройка {
    private static final class_2338 ДОМИК = new class_2338(4423, 0, -3103);
    private static final int X = 4650;
    private static final int Z = -3075;
    private static final int ЯМА_X = 4560;
    private static final int ЯМА_Z = -3100;
    private static final int ЛЕТ_X = 4520;
    private static final int ЛЕТ_Z = -3100;
    private static final int ЛАВА_X = 4480;
    private static final int ЛАВА_Z = -3075;
    private static final int СЛЕЗ_X = 4560;
    private static final int СЛЕЗ_Z = -3070;
    public static final List<Проверка.Пункт> ПУНКТЫ = List.of(new Проверка.Пункт("Стройка: корова на крыше", "Он голоден. На крыше его домика корова. У него 16 булыжника и каменная кирка. Других зверей вокруг нет. Смотри. Если спросит еду: R, «Нет».", "Ставит столб у стены, залезает, бьёт корову, ест. Потом убирает свой столб снаружи, сквозь стену из дома не ломает. Булыжник снова у него.", с -> с.домик(ДОМИК).поле(ДОМИК.method_10263() + 14, ДОМИК.method_10260(), 5).через(1, б -> {
        б.meters().set("сытость", 4.0);
        ПроверкаСтройка.безЗверей(б, 160.0);
        б.bag().method_5447(0, new class_1799((class_1935)class_1802.field_20412, 16));
        б.bag().method_5447(1, new class_1799((class_1935)class_1802.field_8387));
        HomeMemory.Дом дом = б.дом().дом();
        if (дом != null) {
            class_1299.field_6085.method_47821((class_3218)б.method_37908(), new class_2338(ДОМИК.method_10263(), дом.верх() + 1, ДОМИК.method_10260()), class_3730.field_16462);
        }
    })), new Проверка.Пункт("Стройка: ты на скале", "«Иди за мной» нажата. Ты на каменном столбе в 6 блоков, места рядом нет. У него 16 земли. Стой и смотри.", "Ставит столб из земли вплотную к твоему и поднимается к тебе раньше 15 секунд. Не переносится.", с -> с.поле(4650, -3075, 8).заТобой().через(1, б -> {
        class_3218 мир = (class_3218)б.method_37908();
        int y = мир.method_14178().method_12129().method_16397(4650, -3075, class_2902.class_2903.field_13195, (class_5539)мир, мир.method_14178().method_41248());
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dz = -3; dz <= 3; ++dz) {
                for (int h = 0; h <= 14; ++h) {
                    мир.method_8652(new class_2338(4650 + dx, y + h, -3075 + dz), class_2246.field_10124.method_9564(), 2);
                }
            }
        }
        с.ты.method_14251(мир, 4650.5, (double)(y + 6), -3074.5, 90.0f, 10.0f);
        с.ты.method_38785();
        for (int h = 0; h < 6; ++h) {
            мир.method_8652(new class_2338(4650, y + h, -3075), class_2246.field_10340.method_9564(), 2);
        }
        б.bag().method_5447(0, new class_1799((class_1935)class_1802.field_8831, 16));
    })), new Проверка.Пункт("Стройка: у дома убирает", "У его домика два столба из булыжника по 4 блока. Ближний к дому поставил он, дальний твой. У него каменная кирка. Смотри.", "Подходит к своему столбу и разбирает его сверху вниз, булыжник забирает. Твой не трогает.", с -> с.домик(ДОМИК).поле(ДОМИК.method_10263() + 14, ДОМИК.method_10260(), 5).через(1, б -> {
        class_3218 мир = (class_3218)б.method_37908();
        б.bag().method_5447(0, new class_1799((class_1935)class_1802.field_8387));
        for (int dz : new int[]{0, 4}) {
            int x = ДОМИК.method_10263() + 6;
            int z = ДОМИК.method_10260() + dz;
            int y = мир.method_14178().method_12129().method_16397(x, z, class_2902.class_2903.field_13195, (class_5539)мир, мир.method_14178().method_41248());
            for (int h = 0; h < 8; ++h) {
                class_2338 где = new class_2338(x, y + h, z);
                мир.method_8652(где, h < 4 ? class_2246.field_10445.method_9564() : class_2246.field_10124.method_9564(), 2);
                if (h >= 4 || dz != 0) continue;
                б.постройка().положил(где);
            }
        }
    })), new Проверка.Пункт("Стройка: яма между вами", "«Иди за мной» нажата. Между вами глубокая яма в 3 блока шириной, обходить её далеко. У него 16 земли. Стой и смотри.", "Через яму не прыгает: кладёт мост и идёт по нему к тебе. Не падает.", с -> с.поле(4560, -3100, 9).заТобой().через(1, б -> {
        class_3218 мир = (class_3218)б.method_37908();
        ПроверкаСтройка.расчистить(мир, 4555, -3100, 8);
        for (int x = 4554; x <= 4556; ++x) {
            for (int z = -3124; z <= -3076; ++z) {
                int y = ПроверкаСтройка.земля(мир, x, z);
                for (int h = -8; h <= 3; ++h) {
                    мир.method_8652(new class_2338(x, y + h, z), class_2246.field_10124.method_9564(), 2);
                }
            }
        }
        б.bag().method_5447(0, new class_1799((class_1935)class_1802.field_8831, 16));
    })), new Проверка.Пункт("Стройка: ты летаешь", "«Иди за мной» нажата, у него 16 земли. Ты в творческом режиме висишь в воздухе, на 6 блоков выше земли. Не двигайся 20 секунд.", "Башню к тебе не строит, землю не тратит: стоит под тобой.", с -> с.поле(4520, -3100, 6).заТобой().через(1, б -> {
        class_3218 мир = (class_3218)б.method_37908();
        int y = ПроверкаСтройка.земля(мир, 4520, -3100);
        с.ты.method_7336(class_1934.field_9220);
        с.ты.method_31549().field_7479 = true;
        с.ты.method_7355();
        с.ты.method_14251(мир, 4520.5, (double)(y + 6), -3099.5, 90.0f, 10.0f);
        б.bag().method_5447(0, new class_1799((class_1935)class_1802.field_8831, 16));
    })), new Проверка.Пункт("Стройка: лава у скалы", "«Иди за мной» нажата. Ты на каменной скале, вокруг неё ров с лавой. У него 16 земли. Стой и смотри.", "У лавы не строит и не горит. К тебе наверх попадает сам, в стороне от лавы, или через 15 секунд незаметно переносится.", с -> с.поле(4480, -3075, 10).заТобой().через(1, б -> {
        class_3218 мир = (class_3218)б.method_37908();
        ПроверкаСтройка.расчистить(мир, 4480, -3075, 5);
        int y = ПроверкаСтройка.земля(мир, 4480, -3075);
        с.ты.method_14251(мир, 4480.5, (double)(y + 5), -3074.5, 90.0f, 10.0f);
        с.ты.method_38785();
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) == 2) {
                    мир.method_8652(new class_2338(4480 + dx, y - 2, -3075 + dz), class_2246.field_10340.method_9564(), 2);
                    мир.method_8652(new class_2338(4480 + dx, y - 1, -3075 + dz), class_2246.field_10164.method_9564(), 2);
                    continue;
                }
                for (int h = 0; h < 5; ++h) {
                    мир.method_8652(new class_2338(4480 + dx, y + h, -3075 + dz), class_2246.field_10340.method_9564(), 2);
                }
            }
        }
        б.bag().method_5447(0, new class_1799((class_1935)class_1802.field_8831, 16));
    })), new Проверка.Пункт("Стройка: слез со своего столба", "Он голоден, дома у него нет. На крыше домика из досок корова, других зверей нет. У него 16 булыжника и каменная кирка. Смотри. Если спросит еду: R, «Нет».", "Залезает столбом, добывает корову. Наверху не остаётся: слезает, разбирая свой столб под собой.", с -> с.поле(4574, -3070, 10).через(1, б -> {
        class_3218 мир = (class_3218)б.method_37908();
        ПроверкаСтройка.расчистить(мир, 4560, -3070, 5);
        int y = ПроверкаСтройка.земля(мир, 4560, -3070);
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                for (int h = 0; h < 5; ++h) {
                    boolean доска = h == 4 || Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    мир.method_8652(new class_2338(4560 + dx, y + h, -3070 + dz), доска ? class_2246.field_10161.method_9564() : class_2246.field_10124.method_9564(), 2);
                }
            }
        }
        б.meters().set("сытость", 4.0);
        ПроверкаСтройка.безЗверей(б, 160.0);
        б.bag().method_5447(0, new class_1799((class_1935)class_1802.field_20412, 16));
        б.bag().method_5447(1, new class_1799((class_1935)class_1802.field_8387));
        class_1299.field_6085.method_47821(мир, new class_2338(4560, y + 5, -3070), class_3730.field_16462);
    })), new Проверка.Пункт("Стройка: спуск по своему столбу", "«Иди за мной» нажата. Он наверху своего столба из булыжника в 6 блоков, у него каменная кирка. Ты внизу в 6 блоках. Стой и смотри.", "Слезает, ломая столб под собой, блок за блоком; последние 2–3 блока может спрыгнуть. Не переносится и не ушибается.", с -> с.поле(4650, -3075, 6).заТобой().через(1, б -> {
        class_3218 мир = (class_3218)б.method_37908();
        ПроверкаСтройка.расчистить(мир, 4647, -3075, 6);
        с.ты.method_14251(мир, 4650.5, (double)ПроверкаСтройка.земля(мир, 4650, -3075), -3074.5, 90.0f, 10.0f);
        с.ты.method_38785();
        int y = ПроверкаСтройка.земля(мир, 4644, -3075);
        for (int h = 0; h < 6; ++h) {
            class_2338 где = new class_2338(4644, y + h, -3075);
            мир.method_8652(где, class_2246.field_10445.method_9564(), 2);
            б.постройка().положил(где);
        }
        б.method_5859(4644.5, y + 6, -3074.5);
        б.method_38785();
        б.bag().method_5447(0, new class_1799((class_1935)class_1802.field_8387));
    })));

    private ПроверкаСтройка() {
    }

    private static int земля(class_3218 мир, int x, int z) {
        return мир.method_14178().method_12129().method_16397(x, z, class_2902.class_2903.field_13195, (class_5539)мир, мир.method_14178().method_41248());
    }

    private static void расчистить(class_3218 мир, int x0, int z0, int r) {
        for (int dx = -r; dx <= r; ++dx) {
            for (int dz = -r; dz <= r; ++dz) {
                int y = ПроверкаСтройка.земля(мир, x0 + dx, z0 + dz);
                for (int h = 0; h <= 14; ++h) {
                    мир.method_8652(new class_2338(x0 + dx, y + h, z0 + dz), class_2246.field_10124.method_9564(), 2);
                }
            }
        }
    }

    private static void безЗверей(BoryaEntity б, double даль) {
        for (class_1429 зверь : б.method_37908().method_18467(class_1429.class, new class_238(б.method_24515()).method_1014(даль))) {
            зверь.method_31472();
        }
    }
}

