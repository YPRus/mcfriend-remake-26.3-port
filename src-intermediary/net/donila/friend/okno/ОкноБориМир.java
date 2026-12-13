/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9139;

public record ОкноБориМир(int боря, List<Кусок> куски, long[] убрать) implements class_8710
{
    public static final class_8710.class_9154<ОкноБориМир> TYPE = new class_8710.class_9154(McFriend.id("borya_window_world"));
    public static final class_9139<class_9129, ОкноБориМир> CODEC = class_9139.method_56437(ОкноБориМир::записать, ОкноБориМир::прочитать);

    private static void записать(class_9129 buf, ОкноБориМир м) {
        buf.method_10804(м.боря);
        buf.method_10804(м.куски.size());
        for (Кусок к : м.куски) {
            buf.method_52974(к.где);
            buf.method_10813(к.блоки);
            buf.method_10813(к.небо);
            buf.method_10813(к.свет);
        }
        buf.method_10804(м.убрать.length);
        for (Object где : (Object)м.убрать) {
            buf.method_52974((long)где);
        }
    }

    private static ОкноБориМир прочитать(class_9129 buf) {
        int боря = buf.method_10816();
        int сколько = buf.method_10816();
        ArrayList<Кусок> куски = new ArrayList<Кусок>(сколько);
        for (int i = 0; i < сколько; ++i) {
            куски.add(new Кусок(buf.readLong(), buf.method_10795(), buf.method_10795(), buf.method_10795()));
        }
        long[] убрать = new long[buf.method_10816()];
        for (int i = 0; i < убрать.length; ++i) {
            убрать[i] = buf.readLong();
        }
        return new ОкноБориМир(боря, куски, убрать);
    }

    public class_8710.class_9154<? extends class_8710> method_56479() {
        return TYPE;
    }

    public record Кусок(long где, byte[] блоки, byte[] небо, byte[] свет) {
    }
}

