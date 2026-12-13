/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Поесть;
import net.minecraft.class_1263;
import net.minecraft.class_1297;
import net.minecraft.class_1301;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2818;
import net.minecraft.class_3218;
import net.minecraft.class_8934;

final class ДомЖителя {
    static final int ДАЛЬ_С_КНОПКОЙ = 32;
    static final int ДАЛЬ = 64;
    static final int ВЫШЕ_НИЖЕ = 4;
    static final double ЗЛЫЕ = 24.0;
    static final int ДОЙТИ = 300;
    static final int ВЕСЬ_С_КНОПКОЙ = 600;
    static final long НЕ_ИДТИ = 6000L;
    static final double К_ТЕБЕ_БЕГОМ = 32.0;

    private ДомЖителя() {
    }

    static boolean погода(class_3218 мир) {
        return мир.method_8530() && !Sleep.ночь(мир) && !мир.method_8419() && !мир.method_8546();
    }

    static boolean злыеРядом(class_3218 мир, class_243 где) {
        return !мир.method_8390(class_1308.class, new class_238(где, где).method_1014(24.0), м -> Enemies.злой(м) && м.method_5707(где) <= 576.0).isEmpty();
    }

    static Сундук найти(BoryaEntity who, class_3218 мир, boolean кнопка, Map<Long, Long> недостать, long сейчас) {
        if (!ДомЖителя.погода(мир) || ДомЖителя.злыеРядом(мир, who.method_19538())) {
            return null;
        }
        недостать.values().removeIf(до -> до < сейчас);
        int даль = кнопка ? 32 : 64;
        HomeMemory.Дом дом = who.дом().дом();
        class_2338 я = who.method_24515();
        Placed поставлено = Placed.of(мир);
        Сундук лучший = null;
        double ближе = (double)даль * (double)даль;
        for (int cx = я.method_10263() - даль >> 4; cx <= я.method_10263() + даль >> 4; ++cx) {
            for (int cz = я.method_10260() - даль >> 4; cz <= я.method_10260() + даль >> 4; ++cz) {
                class_2818 кусок = мир.method_14178().method_21730(cx, cz);
                if (кусок == null) continue;
                for (class_2586 ящикВМире : кусок.method_12214().values()) {
                    class_1263 ящик;
                    Structures.Постройка чья;
                    if (!(ящикВМире instanceof class_2595)) continue;
                    class_2338 p = ящикВМире.method_11016();
                    double d = who.method_5707(class_243.method_24953((class_2382)p));
                    if (Math.abs(p.method_10264() - я.method_10264()) > 4 || d > ближе || недостать.containsKey(p.method_10063()) || Box.trapped((class_1937)мир, p) || дом != null && BoryaBed.вДоме(дом, p) || !who.шахта().можноТуда(who, p) || !Structures.естьЧасть(мир, p) || (чья = Structures.какая(мир, p)) == null || !"деревня".equals(чья.группа()) || ДомЖителя.злыеРядом(мир, class_243.method_24953((class_2382)p))) continue;
                    if (ящикВМире instanceof class_8934) {
                        class_8934 добыча = (class_8934)ящикВМире;
                        добыча.method_54873(null);
                    }
                    if ((ящик = Box.at((class_1937)мир, p)) == null || !Box.has(ящик, Поесть::можноСамому)) continue;
                    лучший = new Сундук(p.method_10062(), поставлено.есть(p));
                    ближе = d;
                }
            }
        }
        return лучший;
    }

    static void кТебе(BoryaEntity who) {
        class_1657 ты = who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), -1.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
        if (ты != null && (double)who.method_5739((class_1297)ты) > 32.0 && Teleport.поближе(who, ты)) {
            McFriend.LOGGER.info("Боря: в деревне злой, а ты далеко — к тебе, незаметно");
        }
    }

    record Сундук(class_2338 где, boolean твой) {
    }
}

