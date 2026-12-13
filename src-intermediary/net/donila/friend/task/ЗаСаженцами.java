/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.ИзРощиДомой;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.Роща;
import net.donila.friend.task.Сажалка;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_238;
import net.minecraft.class_3218;

public final class ЗаСаженцами
implements Task {
    static final int RANK = 1;
    public static final String ИМЯ = "собирает саженцы";
    static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
    static final int СОБИРАТЬ = 1200;
    static final int ЕЩЁ_ДЕРЕВО = 600;
    static final int СОБИРАТЬ_ДОЛЬШЕ = 3600;
    private List<Роща.Срубленное> решено = List.of();
    private List<Роща.Срубленное> цель = List.of();
    private Шаг шаг = Шаг.СОБИРАТЬ;
    private long смотрелВ = -4611686018427387904L;
    private boolean кончил;
    private int начал;
    private int собирать;
    private final Посылка посылка = new Посылка();
    private final Сажалка сажалка = new Сажалка();
    private final ИзРощиДомой домой = new ИзРощиДомой();

    @Override
    public String name() {
        return switch (this.шаг.ordinal()) {
            case 1 -> "сажает рощу";
            case 2 -> "идёт домой";
            default -> ИМЯ;
        };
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
        if (сейчас - this.смотрелВ < 40L) {
            return !this.решено.isEmpty();
        }
        this.смотрелВ = сейчас;
        this.решено = List.of();
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || !Роща.можноИдти(мир, who) || Роща.сундукСМестом(мир, who, дом) == null) {
            return false;
        }
        List<Роща.Срубленное> к = who.роща().заход(мир, who);
        if (к.stream().anyMatch(с -> Роща.льёт(мир, с.низ()))) {
            return false;
        }
        this.решено = к;
        return !this.решено.isEmpty();
    }

    @Override
    public void begin(BoryaEntity who) {
        class_1937 class_19372;
        this.цель = this.решено;
        this.решено = List.of();
        this.кончил = this.цель.isEmpty();
        this.шаг = Шаг.СОБИРАТЬ;
        this.начал = who.field_6012;
        this.собирать = Math.min(3600, 1200 + Math.max(0, this.цель.size() - 1) * 600);
        this.посылка.сброс();
        this.сажалка.сброс();
        if (this.кончил || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        who.роща().отпустить();
        List<class_238> рамки = this.цель.stream().map(Роща.Срубленное::рамка).toList();
        who.хочу(ИМЯ, e -> рамки.stream().anyMatch(р -> р.method_1006(e.method_19538())) && Wood.упавшееСДерева(e.method_6983()) && !(e.method_24921() instanceof class_1657), мир.method_8510() + (long)this.собирать + 200L);
        boolean ещёРаз = this.цель.stream().allMatch(с -> с.заходов() > 0);
        McFriend.LOGGER.info("Боря: роща — иду за саженцами к деревьям ({}): {}{}{}", new Object[]{this.цель.size(), this.цель.stream().map(с -> с.низ().method_23854()).collect(Collectors.joining("; ")), ещёРаз ? ", ещё раз: нападало после" : "", this.цель.stream().anyMatch(Роща.Срубленное::вРоще) ? " (есть в роще)" : ""});
        if (!ещёРаз && Роща.тыРядом(who)) {
            Remark.сказать(who, Lines.САЖЕНЦЫ_ИДУ, this, who.роща().метки());
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        class_1937 class_19372;
        if (this.кончил || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        switch (this.шаг.ordinal()) {
            case 1: {
                if (!this.сажалка.тик(мир, who, who.роща())) break;
                McFriend.LOGGER.info("Боря: роща — посадил у срубленного {}, саженцев с собой {}", (Object)this.сажалка.посадил(), (Object)Роща.вМешке(who));
                this.дальше(мир, who);
                break;
            }
            case 2: {
                if (!this.домой.тик(мир, who)) break;
                this.кончил = true;
                break;
            }
            default: {
                List лежит = this.цель.stream().flatMap(с -> Роща.лежит(мир, с).stream()).distinct().toList();
                if (!лежит.isEmpty() && who.field_6012 - this.начал <= this.собирать) {
                    class_1542 ближе = лежит.stream().min(Comparator.comparingDouble(arg_0 -> ((BoryaEntity)who).method_5858(arg_0))).orElseThrow();
                    this.посылка.к(who, ближе.method_24515(), ближе.method_19538(), 1.5);
                    return;
                }
                who.неХочу(ИМЯ);
                who.роща().собрал(this.цель);
                if (this.посылка.идёт(who)) {
                    who.stop();
                }
                McFriend.LOGGER.info("Боря: роща — собрал у деревьев ({}), саженцев с собой {}{}", new Object[]{this.цель.size(), Роща.вМешке(who), лежит.isEmpty() ? "" : ", остальное не достал"});
                if (this.цель.stream().anyMatch(Роща.Срубленное::вРоще) && Роща.вМешке(who) > 0) {
                    this.сажалка.начать(мир, who, who.роща());
                    if (!this.сажалка.пусто()) {
                        this.шаг = Шаг.САЖАТЬ;
                        return;
                    }
                }
                this.дальше(мир, who);
            }
        }
    }

    private void дальше(class_3218 мир, BoryaEntity who) {
        if (Роща.вМешке(who) > 0) {
            who.роща().держать(мир.method_8510());
            this.кончил = true;
            return;
        }
        if (this.шаг == Шаг.САЖАТЬ && !who.запасБлоков().уСвоегоДома(who)) {
            this.шаг = Шаг.ДОМОЙ;
            this.домой.начать(who);
            return;
        }
        this.кончил = true;
    }

    @Override
    public boolean done(BoryaEntity who) {
        class_1937 class_19372;
        if (this.кончил || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return true;
        }
        class_3218 мир = (class_3218)class_19372;
        if (this.шаг == Шаг.ДОМОЙ) {
            return false;
        }
        return Роща.пораБросить(мир, who) || Роща.льёт(мир, who.method_24515());
    }

    @Override
    public void end(BoryaEntity who) {
        who.неХочу(ИМЯ);
        if (this.посылка.идёт(who)) {
            who.stop();
        }
        this.сажалка.стоп(who);
        this.сажалка.сброс();
        this.домой.стоп(who);
        class_1937 class_19372 = who.method_37908();
        if (class_19372 instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            if (!this.кончил && Роща.льёт(мир, who.method_24515())) {
                who.роща().держать(мир.method_8510());
            }
            this.смотрелВ = мир.method_8510();
        }
        this.цель = List.of();
        this.шаг = Шаг.СОБИРАТЬ;
        this.кончил = false;
    }

    @Override
    public String doing() {
        return switch (this.шаг.ordinal()) {
            case 1 -> "сажает у срубленного";
            case 2 -> "домой";
            default -> this.цель.isEmpty() ? "" : "к деревьям " + this.цель.size();
        };
    }

    private static enum Шаг {
        СОБИРАТЬ,
        САЖАТЬ,
        ДОМОЙ;

    }
}

