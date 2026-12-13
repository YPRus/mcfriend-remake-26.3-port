/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Hide;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.ДомЖителя;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.task.Теснота;
import net.donila.friend.task.УВхода;
import net.donila.friend.task.Ягоды;
import net.donila.friend.wood.Axes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;

public final class Поесть
implements Task {
    static final int RANK = 11;
    public static final double ЕСТ_НИЖЕ = 7.0;
    public static final double ДОБЫВАЕТ_НИЖЕ = 5.0;
    /**
     * Сам Боря садится есть только когда действительно голоден (3 полоски из
     * 10). Раньше хватало «меньше 7», и он перекусывал на 5–6 полосках —
     * игроки жаловались, что он ест постоянно и зря переводит еду.
     */
    static final double САМ_ЕСТ_НИЖЕ = 3.0;
    static final double ЗАПАС = 10.0;
    static final int ДОМ_ДАЛЬ = 64;
    static final int ДОМ_ДАЛЬ_С_КНОПКОЙ = 32;
    static final int ЗВЕРЬ_ДАЛЬ = 64;
    static final int ЗВЕРЬ_ДАЛЬ_С_КНОПКОЙ = 16;
    static final double ТЫ_ДАЛЬ = 64.0;
    static final double КРИКНУТЬ_БЛИЖЕ = 10.0;
    static final int ЖДЁТ_ОТВЕТА = 30;
    static final double ЖДЁТ_ИДЯ = 3.0;
    static final int ЖДЁТ_ПЕРВЫЙ = 10;
    static final int МЯСО_БРОСИТЬ = 100;
    static final double ИЗ_ВОДЫ = 4.0;
    static final int ПЛАН_КАЖДЫЕ = 20;
    static final int ИДТИ_ДОЛЬШЕ = 1200;
    static final int ГНАТЬСЯ_ДОЛЬШЕ = 600;
    static final long НЕ_ДОСТАТЬ = 1200L;
    static final int ПОДБИРАТЬ = 400;
    static final double ДОБЫЧА_ДАЛЬ = 8.0;
    static final double ДОСТАТЬ = 2.6;
    static final int УДАР_КАЖДЫЕ = 12;
    static final int ЗАГОН_ДАЛЬ = 16;
    static final int ЗАГОН_КЛЕТОК = 400;
    static final int У_СУНДУКА = 10;
    static final String ХОЧУ = "голод: охота";
    private ДомЖителя.Сундук чужой;
    private long чужойС;
    private boolean сказалЧужой;
    private final Map<Long, Long> чужиеНедостать = new HashMap<Long, Long>();
    static final long НАВЕРХ_СНОВА = 1200L;
    private long наверхНеДо;
    static final double ОБХОД_БЕЗ_ТЕБЯ = 64.0;
    static final double ОБХОД_С_ТОБОЙ = 48.0;
    static final int ОБХОД_ТОЧЕК = 8;
    static final int ОБХОД_ДО_ТОЧКИ = 600;
    public static final double ДОМОЙ_НИЖЕ = 3.0;
    static final int ДАЛЕКО_ДОЛЬШЕ = 6000;
    static final double ПРИШЁЛ = 48.0;
    private План план = План.НИЧЕГО;
    private long планДо;
    private Шаг шаг = Шаг.ЕСТ;
    private boolean кончил;
    private long шагС;
    private BlockPos сундук;
    private BlockPos открыт;
    private boolean взял;
    private long паузаДо;
    private Animal зверь;
    private Vec3 гдеУбил;
    private boolean охотился;
    private boolean убратьТопор;
    private long готовВ;
    private int неДошёл;
    private long уБерегаС = -1L;
    static final int У_БЕРЕГА = 40;
    private BlockPos куда;
    private long послалВ;
    private ServerPlayer ты;
    private boolean спросил;
    private boolean рядомПросить;
    private double ближеВсего;
    private long ближеС = -1L;
    static final long НЕ_БЛИЖЕ_ТИКОВ = 300L;
    private long спросилВ;
    private long ждатьДо;
    private long взятоДо;
    private final List<BoryaEntity.Подобрал> разом = new ArrayList<BoryaEntity.Подобрал>();
    private long разомС;
    static final long ЖДЁТ_РАЗОМ = 80L;
    private boolean напомнил;
    private boolean благодарить;
    private boolean своё;
    private final Object охотаЧья = new Object();
    private final Map<UUID, ItemEntity> добыча = new HashMap<UUID, ItemEntity>();
    private final Map<UUID, Map<Item, Integer>> былоУТебя = new HashMap<UUID, Map<Item, Integer>>();
    static final double ПОДОБРАЛ_ТЫ = 3.0;
    static final long ДУЕТСЯ = 1200L;
    private Vec3 обходС;
    private ServerPlayer обходТы;
    private double обходУгол;
    private int обходТочка;
    private long точкаС;
    private BlockPos точкаКуда;
    private double точкаБыло;
    private long точкаПровер;
    private ServerPlayer кТебе;
    private Object взгляд;
    private int trip = -1;
    private BlockPos послан;
    private final Map<UUID, Long> недостать = new HashMap<UUID, Long>();
    private final Set<UUID> вВоде = new HashSet<UUID>();
    private final Map<UUID, Загон> загоны = new HashMap<UUID, Загон>();
    private ItemStack еда = ItemStack.EMPTY;
    private ItemStack костюм = ItemStack.EMPTY;
    private boolean вРуке;
    private int пауза;
    private int ждал;
    private int жевал;
    private int жевать;
    private boolean кБрошеннойШёл;
    private long кБрошеннойПослал;
    private boolean уходилСКнопки;
    private long золотоВ;
    private long отдалСвоюВ;
    private long бурчитВ;
    static final int ЗАКАЗ_ДОЛЬШЕ = 12000;
    private long заказС = -1L;
    private int заказЦель;
    private int заказКругов;
    private boolean обходШире;
    private int отложено;
    private ServerPlayer отложеноКому;
    private long отложеноС;
    private static final Pattern СЛОВО_ОТДАТЬ = Pattern.compile("(^|[^а-яё])(держи|на|вот|бери|возьми|угощайся|забери)([^а-яё]|$)");
    private boolean елСам;
    private long отдатьС;
    private long кинутьВ;
    private boolean далеко;
    private boolean приВстрече;
    private long приВстречеДля;
    static final double ПРИ_ВСТРЕЧЕ_ДАЛЬ = 60.0;
    private Vec3 заказГдеТы;
    private double ближеК = Double.MAX_VALUE;
    private long ближеВ;
    private Identifier просьба;
    private long просьбаДо;
    private static final Set<Item> СЫРОЕ = Set.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON);
    private ItemStack назад = ItemStack.EMPTY;
    private ServerPlayer кому;
    private long назадС;

    public boolean просит() {
        return this.шаг == Шаг.ПРОСИТ;
    }

    private boolean неБлиже(BoryaEntity who, ServerPlayer ты, long сейчас) {
        double d = who.distanceTo((Entity)ты);
        if (this.ближеС < 0L || d < this.ближеВсего - 1.0) {
            this.ближеВсего = d;
            this.ближеС = сейчас;
            return false;
        }
        if (сейчас - this.ближеС < 300L || d <= 3.0 && Sights.видитТебя((Entity)who, (Entity)ты)) {
            return false;
        }
        if (!Теснота.подЗемлёй(who.level(), who.blockPosition()) && !Теснота.подЗемлёй(who.level(), ты.blockPosition())) {
            return false;
        }
        this.ближеС = сейчас;
        McFriend.LOGGER.info("Боря: голоден — {} с не ближе к тебе ({} бл), под землёй: переношусь к тебе", 15L, String.format(Locale.ROOT, "%.0f", d));
        return true;
    }

    @Override
    public String name() {
        return "Поесть";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "ест";
            case 1, 2 -> {
                if (this.чужой != null) {
                    yield "ворует еду в доме жителя";
                }
                yield "за едой в сундук";
            }
            case 3 -> "охотится";
            case 4 -> "подбирает добычу";
            case 9 -> "несёт тебе еду";
            case 5 -> "просит еду";
            case 6 -> "обходит округу, ищет зверя";
            case 7 -> "идёт домой за едой";
            case 8 -> "идёт к тебе за едой";
            case 10 -> "выбирается наверх за едой";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerLevel мир;
        block11: {
            block10: {
                Level Level = who.level();
                if (!(Level instanceof ServerLevel)) break block10;
                мир = (ServerLevel)Level;
                if (!who.погиб() && !who.вОбмороке() && !who.isSleeping()) break block11;
            }
            return false;
        }
        double сыт = Поесть.сытость(who);
        // «Ходи за мной» важнее будничной охоты: раньше голод ранга 11
        // перебивал Follow ранга 10, и Боря убегал есть вопреки команде.
        // Голодный до 2 квадратиков всё равно идёт есть.
        if (who.switched("ходить за мной") && сыт >= 2.0) {
            return false;
        }
        // /строй важнее будничного перекуса: при сытости 3 и выше Боря не
        // бросает постройку. Совсем голодным (ниже 2) он всё же идёт есть.
        if (who.стройки().первый() != null && сыт >= 2.0) {
            return false;
        }
        this.отложенное(who);
        this.попутно(who, мир, сыт);
        if (who.голод().кусочекДали() != null) {
            return true;
        }
        if (who.найдиЕды() != null && (сыт >= 7.0 || сыт >= 5.0 && Поесть.выбрать(who, сыт).isEmpty())) {
            return this.заказ(who, мир);
        }
        if (who.найдиЕды() == null && сыт >= САМ_ЕСТ_НИЖЕ) {
            return false;
        }
        if (!Поесть.выбрать(who, сыт).isEmpty()) {
            return true;
        }
        if (сыт >= 5.0) {
            return false;
        }
        if (Ягоды.голодКЯгодам(who, мир)) {
            return false;
        }
        long сейчас = мир.getGameTime();
        if (сейчас >= this.планДо) {
            this.планДо = сейчас + 20L;
            this.план = this.спланировать(who, мир, сыт);
            who.голод().некуда(this.план == План.НИЧЕГО && !who.вПутиДомой());
        }
        return this.план != План.НИЧЕГО;
    }

    @Override
    public void begin(BoryaEntity who) {
        ServerLevel мир = (ServerLevel)who.level();
        this.кончил = false;
        this.шагС = мир.getGameTime();
        this.рядомПросить = false;
        this.ближеС = -1L;
        this.открыт = null;
        this.взял = false;
        this.гдеУбил = null;
        this.охотился = false;
        this.убратьТопор = false;
        this.куда = null;
        this.неДошёл = 0;
        this.уБерегаС = -1L;
        this.послалВ = -4611686018427387904L;
        this.спросил = false;
        this.взятоДо = who.подобрал() != null ? who.подобрал().когда() : Long.MIN_VALUE;
        this.разом.clear();
        this.напомнил = false;
        this.благодарить = false;
        this.своё = false;
        this.добыча.clear();
        this.былоУТебя.clear();
        this.trip = -1;
        this.послан = null;
        this.уходилСКнопки = false;
        double сыт = Поесть.сытость(who);
        BoryaEntity.Подобрал кусочек = who.голод().взятьКусочек();
        if (кусочек != null) {
            ItemStack вМешке = Поесть.вМешке(who, кусочек.что());
            if (!вМешке.isEmpty()) {
                this.благодарить = true;
                this.начатьЕсть(who, вМешке);
                McFriend.LOGGER.info("Боря: ем, что ты дал на «дашь откусить?» — {}", вМешке.getHoverName().getString());
                return;
            }
            Remark.сказать(who, Lines.ЕДА_СПАСИБО, null);
            this.кончил = true;
            return;
        }
        ItemStack своё = Поесть.выбрать(who, сыт);
        if (!своё.isEmpty() && (who.найдиЕды() == null || сыт < 7.0)) {
            this.начатьЕсть(who, своё);
            return;
        }
        this.отдатьС = 0L;
        this.кинутьВ = 0L;
        switch (this.план.ordinal()) {
            case 1: {
                this.шаг = Шаг.К_СУНДУКУ;
                this.ухожу(who);
                break;
            }
            case 8: {
                this.сундук = this.чужой.где();
                this.шаг = Шаг.К_СУНДУКУ;
                this.чужойС = мир.getGameTime();
                this.сказалЧужой = false;
                this.ухожу(who);
                McFriend.LOGGER.info("Боря: голоден, еды нигде нет — иду в дом жителя к сундуку {}{}", this.сундук.toShortString(), (this.чужой.твой() ? " (сундук поставил игрок)" : ""));
                break;
            }
            case 2: {
                this.шаг = Шаг.ОХОТА;
                this.ухожу(who);
                this.взятьОружие(who);
                if (who.switched("ходить за мной")) break;
                Remark.сказать(who, Lines.ЕДА_ОХОТА, this.охотаЧья, Set.of("охота"));
                break;
            }
            case 3: {
                this.шаг = Шаг.ПРОСИТ;
                break;
            }
            case 4: {
                this.шаг = Шаг.ОБХОДИТ;
                this.начатьОбход(who, мир);
                break;
            }
            case 5: {
                this.шаг = Шаг.ДОМОЙ;
                Remark.сказать(who, Lines.ЕДА_ДОМОЙ, null);
                break;
            }
            case 7: {
                this.шаг = Шаг.ОТДАЁТ;
                break;
            }
            case 6: {
                this.шаг = Шаг.К_ТЕБЕ;
                this.просить(Lines.ЕДА_ПРИШЁЛ, мир.getGameTime() + 6000L);
                break;
            }
            case 9: {
                this.шаг = Шаг.НАВЕРХ;
                break;
            }
            default: {
                this.кончил = true;
            }
        }
        McFriend.LOGGER.info("Боря: голоден, сытость {} — {}", String.format(Locale.ROOT, "%.1f", сыт), this.doing());
    }

    @Override
    public void tick(BoryaEntity who) {
        Level Level;
        if (this.кончил || !((Level = who.level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        long сейчас = мир.getGameTime();
        this.показ(who, сейчас);
        this.отложенное(who);
        if (this.шаг != Шаг.ПРОСИТ && who.подобрал() != null) {
            this.взятоДо = Math.max(this.взятоДо, who.подобрал().когда());
        }
        if (this.ищетСебе(who) && this.кБрошенному(who, мир, сейчас)) {
            return;
        }
        if (this.чужой != null && this.изДеревни(who, мир, сейчас)) {
            return;
        }
        if (who.найдиЕды() != null && who.найдиЕдыПозвал() && this.шаг != Шаг.ОТДАЁТ && this.шаг != Шаг.ЕСТ) {
            McFriend.LOGGER.info("Боря: «Найди еды» — ты позвал, бросаю «{}», несу тебе, что добыл", this.doing());
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            this.шаг = Шаг.ОТДАЁТ;
            this.отдатьС = 0L;
            this.кинутьВ = 0L;
        }
        switch (this.шаг.ordinal()) {
            case 0: {
                this.есть(who);
                break;
            }
            case 1: 
            case 2: {
                this.кСундуку(who, мир, сейчас);
                break;
            }
            case 3: {
                this.охота(who, мир, сейчас);
                break;
            }
            case 4: {
                this.подбирать(who, мир, сейчас);
                break;
            }
            case 5: {
                this.просить(who, мир, сейчас);
                break;
            }
            case 6: {
                this.обходить(who, мир, сейчас);
                break;
            }
            case 7: {
                this.домой(who, мир, сейчас);
                break;
            }
            case 8: {
                this.кТебе(who, мир, сейчас);
                break;
            }
            case 9: {
                this.отдать(who, мир, сейчас);
                break;
            }
            case 10: {
                this.наверх(who, мир, сейчас);
            }
        }
    }

    boolean ищетСебе(BoryaEntity who) {
        return !(this.шаг != Шаг.ОХОТА && this.шаг != Шаг.ОБХОДИТ && this.шаг != Шаг.К_СУНДУКУ && this.шаг != Шаг.СУНДУК && this.шаг != Шаг.ДОМОЙ && this.шаг != Шаг.К_ТЕБЕ && this.шаг != Шаг.НАВЕРХ || who.найдиЕды() != null && !(Поесть.сытость(who) < 7.0));
    }

    private boolean кБрошенному(BoryaEntity who, ServerLevel мир, long сейчас) {
        ItemStack своё;
        if (this.кБрошеннойШёл && !(своё = Поесть.выбрать(who, Поесть.сытость(who))).isEmpty()) {
            this.кБрошеннойШёл = false;
            McFriend.LOGGER.info("Боря: голоден, искал еду — поднял, что ты кинул: ем {}", своё.getHoverName().getString());
            this.начатьЕсть(who, своё);
            return true;
        }
        ItemEntity вещь = null;
        for (ItemEntity e2 : мир.getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate(8.0), e -> e.isAlive() && e.getOwner() instanceof ServerPlayer && Pickup.лежит(e) && !who.цветокМусор((ItemEntity)e) && Поесть.можноИзРук(e.getItem()))) {
            if (вещь != null && !(e2.distanceToSqr((Entity)who) < вещь.distanceToSqr((Entity)who))) continue;
            вещь = e2;
        }
        if (вещь == null) {
            if (this.кБрошеннойШёл) {
                this.кБрошеннойШёл = false;
                if (this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }
            }
            return false;
        }
        if (!this.кБрошеннойШёл) {
            McFriend.LOGGER.info("Боря: голоден, ищу еду — ты кинул {}, беру", вещь.getItem().getHoverName().getString());
        }
        this.кБрошеннойШёл = true;
        this.смотреть(who, вещь);
        if (Pickup.достаёт(who, вещь)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            if (вещь.hasPickUpDelay()) {
                вещь.setDefaultPickUpDelay();
            }
            who.притянуть(вещь);
            return true;
        }
        if (сейчас - this.кБрошеннойПослал >= 20L || who.цельХода() == null) {
            this.кБрошеннойПослал = сейчас;
            if (who.WalkTo(вещь.blockPosition())) {
                this.trip = who.trip();
            }
        }
        return true;
    }

    private boolean изДеревни(BoryaEntity who, ServerLevel мир, long сейчас) {
        if (!who.switched("ходить за мной")) {
            return false;
        }
        if (сейчас - this.чужойС > 600L) {
            McFriend.LOGGER.info("Боря: в доме жителя уже 30 с — бросаю, к тебе");
            this.кончил = true;
            return true;
        }
        if (ДомЖителя.злыеРядом(мир, who.position())) {
            McFriend.LOGGER.info("Боря: в деревне злой — бросаю поход за едой, к тебе");
            ДомЖителя.кТебе(who);
            this.кончил = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил
            || who.ordered()
            || who.switched("ходить за мной") && Поесть.сытость(who) >= 2.0;
    }

    @Override
    public void end(BoryaEntity who) {
        Level Level;
        if (this.вРуке) {
            who.stopUsingItem();
        }
        if (this.уходилСКнопки && who.switched("ходить за мной")) {
            who.заМнойОтсюда(null, 0L);
            McFriend.LOGGER.info("Боря: с «Иди за мной» ходил есть — полминуты стоянки считаю заново");
        }
        this.уходилСКнопки = false;
        this.чужой = null;
        this.снять(who);
        this.отдатьНазад(who);
        this.обходШире = false;
        who.голод().неЖдать();
        this.спросил = false;
        if (this.открыт != null && (Level = who.level()) instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            net.donila.friend.box.Box.close((Level)мир, this.открыт);
        }
        this.открыт = null;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
        who.hurry(false);
        who.догоняет(false);
        who.вплавь(false);
        who.строить(false);
        who.неХочу(ХОЧУ);
        this.смотреть(who, null);
        if (this.убратьТопор) {
            ItemStack рука = who.getMainHandItem();
            if (Axes.ступень(рука) > 0) {
                who.setItemInHand(InteractionHand.MAIN_HAND, who.stow(рука));
            }
            this.убратьТопор = false;
        }
        this.планДо = 0L;
        this.зверь = null;
        this.ты = null;
    }

    private План спланировать(BoryaEntity who, ServerLevel мир, double сыт) {
        План п = this.выбратьПлан(who, мир, сыт);
        return this.сперваНаверх(who, мир, п) ? План.НАВЕРХ : п;
    }

    private boolean сперваНаверх(BoryaEntity who, ServerLevel мир, План п) {
        return (п == План.СУНДУК || п == План.ДЕРЕВНЯ || п == План.ОХОТА || п == План.ОБХОД || п == План.ДОМОЙ) && мир.getGameTime() >= this.наверхНеДо && !WalkerEntity.выбрался((Level)мир, who.blockPosition()) && !who.шахта().глубоко(who);
    }

    private План выбратьПлан(BoryaEntity who, ServerLevel мир, double сыт) {
        this.сундук = null;
        this.зверь = null;
        this.ты = null;
        this.чужой = null;
        if (!Поесть.свободен(who, сыт)) {
            return План.НИЧЕГО;
        }
        if (who.шахта().глубоко(who)) {
            this.ты = Поесть.кого(who, мир, мир.getGameTime());
            return this.ты != null ? План.ПРОСИТЬ : План.НИЧЕГО;
        }
        if (who.вПутиДомой()) {
            if (Поесть.можноОхотиться(who, мир, сыт)) {
                this.зверь = this.найтиЗверя(who, мир, 16, мир.getGameTime());
                if (this.зверь != null) {
                    return План.ОХОТА;
                }
            }
            return План.НИЧЕГО;
        }
        boolean кнопка = who.switched("ходить за мной");
        long сейчас = мир.getGameTime();
        this.сундук = Поесть.сундукСЕдой(who, мир, кнопка ? 32 : 64);
        if (this.сундук != null) {
            return План.СУНДУК;
        }
        ServerPlayer ты = Поесть.кого(who, мир, сейчас);
        if (ты != null && who.погода().снаружиДождь() && (!who.погода().вУкрытии() || (double)ты.distanceTo((Entity)who) > 6.0)) {
            ты = null;
        }
        if (ты != null && who.голод().сразуПросит()) {
            this.ты = ты;
            this.просить(Lines.ЕДА_ЛЕНЬ, сейчас + 600L);
            return План.ПРОСИТЬ;
        }
        boolean охота = Поесть.можноОхотиться(who, мир, сыт);
        if (охота) {
            this.зверь = this.найтиЗверя(who, мир, кнопка ? 16 : 64, сейчас);
            if (this.зверь != null) {
                return План.ОХОТА;
            }
        }
        if (кнопка) {
            if (this.вДеревню(who, мир, true, сейчас)) {
                return План.ДЕРЕВНЯ;
            }
            this.ты = ты;
            return ты != null ? План.ПРОСИТЬ : План.НИЧЕГО;
        }
        ServerPlayer рядом = Поесть.рядом(who, мир);
        HomeMemory.Дом дом = who.дом().дом();
        if (рядом == null && сыт < 3.0) {
            if (this.вДеревню(who, мир, false, сейчас)) {
                return План.ДЕРЕВНЯ;
            }
            if (дом != null && Поесть.вдалиОтДома(who)) {
                return План.ДОМОЙ;
            }
            if (дом == null) {
                this.кТебе = Поесть.ктоНибудь(who, мир);
                if (this.кТебе != null) {
                    return План.К_ТЕБЕ;
                }
            }
        }
        if (охота && !who.голод().обошёлНедавно(сейчас) && !who.entityTags().contains("голод_без_обхода")) {
            return План.ОБХОД;
        }
        if (this.вДеревню(who, мир, false, сейчас)) {
            return План.ДЕРЕВНЯ;
        }
        if (ты != null) {
            this.ты = ты;
            return План.ПРОСИТЬ;
        }
        if (рядом == null && охота) {
            this.кТебе = Поесть.ктоНибудь(who, мир);
            if (this.кТебе != null) {
                return План.К_ТЕБЕ;
            }
        }
        return План.НИЧЕГО;
    }

    private boolean вДеревню(BoryaEntity who, ServerLevel мир, boolean кнопка, long сейчас) {
        this.чужой = ДомЖителя.найти(who, мир, кнопка, this.чужиеНедостать, сейчас);
        return this.чужой != null;
    }

    private static boolean вдалиОтДома(BoryaEntity who) {
        HomeMemory.Дом дом = who.дом().дом();
        return дом == null || Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > 64.0;
    }

    static ServerPlayer рядом(BoryaEntity who, ServerLevel мир) {
        if (who.шахта().тыНедоступен()) {
            return null;
        }
        ServerPlayer ближний = null;
        double ближе = 4096.0;
        for (ServerPlayer п : мир.players()) {
            double d = п.distanceToSqr((Entity)who);
            if (!п.isAlive() || п.isSpectator() || !(d <= ближе)) continue;
            ближний = п;
            ближе = d;
        }
        return ближний;
    }

    private static ServerPlayer ктоНибудь(BoryaEntity who, ServerLevel мир) {
        if (who.шахта().тыНедоступен()) {
            return null;
        }
        ServerPlayer ближний = null;
        double ближе = Double.MAX_VALUE;
        for (ServerPlayer п : мир.players()) {
            double d = п.distanceToSqr((Entity)who);
            if (!п.isAlive() || п.isSpectator() || !(d < ближе)) continue;
            ближний = п;
            ближе = d;
        }
        return ближний;
    }

    private static boolean можноОхотиться(BoryaEntity who, ServerLevel мир, double сыт) {
        return сыт < 2.0 || !who.погода().снаружиДождь() && !Sleep.ночь(мир) && !Tiredness.устал(who);
    }

    private static boolean свободен(BoryaEntity who, double сыт) {
        Task дело = who.tasks().current();
        if (дело instanceof Поесть) {
            return true;
        }
        if (Sleep.пораСпать(who)) {
            return false;
        }
        if (дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle || дело instanceof УВхода || дело instanceof Follow || дело instanceof Hide || дело instanceof Блоки) {
            return true;
        }
        return сыт < (Поесть.вдалиОтДома(who) ? 3.0 : 2.0);
    }

    private static ServerPlayer кого(BoryaEntity who, ServerLevel мир, long сейчас) {
        if (who.злится() || !who.голод().можноПросить(who, сейчас) || who.шахта().тыНедоступен()) {
            return null;
        }
        ServerPlayer ближний = null;
        double ближе = 4096.0;
        for (ServerPlayer п : мир.players()) {
            double d;
            if (!п.isAlive() || п.isSpectator() || !((d = п.distanceToSqr((Entity)who)) <= ближе)) continue;
            ближний = п;
            ближе = d;
        }
        return ближний;
    }

    private void ухожу(BoryaEntity who) {
        if (!who.switched("ходить за мной")) {
            return;
        }
        this.уходилСКнопки = true;
        if (!who.голод().ушёлСКнопки()) {
            who.голод().ушёлСКнопки(true);
            Remark.сказать(who, Lines.ЕДА_СХОЖУ, null);
        }
    }

    static double сытость(BoryaEntity who) {
        return who.meters().value("сытость");
    }

    static boolean сырое(ItemStack s) {
        return !s.isEmpty() && СЫРОЕ.contains(s.getItem());
    }

    /**
     * Еду, которую не стыдно отдать игроку: только приготовленное. Сырое мясо
     * и рыбу Боря сперва жарит в печке (задача «Готовит»).
     */
    static boolean можноДать(ItemStack s) {
        return s.has(DataComponents.FOOD) && !Поесть.сырое(s)
            && !(s.getItem() == Items.GOLDEN_APPLE) && !(s.getItem() == Items.ENCHANTED_GOLDEN_APPLE);
    }

    /**
     * Что отдаём по заказу «Найди еды». Сырое мясо и рыбу тоже: для этого
     * в репликах есть отдельная метка «сырое» («вот, сырое, но еда»).
     * Раньше заказ считал только готовое, поэтому Боря после охоты до
     * таймаута бегал за новым мясом и ничего не отдавал.
     */
    static boolean можноОтдать(ItemStack s) {
        return (Поесть.можноДать(s) || Поесть.сырое(s))
            && !(s.getItem() == Items.GOLDEN_APPLE) && !(s.getItem() == Items.ENCHANTED_GOLDEN_APPLE);
    }

    /**
     * 26.3 убрал {@code LivingEntity#eatFood}: сытость и эффекты теперь применяет компонент
     * {@code Consumable} (он же проигрывает звук еды), а списание и игровое событие EAT
     * остались за вызывающим — как и в старом {@code eatFood}.
     */
    static void съесть(Level мир, BoryaEntity кто, ItemStack стопка) {
        net.minecraft.world.item.component.Consumable съедание = (net.minecraft.world.item.component.Consumable)стопка.get(DataComponents.CONSUMABLE);
        if (съедание == null) {
            return;
        }
        съедание.onConsume(мир, (net.minecraft.world.entity.LivingEntity)кто, стопка);
        стопка.shrink(1);
        кто.gameEvent(net.minecraft.world.level.gameevent.GameEvent.EAT);
    }

    static boolean плохая(ItemStack s) {
        FoodProperties еда = (FoodProperties)s.get(DataComponents.FOOD);
        if (еда == null || (s.getItem() == Items.CHICKEN)) {
            return false;
        }
        return net.donila.friend.item.FoodEffects.вредит(s);
    }

    static boolean особая(ItemStack s) {
        return (s.getItem() == Items.GOLDEN_APPLE) || (s.getItem() == Items.ENCHANTED_GOLDEN_APPLE) || (s.getItem() == Items.GOLDEN_CARROT) || (s.getItem() == Items.CHORUS_FRUIT) || (s.getItem() == Items.SUSPICIOUS_STEW);
    }

    public static boolean можноСамому(ItemStack s) {
        return Food.edible(s) && !Поесть.плохая(s) && !Поесть.особая(s);
    }

    static boolean можноИзРук(ItemStack s) {
        return Поесть.можноСамому(s) || (s.getItem() == Items.GOLDEN_CARROT);
    }

    public static ItemStack выбрать(BoryaEntity who, double сыт) {
        Meter сытость = who.meters().get("сытость");
        double место = (сытость == null ? 10.0 : сытость.max()) - сыт;
        ItemStack лучшая = ItemStack.EMPTY;
        double меньше = Double.MAX_VALUE;
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            double даёт;
            ItemStack s = мешок.getItem(i);
            if (!Поесть.можноСамому(s) || !((даёт = Food.restores(s)) <= место) || !(даёт < меньше)) continue;
            лучшая = s;
            меньше = даёт;
        }
        return лучшая;
    }

    static double запас(BoryaEntity who) {
        double всего = 0.0;
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            ItemStack s = мешок.getItem(i);
            if (!Поесть.можноСамому(s)) continue;
            всего += Food.restores(s) * (double)s.getCount();
        }
        return всего;
    }

    private void начатьЕсть(BoryaEntity who, ItemStack что) {
        ItemStack держал;
        ItemStack неВлезло;
        this.шаг = Шаг.ЕСТ;
        this.еда = что;
        this.просьба = null;
        if (who.найдиЕды() != null) {
            this.елСам = true;
            Remark.сказать(who, Lines.НАЙДИ_СЪЕЛ, null, Set.of("охота"));
        } else if (СЫРОЕ.contains(что.getItem()) && who.getRandom().nextFloat() < 0.3f) {
            Remark.сказать(who, Lines.ЕДА_СЫРОЕ, null);
        }
        this.вРуке = false;
        this.костюм = ItemStack.EMPTY;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
        }
        ItemStack itemStack = неВлезло = (держал = who.getMainHandItem()).isEmpty() ? ItemStack.EMPTY : who.stow(держал);
        if (неВлезло.isEmpty()) {
            this.костюм = что.copyWithCount(1);
            who.setItemInHand(InteractionHand.MAIN_HAND, this.костюм);
            who.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
            this.вРуке = true;
        } else {
            who.setItemInHand(InteractionHand.MAIN_HAND, неВлезло);
        }
        this.пауза = Settings.get().eatPause();
        this.ждал = 0;
        this.жевал = 0;
        this.жевать = Math.max(1, Food.chewTicks(что) - 1);
    }

    private void есть(BoryaEntity who) {
        if (this.еда.isEmpty()) {
            this.снять(who);
            this.поел(who);
            return;
        }
        if (this.ждал < this.пауза) {
            ++this.ждал;
            if (this.ждал == this.пауза && this.вРуке) {
                who.startUsingItem(InteractionHand.MAIN_HAND);
            }
            return;
        }
        if (++this.жевал < this.жевать) {
            return;
        }
        if (this.вРуке && !who.isUsingItem()) {
            this.снять(who);
            this.поел(who);
            return;
        }
        if (this.вРуке) {
            who.stopUsingItem();
        }
        String имя = this.еда.getHoverName().getString();
        double даёт = Food.eat(who.bag(), this.еда);
        Meter сытость = who.meters().get("сытость");
        if (сытость != null) {
            сытость.add(даёт);
        }
        who.отметитьЕду();
        who.усталость().поел(who);
        who.level().playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.PLAYER_BURP, SoundSource.NEUTRAL, 0.4f, 1.0f);
        McFriend.LOGGER.info("Боря: съел {} — сытости прибыло {}, теперь {}", new Object[]{имя, String.format(Locale.ROOT, "%.1f", даёт), String.format(Locale.ROOT, "%.1f", Поесть.сытость(who))});
        this.снять(who);
        this.поел(who);
    }

    private void поел(BoryaEntity who) {
        ServerLevel мир;
        Level Level;
        ItemStack ещё;
        double сыт = Поесть.сытость(who);
        if (this.благодарить) {
            this.благодарить = false;
            Remark.сказать(who, this.своё ? Lines.ЕДА_МОЁ_СПАСИБО : Lines.ЕДА_СПАСИБО, null);
        }
        if (сыт >= 5.0 && who.голод().ушёлСКнопки()) {
            who.голод().ушёлСКнопки(false);
            who.голод().поелСКнопки(who.switched("ходить за мной"));
        }
        ItemStack itemStack = ещё = сыт < 7.0 ? Поесть.выбрать(who, сыт) : ItemStack.EMPTY;
        if (!ещё.isEmpty()) {
            this.начатьЕсть(who, ещё);
            return;
        }
        if (this.охотился && (Level = who.level()) instanceof ServerLevel && this.охотаДальше(who, мир = (ServerLevel)Level, мир.getGameTime())) {
            return;
        }
        this.кончил = true;
    }

    private void снять(BoryaEntity who) {
        this.еда = ItemStack.EMPTY;
        if (!this.вРуке) {
            return;
        }
        this.вРуке = false;
        if (who.getMainHandItem() == this.костюм) {
            who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.MAINHAND, 2.0f);
        } else {
            Container мешок = who.bag();
            for (int i = 0; i < мешок.getContainerSize(); ++i) {
                if (мешок.getItem(i) != this.костюм) continue;
                мешок.setItem(i, ItemStack.EMPTY);
                break;
            }
        }
        this.костюм = ItemStack.EMPTY;
    }

    static BlockPos сундукСЕдой(BoryaEntity who, ServerLevel мир, int даль) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > (double)(даль + 24)) {
            return null;
        }
        int cx = Mth.floor((double)дом.x());
        int cz = Mth.floor((double)дом.z());
        BlockPos лучший = null;
        double ближе = (double)даль * (double)даль;
        for (BlockPos p : net.donila.friend.box.Сундуки.вРядом(мир, cx, cz, 24, дом.низ() - 1, дом.верх() + 1)) {
            Container ящик;
            double d;
            if (net.donila.friend.box.Box.trapped((Level)мир, p) || !BoryaBed.вДоме(дом, p)
                || (d = who.distanceToSqr(Vec3.atCenterOf((Vec3i)p))) > ближе
                || (ящик = net.donila.friend.box.Box.at((Level)мир, p)) == null
                || !net.donila.friend.box.Box.has(ящик, Поесть::можноСамому)) {
                continue;
            }
            лучший = p.immutable();
            ближе = d;
        }
        return лучший;
    }

    private void кСундуку(BoryaEntity who, ServerLevel мир, long сейчас) {
        if (this.сундук == null) {
            this.кончил = true;
            return;
        }
        if (this.шаг == Шаг.К_СУНДУКУ) {
            if (!this.подойти(who, this.сундук, 1.8)) {
                if (this.чужой != null && сейчас - this.шагС > 300L) {
                    McFriend.LOGGER.info("Боря: голоден — до сундука в доме жителя {} не дошёл за 15 с, 5 минут к нему не иду", this.сундук.toShortString());
                    this.чужиеНедостать.put(this.сундук.asLong(), сейчас + 6000L);
                    this.кончил = true;
                } else if (сейчас - this.шагС > 1200L) {
                    McFriend.LOGGER.info("Боря: голоден — до сундука {} не дошёл", this.сундук.toShortString());
                    this.кончил = true;
                }
                return;
            }
            if (this.чужой != null && !this.чужой.твой() && !this.сказалЧужой) {
                this.сказалЧужой = true;
                Remark.сказать(who, Lines.ЕДА_ЖИТЕЛЬ, null);
            }
            who.stop();
            this.trip = -1;
            net.donila.friend.box.Box.open((Level)мир, this.сундук);
            this.открыт = this.сундук;
            this.смотреть(who, Vec3.atCenterOf((Vec3i)this.сундук));
            this.шаг = Шаг.СУНДУК;
            this.паузаДо = сейчас + 10L;
            return;
        }
        this.смотреть(who, Vec3.atCenterOf((Vec3i)this.сундук));
        if (сейчас < this.паузаДо) {
            return;
        }
        if (!this.взял) {
            this.взятьЕду(who, мир);
            who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            this.взял = true;
            this.паузаДо = сейчас + 10L;
            return;
        }
        net.donila.friend.box.Box.close((Level)мир, this.сундук);
        this.открыт = null;
        this.смотреть(who, null);
        this.поел(who);
    }

    private void взятьЕду(BoryaEntity who, ServerLevel мир) {
        Container ящик = net.donila.friend.box.Box.at((Level)мир, this.сундук);
        if (ящик == null) {
            return;
        }
        double есть = Поесть.запас(who);
        ArrayList<Integer> места = new ArrayList<Integer>();
        for (int i2 = 0; i2 < ящик.getContainerSize(); ++i2) {
            if (!Поесть.можноСамому(ящик.getItem(i2))) continue;
            места.add(i2);
        }
        места.sort(Comparator.comparingDouble(i -> Food.restores(ящик.getItem(i.intValue()))));
        int взял = 0;
        Iterator iterator = места.iterator();
        while (iterator.hasNext()) {
            int i3 = (Integer)iterator.next();
            ItemStack стопка = ящик.getItem(i3);
            while (есть < 10.0 && !стопка.isEmpty()) {
                ItemStack один = стопка.split(1);
                if (!who.stow(один).isEmpty()) {
                    стопка.grow(1);
                    есть = 10.0;
                    break;
                }
                есть += Food.restores(один);
                ++взял;
            }
            ящик.setItem(i3, стопка.isEmpty() ? ItemStack.EMPTY : стопка);
            if (!(есть >= 10.0)) continue;
            break;
        }
        ящик.setChanged();
        McFriend.LOGGER.info("Боря: голоден — взял из сундука {} шт. еды, в кармане на {} сытости", взял, String.format(Locale.ROOT, "%.1f", Поесть.запас(who)));
    }

    static boolean годится(Animal a) {
        EntityType т = a.getType();
        return (т == net.minecraft.world.entity.EntityTypes.COW || т == net.minecraft.world.entity.EntityTypes.PIG || т == net.minecraft.world.entity.EntityTypes.CHICKEN || т == net.minecraft.world.entity.EntityTypes.SHEEP) && a.isAlive() && !a.isBaby() && !a.hasCustomName() && !a.isLeashed();
    }

    private Animal найтиЗверя(BoryaEntity who, ServerLevel мир, int даль, long сейчас) {
        this.недостать.values().removeIf(до -> до < сейчас);
        this.загоны.values().removeIf(з -> з.до() < сейчас);
        Animal лучший = null;
        double ближе = (double)даль * (double)даль;
        for (Animal a : мир.getEntitiesOfClass(Animal.class, who.getBoundingBox().inflate((double)даль, 8.0, (double)даль), Поесть::годится)) {
            double d = who.distanceToSqr((Entity)a);
            if (this.вВоде.contains(a.getUUID())) {
                if (a.isInWater()) continue;
                this.вВоде.remove(a.getUUID());
            }
            if (d > ближе || this.недостать.containsKey(a.getUUID()) || this.вЗагоне(мир, a, сейчас)) continue;
            // Не видим зверя сквозь стены: раньше Боря «охотился» на мобов
            // за блоками, будто у него рентген.
            if (!who.hasLineOfSight(a)) continue;
            лучший = a;
            ближе = d;
        }
        return лучший;
    }

    private boolean вЗагоне(ServerLevel мир, Animal a, long сейчас) {
        Загон было = this.загоны.get(a.getUUID());
        if (было != null && было.где().distManhattan((Vec3i)a.blockPosition()) <= 2) {
            return было.да();
        }
        boolean да = Поесть.загон(мир, a.blockPosition());
        this.загоны.put(a.getUUID(), new Загон(да, a.blockPosition(), сейчас + 600L));
        McFriend.LOGGER.info("Боря: голоден — {} {}: {}", new Object[]{a.getName().getString(), a.blockPosition().toShortString(), да ? "в загоне, не трогаю" : "не в загоне"});
        return да;
    }

    static boolean загон(ServerLevel мир, BlockPos старт) {
        ArrayDeque<BlockPos> очередь = new ArrayDeque<BlockPos>();
        HashSet<Long> были = new HashSet<Long>();
        очередь.add(старт);
        были.add(старт.asLong());
        boolean забор = false;
        int клеток = 0;
        while (!очередь.isEmpty()) {
            BlockPos p = (BlockPos)очередь.poll();
            if (Math.abs(p.getX() - старт.getX()) > 16 || Math.abs(p.getZ() - старт.getZ()) > 16 || ++клеток > 400) {
                return false;
            }
            for (Direction сторона : Direction.Plane.HORIZONTAL) {
                BlockPos q = p.relative(сторона);
                if (!были.add(q.asLong())) continue;
                if (!мир.isInWorldBounds(q)) {
                    return true;
                }
                BlockState ноги = мир.getBlockState(q);
                if (Поесть.заборный(ноги) || Поесть.заборный(мир.getBlockState(q.above()))) {
                    забор = true;
                    continue;
                }
                if (!ноги.getCollisionShape((BlockGetter)мир, q).isEmpty()) continue;
                очередь.add(q);
            }
        }
        return забор;
    }

    private static boolean заборный(BlockState s) {
        return s.is(BlockTags.FENCES) || s.is(BlockTags.WALLS) || s.is(BlockTags.FENCE_GATES);
    }

    private void взятьОружие(BoryaEntity who) {
        if (!Снаряжение.лучшийМеч(who).isEmpty()) {
            who.снаряжение().достатьМеч(who, null);
            return;
        }
        ItemStack топор = Axes.лучший(who);
        if (топор.isEmpty() || топор == who.getMainHandItem()) {
            return;
        }
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            if (мешок.getItem(i) != топор) continue;
            мешок.setItem(i, who.getMainHandItem());
            who.setItemInHand(InteractionHand.MAIN_HAND, топор);
            this.убратьТопор = true;
            return;
        }
    }

    private void охота(BoryaEntity who, ServerLevel мир, long сейчас) {
        Animal з = this.зверь;
        if (з == null) {
            this.кончил = true;
            return;
        }
        if (!з.isAlive()) {
            if (з.getLastHurtByMob() == who) {
                McFriend.LOGGER.info("Боря: голоден — добыл {}", з.getName().getString());
                Remark.сказать(who, Lines.ЕДА_ДОБЫЛ, this.охотаЧья);
                this.ближеК = Double.MAX_VALUE;
                this.ближеВ = сейчас;
                this.гдеУбил = з.position();
                this.шаг = Шаг.ПОДБИРАЕТ;
                this.шагС = сейчас;
                Vec3 там = this.гдеУбил;
                who.хочу(ХОЧУ, e -> e.position().distanceToSqr(там) < 64.0 && Поесть.сОхоты(e.getItem()), сейчас + 400L + 40L);
                return;
            }
            this.зверь = null;
            if (!this.охотаДальше(who, мир, сейчас)) {
                this.кончил = true;
            }
            return;
        }
        if (сейчас - this.шагС > 600L) {
            McFriend.LOGGER.info("Боря: голоден — {} не догнать, бросаю", з.getName().getString());
            Remark.сказать(who, Lines.ЕДА_УБЕЖАЛ, null);
            this.просить(Lines.ЕДА_ОХОТА_НЕ_ВЫШЛА, сейчас + 600L);
            this.недостать.put(з.getUUID(), сейчас + 1200L);
            this.кончил = true;
            return;
        }
        who.снаряжение().дерётся(who);
        this.смотреть(who, з);
        if ((double)who.distanceTo((Entity)з) > 2.6 || !who.hasLineOfSight((Entity)з)) {
            this.догнать(who, мир, з, сейчас);
            return;
        }
        this.неДошёл = 0;
        this.уБерегаС = -1L;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
        }
        if (сейчас >= this.готовВ) {
            this.ударить(who, з, сейчас);
        }
    }

    private void догнать(BoryaEntity who, ServerLevel мир, Animal з, long сейчас) {
        boolean стоит;
        BlockPos там = з.blockPosition();
        boolean ушёл = this.куда == null || там.distSqr((Vec3i)this.куда) > 2.25;
        boolean bl = стоит = this.trip < 0 || who.trip() != this.trip;
        if (з.isInWater() && стоит && this.куда != null && !who.isInWater()) {
            this.trip = -1;
            if (this.уБерегаС < 0L) {
                this.уБерегаС = сейчас;
                McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достаю, смотрю пару секунд", з.getName().getString(), з.blockPosition().toShortString());
            }
            if (сейчас - this.уБерегаС < 40L) {
                return;
            }
            this.уБерегаС = -1L;
            McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу", з.getName().getString(), з.blockPosition().toShortString());
            this.вВоде.add(з.getUUID());
            Remark.сказать(who, Lines.ЕДА_ЗВЕРЬ_В_ВОДЕ, null);
            if (!this.охотаДальше(who, мир, сейчас)) {
                this.кончил = true;
            }
            return;
        }
        this.уБерегаС = -1L;
        if (this.trip >= 0 && who.trip() != this.trip) {
            this.trip = -1;
            if (з.isInWater()) {
                McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу", з.getName().getString(), з.blockPosition().toShortString());
                this.вВоде.add(з.getUUID());
                Remark.сказать(who, Lines.ЕДА_ЗВЕРЬ_В_ВОДЕ, null);
                if (!this.охотаДальше(who, мир, сейчас)) {
                    this.кончил = true;
                }
                return;
            }
            if (!ушёл && ++this.неДошёл >= 2) {
                McFriend.LOGGER.info("Боря: голоден — до {} {} не дойти, бросаю", з.getName().getString(), там.toShortString());
                this.неДостать(who, з, сейчас);
                this.недостать.put(з.getUUID(), сейчас + 1200L);
                if (!this.охотаДальше(who, мир, сейчас)) {
                    this.кончил = true;
                }
                return;
            }
            ушёл = true;
        }
        if (ушёл && сейчас - this.послалВ >= 10L) {
            this.послалВ = сейчас;
            this.куда = там;
            who.hurry(true);
            who.вплавь(false);
            who.строить(з.getY() - who.getY() >= 1.0);
            who.догоняет((double)who.distanceTo((Entity)з) > 6.0);
            if (who.WalkTo(там)) {
                this.trip = who.trip();
            }
        }
    }

    private ServerPlayer ктоЗабрал(ServerLevel мир, List<ItemEntity> лежит) {
        ServerPlayer забрал = null;
        HashSet<UUID> есть = new HashSet<UUID>();
        for (ItemEntity e : лежит) {
            есть.add(e.getUUID());
        }
        Iterator<Map.Entry<UUID, ItemEntity>> it = this.добыча.entrySet().iterator();
        block1: while (it.hasNext()) {
            Map.Entry<UUID, ItemEntity> было = it.next();
            if (есть.contains(было.getKey())) continue;
            it.remove();
            ItemEntity e = было.getValue();
            if (забрал != null) continue;
            Item что = e.getItem().getItem();
            for (ServerPlayer ты : мир.players()) {
                Map<Item, Integer> было2 = this.былоУТебя.get(ты.getUUID());
                if (ты.isSpectator() || !(ты.position().distanceTo(e.position()) <= 3.0) || было2 == null || ты.getInventory().countItem(что) <= было2.getOrDefault(что, 0)) continue;
                забрал = ты;
                continue block1;
            }
        }
        for (ItemEntity e : лежит) {
            if (this.добыча.putIfAbsent(e.getUUID(), e) != null) continue;
            Item что = e.getItem().getItem();
            for (ServerPlayer ты : мир.players()) {
                if (!((double)ты.distanceTo((Entity)e) <= 32.0)) continue;
                this.былоУТебя.computeIfAbsent(ты.getUUID(), к -> new HashMap()).putIfAbsent(что, ты.getInventory().countItem(что));
            }
        }
        return забрал;
    }

    private void ударить(BoryaEntity who, Animal з, long сейчас) {
        float сила;
        this.готовВ = сейчас + 12L;
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        ItemStack рука = who.getMainHandItem();
        boolean оружием = Снаряжение.ступеньМеча(рука) > 0 || Axes.ступень(рука) > 0;
        float f = сила = оружием ? Снаряжение.урон(рука, (Entity)з) : 2.0f;
        if (з.hurtOrSimulate(who.damageSources().mobAttack((LivingEntity)who), сила)) {
            who.setLastHurtMob((Entity)з);
            who.playSound(оружием ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK, 1.0f, 1.0f);
            if (оружием) {
                рука.hurtAndBreak(1, (LivingEntity)who, EquipmentSlot.MAINHAND);
            }
        }
    }

    static boolean сОхоты(ItemStack s) {
        return s.has(DataComponents.FOOD) || (s.getItem() == Items.LEATHER) || (s.getItem() == Items.FEATHER) || s.typeHolder().is(ItemTags.WOOL);
    }

    private void подбирать(BoryaEntity who, ServerLevel мир, long сейчас) {
        ItemEntity ближайшее;
        List<ItemEntity> лежит = мир.getEntitiesOfClass(ItemEntity.class, new AABB(BlockPos.containing((Position)this.гдеУбил)).inflate(8.0), e -> e.isAlive() && Поесть.сОхоты(e.getItem()));
        ServerPlayer забрал = this.ктоЗабрал(мир, лежит);
        if (забрал != null) {
            McFriend.LOGGER.info("Боря: голоден — ты подобрал мою добычу, прошу назад");
            who.bubble().оборвать(this.охотаЧья);
            who.неХочу(ХОЧУ);
            this.смотреть(who, null);
            this.ты = забрал;
            this.своё = true;
            this.спросил = false;
            this.напомнил = false;
            this.шаг = Шаг.ПРОСИТ;
            this.шагС = сейчас;
            this.добыча.clear();
            this.былоУТебя.clear();
            return;
        }
        boolean притянул = false;
        for (ItemEntity e2 : лежит) {
            if (!e2.isAlive() || !e2.isInWater() || Pickup.достаёт(who, e2) || !((double)e2.distanceTo((Entity)who) <= 4.0) || !who.hasLineOfSight((Entity)e2) || !who.притянуть(e2)) continue;
            McFriend.LOGGER.info("Боря: голоден — добыча {} на воде в {} бл: притянул к себе", e2.getItem().getHoverName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(e2.distanceTo((Entity)who))));
            притянул = true;
        }
        if (притянул) {
            лежит = лежит.stream().filter(Entity::isAlive).toList();
        }
        if ((ближайшее = (ItemEntity)лежит.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr((Entity)who))).orElse(null)) != null && !Pickup.достаёт(who, ближайшее)) {
            double д = ближайшее.distanceTo((Entity)who);
            if (д < this.ближеК - 0.5) {
                this.ближеК = д;
                this.ближеВ = сейчас;
            } else if (сейчас - this.ближеВ > 100L) {
                McFriend.LOGGER.info("Боря: голоден — к добыче {} не подойти 5 с, бросаю{}", ближайшее.blockPosition().toShortString(), (ближайшее.isInWater() ? " (в воде)" : ""));
                if (ближайшее.isInWater()) {
                    Remark.сказать(who, Lines.ЕДА_МЯСО_В_ВОДЕ, null);
                }
                лежит = List.of();
            }
        }
        if (лежит.isEmpty() || сейчас - this.шагС > 400L) {
            who.неХочу(ХОЧУ);
            this.смотреть(who, null);
            this.охотился = true;
            this.поел(who);
            return;
        }
        ItemEntity ближнее = лежит.get(0);
        for (ItemEntity e3 : лежит) {
            if (!(e3.distanceToSqr((Entity)who) < ближнее.distanceToSqr((Entity)who))) continue;
            ближнее = e3;
        }
        this.смотреть(who, ближнее);
        if (Pickup.достаёт(who, ближнее)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            return;
        }
        if (сейчас - this.послалВ >= 20L && (who.цельХода() == null || this.куда == null || ближнее.blockPosition().distSqr((Vec3i)this.куда) > 2.25)) {
            this.послалВ = сейчас;
            this.куда = ближнее.blockPosition();
            if (who.WalkTo(ближнее.blockPosition())) {
                this.trip = who.trip();
            }
        }
    }

    private boolean охотаДальше(BoryaEntity who, ServerLevel мир, long сейчас) {
        if (Поесть.запас(who) >= 10.0 || !Поесть.можноОхотиться(who, мир, Поесть.сытость(who))) {
            return false;
        }
        Animal ещё = this.найтиЗверя(who, мир, who.switched("ходить за мной") ? 16 : 64, сейчас);
        if (ещё == null) {
            return false;
        }
        this.зверь = ещё;
        this.шаг = Шаг.ОХОТА;
        this.шагС = сейчас;
        this.куда = null;
        this.неДошёл = 0;
        this.уБерегаС = -1L;
        this.trip = -1;
        this.взятьОружие(who);
        return true;
    }

    private void начатьОбход(BoryaEntity who, ServerLevel мир) {
        this.обходТы = Поесть.рядом(who, мир);
        this.обходС = this.обходТы != null ? this.обходТы.position() : who.position();
        Vec3 к = who.position().subtract(this.обходС);
        this.обходУгол = к.horizontalDistanceSqr() < 1.0 ? who.getRandom().nextDouble() * Math.PI * 2.0 : Math.atan2(к.z, к.x);
        this.обходТочка = 0;
        this.trip = -1;
        McFriend.LOGGER.info("Боря: голоден — зверей в {} бл нет, обхожу округу {}", 64, (this.обходТы != null ? "вокруг тебя" : "вокруг себя"));
    }

    private void обходить(BoryaEntity who, ServerLevel мир, long сейчас) {
        double д;
        Vec3 центр;
        double радиус;
        double угол;
        BlockPos куда;
        if (this.зверьПоПути(who, мир, сейчас, false)) {
            return;
        }
            if (this.обходТочка >= 8) {
                who.голод().обошёл(сейчас);
                McFriend.LOGGER.info("Боря: голоден — обошёл округу, зверей нет");
                this.просить(Lines.ЕДА_ОБОШЁЛ, сейчас + 600L);
                this.кончил = true;
                return;
            }
        if (this.trip >= 0) {
            boolean идёт = who.trip() == this.trip;
            // Оба перехода CFR вели к далёко = false.
            boolean далеко = this.обходТы != null && this.обходТы.isAlive() && this.обходТы.level() == мир && who.distanceTo((Entity)this.обходТы) > 64.0 * (this.обходШире ? 2.0 : 1.0);
            boolean стоит = false;
            if (идёт && сейчас - this.точкаПровер >= 60L) {
                д = who.position().distanceTo(Vec3.atBottomCenterOf((Vec3i)this.точкаКуда));
                стоит = д > this.точкаБыло - 2.0;
                this.точкаБыло = д;
                this.точкаПровер = сейчас;
            }
            if (идёт && !далеко && !стоит && сейчас - this.точкаС < 600L) {
                return;
            }
            if (идёт) {
                who.stop();
            }
            if (далеко || стоит) {
                McFriend.LOGGER.info("Боря: голоден — обход: к точке {} {}, дальше", (this.обходТочка + 1), (далеко != false ? "ушёл бы от тебя дальше 64" : "не подойти"));
            }
            this.trip = -1;
            ++this.обходТочка;
            return;
        }
        boolean вокругТебя = this.обходТы != null && this.обходТы.isAlive() && this.обходТы.level() == мир;
        центр = вокругТебя != false ? this.обходТы.position() : this.обходС;
        радиус = (this.обходТы != null ? 48.0 : 64.0) * (this.обходШире != false ? 2.0 : 1.0);
        угол = this.обходУгол + (double)this.обходТочка * 0.7853981633974483;
        куда = null;
        for (double r : new double[]{радиус, радиус - 12.0, радиус - 24.0, радиус + 12.0}) {
            куда = Поесть.наЗемле(мир, Mth.floor((double)(центр.x + Math.cos(угол) * r)), Mth.floor((double)(центр.z + Math.sin(угол) * r)));
            if (куда != null) break;
        }
        if (куда == null) {
            McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {} в воде, в лаве или не загружена, дальше", (this.обходТочка + 1), 8);
            ++this.обходТочка;
            return;
        }
        McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {}, {}", new Object[]{this.обходТочка + 1, 8, куда.toShortString()});
        who.hurry(false);
        who.вплавь(false);
        who.строить(false);
        if (who.WalkTo(куда)) {
            this.trip = who.trip();
            this.точкаС = сейчас;
            this.точкаКуда = куда;
            this.точкаБыло = who.position().distanceTo(Vec3.atBottomCenterOf((Vec3i)куда));
            this.точкаПровер = сейчас;
        } else {
            ++this.обходТочка;
        }
    }

    private void домой(BoryaEntity who, ServerLevel мир, long сейчас) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || сейчас - this.шагС > 6000L || Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) <= 48.0) {
            this.кончил = true;
            return;
        }
        if (this.зверьПоПути(who, мир, сейчас, true)) {
            return;
        }
        this.идтиДалеко(who, BlockPos.containing((double)дом.x(), (double)(дом.низ() + 1), (double)дом.z()), сейчас);
    }

    private void кТебе(BoryaEntity who, ServerLevel мир, long сейчас) {
        ServerPlayer ты = this.кТебе;
        if (ты == null || !ты.isAlive() || ты.level() != мир || ты.isSpectator() || сейчас - this.шагС > 6000L || (double)who.distanceTo((Entity)ты) <= 48.0 || who.шахта().тыНедоступен()) {
            this.кончил = true;
            return;
        }
        if (this.зверьПоПути(who, мир, сейчас, true)) {
            return;
        }
        this.идтиДалеко(who, ты.blockPosition(), сейчас);
    }

    private void идтиДалеко(BoryaEntity who, BlockPos куда, long сейчас) {
        boolean идёт;
        boolean bl = идёт = this.trip >= 0 && who.trip() == this.trip;
        if (идёт && (this.куда == null || this.куда.distSqr((Vec3i)куда) < 64.0) || сейчас - this.послалВ < 40L) {
            return;
        }
        this.послалВ = сейчас;
        this.куда = куда;
        who.hurry(true);
        who.вплавь(true);
        who.строить(false);
        if (who.WalkTo(куда)) {
            this.trip = who.trip();
        }
    }

    private boolean зверьПоПути(BoryaEntity who, ServerLevel мир, long сейчас, boolean спешит) {
        if (!((сейчас - this.шагС) % 20L == 0L && (Поесть.можноОхотиться(who, мир, Поесть.сытость(who)) || спешит && Поесть.сытость(who) < 3.0))) {
            return false;
        }
        Animal з = this.найтиЗверя(who, мир, 64, сейчас);
        if (з == null) {
            return false;
        }
        McFriend.LOGGER.info("Боря: голоден — по пути нашёл {} {}, охочусь", з.getName().getString(), з.blockPosition().toShortString());
        if (who.hasLineOfSight((Entity)з)) {
            Remark.сказать(who, Lines.ЕДА_ЗАМЕТИЛ, null);
        }
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.зверь = з;
        this.шаг = Шаг.ОХОТА;
        this.шагС = сейчас;
        this.куда = null;
        this.неДошёл = 0;
        this.trip = -1;
        this.ухожу(who);
        this.взятьОружие(who);
        return true;
    }

    private static BlockPos наЗемле(ServerLevel мир, int x, int z) {
        BlockPos низ = new BlockPos(x, мир.getMinY(), z);
        if (!мир.hasChunkAt(низ)) {
            return null;
        }
        BlockPos ноги = new BlockPos(x, мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (!мир.getFluidState(ноги).isEmpty() || !мир.getFluidState(ноги.below()).isEmpty() || Terrain.burning((BlockGetter)мир, ноги.below())) {
            return null;
        }
        return ноги;
    }

    private void просить(BoryaEntity who, ServerLevel мир, long сейчас) {
        ServerPlayer ты = this.ты;
        if (ты == null || !ты.isAlive() || ты.level() != мир || ты.isSpectator()) {
            this.кончил = true;
            return;
        }
        if (who.шахта().тыНедоступен()) {
            McFriend.LOGGER.info("Боря: голоден — ты в шахте, вниз просить не иду");
            who.голод().неЖдать();
            if (this.спросил) {
                who.голод().непросил();
            }
            this.кончил = true;
            return;
        }
        long до = this.взятоДо;
        for (BoryaEntity.Подобрал п : who.подобрано()) {
            if (п.когда() <= this.взятоДо) continue;
            до = Math.max(до, п.когда());
            if (п.от() != ты) continue;
            if (this.разом.isEmpty()) {
                this.разомС = сейчас;
            }
            this.разом.add(п);
        }
        this.взятоДо = до;
        if (!this.разом.isEmpty()) {
            BoryaEntity.Подобрал ответ = Поесть.ответ(this.разом);
            if (!Поесть.можноИзРук(ответ.что()) && сейчас - this.разомС < 80L && Поесть.едаВместе(who, мир, ты, this.разом, сейчас)) {
                this.ждать(who, мир, ты, сейчас);
                return;
            }
            if (this.разом.size() > 1) {
                McFriend.LOGGER.info("Боря: голоден — ты кинул разом {} вещей: отвечаю на {}, прочее молча себе", this.разом.size(), ответ.что().getHoverName().getString());
            }
            this.разом.clear();
            if (this.спросил || this.напомнил || Поесть.можноИзРук(ответ.что()) || (ответ.что().getItem() == Items.GOLDEN_APPLE) || (ответ.что().getItem() == Items.ENCHANTED_GOLDEN_APPLE)) {
                this.спросил = false;
                who.голод().неЖдать();
                this.дали(who, ты, ответ.что(), сейчас);
                return;
            }
        }
        if (!this.спросил) {
            Identifier вид;
            double d = who.distanceTo((Entity)ты);
            if (d > 80.0 || сейчас - this.шагС > 1200L) {
                this.кончил = true;
                return;
            }
            if (d <= 10.0) {
                this.рядомПросить = true;
            } else if (d > 16.0) {
                this.рядомПросить = false;
            }
            if (this.неБлиже(who, ты, сейчас) && Teleport.кТебеНетДороги(who, (Player)ты, "голоден, иду просить еду")) {
                this.ближеС = -1L;
                return;
            }
            if (!this.рядомПросить) {
                this.подойти(who, ты.blockPosition(), 3.0);
                return;
            }
            if (!Sights.видитТебя((Entity)who, (Entity)ты)) {
                BlockPos откуда = Sights.откудаВидно(who, (Entity)ты);
                this.подойти(who, откуда != null ? откуда : ты.blockPosition(), откуда != null ? 1.0 : 3.0);
                return;
            }
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            this.смотреть(who, ты);
            if (who.bubble().говорит() && сейчас - this.шагС < 100L) {
                return;
            }
            вид = this.своё ? Lines.ЕДА_МОЁ : (this.напомнил ? Lines.ЕДА_НАПОМНИТЬ : this.просьба(who, сейчас));
            if (!Remark.сказать(who, вид, this)) {
                who.bubble().сказать(Поесть.фраза(who, вид), "спокойно", this);
            }
            this.спросил = true;
            this.спросилВ = сейчас;
            this.ждатьДо = сейчас + (long)(this.напомнил ? 30 : 10) * 20L;
            who.голод().ждать(ты.getUUID());
            who.голод().попросил(сейчас);
            McFriend.LOGGER.info("Боря: голоден — прошу у тебя еду ({}), жду ответа колесом", вид.getPath());
            return;
        }
        if (who.погода().снаружиДождь() && !who.погода().вУкрытии()) {
            McFriend.LOGGER.info("Боря: голоден — пошёл дождь, ждать ответа не стал, прячусь");
            who.голод().неЖдать();
            who.голод().непросил();
            this.кончил = true;
            return;
        }
        boolean нет = who.голод().ответилНет();
        if (нет || сейчас > this.ждатьДо) {
            if (!(нет || this.напомнил || this.своё)) {
                McFriend.LOGGER.info("Боря: голоден — ты промолчал, напоминаю");
                this.напомнил = true;
                this.спросил = false;
                this.шагС = сейчас - 100L;
                return;
            }
            McFriend.LOGGER.info("Боря: голоден — ты {}", (нет ? "ответил «Нет»" : "промолчал"));
            who.голод().неЖдать();
            if (this.своё) {
                Remark.сказать(who, Lines.ЕДА_МОЁ_НЕТ, null);
                who.дуться((Player)ты, сейчас + 1200L);
                who.обиделсяЗаДобычу(сейчас + 1200L);
            } else {
                Remark.сказать(who, Lines.ЕДА_НУ_ЛАДНО, null);
            }
            this.кончил = true;
            return;
        }
        this.ждать(who, мир, ты, сейчас);
    }

    static String фраза(BoryaEntity who, Identifier вид) {
        Lines.Фраза ф = Lines.про(вид, (Entity)who, who.met(), who.getRandom());
        if (!ф.пусто()) {
            return ф.текст();
        }
        return Lines.ЕДА_НАПОМНИТЬ.equals(вид) ? "дай пожалуйста еды чувак" : "есть что поесть?";
    }

    private void ждать(BoryaEntity who, ServerLevel мир, ServerPlayer ты, long сейчас) {
        ItemEntity вещь = Поесть.брошено(who, мир, ты);
        if (вещь == null) {
            this.смотреть(who, ты);
            if (who.switched("ходить за мной")) {
                if (this.подойти(who, ты.blockPosition(), 3.0) && this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }
                return;
            }
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            return;
        }
        ++this.ждатьДо;
        this.смотреть(who, вещь);
        if (Pickup.достаёт(who, вещь)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            return;
        }
        if (сейчас - this.послалВ >= 20L && (who.цельХода() == null || this.куда == null || вещь.blockPosition().distSqr((Vec3i)this.куда) > 2.25)) {
            this.послалВ = сейчас;
            this.куда = вещь.blockPosition();
            if (who.WalkTo(вещь.blockPosition())) {
                this.trip = who.trip();
            }
        }
    }

    private static ItemEntity брошено(BoryaEntity who, ServerLevel мир, ServerPlayer ты) {
        ItemEntity ближнее = null;
        for (ItemEntity e2 : мир.getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate(8.0), e -> e.isAlive() && e.getOwner() == ты && Pickup.лежит(e) && !who.цветокМусор((ItemEntity)e))) {
            if (ближнее != null && !(e2.distanceToSqr((Entity)who) < ближнее.distanceToSqr((Entity)who))) continue;
            ближнее = e2;
        }
        return ближнее;
    }

    private static BoryaEntity.Подобрал ответ(List<BoryaEntity.Подобрал> разом) {
        for (BoryaEntity.Подобрал п : разом) {
            if (!Поесть.можноИзРук(п.что())) continue;
            return п;
        }
        for (BoryaEntity.Подобрал п : разом) {
            if (!(п.что().getItem() == Items.GOLDEN_APPLE) && !(п.что().getItem() == Items.ENCHANTED_GOLDEN_APPLE)) continue;
            return п;
        }
        return разом.get(0);
    }

    private static boolean едаВместе(BoryaEntity who, ServerLevel мир, ServerPlayer ты, List<BoryaEntity.Подобрал> разом, long сейчас) {
        long с = Long.MAX_VALUE;
        long по = Long.MIN_VALUE;
        for (BoryaEntity.Подобрал п : разом) {
            с = Math.min(с, п.брошено());
            по = Math.max(по, п.брошено());
        }
        for (ItemEntity e2 : мир.getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate(8.0), e -> e.isAlive() && e.getOwner() == ты && Поесть.можноИзРук(e.getItem()))) {
            long брошен = сейчас - (long)e2.getAge();
            if (брошен < с - 30L || брошен > по + 30L) continue;
            return true;
        }
        return false;
    }

    private void дали(BoryaEntity who, ServerPlayer ты, ItemStack дали, long сейчас) {
        McFriend.LOGGER.info("Боря: голоден — ты дал {}", дали.getHoverName().getString());
        if (Поесть.можноИзРук(дали)) {
            ItemStack вМешке = Поесть.вМешке(who, дали);
            if (!вМешке.isEmpty()) {
                this.благодарить = true;
                this.начатьЕсть(who, вМешке);
                return;
            }
            Remark.сказать(who, this.своё ? Lines.ЕДА_МОЁ_СПАСИБО : Lines.ЕДА_СПАСИБО, null);
            this.кончил = true;
            return;
        }
        if ((дали.getItem() == Items.GOLDEN_APPLE) || (дали.getItem() == Items.ENCHANTED_GOLDEN_APPLE)) {
            if (!Remark.сказать(who, Lines.ЕДА_ЗОЛОТО_ВМЕСТО, this)) {
                who.bubble().сказать(Поесть.фраза(who, Lines.ЕДА_НАПОМНИТЬ), "спокойно", this);
            }
            this.напомнил = true;
            this.спросил = true;
            this.спросилВ = сейчас;
            this.ждатьДо = сейчас + 600L;
            who.голод().ждать(ты.getUUID());
            McFriend.LOGGER.info("Боря: голоден — ты дал яблоко вместо еды: сберегу, жду обычную еду");
            return;
        }
        this.показать(who, Toss.take(who.bag(), дали, дали.getCount()), ты, сейчас);
        Remark.сказать(who, Lines.ЕДА_НЕ_ЕДА, null);
        if (!this.напомнил) {
            this.напомнил = true;
            this.шагС = сейчас;
            return;
        }
        this.кончил = true;
    }

    private static ItemStack вМешке(BoryaEntity who, ItemStack как) {
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            ItemStack s = мешок.getItem(i);
            if (s.isEmpty() || !ItemStack.isSameItemSameComponents((ItemStack)s, (ItemStack)как)) continue;
            return s;
        }
        return ItemStack.EMPTY;
    }

    private boolean подойти(BoryaEntity who, BlockPos куда, double близко) {
        boolean ушла;
        double dz;
        double dx = who.getX() - ((double)куда.getX() + 0.5);
        if (Math.hypot(dx, dz = who.getZ() - ((double)куда.getZ() + 0.5)) <= близко && Math.abs(who.getY() - (double)куда.getY()) < 2.5) {
            return true;
        }
        boolean идёт = this.trip >= 0 && who.trip() == this.trip;
        boolean bl = ушла = this.послан == null || this.послан.distSqr((Vec3i)куда) > 9.0;
        if (!идёт || ушла) {
            who.вплавь(true);
            who.строить(false);
            who.hurry(true);
            if (who.WalkTo(куда)) {
                this.trip = who.trip();
                this.послан = куда.immutable();
            }
        }
        return false;
    }

    private void попутно(BoryaEntity who, ServerLevel мир, double сыт) {
        ServerPlayer ты;
        ItemStack s;
        if (who.tickCount % 20 != 0) {
            return;
        }
        long сейчас = мир.getGameTime();
        if (who.getHealth() < who.getMaxHealth() * 0.35f && сейчас >= this.золотоВ) {
            for (int i = 0; i < who.bag().getContainerSize(); ++i) {
                s = who.bag().getItem(i);
                if (!(s.getItem() == Items.GOLDEN_APPLE) && !(s.getItem() == Items.ENCHANTED_GOLDEN_APPLE)) continue;
                Поесть.съесть((Level)мир, who, s.copyWithCount(1));
                s.shrink(1);
                this.золотоВ = сейчас + 600L;
                Remark.сказать(who, Lines.ЕДА_ЗОЛОТО_СЪЕЛ, null);
                McFriend.LOGGER.info("Боря: съел золотое яблоко от беды, здоровье {}", Float.valueOf(who.getHealth()));
                return;
            }
        }
        if (who.switched("ходить за мной") && сыт >= 5.0 && сыт < 7.0 && сейчас >= this.бурчитВ) {
            if (this.бурчитВ != 0L) {
                Remark.сказать(who, Lines.ЕДА_БУРЧИТ, null);
            }
            this.бурчитВ = сейчас + (long)(this.бурчитВ == 0L ? 600 + who.getRandom().nextInt(600) : 2400 + who.getRandom().nextInt(1200));
        }
        Entity кто = мир.getNearestPlayer((Entity)who, 8.0);
        if (!(кто instanceof ServerPlayer) || (ты = (ServerPlayer)кто).isSpectator() || !who.hasLineOfSight((Entity)ты)) {
            return;
        }
        if (ты.getFoodData().getFoodLevel() <= 6 && сейчас >= this.отдалСвоюВ && !who.злится() && who.мой((Player)ты)) {
            if (who.плохоОтносится()) {
                this.отдалСвоюВ = сейчас + 1200L;
                Remark.сказать(who, Lines.ОТНОШЕНИЯ_ПЛОХО, null);
                McFriend.LOGGER.info("Боря: не дал еду — отношение {} из 10", who.отношение());
                return;
            }
            for (int i = 0; i < who.bag().getContainerSize(); ++i) {
                ItemStack s2 = who.bag().getItem(i);
                if (!Поесть.можноДать(s2)) continue;
                this.отдалСвоюВ = сейчас + 6000L;
                Remark.сказать(who, Lines.ЕДА_ОТДАЁТ_СВОЮ, null);
                this.отложить(1, ты, сейчас);
                who.доверить(0.5f);
                McFriend.LOGGER.info("Боря: у тебя полоска еды почти пустая — отдал своё");
                return;
            }
        }
        if (Поесть.тыЕшь((Player)ты) && Поесть.просилБыКусочек(who, сыт) && who.голод().можноКусочек(сейчас) && Remark.сказать(who, Lines.ЕДА_ТЫ_ЕШЬ, null)) {
            who.голод().кусочек(ты.getUUID(), сейчас);
        }
    }

    static boolean тыЕшь(Player ты) {
        return ты.isUsingItem() && ты.getUseItem().has(DataComponents.FOOD);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean просилБыКусочек(BoryaEntity who, double сыт) {
        if (!(сыт < 7.0)) return false;
        if (!(Поесть.запас(who) <= 0.0)) return false;
        Task task = who.tasks().current();
        if (!(task instanceof Поесть)) return true;
        Поесть п = (Поесть)task;
        if (п.шаг == Шаг.ЕСТ) return false;
        return true;
    }

    private void отложить(int сколько, ServerPlayer кому, long сейчас) {
        this.отложено = сколько;
        this.отложеноКому = кому;
        this.отложеноС = сейчас;
    }

    private void отложенное(BoryaEntity who) {
        boolean слово;
        if (this.отложено == 0 || this.отложеноКому == null) {
            return;
        }
        long сейчас = who.level().getGameTime();
        String текст = who.bubble().текст();
        boolean bl = слово = текст != null && СЛОВО_ОТДАТЬ.matcher(текст.toLowerCase(Locale.ROOT)).find();
        if (сейчас - this.отложеноС < 5L || !слово && who.bubble().говорит() && сейчас - this.отложеноС < 100L) {
            return;
        }
        for (int i = 0; i < who.bag().getContainerSize() && this.отложено != 0; ++i) {
            ItemStack s = who.bag().getItem(i);
            if (!Поесть.можноОтдать(s)) continue;
            int сколько = this.отложено < 0 ? s.getCount() : Math.min(this.отложено, s.getCount());
            Toss.подНоги((LivingEntity)who, s.split(сколько), this.отложеноКому.position());
            if (this.отложено <= 0) continue;
            this.отложено -= сколько;
        }
        this.отложено = 0;
        this.отложеноКому = null;
    }

    private boolean заказ(BoryaEntity who, ServerLevel мир) {
        План п;
        long сейчас = мир.getGameTime();
        ServerPlayer ты = мир.getServer().getPlayerList().getPlayer(who.найдиЕды());
        if (this.приВстрече && this.приВстречеДля != who.найдиЕдыС()) {
            this.приВстрече = false;
        }
        if (ты == null || сейчас - who.найдиЕдыС() > 12000L && !this.приВстрече) {
            McFriend.LOGGER.info("Боря: «Найди еды» — тебя нет или ищу дольше 10 минут, бросаю");
            who.найдиЕды(null, 0L, false);
            this.приВстрече = false;
            return false;
        }
        if (this.приВстрече) {
            if (ты.level() != мир || (double)who.distanceTo((Entity)ты) > 60.0) {
                return false;
            }
            this.приВстрече = false;
            this.ты = ты;
            this.план = План.ОТДАТЬ;
            McFriend.LOGGER.info("Боря: «Найди еды» — ты ближе {} блоков, несу и отдаю", 60);
            return true;
        }
        if (who.найдиЕдыПозвал()) {
            this.ты = ты;
            this.план = План.ОТДАТЬ;
            return true;
        }
        if (who.погода().снаружиДождь()) {
            return false;
        }
        if (сейчас < this.планДо) {
            return this.план != План.НИЧЕГО;
        }
        this.планДо = сейчас + 20L;
        if (this.заказС != who.найдиЕдыС()) {
            this.заказС = who.найдиЕдыС();
            this.заказГдеТы = ты.position();
            this.заказЦель = 4 + who.getRandom().nextInt(4);
            this.заказКругов = 0;
            this.елСам = false;
        }
        this.ты = ты;
        if (Поесть.еды(who) >= this.заказЦель) {
            this.план = План.ОТДАТЬ;
            return true;
        }
        if (who.шахта().глубоко(who)) {
            this.план = План.ОТДАТЬ;
            return true;
        }
        this.зверь = this.найтиЗверя(who, мир, 64, сейчас);
        п = this.зверь != null ? План.ОХОТА : (this.заказКругов < 2 ? План.ОБХОД : План.ОТДАТЬ);
        if (this.сперваНаверх(who, мир, п)) {
            this.план = План.НАВЕРХ;
            return true;
        }
        if (п == План.ОБХОД) {
            this.обходШире = this.заказКругов == 1;
            ++this.заказКругов;
        }
        this.план = п;
        return true;
    }

    private void наверх(BoryaEntity who, ServerLevel мир, long сейчас) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            return;
        }
        if (WalkerEntity.выбрался((Level)мир, who.blockPosition())) {
            McFriend.LOGGER.info("Боря: голоден — выбрался наверх в {}, ищу еду отсюда", who.blockPosition().toShortString());
            this.кончил = true;
            return;
        }
        if (this.trip < 0) {
            who.hurry(false);
            who.вплавь(true);
            who.строить(true);
            if (who.выбратьсяНаверх()) {
                this.trip = who.trip();
                McFriend.LOGGER.info("Боря: голоден — под землёй ({}), за едой сперва наверх", who.blockPosition().toShortString());
                return;
            }
        }
        this.наверхНеДо = сейчас + 1200L;
        this.кончил = true;
        McFriend.LOGGER.info("Боря: голоден — наверх не выбрался ({}), решаю, как было", who.blockPosition().toShortString());
    }

    private static int еды(BoryaEntity who) {
        int всего = 0;
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack s = who.bag().getItem(i);
            if (!Поесть.можноОтдать(s)) continue;
            всего += s.getCount();
        }
        return всего;
    }

    private void отдать(BoryaEntity who, ServerLevel мир, long сейчас) {
        ServerPlayer ты = this.ты;
        if (ты == null || !ты.isAlive() || ты.level() != мир) {
            who.найдиЕды(null, 0L, false);
            this.кончил = true;
            return;
        }
        if (this.отдатьС == 0L) {
            this.отдатьС = сейчас;
            boolean bl = this.далеко = this.заказГдеТы != null && ты.position().distanceTo(this.заказГдеТы) > 24.0;
        }
        if (this.кинутьВ == 0L && ((double)who.distanceTo((Entity)ты) > 3.5 || !who.hasLineOfSight((Entity)ты))) {
            if ((double)who.distanceTo((Entity)ты) > 60.0) {
                this.приВстрече = true;
                this.приВстречеДля = who.найдиЕдыС();
                this.кончил = true;
                McFriend.LOGGER.info("Боря: «Найди еды» — ты дальше {} блоков, ношу с собой, отдам при встрече", 60);
                return;
            }
            if (this.неБлиже(who, ты, сейчас) && Teleport.кТебеНетДороги(who, (Player)ты, "«Найди еды», несу тебе")) {
                this.ближеС = -1L;
                return;
            }
            if (сейчас - this.отдатьС > 6000L) {
                McFriend.LOGGER.info("Боря: «Найди еды» — до тебя не дойти, бросаю");
                who.найдиЕды(null, 0L, false);
                this.кончил = true;
                return;
            }
            if (сейчас % 10L == 0L || this.взгляд instanceof Animal) {
                this.смотреть(who, Sights.видитТебя((Entity)who, (Entity)ты) ? ты : null);
            }
            this.идтиДалеко(who, ты.blockPosition(), сейчас);
            return;
        }
        this.смотреть(who, ты);
        if (this.кинутьВ == 0L) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            int есть = Поесть.еды(who);
            Identifier вид = who.найдиЕдыПозвал() ? (есть == 0 ? Lines.НАЙДИ_ЗА_МНОЙ_ПУСТО : Lines.НАЙДИ_ЗА_МНОЙ_ДЕРЖИ) : (есть == 0 ? Lines.НАЙДИ_НИЧЕГО : (this.далеко ? Lines.НАЙДИ_НАШЁЛ_ТЕБЯ : (ты.getInventory().getFreeSlot() < 0 ? Lines.НАЙДИ_ПОЛНЫЙ : Lines.НАЙДИ_ДЕРЖИ)));
            HashSet<String> метки = new HashSet<String>();
            метки.add("охота");
            for (int i = 0; i < who.bag().getContainerSize(); ++i) {
                if (!СЫРОЕ.contains(who.bag().getItem(i).getItem())) continue;
                метки.add("сырое");
            }
            if (this.елСам) {
                метки.add("ел сам");
            }
            Remark.сказать(who, вид, null, метки);
            McFriend.LOGGER.info("Боря: «Найди еды» — принёс тебе {} ({})", есть, вид.getPath());
            if (есть > 0) {
                this.отложить(-1, ты, сейчас);
            }
            this.кинутьВ = сейчас;
        }
        if (who.найдиЕдыЗаМной()) {
            who.flip("ходить за мной", true);
        }
        who.найдиЕды(null, 0L, false);
        this.кончил = true;
    }

    private void просить(Identifier вид, long до) {
        this.просьба = вид;
        this.просьбаДо = до;
    }

    private Identifier просьба(BoryaEntity who, long сейчас) {
        Identifier своя = this.просьба != null && сейчас <= this.просьбаДо ? this.просьба : null;
        this.просьба = null;
        if (Lines.ЕДА_ПРИШЁЛ.equals(своя)) {
            who.голод().дождался(who);
            return своя;
        }
        if (who.голод().ждалТебя() || who.голод().ждалБы(who, сейчас)) {
            who.голод().дождался(who);
            return Lines.ЕДА_ЖДАЛ;
        }
        return своя != null ? своя : Lines.ЕДА_ПРОСИТ;
    }

    private void неДостать(BoryaEntity who, Animal з, long сейчас) {
        String где;
        Identifier вид = з instanceof Cow ? Lines.ЕДА_НЕ_ДОСТАТЬ_КОРОВУ : (з instanceof Pig ? Lines.ЕДА_НЕ_ДОСТАТЬ_СВИНЬЮ : (з instanceof Sheep ? Lines.ЕДА_НЕ_ДОСТАТЬ_ОВЦУ : (з instanceof Chicken ? Lines.ЕДА_НЕ_ДОСТАТЬ_КУРИЦУ : null)));
        double выше = з.getY() - who.getY();
        где = выше > 1.5 ? "выше" : (выше < -1.5 ? "ниже" : "за преградой");
        if (вид != null) {
            Remark.сказать(who, вид, null, Set.of(где));
        }
        this.просить(Lines.ЕДА_ОХОТА_НЕ_ВЫШЛА, сейчас + 600L);
    }

    private void показать(BoryaEntity who, ItemStack что, ServerPlayer ты, long сейчас) {
        this.отдатьНазад(who);
        if (что.isEmpty()) {
            return;
        }
        if (!who.getOffhandItem().isEmpty()) {
            Toss.toss((LivingEntity)who, что, ты.getEyePosition());
            return;
        }
        this.назад = что;
        this.кому = ты;
        this.назадС = сейчас;
        who.setItemInHand(InteractionHand.OFF_HAND, что);
        who.показывать(true);
    }

    private void показ(BoryaEntity who, long сейчас) {
        if (this.назад.isEmpty()) {
            return;
        }
        Vec3 рука = who.position().add(0.0, 1.0, 0.0).add(Vec3.directionFromRotation((float)0.0f, (float)who.yBodyRot).scale(0.6));
        Gaze.глазами(who, рука);
        if (сейчас - this.назадС > 20L && !who.bubble().говорит() || сейчас - this.назадС > 80L) {
            this.отдатьНазад(who);
        }
    }

    private void отдатьНазад(BoryaEntity who) {
        if (this.назад.isEmpty()) {
            return;
        }
        ItemStack что = who.getOffhandItem();
        who.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        who.показывать(false);
        Gaze.отпустить(who, null);
        if (!что.isEmpty()) {
            Toss.toss((LivingEntity)who, что, this.кому != null ? this.кому.getEyePosition() : who.getEyePosition());
        }
        this.назад = ItemStack.EMPTY;
        this.кому = null;
    }

    private void смотреть(BoryaEntity who, Object на) {
        if (this.взгляд != null && this.взгляд != на) {
            Gaze.отпустить(who, this.взгляд);
        }
        this.взгляд = на;
        if (на instanceof Entity) {
            Entity кто = (Entity)на;
            Gaze.глазами(who, кто);
        } else if (на instanceof Vec3) {
            Vec3 точка = (Vec3)на;
            Gaze.глазами(who, точка);
        }
    }

    private static enum План {
        НИЧЕГО,
        СУНДУК,
        ОХОТА,
        ПРОСИТЬ,
        ОБХОД,
        ДОМОЙ,
        К_ТЕБЕ,
        ОТДАТЬ,
        ДЕРЕВНЯ,
        НАВЕРХ;

    }

    private static enum Шаг {
        ЕСТ,
        К_СУНДУКУ,
        СУНДУК,
        ОХОТА,
        ПОДБИРАЕТ,
        ПРОСИТ,
        ОБХОДИТ,
        ДОМОЙ,
        К_ТЕБЕ,
        ОТДАЁТ,
        НАВЕРХ;

    }

    private record Загон(boolean да, BlockPos где, long до) {
    }
}

