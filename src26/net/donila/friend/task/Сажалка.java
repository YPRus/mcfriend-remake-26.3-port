/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.Роща;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;

final class Сажалка {
    static final double РУКА = 4.0;
    static final int ПАУЗА = 12;
    static final int К_ЛУНКЕ = 400;
    private final List<Роща.Лунка> план = new ArrayList<Роща.Лунка>();
    private Роща.Лунка сейчас;
    private int пауза;
    private int начал;
    private int посадил;
    private int запланировано;
    private final Посылка посылка = new Посылка();

    Сажалка() {
    }

    void начать(ServerLevel мир, BoryaEntity who, Роща роща) {
        this.сброс();
        this.план.addAll(роща.план(мир, who, who.getRandom()));
        this.запланировано = this.план.size();
        McFriend.LOGGER.info("Боря: роща — сажать {} лунок, саженцев с собой {}", this.план.size(), Роща.вМешке(who));
    }

    /** Сколько лунок было в плане — чтобы отличить «нечего сажать» от «не дошёл». */
    int запланировано() {
        return this.запланировано;
    }

    boolean пусто() {
        return this.план.isEmpty() && this.сейчас == null;
    }

    int посадил() {
        return this.посадил;
    }

    void сброс() {
        this.план.clear();
        this.сейчас = null;
        this.пауза = 0;
        this.посадил = 0;
        this.запланировано = 0;
        this.посылка.сброс();
    }

    void стоп(BoryaEntity who) {
        if (this.посылка.идёт(who)) {
            who.stop();
        }
    }

    boolean тик(ServerLevel мир, BoryaEntity who, Роща роща) {
        Vec3 куда;
        if (this.пауза > 0) {
            --this.пауза;
            return false;
        }
        if (this.сейчас == null) {
            if (this.план.isEmpty()) {
                return true;
            }
            this.сейчас = this.план.remove(0);
            this.начал = who.tickCount;
            this.посылка.сброс();
        }
        BlockPos ц = this.сейчас.где().get(0);
        Vec3 точка = куда = this.сейчас.где().size() > 1 ? Vec3.atLowerCornerOf((Vec3i)ц).add(1.0, 0.5, 1.0) : Vec3.atCenterOf((Vec3i)ц);
        if (who.getEyePosition().distanceTo(куда) > 4.0) {
            if (who.tickCount - this.начал > 400) {
                McFriend.LOGGER.info("Боря: роща — до лунки {} не дошёл, следующая", ц.toShortString());
                this.сейчас = null;
                return false;
            }
            this.посылка.к(who, ц, куда, 1.5);
            return false;
        }
        this.стоп(who);
        if (роща.посадить(мир, who, this.сейчас)) {
            ++this.посадил;
        }
        this.сейчас = null;
        this.пауза = 12;
        return false;
    }
}

