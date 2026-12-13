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
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Heat;
import net.donila.friend.task.СвояШахта;
import net.donila.friend.task.Трасса;
import net.donila.friend.task.ХодЗлого;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2902;
import net.minecraft.class_3218;

final class Лаз {
    static final int КОРОБКА = 40;
    static final int УЗЛОВ = 150000;
    static final int ВЕС = 110;
    static final int ШАГ = 6;
    static final int ПОДЛОЖИТЬ = 30;
    static final int ПОД_СЕБЯ = 20;
    static final double ОТ_ХОДА = 8.0;
    static final double ОТ_ЗЛОГО = 12.0;
    static final int ХОТЬ_НА = 6;
    private static final int[][] СТОРОНЫ = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
    private static final int НЕЛЬЗЯ = -1;
    private final class_3218 мир;
    private final BoryaEntity who;
    private final СвояШахта шахта;
    private final class_2338 старт;
    private final List<ХодЗлого> ходы;
    private final List<class_243> злые;
    private final Heat жар;
    private final Placed твоё;
    private final PriorityQueue<Узел> очередь = new PriorityQueue();
    private final Map<Long, Integer> лучшее = new HashMap<Long, Integer>();
    private final Map<Long, Long> откуда = new HashMap<Long, Long>();
    private final Map<Long, Integer> пустить = new HashMap<Long, Integer>();
    private final Map<Long, Integer> полы = new HashMap<Long, Integer>();
    private final Map<Long, Integer> верхи = new HashMap<Long, Integer>();
    private final class_2338.class_2339 клетка = new class_2338.class_2339();
    private int номер;
    private int узлов;
    private boolean готово;
    private List<class_2338> путь;
    private boolean доЗемли;
    private long высокий = -1L;
    private int высокийY;

    Лаз(class_3218 мир, BoryaEntity who, СвояШахта шахта, class_2338 старт, List<ХодЗлого> ходы, List<class_243> злые) {
        this.мир = мир;
        this.who = who;
        this.шахта = шахта;
        this.старт = старт.method_10062();
        this.ходы = List.copyOf(ходы);
        this.злые = List.copyOf(злые);
        this.жар = Heat.of((class_1922)мир);
        this.твоё = Placed.of(мир);
        this.высокийY = старт.method_10264();
        long ключ = this.ключ(старт.method_10263(), старт.method_10264(), старт.method_10260());
        this.лучшее.put(ключ, 0);
        this.очередь.add(new Узел(this.оценка(старт.method_10263(), старт.method_10264(), старт.method_10260()), 0, ключ, this.номер++));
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

    boolean доЗемли() {
        return this.доЗемли;
    }

    boolean шаг(int бюджет) {
        for (int i = 0; i < бюджет && !this.готово; ++i) {
            int блок;
            int z;
            int y;
            Узел у = this.очередь.poll();
            if (у == null || this.узлов++ > 150000) {
                if (this.высокий >= 0L && this.высокийY >= this.старт.method_10264() + 6) {
                    this.собрать(this.высокий);
                } else {
                    this.готово = true;
                    this.путь = null;
                }
                return true;
            }
            if (this.лучшее.getOrDefault(у.ключ, Integer.MAX_VALUE) < у.цена) continue;
            int x = this.x(у.ключ);
            if (this.наЗемле(x, y = this.y(у.ключ), z = this.z(у.ключ))) {
                this.доЗемли = true;
                this.собрать(у.ключ);
                return true;
            }
            if (y > this.высокийY) {
                this.высокийY = y;
                this.высокий = у.ключ;
            }
            if (x == this.старт.method_10263() && z == this.старт.method_10260() && y <= this.старт.method_10264() && (блок = this.пустить(x, y - 1, z)) != -1 && this.пол(x, y - 1, z) == 0 && !this.жарко(x, y - 1, z)) {
                this.открыть(у, x, y - 1, z, у.цена + блок + 6 + 20);
            }
            for (int[] с : СТОРОНЫ) {
                int пол;
                int ниже;
                int пол2;
                int nx = x + с[0];
                int nz = z + с[1];
                if (Math.abs(nx - this.старт.method_10263()) > 40 || Math.abs(nz - this.старт.method_10260()) > 40) continue;
                int ноги = this.пустить(nx, y, nz);
                int голова = this.пустить(nx, y + 1, nz);
                if (ноги != -1 && голова != -1 && (пол2 = this.пол(nx, y, nz)) != -1 && !this.жарко(nx, y, nz)) {
                    this.открыть(у, nx, y, nz, у.цена + ноги + голова + пол2 + 6);
                }
                if (голова != -1 && (у.ключ != this.ключ(this.старт.method_10263(), this.старт.method_10264(), this.старт.method_10260()) || !this.сыпучее(x, y + 2, z) && !this.сыпучее(x, y + 3, z))) {
                    int пол3;
                    int надСобой = this.пустить(x, y + 2, z);
                    int выше = this.пустить(nx, y + 2, nz);
                    if (надСобой != -1 && выше != -1 && (пол3 = this.пол(nx, y + 1, nz)) != -1 && !this.жарко(nx, y + 1, nz)) {
                        this.открыть(у, nx, y + 1, nz, у.цена + надСобой + голова + выше + пол3 + 6);
                    }
                }
                if (ноги == -1 || голова == -1 || (ниже = this.пустить(nx, y - 1, nz)) == -1 || (пол = this.пол(nx, y - 1, nz)) == -1 || this.жарко(nx, y - 1, nz)) continue;
                this.открыть(у, nx, y - 1, nz, у.цена + ноги + голова + ниже + пол + 6);
            }
        }
        return this.готово;
    }

    private void открыть(Узел от, int x, int y, int z, int цена) {
        long ключ = this.ключ(x, y, z);
        if (цена >= this.лучшее.getOrDefault(ключ, Integer.MAX_VALUE)) {
            return;
        }
        this.лучшее.put(ключ, цена);
        this.откуда.put(ключ, от.ключ);
        this.очередь.add(new Узел(цена + this.оценка(x, y, z), цена, ключ, this.номер++));
    }

    private int оценка(int x, int y, int z) {
        return Math.max(0, this.верх(x, z) - y) * 110;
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
        this.путь = путь;
    }

    private long ключ(int x, int y, int z) {
        return (long)(x - this.старт.method_10263() + 64) << 32 | (long)(z - this.старт.method_10260() + 64) << 16 | (long)(y + 128);
    }

    private int x(long ключ) {
        return (int)(ключ >> 32 & 0xFFFFL) - 64 + this.старт.method_10263();
    }

    private int z(long ключ) {
        return (int)(ключ >> 16 & 0xFFFFL) - 64 + this.старт.method_10260();
    }

    private int y(long ключ) {
        return (int)(ключ & 0xFFFFL) - 128;
    }

    private int верх(int x, int z) {
        long ключ = (long)x << 32 ^ (long)z & 0xFFFFFFFFL;
        Integer был = this.верхи.get(ключ);
        if (был != null) {
            return был;
        }
        int верх = this.мир.method_8624(class_2902.class_2903.field_13203, x, z);
        this.верхи.put(ключ, верх);
        return верх;
    }

    private boolean наЗемле(int x, int y, int z) {
        if (y < this.верх(x, z) || y < Where.рельеф(this.мир, x, z, class_2902.class_2903.field_13195)) {
            return false;
        }
        for (class_243 з : this.злые) {
            if (!(з.method_1028((double)x + 0.5, (double)y, (double)z + 0.5) < 144.0)) continue;
            return false;
        }
        for (ХодЗлого ход : this.ходы) {
            if (!(ход.доКлетки(x, y, z) < 8.0)) continue;
            return false;
        }
        return true;
    }

    private int пустить(int x, int y, int z) {
        long ключ = this.ключ(x, y, z);
        Integer было = this.пустить.get(ключ);
        if (было != null) {
            return было;
        }
        int цена = this.считать(x, y, z);
        this.пустить.put(ключ, цена);
        return цена;
    }

    private int считать(int x, int y, int z) {
        class_2338.class_2339 p = this.клетка.method_10103(x, y, z);
        if (y - 1 <= this.мир.method_31607() || y + 2 >= this.мир.method_31600() || !this.мир.method_8477((class_2338)p)) {
            return -1;
        }
        class_2680 s = this.мир.method_8320((class_2338)p);
        if (!s.method_26227().method_15769()) {
            return -1;
        }
        if (Трасса.пусто(this.мир, (class_2338)p, s)) {
            if (Трасса.вредит(s)) {
                return -1;
            }
            for (ХодЗлого ход : this.ходы) {
                if (!ход.есть((class_2338)p)) continue;
                return -1;
            }
            return 0;
        }
        if (!Трасса.ломается(this.мир, this.who, this.шахта, this.твоё, (class_2338)p, s, true)) {
            return -1;
        }
        return 6 + (int)(s.method_26214((class_1922)this.мир, (class_2338)p) * 8.0f);
    }

    private int пол(int x, int y, int z) {
        long ключ = this.ключ(x, y, z);
        Integer было = this.полы.get(ключ);
        if (было != null) {
            return было;
        }
        class_2338.class_2339 p = this.клетка.method_10103(x, y - 1, z);
        class_2680 пол = this.мир.method_8320((class_2338)p);
        int цена = !пол.method_26227().method_15769() || пол.method_27852(class_2246.field_10092) ? -1 : (пол.method_26206((class_1922)this.мир, (class_2338)p, class_2350.field_11036) ? 0 : (Трасса.пусто(this.мир, (class_2338)p, пол) ? 30 : -1));
        this.полы.put(ключ, цена);
        return цена;
    }

    private boolean сыпучее(int x, int y, int z) {
        return this.мир.method_8320((class_2338)this.клетка.method_10103(x, y, z)).method_26204() instanceof class_2346;
    }

    private boolean жарко(int x, int y, int z) {
        for (int yy = y; yy <= y + 1; ++yy) {
            if (Трасса.жарПосле(this.мир, this.жар, (class_2338)this.клетка.method_10103(x, yy, z)) > 3) continue;
            return true;
        }
        return false;
    }

    private record Узел(int оценка, int цена, long ключ, int номер) implements Comparable<Узел>
    {
        @Override
        public int compareTo(Узел другой) {
            return this.оценка != другой.оценка ? Integer.compare(this.оценка, другой.оценка) : Integer.compare(this.номер, другой.номер);
        }
    }
}

