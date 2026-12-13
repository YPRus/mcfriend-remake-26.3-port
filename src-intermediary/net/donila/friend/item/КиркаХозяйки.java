/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;

import java.util.List;
import net.donila.friend.skills.MineProgress;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_9279;
import net.minecraft.class_9290;
import net.minecraft.class_9334;

public final class КиркаХозяйки {
    private static final String МЕТКА = "mcfriend_kirka_hozyaiki";
    public static final int БЛОКОВ = 40;
    public static final int ТРЕЩИТ = 5;

    private КиркаХозяйки() {
    }

    public static class_1799 новая() {
        class_1799 s = new class_1799((class_1935)class_1802.field_8647);
        s.method_57379(class_9334.field_50239, (Object)class_2561.method_43470((String)"Кирка прежней хозяйки"));
        s.method_57379(class_9334.field_49632, (Object)new class_9290(List.of(class_2561.method_43470((String)"Досталась Боре от прежней хозяйки. Совсем старая.").method_27694(стиль -> стиль.method_10977(class_124.field_1080).method_10978(Boolean.valueOf(false))))));
        class_2487 метка = new class_2487();
        метка.method_10556(МЕТКА, true);
        s.method_57379(class_9334.field_49628, (Object)class_9279.method_57456((class_2487)метка));
        s.method_7974(Math.max(0, s.method_7936() - 40));
        return s;
    }

    public static boolean она(class_1799 s) {
        if (s.method_7960() || !s.method_31574(class_1802.field_8647)) {
            return false;
        }
        class_9279 д = (class_9279)s.method_57824(class_9334.field_49628);
        return д != null && д.method_57461().method_10577(МЕТКА);
    }

    public static boolean спрятана(class_1799 s) {
        return КиркаХозяйки.она(s) && !MineProgress.взят("к1");
    }

    public static int осталось(class_1799 s) {
        return s.method_7936() - s.method_7919();
    }
}

