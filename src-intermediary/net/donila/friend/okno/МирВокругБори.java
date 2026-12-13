/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import io.netty.buffer.Unpooled;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.okno.ОкноБориМир;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2374;
import net.minecraft.class_2540;
import net.minecraft.class_2680;
import net.minecraft.class_2804;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_3562;
import net.minecraft.class_4076;
import net.minecraft.class_5321;

public final class МирВокругБори {
    public static final int ВОКРУГ = 2;
    public static final int ВВЕРХ_ВНИЗ = 1;
    static final int ПРЕДЕЛ = 700000;
    static final long ЗАЛИВАТЬ_РАЗ_В = 20L;
    static final Map<Integer, Видно> ВИДНО = new HashMap<Integer, Видно>();
    static final int ДОЛИТЬ_ДО = 32768;

    private МирВокругБори() {
    }

    public static boolean видноБоре(BoryaEntity боря, double x, double y, double z) {
        Видно в = ВИДНО.get(боря.method_5628());
        return в == null || в.виден(class_3532.method_15357((double)x), class_3532.method_15357((double)y), class_3532.method_15357((double)z), false);
    }

    static boolean открыт(class_3218 мир, class_2680 что, class_2338 где) {
        return что.method_26215() || !что.method_26227().method_15769() || !что.method_26216((class_1922)мир, где);
    }

    static Видно залить(class_3218 мир, BoryaEntity боря, int sx, int sy, int sz) {
        int x0 = sx - 2 << 4;
        int y0 = sy - 1 << 4;
        int z0 = sz - 2 << 4;
        Видно в = new Видно(x0, y0, z0, 80, 48);
        class_2826[] секции = new class_2826[75];
        for (int dx = 0; dx <= 4; ++dx) {
            for (int dz = 0; dz <= 4; ++dz) {
                class_2818 чанк = мир.method_14178().method_21730(sx - 2 + dx, sz - 2 + dz);
                for (int dy = 0; dy <= 2; ++dy) {
                    int y = sy - 1 + dy;
                    if (чанк == null || y < мир.method_32891() || y >= мир.method_31597()) continue;
                    секции[(dx * 3 + dy) * 5 + dz] = чанк.method_38259(чанк.method_31603(y));
                }
            }
        }
        int[] очередь = new int[в.шир * в.выс * в.шир];
        int голова = 0;
        int хвост = 0;
        class_2338.class_2339 p = new class_2338.class_2339();
        for (class_2338 с : List.of(боря.method_24515(), class_2338.method_49638((class_2374)боря.method_33571()))) {
            int i = в.где(с.method_10263(), с.method_10264(), с.method_10260());
            if (i < 0 || в.залито.get(i)) continue;
            в.залито.set(i);
            очередь[хвост++] = i;
        }
        int[][] стороны = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
        while (голова < хвост) {
            int i = очередь[голова++];
            int dz = i % в.шир;
            int dy = i / в.шир % в.выс;
            int dx = i / (в.шир * в.выс);
            for (int[] ст : стороны) {
                class_2680 что;
                class_2826 секция;
                int j;
                int nx = dx + ст[0];
                int ny = dy + ст[1];
                int nz = dz + ст[2];
                if (nx < 0 || ny < 0 || nz < 0 || nx >= в.шир || ny >= в.выс || nz >= в.шир || в.залито.get(j = (nx * в.выс + ny) * в.шир + nz) || (секция = секции[((nx >> 4) * 3 + (ny >> 4)) * 5 + (nz >> 4)]) == null || !МирВокругБори.открыт(мир, что = секция.method_12254(nx & 0xF, ny & 0xF, nz & 0xF), (class_2338)p.method_10103(x0 + nx, y0 + ny, z0 + nz))) continue;
                в.залито.set(j);
                очередь[хвост++] = j;
            }
        }
        return в;
    }

    static boolean долить(class_3218 мир, Видно в, class_4076 sp) {
        class_2338.class_2339 p = new class_2338.class_2339();
        class_2338.class_2339 q = new class_2338.class_2339();
        ArrayDeque<int[]> очередь = new ArrayDeque<int[]>();
        int долито = 0;
        for (int y = 0; y < 16; ++y) {
            for (int z = 0; z < 16; ++z) {
                for (int x = 0; x < 16; ++x) {
                    class_2680 что;
                    int bz;
                    int by;
                    int bx = sp.method_19527() + x;
                    int i = в.где(bx, by = sp.method_19528() + y, bz = sp.method_19529() + z);
                    if (i < 0 || в.залито.get(i) || !МирВокругБори.уЗалитого(в, bx, by, bz) || (что = МирВокругБори.состояние(мир, q, bx, by, bz)) == null || !МирВокругБори.открыт(мир, что, (class_2338)p.method_10103(bx, by, bz))) continue;
                    в.залито.set(i);
                    очередь.add(new int[]{bx, by, bz});
                    ++долито;
                }
            }
        }
        int[][] стороны = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
        while (!очередь.isEmpty() && долито < 32768) {
            int[] к = (int[])очередь.poll();
            for (int[] ст : стороны) {
                class_2680 что;
                int nx = к[0] + ст[0];
                int ny = к[1] + ст[1];
                int nz = к[2] + ст[2];
                int j = в.где(nx, ny, nz);
                if (j < 0 || в.залито.get(j) || (что = МирВокругБори.состояние(мир, q, nx, ny, nz)) == null || !МирВокругБори.открыт(мир, что, (class_2338)p.method_10103(nx, ny, nz))) continue;
                в.залито.set(j);
                очередь.add(new int[]{nx, ny, nz});
                ++долито;
            }
        }
        return долито > 0;
    }

    private static boolean уЗалитого(Видно в, int x, int y, int z) {
        return в.залит(x + 1, y, z) || в.залит(x - 1, y, z) || в.залит(x, y + 1, z) || в.залит(x, y - 1, z) || в.залит(x, y, z + 1) || в.залит(x, y, z - 1);
    }

    private static class_2680 состояние(class_3218 мир, class_2338.class_2339 q, int x, int y, int z) {
        if (y < мир.method_31607() || y >= мир.method_31600()) {
            return null;
        }
        class_2818 чанк = мир.method_14178().method_21730(x >> 4, z >> 4);
        return чанк == null ? null : чанк.method_8320((class_2338)q.method_10103(x, y, z));
    }

    static class_2826 скрыть(class_3218 мир, class_2826 было, class_4076 sp, Видно в) {
        class_2826 стало = null;
        class_2338.class_2339 p = new class_2338.class_2339();
        class_2680 камень = class_2246.field_10340.method_9564();
        class_2680 сланец = class_2246.field_28888.method_9564();
        for (int y = 0; y < 16; ++y) {
            int by = sp.method_19528() + y;
            class_2680 вместо = by < 0 ? сланец : камень;
            for (int z = 0; z < 16; ++z) {
                for (int x = 0; x < 16; ++x) {
                    class_2680 что = было.method_12254(x, y, z);
                    int bx = sp.method_19527() + x;
                    int bz = sp.method_19529() + z;
                    if (что == вместо || в.виден(bx, by, bz, МирВокругБори.открыт(мир, что, (class_2338)p.method_10103(bx, by, bz)))) continue;
                    if (стало == null) {
                        стало = new class_2826(МирВокругБори.своя((class_2841<class_2680>)было.method_12265()), было.method_38294());
                    }
                    стало.method_12256(x, y, z, вместо, false);
                }
            }
        }
        if (стало == null) {
            return было;
        }
        стало.method_12253();
        return стало;
    }

    private static class_2841<class_2680> своя(class_2841<class_2680> было) {
        class_2540 buf = new class_2540(Unpooled.buffer((int)было.method_12327()));
        было.method_12325(buf);
        class_2841 стало = было.method_44350();
        стало.method_12326(buf);
        return стало;
    }

    public static ОкноБориМир что(Послано было, BoryaEntity боря) {
        long[] убрать;
        boolean залил;
        class_1937 class_19372 = боря.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return null;
        }
        class_3218 мир = (class_3218)class_19372;
        if (было.боря != боря.method_5628() || было.мир != мир.method_27983()) {
            было.куски.clear();
            было.боря = боря.method_5628();
            было.мир = мир.method_27983();
        }
        int sx = class_4076.method_18675((int)боря.method_31477());
        int sy = class_4076.method_18675((int)боря.method_31478());
        int sz = class_4076.method_18675((int)боря.method_31479());
        long сейчас = мир.method_8510();
        long стоит = боря.method_24515().method_10063();
        boolean bl = залил = было.видно == null || было.видноГде != стоит || сейчас - было.видноВ >= 20L || сейчас < было.видноВ;
        if (залил) {
            было.видно = МирВокругБори.залить(мир, боря, sx, sy, sz);
            было.видноГде = стоит;
            было.видноВ = сейчас;
            ++было.видноНомер;
            ВИДНО.put(боря.method_5628(), было.видно);
        }
        HashMap<Long, ОкноБориМир.Кусок> сырые = new HashMap<Long, ОкноБориМир.Кусок>();
        boolean долил = false;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                class_2818 чанк = мир.method_14178().method_21730(sx + dx, sz + dz);
                if (чанк == null) continue;
                for (int dy = -1; dy <= 1; ++dy) {
                    int y = sy + dy;
                    if (y < мир.method_32891() || y >= мир.method_31597()) continue;
                    long где2 = class_4076.method_18685((int)(sx + dx), (int)y, (int)(sz + dz));
                    ОкноБориМир.Кусок как = МирВокругБори.снять(мир, где2, чанк.method_38259(чанк.method_31603(y)));
                    сырые.put(где2, как);
                    Снимок прежний = было.снимки.get(где2);
                    if (залил || было.видно == null || прежний == null || прежний.сырой() == МирВокругБори.отпечаток(как)) continue;
                    долил |= МирВокругБори.долить(мир, было.видно, class_4076.method_18677((long)где2));
                }
            }
        }
        if (долил) {
            ++было.видноНомер;
        }
        HashSet<Long> нужны = new HashSet<Long>();
        ArrayList<ОкноБориМир.Кусок> куски = new ArrayList<ОкноБориМир.Кусок>();
        int размер = 0;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                class_2818 чанк = мир.method_14178().method_21730(sx + dx, sz + dz);
                if (чанк == null) continue;
                for (int dy = -1; dy <= 1; ++dy) {
                    int y = sy + dy;
                    if (y < мир.method_32891() || y >= мир.method_31597()) continue;
                    long где3 = class_4076.method_18685((int)(sx + dx), (int)y, (int)(sz + dz));
                    нужны.add(где3);
                    ОкноБориМир.Кусок к = МирВокругБори.снятьДляОкна(мир, чанк, где3, было, (ОкноБориМир.Кусок)сырые.get(где3));
                    int отпечаток = МирВокругБори.отпечаток(к);
                    Integer прежний = было.куски.get(где3);
                    if (прежний != null && прежний == отпечаток) continue;
                    int вес = к.блоки().length + к.небо().length + к.свет().length + 16;
                    if (!куски.isEmpty() && размер + вес > 700000) continue;
                    куски.add(к);
                    размер += вес;
                    было.куски.put(где3, отпечаток);
                }
            }
        }
        for (long где4 : убрать = было.куски.keySet().stream().filter(где -> !нужны.contains(где)).mapToLong(Long::longValue).toArray()) {
            было.куски.remove(где4);
            было.снимки.remove(где4);
        }
        return куски.isEmpty() && убрать.length == 0 ? null : new ОкноБориМир(боря.method_5628(), куски, убрать);
    }

    static ОкноБориМир.Кусок снятьДляОкна(class_3218 мир, class_2818 чанк, long где, Послано было) {
        return МирВокругБори.снятьДляОкна(мир, чанк, где, было, null);
    }

    static ОкноБориМир.Кусок снятьДляОкна(class_3218 мир, class_2818 чанк, long где, Послано было, ОкноБориМир.Кусок уже) {
        class_2826 секция = чанк.method_38259(чанк.method_31603(class_4076.method_18689((long)где)));
        ОкноБориМир.Кусок как = уже != null ? уже : МирВокругБори.снять(мир, где, секция);
        int сырой = МирВокругБори.отпечаток(как);
        Снимок прежний = было.снимки.get(где);
        if (прежний != null && прежний.сырой() == сырой && прежний.заливка() == было.видноНомер) {
            return прежний.кусок();
        }
        class_2826 скрытый = было.видно == null ? секция : МирВокругБори.скрыть(мир, секция, class_4076.method_18677((long)где), было.видно);
        ОкноБориМир.Кусок вОкно = скрытый == секция ? как : МирВокругБори.снять(мир, где, скрытый);
        было.снимки.put(где, new Снимок(сырой, было.видноНомер, вОкно));
        return вОкно;
    }

    public static ОкноБориМир.Кусок снять(class_3218 мир, class_2818 чанк, long где) {
        return МирВокругБори.снять(мир, где, чанк.method_38259(чанк.method_31603(class_4076.method_18689((long)где))));
    }

    static ОкноБориМир.Кусок снять(class_3218 мир, long где, class_2826 секция) {
        class_2540 buf = new class_2540(Unpooled.buffer((int)секция.method_12260()));
        секция.method_12257(buf);
        byte[] блоки = new byte[buf.readableBytes()];
        buf.method_52979(блоки);
        class_4076 sp = class_4076.method_18677((long)где);
        return new ОкноБориМир.Кусок(где, блоки, МирВокругБори.свет(мир, class_1944.field_9284, sp), МирВокругБори.свет(мир, class_1944.field_9282, sp));
    }

    static byte[] свет(class_3218 мир, class_1944 слой, class_4076 sp) {
        byte[] байты;
        class_3562 слушатель = мир.method_22336().method_15562(слой);
        class_2804 данные = слушатель.method_15544(sp);
        if (данные != null) {
            if (данные.method_51380()) {
                return new byte[]{(byte)данные.method_12139(0, 0, 0)};
            }
            байты = данные.method_12144().method_12137();
        } else {
            if (слой == class_1944.field_9282) {
                return new byte[]{0};
            }
            байты = new byte[2048];
            class_2338.class_2339 p = new class_2338.class_2339();
            for (int z = 0; z < 16; ++z) {
                for (int x = 0; x < 16; ++x) {
                    int v = слушатель.method_15543((class_2338)p.method_10103(sp.method_19527() + x, sp.method_19528(), sp.method_19529() + z));
                    for (int y = 0; y < 16; ++y) {
                        МирВокругБори.положить(байты, x, y, z, v);
                    }
                }
            }
        }
        byte первый = байты[0];
        if ((первый & 0xF) == (первый >> 4 & 0xF)) {
            for (byte b : байты) {
                if (b == первый) continue;
                return байты;
            }
            return new byte[]{(byte)(первый & 0xF)};
        }
        return байты;
    }

    static void положить(byte[] байты, int x, int y, int z, int v) {
        int i = y << 8 | z << 4 | x;
        int сдвиг = (i & 1) << 2;
        байты[i >> 1] = (byte)(байты[i >> 1] & ~(15 << сдвиг) | (v & 0xF) << сдвиг);
    }

    static int отпечаток(ОкноБориМир.Кусок к) {
        return (Arrays.hashCode(к.блоки()) * 31 + Arrays.hashCode(к.небо())) * 31 + Arrays.hashCode(к.свет());
    }

    static final class Видно {
        final int x0;
        final int y0;
        final int z0;
        final int шир;
        final int выс;
        final BitSet залито;

        Видно(int x0, int y0, int z0, int шир, int выс) {
            this.x0 = x0;
            this.y0 = y0;
            this.z0 = z0;
            this.шир = шир;
            this.выс = выс;
            this.залито = new BitSet(шир * выс * шир);
        }

        int где(int x, int y, int z) {
            int dx = x - this.x0;
            int dy = y - this.y0;
            int dz = z - this.z0;
            return dx < 0 || dy < 0 || dz < 0 || dx >= this.шир || dy >= this.выс || dz >= this.шир ? -1 : (dx * this.выс + dy) * this.шир + dz;
        }

        boolean залит(int x, int y, int z) {
            int i = this.где(x, y, z);
            return i >= 0 && this.залито.get(i);
        }

        boolean виден(int x, int y, int z, boolean открыт) {
            if (this.залит(x, y, z)) {
                return true;
            }
            return !открыт && (this.залит(x + 1, y, z) || this.залит(x - 1, y, z) || this.залит(x, y + 1, z) || this.залит(x, y - 1, z) || this.залит(x, y, z + 1) || this.залит(x, y, z - 1));
        }
    }

    public static final class Послано {
        int боря = -1;
        class_5321<class_1937> мир;
        final Map<Long, Integer> куски = new HashMap<Long, Integer>();
        Видно видно;
        long видноГде = Long.MIN_VALUE;
        long видноВ = Long.MIN_VALUE;
        int видноНомер;
        final Map<Long, Снимок> снимки = new HashMap<Long, Снимок>();
    }

    record Снимок(int сырой, int заливка, ОкноБориМир.Кусок кусок) {
    }
}

