/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Follow;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.ЗапасБлоков;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.ПодбираетРуду;
import net.donila.friend.task.Разглядывает;
import net.donila.friend.task.Теснота;
import net.donila.friend.task.Уверенность;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;

public final class ПодЗемлёй {
    public static volatile boolean намёкСейчас;
    static final double ДАЛЬ = 16.0;
    static final double ТЫ_ДАЛЬШЕ = 16.0;
    static final long ВИД_РАЗ_В = 2400L;
    static final long УГОЛЬ_РАЗ_В = 3600L;
    static final long МНОГО_РАЗ_В = 2400L;
    static final double ЖИЛА = 3.0;
    static final int ПОЛНО = 3;
    static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
    static final int ТЕМНО = 3;
    private final Map<Руда, Long> назвалВ = new EnumMap<Руда, Long>(Руда.class);
    private final Set<Руда> называл = EnumSet.noneOf(Руда.class);
    private final Set<BlockPos> названные = new HashSet<BlockPos>();
    private final Set<BlockPos> тыЛомал = new HashSet<BlockPos>();
    static final int ЖИЛА_ДАЛЬ = 8;
    static final int ЖИЛА_БЛОКОВ = 64;
    static final long ЛАВА_РАЗ_В = 1200L;
    private long лаваВ = -1200L;
    private long многоВ = -2400L;
    private Показ ждёт;
    public static volatile boolean последняяЛаваПод;
    static final double ОБРОНИЛ = 10.0;
    static final long ПОМНИТ_ВЫКОПАЛ = 6000L;
    static final long НАВЕРХУ = 40L;
    private final List<Выкопал> выкопал = new ArrayList<Выкопал>();
    private ItemEntity обронил;
    private final Set<UUID> недостал = new HashSet<UUID>();
    private final Map<Item, Integer> твоя = new LinkedHashMap<Item, Integer>();
    private long тыНаверхуС = -1L;
    static final double ОТДАТЬ_ИЩЕТ = 64.0;
    private final Map<UUID, Long> слушал = new HashMap<UUID, Long>();
    static final long СЛУШАТЬ_РАЗ_В = 400L;
    private long слушалВ = -400L;
    static final double ЗА_СТЕНОЙ = 8.0;
    static final int МНОГО_ЗЛЫХ = 3;
    private Mob слышен;
    static final double НАЗВАТЬ = 0.6666666666666666;
    static final long ТЕМНОТА_РАЗ_В = 1800L;
    static final double ТЕМНОТА_БЛИЖЕ = 16.0;
    static final long ТЕМНОТА_ПОМНИТ = 6000L;
    private final Map<String, Long> темнотаВид = new HashMap<String, Long>();
    private final Map<UUID, Long> темнотаПро = new HashMap<UUID, Long>();
    private Vec3 тыГде;
    private Vec3 тыШёл = Vec3.ZERO;
    static final double ИДЁШЬ = 0.4;
    static final double ЗВЕРЬ_ДАЛЬ = 12.0;
    static final long СПОКОЙНО = 100L;
    private Встреча встреча;
    private final Map<Identifier, String> вспомнить = new LinkedHashMap<Identifier, String>();
    private long злойЖдёмВ = -4611686018427387904L;
    static final long ПРИМЕТА_РАЗ_В = 2400L;
    static final long ГРАВИЙ_РАЗ_В = 1200L;
    static final int КАПЛИ_ДАЛЬ = 8;
    static final int ЛАВА_СЛЫШНО = 8;
    private final Map<String, Long> приметаВ = new HashMap<String, Long>();
    private final Set<BlockPos> капалоГде = new HashSet<BlockPos>();
    static final double НАВЕРХУ_С = 3.0;
    static final double ВНИЗУ_ДО = -2.0;
    static final double ПОД_НОГАМИ = 4.0;

    public static Руда руда(BlockState state) {
        if (state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.COAL)) {
            return Руда.УГОЛЬ;
        }
        if (state.getBlock().builtInRegistryHolder().is(BlockTags.IRON_ORES)) {
            return Руда.ЖЕЛЕЗО;
        }
        if (state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.REDSTONE)) {
            return Руда.КРАСНАЯ;
        }
        if (state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.LAPIS)) {
            return Руда.ЛАЗУРИТ;
        }
        if (state.getBlock().builtInRegistryHolder().is(BlockTags.GOLD_ORES)) {
            return Руда.ЗОЛОТО;
        }
        if (state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.EMERALD)) {
            return Руда.ИЗУМРУД;
        }
        if (state.getBlock().builtInRegistryHolder().is(net.donila.friend.data.OreTags.DIAMOND)) {
            return Руда.АЛМАЗ;
        }
        return null;
    }

    public Показ ждёт() {
        return this.ждёт;
    }

    public Показ взять() {
        Показ п = this.ждёт;
        this.ждёт = null;
        return п;
    }

    public boolean показГоден(BoryaEntity who, double отМеста) {
        Показ п = this.ждёт;
        if (п == null) {
            return false;
        }
        boolean много = п.нужно().contains("много");
        if (!много && ПодЗемлёй.руда(who.level().getBlockState(п.где())) == null) {
            McFriend.LOGGER.info("Боря: под землёй — руды {} уже нет, молчу про неё", п.где().toShortString());
            this.ждёт = null;
            return false;
        }
        if (п.откуда() != null && who.position().distanceTo(п.откуда()) > отМеста) {
            McFriend.LOGGER.info("Боря: под землёй — ушёл от места, где заметил руду {}, дальше {} бл, молчу про неё", п.где().toShortString(), ((int)отМеста));
            this.ждёт = null;
            return false;
        }
        return true;
    }

    public Показ взятьСейчас(BoryaEntity who) {
        Показ п = this.взять();
        if (п == null || п.нужно().contains("много")) {
            return п;
        }
        Level мир = who.level();
        BlockPos блок = ПодЗемлёй.ближнийВЖиле(мир, who, п.где());
        HashMap<String, String> слова = new HashMap<String, String>(п.слова());
        if (слова.containsKey("где")) {
            слова.put("где", ПодЗемлёй.где(who, блок));
        }
        return new Показ(блок, Vec3.atCenterOf((Vec3i)блок), п.вид(), п.нужно(), Map.copyOf(слова), п.когда(), п.взгляд(), п.голос(), п.откуда());
    }

    static BlockPos ближнийВЖиле(Level мир, BoryaEntity who, BlockPos где) {
        Руда какая = ПодЗемлёй.руда(мир.getBlockState(где));
        if (какая == null) {
            return где;
        }
        Vec3 глаза = who.getEyePosition();
        BlockPos лучшая = где;
        double ближе = Vec3.atCenterOf((Vec3i)где).distanceToSqr(глаза);
        int r = (int)Math.ceil(3.0);
        BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r; ++dx) {
            for (int dy = -r; dy <= r; ++dy) {
                for (int dz = -r; dz <= r; ++dz) {
                    double д;
                    к.set(где.getX() + dx, где.getY() + dy, где.getZ() + dz);
                    if (к.distSqr((Vec3i)где) > 9.0 || ПодЗемлёй.руда(мир.getBlockState((BlockPos)к)) != какая || !((д = Vec3.atCenterOf((Vec3i)к).distanceToSqr(глаза)) < ближе) || !ПодЗемлёй.видит(мир, who, (BlockPos)к)) continue;
                    ближе = д;
                    лучшая = к.immutable();
                }
            }
        }
        return лучшая;
    }

    public static void подключить() {
        AttackBlockCallback.EVENT.register((ты, мир, рука, где, сторона) -> {
            if (мир instanceof ServerLevel) {
                ServerLevel сервер = (ServerLevel)мир;
                if (!ты.isSpectator()) {
                    Руда какая;
                    if (мир.getBlockState(где.above()).is(Blocks.GRAVEL)) {
                        for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, ты.getBoundingBox().inflate(16.0), entity -> !entity.isSpectator())) {
                            боря.подЗемлёй().гравийНад(боря, где.above());
                        }
                    }
                    if ((какая = ПодЗемлёй.руда(мир.getBlockState(где))) != null) {
                        Set<BlockPos> жила = ПодЗемлёй.жила(мир, где, какая);
                        for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, new AABB(где).inflate(18.0), entity -> !entity.isSpectator())) {
                            боря.подЗемлёй().тыЛомаешь(боря, где, жила);
                        }
                    }
                }
            }
            return InteractionResult.PASS;
        });
        PlayerBlockBreakEvents.AFTER.register((мир, ты, где, что, блок) -> {
            ServerLevel сервер;
            block4: {
                block3: {
                    if (!(мир instanceof ServerLevel)) break block3;
                    сервер = (ServerLevel)мир;
                    if (!ты.isSpectator()) break block4;
                }
                return;
            }
            for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, ты.getBoundingBox().inflate(16.0), entity -> !entity.isSpectator())) {
                боря.подЗемлёй().тыСломал(боря, ты, где);
                боря.подЗемлёй().тыВыкопал(сервер, где, что);
            }
        });
    }

    void тыЛомаешь(BoryaEntity who, BlockPos где, Set<BlockPos> жила) {
        this.тыЛомал.addAll(жила);
        Показ п = this.ждёт;
        if (п != null && !п.нужно().contains("много") && жила.stream().anyMatch(б -> б.distSqr((Vec3i)п.где()) <= 9.0)) {
            this.ждёт = null;
            McFriend.LOGGER.info("Боря: под землёй — ты начал ломать руду {}, молчу про неё", где.toShortString());
        }
    }

    boolean лаваПоказ(ServerLevel мир, BoryaEntity who, BlockPos где, Кирка.Решение какая) {
        long сейчас = мир.getGameTime();
        Руда рл = ПодЗемлёй.руда(мир.getBlockState(где));
        if (рл == null || this.ждёт != null || сейчас - this.лаваВ < 1200L || this.названные.stream().anyMatch(н -> н.distSqr((Vec3i)где) <= 9.0) || ПодЗемлёй.ты(who) == null) {
            return false;
        }
        this.ждёт = new Показ(где.immutable(), Vec3.atCenterOf((Vec3i)где), какая == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА, ПодЗемлёй.лаваМетки(мир, какая, где), Map.of("где", ПодЗемлёй.где(who, где), "руда", рл.название), сейчас, null, null, who.position());
        this.назвал(сейчас, рл, где);
        this.лаваВ = сейчас;
        McFriend.LOGGER.info("Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю, говорю сразу", new Object[]{рл.метка, где.toShortString(), какая == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"});
        return true;
    }

    static Set<String> лаваМетки(ServerLevel мир, Кирка.Решение какая, BlockPos где) {
        boolean под;
        последняяЛаваПод = под = какая == Кирка.Решение.ЛАВА_У && Кирка.жилаНадЛавой(мир, где);
        McFriend.LOGGER.info("Боря: под землёй — лава у жилы {}: {}", где.toShortString(), (под ? "под ней" : "сбоку"));
        return под ? Set.of("под") : Set.of();
    }

    boolean тыЛомалЖилу(BlockPos где) {
        return this.тыЛомал.stream().anyMatch(н -> н.distSqr((Vec3i)где) <= 9.0);
    }

    static Set<BlockPos> жила(Level мир, BlockPos где, Руда какая) {
        HashSet<BlockPos> жила = new HashSet<BlockPos>();
        ArrayDeque<BlockPos> очередь = new ArrayDeque<BlockPos>();
        жила.add(где.immutable());
        очередь.add(где.immutable());
        int r = (int)Math.ceil(3.0);
        while (!очередь.isEmpty() && жила.size() < 64) {
            BlockPos б = (BlockPos)очередь.poll();
            for (int dx = -r; dx <= r; ++dx) {
                for (int dy = -r; dy <= r; ++dy) {
                    for (int dz = -r; dz <= r; ++dz) {
                        BlockPos к = б.offset(dx, dy, dz);
                        if (к.distSqr((Vec3i)б) > 9.0 || к.distSqr((Vec3i)где) > 64.0 || жила.contains(к) || ПодЗемлёй.руда(мир.getBlockState(к)) != какая) continue;
                        жила.add(к);
                        очередь.add(к);
                    }
                }
            }
        }
        return жила;
    }

    void тыСломал(BoryaEntity who, Player ты, BlockPos где) {
        if (!ПодЗемлёй.свободен(who) || !Теснота.подЗемлёй(who.level(), who.blockPosition())) {
            return;
        }
        Level мир = who.level();
        Vec3 глаза = who.getEyePosition();
        BlockPos лучшая = null;
        Руда какая = null;
        for (Direction d : Direction.values()) {
            BlockPos к = где.relative(d);
            Руда р = ПодЗемлёй.руда(мир.getBlockState(к));
            if (р == null || какая != null && какая.цена >= р.цена || Vec3.atCenterOf((Vec3i)к).distanceTo(глаза) > 16.0 || !ПодЗемлёй.видит(мир, who, к)) continue;
            лучшая = к;
            какая = р;
        }
        if (лучшая == null || who.кирка().мояЖила(лучшая) || !this.можноНазвать(мир.getGameTime(), какая, лучшая)) {
            return;
        }
        Set<String> нужно = Set.of(какая.метка);
        Set<String> есть = this.называл.contains(какая) ? Set.of(какая.метка, "снова") : Set.of(какая.метка);
        who.смотретьПокаГоворит(Vec3.atCenterOf(лучшая), this);
        if (Remark.сказать(who, Lines.ШАХТА_ВСКРЫЛ, this, есть, нужно)) {
            this.назвал(мир.getGameTime(), какая, лучшая);
            who.кирка().показал(who, лучшая, какая);
            McFriend.LOGGER.info("Боря: под землёй — ты вскрыл руду: {} в {}", какая.метка, лучшая.toShortString());
        }
    }

    public void tick(BoryaEntity who) {
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        if (who.tickCount % 10 == 0) {
            this.искатьОброненное(мир, who);
            this.следитьНаверху(мир, who);
        }
        if (who.tickCount % 10 == 0) {
            this.следитьЗаТобой(who);
        }
        if (who.tickCount % 20 == 0) {
            this.живое(мир, who);
            this.темнотаБлиже(who);
        }
        if (who.tickCount % 40 != 0) {
            return;
        }
        this.приметы(мир, who);
        if (this.ждёт != null && мир.getGameTime() - this.ждёт.когда() > 600L) {
            this.ждёт = null;
        }
        this.названные.removeIf(к -> к.distSqr((Vec3i)who.blockPosition()) > 4096.0);
        this.тыЛомал.removeIf(к -> к.distSqr((Vec3i)who.blockPosition()) > 4096.0);
        if (this.ждёт != null || this.встреча != null || who.постройки().естьВстреча() || !ПодЗемлёй.свободен(who) || !Теснота.подЗемлёй((Level)мир, who.blockPosition())) {
            return;
        }
        Player ты = мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, кто -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
        if (ты == null) {
            return;
        }
        this.осмотреть(мир, who);
    }

    private void осмотреть(ServerLevel мир, BoryaEntity who) {
        Enum р2;
        Enum какая;
        Vec3 глаза = who.getEyePosition();
        BlockPos центр = BlockPos.containing((Position)глаза);
        int r = 16;
        ArrayList<BlockPos> видно = new ArrayList<BlockPos>();
        BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r; ++dx) {
            for (int dy = -r; dy <= r; ++dy) {
                for (int dz = -r; dz <= r; ++dz) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    к.set(центр.getX() + dx, центр.getY() + dy, центр.getZ() + dz);
                    if (ПодЗемлёй.руда(мир.getBlockState((BlockPos)к)) == null || !ПодЗемлёй.видит((Level)мир, who, (BlockPos)к)) continue;
                    видно.add(к.immutable());
                }
            }
        }
        if (видно.isEmpty()) {
            return;
        }
        видно.sort(Comparator.comparingDouble(р -> Vec3.atCenterOf((Vec3i)р).distanceToSqr(глаза)));
        ArrayList<BlockPos> жилы = new ArrayList<BlockPos>();
        for (BlockPos р3 : видно) {
            if (!жилы.stream().noneMatch(ж -> ж.distSqr((Vec3i)р3) <= 9.0)) continue;
            жилы.add(р3);
        }
        жилы.removeIf(ж -> this.названные.stream().anyMatch(н -> н.distSqr((Vec3i)ж) <= 9.0));
        жилы.removeIf(ж -> this.тыЛомал.stream().anyMatch(н -> н.distSqr((Vec3i)ж) <= 9.0));
        Player тыВШахте = Кирка.ты(мир, who, 64.0);
        HashMap решено = new HashMap();
        жилы.removeIf(ж -> {
            Кирка.Решение р = Кирка.вместоПоказа(мир, who, тыВШахте, ж);
            if (р != null) {
                решено.put(ж, р);
            }
            return р == Кирка.Решение.ДОБУДЕТ || р == Кирка.Решение.МОЛЧА;
        });
        if (жилы.isEmpty()) {
            return;
        }
        long сейчас = мир.getGameTime();
        if (сейчас - this.лаваВ >= 1200L) {
            Руда рл;
            BlockPos уЛавы = null;
            какая = null;
            for (BlockPos ж2 : жилы) {
                р2 = (Кирка.Решение)(решено.get(ж2));
                if (р2 != Кирка.Решение.ЛАВА_У && р2 != Кирка.Решение.ЛАВА_ЗА || уЛавы != null && !(Vec3.atCenterOf((Vec3i)ж2).distanceToSqr(глаза) < Vec3.atCenterOf((Vec3i)уЛавы).distanceToSqr(глаза))) continue;
                уЛавы = ж2;
                какая = р2;
            }
            рл = уЛавы == null ? null : ПодЗемлёй.руда(мир.getBlockState(уЛавы));
            if (рл != null) {
                this.ждёт = new Показ(уЛавы, Vec3.atCenterOf(уЛавы), какая == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА, ПодЗемлёй.лаваМетки(мир, (Кирка.Решение)какая, уЛавы), Map.of("где", ПодЗемлёй.где(who, уЛавы), "руда", ((Руда)(рл)).название), сейчас, null, null, who.position());
                this.назвал(сейчас, (Руда)(рл), уЛавы);
                this.лаваВ = сейчас;
                McFriend.LOGGER.info("Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю", new Object[]{((Руда)(рл)).метка, уЛавы.toShortString(), какая == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"});
                return;
            }
        }
        if (жилы.size() >= 3 && сейчас - this.многоВ >= 2400L) {
            BlockPos ближняя = ПодЗемлёй.ближняя(жилы, глаза);
            this.ждёт = new Показ(ближняя, Vec3.atCenterOf((Vec3i)ближняя), Lines.ШАХТА_ЗАМЕТИЛ, Set.of("много"), Map.of(), сейчас, null, null, who.position());
            this.многоВ = сейчас;
            this.названные.addAll(жилы);
            return;
        }
        BlockPos лучшая = null;
        какая = null;
        for (BlockPos ж2 : жилы) {
            р2 = ПодЗемлёй.руда(мир.getBlockState(ж2));
            if (р2 == null || какая != null && ((Руда)какая).цена >= ((Руда)р2).цена) continue;
            лучшая = ж2;
            какая = р2;
        }
        boolean другаяРядом = видно.stream().anyMatch(р -> ПодЗемлёй.руда(мир.getBlockState(р)) != Руда.УГОЛЬ);
        if (какая == null || какая == Руда.УГОЛЬ && (жилы.size() > 1 || другаяРядом) || who.кирка().мояЖила(лучшая) || !this.можноНазвать(сейчас, (Руда)какая, лучшая)) {
            return;
        }
        Кирка.Решение решение = (Кирка.Решение)(решено.get(лучшая));
        if (решение == Кирка.Решение.ЛАВА_У || решение == Кирка.Решение.ЛАВА_ЗА) {
            this.ждёт = new Показ(лучшая, Vec3.atCenterOf((Vec3i)лучшая), решение == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА, ПодЗемлёй.лаваМетки(мир, решение, лучшая), Map.of("где", ПодЗемлёй.где(who, лучшая), "руда", ((Руда)какая).название), сейчас, null, null, who.position());
            this.назвал(сейчас, (Руда)какая, лучшая);
            McFriend.LOGGER.info("Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю", new Object[]{((Руда)какая).метка, лучшая.toShortString(), решение == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"});
            return;
        }
        BlockState какЕсть = мир.getBlockState(лучшая);
        if (Кирка.былаБы(who, какЕсть) && (намёкСейчас || who.getRandom().nextInt(5) == 0)) {
            намёкСейчас = false;
            this.ждёт = new Показ(лучшая, Vec3.atCenterOf((Vec3i)лучшая), Lines.ШАХТА_НЕ_ВЗЯТЬ, Set.of(), Map.of("где", ПодЗемлёй.где(who, лучшая), "руда", ((Руда)какая).название, "кирка", Кирка.какаяНужна(какЕсть)), сейчас, null, null, who.position());
            this.назвал(сейчас, (Руда)какая, лучшая);
            McFriend.LOGGER.info("Боря: под землёй — {} в {}: была бы у меня {}", new Object[]{((Руда)какая).метка, лучшая.toShortString(), Кирка.какаяНужна(какЕсть)});
            return;
        }
        this.ждёт = ПодЗемлёй.темно((Level)мир, лучшая) ? new Показ(лучшая, Vec3.atCenterOf((Vec3i)лучшая), Lines.ШАХТА_ЗАМЕТИЛ, Set.of("в темноте"), Map.of("где", ПодЗемлёй.где(who, лучшая), "руда", ((Руда)какая).название), сейчас, ((Руда)какая).взгляд, ((Руда)какая).голос, who.position()) : new Показ(лучшая, Vec3.atCenterOf((Vec3i)лучшая), Lines.ШАХТА_ЗАМЕТИЛ, Set.of(((Руда)какая).метка), Map.of("где", ПодЗемлёй.где(who, лучшая)), сейчас, null, null, who.position());
        this.назвал(сейчас, (Руда)какая, лучшая);
        McFriend.LOGGER.info("Боря: под землёй — заметил руду: {} в {}, жил {}", new Object[]{((Руда)какая).метка, лучшая.toShortString(), жилы.size()});
    }

    private boolean можноНазвать(long сейчас, Руда какая, BlockPos где) {
        if (this.названные.stream().anyMatch(н -> н.distSqr((Vec3i)где) <= 9.0)) {
            return false;
        }
        if (какая.всегда()) {
            return true;
        }
        Long было = this.назвалВ.get(какая);
        return было == null || сейчас - было >= (какая == Руда.УГОЛЬ ? 3600L : 2400L);
    }

    private void назвал(long сейчас, Руда какая, BlockPos где) {
        this.назвалВ.put(какая, сейчас);
        this.называл.add(какая);
        this.названные.add(где);
    }

    void недостал(ItemEntity e) {
        if (this.недостал.size() > 64) {
            this.недостал.clear();
        }
        this.недостал.add(e.getUUID());
    }

    static boolean рудное(ItemStack s) {
        BlockItem блок;
        if ((s.getItem() == Items.COAL) || (s.getItem() == Items.RAW_IRON) || (s.getItem() == Items.RAW_GOLD) || (s.getItem() == Items.REDSTONE) || (s.getItem() == Items.LAPIS_LAZULI) || (s.getItem() == Items.EMERALD) || (s.getItem() == Items.DIAMOND)) {
            return true;
        }
        Item item = s.getItem();
        return item instanceof BlockItem && ПодЗемлёй.руда((блок = (BlockItem)item).getBlock().defaultBlockState()) != null;
    }

    void тыВыкопал(ServerLevel мир, BlockPos где, BlockState что) {
        if (ПодЗемлёй.руда(что) == null) {
            return;
        }
        this.выкопал.add(new Выкопал(где.immutable(), мир.getGameTime()));
        while (this.выкопал.size() > 64) {
            this.выкопал.remove(0);
        }
    }

    public ItemEntity обронил() {
        return this.обронил != null && this.обронил.isAlive() ? this.обронил : null;
    }

    private boolean изВыкопанного(ItemEntity e) {
        for (Выкопал в : this.выкопал) {
            double dx = e.getX() - ((double)в.где().getX() + 0.5);
            double dz = e.getZ() - ((double)в.где().getZ() + 0.5);
            double dy = e.getY() - (double)в.где().getY();
            if (!(dx * dx + dz * dz <= 6.25) || !(dy >= -3.0) || !(dy <= 1.5)) continue;
            return true;
        }
        return false;
    }

    private void искатьОброненное(ServerLevel мир, BoryaEntity who) {
        long сейчас = мир.getGameTime();
        this.выкопал.removeIf(в -> сейчас - в.когда() > 6000L);
        this.обронил = null;
        if (this.выкопал.isEmpty() || !ПодЗемлёй.свободен(who) || !Теснота.подЗемлёй((Level)мир, who.blockPosition())) {
            return;
        }
        Player ты = мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, кто -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
        if (ты == null) {
            return;
        }
        ItemEntity лучшая = null;
        for (ItemEntity e2 : мир.getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate(16.0), e -> e.isAlive() && e.getOwner() == null && ПодЗемлёй.рудное(e.getItem()))) {
            if ((double)e2.distanceTo((Entity)ты) < 10.0 || this.недостал.contains(e2.getUUID()) || !Pickup.лежит(e2) || !this.изВыкопанного(e2) || !ПодЗемлёй.видитВещь((Level)мир, who, e2) || лучшая != null && !(e2.distanceToSqr((Entity)who) < лучшая.distanceToSqr((Entity)who))) continue;
            лучшая = e2;
        }
        this.обронил = лучшая;
    }

    private static boolean видитВещь(Level мир, BoryaEntity who, ItemEntity e) {
        Vec3 вещь = e.position().add(0.0, 0.2, 0.0);
        return мир.clip(new ClipContext(who.getEyePosition(), вещь, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)who)).getType() == HitResult.Type.MISS;
    }

    public void подобрал(BoryaEntity who, Drops.Taken взял) {
        if (взял.from() != null || !ПодЗемлёй.рудное(взял.what()) || !(who.tasks().current() instanceof ПодбираетРуду)) {
            return;
        }
        this.твоя.merge(взял.what().getItem(), взял.what().getCount(), Integer::sum);
        McFriend.LOGGER.info("Боря: под землёй — подобрал твою руду: {} ×{}, отдам на выходе", взял.what().getHoverName().getString(), взял.what().getCount());
    }

    public int твоей(Item что) {
        return this.твоя.getOrDefault(что, 0);
    }

    public boolean естьТвоя() {
        return !this.твоя.isEmpty();
    }

    static Player тыДляРуды(BoryaEntity who) {
        return who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, кто -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
    }

    private void следитьНаверху(ServerLevel мир, BoryaEntity who) {
        Player ты;
        Player Player = ты = this.твоя.isEmpty() ? null : ПодЗемлёй.тыДляРуды(who);
        if (ты == null || Теснота.подЗемлёй((Level)мир, ты.blockPosition()) || Where.вШахте(мир, ты.blockPosition())) {
            this.тыНаверхуС = -1L;
            return;
        }
        if (this.тыНаверхуС < 0L) {
            this.тыНаверхуС = мир.getGameTime();
        }
    }

    public boolean пораОтдать(BoryaEntity who) {
        return !this.твоя.isEmpty() && this.тыНаверхуС >= 0L && who.level().getGameTime() - this.тыНаверхуС >= 40L && ПодЗемлёй.тыДляРуды(who) != null;
    }

    int отдать(BoryaEntity who, Player ты) {
        int бросил = 0;
        for (Map.Entry<Item, Integer> е : this.твоя.entrySet()) {
            ItemStack взял;
            int осталось = е.getValue();
            while (осталось > 0 && !(взял = Toss.take(who.bag(), new ItemStack((ItemLike)е.getKey()), Math.min(осталось, е.getKey().getDefaultMaxStackSize()))).isEmpty()) {
                осталось -= взял.getCount();
                бросил += взял.getCount();
                Toss.toss((LivingEntity)who, взял, ты.position());
            }
        }
        this.твоя.clear();
        this.тыНаверхуС = -1L;
        if (бросил > 0) {
            Remark.сказать(who, Lines.ШАХТА_ОТДАЮ, this);
            McFriend.LOGGER.info("Боря: вышли наверх — отдал тебе руду, что подобрал за тобой: {} шт.", бросил);
        }
        return бросил;
    }

    public void save(CompoundTag tag) {
        ListTag список = new ListTag();
        for (Map.Entry<Item, Integer> entry : this.твоя.entrySet()) {
            CompoundTag CompoundTag = new CompoundTag();
            CompoundTag.putString("id", BuiltInRegistries.ITEM.getKey(entry.getKey()).toString());
            CompoundTag.putInt("n", entry.getValue().intValue());
            список.add(CompoundTag);
        }
        tag.put("ШахтаТвояРуда", (Tag)список);
        CompoundTag вспомнить = new CompoundTag();
        for (Map.Entry<Identifier, String> entry : this.вспомнить.entrySet()) {
            вспомнить.putString(entry.getKey().toString(), entry.getValue());
        }
        tag.put("ШахтаВспомнить", (Tag)вспомнить);
        CompoundTag CompoundTag = new CompoundTag();
        for (Map.Entry<String, Long> е : this.темнотаВид.entrySet()) {
            CompoundTag.putLong(е.getKey(), е.getValue().longValue());
        }
        tag.put("ШахтаТемнота", (Tag)CompoundTag);
    }

    public void load(CompoundTag tag) {
        this.темнотаВид.clear();
        CompoundTag темнота = tag.getCompoundOrEmpty("ШахтаТемнота");
        for (String вид : темнота.keySet()) {
            this.темнотаВид.put(вид, темнота.getLongOr(вид, 0L));
        }
        this.вспомнить.clear();
        CompoundTag вспомнить = tag.getCompoundOrEmpty("ШахтаВспомнить");
        for (String ключ : вспомнить.keySet()) {
            Identifier вид = Identifier.tryParse((String)ключ);
            if (вид == null) continue;
            this.вспомнить.put(вид, вспомнить.getStringOr(ключ, ""));
        }
        this.твоя.clear();
        for (Tag т : tag.getListOrEmpty("ШахтаТвояРуда")) {
            CompoundTag к = (CompoundTag)т;
            Identifier id = Identifier.tryParse((String)к.getStringOr("id", ""));
            if (id == null || !BuiltInRegistries.ITEM.containsKey(id) || к.getIntOr("n", 0) <= 0) continue;
            this.твоя.merge((Item)BuiltInRegistries.ITEM.getValue(id), к.getIntOr("n", 0), Integer::sum);
        }
    }

    static Player ты(BoryaEntity who) {
        return who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, кто -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
    }

    public static boolean слушаетСам(BoryaEntity who) {
        return Теснота.подЗемлёй(who.level(), who.blockPosition()) && ПодЗемлёй.ты(who) != null;
    }

    public Mob услышал(BoryaEntity who) {
        ServerLevel мир;
        Level Level = who.level();
        if (!(Level instanceof ServerLevel) || (мир = (ServerLevel)Level).getGameTime() - this.слушалВ < 400L || !ПодЗемлёй.свободен(who) || !ПодЗемлёй.слушаетСам(who) || who.bubble().говорит()) {
            return null;
        }
        long сейчас = мир.getGameTime();
        this.слушал.values().removeIf(когда -> сейчас - когда > 600L);
        this.темнотаПро.values().removeIf(когда -> сейчас - когда > 6000L);
        this.слышен = who.враги().слышуНевидного(who, м -> !this.слушал.containsKey(м.getUUID()) && !this.темнотаПро.containsKey(м.getUUID()));
        return this.слышен;
    }

    Mob взятьУслышанного() {
        Mob м = this.слышен;
        this.слышен = null;
        return м != null && м.isAlive() ? м : null;
    }

    void слушает(BoryaEntity who, Mob м) {
        long сейчас = who.level().getGameTime();
        this.слушал.put(м.getUUID(), сейчас);
        this.слушалВ = сейчас;
    }

    static boolean небоится(BoryaEntity who, Mob м) {
        boolean дерётся = (Fight.всегда || OpenSkills.бой()) && !who.entityTags().contains("mcfriend.без_драки");
        return дерётся && Уверенность.осилит(who, м);
    }

    static String ктоЭто(Mob м) {
        Set<String> про = Enemies.про(м);
        if (про.contains("утопленник")) {
            return "утопленник";
        }
        for (String к : List.of("зомби", "скелет", "паук")) {
            if (!про.contains(к)) continue;
            return к;
        }
        return null;
    }

    static boolean сказатьПроЗлого(BoryaEntity who, Mob м, Object чья, boolean вТемноте, boolean небоится) {
        Identifier вид;
        if (м.getType() == net.minecraft.world.entity.EntityTypes.WARDEN) {
            return false;
        }
        HashSet<String> есть = new HashSet<String>();
        HashSet<String> нужно = new HashSet<String>();
        String кто = ПодЗемлёй.ктоЭто(м);
        есть.add("кто-то");
        if (вТемноте) {
            есть.add("в темноте");
            нужно.add("в темноте");
            if (who.подЗемлёй().тыИдёшьК(м)) {
                есть.add("туда");
            }
        } else {
            if (who.враги().слышноНевидных() >= 3) {
                есть.add("много");
                нужно.add("много");
            }
            if ((double)м.distanceTo((Entity)who) <= 8.0) {
                есть.add("за стеной");
            }
        }
        Identifier identifier = вид = небоится ? Lines.ШАХТА_СЛЫШУ_НЕ_БОЮСЬ : Lines.ШАХТА_СЛЫШУ_БОЮСЬ;
        if (кто != null && who.getRandom().nextDouble() < 0.6666666666666666) {
            HashSet<String> сНим = new HashSet<String>(нужно);
            сНим.add(кто);
            if (Lines.сМетками(вид, сНим)) {
                есть.add(кто);
                нужно = сНим;
            }
        }
        who.смотретьПокаГоворит(м.getEyePosition(), чья);
        return Remark.сказать(who, вид, чья, есть, нужно);
    }

    static boolean вТемноте(BoryaEntity who, Mob м) {
        return м != null && ПодЗемлёй.слушаетСам(who) && ПодЗемлёй.темноВ(who.level(), BlockPos.containing((Position)м.getEyePosition()));
    }

    static boolean вТемнотеСказал(BoryaEntity who, Mob м, Object чья) {
        return ПодЗемлёй.вТемноте(who, м) && who.подЗемлёй().предупредить(who, м, чья);
    }

    public void сказалПро(Mob м) {
        this.темнотаПро.put(м.getUUID(), м.level().getGameTime());
    }

    boolean предупредить(BoryaEntity who, Mob м, Object чья) {
        long сейчас = who.level().getGameTime();
        this.темнотаПро.values().removeIf(когда -> сейчас - когда > 6000L);
        if (this.темнотаПро.containsKey(м.getUUID())) {
            return false;
        }
        double даль = ПодЗемлёй.доВас(who, м);
        String вид = ПодЗемлёй.видЗлого(м);
        if (даль > 16.0) {
            McFriend.LOGGER.info("Боря: под землёй вижу злого в темноте — {} в {} бл, дальше {}: молчу, подойдёт — скажу", new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), 16});
            return false;
        }
        Long было = this.темнотаВид.get(вид);
        if (было != null && сейчас - было < 1800L) {
            this.темнотаПро.put(м.getUUID(), сейчас);
            McFriend.LOGGER.info("Боря: под землёй вижу злого в темноте — {} в {} бл: про {} говорил {} с назад, молчу", new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), вид, (сейчас - было) / 20L});
            return false;
        }
        boolean небоится = ПодЗемлёй.небоится(who, м);
        if (!ПодЗемлёй.сказатьПроЗлого(who, м, чья, true, небоится)) {
            return false;
        }
        this.темнотаПро.put(м.getUUID(), сейчас);
        this.темнотаВид.put(вид, сейчас);
        McFriend.LOGGER.info("Боря: под землёй вижу злого в темноте, тебе не видно — {} в {} бл, {}", new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), небоится ? "не боюсь" : "тревожно"});
        return true;
    }

    long проВидРано(BoryaEntity who, Mob м) {
        Long было = this.темнотаВид.get(ПодЗемлёй.видЗлого(м));
        long сейчас = who.level().getGameTime();
        return было != null && сейчас - было < 1800L ? (сейчас - было) / 20L : -1L;
    }

    void проВидСказал(BoryaEntity who, Mob м) {
        this.темнотаВид.put(ПодЗемлёй.видЗлого(м), who.level().getGameTime());
    }

    private static double доВас(BoryaEntity who, Mob м) {
        Player ты = ПодЗемлёй.ты(who);
        return Math.min((double)м.distanceTo((Entity)who), ты == null ? Double.MAX_VALUE : (double)м.distanceTo((Entity)ты));
    }

    static String видЗлого(Mob м) {
        String кто = ПодЗемлёй.ктоЭто(м);
        if (кто != null) {
            return кто;
        }
        String группа = Enemies.группа(м);
        return группа != null ? группа : BuiltInRegistries.ENTITY_TYPE.getKey(м.getType()).getPath();
    }

    private void темнотаБлиже(BoryaEntity who) {
        if (!ПодЗемлёй.слушаетСам(who) || who.bubble().говорит() || who.isSleeping() || who.вОбмороке() || who.погиб()) {
            return;
        }
        Enemies враги = who.враги();
        for (Mob м : враги.злые()) {
            if (!м.isAlive() || !враги.замечен(м) || !враги.видит(м) || this.темнотаПро.containsKey(м.getUUID()) || !(ПодЗемлёй.доВас(who, м) <= 16.0) || !ПодЗемлёй.вТемноте(who, м) || !this.предупредить(who, м, this)) continue;
            return;
        }
    }

    private void следитьЗаТобой(BoryaEntity who) {
        Player ты = ПодЗемлёй.ты(who);
        if (ты == null) {
            this.тыГде = null;
            this.тыШёл = Vec3.ZERO;
            return;
        }
        Vec3 где = ты.position();
        this.тыШёл = this.тыГде == null ? Vec3.ZERO : new Vec3(где.x - this.тыГде.x, 0.0, где.z - this.тыГде.z);
        this.тыГде = где;
    }

    boolean тыИдёшьК(Mob м) {
        if (this.тыГде == null || this.тыШёл.length() < 0.4) {
            return false;
        }
        Vec3 к = new Vec3(м.getX() - this.тыГде.x, 0.0, м.getZ() - this.тыГде.z);
        return к.length() > 0.01 && this.тыШёл.dot(к) / (this.тыШёл.length() * к.length()) >= 0.5;
    }

    public static boolean первуюОставить(BoryaEntity who, Entity зверь) {
        return зверь != null && Теснота.подЗемлёй(who.level(), who.blockPosition()) && Lines.знаем(зверь) && who.met().встреч(Lines.имя(зверь)) == 0;
    }

    public Встреча встреча() {
        return this.встреча;
    }

    Встреча взятьВстречу() {
        Встреча в = this.встреча;
        this.встреча = null;
        return в;
    }

    void прервана(Identifier вид, String метка) {
        this.вспомнить.put(вид, метка);
        McFriend.LOGGER.info("Боря: под землёй — первую встречу ({}) перебили, вспомню, когда будет спокойно", вид.getPath());
    }

    void состоялась(Identifier вид) {
        this.вспомнить.remove(вид);
    }

    static String меткаВспомнить(Identifier вид) {
        return switch (вид.getPath()) {
            case "bat" -> "летучая мышь";
            case "glow_squid" -> "спрут";
            case "axolotl" -> "аксолотль";
            default -> "общее";
        };
    }

    static Identifier пещера(Level мир, BlockPos где) {
        Holder биом = мир.getBiome(где);
        if (биом.is(Biomes.LUSH_CAVES)) {
            return Lines.ШАХТА_ПЫШНАЯ;
        }
        if (биом.is(Biomes.DRIPSTONE_CAVES)) {
            return Lines.ШАХТА_КАРСТОВАЯ;
        }
        return null;
    }

    static Entity виденЗверь(ServerLevel мир, BoryaEntity who) {
        Mob ближний = null;
        Mob ближнийНовый = null;
        double ближе = Double.MAX_VALUE;
        double ближеНовый = Double.MAX_VALUE;
        for (Mob м2 : мир.getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(12.0), м -> м.isAlive() && !(м instanceof Enemy) && Lines.знаем((Entity)м))) {
            double даль = м2.distanceToSqr((Entity)who);
            if (даль > 144.0 || даль >= ближе && даль >= ближеНовый || !ПодЗемлёй.видноЕго((Level)мир, who, (Entity)м2)) continue;
            if (who.met().встреч(Lines.имя((Entity)м2)) == 0 && даль < ближеНовый) {
                ближеНовый = даль;
                ближнийНовый = м2;
            }
            if (!(даль < ближе)) continue;
            ближе = даль;
            ближний = м2;
        }
        return ближнийНовый != null ? ближнийНовый : ближний;
    }

    static boolean видноЕго(Level мир, BoryaEntity who, Entity кто) {
        Vec3 глаза = who.getEyePosition();
        AABB коробка = кто.getBoundingBox();
        Vec3 середина = коробка.getCenter();
        for (Vec3 точка : List.of(середина, new Vec3(середина.x, коробка.maxY - 0.05, середина.z), кто.getEyePosition())) {
            if (мир.clip(new ClipContext(глаза, точка, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)who)).getType() != HitResult.Type.MISS) continue;
            return true;
        }
        return false;
    }

    private static boolean видноЕщё(ServerLevel мир, BoryaEntity who, Identifier вид) {
        if (Lines.ШАХТА_ПЫШНАЯ.equals(вид) || Lines.ШАХТА_КАРСТОВАЯ.equals(вид)) {
            return вид.equals(ПодЗемлёй.пещера((Level)мир, who.blockPosition()));
        }
        for (Mob м2 : мир.getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(16.0), м -> м.isAlive() && вид.equals(Lines.имя((Entity)м)))) {
            if (!ПодЗемлёй.видноЕго((Level)мир, who, (Entity)м2)) continue;
            return true;
        }
        return false;
    }

    private void живое(ServerLevel мир, BoryaEntity who) {
        this.встреча = null;
        if (!ПодЗемлёй.свободен(who) || !Теснота.подЗемлёй((Level)мир, who.blockPosition()) || ПодЗемлёй.ты(who) == null) {
            return;
        }
        Mob злой = who.враги().злойРядом((Entity)who, 16.0);
        if (злой != null) {
            if (мир.getGameTime() - this.злойЖдёмВ >= 100L) {
                this.злойЖдёмВ = мир.getGameTime();
                McFriend.LOGGER.info("Боря: под землёй злой рядом — «впервые» подождёт ({} в {} бл)", злой.getType().getDescription().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(злой.distanceTo((Entity)who))));
            }
            return;
        }
        long сейчас = мир.getGameTime();
        Identifier пещера = ПодЗемлёй.пещера((Level)мир, who.blockPosition());
        if (пещера != null && who.met().встреч(пещера) == 0 && !Разглядывает.целиВПещере(who, пещера).isEmpty()) {
            this.встреча = new Встреча(Как.ПЕРВАЯ, пещера, Lines.ШАХТА_ПЫШНАЯ.equals(пещера) ? "пышная" : "карстовая", null);
            return;
        }
        Встреча место = who.постройки().встреча(мир, who);
        if (место != null) {
            this.встреча = место;
            return;
        }
        Entity зверь = ПодЗемлёй.виденЗверь(мир, who);
        if (зверь != null) {
            Identifier вид = Lines.имя(зверь);
            if (who.met().встреч(вид) == 0) {
                this.встреча = new Встреча(Как.ПЕРВАЯ, вид, ПодЗемлёй.меткаВспомнить(вид), зверь);
                return;
            }
            if (who.said().можно(вид, сейчас) && !who.bubble().говорит()) {
                if (Follow.наХоду(who)) {
                    this.сказатьНаХоду(who, зверь, вид);
                    return;
                }
                if (who.tasks().current() instanceof Follow) {
                    this.встреча = new Встреча(Как.СТОЯ, вид, ПодЗемлёй.меткаВспомнить(вид), зверь);
                    return;
                }
            }
        }
        if (!this.вспомнить.isEmpty() && who.враги().тихо() >= 100L && !who.bubble().говорит()) {
            for (Map.Entry<Identifier, String> е : this.вспомнить.entrySet()) {
                if (ПодЗемлёй.видноЕщё(мир, who, е.getKey())) continue;
                this.встреча = new Встреча(Как.ВСПОМИНАЕТ, е.getKey(), е.getValue(), null);
                return;
            }
        }
    }

    private void сказатьНаХоду(BoryaEntity who, Entity зверь, Identifier вид) {
        Lines.Фраза фраза = Lines.про(зверь, who.met(), who.getRandom());
        if (фраза.пусто()) {
            return;
        }
        long сейчас = who.level().getGameTime();
        who.said().сказал(вид, сейчас);
        who.met().встретил(вид);
        who.eyes().глянуть(зверь.getEyePosition());
        who.bubble().сказатьСЛицом(фраза, who.tasks().current(), вид.getPath());
        McFriend.LOGGER.info("Боря: под землёй на ходу — {}: «{}»", вид.getPath(), фраза.текст());
    }

    private void приметы(ServerLevel мир, BoryaEntity who) {
        if (!ПодЗемлёй.свободен(who) || who.bubble().говорит() || !Теснота.подЗемлёй((Level)мир, who.blockPosition()) || ПодЗемлёй.ты(who) == null) {
            return;
        }
        long сейчас = мир.getGameTime();
        this.капалоГде.removeIf(к -> к.distSqr((Vec3i)who.blockPosition()) > 4096.0);
        for (boolean лава : new boolean[]{true, false}) {
            BlockPos потолок;
            String метка;
            String string = метка = лава ? "лава сверху" : "вода сверху";
            if (сейчас - this.приметаВ.getOrDefault(метка, -2400L) < 2400L || лава && ПодЗемлёй.лаваТебеВидна(мир, who) || (потолок = this.капли(мир, who, лава)) == null) continue;
            this.капалоГде.add(потолок);
            this.сказатьПримету(who, метка, new Vec3((double)потолок.getX() + 0.5, (double)потолок.getY() - 0.05, (double)потолок.getZ() + 0.5));
            return;
        }
        if (сейчас - this.приметаВ.getOrDefault("лава звук", -2400L) >= 2400L && ПодЗемлёй.лаваЗаСтеной(мир, who) && !ПодЗемлёй.лаваТебеВидна(мир, who)) {
            who.eyes().оглянуться(who.getEyePosition().add(who.getViewVector(1.0f).scale(-4.0)), 30);
            this.сказатьПримету(who, "лава звук", null);
        }
    }

    private BlockPos капли(ServerLevel мир, BoryaEntity who, boolean лава) {
        BlockPos я = who.blockPosition();
        Vec3 глаза = who.getEyePosition();
        BlockPos лучший = null;
        double ближе = Double.MAX_VALUE;
        for (int dx = -8; dx <= 8; ++dx) {
            for (int dz = -8; dz <= 8; ++dz) {
                for (int dy = 1; dy <= 8; ++dy) {
                    Vec3 капля;
                    double даль;
                    FluidState жидкость;
                    BlockState что;
                    BlockPos потолок = я.offset(dx, dy, dz);
                    if (this.капалоГде.contains(потолок) || (что = мир.getBlockState(потолок)).isAir() || !что.getFluidState().isEmpty() || что.getBlock().builtInRegistryHolder().is(BlockTags.IMPERMEABLE) || !что.isCollisionShapeFullBlock((BlockGetter)мир, потолок) || (жидкость = мир.getFluidState(потолок.above())).isEmpty()) continue;
                    if (лава) {
                        if (!жидкость.is(FluidTags.LAVA)) continue;
                    } else if (!жидкость.is(FluidTags.WATER)) continue;
                    BlockState под = мир.getBlockState(потолок.below());
                    if (!под.getFluidState().isEmpty() || под.isCollisionShapeFullBlock((BlockGetter)мир, потолок.below()) || (даль = (капля = new Vec3((double)потолок.getX() + 0.5, (double)потолок.getY() - 0.05, (double)потолок.getZ() + 0.5)).distanceToSqr(глаза)) >= ближе || мир.clip(new ClipContext(глаза, капля, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)who)).getType() != HitResult.Type.MISS) continue;
                    ближе = даль;
                    лучший = потолок;
                }
            }
        }
        return лучший;
    }

    private static boolean лаваЗаСтеной(ServerLevel мир, BoryaEntity who) {
        BlockPos я = who.blockPosition();
        Vec3 глаза = who.getEyePosition();
        for (BlockPos к : BlockPos.betweenClosed((BlockPos)я.offset(-8, -8, -8), (BlockPos)я.offset(8, 8, 8))) {
            Vec3 над;
            if (!мир.getFluidState(к).is(FluidTags.LAVA) || !мир.getBlockState(к.above()).isAir() || Vec3.atCenterOf((Vec3i)к).distanceTo(глаза) > 8.0 || мир.clip(new ClipContext(глаза, над = Vec3.atCenterOf((Vec3i)к.above()), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)who)).getType() == HitResult.Type.MISS) continue;
            return true;
        }
        return false;
    }

    private static boolean лаваТебеВидна(ServerLevel мир, BoryaEntity who) {
        Player ты = ПодЗемлёй.ты(who);
        if (ты == null || ты.level() != мир) {
            return false;
        }
        BlockPos я = who.blockPosition();
        Vec3 егоГлаза = who.getEyePosition();
        Vec3 твоиГлаза = ты.getEyePosition();
        for (BlockPos к : BlockPos.betweenClosed((BlockPos)я.offset(-8, -8, -8), (BlockPos)я.offset(8, 8, 8))) {
            Vec3 верх;
            if (!мир.getFluidState(к).is(FluidTags.LAVA) || !мир.getBlockState(к.above()).isAir() || Vec3.atCenterOf((Vec3i)к).distanceTo(егоГлаза) > 8.0 || мир.clip(new ClipContext(твоиГлаза, верх = new Vec3((double)к.getX() + 0.5, (double)к.getY() + 0.95, (double)к.getZ() + 0.5), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)ты)).getType() != HitResult.Type.MISS) continue;
            return true;
        }
        return false;
    }

    void гравийНад(BoryaEntity who, BlockPos гравий) {
        long сейчас = who.level().getGameTime();
        if (сейчас - this.приметаВ.getOrDefault("гравий", -1200L) < 1200L || !ПодЗемлёй.свободен(who) || who.bubble().говорит() || !Теснота.подЗемлёй(who.level(), who.blockPosition()) || ПодЗемлёй.ты(who) == null) {
            return;
        }
        this.сказатьПримету(who, "гравий", Vec3.atCenterOf((Vec3i)гравий));
    }

    private void сказатьПримету(BoryaEntity who, String метка, Vec3 куда) {
        if (куда != null) {
            who.смотретьПокаГоворит(куда, this);
        }
        if (Remark.сказать(who, Lines.ШАХТА_ПРИМЕТА, this, Set.of(метка), Set.of(метка))) {
            this.приметаВ.put(метка, who.level().getGameTime());
            McFriend.LOGGER.info("Боря: под землёй примета — {}", метка);
        }
    }

    public static boolean камень(ItemStack s) {
        return (s.getItem() == Items.COBBLESTONE) || (s.getItem() == Items.STONE) || (s.getItem() == Items.DIORITE) || (s.getItem() == Items.ANDESITE) || (s.getItem() == Items.GRANITE) || (s.getItem() == Items.TUFF) || (s.getItem() == Items.COBBLED_DEEPSLATE) || (s.getItem() == Items.DEEPSLATE) || (s.getItem() == Items.GRAVEL) || (s.getItem() == Items.DIRT);
    }

    public static boolean судитьКамень(ItemEntity e) {
        return ПодЗемлёй.камень(e.getItem()) && Теснота.подЗемлёй(e.level(), e.blockPosition());
    }

    public static boolean лишнийКамень(BoryaEntity who, ItemEntity e) {
        return ПодЗемлёй.судитьКамень(e) && ЗапасБлоков.всего(who) >= 128;
    }

    static boolean свободен(BoryaEntity who) {
        if (who.isSleeping() || who.вОбмороке() || who.ordered() || who.неДоРазговоров()) {
            return false;
        }
        Task дело = who.tasks().current();
        return дело == null || дело instanceof NothingToDo || дело instanceof Follow || дело instanceof Блоки;
    }

    static boolean видит(Level мир, BoryaEntity who, BlockPos руда) {
        Vec3 глаза = who.getEyePosition();
        for (Direction d : Direction.values()) {
            Vec3 чутьДо;
            BlockHitResult удар;
            Vec3 грань;
            Vec3 кГлазам;
            BlockPos перед = руда.relative(d);
            BlockState что = мир.getBlockState(перед);
            if (!что.isAir() && !что.getFluidState().is(FluidTags.WATER) || (кГлазам = глаза.subtract(грань = Vec3.atCenterOf((Vec3i)руда).add((double)d.getStepX() * 0.5, (double)d.getStepY() * 0.5, (double)d.getStepZ() * 0.5))).dot(new Vec3((double)d.getStepX(), (double)d.getStepY(), (double)d.getStepZ())) <= 0.0 || кГлазам.length() > 16.0 || (удар = мир.clip(new ClipContext(глаза, чутьДо = грань.add(new Vec3((double)d.getStepX(), (double)d.getStepY(), (double)d.getStepZ()).scale(0.05)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)who))).getType() != HitResult.Type.MISS || ПодЗемлёй.лаваНаЛуче(мир, глаза, чутьДо)) continue;
            return true;
        }
        return false;
    }

    static boolean лаваНаЛуче(Level мир, Vec3 от, Vec3 до) {
        double длина = от.distanceTo(до);
        int шагов = Math.max(1, (int)Math.ceil(длина / 0.2));
        BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos();
        for (int i = 1; i <= шагов; ++i) {
            Vec3 т = от.lerp(до, (double)i / (double)шагов);
            к.set(Mth.floor((double)т.x), Mth.floor((double)т.y), Mth.floor((double)т.z));
            if (!мир.getFluidState((BlockPos)к).is(FluidTags.LAVA)) continue;
            return true;
        }
        return false;
    }

    static boolean темноВ(Level мир, BlockPos где) {
        return Math.max(мир.getBrightness(LightLayer.BLOCK, где), мир.getBrightness(LightLayer.SKY, где)) <= 3;
    }

    static boolean темно(Level мир, BlockPos руда) {
        int свет = 0;
        for (Direction d : Direction.values()) {
            BlockPos перед = руда.relative(d);
            if (!мир.getBlockState(перед).isAir()) continue;
            свет = Math.max(свет, Math.max(мир.getBrightness(LightLayer.BLOCK, перед), мир.getBrightness(LightLayer.SKY, перед)));
        }
        return свет <= 3;
    }

    static String где(BoryaEntity who, BlockPos руда) {
        double выше = (double)руда.getY() + 0.5 - who.getY();
        double вбок = Math.hypot((double)руда.getX() + 0.5 - who.getX(), (double)руда.getZ() + 0.5 - who.getZ());
        if (выше >= 3.0) {
            return "наверху";
        }
        if (выше <= -2.0) {
            return "внизу";
        }
        if (выше <= -0.5 && ПодЗемлёй.верхОткрыт(who.level(), руда)) {
            return вбок <= 4.0 ? "под ногами" : "на полу";
        }
        return "на стене";
    }

    static boolean верхОткрыт(Level мир, BlockPos руда) {
        BlockPos над = руда.above();
        return мир.getBlockState(над).getCollisionShape((BlockGetter)мир, над).isEmpty();
    }

    private static BlockPos ближняя(List<BlockPos> что, Vec3 к) {
        BlockPos лучшая = что.get(0);
        for (BlockPos р : что) {
            if (!(Vec3.atCenterOf((Vec3i)р).distanceToSqr(к) < Vec3.atCenterOf((Vec3i)лучшая).distanceToSqr(к))) continue;
            лучшая = р;
        }
        return лучшая;
    }

    public static enum Руда {
        УГОЛЬ("уголь", 1, "уголь", "обычный", "спокойно"),
        ЖЕЛЕЗО("железо", 3, "железо", "радость", "радость"),
        КРАСНАЯ("красная пыль", 4, "красная руда", "обычный", "спокойно"),
        ЛАЗУРИТ("лазурит", 4, "лазурит", "обычный", "спокойно"),
        ЗОЛОТО("золото", 5, "золото", "радость", "радость"),
        ИЗУМРУД("изумруд", 8, "изумруд", "удивление", "радость"),
        АЛМАЗ("алмаз", 9, "алмазы", "удивление", "радость");

        public final String метка;
        final int цена;
        public final String название;
        public final String взгляд;
        public final String голос;

        private Руда(String метка, int цена, String название, String взгляд, String голос) {
            this.метка = метка;
            this.цена = цена;
            this.название = название;
            this.взгляд = взгляд;
            this.голос = голос;
        }

        boolean всегда() {
            return this == АЛМАЗ || this == ИЗУМРУД;
        }
    }

    public record Показ(BlockPos где, Vec3 точка, Identifier вид, Set<String> нужно, Map<String, String> слова, long когда, String взгляд, String голос, Vec3 откуда) {
    }

    public record Встреча(Как как, Identifier вид, String метка, Entity моб, Set<String> есть, Set<String> нужно) {
        public Встреча(Как как, Identifier вид, String метка, Entity моб) {
            this(как, вид, метка, моб, Set.of(), Set.of());
        }
    }

    private record Выкопал(BlockPos где, long когда) {
    }

    public static enum Как {
        ПЕРВАЯ,
        СТОЯ,
        ВСПОМИНАЕТ;

    }
}

