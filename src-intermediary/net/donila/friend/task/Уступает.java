/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Escape;
import net.donila.friend.move.Route;
import net.donila.friend.move.Стройка;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_3218;

public final class Уступает
implements Task {
    static final int RANK = 11;
    public static final int БЛИЖЕ = 2;
    static final int ВНИЗ = 2;
    static final int ВВЕРХ = 1;
    static final int ОТОЙТИ = 3;
    static final long ПОМНИТ = 200L;
    static final int ОБЗОР = 16;
    static final double ПОВЕРНУЛСЯ = 30.0;
    static final int ГЛЯДИТ_ТИКОВ = 20;
    static final int ПЯТИТСЯ_ТИКОВ = 80;
    static final long СЧЁТ_ПОМНИТ = 1200L;
    static final int РАЗ_ОТ = 3;
    static final int РАЗ_ДО = 5;
    static final int ПОДАЛЬШЕ = 8;
    static final int ИДЁТ_ТИКОВ = 200;
    private Шаг шаг = Шаг.ГЛЯДИТ;
    private boolean кончил;
    private int тиков;
    private class_243 точка;
    private class_2338 новый;
    private boolean целился;
    private class_2338 клетка;
    private long смотрелВ;
    private int раз;
    private long разВ;
    private int нужноРаз;
    private int поход = -1;

    @Override
    public String name() {
        return "уступает";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.шаг.словами;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        class_3218 мир;
        block10: {
            block9: {
                if (who.tasks().current() == this) {
                    return !this.кончил;
                }
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block9;
                мир = (class_3218)class_19372;
                if (!who.method_6113() && !who.вОбмороке() && !who.ordered() && who.tasks().безДела()) break block10;
            }
            return false;
        }
        long сейчас = мир.method_8510();
        if (this.смотрелВ == 0L) {
            this.смотрелВ = сейчас;
            return false;
        }
        long сЧего = Math.max(this.смотрелВ, сейчас - 200L);
        this.смотрелВ = сейчас;
        if (who.целишьсяВ() != null && who.целишьсяКогда() >= сЧего) {
            this.клетка = this.новый = who.целишьсяВ();
            this.целился = true;
            return true;
        }
        if (who.тесно()) {
            return false;
        }
        if (who.сломалГде() != null && who.сломалКогда() >= сЧего && Уступает.наЕгоВысоте(who, who.сломалГде())) {
            this.клетка = this.новый = who.сломалГде();
            this.целился = false;
            return true;
        }
        ArrayList<class_2338> новые = new ArrayList<class_2338>(Placed.of(мир).свежие(who.method_24515(), 2, сЧего));
        новые.removeIf(блок -> !Уступает.наЕгоВысоте(who, блок));
        if (новые.isEmpty()) {
            return false;
        }
        this.новый = (class_2338)новые.get(новые.size() - 1);
        this.клетка = null;
        this.целился = false;
        return true;
    }

    static boolean наЕгоВысоте(BoryaEntity who, class_2338 блок) {
        int выше = блок.method_10264() - who.method_31478();
        return выше >= -2 && выше <= 1;
    }

    @Override
    public void begin(BoryaEntity who) {
        long сейчас = who.method_37908().method_8510();
        this.кончил = false;
        this.шаг = Шаг.ГЛЯДИТ;
        this.тиков = 0;
        this.поход = -1;
        who.stop();
        who.крадётся(true);
        class_1657 ты = this.целился ? who.method_37908().method_18460((class_1297)who, 8.0) : null;
        this.точка = ты != null ? ты.method_33571() : class_243.method_24953((class_2382)this.новый);
        who.eyes().смотреть(this.точка, false);
        if (this.нужноРаз == 0 || сейчас - this.разВ > 1200L) {
            this.раз = 0;
            this.нужноРаз = 3 + who.method_59922().method_43048(3);
        }
        ++this.раз;
        this.разВ = сейчас;
        McFriend.LOGGER.info("Боря: мешаю строить — {} {}, пятюсь, {}-й раз из {}", new Object[]{this.целился ? "ты целишься в мою клетку" : (this.клетка != null ? "ты сломал блок" : "твой блок"), this.новый.method_23854(), this.раз, this.нужноРаз});
    }

    @Override
    public void tick(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            this.кончил = true;
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        ++this.тиков;
        switch (this.шаг.ordinal()) {
            case 0: {
                who.eyes().смотреть(this.точка, false);
                if (!(Gaze.вбокДо((class_1308)who, this.точка) <= 30.0) && this.тиков < 20) break;
                this.шаг = Шаг.ПЯТИТСЯ;
                this.тиков = 0;
                break;
            }
            case 1: {
                Стройка стройка = this.стройка(мир, who);
                if (стройка.body(who.method_24515()) >= 3) {
                    this.отошёл(who, мир, стройка);
                    break;
                }
                if (this.тиков <= 80 && Fear.шагНазад(who, this.точка) || this.пойти(who, мир, стройка, 3, Шаг.ОБХОДИТ)) break;
                this.кончил = true;
                break;
            }
            case 2: {
                if (who.trip() == this.поход && this.тиков <= 200) break;
                this.отошёл(who, мир, this.стройка(мир, who));
                break;
            }
            case 3: {
                if (who.trip() == this.поход && this.тиков <= 200) break;
                this.кончил = true;
            }
        }
    }

    private void отошёл(BoryaEntity who, class_3218 мир, Стройка стройка) {
        if (this.раз >= this.нужноРаз && !who.switched("ходить за мной") && !who.тесно() && this.пойти(who, мир, стройка, 8, Шаг.ПОДАЛЬШЕ)) {
            McFriend.LOGGER.info("Боря: мешаю строить — пятился {} раз, ухожу подальше", (Object)this.раз);
            this.раз = 0;
            this.нужноРаз = 0;
            return;
        }
        this.кончил = true;
    }

    private boolean пойти(BoryaEntity who, class_3218 мир, Стройка стройка, int докуда, Шаг какой) {
        Route куда = Escape.find((class_1922)мир, who.method_24515(), who.body(), стройка, докуда);
        if (куда.moves().isEmpty()) {
            return false;
        }
        class_2338 конец = куда.moves().get(куда.moves().size() - 1).to();
        if (стройка.body(конец) < докуда || !who.sendTo(конец)) {
            return false;
        }
        who.крадётся(false);
        who.eyes().отпустить();
        this.шаг = какой;
        this.тиков = 0;
        this.поход = who.trip();
        return true;
    }

    private Стройка стройка(class_3218 мир, BoryaEntity who) {
        ArrayList<class_2338> блоки = new ArrayList<class_2338>(Placed.of(мир).свежие(who.method_24515(), 16, мир.method_8510() - 200L));
        блоки.removeIf(блок -> !Уступает.наЕгоВысоте(who, блок));
        if (this.клетка != null) {
            блоки.add(this.клетка);
        }
        return new Стройка(блоки);
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.поход >= 0 && who.trip() == this.поход) {
            who.stop();
        }
        who.крадётся(false);
        who.eyes().отпустить();
        this.кончил = false;
        this.поход = -1;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    private static enum Шаг {
        ГЛЯДИТ("глядит, что там"),
        ПЯТИТСЯ("пятится"),
        ОБХОДИТ("обходит"),
        ПОДАЛЬШЕ("уходит подальше");

        final String словами;

        private Шаг(String словами) {
            this.словами = словами;
        }
    }
}

