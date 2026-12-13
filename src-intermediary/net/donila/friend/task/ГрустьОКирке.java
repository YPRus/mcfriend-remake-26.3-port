/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.УчитсяКопать;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_3218;

public final class ГрустьОКирке
implements Task {
    static final int RANK = 12;
    static final long НЕ_МЕНЬШЕ = 60L;
    static final long НЕ_ДОЛЬШЕ = 120L;
    private long с;
    private boolean кончил;
    private class_243 рука;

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
        class_3218 мир;
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        class_1937 class_19372 = who.method_37908();
        return class_19372 instanceof class_3218 && who.кирка().грустьДо > (мир = (class_3218)class_19372).method_8510() && !who.method_5799();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.с = who.method_37908().method_8510();
        this.кончил = false;
        who.stop();
        this.рука = УчитсяКопать.гдеРука(who);
        who.eyes().смотреть(this.рука, false);
        McFriend.LOGGER.info("Боря: кирка хозяйки сломалась — стою, грущу");
    }

    @Override
    public void tick(BoryaEntity who) {
        long сейчас = who.method_37908().method_8510();
        who.stop();
        who.eyes().смотреть(this.рука, false);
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
        McFriend.LOGGER.info("Боря: погрустил о кирке хозяйки {} с", (Object)((who.method_37908().method_8510() - this.с) / 20L));
    }
}

