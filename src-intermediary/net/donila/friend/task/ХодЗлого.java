/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Set;
import net.donila.friend.diary.Where;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2902;
import net.minecraft.class_3218;

public final class ХодЗлого {
    static final int ДАЛЬ = 24;
    static final int КЛЕТОК = 8000;
    public static final int КАМНЯ = 2;
    private final Long2IntOpenHashMap шаги = new Long2IntOpenHashMap();
    private boolean общий;
    private LongOpenHashSet столбцы;

    private ХодЗлого() {
        this.шаги.defaultReturnValue(-1);
    }

    static boolean открыта(class_3218 мир, class_2338 к) {
        return мир.method_8477(к) && мир.method_8320(к).method_26220((class_1922)мир, к).method_1110();
    }

    public static ХодЗлого от(class_3218 мир, class_2338 откуда, class_2338 боря) {
        ХодЗлого ход = new ХодЗлого();
        LongArrayFIFOQueue очередь = new LongArrayFIFOQueue();
        class_2338.class_2339 к = new class_2338.class_2339();
        long ноги = боря.method_10063();
        long голова = боря.method_10084().method_10063();
        for (int dy = 0; dy <= 1; ++dy) {
            к.method_10103(откуда.method_10263(), откуда.method_10264() + dy, откуда.method_10260());
            if (!ХодЗлого.открыта(мир, (class_2338)к) || !ХодЗлого.подКрышей(мир, (class_2338)к)) continue;
            ход.шаги.put(к.method_10063(), 0);
            очередь.enqueue(к.method_10063());
        }
        while (!очередь.isEmpty() && ход.шаги.size() < 8000) {
            long тут = очередь.dequeueLong();
            int шагов = ход.шаги.get(тут);
            int x = class_2338.method_10061((long)тут);
            int y = class_2338.method_10071((long)тут);
            int z = class_2338.method_10083((long)тут);
            if (тут == ноги || тут == голова) {
                ход.общий = true;
            }
            for (class_2350 d : class_2350.values()) {
                long туда;
                int nx = x + d.method_10148();
                int ny = y + d.method_10164();
                int nz = z + d.method_10165();
                if (Math.abs(nx - откуда.method_10263()) > 24 || Math.abs(ny - откуда.method_10264()) > 24 || Math.abs(nz - откуда.method_10260()) > 24 || ход.шаги.containsKey(туда = class_2338.method_10064((int)nx, (int)ny, (int)nz))) continue;
                к.method_10103(nx, ny, nz);
                if (!ХодЗлого.открыта(мир, (class_2338)к) || !ХодЗлого.подКрышей(мир, (class_2338)к)) continue;
                ход.шаги.put(туда, шагов + 1);
                очередь.enqueue(туда);
            }
        }
        return ход;
    }

    private static boolean подКрышей(class_3218 мир, class_2338 к) {
        return к.method_10264() < мир.method_8624(class_2902.class_2903.field_13203, к.method_10263(), к.method_10260()) || к.method_10264() < Where.рельеф(мир, к.method_10263(), к.method_10260(), class_2902.class_2903.field_13195);
    }

    public boolean пуст() {
        return this.шаги.isEmpty();
    }

    public int клеток() {
        return this.шаги.size();
    }

    public boolean общий() {
        return this.общий;
    }

    public boolean есть(class_2338 к) {
        return this.шаги.containsKey(к.method_10063());
    }

    public double доХода(int x, int z) {
        if (this.столбцы == null) {
            this.столбцы = new LongOpenHashSet();
            LongIterator longIterator = this.шаги.keySet().iterator();
            while (longIterator.hasNext()) {
                long к = (Long)longIterator.next();
                this.столбцы.add((long)class_2338.method_10061((long)к) << 32 | (long)class_2338.method_10083((long)к) & 0xFFFFFFFFL);
            }
        }
        double ближе = Double.MAX_VALUE;
        LongIterator longIterator = this.столбцы.iterator();
        while (longIterator.hasNext()) {
            long с = (Long)longIterator.next();
            double dx = (int)(с >> 32) - x;
            double dz = (int)с - z;
            ближе = Math.min(ближе, dx * dx + dz * dz);
        }
        return Math.sqrt(ближе);
    }

    public double доКлетки(int x, int y, int z) {
        double ближе = Double.MAX_VALUE;
        LongIterator все = this.шаги.keySet().iterator();
        while (все.hasNext()) {
            long к = все.nextLong();
            double dx = class_2338.method_10061((long)к) - x;
            double dy = class_2338.method_10071((long)к) - y;
            double dz = class_2338.method_10083((long)к) - z;
            ближе = Math.min(ближе, dx * dx + dy * dy + dz * dz);
        }
        return Math.sqrt(ближе);
    }

    public int шагов(class_2338 к) {
        return this.шаги.get(к.method_10063());
    }

    public void стенки(class_3218 мир, int камня, Set<class_2338> куда) {
        Long2IntOpenHashMap слой = new Long2IntOpenHashMap();
        слой.defaultReturnValue(-1);
        LongArrayFIFOQueue очередь = new LongArrayFIFOQueue();
        class_2338.class_2339 к = new class_2338.class_2339();
        LongIterator longIterator = this.шаги.keySet().iterator();
        while (longIterator.hasNext()) {
            long клетка = (Long)longIterator.next();
            очередь.enqueue(клетка);
            слой.put(клетка, 0);
        }
        while (!очередь.isEmpty()) {
            long тут = очередь.dequeueLong();
            int глубина = слой.get(тут);
            if (глубина >= камня) continue;
            int x = class_2338.method_10061((long)тут);
            int y = class_2338.method_10071((long)тут);
            int z = class_2338.method_10083((long)тут);
            for (class_2350 d : class_2350.values()) {
                long туда = class_2338.method_10064((int)(x + d.method_10148()), (int)(y + d.method_10164()), (int)(z + d.method_10165()));
                if (слой.containsKey(туда)) continue;
                к.method_10103(x + d.method_10148(), y + d.method_10164(), z + d.method_10165());
                if (ХодЗлого.открыта(мир, (class_2338)к)) continue;
                слой.put(туда, глубина + 1);
                очередь.enqueue(туда);
                куда.add(к.method_10062());
            }
        }
    }
}

