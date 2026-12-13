/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.Task;
import net.donila.friend.task.ДоСундука;
import net.donila.friend.task.Роща;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class СаженцыВСундук
implements Task {
    static final int RANK = 1;
    public static final String ИМЯ = "кладёт саженцы в сундук";
    static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
    private class_2338 решено;
    private boolean кончил;
    private long смотрелВ = -4611686018427387904L;
    private final ДоСундука сундук = new ДоСундука();

    @Override
    public String name() {
        return ИМЯ;
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        class_3218 мир;
        block8: {
            block7: {
                if (who.tasks().current() == this) {
                    return !this.кончил;
                }
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block7;
                мир = (class_3218)class_19372;
                if (Роща.свободен(who)) break block8;
            }
            return false;
        }
        long сейчас = мир.method_8510();
        Роща роща = who.роща();
        boolean следом = роща.держит(сейчас);
        if (сейчас - this.смотрелВ < 40L && !следом) {
            return this.решено != null;
        }
        this.смотрелВ = сейчас;
        this.решено = null;
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || Роща.вМешке(who) == 0 || !следом && !who.запасБлоков().уСвоегоДома(who)) {
            return false;
        }
        if (роща.досадитьЕщё(мир) || роща.пораСажать(мир, who)) {
            return false;
        }
        this.решено = Роща.сундукСМестом(мир, who, дом);
        return this.решено != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кончил = this.решено == null;
        who.роща().отпустить();
        if (!this.кончил) {
            this.сундук.начать(who, this.решено);
            McFriend.LOGGER.info("Боря: роща — несу {} саженцев в сундук {}", (Object)Роща.вМешке(who), (Object)this.решено.method_23854());
        }
        this.решено = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        class_1937 class_19372;
        if (this.кончил || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        ДоСундука.Итог итог = this.сундук.тик(мир, who, ящик -> Box.move(who.bag(), ящик, Роща::саженец, Integer.MAX_VALUE));
        if (итог != ДоСундука.Итог.ИДЁТ) {
            McFriend.LOGGER.info("Боря: роща — саженцы в сундук: {}, с собой осталось {}", (Object)(итог == ДоСундука.Итог.ГОТОВО ? "положил" : "не дошёл"), (Object)Роща.вМешке(who));
            this.кончил = true;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (class_19372 instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            this.сундук.закрыть(мир);
            this.смотрелВ = мир.method_8510();
        }
        this.сундук.стоп(who);
        this.кончил = false;
    }

    @Override
    public String doing() {
        return this.сундук.сундук() == null ? "" : "к сундуку " + this.сундук.сундук().method_23854();
    }
}

