/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Grumble;
import net.donila.friend.task.Task;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.Уступает;
import net.donila.friend.task.Цветы;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2487;

public final class Рыба {
    public static final long МИНУТА = 1200L;
    static final long ЖДЁТ = 300L;
    private long ждётДо = -1L;
    private Подарок подарок;
    private long взялаВ = Long.MIN_VALUE;
    private UUID взялаОт;

    public boolean дело(BoryaEntity.Подобрал п) {
        return Рыба.рыба(п.что()) && п.от() != null && п.от().method_5667().equals(this.взялаОт) && п.когда() >= this.взялаВ && п.когда() - this.взялаВ <= 1200L;
    }

    public static boolean рыба(class_1799 что) {
        return что.method_31574(class_1802.field_8429) || что.method_31574(class_1802.field_8373) || что.method_31574(class_1802.field_8209) || что.method_31574(class_1802.field_8509) || что.method_31574(class_1802.field_8846);
    }

    public static boolean проРыбу(Lines.Фраза фраза) {
        return фраза != null && !фраза.пусто() && фраза.текст().toLowerCase(Locale.ROOT).contains("сколько дашь рыбы");
    }

    public void сказал(BoryaEntity who, Lines.Фраза фраза) {
        if (!Рыба.проРыбу(фраза)) {
            return;
        }
        this.ждётДо = who.method_37908().method_8510() + (long)Math.round(фраза.длится() * 20.0f) + 1200L;
        this.подарок = null;
        McFriend.LOGGER.info("Боря: сказал про рыбу — минуту жду рыбу, до тика {}", (Object)this.ждётДо);
    }

    public boolean ждёт(long сейчас) {
        return this.ждётДо >= 0L && сейчас <= this.ждётДо;
    }

    public void подобрал(BoryaEntity who, Drops.Taken взято) {
        Поесть еда;
        long сейчас = who.method_37908().method_8510();
        if (!this.ждёт(сейчас) || взято.from() == null || !Рыба.рыба(взято.what())) {
            return;
        }
        this.ждётДо = -1L;
        this.взялаВ = сейчас;
        this.взялаОт = взято.from().method_5667();
        Task дело = who.tasks().current();
        if (дело instanceof Поесть && (еда = (Поесть)дело).просит()) {
            McFriend.LOGGER.info("Боря: рыба — ответ на просьбу еды, без «я в деле»");
            return;
        }
        if (Цветы.беда(who)) {
            McFriend.LOGGER.info("Боря: рыба молча, беда: {}", (Object)(дело == null ? "-" : дело.name()));
            return;
        }
        if (дело instanceof Follow && !Цветы.свободен(who)) {
            who.eyes().выходка(9, 1.5f);
            this.подарок = new Подарок(взято.what().method_46651(1), взято.from(), сейчас + 200L);
            McFriend.LOGGER.info("Боря: рыба на ходу: улыбка, встанете за 10 с — «я в деле»");
            return;
        }
        if (!(Цветы.свободен(who) || дело instanceof Grumble || дело instanceof Уступает)) {
            who.eyes().выходка(9, 1.5f);
            McFriend.LOGGER.info("Боря: рыба молча, занят: {}", (Object)(дело == null ? "-" : дело.name()));
            return;
        }
        this.подарок = new Подарок(взято.what().method_46651(1), взято.from(), сейчас + 300L);
        McFriend.LOGGER.info("Боря: рыба — сейчас «я в деле»");
    }

    boolean естьПодарок(long сейчас) {
        if (this.подарок != null && сейчас > this.подарок.до()) {
            this.подарок = null;
        }
        return this.подарок != null;
    }

    Подарок подарок() {
        return this.подарок;
    }

    void забыть() {
        this.подарок = null;
    }

    public void сброс() {
        this.ждётДо = -1L;
        this.подарок = null;
    }

    public void save(class_2487 tag) {
        tag.method_10544("РыбаДо", this.ждётДо);
    }

    public void load(class_2487 tag) {
        this.ждётДо = tag.method_10545("РыбаДо") ? tag.method_10537("РыбаДо") : -1L;
        this.подарок = null;
    }

    record Подарок(class_1799 что, class_1657 от, long до) {
    }
}

