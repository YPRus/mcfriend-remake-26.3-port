/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Breaking;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Уход;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_2902;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3611;
import net.minecraft.class_3612;

public final class Замурован
implements Task {
    static final int RANK = 12;
    static final int ДАЛЬ = 32;
    static final int ОТКРЫТО_КЛЕТОК = 800;
    static final long ЖДЁТ = 200L;
    static final long ВОРЧИТ_РАЗ_В = 400L;
    static final double ДОСТАЁТ = 4.0;
    static final float НЕ_СЛОМАТЬ = 30.0f;
    static final int ИЩЕТ_ВЫХОД = 64;
    static final int ОТОЙТИ = 5;
    static final long ВЫХОДИТ_ТИКОВ = 400L;
    static final int КРЫША_ДО = 8;
    static final double ДОШЁЛ = 0.6;
    static final double ПОВЕРНУЛСЯ = 25.0;
    static final int ОБХОД_ДО = 4096;
    static final long ДЕРЖУ_ТИКОВ = 2400L;
    private static UUID держу;
    private static long держуС;
    private boolean история;
    private final LongOpenHashSet пробил = new LongOpenHashSet();
    private LongOpenHashSet карманНачала;
    private long закладСмотрелВ;
    private long предупредилВ = -1L;
    private final LongOpenHashSet заложено = new LongOpenHashSet();
    private boolean сломалЗаложенное;
    private long уходитС;
    private class_1657 уходитКому;
    private Lines.Фраза предупреждение;
    private long договорилВ = -1L;
    static final long ВТОРОЙ_НЕ_РАНЬШЕ = 100L;
    static final double ЗЛОЙ_БЛИЖЕ = 16.0;
    static final int ЛАВА_БЛИЖЕ = 2;
    static final long ПРОЩАЙ_ДОЛЬШЕ = 400L;
    private Фаза фаза = Фаза.ЖДЁТ;
    private long обидаБыла = -1L;
    private long с;
    private long ворчалВ;
    private class_2338 цель;
    private double сделано;
    private int взмах;
    private int шлюВ;
    private class_2338 сказалЗа;
    private long смотрелВ;
    private int поход = -1;
    private LongOpenHashSet карман;
    private class_2338 сломал;
    private class_2338 наружу;
    private boolean крышка;

    public static void держать(BoryaEntity who) {
        держу = who.method_5667();
        держуС = who.method_37908().method_8510();
    }

    private static boolean держу(BoryaEntity who, class_3218 мир) {
        if (!who.method_5667().equals(держу)) {
            return false;
        }
        if (who.враги().ближний(who, 16.0) != null || мир.method_8510() - держуС > 2400L || Sleep.тыЛёг(мир, who) || !Placed.of(мир).свежие(who.method_24515(), 32, держуС + 1L).isEmpty()) {
            держу = null;
            return false;
        }
        return true;
    }

    @Override
    public String name() {
        return "замурован";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public String doing() {
        return switch (this.фаза.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "ждёт, что откроешь";
            case 1 -> "ломает выход";
            case 2 -> "не сломать, ворчит";
            case 3 -> "выходит наружу";
            case 4 -> "уходит навсегда";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        class_3218 мир;
        block9: {
            block8: {
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block8;
                мир = (class_3218)class_19372;
                if (!who.method_6113() && !who.вОбмороке()) break block9;
            }
            return false;
        }
        if (who.замуровал() != null || Замурован.держу(who, мир)) {
            return true;
        }
        List<class_2338> свежие = Placed.of(мир).свежие(who.method_24515(), 32, this.смотрелВ);
        this.смотрелВ = мир.method_8510();
        if (свежие.isEmpty()) {
            return false;
        }
        LongOpenHashSet клетки = Замурован.закрыт(мир, who.method_24515(), null);
        if (клетки == null) {
            return false;
        }
        for (int i = свежие.size() - 1; i >= 0; --i) {
            class_2338 блок = свежие.get(i);
            if (Замурован.пусто(мир, блок, null) || Замурован.закрыт(мир, who.method_24515(), блок) != null && !Замурован.закрылСверху(мир, клетки, блок)) continue;
            class_1657 ты = мир.method_18459((double)блок.method_10263() + 0.5, (double)блок.method_10264() + 0.5, (double)блок.method_10260() + 0.5, 32.0, false);
            if (Замурован.внутри(клетки, ты)) {
                McFriend.LOGGER.info("Боря: блок {} закрыл выход, но ты внутри со мной — укрытие", (Object)блок.method_23854());
                continue;
            }
            who.замуровал(блок, ты == null ? null : ты.method_5667());
            McFriend.LOGGER.info("Боря: замуровал — блок {} закрыл последний выход, я в {}", (Object)блок.method_23854(), (Object)who.method_24515().method_23854());
            return true;
        }
        return false;
    }

    @Override
    public void begin(BoryaEntity who) {
        class_1937 class_19372;
        long сейчас = who.method_37908().method_8510();
        if (!this.история && who.замуровал() != null && (class_19372 = who.method_37908()) instanceof class_3218) {
            class_3218 мирИстории = (class_3218)class_19372;
            this.началоИстории(who, мирИстории, сейчас);
        }
        who.stop();
        this.фаза = Фаза.ЖДЁТ;
        this.с = сейчас;
        this.цель = null;
        this.сделано = 0.0;
        this.поход = -1;
        this.карман = null;
        this.крышка = false;
        if (who.замуровал() != null && (class_19372 = who.method_37908()) instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            this.карман = Замурован.закрыт(мир, who.method_24515(), null);
            this.крышка = this.карман != null && Замурован.закрыт(мир, who.method_24515(), who.замуровал()) != null;
        }
        this.сломал = null;
        this.наружу = null;
        if (who.замуровал() != null && !who.замуровал().equals((Object)this.сказалЗа)) {
            this.сказалЗа = who.замуровал();
            this.обидаБыла = who.обиделсяДо();
            who.обиделсяЗаСтену(сейчас + 1200L);
            this.ворчать(who, Lines.ЗАМУРОВАН_ЗАЧЕМ);
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        if (this.фаза == Фаза.УХОДИТ) {
            this.уходит(who, мир);
            return;
        }
        if (this.история && this.закладЗаметил(who, мир)) {
            return;
        }
        if (this.фаза == Фаза.ВЫХОДИТ) {
            this.выходит(who, мир);
            return;
        }
        if (who.замуровал() == null) {
            return;
        }
        long сейчас = мир.method_8510();
        class_1657 ты = Замурован.кто(мир, who);
        if (сейчас % 10L == 0L && ты != null && this.укрытие(who, мир, ты)) {
            return;
        }
        if (сейчас % 10L == 0L && Замурован.закрыт(мир, who.method_24515(), null) == null) {
            this.выходЕсть(who, мир);
            return;
        }
        if (this.крышка && this.сломал == null && Замурован.пусто(мир, who.замуровал(), null)) {
            this.простил(who);
            this.выкопаться(who, мир);
            return;
        }
        switch (this.фаза.ordinal()) {
            case 0: {
                if (ты != null) {
                    Gaze.глазами(who, (class_1297)ты);
                }
                if (сейчас - this.с < 200L) break;
                who.обиделсяЗаСтену(сейчас + 1200L);
                if (Замурован.следующий(мир, who) == null && !Замурован.можноВыкопать(мир, who)) {
                    this.фаза = Фаза.ВОРЧИТ;
                    this.ворчалВ = сейчас;
                    McFriend.LOGGER.info("Боря: замуровал — сломать нечего, ворчу");
                    break;
                }
                this.фаза = Фаза.ЛОМАЕТ;
                who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_ЛОМАЮ);
                McFriend.LOGGER.info("Боря: замуровал — не открыл, ломаю сам");
                break;
            }
            case 1: {
                this.ломает(who, мир);
                break;
            }
            case 2: {
                if (ты != null) {
                    Gaze.глазами(who, (class_1297)ты);
                }
                if (сейчас - this.ворчалВ < 400L) break;
                this.ворчалВ = сейчас;
                who.обиделсяЗаСтену(сейчас + 1200L);
                this.ворчать(who, Lines.ЗАМУРОВАН_ЗАЧЕМ);
            }
        }
    }

    private void ворчать(BoryaEntity who, class_2960 вид) {
        class_3218 мир;
        class_1937 class_19372 = who.method_37908();
        if (class_19372 instanceof class_3218 && (class_19372 = Замурован.кто(мир = (class_3218)class_19372, who)) instanceof class_1657) {
            class_1937 ты = class_19372;
            who.ворчать(вид, Set.of(), (class_1657)ты);
        }
    }

    private static class_1657 кто(class_3218 мир, BoryaEntity who) {
        return who.замуровалКто() == null ? мир.method_18460((class_1297)who, 64.0) : мир.method_18470(who.замуровалКто());
    }

    private void простил(BoryaEntity who) {
        who.обиделсяДо(this.обидаБыла);
        McFriend.LOGGER.info("Боря: замуровал — ты сам откопал, не злюсь");
    }

    private void выходЕсть(BoryaEntity who, class_3218 мир) {
        if (this.сломал == null) {
            this.простил(who);
        }
        class_2338 от = this.сломал != null ? this.сломал : who.замуровал();
        class_2338 куда = от == null || this.карман == null ? null : Замурован.наружу(мир, who.method_24515(), от, this.карман);
        McFriend.LOGGER.info("Боря: замуровал — выход есть{}", куда == null ? ", всё" : ", выхожу в " + куда.method_23854());
        this.уйти(who, мир, куда);
    }

    private void выкопаться(BoryaEntity who, class_3218 мир) {
        class_2338 куда = Замурован.наверху(мир, who.method_24515());
        McFriend.LOGGER.info("Боря: замуровал — выкапываюсь{}", куда == null ? ", некуда" : " в " + куда.method_23854());
        this.уйти(who, мир, куда);
    }

    private void уйти(BoryaEntity who, class_3218 мир, class_2338 куда) {
        who.замуровал(null, null);
        this.сказалЗа = null;
        who.eyes().отпустить();
        who.hurry(false);
        if (куда != null && who.sendTo(куда)) {
            this.фаза = Фаза.ВЫХОДИТ;
            this.наружу = куда;
            this.с = мир.method_8510();
            this.поход = who.trip();
        } else {
            this.конецИстории("выход есть, идти некуда");
        }
    }

    private void нечегоЛомать(BoryaEntity who, class_3218 мир) {
        if (Замурован.можноВыкопать(мир, who)) {
            this.выкопаться(who, мир);
            return;
        }
        McFriend.LOGGER.info("Боря: замуровал — сломать нечего, ворчу");
        this.фаза = Фаза.ВОРЧИТ;
        this.ворчалВ = мир.method_8510();
    }

    private void выходит(BoryaEntity who, class_3218 мир) {
        double dz;
        boolean дошёл;
        double dx = (double)this.наружу.method_10263() + 0.5 - who.method_23317();
        boolean bl = дошёл = dx * dx + (dz = (double)this.наружу.method_10260() + 0.5 - who.method_23321()) * dz <= 0.36;
        if (!дошёл && мир.method_8510() % 10L == 0L) {
            class_2338 твой;
            List<class_2338> свежие = Placed.of(мир).свежие(who.method_24515(), 32, this.с - 20L);
            LongOpenHashSet клетки = свежие.isEmpty() ? null : Замурован.закрыт(мир, who.method_24515(), null);
            class_2338 class_23382 = твой = клетки == null ? null : Замурован.закрывший(мир, who, свежие);
            if (твой != null) {
                McFriend.LOGGER.info("Боря: замуровал — выхожу, а ты закрыл проход блоком {}: ломаю его", (Object)твой.method_23854());
                this.снова(who, мир, клетки, твой);
                return;
            }
        }
        if (дошёл || who.trip() != this.поход || мир.method_8510() - this.с > 400L) {
            LongOpenHashSet клетки;
            if (who.trip() == this.поход) {
                who.stop();
            }
            this.поход = -1;
            LongOpenHashSet longOpenHashSet = клетки = дошёл ? null : Замурован.закрыт(мир, who.method_24515(), null);
            if (клетки != null) {
                McFriend.LOGGER.info("Боря: замуровал — встал в {}, а выхода нет: не вышел, ломаю дальше", (Object)who.method_24515().method_23854());
                this.снова(who, мир, клетки, null);
                return;
            }
            McFriend.LOGGER.info("Боря: замуровал — вышел, я в {}", (Object)who.method_24515().method_23854());
            this.фаза = Фаза.ЖДЁТ;
            this.конецИстории("вышел");
        }
    }

    private void снова(BoryaEntity who, class_3218 мир, LongOpenHashSet клетки, class_2338 твой) {
        if (who.trip() == this.поход) {
            who.stop();
        }
        this.поход = -1;
        class_1657 ты = мир.method_18460((class_1297)who, 64.0);
        who.замуровал(твой != null ? твой : who.method_24515(), ты == null ? null : ты.method_5667());
        this.карман = клетки;
        this.крышка = false;
        this.цель = null;
        this.фаза = Фаза.ЛОМАЕТ;
    }

    private static class_2338 закрывший(class_3218 мир, BoryaEntity who, List<class_2338> свежие) {
        class_2338 блок;
        int i;
        class_2338 ноги = who.method_24515();
        for (i = свежие.size() - 1; i >= 0; --i) {
            блок = свежие.get(i);
            if (Замурован.пусто(мир, блок, null) || !Замурован.можноСломать(мир, блок) || Замурован.закрыт(мир, ноги, блок) != null) continue;
            return блок;
        }
        for (i = свежие.size() - 1; i >= 0; --i) {
            блок = свежие.get(i);
            if (Замурован.пусто(мир, блок, null) || !Замурован.можноСломать(мир, блок) || !(блок.method_10262((class_2382)ноги) <= 36.0)) continue;
            return блок;
        }
        return null;
    }

    private void ломает(BoryaEntity who, class_3218 мир) {
        if (this.цель == null || мир.method_8320(this.цель).method_26215()) {
            LongOpenHashSet клетки = Замурован.закрыт(мир, who.method_24515(), null);
            if (клетки == null) {
                this.выходЕсть(who, мир);
                return;
            }
            this.карман = клетки;
            this.цель = Замурован.следующий(мир, who);
            this.сделано = 0.0;
            if (this.цель == null) {
                this.нечегоЛомать(who, мир);
                return;
            }
            McFriend.LOGGER.info("Боря: замуровал — ломаю {}", (Object)this.цель.method_23854());
        }
        class_2338 где = this.цель;
        class_2680 блок = мир.method_8320(где);
        class_243 середина = class_243.method_24953((class_2382)где);
        if (who.method_33571().method_1022(середина) > 4.0) {
            if (who.trip() != this.поход && who.field_6012 - this.шлюВ >= 40) {
                class_2338 ближе = Замурован.поближе(мир, who, где);
                if (ближе.equals((Object)who.method_24515())) {
                    this.цель = null;
                    this.нечегоЛомать(who, мир);
                    return;
                }
                this.шлюВ = who.field_6012;
                who.eyes().отпустить();
                who.hurry(true);
                who.sendTo(ближе);
                this.поход = who.trip();
            }
            return;
        }
        if (who.trip() == this.поход) {
            who.stop();
        }
        this.поход = -1;
        Gaze.глазами(who, середина);
        double вбокX = середина.field_1352 - who.method_23317();
        double вбокZ = середина.field_1350 - who.method_23321();
        if (вбокX * вбокX + вбокZ * вбокZ > 1.0 && Gaze.вбокДо((class_1308)who, середина) > 25.0) {
            return;
        }
        if (this.взмах++ % 5 == 0) {
            who.method_6104(class_1268.field_5808);
            class_2498 звук = блок.method_26231();
            мир.method_8396(null, где, звук.method_10596(), class_3419.field_15245, (звук.method_10597() + 1.0f) / 8.0f, звук.method_10599() * 0.5f);
        }
        this.сделано += 1.0 / Math.max(1.0, Breaking.ticks((class_1922)мир, где, блок, (class_1309)who));
        мир.method_8517(who.method_5628(), где, Math.min(9, (int)(this.сделано * 10.0)));
        if (this.сделано >= 1.0) {
            мир.method_8517(who.method_5628(), где, -1);
            мир.method_8651(где, true, (class_1297)who);
            this.сломал = где;
            this.цель = null;
            this.пробил.add(где.method_10063());
            if (this.заложено.contains(где.method_10063())) {
                this.сломалЗаложенное = true;
                McFriend.LOGGER.info("Боря: замуровал — снова сломал то, что ты заложил после предупреждения");
            }
        }
    }

    private static class_2338 следующий(class_3218 мир, BoryaEntity who) {
        class_2338 ключ = who.замуровал();
        class_2338 ноги = who.method_24515();
        if (ключ != null && Замурован.можноСломать(мир, ключ)) {
            return ключ;
        }
        LongOpenHashSet клетки = Замурован.закрыт(мир, ноги, null);
        if (клетки == null) {
            return null;
        }
        Placed отметки = Placed.of(мир);
        LongOpenHashSet смотрел = new LongOpenHashSet();
        ArrayList<class_2338> твои = new ArrayList<class_2338>();
        LongIterator longIterator = клетки.iterator();
        while (longIterator.hasNext()) {
            long к = (Long)longIterator.next();
            class_2338 клетка = class_2338.method_10092((long)к);
            List<class_2338> вокруг = Замурован.стены(клетка);
            вокруг.add(клетка.method_10074());
            for (class_2338 с2 : вокруг) {
                if (!смотрел.add(с2.method_10063()) || !отметки.есть(с2) || !Замурован.можноСломать(мир, с2)) continue;
                твои.add(с2);
            }
        }
        if (твои.isEmpty()) {
            return null;
        }
        твои.sort(Comparator.comparingDouble(с -> с.method_10262((class_2382)ноги)));
        for (class_2338 с3 : твои.subList(0, Math.min(64, твои.size()))) {
            if (Замурован.закрыт(мир, ноги, с3) != null) continue;
            return с3;
        }
        return (class_2338)твои.get(0);
    }

    private static List<class_2338> стены(class_2338 клетка) {
        ArrayList<class_2338> вокруг = new ArrayList<class_2338>(List.of(клетка.method_10086(2)));
        for (class_2350 сторона : class_2350.class_2353.field_11062) {
            вокруг.add(клетка.method_10093(сторона));
            вокруг.add(клетка.method_10084().method_10093(сторона));
        }
        return вокруг;
    }

    private static boolean можноВыкопать(class_3218 мир, BoryaEntity who) {
        LongOpenHashSet клетки = Замурован.закрыт(мир, who.method_24515(), null);
        if (клетки == null) {
            return false;
        }
        Placed отметки = Placed.of(мир);
        LongIterator longIterator = клетки.iterator();
        while (longIterator.hasNext()) {
            long к = (Long)longIterator.next();
            for (class_2338 с : Замурован.стены(class_2338.method_10092((long)к))) {
                if (Замурован.пусто(мир, с, null) || отметки.есть(с) || !Замурован.можноСломать(мир, с)) continue;
                return true;
            }
        }
        return false;
    }

    private static class_2338 наверху(class_3218 мир, class_2338 ноги) {
        class_2338 лучшая = null;
        int лучше = 9;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                int z;
                int x;
                class_2338 место;
                int разница;
                if (dx == 0 && dz == 0 || (разница = Math.abs((место = new class_2338(x = ноги.method_10263() + dx * 5, мир.method_8624(class_2902.class_2903.field_13203, x, z = ноги.method_10260() + dz * 5), z)).method_10264() - ноги.method_10264())) >= лучше || !мир.method_8316(место).method_15769() || !мир.method_8316(место.method_10074()).method_15769()) continue;
                лучше = разница;
                лучшая = место;
            }
        }
        return лучшая;
    }

    private static class_2338 поближе(class_3218 мир, BoryaEntity who, class_2338 блок) {
        LongOpenHashSet клетки = Замурован.закрыт(мир, who.method_24515(), null);
        class_2338 лучшая = who.method_24515();
        if (клетки != null) {
            double даль = Double.MAX_VALUE;
            LongIterator longIterator = клетки.iterator();
            while (longIterator.hasNext()) {
                long к = (Long)longIterator.next();
                class_2338 клетка = class_2338.method_10092((long)к);
                if (!(клетка.method_10262((class_2382)блок) < даль)) continue;
                даль = клетка.method_10262((class_2382)блок);
                лучшая = клетка;
            }
        }
        return лучшая;
    }

    private static boolean можноСломать(class_3218 мир, class_2338 где) {
        class_2680 блок = мир.method_8320(где);
        float прочность = блок.method_26214((class_1922)мир, где);
        return !блок.method_26215() && прочность >= 0.0f && прочность < 30.0f;
    }

    private void началоИстории(BoryaEntity who, class_3218 мир, long сейчас) {
        this.история = true;
        this.пробил.clear();
        this.заложено.clear();
        this.предупредилВ = -1L;
        this.предупреждение = null;
        this.договорилВ = -1L;
        this.сломалЗаложенное = false;
        this.карманНачала = Замурован.закрыт(мир, who.method_24515(), null);
        this.закладСмотрелВ = сейчас;
        McFriend.LOGGER.info("Боря: замуровал — история со стеной началась");
    }

    private void конецИстории(String почему) {
        if (this.история) {
            McFriend.LOGGER.info("Боря: замуровал — история со стеной кончилась ({}), предупреждение забыто", (Object)почему);
        }
        this.история = false;
        this.пробил.clear();
        this.заложено.clear();
        this.предупредилВ = -1L;
        this.предупреждение = null;
        this.договорилВ = -1L;
        this.сломалЗаложенное = false;
        this.карманНачала = null;
    }

    private static boolean внутри(LongOpenHashSet клетки, class_1657 ты) {
        return клетки != null && ты != null && !ты.method_7325() && (клетки.contains(ты.method_24515().method_10063()) || клетки.contains(ты.method_24515().method_10074().method_10063()));
    }

    private boolean укрытие(BoryaEntity who, class_3218 мир, class_1657 ты) {
        LongOpenHashSet клетки = Замурован.закрыт(мир, who.method_24515(), null);
        if (!Замурован.внутри(клетки, ты)) {
            return false;
        }
        McFriend.LOGGER.info("Боря: замуровал — ты запрыгнул ко мне: укрытие, не злюсь");
        if (this.цель != null) {
            мир.method_8517(who.method_5628(), this.цель, -1);
            this.цель = null;
        }
        who.обиделсяДо(this.обидаБыла);
        who.замуровал(null, null);
        this.сказалЗа = null;
        this.фаза = Фаза.ЖДЁТ;
        this.конецИстории("укрытие");
        Remark.сказать(who, Lines.ЗАМУРОВАН_УКРЫТИЕ, null);
        Gaze.глазами(who, (class_1297)ты);
        return true;
    }

    private boolean вПроходе(class_2338 где) {
        long к = где.method_10063();
        if (this.пробил.contains(к)) {
            return true;
        }
        if (this.карманНачала != null && this.карманНачала.contains(к)) {
            return false;
        }
        for (class_2350 сторона : class_2350.values()) {
            if (!this.пробил.contains(где.method_10093(сторона).method_10063())) continue;
            return true;
        }
        return false;
    }

    private static boolean злойРядом(BoryaEntity who, class_1657 ты) {
        for (class_1308 м : who.враги().злые()) {
            if (!м.method_5805() || !((double)м.method_5739((class_1297)who) <= 16.0) && (ты == null || !((double)м.method_5739((class_1297)ты) <= 16.0))) continue;
            return true;
        }
        return false;
    }

    private static boolean лаваУ(class_3218 мир, class_2338 где) {
        for (class_2338 с : class_2338.method_10097((class_2338)где.method_10069(-2, -2, -2), (class_2338)где.method_10069(2, 2, 2))) {
            class_2680 б = мир.method_8320(с);
            if (!б.method_26227().method_15767(class_3486.field_15518) && !б.method_26164(class_3481.field_21952)) continue;
            return true;
        }
        return false;
    }

    private boolean закладЗаметил(BoryaEntity who, class_3218 мир) {
        if (мир.method_8510() % 5L != 0L) {
            return false;
        }
        long сейчас = мир.method_8510();
        if (this.предупредилВ >= 0L && this.договорилВ < 0L && who.bubble().фразаСейчас() != this.предупреждение) {
            this.договорилВ = сейчас;
            McFriend.LOGGER.info("Боря: замуровал — договорил предупреждение: дальше заклад в счёт");
        }
        List<class_2338> свежие = Placed.of(мир).свежие(who.method_24515(), 32, this.закладСмотрелВ);
        this.закладСмотрелВ = сейчас;
        for (class_2338 где : свежие) {
            if (Замурован.пусто(мир, где, null) || !this.вПроходе(где)) continue;
            class_1657 ты = мир.method_18459((double)где.method_10263() + 0.5, (double)где.method_10264() + 0.5, (double)где.method_10260() + 0.5, 32.0, false);
            LongOpenHashSet клетки = Замурован.закрыт(мир, who.method_24515(), null);
            if (Замурован.внутри(клетки, ты)) {
                McFriend.LOGGER.info("Боря: заклад {} — ты внутри со мной, укрытие, не в счёт", (Object)где.method_23854());
                continue;
            }
            if (Замурован.злойРядом(who, ты)) {
                McFriend.LOGGER.info("Боря: заклад {} — рядом злой, ты мог закрывать от него, не в счёт", (Object)где.method_23854());
                continue;
            }
            if (Замурован.лаваУ(мир, где)) {
                McFriend.LOGGER.info("Боря: заклад {} — у прохода лава или огонь, не в счёт", (Object)где.method_23854());
                continue;
            }
            if (this.предупредилВ < 0L) {
                this.предупредилВ = сейчас;
                this.заложено.add(где.method_10063());
                this.сломалЗаложенное = false;
                McFriend.LOGGER.info("Боря: заклад {} — ты заложил мой проход, предупреждаю", (Object)где.method_23854());
                Уход.предупредить(who, ты);
                this.предупреждение = who.bubble().фразаСейчас();
                this.договорилВ = this.предупреждение == null ? сейчас : -1L;
                continue;
            }
            if (this.договорилВ < 0L || сейчас - this.предупредилВ < 100L || !this.сломалЗаложенное) {
                this.заложено.add(где.method_10063());
                McFriend.LOGGER.info("Боря: заклад {} — {}", (Object)где.method_23854(), (Object)(this.договорилВ < 0L ? "ещё говорю предупреждение, за тот же раз" : (сейчас - this.предупредилВ < 100L ? "одним махом с прошлым, одно предупреждение" : "заложенное ещё не сломал, не в счёт")));
                continue;
            }
            this.уходить(who, мир, ты);
            return true;
        }
        return false;
    }

    private void уходить(BoryaEntity who, class_3218 мир, class_1657 ты) {
        McFriend.LOGGER.info("Боря: ты снова заложил мой проход после предупреждения — ухожу навсегда");
        if (this.цель != null) {
            мир.method_8517(who.method_5628(), this.цель, -1);
            this.цель = null;
        }
        if (who.trip() == this.поход) {
            who.stop();
        }
        who.stop();
        this.поход = -1;
        this.фаза = Фаза.УХОДИТ;
        this.уходитС = мир.method_8510();
        this.уходитКому = ты;
        Уход.сказатьПрощай(who, ты);
    }

    private void уходит(BoryaEntity who, class_3218 мир) {
        long прошло;
        if (this.уходитКому != null && this.уходитКому.method_5805()) {
            Gaze.глазами(who, (class_1297)this.уходитКому);
        }
        if ((прошло = мир.method_8510() - this.уходитС) > 10L && !who.bubble().говорит() || прошло > 400L) {
            this.конецИстории("ушёл навсегда");
            Уход.уйти(who, мир);
        }
    }

    @Override
    public void end(BoryaEntity who) {
        class_1937 class_19372;
        if (this.фаза == Фаза.УХОДИТ && (class_19372 = who.method_37908()) instanceof class_3218) {
            class_3218 мирУхода = (class_3218)class_19372;
            if (!who.method_31481()) {
                this.конецИстории("ушёл навсегда");
                Уход.уйти(who, мирУхода);
            }
        }
        if ((class_19372 = who.method_37908()) instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            if (this.цель != null) {
                мир.method_8517(who.method_5628(), this.цель, -1);
            }
        }
        this.цель = null;
        if (who.trip() == this.поход) {
            who.stop();
        }
        this.поход = -1;
        this.фаза = Фаза.ЖДЁТ;
        who.hurry(false);
        who.eyes().отпустить();
    }

    @Override
    public boolean done(BoryaEntity who) {
        class_3218 мир;
        class_1937 class_19372;
        return who.замуровал() == null && this.фаза != Фаза.ВЫХОДИТ && this.фаза != Фаза.УХОДИТ && (!((class_19372 = who.method_37908()) instanceof class_3218) || !Замурован.держу(who, мир = (class_3218)class_19372));
    }

    public static LongOpenHashSet закрыт(class_3218 мир, class_2338 ноги, class_2338 без) {
        LongOpenHashSet видел = new LongOpenHashSet();
        return Замурован.обойти(мир, ноги, без, видел, к -> видел.size() > 800) != null ? null : видел;
    }

    private static boolean закрылСверху(class_3218 мир, LongOpenHashSet клетки, class_2338 блок) {
        for (int h = 1; h <= 8; ++h) {
            if (Замурован.пусто(мир, блок.method_10086(h), null)) continue;
            return false;
        }
        boolean над = false;
        LongIterator longIterator = клетки.iterator();
        while (longIterator.hasNext()) {
            long к = (Long)longIterator.next();
            class_2338 крыша = Замурован.крыша(мир, class_2338.method_10092((long)к));
            if (крыша == null) {
                return false;
            }
            над |= крыша.equals((Object)блок);
        }
        return над;
    }

    private static class_2338 крыша(class_3218 мир, class_2338 клетка) {
        for (int h = 1; h <= 8; ++h) {
            class_2338 над = клетка.method_10086(h);
            if (Замурован.пусто(мир, над, null)) continue;
            return над;
        }
        return null;
    }

    private static class_2338 наружу(class_3218 мир, class_2338 ноги, class_2338 дырка, LongOpenHashSet карман) {
        return Замурован.обойти(мир, ноги, null, new LongOpenHashSet(), к -> {
            double dx = к.method_10263() - дырка.method_10263();
            double dz = к.method_10260() - дырка.method_10260();
            return !карман.contains(к.method_10063()) && dx * dx + dz * dz >= 25.0 && !Замурован.пусто(мир, к.method_10074(), null) && мир.method_8316(к).method_15769();
        });
    }

    private static class_2338 обойти(class_3218 мир, class_2338 ноги, class_2338 без, LongOpenHashSet видел, Predicate<class_2338> хватит) {
        ArrayDeque<class_2338> очередь = new ArrayDeque<class_2338>();
        очередь.add(ноги.method_10062());
        видел.add(ноги.method_10063());
        while (!очередь.isEmpty() && видел.size() < 4096) {
            class_2338 к = (class_2338)очередь.poll();
            if (хватит.test(к)) {
                return к;
            }
            for (class_2350 сторона : class_2350.class_2353.field_11062) {
                class_2338 т = к.method_10093(сторона);
                if (Замурован.пусто(мир, т, без) && Замурован.пусто(мир, т.method_10084(), без)) {
                    Замурован.добавить(т, видел, очередь);
                    continue;
                }
                if (!Замурован.пусто(мир, к.method_10086(2), без) || !Замурован.пусто(мир, т.method_10084(), без) || !Замурован.пусто(мир, т.method_10086(2), без)) continue;
                Замурован.добавить(т.method_10084(), видел, очередь);
            }
            if (Замурован.пусто(мир, к.method_10074(), без)) {
                Замурован.добавить(к.method_10074(), видел, очередь);
            }
            if (!мир.method_8316(к).method_39360((class_3611)class_3612.field_15910) || !Замурован.пусто(мир, к.method_10084(), без)) continue;
            Замурован.добавить(к.method_10084(), видел, очередь);
        }
        return null;
    }

    private static void добавить(class_2338 где, LongOpenHashSet видел, ArrayDeque<class_2338> очередь) {
        if (видел.add(где.method_10063())) {
            очередь.add(где);
        }
    }

    private static boolean пусто(class_3218 мир, class_2338 где, class_2338 без) {
        if (где.equals((Object)без) || !мир.method_8477(где)) {
            return true;
        }
        class_2680 блок = мир.method_8320(где);
        return блок.method_26220((class_1922)мир, где).method_1110() || блок.method_26164(class_3481.field_15494) || блок.method_26164(class_3481.field_25147) || блок.method_26164(class_3481.field_15491);
    }

    private static enum Фаза {
        ЖДЁТ,
        ЛОМАЕТ,
        ВОРЧИТ,
        ВЫХОДИТ,
        УХОДИТ;

    }
}

