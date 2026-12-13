/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.donila.friend.okno.МирВокругБори;
import net.donila.friend.okno.ОкноБориФигура;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1303;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1530;
import net.minecraft.class_1540;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_238;
import net.minecraft.class_2680;
import net.minecraft.class_2945;
import net.minecraft.class_2960;
import net.minecraft.class_7923;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9135;
import net.minecraft.class_9139;

public record ОкноБориСущества(List<Существо> кто) implements class_8710
{
    public static final class_8710.class_9154<ОкноБориСущества> TYPE = new class_8710.class_9154(McFriend.id("borya_window_beings"));
    public static final class_9139<class_9129, ОкноБориСущества> CODEC = class_9139.method_56437(ОкноБориСущества::записать, ОкноБориСущества::прочитать);
    public static final double ВОКРУГ = 30.0;
    public static final int НЕ_БОЛЬШЕ = 48;
    private static final int КОНЕЦ = 255;

    public static ОкноБориСущества из(BoryaEntity боря) {
        class_238 где = боря.method_5829().method_1014(30.0);
        List рядом = боря.method_37908().method_8333((class_1297)боря, где, e -> !e.method_31481() && !e.method_7325() && e.method_5864() != class_1299.field_33456 && e.method_5864() != class_1299.field_42623 && e.method_5864() != class_1299.field_6083 && МирВокругБори.видноБоре(боря, e.method_23317(), e.method_23318() + 0.1, e.method_23321()));
        рядом.sort(Comparator.comparingInt(e -> e instanceof class_1309 ? 0 : 1).thenComparingDouble(arg_0 -> ((BoryaEntity)боря).method_5858(arg_0)));
        ArrayList<Существо> кто = new ArrayList<Существо>();
        for (class_1297 e2 : рядом.subList(0, Math.min(48, рядом.size()))) {
            кто.add(ОкноБориСущества.снять(e2));
        }
        return new ОкноБориСущества(кто);
    }

    static Существо снять(class_1297 e) {
        if (!(e instanceof class_1309)) {
            ArrayList числа = new ArrayList();
            for (class_2945.class_2946<?> ч : ((SynchedEntityDataAccess)e.method_5841()).mcfriend$все()) {
                if (ч == null) continue;
                числа.add(ч.method_46359());
            }
            ArrayList<class_1799> пусто = new ArrayList<class_1799>(ОкноБориФигура.МЕСТА.size());
            for (int i = 0; i < ОкноБориФигура.МЕСТА.size(); ++i) {
                пусто.add(class_1799.field_8037);
            }
            return new Существо(e.method_5628(), class_7923.field_41177.method_10221((Object)e.method_5864()), e.method_23317(), e.method_23318(), e.method_23321(), e.method_36454(), e.method_36455(), e.method_36454(), e.method_36454(), e.field_6012, числа, пусто, 0.0f, true, 0, 0, null, ОкноБориСущества.особое(e));
        }
        class_1309 живое = (class_1309)e;
        return ОкноБориСущества.снятьЖивое(живое);
    }

    static int особое(class_1297 e) {
        if (e instanceof class_1540) {
            class_1540 падает = (class_1540)e;
            return class_2248.method_9507((class_2680)падает.method_6962());
        }
        if (e instanceof class_1530) {
            class_1530 висит = (class_1530)e;
            return висит.method_5735().method_10146();
        }
        if (e instanceof class_1303) {
            class_1303 шарик = (class_1303)e;
            return шарик.method_5919();
        }
        return 0;
    }

    static Существо снятьЖивое(class_1309 e) {
        GameProfile gameProfile;
        ArrayList числа = new ArrayList();
        for (class_2945.class_2946<?> ч : ((SynchedEntityDataAccess)e.method_5841()).mcfriend$все()) {
            if (ч == null) continue;
            числа.add(ч.method_46359());
        }
        ArrayList<class_1799> вещи = new ArrayList<class_1799>(ОкноБориФигура.МЕСТА.size());
        for (class_1304 место : ОкноБориФигура.МЕСТА) {
            вещи.add(e.method_6118(место).method_7972());
        }
        int n = e.method_5628();
        class_2960 class_29602 = class_7923.field_41177.method_10221((Object)e.method_5864());
        double d = e.method_23317();
        double d2 = e.method_23318();
        double d3 = e.method_23321();
        float f = e.method_36454();
        float f2 = e.method_36455();
        float f3 = e.field_6283;
        float f4 = e.field_6241;
        int n2 = e.field_6012;
        float f5 = e.field_6251;
        boolean bl = e.field_6266 != class_1268.field_5810;
        int n3 = e.field_6235;
        int n4 = e.field_6213;
        if (e instanceof class_1657) {
            class_1657 игрок = (class_1657)e;
            gameProfile = игрок.method_7334();
        } else {
            gameProfile = null;
        }
        return new Существо(n, class_29602, d, d2, d3, f, f2, f3, f4, n2, числа, вещи, f5, bl, n3, n4, gameProfile, 0);
    }

    private static void записать(class_9129 buf, ОкноБориСущества с) {
        buf.method_10804(с.кто.size());
        for (Существо к : с.кто) {
            buf.method_10804(к.номер);
            buf.method_10812(к.вид);
            buf.method_52940(к.x);
            buf.method_52940(к.y);
            buf.method_52940(к.z);
            buf.method_52941(к.поворот);
            buf.method_52941(к.наклон);
            buf.method_52941(к.тело);
            buf.method_52941(к.голова);
            buf.method_10804(к.тик);
            for (class_2945.class_7834<?> ч : к.числа) {
                ч.method_46361(buf);
            }
            buf.method_52997(255);
            for (class_1799 вещь : к.вещи) {
                class_1799.field_49268.encode((Object)buf, (Object)вещь);
            }
            buf.method_52941(к.замах);
            buf.method_52964(к.правой);
            buf.method_10804(к.боль);
            buf.method_10804(к.смерть);
            buf.method_52964(к.профиль != null);
            if (к.профиль != null) {
                class_9135.field_49679.encode((Object)buf, (Object)к.профиль);
            }
            buf.method_10804(к.особое);
        }
    }

    private static ОкноБориСущества прочитать(class_9129 buf) {
        int сколько = buf.method_10816();
        ArrayList<Существо> кто = new ArrayList<Существо>(сколько);
        for (int n = 0; n < сколько; ++n) {
            int номер = buf.method_10816();
            class_2960 вид = buf.method_10810();
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            float поворот = buf.readFloat();
            float наклон = buf.readFloat();
            float тело = buf.readFloat();
            float голова = buf.readFloat();
            int тик = buf.method_10816();
            ArrayList числа = new ArrayList();
            short номерЧисла = buf.readUnsignedByte();
            while (номерЧисла != 255) {
                числа.add(class_2945.class_7834.method_46362((class_9129)buf, (int)номерЧисла));
                номерЧисла = buf.readUnsignedByte();
            }
            ArrayList<class_1799> вещи = new ArrayList<class_1799>(ОкноБориФигура.МЕСТА.size());
            for (int i = 0; i < ОкноБориФигура.МЕСТА.size(); ++i) {
                вещи.add((class_1799)class_1799.field_49268.decode((Object)buf));
            }
            float замах = buf.readFloat();
            boolean правой = buf.readBoolean();
            int боль = buf.method_10816();
            int смерть = buf.method_10816();
            GameProfile профиль = buf.readBoolean() ? (GameProfile)class_9135.field_49679.decode((Object)buf) : null;
            int особое = buf.method_10816();
            кто.add(new Существо(номер, вид, x, y, z, поворот, наклон, тело, голова, тик, числа, вещи, замах, правой, боль, смерть, профиль, особое));
        }
        return new ОкноБориСущества(кто);
    }

    public class_8710.class_9154<? extends class_8710> method_56479() {
        return TYPE;
    }

    public record Существо(int номер, class_2960 вид, double x, double y, double z, float поворот, float наклон, float тело, float голова, int тик, List<class_2945.class_7834<?>> числа, List<class_1799> вещи, float замах, boolean правой, int боль, int смерть, GameProfile профиль, int особое) {
    }
}

