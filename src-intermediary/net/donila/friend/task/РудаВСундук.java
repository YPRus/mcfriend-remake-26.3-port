/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.ПодЗемлёй;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2614;
import net.minecraft.class_3218;
import net.minecraft.class_3532;

public final class РудаВСундук
implements Task {
    static final int RANK = 1;
    static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
    static final int НЕТ_СУНДУКА = 200;
    static final double ДАЛЬ = 64.0;
    static final int ДОЙТИ = 1200;
    static final int У_СУНДУКА = 10;
    static final int СУНДУКОВ = 4;
    private class_2338 решено;
    private long смотрелВ = -4611686018427387904L;
    private boolean кончил;
    private class_2338 сундук;
    private class_2338 открыт;
    private int шаг;
    private long паузаДо;
    private long с;
    private int trip = -1;
    private int послалВ = -1073741824;
    private int сундуков;
    private int положено;

    @Override
    public String name() {
        return "кладёт руду в сундук";
    }

    @Override
    public String doing() {
        return this.сундук == null ? "" : "сундук " + this.сундук.method_23854();
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        class_1937 class_19372;
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        if (!Кирка.умеет() || who.ordered() || who.method_6113() || who.method_5799() || who.вОбмороке() || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return false;
        }
        class_3218 мир = (class_3218)class_19372;
        Task сейчас = who.tasks().current();
        if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle)) {
            return false;
        }
        long t = мир.method_8510();
        if (t - this.смотрелВ < 40L) {
            return this.решено != null;
        }
        this.смотрелВ = t;
        this.решено = null;
        if (who.дом().дом() == null || !who.запасБлоков().уСвоегоДома(who) || РудаВСундук.нести(who).isEmpty()) {
            return false;
        }
        this.решено = РудаВСундук.сундук(who, мир);
        if (this.решено == null) {
            this.смотрелВ = t + 200L;
        }
        return this.решено != null;
    }

    static Map<class_1792, Integer> нести(BoryaEntity who) {
        LinkedHashMap<class_1792, Integer> есть = new LinkedHashMap<class_1792, Integer>();
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            class_1799 s = мешок.method_5438(i);
            if (!ПодЗемлёй.рудное(s)) continue;
            есть.merge(s.method_7909(), s.method_7947(), Integer::sum);
        }
        есть.replaceAll((что, n) -> n - who.подЗемлёй().твоей((class_1792)что));
        есть.values().removeIf(n -> n <= 0);
        ЖелезныеВещи.оставитьСебе(who, есть);
        return есть;
    }

    static class_2338 сундук(BoryaEntity who, class_3218 мир) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) > 88.0) {
            return null;
        }
        Map<class_1792, Integer> руда = РудаВСундук.нести(who);
        if (руда.isEmpty()) {
            return null;
        }
        int cx = class_3532.method_15357((double)дом.x());
        int cz = class_3532.method_15357((double)дом.z());
        class_2338 лучший = null;
        int лучшийРод = Integer.MAX_VALUE;
        double ближе = 4096.0;
        for (class_2338 p : class_2338.method_10094((int)(cx - 24), (int)(дом.низ() - 1), (int)(cz - 24), (int)(cx + 24), (int)(дом.верх() + 1), (int)(cz + 24))) {
            int род;
            class_1263 ящик;
            double d;
            if (!мир.method_8477(p) || !(мир.method_8320(p).method_26204() instanceof class_2281) || Box.trapped((class_1937)мир, p) || !BoryaBed.вДоме(дом, p) || (d = who.method_5707(class_243.method_24953((class_2382)p))) > 4096.0 || (ящик = Box.at((class_1937)мир, p)) == null || !РудаВСундук.местоЕсть(ящик, руда) || (род = РудаВСундук.род(ящик, руда)) >= лучшийРод && (род != лучшийРод || !(d < ближе))) continue;
            лучший = p.method_10062();
            лучшийРод = род;
            ближе = d;
        }
        return лучший;
    }

    static int род(class_1263 ящик, Map<class_1792, Integer> руда) {
        int род = 2;
        for (int i = 0; i < ящик.method_5439(); ++i) {
            class_1799 s = ящик.method_5438(i);
            if (s.method_7960()) continue;
            if (руда.containsKey(s.method_7909())) {
                return 0;
            }
            if (!ПодЗемлёй.рудное(s)) continue;
            род = 1;
        }
        return род;
    }

    static boolean местоЕсть(class_1263 ящик, Map<class_1792, Integer> руда) {
        for (int i = 0; i < ящик.method_5439(); ++i) {
            class_1799 s = ящик.method_5438(i);
            if (!s.method_7960() && (!руда.containsKey(s.method_7909()) || s.method_7947() >= s.method_7914())) continue;
            return true;
        }
        return false;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кончил = this.решено == null;
        this.сундук = this.решено;
        this.решено = null;
        this.шаг = 0;
        this.с = who.method_37908().method_8510();
        this.trip = -1;
        this.послалВ = -1073741824;
        this.сундуков = 1;
        this.положено = 0;
        if (!this.кончил) {
            McFriend.LOGGER.info("Боря: дома — несу руду в сундук {}: {}", (Object)this.сундук.method_23854(), РудаВСундук.нести(who));
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        class_1937 class_19372;
        if (this.кончил || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        long сейчас = мир.method_8510();
        if (this.сундук == null || !(мир.method_8320(this.сундук).method_26204() instanceof class_2281)) {
            this.дальше(who, мир);
            return;
        }
        if (this.шаг == 0) {
            double dz;
            double dx = who.method_23317() - ((double)this.сундук.method_10263() + 0.5);
            if (Math.hypot(dx, dz = who.method_23321() - ((double)this.сундук.method_10260() + 0.5)) <= 1.8 && Math.abs(who.method_23318() - (double)this.сундук.method_10264()) < 2.5) {
                this.стоп(who);
                Box.open((class_1937)мир, this.сундук);
                this.открыт = this.сундук;
                Gaze.глазами(who, class_243.method_24953((class_2382)this.сундук));
                this.шаг = 1;
                this.паузаДо = сейчас + 10L;
                return;
            }
            if (сейчас - this.с > 1200L) {
                McFriend.LOGGER.info("Боря: дома — до сундука {} с рудой не дошёл", (Object)this.сундук.method_23854());
                this.кончил = true;
                return;
            }
            if (who.field_6012 - this.послалВ >= 20) {
                this.послалВ = who.field_6012;
                if (who.sendTo(this.сундук)) {
                    this.trip = who.trip();
                }
            }
            return;
        }
        Gaze.глазами(who, class_243.method_24953((class_2382)this.сундук));
        if (сейчас < this.паузаДо) {
            return;
        }
        if (this.шаг == 1) {
            class_1263 ящик = Box.at((class_1937)мир, this.сундук);
            int n = ящик == null ? 0 : РудаВСундук.положить(who, ящик);
            this.положено += n;
            McFriend.LOGGER.info("Боря: дома — положил руду в сундук {}: {} шт.", (Object)this.сундук.method_23854(), (Object)n);
            who.method_6104(class_1268.field_5808);
            this.шаг = 2;
            this.паузаДо = сейчас + 10L;
            return;
        }
        this.закрыть(мир);
        this.дальше(who, мир);
    }

    private void дальше(BoryaEntity who, class_3218 мир) {
        this.закрыть(мир);
        if (this.сундуков >= 4 || РудаВСундук.нести(who).isEmpty()) {
            this.кончил = true;
            return;
        }
        class_2338 другой = РудаВСундук.сундук(who, мир);
        if (другой == null || другой.equals((Object)this.сундук)) {
            this.кончил = true;
            return;
        }
        this.сундук = другой;
        ++this.сундуков;
        this.шаг = 0;
        this.с = мир.method_8510();
        this.послалВ = -1073741824;
    }

    static int положить(BoryaEntity who, class_1263 ящик) {
        Map<class_1792, Integer> нести = РудаВСундук.нести(who);
        class_1263 мешок = who.bag();
        int положил = 0;
        for (int i = 0; i < мешок.method_5439(); ++i) {
            class_1799 кладу;
            class_1799 не;
            int сколько;
            int легло;
            Integer можно;
            class_1799 s = мешок.method_5438(i);
            Integer n = можно = s.method_7960() ? null : нести.get(s.method_7909());
            if (можно == null || можно <= 0 || (легло = (сколько = Math.min(можно, s.method_7947())) - (не = class_2614.method_11260((class_1263)мешок, (class_1263)ящик, (class_1799)(кладу = s.method_46651(сколько)), (class_2350)class_2350.field_11036)).method_7947()) <= 0) continue;
            s.method_7934(легло);
            мешок.method_5447(i, s.method_7960() ? class_1799.field_8037 : s);
            нести.put(кладу.method_7909(), можно - легло);
            who.кирка().отдал(кладу.method_7909(), легло);
            положил += легло;
        }
        ящик.method_5431();
        мешок.method_5431();
        return положил;
    }

    private void стоп(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
    }

    private void закрыть(class_3218 мир) {
        if (this.открыт != null) {
            Box.close((class_1937)мир, this.открыт);
            this.открыт = null;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        this.стоп(who);
        class_1937 class_19372 = who.method_37908();
        if (class_19372 instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            this.закрыть(мир);
        }
        this.сундук = null;
        this.смотрелВ = who.method_37908().method_8510();
    }
}

