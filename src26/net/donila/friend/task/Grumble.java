/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;

public final class Grumble
implements Task {
    static final int RANK = 1;
    private Player кто;
    private boolean догоняет;
    private BlockPos куда;
    private int послалВ;

    @Override
    public String name() {
        return "ворчит на тебя";
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return (who.ворчитНа() != null || who.сдачиЖдут()) && !who.isSleeping();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кто = who.ворчитНа();
        who.stop();
    }

    @Override
    public void tick(BoryaEntity who) {
        Player ты;
        Player Player = ты = who.ворчитНа() != null ? who.ворчитНа() : who.сдачиКому();
        if (ты != null) {
            this.кто = ты;
            Gaze.глазами(who, (Entity)ты);
        }
        if (who.сдачиДогоняет() && ты != null && !who.шахта().нельзяЗаТобой()) {
            BlockPos где = ты.blockPosition();
            if (!this.догоняет || who.tickCount - this.послалВ >= 10 && где.distSqr((Vec3i)this.куда) > 2.25) {
                who.hurry(true);
                who.WalkTo(где);
                this.догоняет = true;
                this.куда = где;
                this.послалВ = who.tickCount;
            }
        } else if (this.догоняет) {
            this.стоп(who);
        }
    }

    private void стоп(BoryaEntity who) {
        who.hurry(false);
        who.stop();
        this.догоняет = false;
        this.куда = null;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.догоняет) {
            this.стоп(who);
        }
        Gaze.отпустить(who, this.кто);
        this.кто = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return who.ворчитНа() == null && !who.сдачиЖдут();
    }
}

