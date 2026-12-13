/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.СвояШахта;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3481;
import net.minecraft.class_3486;

final class Трасса {
    static final int КОРОБКА = 40;
    static final int ПОВОРОТ = 300;
    static final int ПОДЛОЖИТЬ = 30;
    static final int ПЛОЩАДКА = 30;
    static final int ПЕЩЕРА = 30;
    static final int ВЕС = 110;
    static final int УЗЛОВ = 120000;
    private static final int[][] СТОРОНЫ = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
    private static final int НЕЛЬЗЯ = -1;
    private final class_3218 мир;
    private final BoryaEntity who;
    private final СвояШахта шахта;
    private final class_2338 старт;
    private final int цельY;
    private final Heat жар;
    private final Placed твоё;
    private final PriorityQueue<Узел> очередь = new PriorityQueue();
    private final Map<Long, Integer> лучшее = new HashMap<Long, Integer>();
    private final Map<Long, Long> откуда = new HashMap<Long, Long>();
    private final Map<Long, Integer> колонки = new HashMap<Long, Integer>();
    private final class_2338.class_2339 клетка = new class_2338.class_2339();
    private int номер;
    private int узлов;
    private boolean готово;
    private List<class_2338> путь;
    private long глубокий = -1L;
    private int глубокийY;
    private boolean доЦели;

    Трасса(class_3218 мир, BoryaEntity who, СвояШахта шахта, class_2338 старт, int напр, int цельY) {
        this.мир = мир;
        this.who = who;
        this.шахта = шахта;
        this.старт = старт.method_10062();
        this.цельY = цельY;
        this.жар = Heat.of((class_1922)мир);
        this.твоё = Placed.of(мир);
        this.глубокийY = старт.method_10264();
        for (int d = 0; d < 4; ++d) {
            if (напр >= 0 && d == (напр + 2) % 4) continue;
            long ключ = this.ключ(старт.method_10263(), старт.method_10264(), старт.method_10260(), d, 0);
            int цена = напр >= 0 && d != напр ? 300 : 0;
            this.лучшее.put(ключ, цена);
            this.очередь.add(new Узел(цена + (старт.method_10264() - цельY) * 110, цена, ключ, this.номер++));
        }
        if (старт.method_10264() <= цельY) {
            this.готово = true;
            this.путь = new ArrayList<class_2338>();
        }
    }

    static int сторона(class_2338 от, class_2338 к) {
        for (int d = 0; d < 4; ++d) {
            if (к.method_10263() - от.method_10263() != СТОРОНЫ[d][0] || к.method_10260() - от.method_10260() != СТОРОНЫ[d][1]) continue;
            return d;
        }
        return -1;
    }

    boolean готово() {
        return this.готово;
    }

    List<class_2338> путь() {
        return this.путь;
    }

    int узлов() {
        return this.узлов;
    }

    boolean доЦели() {
        return this.доЦели;
    }

    boolean шаг(int бюджет) {
        for (int i = 0; i < бюджет && !this.готово; ++i) {
            Узел у = this.очередь.poll();
            if (у == null || this.узлов++ > 120000) {
                if (this.глубокий >= 0L && this.глубокийY <= this.старт.method_10264() - 4) {
                    this.собрать(this.глубокий);
                } else {
                    this.готово = true;
                    this.путь = null;
                }
                return true;
            }
            if (this.лучшее.getOrDefault(у.ключ, Integer.MAX_VALUE) < у.цена) continue;
            int x = this.x(у.ключ);
            int y = this.y(у.ключ);
            int z = this.z(у.ключ);
            int d = (int)(у.ключ >> 2 & 3L);
            int ровно = (int)(у.ключ & 3L);
            if (y <= this.цельY) {
                this.доЦели = true;
                this.собрать(у.ключ);
                return true;
            }
            if (y < this.глубокийY) {
                this.глубокийY = y;
                this.глубокий = у.ключ;
            }
            for (int поворот = 0; поворот < 3; ++поворот) {
                int прямо;
                int вниз;
                int nd = поворот == 0 ? d : (поворот == 1 ? (d + 1) % 4 : (d + 3) % 4);
                int nx = x + СТОРОНЫ[nd][0];
                int nz = z + СТОРОНЫ[nd][1];
                if (Math.abs(nx - this.старт.method_10263()) > 40 || Math.abs(nz - this.старт.method_10260()) > 40) continue;
                int сверх = поворот == 0 ? 0 : 300;
                int опасноНиже = this.шахта.ценаОпасности(nx, y - 1, nz, this.старт);
                int n = вниз = опасноНиже < 0 ? -1 : this.колонка(nx, y - 1, nz, 3);
                if (вниз != -1) {
                    this.открыть(у, this.ключ(nx, y - 1, nz, nd, 0), у.цена + вниз + 6 + сверх + опасноНиже, y - 1);
                }
                if (ровно >= 3) continue;
                int опасноТут = this.шахта.ценаОпасности(nx, y, nz, this.старт);
                int n2 = прямо = опасноТут < 0 ? -1 : this.колонка(nx, y, nz, 2);
                if (прямо == -1) continue;
                this.открыть(у, this.ключ(nx, y, nz, nd, ровно + 1), у.цена + прямо + 30 + сверх + опасноТут, y);
            }
        }
        return this.готово;
    }

    private void открыть(Узел от, long ключ, int цена, int y) {
        if (цена >= this.лучшее.getOrDefault(ключ, Integer.MAX_VALUE)) {
            return;
        }
        this.лучшее.put(ключ, цена);
        this.откуда.put(ключ, от.ключ);
        this.очередь.add(new Узел(цена + Math.max(0, y - this.цельY) * 110, цена, ключ, this.номер++));
    }

    private void собрать(long ключ) {
        ArrayList<class_2338> путь = new ArrayList<class_2338>();
        Long к = ключ;
        while (к != null && this.откуда.containsKey(к)) {
            путь.add(new class_2338(this.x(к), this.y(к), this.z(к)));
            к = this.откуда.get(к);
        }
        Collections.reverse(путь);
        this.готово = true;
        this.путь = this.наложилась(путь) ? null : путь;
    }

    private boolean наложилась(List<class_2338> путь) {
        HashMap<Long, List> столбы = new HashMap<Long, List>();
        for (class_2338 с : путь) {
            столбы.computeIfAbsent((long)с.method_10263() << 32 ^ (long)с.method_10260() & 0xFFFFFFFFL, к -> new ArrayList()).add(с.method_10264());
        }
        for (List высоты : столбы.values()) {
            Collections.sort(высоты);
            for (int i = 1; i < высоты.size(); ++i) {
                if ((Integer)высоты.get(i) - (Integer)высоты.get(i - 1) >= 5) continue;
                return true;
            }
        }
        return false;
    }

    private long ключ(int x, int y, int z, int d, int ровно) {
        long dx = x - this.старт.method_10263() + 64;
        long dz = z - this.старт.method_10260() + 64;
        long dy = y + 128;
        return dx << 24 | dz << 16 | dy << 4 | (long)d << 2 | (long)ровно;
    }

    private int x(long ключ) {
        return (int)(ключ >> 24 & 0xFFL) - 64 + this.старт.method_10263();
    }

    private int z(long ключ) {
        return (int)(ключ >> 16 & 0xFFL) - 64 + this.старт.method_10260();
    }

    private int y(long ключ) {
        return (int)(ключ >> 4 & 0xFFFL) - 128;
    }

    private int колонка(int x, int y, int z, int высота) {
        long ключ = (long)(x - this.старт.method_10263() + 64) << 24 | (long)(z - this.старт.method_10260() + 64) << 16 | (long)(y + 128) << 4 | (long)высота;
        Integer было = this.колонки.get(ключ);
        if (было != null) {
            return было;
        }
        int цена = this.считать(x, y, z, высота);
        this.колонки.put(ключ, цена);
        return цена;
    }

    private int считать(int x, int y, int z, int высота) {
        class_2338.class_2339 p = this.клетка;
        p.method_10103(x, y, z);
        if (y - 1 <= this.мир.method_31607() || !this.мир.method_8477((class_2338)p)) {
            return -1;
        }
        int цена = 0;
        for (int yy = y + высота - 1; yy >= y; --yy) {
            p.method_10103(x, yy, z);
            class_2680 s = this.мир.method_8320((class_2338)p);
            if (!s.method_26227().method_15769()) {
                return -1;
            }
            if (Трасса.пусто(this.мир, (class_2338)p, s)) {
                if (Трасса.вредит(s)) {
                    return -1;
                }
                цена += 30;
                continue;
            }
            if (!Трасса.ломается(this.мир, this.who, this.шахта, this.твоё, (class_2338)p, s)) {
                return -1;
            }
            цена += 6 + (int)(s.method_26214((class_1922)this.мир, (class_2338)p) * 8.0f);
        }
        p.method_10103(x, y + высота, z);
        for (int i = 0; i < 12 && this.мир.method_8320((class_2338)p).method_26204() instanceof class_2346; ++i) {
            цена += 18;
            p.method_10098(class_2350.field_11036);
        }
        p.method_10103(x, y - 1, z);
        class_2680 пол = this.мир.method_8320((class_2338)p);
        if (!пол.method_26227().method_15769() || пол.method_27852(class_2246.field_10092) || this.шахта.своя((class_2338)p)) {
            return -1;
        }
        if (!пол.method_26206((class_1922)this.мир, (class_2338)p, class_2350.field_11036)) {
            if (!Трасса.пусто(this.мир, (class_2338)p, пол)) {
                return -1;
            }
            цена += 30;
        }
        for (int yy = y; yy <= y + 1; ++yy) {
            p.method_10103(x, yy, z);
            if (Трасса.жарПосле(this.мир, this.жар, (class_2338)p) > 3) continue;
            return -1;
        }
        return цена;
    }

    static int жарПосле(class_3218 мир, Heat жар, class_2338 клетка) {
        class_2680 s = мир.method_8320(клетка);
        if (s.method_26227().method_15769() && Трасса.пусто(мир, клетка, s)) {
            return жар.at(клетка);
        }
        int лучший = 6;
        class_2338.class_2339 сосед = new class_2338.class_2339();
        for (class_2350 d : class_2350.values()) {
            сосед.method_25505((class_2382)клетка, d);
            class_2680 с = мир.method_8320((class_2338)сосед);
            if (с.method_26227().method_15767(class_3486.field_15518)) {
                return 1;
            }
            if (!с.method_26227().method_15769() || !Трасса.пусто(мир, (class_2338)сосед, с)) continue;
            лучший = Math.min(лучший, жар.at((class_2338)сосед) + 1);
        }
        return лучший;
    }

    static boolean пусто(class_3218 мир, class_2338 p, class_2680 s) {
        return s.method_26215() || s.method_26220((class_1922)мир, p).method_1110();
    }

    static boolean вредит(class_2680 s) {
        return s.method_26164(class_3481.field_21952) || s.method_27852(class_2246.field_10343) || s.method_27852(class_2246.field_16999) || s.method_27852(class_2246.field_10606) || s.method_27852(class_2246.field_27879);
    }

    static boolean ломается(class_3218 мир, BoryaEntity who, СвояШахта шахта, Placed твоё, class_2338 p, class_2680 s) {
        return Трасса.ломается(мир, who, шахта, твоё, p, s, false);
    }

    static boolean ломается(class_3218 мир, BoryaEntity who, СвояШахта шахта, Placed твоё, class_2338 p, class_2680 s, boolean свойПол) {
        if (s.method_26214((class_1922)мир, p) < 0.0f || !свойПол && шахта.пол(p) || твоё.есть(p) || шахта.неКопать().contains(p) || Terrain.leaky((class_1922)мир, p, s)) {
            return false;
        }
        if (ПодЗемлёй.руда(s) != null) {
            return Кирка.поНавыку(s) && Кирка.естьЧем(who, s);
        }
        return Terrain.natural(s) || s.method_26164(class_3481.field_29195) || s.method_27852(class_2246.field_27114) || s.method_27852(class_2246.field_28049) || s.method_27852(class_2246.field_29032) || s.method_27852(class_2246.field_27159) || s.method_26164(class_3481.field_36265) || s.method_27852(class_2246.field_9979) || s.method_27852(class_2246.field_10344) || s.method_27852(class_2246.field_10445) || s.method_27852(class_2246.field_29031) || s.method_27852(class_2246.field_33509) || s.method_27852(class_2246.field_33508);
    }

    private record Узел(int оценка, int цена, long ключ, int номер) implements Comparable<Узел>
    {
        @Override
        public int compareTo(Узел другой) {
            return this.оценка != другой.оценка ? Integer.compare(this.оценка, другой.оценка) : Integer.compare(this.номер, другой.номер);
        }
    }
}

