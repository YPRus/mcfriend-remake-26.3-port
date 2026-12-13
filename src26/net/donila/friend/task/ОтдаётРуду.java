/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Посылка;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

public final class ОтдаётРуду
implements Task {
    static final int RANK = 11;
    static final double БЛИЖЕ = 2.5;
    static final int ДОЛЬШЕ = 300;
    private Player ты;
    private int с;
    private final Посылка посылка = new Посылка();
    private int trip = -1;
    private boolean кончил;

    @Override
    public String name() {
        return "отдаёт твою руду";
    }

    @Override
    public String doing() {
        return "несёт тебе руду";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        return who.подЗемлёй().пораОтдать(who) && ПодЗемлёй.свободен(who);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ты = ПодЗемлёй.тыДляРуды(who);
        this.с = who.tickCount;
        this.посылка.сброс();
        this.trip = -1;
        this.кончил = this.ты == null;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.кончил || this.ты == null) {
            return;
        }
        if ((double)who.distanceTo((Entity)this.ты) <= 2.5) {
            who.stop();
            Gaze.at((Mob)who, this.ты.getEyePosition());
            who.подЗемлёй().отдать(who, this.ты);
            this.кончил = true;
            return;
        }
        if (this.посылка.пора(who, this.ты.position(), 2.0)) {
            BlockPos к = Spots.near((BlockGetter)who.level(), Spots.of(who.level()), this.ты.blockPosition(), 1, 2, 2, 2, who.blockPosition(), who.getBbHeight());
            this.посылка.кТебе(who, к != null ? к : this.ты.blockPosition(), this.ты.position(), 2.0);
            this.trip = who.trip();
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.ты == null || !this.ты.isAlive() || who.tickCount - this.с > 300;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        Gaze.отпустить(who, this.ты != null ? this.ты.getEyePosition() : null);
        this.ты = null;
        this.trip = -1;
    }
}

