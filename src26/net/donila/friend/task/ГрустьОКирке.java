/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.УчитсяКопать;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public final class ГрустьОКирке
implements Task {
    static final int RANK = 12;
    static final long НЕ_МЕНЬШЕ = 60L;
    static final long НЕ_ДОЛЬШЕ = 120L;
    private long с;
    private boolean кончил;
    private boolean вспомнил;
    private Vec3 рука;

    @Override
    public String name() {
        return "грустит о кирке хозяйки";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerLevel мир;
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        Level Level = who.level();
        return Level instanceof ServerLevel && who.кирка().грустьДо > (мир = (ServerLevel)Level).getGameTime() && !who.isInWater();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.с = who.level().getGameTime();
        this.кончил = false;
        this.вспомнил = false;
        who.stop();
        this.рука = УчитсяКопать.гдеРука(who);
        who.eyes().смотреть(this.рука, false);
        McFriend.LOGGER.info("Боря: кирка хозяйки сломалась — стою, грущу");
    }

    @Override
    public void tick(BoryaEntity who) {
        long сейчас = who.level().getGameTime();
        who.stop();
        who.eyes().смотреть(this.рука, false);
        // Через секунду молчаливой грусти Боря вспоминает хозяйку вслух.
        if (!this.вспомнил && сейчас - this.с >= 20L && !who.bubble().говорит()) {
            this.вспомнил = Remark.сказать(who, Lines.ХОЗЯЙКА, this);
        }
        if (!(сейчас < who.кирка().грустьДо || who.bubble().говорит() && сейчас - this.с < 120L)) {
            this.кончил = true;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        who.кирка().грустьДо = -1L;
        if (this.рука != null) {
            Gaze.отпустить(who, this.рука);
        }
        this.рука = null;
        McFriend.LOGGER.info("Боря: погрустил о кирке хозяйки {} с", ((who.level().getGameTime() - this.с) / 20L));
    }
}

