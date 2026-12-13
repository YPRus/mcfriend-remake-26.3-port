/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import net.minecraft.class_1657;

public final class ПробаПодарка {
    public static final String ТЕГ = "mcfriend.proba_podarka";
    public static double последний = -1.0;
    public static int посчитано;

    private ПробаПодарка() {
    }

    public static void сказать(class_1657 кто, String что, double p, boolean подарок, double угол, double взгляд, double даль, double близко, double упала, double рядом, double скорость, double стоял) {
        последний = p;
        ++посчитано;
    }
}

