/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.skills.BoryaProgress;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.donila.friend.data.SavedDataSupport;
import net.minecraft.world.level.Level;

/**
 * Прогресс навыков Бори.
 *
 * <p>Раньше на весь мир был один набор очков: прокачал дружбу — её
 * получили все Бори на сервере. Теперь у каждого хозяина свой профиль
 * (issue #11): очки дружбы, боя, шахты, сада, стада и строительства, а
 * также купленные узлы лежат отдельно. Профили хранятся в одном
 * сохранении мира, но читаются и пишутся только для выбранного хозяина.
 *
 * <p>Выбор профиля — {@link #под(UUID)} / {@link #назад()}. Он нужен там,
 * где код работает с конкретной Борей: тик сущности, команды, экраны
 * навыков. Вне выбора {@link #get()} отдаёт общий профиль (дикая Боря,
 * консоль, старые миры).
 */
public final class WorldSkills
extends SavedData {
    private static final String ИМЯ = "mcfriend_skills";
    private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
    private static final List<String> ИНСТРУМЕНТЫ_НА_СТЕНДЕ = List.of("borya.и1", "borya.и2", "borya.и3", "borya.и4", "borya.и5");
    private static final SavedDataType<WorldSkills> FACTORY = new SavedDataType<>(Identifier.withDefaultNamespace(ИМЯ), WorldSkills::новая, SavedDataSupport.codec(WorldSkills::load, value -> value.writeNbt(new CompoundTag())), null);
    /** Загруженное сохранение мира. У профилей это поле null. */
    private static volatile WorldSkills КОРЕНЬ = new WorldSkills();
    private static volatile WorldSkills сейчас = КОРЕНЬ;
    /** Выбранный на этом потоке профиль: сервер и клиент друг другу не мешают. */
    private static final ThreadLocal<WorldSkills> ВЫБРАН = new ThreadLocal<WorldSkills>();
    private static final ThreadLocal<ArrayDeque<WorldSkills>> СТЕК = ThreadLocal.withInitial(ArrayDeque::new);

    volatile List<String> открытые = List.of();
    volatile int очкиБоя;
    volatile int уровеньБоя;
    volatile int опытБоя;
    volatile List<Integer> стенкиПоказаны;
    volatile List<String> узлыПоказаны;
    volatile Integer ступеньБояПоказана;
    volatile boolean замокБояСломан;
    volatile long прожито = -1L;
    volatile long часыБыли = -1L;
    volatile int очкиБориВзято;
    volatile int очкиБориПоказано;
    volatile Integer ступеньБориПоказана;
    volatile int очкиШахты;
    volatile int уровеньШахты;
    volatile int опытШахты;
    volatile List<Integer> стенкиШахтыПоказаны;
    volatile List<String> узлыШахтыПоказаны;
    volatile Integer ступеньШахтыПоказана;
    volatile boolean киркаШахтыПоказана;
    volatile long вместеВШахте;
    volatile List<String> рудыУчёбы = List.of();
    volatile boolean первыйУголь;
    volatile boolean первоеЖелезо;
    volatile boolean первыйЛазурит;
    volatile List<String> первыеРуды = List.of();
    volatile boolean первоеКопаниеЖдёт;
    volatile long окноШахтыОткрылосьМс;
    volatile boolean вернулсяВИгру;
    volatile long первоеКопаниеЖдётСМс;
    // Прокачки сада/стада/дружбы раньше жили в обычном ConcurrentHashMap
    // и терялись при перезапуске. Теперь хранятся в сохранении мира.
    // Ступени от 0: на свежем мире ветка ещё не прокачана, и экран навыков
    // не должен показывать фантомный «1» и заполненную шкалу (issue #5).
    volatile int ступеньСада;
    volatile int ступеньСтада;
    volatile int ступеньСтройки;
    volatile int очкиСтройки;
    volatile int ступеньДружбы;
    // Свои очки каждой ветки: очки Бори сюда больше не попадают.
    volatile int очкиСада;
    volatile int очкиСтада;
    volatile int очкиДружбы;

    /** Профили по хозяину. Заполнено только у корня. */
    private final Map<UUID, WorldSkills> профили = new LinkedHashMap<UUID, WorldSkills>();
    /** У профиля — корень, у корня — null. */
    private WorldSkills мойКорень;
    /** Хозяин профиля; у общего профиля null. */
    private UUID чей;
    /** Старый мир: данные лежат в корне и ещё не отданы первому хозяину. */
    private boolean наследие;

    private WorldSkills() {
    }

    private static WorldSkills новая() {
        WorldSkills п = new WorldSkills();
        if (СТЕНД) {
            п.открытые = ИНСТРУМЕНТЫ_НА_СТЕНДЕ;
        }
        п.стартовые();
        return п;
    }

    /**
     * Первая ступень «Строительства» — не покупка, а стартовое умение:
     * иначе ветка показывала «Можно взять — нужно очко», хотя первое очко
     * даётся только за готовую постройку. Остальные ступени покупаются.
     */
    private void стартовые() {
        if (this.открытые.contains("build.oak_log")) {
            return;
        }
        ArrayList<String> новые = new ArrayList<String>(this.открытые);
        новые.add("build.oak_log");
        this.открытые = List.copyOf(новые);
        this.изменено();
    }

    public static WorldSkills get() {
        WorldSkills выбран = ВЫБРАН.get();
        return выбран != null ? выбран : сейчас;
    }

    /**
     * Дальше работать с профилем хозяина {@code чей}. Парная к {@link #назад()}.
     * null — общий профиль (дикая Боря, консоль).
     */
    public static void под(UUID чей) {
        СТЕК.get().push(WorldSkills.get());
        ВЫБРАН.set(КОРЕНЬ.профиль(чей));
    }

    /** Вернуться к профилю, который был до последнего {@link #под(UUID)}. */
    public static void назад() {
        ArrayDeque<WorldSkills> стек = СТЕК.get();
        WorldSkills прежний = стек.isEmpty() ? сейчас : стек.pop();
        if (прежний == сейчас) {
            ВЫБРАН.remove();
        } else {
            ВЫБРАН.set(прежний);
        }
    }

    /** Держать профиль хозяина на этом потоке, не трогая стек (клиентские экраны). */
    public static void держать(UUID чей) {
        ВЫБРАН.set(КОРЕНЬ.профиль(чей));
    }

    public static void держатьКлиентский(WorldSkills профиль) {
        if (профиль == null) {
            ВЫБРАН.remove();
        } else {
            ВЫБРАН.set(профиль);
        }
    }

    public static WorldSkills клиентский(UUID чей) {
        WorldSkills профиль = новая();
        профиль.чей = чей;
        return профиль;
    }

    CompoundTag снимок() {
        CompoundTag снимок = new CompoundTag();
        this.тело(снимок);
        return снимок;
    }

    /** Заменяет игровой прогресс. Клиентские анимации и отметки остаются локальными. */
    public void принятьСнимок(CompoundTag снимок) {
        WorldSkills сервер = load(снимок);
        this.открытые = сервер.открытые;
        this.очкиБоя = сервер.очкиБоя;
        this.уровеньБоя = сервер.уровеньБоя;
        this.опытБоя = сервер.опытБоя;
        this.прожито = сервер.прожито;
        this.очкиБориВзято = сервер.очкиБориВзято;
        this.очкиБориПоказано = сервер.очкиБориПоказано;
        this.очкиШахты = сервер.очкиШахты;
        this.уровеньШахты = сервер.уровеньШахты;
        this.опытШахты = сервер.опытШахты;
        this.ступеньСада = сервер.ступеньСада;
        this.ступеньСтада = сервер.ступеньСтада;
        this.ступеньСтройки = сервер.ступеньСтройки;
        this.ступеньДружбы = сервер.ступеньДружбы;
        this.очкиСада = сервер.очкиСада;
        this.очкиСтада = сервер.очкиСтада;
        this.очкиДружбы = сервер.очкиДружбы;
        this.очкиСтройки = сервер.очкиСтройки;
    }

    /** Хозяин выбранного профиля; null — общий. */
    public static UUID чей() {
        return WorldSkills.get().чей;
    }

    /** Все профили (включая общий) — для начисления прожитого времени. */
    public static List<WorldSkills> все() {
        WorldSkills к = КОРЕНЬ;
        ArrayList<WorldSkills> с = new ArrayList<WorldSkills>();
        с.add(к);
        synchronized (к) {
            с.addAll(к.профили.values());
        }
        return с;
    }

    private synchronized WorldSkills профиль(UUID чей) {
        if (чей == null) {
            return this;
        }
        WorldSkills п = this.профили.get(чей);
        if (п != null) {
            return п;
        }
        п = new WorldSkills();
        п.мойКорень = this;
        п.чей = чей;
        if (this.наследие) {
            // Старый мир хранил один общий прогресс: отдаём его первому,
            // кто зашёл, и дальше у всех свои очки.
            this.скопироватьВ(п);
            this.наследие = false;
            this.статьПустым();
        }
        this.профили.put(чей, п);
        п.стартовые();
        this.setDirty();
        return п;
    }

    private void статьПустым() {
        WorldSkills свежий = new WorldSkills();
        свежий.стартовые();
        свежий.скопироватьВ(this);
        this.наследие = false;
    }

    private void скопироватьВ(WorldSkills к) {
        к.открытые = this.открытые;
        к.очкиБоя = this.очкиБоя;
        к.уровеньБоя = this.уровеньБоя;
        к.опытБоя = this.опытБоя;
        к.стенкиПоказаны = this.стенкиПоказаны;
        к.узлыПоказаны = this.узлыПоказаны;
        к.ступеньБояПоказана = this.ступеньБояПоказана;
        к.замокБояСломан = this.замокБояСломан;
        к.прожито = this.прожито;
        к.часыБыли = this.часыБыли;
        к.очкиБориВзято = this.очкиБориВзято;
        к.очкиБориПоказано = this.очкиБориПоказано;
        к.ступеньБориПоказана = this.ступеньБориПоказана;
        к.очкиШахты = this.очкиШахты;
        к.уровеньШахты = this.уровеньШахты;
        к.опытШахты = this.опытШахты;
        к.стенкиШахтыПоказаны = this.стенкиШахтыПоказаны;
        к.узлыШахтыПоказаны = this.узлыШахтыПоказаны;
        к.ступеньШахтыПоказана = this.ступеньШахтыПоказана;
        к.киркаШахтыПоказана = this.киркаШахтыПоказана;
        к.вместеВШахте = this.вместеВШахте;
        к.рудыУчёбы = this.рудыУчёбы;
        к.первыйУголь = this.первыйУголь;
        к.первоеЖелезо = this.первоеЖелезо;
        к.первыйЛазурит = this.первыйЛазурит;
        к.первыеРуды = this.первыеРуды;
        к.первоеКопаниеЖдёт = this.первоеКопаниеЖдёт;
        к.окноШахтыОткрылосьМс = this.окноШахтыОткрылосьМс;
        к.вернулсяВИгру = this.вернулсяВИгру;
        к.первоеКопаниеЖдётСМс = this.первоеКопаниеЖдётСМс;
        к.ступеньСада = this.ступеньСада;
        к.ступеньСтада = this.ступеньСтада;
        к.ступеньСтройки = this.ступеньСтройки;
        к.очкиСтройки = this.очкиСтройки;
        к.ступеньДружбы = this.ступеньДружбы;
        к.очкиСада = this.очкиСада;
        к.очкиСтада = this.очкиСтада;
        к.очкиДружбы = this.очкиДружбы;
    }

    public static void register() {
        ServerLevelEvents.LOAD.register((сервер, мир) -> {
            if (мир.dimension() == Level.OVERWORLD) {
                WorldSkills.открыт(мир);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(сервер -> {
            КОРЕНЬ = new WorldSkills();
            сейчас = КОРЕНЬ;
            ВЫБРАН.remove();
            СТЕК.get().clear();
        });
        ServerTickEvents.END_SERVER_TICK.register(сервер -> BoryaProgress.тик(сервер.overworld()));
    }

    private static void открыт(ServerLevel мир) {
        КОРЕНЬ = SavedDataSupport.getOrCreate(мир, FACTORY, ИМЯ, WorldSkills::load);
        сейчас = КОРЕНЬ;
        ВЫБРАН.remove();
        СТЕК.get().clear();
        КОРЕНЬ.стартовые();
    }

    void изменено() {
        if (this.мойКорень != null) {
            this.мойКорень.setDirty();
        } else if (this == КОРЕНЬ) {
            this.setDirty();
        }
    }

    private static WorldSkills load(CompoundTag тег) {
        WorldSkills п = new WorldSkills();
        п.прочитать(тег);
        if (тег.contains("профили")) {
            CompoundTag все = тег.getCompoundOrEmpty("профили");
            for (String ключ : все.keySet()) {
                WorldSkills профиль;
                try {
                    UUID чей = UUID.fromString(ключ);
                    профиль = new WorldSkills();
                    профиль.прочитать(все.getCompoundOrEmpty(ключ));
                    профиль.мойКорень = п;
                    профиль.чей = чей;
                    п.профили.put(чей, профиль);
                }
                catch (IllegalArgumentException illegalArgumentException) {
                    // мусорный ключ в сохранении — просто пропускаем
                }
            }
        } else {
            // Мир до разделения очков: прогресс один, отдадим первому хозяину.
            п.наследие = true;
        }
        return п;
    }

    private void прочитать(CompoundTag тег) {
        this.открытые = WorldSkills.строки(тег, "открытые");
        this.очкиБоя = тег.getIntOr("очкиБоя", 0);
        this.уровеньБоя = тег.getIntOr("уровеньБоя", 0);
        this.опытБоя = тег.getIntOr("опытБоя", 0);
        this.стенкиПоказаны = тег.contains("стенкиПоказаны") ? WorldSkills.числа(тег, "стенкиПоказаны") : null;
        this.узлыПоказаны = тег.contains("узлыПоказаны") ? WorldSkills.строки(тег, "узлыПоказаны") : null;
        this.ступеньБояПоказана = тег.contains("ступеньБояПоказана") ? Integer.valueOf(тег.getIntOr("ступеньБояПоказана", 0)) : null;
        this.замокБояСломан = тег.getBooleanOr("замокБояСломан", false);
        this.прожито = тег.contains("прожито") ? тег.getLongOr("прожито", 0L) : -1L;
        this.часыБыли = тег.contains("часыБыли") ? тег.getLongOr("часыБыли", 0L) : -1L;
        this.очкиБориВзято = тег.getIntOr("очкиБориВзято", 0);
        this.очкиБориПоказано = тег.getIntOr("очкиБориПоказано", 0);
        this.ступеньБориПоказана = тег.contains("ступеньБориПоказана") ? Integer.valueOf(тег.getIntOr("ступеньБориПоказана", 0)) : null;
        this.очкиШахты = тег.getIntOr("очкиШахты", 0);
        this.уровеньШахты = тег.getIntOr("уровеньШахты", 0);
        this.опытШахты = тег.getIntOr("опытШахты", 0);
        this.стенкиШахтыПоказаны = тег.contains("стенкиШахтыПоказаны") ? WorldSkills.числа(тег, "стенкиШахтыПоказаны") : null;
        this.узлыШахтыПоказаны = тег.contains("узлыШахтыПоказаны") ? WorldSkills.строки(тег, "узлыШахтыПоказаны") : null;
        this.ступеньШахтыПоказана = тег.contains("ступеньШахтыПоказана") ? Integer.valueOf(тег.getIntOr("ступеньШахтыПоказана", 0)) : null;
        this.киркаШахтыПоказана = тег.getBooleanOr("киркаШахтыПоказана", false);
        this.вместеВШахте = тег.getLongOr("вместеВШахте", 0L);
        this.рудыУчёбы = тег.contains("рудыУчёбы") ? WorldSkills.строки(тег, "рудыУчёбы") : List.of();
        this.первыйУголь = тег.getBooleanOr("первыйУголь", false);
        this.первоеЖелезо = тег.getBooleanOr("первоеЖелезо", false);
        this.первыйЛазурит = тег.getBooleanOr("первыйЛазурит", false);
        this.первыеРуды = тег.contains("первыеРуды") ? WorldSkills.строки(тег, "первыеРуды") : List.of();
        this.первоеКопаниеЖдёт = тег.getBooleanOr("первоеКопаниеЖдёт", false);
        this.ступеньСада = Math.max(0, тег.getIntOr("ступеньСада", 0));
        this.ступеньСтада = Math.max(0, тег.getIntOr("ступеньСтада", 0));
        this.ступеньДружбы = Math.max(0, тег.getIntOr("ступеньДружбы", 0));
        this.ступеньСтройки = Math.max(0, тег.getIntOr("ступеньСтройки", 0));
        this.очкиСтройки = Math.max(0, тег.getIntOr("очкиСтройки", 0));
        this.очкиСада = Math.max(0, тег.getIntOr("очкиСада", 0));
        this.очкиСтада = Math.max(0, тег.getIntOr("очкиСтада", 0));
        this.очкиДружбы = Math.max(0, тег.getIntOr("очкиДружбы", 0));
    }

    public CompoundTag writeNbt(CompoundTag nbt) {
        this.тело(nbt);
        if (!this.профили.isEmpty()) {
            CompoundTag все = new CompoundTag();
            synchronized (this) {
                for (Map.Entry<UUID, WorldSkills> пара : this.профили.entrySet()) {
                    CompoundTag под = new CompoundTag();
                    пара.getValue().тело(под);
                    все.put(пара.getKey().toString(), под);
                }
            }
            nbt.put("профили", все);
        }
        return nbt;
    }

    private void тело(CompoundTag nbt) {
        ListTag открытые = new ListTag();
        this.открытые.forEach(s -> открытые.add(StringTag.valueOf((String)s)));
        nbt.put("открытые", (Tag)открытые);
        nbt.putInt("очкиБоя", this.очкиБоя);
        nbt.putInt("уровеньБоя", this.уровеньБоя);
        nbt.putInt("опытБоя", this.опытБоя);
        if (this.стенкиПоказаны != null) {
            final ListTag стенки = new ListTag();
            this.стенкиПоказаны.forEach(i -> стенки.add(IntTag.valueOf((int)i)));
            nbt.put("стенкиПоказаны", (Tag)стенки);
        }
        if (this.узлыПоказаны != null) {
            final ListTag узлы = new ListTag();
            this.узлыПоказаны.forEach(s -> узлы.add(StringTag.valueOf((String)s)));
            nbt.put("узлыПоказаны", (Tag)узлы);
        }
        if (this.ступеньБояПоказана != null) {
            nbt.putInt("ступеньБояПоказана", this.ступеньБояПоказана.intValue());
        }
        nbt.putBoolean("замокБояСломан", this.замокБояСломан);
        nbt.putLong("прожито", this.прожито);
        nbt.putLong("часыБыли", this.часыБыли);
        nbt.putInt("очкиБориВзято", this.очкиБориВзято);
        nbt.putInt("очкиБориПоказано", this.очкиБориПоказано);
        if (this.ступеньБориПоказана != null) {
            nbt.putInt("ступеньБориПоказана", this.ступеньБориПоказана.intValue());
        }
        nbt.putInt("очкиШахты", this.очкиШахты);
        nbt.putInt("уровеньШахты", this.уровеньШахты);
        nbt.putInt("опытШахты", this.опытШахты);
        if (this.стенкиШахтыПоказаны != null) {
            final ListTag стенкиШахты = new ListTag();
            this.стенкиШахтыПоказаны.forEach(i -> стенкиШахты.add(IntTag.valueOf((int)i)));
            nbt.put("стенкиШахтыПоказаны", (Tag)стенкиШахты);
        }
        if (this.узлыШахтыПоказаны != null) {
            final ListTag узлыШахты = new ListTag();
            this.узлыШахтыПоказаны.forEach(s -> узлыШахты.add(StringTag.valueOf((String)s)));
            nbt.put("узлыШахтыПоказаны", (Tag)узлыШахты);
        }
        if (this.ступеньШахтыПоказана != null) {
            nbt.putInt("ступеньШахтыПоказана", this.ступеньШахтыПоказана.intValue());
        }
        nbt.putBoolean("киркаШахтыПоказана", this.киркаШахтыПоказана);
        nbt.putLong("вместеВШахте", this.вместеВШахте);
        ListTag руды = new ListTag();
        this.рудыУчёбы.forEach(s -> руды.add(StringTag.valueOf((String)s)));
        nbt.put("рудыУчёбы", (Tag)руды);
        nbt.putBoolean("первыйУголь", this.первыйУголь);
        nbt.putBoolean("первоеЖелезо", this.первоеЖелезо);
        nbt.putBoolean("первыйЛазурит", this.первыйЛазурит);
        ListTag первые = new ListTag();
        this.первыеРуды.forEach(s -> первые.add(StringTag.valueOf((String)s)));
        nbt.put("первыеРуды", (Tag)первые);
        nbt.putBoolean("первоеКопаниеЖдёт", this.первоеКопаниеЖдёт);
        nbt.putInt("ступеньСада", this.ступеньСада);
        nbt.putInt("ступеньСтада", this.ступеньСтада);
        nbt.putInt("ступеньДружбы", this.ступеньДружбы);
        nbt.putInt("ступеньСтройки", this.ступеньСтройки);
        nbt.putInt("очкиСтройки", this.очкиСтройки);
        nbt.putInt("очкиСада", this.очкиСада);
        nbt.putInt("очкиСтада", this.очкиСтада);
        nbt.putInt("очкиДружбы", this.очкиДружбы);
    }

    private static List<String> строки(CompoundTag тег, String ключ) {
        ArrayList<String> с = new ArrayList<String>();
        ListTag список = тег.getListOrEmpty(ключ);
        for (int i = 0; i < список.size(); ++i) {
            с.add(список.getStringOr(i, ""));
        }
        return List.copyOf(с);
    }

    private static List<Integer> числа(CompoundTag тег, String ключ) {
        ArrayList<Integer> с = new ArrayList<Integer>();
        ListTag список = тег.getListOrEmpty(ключ);
        for (int i = 0; i < список.size(); ++i) {
            с.add(список.getIntOr(i, 0));
        }
        return List.copyOf(с);
    }
}
