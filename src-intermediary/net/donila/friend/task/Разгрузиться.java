/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Инвентарь;
import net.donila.friend.task.КСундуку;
import net.donila.friend.task.Лишнее;
import net.donila.friend.task.ПодбираетРуду;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.УВхода;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class Разгрузиться
implements Task {
    static final int RANK = 12;
    static final int СМОТРЕТЬ_КАЖДЫЕ = 20;
    static final double НАЗАД_ДАЛЬШЕ_НЕТ = 64.0;
    static final long ПЕРЕРЫВ_ЗА_МНОЙ = 600L;
    private КСундуку поход = new КСундуку(64.0);
    private Шаг шаг;
    private class_2338 решено;
    private Инвентарь.Запрос решёнЗапрос;
    private boolean кнопка;
    private boolean заМной;
    private class_1542 вещь;
    private long смотрелВ = -4611686018427387904L;
    private long закончилЗаМнойВ = -4611686018427387904L;
    private boolean кончил;

    @Override
    public String name() {
        return "идёт разгрузиться";
    }

    @Override
    public String doing() {
        return this.шаг == Шаг.НАЗАД ? "назад за вещью" : (this.поход.сундук() == null ? "" : "к сундуку " + this.поход.сундук().method_23854());
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        class_2338 сундук;
        class_1937 class_19372;
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        if (who.ordered() || who.method_6113() || who.method_5799() || who.вОбмороке() || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return false;
        }
        class_3218 мир = (class_3218)class_19372;
        Task сейчас = who.tasks().current();
        long t = мир.method_8510();
        Инвентарь.Запрос з = who.инвентарь().запрос();
        if (з != null && t - з.когда() <= 40L && Разгрузиться.прерываю(сейчас) && (сундук = who.инвентарь().сундук(who, мир, з.даль())) != null) {
            this.решено = сундук;
            this.решёнЗапрос = з;
            return true;
        }
        if (!who.switched("ходить за мной") || !(сейчас instanceof Follow) || t - this.закончилЗаМнойВ < 600L) {
            return false;
        }
        if (t - this.смотрелВ < 20L) {
            return false;
        }
        this.смотрелВ = t;
        if (!Лишнее.забит(who) || Лишнее.мест(who) == 0) {
            return false;
        }
        сундук = who.инвентарь().сундук(who, мир, 32.0);
        if (сундук == null) {
            this.смотрелВ = t + 80L;
            return false;
        }
        this.решено = сундук;
        this.решёнЗапрос = null;
        return true;
    }

    private static boolean прерываю(Task сейчас) {
        return сейчас == null || сейчас instanceof Wood || сейчас instanceof Поесть || сейчас instanceof ПодбираетРуду || сейчас instanceof Follow || сейчас instanceof NothingToDo || сейчас instanceof HomeIdle || сейчас instanceof УВхода;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кончил = false;
        this.шаг = Шаг.К_СУНДУКУ;
        long сейчас = who.method_37908().method_8510();
        if (this.решено == null) {
            this.кончил = true;
            return;
        }
        Инвентарь.Запрос з = this.решёнЗапрос;
        this.заМной = з == null;
        this.кнопка = з == null || з.кнопка();
        this.вещь = з == null ? null : з.вещь();
        this.поход = new КСундуку(з == null ? 32.0 : з.даль());
        this.поход.начать(who, this.решено, сейчас);
        who.инвентарь().снятьЗапрос();
        who.hurry(this.кнопка);
        class_1657 ты = Инвентарь.ты(who);
        if (ты != null && !who.злится()) {
            who.ответить(this.кнопка ? Lines.ИНВ_ДОГОНЮ : Lines.ИНВ_ДОМОЙ, ты);
        }
        McFriend.LOGGER.info("Боря: инвентарь — иду разгрузиться в сундук {}{}{}", new Object[]{this.решено.method_23854(), this.кнопка ? ", с «Иди за мной» — потом догоню" : "", this.вещь == null ? "" : ", потом назад за " + this.вещь.method_6983().method_7964().getString()});
        this.решено = null;
        this.решёнЗапрос = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        class_1937 class_19372;
        if (this.кончил || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        long сейчас = мир.method_8510();
        if (this.шаг == Шаг.К_СУНДУКУ) {
            switch (this.поход.тик(who, мир, сейчас)) {
                case ИДЁТ: {
                    break;
                }
                case ГОТОВО: {
                    this.назад(who, сейчас);
                    break;
                }
                case НЕ_ДОШЁЛ: {
                    who.инвентарь().неДошёл(сейчас);
                    this.кончил = true;
                }
            }
            return;
        }
        if (this.вещь == null || !this.вещь.method_5805()) {
            this.кончил = true;
            return;
        }
        Gaze.глазами(who, (class_1297)this.вещь);
        if (Pickup.достаёт(who, this.вещь)) {
            this.поход.стоп(who);
            who.притянуть(this.вещь);
            this.кончил = true;
            return;
        }
        if (!this.поход.подойти(who, this.вещь.method_24515(), 1.2) && this.поход.неВышло(сейчас)) {
            McFriend.LOGGER.info("Боря: инвентарь — назад к {} не дошёл, дело найдёт само", (Object)this.вещь.method_6983().method_7964().getString());
            this.кончил = true;
        }
    }

    private void назад(BoryaEntity who, long сейчас) {
        if (this.вещь == null || !this.вещь.method_5805() || (double)this.вещь.method_5739((class_1297)who) > 64.0) {
            this.кончил = true;
            return;
        }
        this.шаг = Шаг.НАЗАД;
        this.поход.заново(сейчас);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        this.поход.стоп(who);
        class_1937 class_19372 = who.method_37908();
        if (class_19372 instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            this.поход.закрыть(мир);
        }
        if (this.вещь != null) {
            Gaze.отпустить(who, this.вещь);
        }
        if (this.поход.положено > 0) {
            who.инвентарь().разгрузился();
        }
        if (this.заМной) {
            this.закончилЗаМнойВ = who.method_37908().method_8510();
        }
        who.hurry(false);
        this.поход.положено = 0;
        this.вещь = null;
        this.шаг = null;
    }

    private static enum Шаг {
        К_СУНДУКУ,
        НАЗАД;

    }
}

