/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.function.Consumer;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Посылка;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.Container;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;

final class ДоСундука {
    static final int ДОЙТИ = 1200;
    static final int ПАУЗА = 10;
    private BlockPos сундук;
    private int шаг;
    private int пауза;
    private int начал;
    private final Посылка посылка = new Посылка();

    ДоСундука() {
    }

    void начать(BoryaEntity who, BlockPos сундук) {
        this.сундук = сундук;
        this.шаг = 0;
        this.пауза = 0;
        this.начал = who.tickCount;
        this.посылка.сброс();
    }

    BlockPos сундук() {
        return this.сундук;
    }

    Итог тик(ServerLevel мир, BoryaEntity who, Consumer<Container> дело) {
        if (this.сундук == null) {
            return Итог.НЕ_ДОШЁЛ;
        }
        if (this.шаг == 0) {
            double dz;
            double dx = who.getX() - ((double)this.сундук.getX() + 0.5);
            if (Math.hypot(dx, dz = who.getZ() - ((double)this.сундук.getZ() + 0.5)) <= 1.8 && Math.abs(who.getY() - (double)this.сундук.getY()) < 2.5) {
                this.стоп(who);
                if (!(мир.getBlockState(this.сундук).getBlock() instanceof ChestBlock) || Box.at((Level)мир, this.сундук) == null) {
                    return Итог.НЕ_ДОШЁЛ;
                }
                Box.open((Level)мир, this.сундук);
                Gaze.глазами(who, Vec3.atCenterOf((Vec3i)this.сундук));
                this.шаг = 1;
                this.пауза = 10;
                return Итог.ИДЁТ;
            }
            if (who.tickCount - this.начал > 1200) {
                return Итог.НЕ_ДОШЁЛ;
            }
            this.посылка.к(who, this.сундук, Vec3.atCenterOf((Vec3i)this.сундук), 1.5);
            return Итог.ИДЁТ;
        }
        Gaze.глазами(who, Vec3.atCenterOf((Vec3i)this.сундук));
        if (this.пауза > 0) {
            --this.пауза;
            return Итог.ИДЁТ;
        }
        if (this.шаг == 1) {
            Container ящик = Box.at((Level)мир, this.сундук);
            if (ящик != null) {
                дело.accept(ящик);
                ящик.setChanged();
                who.bag().setChanged();
            }
            who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            this.шаг = 2;
            this.пауза = 10;
            return Итог.ИДЁТ;
        }
        Box.close((Level)мир, this.сундук);
        this.шаг = 3;
        return Итог.ГОТОВО;
    }

    void закрыть(ServerLevel мир) {
        if (this.сундук != null && (this.шаг == 1 || this.шаг == 2)) {
            Box.close((Level)мир, this.сундук);
        }
        this.шаг = 0;
    }

    void стоп(BoryaEntity who) {
        if (this.посылка.идёт(who)) {
            who.stop();
        }
    }

    static enum Итог {
        ИДЁТ,
        ГОТОВО,
        НЕ_ДОШЁЛ;

    }
}

