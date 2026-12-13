/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Spots;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2680;

final class Дорога {
    private static final int[] К_ТЕБЕ = new int[]{0, -1, 1, 2, 3};
    private static final int[] ОТ_НЕГО = new int[]{0, 1, -1, -2, -3};
    private static final int ПРОСТОР = 512;
    private static final int[][] СТОРОНЫ = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private Дорога() {
    }

    static Ответ спросить(BoryaEntity who, class_1657 ты) {
        class_1937 мир = who.method_37908();
        double рост = who.method_17682();
        class_2338 твои = Terrain.footing((class_1922)мир, ты.method_24515(), рост);
        class_2338 его = Terrain.footing((class_1922)мир, who.method_24515(), рост);
        if (!Terrain.standable((class_1922)мир, твои, рост) || !Terrain.standable((class_1922)мир, его, рост)) {
            return Ответ.НЕ_ПОНЯТЬ;
        }
        Итог оттуда = Дорога.обойти(мир, твои, рост, К_ТЕБЕ, 512, true, клетка -> true, клетка -> Дорога.рядом(клетка, его));
        if (оттуда == Итог.ЗАКРЫТО) {
            return Ответ.НЕТ;
        }
        if (оттуда == Итог.ДОШЁЛ) {
            return Ответ.ЕСТЬ;
        }
        return Дорога.обойти(мир, его, рост, ОТ_НЕГО, 512, true, клетка -> true, клетка -> Дорога.рядом(клетка, твои)) == Итог.ЗАКРЫТО ? Ответ.НЕТ : Ответ.ЕСТЬ;
    }

    private static boolean рядом(class_2338 клетка, class_2338 цель) {
        return клетка.method_10263() == цель.method_10263() && клетка.method_10260() == цель.method_10260() && Math.abs(клетка.method_10264() - цель.method_10264()) <= 1;
    }

    static Итог обойти(class_1937 мир, class_2338 от, double рост, int[] шаги, int предел, boolean вода, Predicate<class_2338> можно, Predicate<class_2338> цель) {
        Spots.Columns колонны = Spots.of(мир);
        ArrayDeque<class_2338> очередь = new ArrayDeque<class_2338>(List.of(от));
        HashSet<class_2338> были = new HashSet<class_2338>(List.of(от));
        while (!очередь.isEmpty()) {
            class_2338 здесь = очередь.poll();
            for (int[] с : СТОРОНЫ) {
                int x = здесь.method_10263() + с[0];
                int z = здесь.method_10260() + с[1];
                if (!можно.test(new class_2338(x, здесь.method_10264(), z))) continue;
                if (!колонны.loaded(x, z)) {
                    return Итог.ОТКРЫТО;
                }
                for (int dy : шаги) {
                    class_2338 туда = new class_2338(x, здесь.method_10264() + dy, z);
                    if (!Дорога.годится(мир, туда, рост, вода) || !были.add(туда)) continue;
                    if (цель.test(туда)) {
                        return Итог.ДОШЁЛ;
                    }
                    очередь.add(туда);
                }
            }
            Object object = List.of(здесь.method_10084(), здесь.method_10074()).iterator();
            while (object.hasNext()) {
                class_2338 туда = (class_2338)object.next();
                if (!Terrain.climbable((class_1922)мир, здесь) && !Terrain.climbable((class_1922)мир, туда) || !Дорога.годится(мир, туда, рост, вода) || !были.add(туда)) continue;
                if (цель.test(туда)) {
                    return Итог.ДОШЁЛ;
                }
                очередь.add(туда);
            }
            if (были.size() < предел) continue;
            return Итог.ОТКРЫТО;
        }
        return Итог.ЗАКРЫТО;
    }

    private static boolean годится(class_1937 мир, class_2338 где, double рост, boolean вода) {
        class_2680 там = мир.method_8320(где);
        if (!вода && Terrain.wet(там)) {
            return false;
        }
        return Terrain.standable((class_1922)мир, где, рост, там) || Terrain.shutGate((class_1922)мир, где);
    }

    static enum Ответ {
        НЕТ,
        ЕСТЬ,
        НЕ_ПОНЯТЬ;

    }

    static enum Итог {
        ДОШЁЛ,
        ЗАКРЫТО,
        ОТКРЫТО;

    }
}

