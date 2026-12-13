/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.okno;

import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.donila.friend.client.okno.ОкноБориScreen;
import net.donila.friend.okno.ОкноБориМир;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1920;
import net.minecraft.class_1944;
import net.minecraft.class_1959;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2378;
import net.minecraft.class_2540;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2804;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_3568;
import net.minecraft.class_3610;
import net.minecraft.class_4076;
import net.minecraft.class_6539;
import net.minecraft.class_7924;

@Environment(value=EnvType.CLIENT)
public final class МирКопия
implements class_1920 {
    public static final МирКопия ОН = new МирКопия();
    private final Long2ObjectOpenHashMap<Кусок> куски = new Long2ObjectOpenHashMap();
    final LongOpenHashSet грязные = new LongOpenHashSet();
    final LongArrayList убранные = new LongArrayList();
    private final Long2IntOpenHashMap верхи = new Long2IntOpenHashMap();
    private int боря = -1;
    private long последнийГде = Long.MIN_VALUE;
    private Кусок последний;

    private МирКопия() {
    }

    static void принять(ОкноБориМир м) {
        class_310 игра = class_310.method_1551();
        if (игра.field_1687 == null || !(игра.field_1755 instanceof ОкноБориScreen)) {
            return;
        }
        ОН.взять(м, (class_2378<class_1959>)игра.field_1687.method_30349().method_30530(class_7924.field_41236));
    }

    void взять(ОкноБориМир м, class_2378<class_1959> места) {
        if (м.боря() != this.боря) {
            this.очистить();
            this.боря = м.боря();
        }
        for (long где : м.убрать()) {
            if (this.куски.remove(где) == null) continue;
            this.убранные.add(где);
            this.грязные.remove(где);
            this.соседи(где);
        }
        Object object = м.куски().iterator();
        while (object.hasNext()) {
            ОкноБориМир.Кусок к = (ОкноБориМир.Кусок)object.next();
            class_2826 секция = new class_2826(места);
            try {
                секция.method_12258(new class_2540(Unpooled.wrappedBuffer((byte[])к.блоки())));
            }
            catch (RuntimeException e) {
                continue;
            }
            this.куски.put(к.где(), (Object)new Кусок(секция, МирКопия.слой(к.небо()), МирКопия.слой(к.свет())));
            this.грязные.add(к.где());
            this.соседи(к.где());
        }
        this.последнийГде = Long.MIN_VALUE;
        this.последний = null;
        this.верхи.clear();
    }

    private void соседи(long где) {
        for (class_2350 d : class_2350.values()) {
            long сосед = class_4076.method_18679((long)где, (class_2350)d);
            if (!this.куски.containsKey(сосед)) continue;
            this.грязные.add(сосед);
        }
    }

    private static class_2804 слой(byte[] б) {
        return б.length == 2048 ? new class_2804(б) : new class_2804(б.length > 0 ? б[0] & 0xF : 0);
    }

    void очистить() {
        this.убранные.addAll((LongCollection)this.куски.keySet());
        this.куски.clear();
        this.грязные.clear();
        this.боря = -1;
        this.верхи.clear();
        this.последнийГде = Long.MIN_VALUE;
        this.последний = null;
    }

    boolean есть(long где) {
        return this.куски.containsKey(где);
    }

    class_2826 секция(long где) {
        Кусок к = (Кусок)this.куски.get(где);
        return к == null ? null : к.блоки;
    }

    private Кусок кусок(int x, int y, int z) {
        long где = class_4076.method_18685((int)(x >> 4), (int)(y >> 4), (int)(z >> 4));
        if (где != this.последнийГде) {
            this.последний = (Кусок)this.куски.get(где);
            this.последнийГде = где;
        }
        return this.последний;
    }

    int верх(int x, int z) {
        long ключ = (long)x << 32 ^ (long)z & 0xFFFFFFFFL;
        if (this.верхи.containsKey(ключ)) {
            return this.верхи.get(ключ);
        }
        int sx = x >> 4;
        int sz = z >> 4;
        int низ = Integer.MAX_VALUE;
        int верх = Integer.MIN_VALUE;
        LongIterator longIterator = this.куски.keySet().iterator();
        while (longIterator.hasNext()) {
            long где = (Long)longIterator.next();
            if (class_4076.method_18686((long)где) != sx || class_4076.method_18690((long)где) != sz) continue;
            низ = Math.min(низ, class_4076.method_18689((long)где));
            верх = Math.max(верх, class_4076.method_18689((long)где));
        }
        int ответ = низ == Integer.MAX_VALUE ? Integer.MIN_VALUE : низ << 4;
        block1: for (int sy = верх; sy >= низ && низ != Integer.MAX_VALUE; --sy) {
            Кусок к = (Кусок)this.куски.get(class_4076.method_18685((int)sx, (int)sy, (int)sz));
            if (к == null) continue;
            for (int ly = 15; ly >= 0; --ly) {
                class_2680 блок = к.блоки.method_12254(x & 0xF, ly, z & 0xF);
                if (!блок.method_51366() && блок.method_26227().method_15769()) continue;
                ответ = (sy << 4) + ly + 1;
                break block1;
            }
        }
        this.верхи.put(ключ, ответ);
        return ответ;
    }

    class_1959 место(int x, int y, int z) {
        Кусок к = this.кусок(x, y, z);
        return к == null ? null : (class_1959)к.блоки.method_38293((x & 0xF) >> 2, (y & 0xF) >> 2, (z & 0xF) >> 2).comp_349();
    }

    public boolean есть(class_2338 p) {
        return this.кусок(p.method_10263(), p.method_10264(), p.method_10260()) != null;
    }

    public class_2680 method_8320(class_2338 p) {
        Кусок к = this.кусок(p.method_10263(), p.method_10264(), p.method_10260());
        return к == null ? class_2246.field_10124.method_9564() : к.блоки.method_12254(p.method_10263() & 0xF, p.method_10264() & 0xF, p.method_10260() & 0xF);
    }

    public class_3610 method_8316(class_2338 p) {
        return this.method_8320(p).method_26227();
    }

    public class_2586 method_8321(class_2338 p) {
        return null;
    }

    public int method_31605() {
        return 4096;
    }

    public int method_31607() {
        return -2048;
    }

    public float method_24852(class_2350 d, boolean тень) {
        if (!тень) {
            return 1.0f;
        }
        return switch (d) {
            default -> throw new MatchException(null, null);
            case class_2350.field_11033 -> 0.5f;
            case class_2350.field_11036 -> 1.0f;
            case class_2350.field_11043, class_2350.field_11035 -> 0.8f;
            case class_2350.field_11039, class_2350.field_11034 -> 0.6f;
        };
    }

    public class_3568 method_22336() {
        class_310 игра = class_310.method_1551();
        return игра.field_1687 != null ? игра.field_1687.method_22336() : null;
    }

    public int method_8314(class_1944 слой, class_2338 p) {
        Кусок к = this.кусок(p.method_10263(), p.method_10264(), p.method_10260());
        if (к == null) {
            return слой == class_1944.field_9284 ? 15 : 0;
        }
        return (слой == class_1944.field_9284 ? к.небо : к.свет).method_12139(p.method_10263() & 0xF, p.method_10264() & 0xF, p.method_10260() & 0xF);
    }

    public int method_22335(class_2338 p, int темнее) {
        return Math.max(this.method_8314(class_1944.field_9282, p), this.method_8314(class_1944.field_9284, p) - темнее);
    }

    public int method_23752(class_2338 p, class_6539 цвет) {
        int r = 0;
        int g = 0;
        int b = 0;
        int n = 0;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                class_1959 место = this.место(p.method_10263() + dx, p.method_10264(), p.method_10260() + dz);
                if (место == null) continue;
                int c = цвет.getColor(место, (double)(p.method_10263() + dx), (double)(p.method_10260() + dz));
                r += c >> 16 & 0xFF;
                g += c >> 8 & 0xFF;
                b += c & 0xFF;
                ++n;
            }
        }
        if (n == 0) {
            return 0xFFFFFF;
        }
        return r / n << 16 | g / n << 8 | b / n;
    }

    @Environment(value=EnvType.CLIENT)
    private record Кусок(class_2826 блоки, class_2804 небо, class_2804 свет) {
    }
}

