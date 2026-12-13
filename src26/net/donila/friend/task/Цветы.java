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
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.BranchPerks;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class Цветы {
    public static final int ОБЫЧНЫХ = 10;
    public static final int ОСОБЫХ = 3;
    public static final long ПАУЗА = 1200L;
    /** Не чаще одного очка дружбы за полминуты — иначе 5 цветов заполняют шкалу сразу. */
    public static final long ОЧКО_ПАУЗА = 600L;

    /**
     * Пауза между очками дружбы за цветы. «Щедрый» и открытое сердце
     * сокращают её вдвое — раньше они ускоряли только реплики, и игрок
     * с прокачкой «подарки вдвое чаще» не видел ни одного лишнего очка.
     */
    public static long очкоПауза() {
        long пауза = ОЧКО_ПАУЗА;
        if (BoryaSkills.есть(BoryaSkills.ПОДАРКИ)) {
            пауза /= 2L;
        }
        if (BranchPerks.есть("friend", "heart_4")) {
            пауза /= 2L;
        }
        return Math.max(100L, пауза);
    }

    /**
     * Пауза между повторами цветочных реплик, когда все обычные уже сказаны.
     * «Щедрый» и открытое сердце сокращают её вдвое.
     */
    public static long повтор() {
        long пауза = 6000L;
        if (BoryaSkills.есть(BoryaSkills.ПОДАРКИ)) {
            пауза /= 2L;
        }
        if (BranchPerks.есть("friend", "heart_4")) {
            пауза /= 2L;
        }
        return Math.max(600L, пауза);
    }

    /** Прокачка «Дружба»: чем ближе Боря, тем чаще дарит цветы и говорит. */
    public static long пауза() {
        int ур = Math.max(1, SkillTiers.ступень("friend"));
        long пауза = Math.max(300L, ПАУЗА - (long)(ур - 1) * 200L);
        if (net.donila.friend.skills.BoryaSkills.есть(net.donila.friend.skills.BoryaSkills.ПОДАРКИ)) {
            пауза /= 2L;
        }
        if (BranchPerks.есть("friend", "heart_4")) {
            пауза /= 2L;
        }
        return пауза;
    }
    public static final int ВМЕСТЕ = 30;
    static final long ЖДЁТ = 300L;
    public static final float ЛИЦО_СЕКУНД = 1.5f;
    private static final double РЯДОМ = 10.0;
    static final long НА_ХОДУ_ЖДЁТ = 200L;
    private final List<Подарок> ждут = new ArrayList<Подарок>();
    private int сказано;
    private final Map<Identifier, Integer> особые = new HashMap<Identifier, Integer>();
    private long фразаВ = -4611686018427387904L;
    private long очкоКогда = -4611686018427387904L;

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

    public static Identifier вид(ItemStack что) {
        Identifier имя = BuiltInRegistries.ITEM.getKey(что.getItem());
        if (!"minecraft".equals(имя.getNamespace())) {
            return null;
        }
        String путь = имя.getPath();
        return Lines.ЦВЕТЫ_ОБЫЧНЫЕ.contains(путь) || Lines.ЦВЕТЫ_ОСОБЫЕ.contains(путь) ? Lines.цветок(путь) : null;
    }

    private static String имя(Identifier вид) {
        return вид.getPath().substring("flower_".length());
    }

    private static boolean особый(Identifier вид) {
        return Lines.ЦВЕТЫ_ОСОБЫЕ.contains(Цветы.имя(вид));
    }

    private boolean кончились(Identifier вид) {
        if (Цветы.особый(вид)) {
            return this.особые.getOrDefault(вид, 0) >= 3;
        }
        // Обычные цветы больше не заканчиваются: после десяти реплик Боря
        // повторяет их редко (см. выбрать), а не молчит до конца мира.
        return false;
    }

    public static int лицо(Identifier вид) {
        return switch (Цветы.имя(вид)) {
            case "wither_rose" -> 16;
            case "torchflower" -> 6;
            default -> 9;
        };
    }

    static boolean свободен(BoryaEntity who) {
        Task дело = who.tasks().current();
        return !who.isInWater() && (дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle || дело instanceof УВхода || дело instanceof Pickup || дело instanceof Tell || дело instanceof Afar || дело instanceof Цветок || дело instanceof Блоки || Follow.стоитСТобой(who));
    }

    static boolean беда(BoryaEntity who) {
        Task дело = who.tasks().current();
        return who.isSleeping() || who.злится() || дело instanceof Foe || дело instanceof Fight || дело instanceof Boom || дело instanceof Faint || дело instanceof Fallen || дело instanceof Fear || дело instanceof Замурован || дело instanceof Sleep;
    }

    public void подобрал(BoryaEntity who, Drops.Taken взято) {
        Identifier вид = Цветы.вид(взято.what());
        if (вид == null || взято.from() == null) {
            return;
        }
        if (взято.from() instanceof Player && !who.мой((Player)взято.from())) {
            return;
        }
        if (взято.from() instanceof Player && who.плохоОтносится()) {
            Remark.сказать(who, Lines.ОТНОШЕНИЯ_ПЛОХО, null);
            return;
        }
        who.уважить(BranchPerks.есть("friend", "heart_5") ? 0.4f : 0.2f);
        Toss.take(who.bag(), взято.what(), взято.what().getCount());
        long сейчас = who.level().getGameTime();
        // Пять цветов подряд больше не дают пять очков за секунды.
        if (сейчас - this.очкоКогда >= Цветы.очкоПауза()) {
            BranchPoints.заработать(who, "friend", 1);
            this.очкоКогда = сейчас;
        }
        Task дело = who.tasks().current();
        if (Цветы.беда(who)) {
            who.met().встретил(вид);
            McFriend.LOGGER.info("Боря: цветок {} молча, беда: {}", Цветы.имя(вид), (дело == null ? "-" : дело.name()));
            return;
        }
        if (дело instanceof Follow && !Цветы.свободен(who) && сейчас - this.фразаВ >= Цветы.пауза() && !this.кончились(вид)) {
            who.eyes().выходка(Цветы.лицо(вид), 1.5f);
            this.ждут.add(new Подарок(взято.what().copyWithCount(1), вид, сейчас - (long)взято.возраст(), сейчас, взято.from(), сейчас + 200L));
            McFriend.LOGGER.info("Боря: цветок {} на ходу: улыбка, встанете за 10 с — фраза", Цветы.имя(вид));
            return;
        }
        if (сейчас - this.фразаВ < Цветы.пауза() || this.кончились(вид) || !Цветы.свободен(who) && !(дело instanceof Grumble) && !(дело instanceof Уступает)) {
            who.met().встретил(вид);
            who.eyes().выходка(Цветы.лицо(вид), 1.5f);
            McFriend.LOGGER.info("Боря: цветок {} молча, лицом: {}", Цветы.имя(вид), (дело == null ? "-" : дело.name()));
            return;
        }
        this.ждут.add(new Подарок(взято.what().copyWithCount(1), вид, сейчас - (long)взято.возраст(), сейчас, взято.from(), сейчас + 300L));
        McFriend.LOGGER.info("Боря: цветок {} ждёт фразы", Цветы.имя(вид));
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
        long сейчас = who.level().getGameTime();
        Подарок первый = this.первый();
        LinkedHashSet<Identifier> виды = new LinkedHashSet<Identifier>();
        for (Подарок п : this.ждут) {
            if (Math.abs(п.брошен() - первый.брошен()) > 30L) continue;
            виды.add(п.вид());
        }
        for (ItemEntity лежит : who.level().getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate(10.0), e -> e.isAlive() && e.getOwner() instanceof Player)) {
            Identifier вид = Цветы.вид(лежит.getItem());
            if (вид == null || Math.abs(сейчас - (long)лежит.getAge() - первый.брошен()) > 30L) continue;
            виды.add(вид);
        }
        for (Identifier вид : виды) {
            if (!Цветы.особый(вид) || this.кончились(вид)) continue;
            return new Выбор(вид, Set.of("раз " + (this.особые.getOrDefault(вид, 0) + 1)), new ItemStack((ItemLike)BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace((String)Цветы.имя(вид)))));
        }
        if (this.сказано >= 10) {
            // Все обычные цветы уже показаны по разу. Раньше Боря после этого
            // замолкал навсегда — и «Щедрый» («подарки вдвое чаще») не давал
            // ничего. Теперь редкий повтор: раз в пять минут, со скидкой.
            if (сейчас - this.фразаВ < Цветы.повтор()) {
                return null;
            }
            return new Выбор(первый.вид(), Set.of("снова"), первый.что());
        }
        if (виды.size() > 1) {
            return new Выбор(Lines.ЦВЕТЫ_РАЗНЫЕ, Set.of(), первый.что());
        }
        Identifier вид = первый.вид();
        if (Цветы.особый(вид)) {
            return null;
        }
        return new Выбор(вид, who.met().встреч(вид) == 0 ? Set.of("первый такой") : Set.of(), первый.что());
    }

    void сказал(BoryaEntity who, Выбор выбор) {
        this.фразаВ = who.level().getGameTime();
        if (Цветы.особый(выбор.вид())) {
            this.особые.merge(выбор.вид(), 1, Integer::sum);
        } else {
            ++this.сказано;
        }
        for (Подарок п : this.ждут) {
            who.met().встретил(п.вид());
        }
        McFriend.LOGGER.info("Боря: цветок, фраза из {}: обычных {} из {}, особые {}", new Object[]{выбор.вид().getPath(), this.сказано, 10, this.особые});
        this.ждут.clear();
    }

    public void save(CompoundTag tag) {
        CompoundTag ц = new CompoundTag();
        CompoundTag о = new CompoundTag();
        ц.putInt("Сказано", this.сказано);
        ц.putLong("ФразаВ", this.фразаВ);
        ц.putLong("ОчкоКогда", this.очкоКогда);
        for (Map.Entry<Identifier, Integer> одно : this.особые.entrySet()) {
            о.putInt(одно.getKey().toString(), одно.getValue().intValue());
        }
        ц.put("Особые", (Tag)о);
        tag.put("Цветы", (Tag)ц);
    }

    public void load(CompoundTag tag) {
        CompoundTag ц = tag.getCompoundOrEmpty("Цветы");
        CompoundTag о = ц.getCompoundOrEmpty("Особые");
        this.сказано = ц.getIntOr("Сказано", 0);
        this.фразаВ = ц.contains("ФразаВ") ? ц.getLongOr("ФразаВ", 0L) : -4611686018427387904L;
        this.очкоКогда = ц.contains("ОчкоКогда") ? ц.getLongOr("ОчкоКогда", 0L) : -4611686018427387904L;
        this.особые.clear();
        for (String ключ : о.keySet()) {
            Identifier вид = Identifier.tryParse((String)ключ);
            if (вид == null) continue;
            this.особые.put(вид, о.getIntOr(ключ, 0));
        }
    }

    record Подарок(ItemStack что, Identifier вид, long брошен, long взял, Player от, long до) {
    }

    record Выбор(Identifier вид, Set<String> есть, ItemStack вРуке) {
    }
}

