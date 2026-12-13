/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Теснота;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.class_1297;
import net.minecraft.class_1510;
import net.minecraft.class_1657;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2520;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_7134;

public final class ДругойМир {
    static final double ДОГНАЛ = 10.0;
    static final double ДОШЁЛ = 5.0;
    static final int ДЕРЖАТЬ = 1;
    private boolean домойПешком;
    private class_2338 куда;
    private boolean тыВернулся;
    private final Set<Long> держу = new HashSet<Long>();
    private boolean драконПобеждён;
    public static boolean ТЫ_ВНЕ_ДЛЯ_СТЕНДА;

    public boolean домойПешком() {
        return this.домойПешком;
    }

    public class_2338 куда() {
        return this.куда;
    }

    public static boolean верхний(class_1937 мир) {
        return Мир.какой(мир) == Мир.ВЕРХ;
    }

    public static void подключить() {
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((ты, откуда, куда) -> {
            for (class_3218 мир : ты.field_13995.method_3738()) {
                if (!ДругойМир.верхний((class_1937)мир)) continue;
                for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, б -> б.method_5805())) {
                    боря.другойМир().тыПерешёл(боря, Мир.какой((class_1937)откуда), Мир.какой((class_1937)куда));
                }
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((кто, край) -> {
            if (!(кто instanceof class_1510) || кто.method_35049() != class_1297.class_5529.field_26998 || Мир.какой((class_1937)край) != Мир.КРАЙ || край.method_18456().isEmpty()) {
                return;
            }
            for (class_3218 мир : край.method_8503().method_3738()) {
                if (!ДругойМир.верхний((class_1937)мир)) continue;
                for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, б -> б.method_5805())) {
                    if (боря.met().встреч(Lines.ШАХТА_ДРАКОН) != 0) continue;
                    боря.другойМир().драконПобеждён = true;
                    McFriend.LOGGER.info("Боря: дракон в Крае убит, пока ты там — при встрече порадуюсь");
                }
            }
        });
    }

    public void тыПерешёл(BoryaEntity who, Мир откуда, Мир куда) {
        boolean провожали;
        if (куда == Мир.ВЕРХ) {
            if (this.домойПешком && откуда != Мир.ВЕРХ) {
                this.тыВернулся = true;
                McFriend.LOGGER.info("Боря: ты вернулся из {}, я иду домой — догонишь, пойду с тобой", (Object)(откуда == Мир.АД ? "ада" : "Края"));
            }
            return;
        }
        if (откуда != Мир.ВЕРХ) {
            return;
        }
        boolean кнопка = who.switched("ходить за мной");
        boolean вместеВШахте = who.шахта().заперта();
        boolean bl = провожали = who.проводить() != BoryaEntity.Проводить.НЕТ && Теснота.подЗемлёй(who.method_37908(), who.method_24515());
        if (кнопка) {
            who.flip("ходить за мной", false);
        }
        class_2338 домой = this.домой(who);
        if (куда == Мир.КРАЙ) {
            this.домойПешком = false;
            this.тыВернулся = false;
            boolean перенёс = Teleport.вМир(who, домой, "ты ушёл в Край — сразу " + (who.дом().дом() != null ? "домой" : "к точке появления мира"));
            McFriend.LOGGER.info("Боря: ты в Крае — кнопка {}, {}", (Object)(кнопка ? "погасла" : "не была"), (Object)(перенёс ? "перенёсся" : "перенестись не вышло"));
            this.держатьСразу(who);
            return;
        }
        if (кнопка || вместеВШахте || провожали) {
            this.домойПешком = true;
            this.куда = домой;
            this.тыВернулся = false;
            who.проводить(BoryaEntity.Проводить.НЕТ);
            who.stop();
            McFriend.LOGGER.info("Боря: ты ушёл в ад ({}) — иду {} пешком, {}", new Object[]{кнопка ? "с кнопкой" : (вместеВШахте ? "шахта вместе" : "проводы"), who.дом().дом() != null ? "домой" : "к точке появления", домой.method_23854()});
        } else {
            McFriend.LOGGER.info("Боря: ты ушёл в ад — живу, как жил");
        }
        this.держатьСразу(who);
    }

    private void держатьСразу(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (class_19372 instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            this.держать(мир, who);
        }
    }

    private class_2338 домой(BoryaEntity who) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом != null) {
            return class_2338.method_49637((double)дом.x(), (double)дом.низ(), (double)дом.z());
        }
        return who.method_37908().method_43126();
    }

    public void tick(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        if (who.field_6012 % 10 == 0 && this.домойПешком) {
            this.дорогаДомой(мир, who);
        }
        if (who.field_6012 % 20 == 0) {
            this.держать(мир, who);
            this.радоватьсяПобеде(мир, who);
        }
    }

    private void радоватьсяПобеде(class_3218 мир, BoryaEntity who) {
        if (!this.драконПобеждён) {
            return;
        }
        if (who.met().встреч(Lines.ШАХТА_ДРАКОН) > 0) {
            this.драконПобеждён = false;
            return;
        }
        if (who.method_6113() || who.вОбмороке()) {
            return;
        }
        class_1657 ты = мир.method_18460((class_1297)who, 10.0);
        if (ты == null || ты.method_7325() || !ты.method_5805() || !who.method_6057((class_1297)ты)) {
            return;
        }
        if (Remark.сказать(who, Lines.ШАХТА_ДРАКОН, null)) {
            who.met().встретил(Lines.ШАХТА_ДРАКОН);
            this.драконПобеждён = false;
            McFriend.LOGGER.info("Боря: ты вернулся из Края с победой — радуюсь");
        }
    }

    private void дорогаДомой(class_3218 мир, BoryaEntity who) {
        double dz;
        if (this.куда == null) {
            this.домойПешком = false;
            return;
        }
        double dx = (double)this.куда.method_10263() + 0.5 - who.method_23317();
        if (Math.sqrt(dx * dx + (dz = (double)this.куда.method_10260() + 0.5 - who.method_23321()) * dz) <= 5.0) {
            this.домойПешком = false;
            this.тыВернулся = false;
            who.stop();
            McFriend.LOGGER.info("Боря: дошёл {} пешком", (Object)(who.дом().дом() != null ? "домой" : "до точки появления"));
            return;
        }
        if (!this.тыВернулся) {
            return;
        }
        class_1657 ты = мир.method_18460((class_1297)who, 10.0);
        if (ты == null || ты.method_7325() || !ты.method_5805() || !who.method_6057((class_1297)ты)) {
            return;
        }
        this.домойПешком = false;
        this.тыВернулся = false;
        who.stop();
        who.flip("ходить за мной", true);
        who.заМнойОтсюда(ты.method_24515(), мир.method_8510());
        boolean сказал = Remark.сказать(who, Lines.ШАХТА_ВЕРНУЛСЯ, null);
        McFriend.LOGGER.info("Боря: ты догнал меня по дороге домой — снова «иди за мной»{}", (Object)(сказал ? ", рад" : ""));
    }

    private void держать(class_3218 мир, BoryaEntity who) {
        boolean надо = this.домойПешком;
        for (class_3222 игрок : мир.method_8503().method_3760().method_14571()) {
            if (ДругойМир.верхний(игрок.method_37908())) continue;
            надо = true;
        }
        if (ТЫ_ВНЕ_ДЛЯ_СТЕНДА) {
            надо = true;
        }
        HashSet<Long> куски = new HashSet<Long>();
        if (надо && ДругойМир.верхний((class_1937)мир)) {
            class_1923 ц = who.method_31476();
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    куски.add(class_1923.method_8331((int)(ц.field_9181 + dx), (int)(ц.field_9180 + dz)));
                }
            }
        }
        Iterator<Object> iterator = куски.iterator();
        while (iterator.hasNext()) {
            long к = (Long)iterator.next();
            if (this.держу.contains(к) || мир.method_17984().contains(к)) continue;
            мир.method_17988(class_1923.method_8325((long)к), class_1923.method_8332((long)к), true);
            this.держу.add(к);
        }
        iterator = Set.copyOf(this.держу).iterator();
        while (iterator.hasNext()) {
            long к = (Long)iterator.next();
            if (куски.contains(к)) continue;
            мир.method_17988(class_1923.method_8325((long)к), class_1923.method_8332((long)к), false);
            this.держу.remove(к);
        }
    }

    public void отпустить(BoryaEntity who) {
        Object object = who.method_37908();
        if (!(object instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)object;
        object = this.держу.iterator();
        while (object.hasNext()) {
            long к = (Long)object.next();
            мир.method_17988(class_1923.method_8325((long)к), class_1923.method_8332((long)к), false);
        }
        this.держу.clear();
    }

    public int держим() {
        return this.держу.size();
    }

    public void save(class_2487 tag) {
        class_2487 моё = new class_2487();
        моё.method_10556("домойПешком", this.домойПешком);
        моё.method_10556("тыВернулся", this.тыВернулся);
        моё.method_10556("драконПобеждён", this.драконПобеждён);
        if (this.куда != null) {
            моё.method_10544("куда", this.куда.method_10063());
        }
        моё.method_10564("держу", this.держу.stream().mapToLong(Long::longValue).toArray());
        tag.method_10566("mcfriend_другой_мир", (class_2520)моё);
    }

    public void load(class_2487 tag) {
        if (!tag.method_10545("mcfriend_другой_мир")) {
            return;
        }
        class_2487 моё = tag.method_10562("mcfriend_другой_мир");
        this.домойПешком = моё.method_10577("домойПешком");
        this.тыВернулся = моё.method_10577("тыВернулся");
        this.драконПобеждён = моё.method_10577("драконПобеждён");
        this.куда = моё.method_10545("куда") ? class_2338.method_10092((long)моё.method_10537("куда")) : null;
        this.держу.clear();
        for (long к : моё.method_10565("держу")) {
            this.держу.add(к);
        }
    }

    public static enum Мир {
        ВЕРХ,
        АД,
        КРАЙ;


        public static Мир какой(class_1937 мир) {
            return мир.method_40134().method_40225(class_7134.field_37667) ? АД : (мир.method_40134().method_40225(class_7134.field_37668) ? КРАЙ : ВЕРХ);
        }
    }
}

