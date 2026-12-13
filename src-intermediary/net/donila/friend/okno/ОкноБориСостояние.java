/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Meter;
import net.donila.friend.okno.ДелоСтрокой;
import net.minecraft.class_1799;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

public record ОкноБориСостояние(int боря, int x, int y, int z, float здоровье, float здоровьеИз, float сытость, float сытостьИз, float силы, float силыИз, String дело, class_1799 значок, int значокОсобый, class_1799 вРуке, class_1799 вЛевой, float солнце, float дождь, float гроза, float блоки, int вещи) implements class_8710
{
    public static final class_8710.class_9154<ОкноБориСостояние> TYPE = new class_8710.class_9154(McFriend.id("borya_window_state"));
    public static final class_9139<class_9129, ОкноБориСостояние> CODEC = class_9139.method_56437(ОкноБориСостояние::записать, ОкноБориСостояние::прочитать);

    public static ОкноБориСостояние из(BoryaEntity б) {
        Meter сыт = б.meters().get("сытость");
        Meter сил = б.meters().get("энергия");
        ДелоСтрокой.Дело дело = ДелоСтрокой.из(б);
        return new ОкноБориСостояние(б.method_5628(), б.method_31477(), б.method_31478(), б.method_31479(), б.method_6032(), б.method_6063(), сыт == null ? 0.0f : (float)сыт.value(), сыт == null ? 0.0f : (float)сыт.max(), сил == null ? 0.0f : (float)сил.value(), сил == null ? 0.0f : (float)сил.max(), дело.строка(), дело.значок(), дело.особый(), б.method_6047().method_7972(), б.method_6079().method_7972(), б.method_37908().method_8597().method_28528(б.method_37908().method_8532()), б.method_37908().method_8430(1.0f), б.method_37908().method_8478(1.0f), б.запасБлоков().доляВОкне(б), б.запасДерева().вещиВОкне() | б.запасЖелеза().вОкне());
    }

    private static void записать(class_9129 buf, ОкноБориСостояние с) {
        buf.method_10804(с.боря);
        buf.method_10804(с.x);
        buf.method_10804(с.y);
        buf.method_10804(с.z);
        buf.method_52941(с.здоровье);
        buf.method_52941(с.здоровьеИз);
        buf.method_52941(с.сытость);
        buf.method_52941(с.сытостьИз);
        buf.method_52941(с.силы);
        buf.method_52941(с.силыИз);
        buf.method_10814(с.дело);
        class_1799.field_49268.encode((Object)buf, (Object)с.значок);
        buf.method_52997(с.значокОсобый);
        class_1799.field_49268.encode((Object)buf, (Object)с.вРуке);
        class_1799.field_49268.encode((Object)buf, (Object)с.вЛевой);
        buf.method_52941(с.солнце);
        buf.method_52941(с.дождь);
        buf.method_52941(с.гроза);
        buf.method_52941(с.блоки);
        buf.method_10804(с.вещи);
    }

    private static ОкноБориСостояние прочитать(class_9129 buf) {
        return new ОкноБориСостояние(buf.method_10816(), buf.method_10816(), buf.method_10816(), buf.method_10816(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.method_19772(), (class_1799)class_1799.field_49268.decode((Object)buf), buf.readByte(), (class_1799)class_1799.field_49268.decode((Object)buf), (class_1799)class_1799.field_49268.decode((Object)buf), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.method_10816());
    }

    public class_8710.class_9154<? extends class_8710> method_56479() {
        return TYPE;
    }
}

