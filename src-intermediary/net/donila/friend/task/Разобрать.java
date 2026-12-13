/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Carved;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Task;
import net.donila.friend.task.Постройка;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_3726;
import net.minecraft.class_3959;
import net.minecraft.class_3965;

final class Разобрать
implements Task {
    static final int RANK = 1;
    static final double ДОМ_БЛИЖЕ = 32.0;
    static final double СВОЙ_ДВОР = 48.0;
    static final int СТОЛБ = 3;
    static final double РЯДОМ_С_ВЕРХОМ = 8.0;
    static final double РУКА = 4.5;
    static final int ПАДАТЬ = 3;
    static final int ИДТИ_ДОЛЬШЕ = 400;
    static final int МЕСТ = 3;
    static final int ТЫ_НА_НЁМ = 1200;
    static final int СМОТРЕТЬ_КАЖДЫЕ = 20;
    private class_2338 цель;
    private class_2338 стать;
    private int мест;
    private final Set<class_2338> неСтать = new HashSet<class_2338>();
    private int trip = -1;
    private long идтиДо;
    private boolean кончил;
    private final Map<class_2338, Long> позже = new HashMap<class_2338, Long>();
    private final Set<class_2338> слезает = new HashSet<class_2338>();
    private long смотрелВ = -1L;
    private boolean было;
    static final int ДОЙТИ_КЛЕТОК = 4000;
    static final double ДОМ_РЯДОМ = 3.5;
    static final int ДОЙТИ_ЗА_ТИК = 500;
    private static final Set<class_2338> ЕЩЁ_СЧИТАЮ = Collections.unmodifiableSet(new HashSet());
    private class_2338 дойдётДля;
    private Set<class_2338> дойдётОткуда;
    private ArrayDeque<class_2338> дойдётОчередь;
    private boolean дойдётГотово;
    private double дойдётМс;
    private double дойдётДолгийТик;
    private int дойдётТиков;

    Разобрать() {
    }

    @Override
    public String name() {
        return "разобрать стройку";
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public String doing() {
        return this.цель == null ? "разбирает своё" : "разбирает свой блок " + this.цель.method_23854();
    }

    @Override
    public boolean claims(BoryaEntity who) {
        class_1937 class_19372;
        if (who.ordered() || who.method_6113() || who.method_5799() || who.постройка().блоки().isEmpty() || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return false;
        }
        class_3218 мир = (class_3218)class_19372;
        long сейчас = мир.method_8510();
        if (this.смотрелВ < 0L || сейчас - this.смотрелВ >= 20L) {
            this.смотрелВ = сейчас;
            this.было = !this.что(who, мир).isEmpty();
        }
        return this.было;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кончил = false;
        this.новая();
    }

    @Override
    public void tick(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            this.кончил = true;
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        long сейчас = мир.method_8510();
        if (this.цель != null && !Постройка.стоит((class_1937)мир, this.цель)) {
            who.постройка().забыть(this.цель);
            this.новая();
        }
        if (this.цель == null) {
            if (!who.method_24828()) {
                return;
            }
            List<class_2338> вРаботе = this.что(who, мир);
            if (вРаботе.isEmpty()) {
                this.кончил = true;
                return;
            }
            this.цель = Разобрать.следующий(мир, вРаботе, new HashSet<class_2338>(who.постройка().блоки()));
        }
        class_2338 б = this.цель;
        for (class_1657 ты : мир.method_18456()) {
            if (ты.method_7325() || !ты.method_5829().method_994(new class_238(б).method_1012(0.0, 1.0, 0.0))) continue;
            this.отложить(who, б, сейчас);
            return;
        }
        Set<class_2338> дойдёт = this.дойдёт(мир, who, б);
        if (дойдёт == ЕЩЁ_СЧИТАЮ) {
            return;
        }
        if (who.method_24828() && Разобрать.можно(мир, who.method_19538(), who.method_33571(), б, дойдёт)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            if (Burrow.выкопать(who, мир, б, this)) {
                who.постройка().забыть(б);
                McFriend.LOGGER.info("Боря: разобрал свой блок {}, помню ещё {}", (Object)б.method_23854(), (Object)who.постройка().блоки().size());
                this.новая();
            }
            return;
        }
        if (this.trip >= 0 && who.trip() == this.trip && сейчас < this.идтиДо) {
            return;
        }
        if (this.стать != null) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.неСтать.add(this.стать);
            ++this.мест;
        }
        this.trip = -1;
        class_2338 class_23382 = this.стать = this.мест < 3 ? this.место(мир, who, б, дойдёт) : null;
        if (this.стать == null) {
            this.оставить(who, б);
            return;
        }
        who.строить(false);
        who.вплавь(false);
        who.sendTo(this.стать);
        this.trip = who.trip();
        this.идтиДо = сейчас + 400L;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        if (this.цель != null) {
            who.method_37908().method_8517(who.method_5628(), this.цель, -1);
        }
        this.новая();
        this.слезает.clear();
        this.trip = -1;
        this.смотрелВ = -1L;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    private void новая() {
        this.цель = null;
        this.стать = null;
        this.мест = 0;
        this.неСтать.clear();
        this.дойдётДля = null;
        this.дойдётОткуда = null;
        this.дойдётОчередь = null;
        this.дойдётГотово = false;
    }

    private Set<class_2338> дойдёт(class_3218 мир, BoryaEntity who, class_2338 б) {
        boolean сНачала;
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || this.слезает.contains(б) || Math.hypot((double)б.method_10263() + 0.5 - дом.x(), (double)б.method_10260() + 0.5 - дом.z()) > 32.0) {
            return null;
        }
        if (б.equals((Object)this.дойдётДля) && this.дойдётГотово) {
            return this.дойдётОткуда;
        }
        long начал = System.nanoTime();
        Carved вид = new Carved((class_1922)мир, Set.of(б));
        double рост = who.method_17682();
        boolean bl = сНачала = !б.equals((Object)this.дойдётДля) || this.дойдётОчередь == null;
        if (сНачала) {
            this.дойдётДля = б.method_10062();
            this.дойдётОткуда = new HashSet<class_2338>();
            this.дойдётОчередь = new ArrayDeque();
            this.дойдётГотово = false;
            this.дойдётМс = 0.0;
            this.дойдётДолгийТик = 0.0;
            this.дойдётТиков = 0;
        }
        ArrayDeque<class_2338> очередь = this.дойдётОчередь;
        Set<class_2338> были = this.дойдётОткуда;
        for (int dx = -4; сНачала && dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                for (int dy = -1; dy <= 1; ++dy) {
                    class_2338 к = class_2338.method_49637((double)(дом.x() + (double)dx), (double)(дом.низ() + dy), (double)(дом.z() + (double)dz));
                    if (!(Math.hypot((double)к.method_10263() + 0.5 - дом.x(), (double)к.method_10260() + 0.5 - дом.z()) <= 3.5) || !мир.method_22340(к) || Terrain.wet((class_1922)мир, к) || !Terrain.standable(вид, к, рост) || !были.add(к)) continue;
                    очередь.add(к);
                }
            }
        }
        int взято = 0;
        while (!очередь.isEmpty() && были.size() < 4000 && взято++ < 500) {
            class_2338 сюда = очередь.poll();
            for (class_2350 сторона : class_2350.class_2353.field_11062) {
                for (int dy : new int[]{0, -1, 1, 2, 3}) {
                    class_2338 оттуда = сюда.method_10093(сторона).method_10086(dy);
                    if (были.contains(оттуда) || !мир.method_22340(оттуда) || Terrain.wet((class_1922)мир, оттуда) || !Terrain.standable(вид, оттуда, рост)) continue;
                    boolean пусто = true;
                    for (int y = 2; y <= dy + 1 && пусто; ++y) {
                        class_2338 над = сюда.method_10086(y);
                        пусто = вид.method_8320(над).method_26220((class_1922)вид, над).method_1110();
                    }
                    if (!пусто) continue;
                    были.add(оттуда);
                    очередь.add(оттуда);
                }
            }
        }
        double мс = (double)(System.nanoTime() - начал) / 1000000.0;
        this.дойдётМс += мс;
        this.дойдётДолгийТик = Math.max(this.дойдётДолгийТик, мс);
        ++this.дойдётТиков;
        if (!очередь.isEmpty() && были.size() < 4000) {
            return ЕЩЁ_СЧИТАЮ;
        }
        this.дойдётГотово = true;
        this.дойдётОчередь = null;
        McFriend.LOGGER.info("Боря: разобрать — откуда дойду до дома без блока {}: клеток {}, сосчитано за {} мс в {} тиков (самый долгий тик {} мс)", new Object[]{б.method_23854(), были.size(), String.format(Locale.ROOT, "%.1f", this.дойдётМс), this.дойдётТиков, String.format(Locale.ROOT, "%.1f", this.дойдётДолгийТик)});
        return были;
    }

    private static class_2338 окажется(class_3218 мир, class_243 ноги, class_2338 б, double рост) {
        class_2338 тут = class_2338.method_49637((double)ноги.field_1352, (double)(ноги.field_1351 + 0.01), (double)ноги.field_1350);
        if (!class_2338.method_49637((double)ноги.field_1352, (double)(ноги.field_1351 - 0.01), (double)ноги.field_1350).equals((Object)б)) {
            return тут;
        }
        Carved вид = new Carved((class_1922)мир, Set.of(б));
        class_2338 к = б;
        for (int i = 0; i <= 3 && !Terrain.standable(вид, к, рост); ++i) {
            к = к.method_10074();
        }
        return к;
    }

    private List<class_2338> что(BoryaEntity who, class_3218 мир) {
        Постройка постройка = who.постройка();
        long сейчас = мир.method_8510();
        ArrayList<class_2338> есть = new ArrayList<class_2338>();
        for (class_2338 б : new ArrayList<class_2338>(постройка.блоки())) {
            if (!мир.method_22340(б)) continue;
            if (!Постройка.стоит((class_1937)мир, б)) {
                постройка.забыть(б);
                continue;
            }
            Long до = this.позже.get(б);
            if (до != null && сейчас < до) continue;
            есть.add(б);
        }
        ArrayList<class_2338> вРаботе = new ArrayList<class_2338>();
        HomeMemory.Дом дом = who.дом().дом();
        if (дом != null && Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) <= 48.0) {
            for (class_2338 б : есть) {
                if (!(Math.hypot((double)б.method_10263() + 0.5 - дом.x(), (double)б.method_10260() + 0.5 - дом.z()) <= 32.0)) continue;
                вРаботе.add(б);
            }
        }
        this.слезает.addAll(Разобрать.наверху(who, есть));
        for (class_2338 б : есть) {
            if (!this.слезает.contains(б) || вРаботе.contains(б)) continue;
            вРаботе.add(б);
        }
        return вРаботе;
    }

    private static List<class_2338> наверху(BoryaEntity who, List<class_2338> есть) {
        if (!who.method_24828()) {
            return List.of();
        }
        HashSet<class_2338> свои = new HashSet<class_2338>(есть);
        int ноги = class_3532.method_15357((double)(who.method_23318() + 0.01));
        for (class_2338 б : есть) {
            if (б.method_10264() > ноги - 1 || б.method_10264() < ноги - 2 || свои.contains(б.method_10084()) || Math.abs((double)б.method_10263() + 0.5 - who.method_23317()) > 8.0 || Math.abs((double)б.method_10260() + 0.5 - who.method_23321()) > 8.0) continue;
            ArrayList<class_2338> столб = new ArrayList<class_2338>();
            class_2338 к = б;
            while (свои.contains(к)) {
                столб.add(к);
                к = к.method_10074();
            }
            if (столб.size() < 3) continue;
            return столб;
        }
        return List.of();
    }

    private static class_2338 следующий(class_3218 мир, List<class_2338> вРаботе, Set<class_2338> свои) {
        Map<class_2338, Integer> даль = Разобрать.отОпоры(мир, вРаботе, свои);
        return вРаботе.stream().max(Comparator.comparingInt(class_2382::method_10264).thenComparingInt(б -> даль.getOrDefault(б, Integer.MAX_VALUE))).orElse(null);
    }

    private static Map<class_2338, Integer> отОпоры(class_3218 мир, List<class_2338> вРаботе, Set<class_2338> свои) {
        HashMap<class_2338, Integer> даль = new HashMap<class_2338, Integer>();
        ArrayDeque<class_2338> очередь = new ArrayDeque<class_2338>();
        HashSet<class_2338> в = new HashSet<class_2338>(вРаботе);
        block0: for (class_2338 б : вРаботе) {
            class_2350[] class_2350Array = class_2350.values();
            int n = class_2350Array.length;
            for (int i = 0; i < n; ++i) {
                class_2350 сторона = class_2350Array[i];
                class_2338 р = б.method_10093(сторона);
                if (свои.contains(р) || мир.method_8320(р).method_26220((class_1922)мир, р).method_1110()) continue;
                даль.put(б, 0);
                очередь.add(б);
                continue block0;
            }
        }
        while (!очередь.isEmpty()) {
            class_2338 б = (class_2338)очередь.poll();
            for (class_2350 сторона : class_2350.values()) {
                class_2338 р = б.method_10093(сторона);
                if (!в.contains(р) || даль.containsKey(р)) continue;
                даль.put(р, (Integer)даль.get(б) + 1);
                очередь.add(р);
            }
        }
        return даль;
    }

    private static boolean можно(class_3218 мир, class_243 ноги, class_243 глаза, class_2338 б, Set<class_2338> дойдёт) {
        if (глаза.method_1022(class_243.method_24953((class_2382)б)) > 4.5) {
            return false;
        }
        if (дойдёт != null && !дойдёт.contains(Разобрать.окажется(мир, ноги, б, глаза.field_1351 - ноги.field_1351 + 0.2))) {
            return false;
        }
        if (class_2338.method_49637((double)ноги.field_1352, (double)(ноги.field_1351 - 0.01), (double)ноги.field_1350).equals((Object)б)) {
            return Разобрать.падать(мир, б) <= 3;
        }
        return (ноги.field_1351 <= (double)б.method_10264() + 1.01 || дойдёт != null) && Разобрать.видно(мир, глаза, б);
    }

    private static boolean видно(class_3218 мир, class_243 глаза, class_2338 б) {
        double[] к;
        for (double x : к = new double[]{0.05, 0.5, 0.95}) {
            for (double y : к) {
                for (double z : к) {
                    class_243 точка;
                    class_3965 луч;
                    if ((x == 0.5 ? 0 : 1) + (y == 0.5 ? 0 : 1) + (z == 0.5 ? 0 : 1) == 2 || (луч = мир.method_17742(new class_3959(глаза, точка = new class_243((double)б.method_10263() + x, (double)б.method_10264() + y, (double)б.method_10260() + z), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, class_3726.method_16194()))).method_17783() != class_239.class_240.field_1333 && !луч.method_17777().equals((Object)б)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private static int падать(class_3218 мир, class_2338 б) {
        for (int i = 1; i <= 4; ++i) {
            class_2338 к = б.method_10087(i);
            if (Terrain.burning((class_1922)мир, к)) {
                return Integer.MAX_VALUE;
            }
            if (мир.method_8320(к).method_26220((class_1922)мир, к).method_1110()) continue;
            return i;
        }
        return 4;
    }

    private class_2338 место(class_3218 мир, BoryaEntity who, class_2338 б, Set<class_2338> дойдёт) {
        double рост = who.method_17682();
        double глаза = who.method_5751();
        class_2338 лучшее = null;
        double ближе = Double.MAX_VALUE;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                for (int dy = -4; dy <= (дойдёт != null ? 3 : 1); ++dy) {
                    double д;
                    class_243 ноги;
                    class_2338 м = б.method_10069(dx, dy, dz);
                    if (this.неСтать.contains(м) || !мир.method_22340(м) || Terrain.wet((class_1922)мир, м) || !Terrain.standable((class_1922)мир, м, рост) || !Разобрать.можно(мир, ноги = class_243.method_24955((class_2382)м), ноги.method_1031(0.0, глаза, 0.0), б, дойдёт) || !((д = who.method_19538().method_1025(ноги)) < ближе)) continue;
                    ближе = д;
                    лучшее = м;
                }
            }
        }
        return лучшее;
    }

    private void оставить(BoryaEntity who, class_2338 б) {
        HashSet<class_2338> свои = new HashSet<class_2338>(who.постройка().блоки());
        int сколько = 0;
        class_2338 к = б;
        while (свои.contains(к)) {
            who.постройка().забыть(к);
            ++сколько;
            к = к.method_10074();
        }
        McFriend.LOGGER.info("Боря: свой блок {} не достать — оставляю его и под ним, {} бл", (Object)б.method_23854(), (Object)сколько);
        this.новая();
    }

    private void отложить(BoryaEntity who, class_2338 б, long сейчас) {
        HashSet<class_2338> свои = new HashSet<class_2338>(who.постройка().блоки());
        class_2338 к = б;
        while (свои.contains(к)) {
            this.позже.put(к, сейчас + 1200L);
            к = к.method_10074();
        }
        McFriend.LOGGER.info("Боря: ты стоишь на моём блоке {} — минуту не трогаю", (Object)б.method_23854());
        this.новая();
    }
}

