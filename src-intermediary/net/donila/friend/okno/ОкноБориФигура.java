/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_2350;
import net.minecraft.class_2945;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

public record ОкноБориФигура(int боря, double x, double y, double z, int тик, List<class_2945.class_7834<?>> числа, List<class_1799> вещи, float замах, boolean правой, int боль, int смерть, float плавает, boolean вВоде, int тянет, int кровать, float поворот, float наклон, float тело, float голова) implements class_8710
{
    public static final class_8710.class_9154<ОкноБориФигура> TYPE = new class_8710.class_9154(McFriend.id("borya_window_figure"));
    public static final class_9139<class_9129, ОкноБориФигура> CODEC = class_9139.method_56437(ОкноБориФигура::записать, ОкноБориФигура::прочитать);
    public static final List<class_1304> МЕСТА = List.of(class_1304.field_6173, class_1304.field_6171, class_1304.field_6166, class_1304.field_6172, class_1304.field_6174, class_1304.field_6169);
    private static final int КОНЕЦ = 255;

    public static ОкноБориФигура из(BoryaEntity б) {
        ArrayList числа = new ArrayList();
        for (class_2945.class_2946<?> ч : ((SynchedEntityDataAccess)б.method_5841()).mcfriend$все()) {
            if (ч == null) continue;
            числа.add(ч.method_46359());
        }
        ArrayList<class_1799> вещи = new ArrayList<class_1799>(МЕСТА.size());
        for (class_1304 место : МЕСТА) {
            вещи.add(б.method_6118(место).method_7972());
        }
        class_2350 кровать = б.method_18401();
        return new ОкноБориФигура(б.method_5628(), б.method_23317(), б.method_23318(), б.method_23321(), б.field_6012, числа, вещи, б.field_6251, б.field_6266 != class_1268.field_5810, б.field_6235, б.field_6213, б.method_6024(1.0f), б.method_5799(), б.method_6014(), кровать == null ? -1 : кровать.method_10161(), б.method_36454(), б.method_36455(), б.field_6283, б.field_6241);
    }

    private static void записать(class_9129 buf, ОкноБориФигура ф) {
        buf.method_10804(ф.боря);
        buf.method_52940(ф.x);
        buf.method_52940(ф.y);
        buf.method_52940(ф.z);
        buf.method_10804(ф.тик);
        for (class_2945.class_7834<?> ч : ф.числа) {
            ч.method_46361(buf);
        }
        buf.method_52997(255);
        for (class_1799 вещь : ф.вещи) {
            class_1799.field_49268.encode((Object)buf, (Object)вещь);
        }
        buf.method_52941(ф.замах);
        buf.method_52964(ф.правой);
        buf.method_10804(ф.боль);
        buf.method_10804(ф.смерть);
        buf.method_52941(ф.плавает);
        buf.method_52964(ф.вВоде);
        buf.method_10804(ф.тянет);
        buf.method_52997(ф.кровать + 1);
        buf.method_52941(ф.поворот);
        buf.method_52941(ф.наклон);
        buf.method_52941(ф.тело);
        buf.method_52941(ф.голова);
    }

    private static ОкноБориФигура прочитать(class_9129 buf) {
        int боря = buf.method_10816();
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        int тик = buf.method_10816();
        ArrayList числа = new ArrayList();
        short номер = buf.readUnsignedByte();
        while (номер != 255) {
            числа.add(class_2945.class_7834.method_46362((class_9129)buf, (int)номер));
            номер = buf.readUnsignedByte();
        }
        ArrayList<class_1799> вещи = new ArrayList<class_1799>(МЕСТА.size());
        for (int i = 0; i < МЕСТА.size(); ++i) {
            вещи.add((class_1799)class_1799.field_49268.decode((Object)buf));
        }
        float замах = buf.readFloat();
        boolean правой = buf.readBoolean();
        int боль = buf.method_10816();
        int смерть = buf.method_10816();
        float плавает = buf.readFloat();
        boolean вВоде = buf.readBoolean();
        int тянет = buf.method_10816();
        int кровать = buf.readByte() - 1;
        float поворот = buf.readFloat();
        float наклон = buf.readFloat();
        float тело = buf.readFloat();
        float голова = buf.readFloat();
        return new ОкноБориФигура(боря, x, y, z, тик, числа, вещи, замах, правой, боль, смерть, плавает, вВоде, тянет, кровать, поворот, наклон, тело, голова);
    }

    public class_8710.class_9154<? extends class_8710> method_56479() {
        return TYPE;
    }
}

