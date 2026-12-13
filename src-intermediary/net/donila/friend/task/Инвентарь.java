/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Task;
import net.donila.friend.task.Лишнее;
import net.minecraft.class_1277;
import net.minecraft.class_1301;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2487;
import net.minecraft.class_3218;

public final class Инвентарь {
    public static final double С_КНОПКОЙ = 32.0;
    public static final double БЕЗ_КНОПКИ = 64.0;
    public static final double ТЫ_БЛИЖЕ = 10.0;
    static final long ВЫКИНУЛ_ПЕРЕРЫВ = 1200L;
    static final long НЕ_ДОШЁЛ_ПЕРЕРЫВ = 2400L;
    static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
    private Запрос запрос;
    private boolean предупредил;
    private long выкинулФразаВ = -4611686018427387904L;
    private long неДошёлДо = -4611686018427387904L;
    private long смотрелВ = -4611686018427387904L;
    private class_1542 некудаПро;
    private long некудаДо;
    static final int НЕКУДА_ПЕРЕРЫВ = 100;

    public Запрос запрос() {
        return this.запрос;
    }

    void снятьЗапрос() {
        this.запрос = null;
    }

    void разгрузился() {
        this.предупредил = false;
    }

    void неДошёл(long сейчас) {
        this.неДошёлДо = сейчас + 2400L;
    }

    class_2338 сундук(BoryaEntity who, class_3218 мир, double даль) {
        return мир.method_8510() < this.неДошёлДо ? null : Лишнее.сундук(who, мир, даль);
    }

    public static class_1657 ты(BoryaEntity who) {
        return who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 10.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
    }

    public void подбор(BoryaEntity who, class_238 коробка, Predicate<class_1542> берёт) {
        class_1277 мешок;
        class_3218 мир;
        block6: {
            block5: {
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block5;
                мир = (class_3218)class_19372;
                class_19372 = who.bag();
                if (!(class_19372 instanceof class_1277)) break block5;
                мешок = (class_1277)class_19372;
                if (Лишнее.забит(who)) break block6;
            }
            return;
        }
        long сейчас = мир.method_8510();
        this.предупредить(who, мир, сейчас);
        if (this.запрос != null && сейчас - this.запрос.когда() <= 40L) {
            return;
        }
        for (class_1542 e2 : мир.method_8390(class_1542.class, коробка, e -> e.method_5805() && берёт.test((class_1542)e) && !мешок.method_27070(e.method_6983()))) {
            boolean подарок;
            if (e2 == this.некудаПро && сейчас < this.некудаДо || !(подарок = e2.method_24921() instanceof class_1657) && !Лишнее.нужнаДелу(who, e2)) continue;
            this.неВлезло(who, мир, e2, подарок, сейчас);
            return;
        }
    }

    private void неВлезло(BoryaEntity who, class_3218 мир, class_1542 e, boolean подарок, long сейчас) {
        boolean кнопка = who.switched("ходить за мной");
        double даль = кнопка ? 32.0 : 64.0;
        class_2338 сундук = this.сундук(who, мир, даль);
        String что = e.method_6983().method_7964().getString();
        if (сундук != null && (кнопка || !подарок)) {
            this.запрос = new Запрос(e, сейчас, даль, кнопка);
            McFriend.LOGGER.info("Боря: инвентарь забит, {} не влезает — схожу разгрузиться в сундук {}{}", new Object[]{что, сундук.method_23854(), кнопка ? " (с «Иди за мной», догоню)" : ""});
            return;
        }
        if (сундук != null) {
            this.некудаПро = e;
            this.некудаДо = сейчас + 100L;
            return;
        }
        class_1799 выкинул = Лишнее.выкинуть(who);
        if (выкинул.method_7960()) {
            McFriend.LOGGER.info("Боря: инвентарь забит, {} не влезает, выкинуть нечего — лежит", (Object)что);
            this.некудаПро = e;
            this.некудаДо = сейчас + 100L;
            return;
        }
        McFriend.LOGGER.info("Боря: инвентарь забит, до сундука не дойти — выкинул {} ×{}, беру {}", new Object[]{выкинул.method_7964().getString(), выкинул.method_7947(), что});
        who.притянуть(e);
        class_1657 ты = Инвентарь.ты(who);
        if (ты != null && сейчас - this.выкинулФразаВ >= 1200L && !who.злится() && who.ответить(Lines.ИНВ_ВЫКИНУЛ, ты)) {
            this.выкинулФразаВ = сейчас;
        }
    }

    private void предупредить(BoryaEntity who, class_3218 мир, long сейчас) {
        if (this.предупредил || !who.switched("ходить за мной") || сейчас - this.смотрелВ < 40L || who.злится()) {
            return;
        }
        Task дело = who.tasks().current();
        if (дело != null && !(дело instanceof Follow)) {
            return;
        }
        this.смотрелВ = сейчас;
        class_1657 ты = Инвентарь.ты(who);
        if (ты == null || Лишнее.мест(who) == 0 || this.сундук(who, мир, 32.0) != null) {
            return;
        }
        if (who.ответить(Lines.ИНВ_ЗАБИТ, ты)) {
            this.предупредил = true;
            McFriend.LOGGER.info("Боря: инвентарь забит, дом далеко — сказал тебе, что неплохо бы домой разгрузиться");
        }
    }

    public class_2487 save() {
        class_2487 t = new class_2487();
        t.method_10556("Предупредил", this.предупредил);
        t.method_10544("ВыкинулФраза", this.выкинулФразаВ);
        t.method_10544("НеДошёлДо", this.неДошёлДо);
        return t;
    }

    public void load(class_2487 t) {
        this.предупредил = t.method_10577("Предупредил");
        this.выкинулФразаВ = t.method_10545("ВыкинулФраза") ? t.method_10537("ВыкинулФраза") : -4611686018427387904L;
        this.неДошёлДо = t.method_10545("НеДошёлДо") ? t.method_10537("НеДошёлДо") : -4611686018427387904L;
    }

    public record Запрос(class_1542 вещь, long когда, double даль, boolean кнопка) {
    }
}

