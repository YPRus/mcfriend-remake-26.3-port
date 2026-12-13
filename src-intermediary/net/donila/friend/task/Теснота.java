/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.diary.Where;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_3218;
import net.minecraft.class_5689;

public final class Теснота {
    static final int ПРОХОДОВ = 3;
    static final int ПОТОЛОК = 4;
    static final int СТАЛАКТИТ_ВЫШЕ = 12;

    private Теснота() {
    }

    public static boolean узко(class_1937 мир, class_2338 ноги) {
        int проходов = 0;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                class_2338 к;
                if (dx == 0 && dz == 0 || !Terrain.passable((class_1922)мир, к = ноги.method_10069(dx, 0, dz)) || !Terrain.passable((class_1922)мир, к.method_10084()) || ++проходов <= 3) continue;
                return false;
            }
        }
        for (int h = 2; h <= 4; ++h) {
            if (Terrain.passable((class_1922)мир, ноги.method_10086(h))) continue;
            return true;
        }
        return false;
    }

    public static boolean подСталактитом(class_1937 мир, class_2338 ноги) {
        for (int h = 2; h <= 12; ++h) {
            class_2680 что = мир.method_8320(ноги.method_10086(h));
            if (что.method_26215()) continue;
            return что.method_27852(class_2246.field_28048) && что.method_11654((class_2769)class_5689.field_28050) == class_2350.field_11033;
        }
        return false;
    }

    public static boolean подЗемлёй(class_1937 мир, class_2338 ноги) {
        class_3218 сервер;
        if (!OpenSkills.шахта()) {
            return false;
        }
        return мир instanceof class_3218 && Where.подЗемлёй(сервер = (class_3218)мир, ноги);
    }
}

