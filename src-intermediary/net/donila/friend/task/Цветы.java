/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Afar;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Grumble;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tell;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.Замурован;
import net.donila.friend.task.УВхода;
import net.donila.friend.task.Уступает;
import net.donila.friend.task.Цветок;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1935;
import net.minecraft.class_2487;
import net.minecraft.class_2520;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class Цветы {
    public static final int ОБЫЧНЫХ = 10;
    public static final int ОСОБЫХ = 3;
    public static final long ПАУЗА = 1200L;
    public static final int ВМЕСТЕ = 30;
    static final long ЖДЁТ = 300L;
    public static final float ЛИЦО_СЕКУНД = 1.5f;
    private static final double РЯДОМ = 10.0;
    static final long НА_ХОДУ_ЖДЁТ = 200L;
    private final List<Подарок> ждут = new ArrayList<Подарок>();
    private int сказано;
    private final Map<class_2960, Integer> особые = new HashMap<class_2960, Integer>();
    private long фразаВ = -4611686018427387904L;

    public int сказано() {
        return this.сказано;
    }

    public void сказано(int сколько) {
        this.сказано = сколько;
    }

    public int особых(String имя) {
        return this.особые.getOrDefault(Lines.цветок(имя), 0);
    }

    public void особых(String имя, int сколько) {
        this.особые.put(Lines.цветок(имя), сколько);
    }

    public void безПаузы() {
        this.фразаВ = -4611686018427387904L;
    }

    public static class_2960 вид(class_1799 что) {
        class_2960 имя = class_7923.field_41178.method_10221((Object)что.method_7909());
        if (!"minecraft".equals(имя.method_12836())) {
            return null;
        }
        String путь = имя.method_12832();
        return Lines.ЦВЕТЫ_ОБЫЧНЫЕ.contains(путь) || Lines.ЦВЕТЫ_ОСОБЫЕ.contains(путь) ? Lines.цветок(путь) : null;
    }

    private static String имя(class_2960 вид) {
        return вид.method_12832().substring("flower_".length());
    }

    private static boolean особый(class_2960 вид) {
        return Lines.ЦВЕТЫ_ОСОБЫЕ.contains(Цветы.имя(вид));
    }

    private boolean кончились(class_2960 вид) {
        return Цветы.особый(вид) ? this.особые.getOrDefault(вид, 0) >= 3 : this.сказано >= 10;
    }

    public static int лицо(class_2960 вид) {
        return switch (Цветы.имя(вид)) {
            case "wither_rose" -> 16;
            case "torchflower" -> 6;
            default -> 9;
        };
    }

    static boolean свободен(BoryaEntity who) {
        Task дело = who.tasks().current();
        return !who.method_5799() && (дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle || дело instanceof УВхода || дело instanceof Pickup || дело instanceof Tell || дело instanceof Afar || дело instanceof Цветок || дело instanceof Блоки || Follow.стоитСТобой(who));
    }

    static boolean беда(BoryaEntity who) {
        Task дело = who.tasks().current();
        return who.method_6113() || who.злится() || дело instanceof Foe || дело instanceof Fight || дело instanceof Boom || дело instanceof Faint || дело instanceof Fallen || дело instanceof Fear || дело instanceof Замурован || дело instanceof Sleep;
    }

    public void подобрал(BoryaEntity who, Drops.Taken взято) {
        class_2960 вид = Цветы.вид(взято.what());
        if (вид == null || взято.from() == null) {
            return;
        }
        Toss.take(who.bag(), взято.what(), взято.what().method_7947());
        long сейчас = who.method_37908().method_8510();
        Task дело = who.tasks().current();
        if (Цветы.беда(who)) {
            who.met().встретил(вид);
            McFriend.LOGGER.info("Боря: цветок {} молча, беда: {}", (Object)Цветы.имя(вид), (Object)(дело == null ? "-" : дело.name()));
            return;
        }
        if (дело instanceof Follow && !Цветы.свободен(who) && сейчас - this.фразаВ >= 1200L && !this.кончились(вид)) {
            who.eyes().выходка(Цветы.лицо(вид), 1.5f);
            this.ждут.add(new Подарок(взято.what().method_46651(1), вид, сейчас - (long)взято.возраст(), сейчас, взято.from(), сейчас + 200L));
            McFriend.LOGGER.info("Боря: цветок {} на ходу: улыбка, встанете за 10 с — фраза", (Object)Цветы.имя(вид));
            return;
        }
        if (сейчас - this.фразаВ < 1200L || this.кончились(вид) || !Цветы.свободен(who) && !(дело instanceof Grumble) && !(дело instanceof Уступает)) {
            who.met().встретил(вид);
            who.eyes().выходка(Цветы.лицо(вид), 1.5f);
            McFriend.LOGGER.info("Боря: цветок {} молча, лицом: {}", (Object)Цветы.имя(вид), (Object)(дело == null ? "-" : дело.name()));
            return;
        }
        this.ждут.add(new Подарок(взято.what().method_46651(1), вид, сейчас - (long)взято.возраст(), сейчас, взято.from(), сейчас + 300L));
        McFriend.LOGGER.info("Боря: цветок {} ждёт фразы", (Object)Цветы.имя(вид));
    }

    boolean ждёт(long сейчас) {
        this.ждут.removeIf(п -> сейчас > п.до());
        return !this.ждут.isEmpty();
    }

    Подарок первый() {
        return this.ждут.get(0);
    }

    void забыть() {
        this.ждут.clear();
    }

    Выбор выбрать(BoryaEntity who) {
        long сейчас = who.method_37908().method_8510();
        Подарок первый = this.первый();
        LinkedHashSet<class_2960> виды = new LinkedHashSet<class_2960>();
        for (Подарок п : this.ждут) {
            if (Math.abs(п.брошен() - первый.брошен()) > 30L) continue;
            виды.add(п.вид());
        }
        for (class_1542 лежит : who.method_37908().method_8390(class_1542.class, who.method_5829().method_1014(10.0), e -> e.method_5805() && e.method_24921() instanceof class_1657)) {
            class_2960 вид = Цветы.вид(лежит.method_6983());
            if (вид == null || Math.abs(сейчас - (long)лежит.method_6985() - первый.брошен()) > 30L) continue;
            виды.add(вид);
        }
        for (class_2960 вид : виды) {
            if (!Цветы.особый(вид) || this.кончились(вид)) continue;
            return new Выбор(вид, Set.of("раз " + (this.особые.getOrDefault(вид, 0) + 1)), new class_1799((class_1935)class_7923.field_41178.method_10223(class_2960.method_60656((String)Цветы.имя(вид)))));
        }
        if (this.сказано >= 10) {
            return null;
        }
        if (виды.size() > 1) {
            return new Выбор(Lines.ЦВЕТЫ_РАЗНЫЕ, Set.of(), первый.что());
        }
        class_2960 вид = первый.вид();
        if (Цветы.особый(вид)) {
            return null;
        }
        return new Выбор(вид, who.met().встреч(вид) == 0 ? Set.of("первый такой") : Set.of(), первый.что());
    }

    void сказал(BoryaEntity who, Выбор выбор) {
        this.фразаВ = who.method_37908().method_8510();
        if (Цветы.особый(выбор.вид())) {
            this.особые.merge(выбор.вид(), 1, Integer::sum);
        } else {
            ++this.сказано;
        }
        for (Подарок п : this.ждут) {
            who.met().встретил(п.вид());
        }
        McFriend.LOGGER.info("Боря: цветок, фраза из {}: обычных {} из {}, особые {}", new Object[]{выбор.вид().method_12832(), this.сказано, 10, this.особые});
        this.ждут.clear();
    }

    public void save(class_2487 tag) {
        class_2487 ц = new class_2487();
        class_2487 о = new class_2487();
        ц.method_10569("Сказано", this.сказано);
        ц.method_10544("ФразаВ", this.фразаВ);
        for (Map.Entry<class_2960, Integer> одно : this.особые.entrySet()) {
            о.method_10569(одно.getKey().toString(), одно.getValue().intValue());
        }
        ц.method_10566("Особые", (class_2520)о);
        tag.method_10566("Цветы", (class_2520)ц);
    }

    public void load(class_2487 tag) {
        class_2487 ц = tag.method_10562("Цветы");
        class_2487 о = ц.method_10562("Особые");
        this.сказано = ц.method_10550("Сказано");
        this.фразаВ = ц.method_10545("ФразаВ") ? ц.method_10537("ФразаВ") : -4611686018427387904L;
        this.особые.clear();
        for (String ключ : о.method_10541()) {
            class_2960 вид = class_2960.method_12829((String)ключ);
            if (вид == null) continue;
            this.особые.put(вид, о.method_10550(ключ));
        }
    }

    record Подарок(class_1799 что, class_2960 вид, long брошен, long взял, class_1657 от, long до) {
    }

    record Выбор(class_2960 вид, Set<String> есть, class_1799 вРуке) {
    }
}

