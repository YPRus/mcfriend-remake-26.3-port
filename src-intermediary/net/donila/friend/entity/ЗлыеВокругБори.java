/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.mind.Settings;
import net.minecraft.class_1267;
import net.minecraft.class_1308;
import net.minecraft.class_1311;
import net.minecraft.class_1923;
import net.minecraft.class_1928;
import net.minecraft.class_1937;
import net.minecraft.class_1948;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2818;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class ЗлыеВокругБори {
    private static final double ИГРОК_БЛИЗКО = 128.0;
    private static final int КУСКОВ_НА_ПРЕДЕЛ = 289;
    private static final Map<class_3218, List<class_243>> ГДЕ = new WeakHashMap<class_3218, List<class_243>>();
    public static long дал;

    private ЗлыеВокругБори() {
    }

    public static double ближе(double игроку, class_1937 мир, double x, double y, double z) {
        List<class_243> бори;
        if (мир instanceof class_3218) {
            class_3218 с = (class_3218)мир;
            v0 = ГДЕ.get(с);
        } else {
            v0 = бори = null;
        }
        if (бори == null) {
            return игроку;
        }
        double d = игроку;
        for (class_243 б : бори) {
            d = Math.min(d, б.method_1028(x, y, z));
        }
        return d;
    }

    public static void тик(class_3218 мир) {
        List бори = мир.method_18198(ModEntities.BORYA, б -> б.method_5805());
        if (бори.isEmpty()) {
            ГДЕ.remove(мир);
            return;
        }
        ArrayList<class_243> где = new ArrayList<class_243>(бори.size());
        for (BoryaEntity б2 : бори) {
            где.add(б2.method_19538());
        }
        ГДЕ.put(мир, где);
        if (!мир.method_8450().method_8355(class_1928.field_19390) || мир.method_8407() == class_1267.field_5801 || !мир.method_8503().method_3783()) {
            return;
        }
        Set<Long> куски = ЗлыеВокругБори.куски(мир, бори);
        if (куски.isEmpty()) {
            return;
        }
        int предел = class_1311.field_6302.method_6134() * куски.size() / 289;
        int[] злых = new int[]{ЗлыеВокругБори.злых(мир, куски)};
        if (злых[0] >= предел) {
            return;
        }
        ArrayList<Long> порядок = new ArrayList<Long>(куски);
        Collections.shuffle(порядок, new Random(мир.field_9229.method_43055()));
        Iterator iterator = порядок.iterator();
        while (iterator.hasNext()) {
            long к = (Long)iterator.next();
            if (злых[0] >= предел) break;
            class_2818 кусок = мир.method_14178().method_21730(class_1923.method_8325((long)к), class_1923.method_8332((long)к));
            if (кусок == null) continue;
            class_1948.method_8663((class_1311)class_1311.field_6302, (class_3218)мир, (class_2818)кусок, (тип, место, ч) -> злых[0] < предел, (моб, ч) -> {
                злых[0] = злых[0] + 1;
                ++дал;
            });
        }
    }

    public static Set<Long> куски(class_3218 мир, List<? extends BoryaEntity> бори) {
        int радиус = Math.max(0, Settings.get().ownLoading() - 2);
        LinkedHashSet<Long> куски = new LinkedHashSet<Long>();
        for (BoryaEntity boryaEntity : бори) {
            class_1923 ц = boryaEntity.method_31476();
            for (int dx = -радиус; dx <= радиус; ++dx) {
                for (int dz = -радиус; dz <= радиус; ++dz) {
                    class_1923 к = new class_1923(ц.field_9181 + dx, ц.field_9180 + dz);
                    if (ЗлыеВокругБори.игрокБлизко(мир, к) || !мир.method_39998(к) || !мир.method_8621().method_11951(к)) continue;
                    куски.add(к.method_8324());
                }
            }
        }
        return куски;
    }

    private static boolean игрокБлизко(class_3218 мир, class_1923 к) {
        double x = к.method_33940();
        double z = к.method_33942();
        for (class_3222 игрок : мир.method_18456()) {
            double dx = x - игрок.method_23317();
            double dz = z - игрок.method_23321();
            if (игрок.method_7325() || !(dx * dx + dz * dz < 16384.0)) continue;
            return true;
        }
        return false;
    }

    public static int злых(class_3218 мир, Set<Long> куски) {
        int x0 = Integer.MAX_VALUE;
        int z0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z1 = Integer.MIN_VALUE;
        for (long к : куски) {
            x0 = Math.min(x0, class_1923.method_8325((long)к));
            z0 = Math.min(z0, class_1923.method_8332((long)к));
            x1 = Math.max(x1, class_1923.method_8325((long)к));
            z1 = Math.max(z1, class_1923.method_8332((long)к));
        }
        class_238 рамка = new class_238((double)x0 * 16.0, (double)мир.method_31607(), (double)z0 * 16.0, (double)(x1 + 1) * 16.0, (double)мир.method_31600(), (double)(z1 + 1) * 16.0);
        return мир.method_8390(class_1308.class, рамка, м -> м.method_5864().method_5891() == class_1311.field_6302 && !м.method_5947() && !м.method_17326() && куски.contains(class_1923.method_37232((class_2338)м.method_24515()))).size();
    }
}

