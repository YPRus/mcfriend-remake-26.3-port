/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

public final class BoryaBed {
    public static final String МОЯ = "моя кровать";
    public static final String ЗАНЯЛ = "ты лёг в мою кровать";
    public static final String СЛОМАЛИ = "сломали мою кровать";
    private static final Object ГДЕ_БЫЛА = new Object();
    private static final Object НОВАЯ = new Object();
    public static final String ПЕРЕНЁС = "перенёс кровать";
    public static final String МОКНУ = "сплю под дождём";
    public static final int ПЕРЕНОСОВ = 2;
    private static final int РЯДОМ = 4;
    private static final int ИСКАТЬ = 48;
    private BlockPos где;
    private boolean назначена;
    private BlockPos недоступна;
    private long ночьНедоступна = -1L;
    private Block несу;
    private BlockPos взялОтсюда;
    private BlockPos несуВ;
    private Direction несуСмотрит;
    private double мимоСнял = -1.0;
    private double мимоПоставил = -1.0;
    private BlockPos уступил;
    private long уступилДо = -1L;
    private double мимоВорча = -1.0;
    private int трещины = -1;
    private int переносов;
    private long ночьПереносов = -1L;
    static final double ВИДИТ_МЕСТО = 16.0;
    private long целаВидел = -1L;
    static final int НА_ГЛАЗАХ = 40;
    static final double ВПЛОТНУЮ = 2.5;
    private boolean новуюСказать;
    private long новуюС;
    private static final long НОВУЮ_ПОМНИТ = 6000L;
    private static final double НОВУЮ_БЛИЖЕ = 6.0;
    private static final double НОВУЮ_ТЫ_БЛИЖЕ = 16.0;
    private BlockPos замена;
    private long ночьЗамены = -1L;
    private long ночьВорчал = -1L;

    public BlockPos где() {
        return this.где;
    }

    public void уступил(BlockPos где, long до) {
        this.уступил = где == null ? null : где.immutable();
        this.уступилДо = до;
    }

    public boolean уступлена(BlockPos где, long сейчас) {
        return this.уступил != null && this.уступил.equals(где) && сейчас < this.уступилДо;
    }

    public double мимоСнял() {
        return this.мимоСнял;
    }

    public double мимоПоставил() {
        return this.мимоПоставил;
    }

    public void мимоСнял(double градусов) {
        this.мимоСнял = градусов;
    }

    public void мимоПоставил(double градусов) {
        this.мимоПоставил = градусов;
    }

    public double мимоВорча() {
        return this.мимоВорча;
    }

    public void мимоВорча(double градусов) {
        this.мимоВорча = градусов;
    }

    public int трещины() {
        return this.трещины;
    }

    public void трещины(int стадия) {
        this.трещины = стадия;
    }

    public void недоступна(BlockPos кровать, ServerLevel мир) {
        this.недоступна = кровать.immutable();
        this.ночьНедоступна = мир.getDefaultClockTime() / 24000L;
    }

    public boolean доступна(BlockPos кровать, ServerLevel мир) {
        return !кровать.equals(this.недоступна) || мир.getDefaultClockTime() / 24000L != this.ночьНедоступна;
    }

    public boolean назначена() {
        return this.назначена;
    }

    public void назначить(BoryaEntity who, BlockPos изголовье) {
        this.где = изголовье.immutable();
        this.назначена = true;
        this.новуюСказать = false;
        McFriend.LOGGER.info("Боря: моя кровать — {} (назначили)", this.где.toShortString());
        BoryaBed.записать(who, МОЯ, "назначили");
    }

    public void проверить(BoryaEntity who) {
        BlockPos новая;
        ServerLevel мир;
        block13: {
            block12: {
                Level Level = who.level();
                if (!(Level instanceof ServerLevel)) break block12;
                мир = (ServerLevel)Level;
                if (this.несу == null) break block13;
            }
            return;
        }
        Set<BlockPos> игроков = BoryaBed.кроватиИгроков(мир);
        HomeMemory.Дом дом = who.дом().дом();
        if (this.где != null) {
            if (!BoryaBed.изголовье(мир, this.где)) {
                if (BoryaBed.заметилПропажу(who, this.где, this.целаВидел)) {
                    this.потерял(who, СЛОМАЛИ, "сломали");
                }
            } else if (!(this.назначена || дом != null && BoryaBed.вДоме(дом, this.где))) {
                this.потерял(who, null, "она не в главном доме");
            } else if (!this.назначена && BoryaBed.кроватейВДоме(мир, дом) < 2) {
                this.потерял(who, null, "кровать в доме одна — твоя");
            }
        }
        if (this.где == null && дом != null && (новая = BoryaBed.выбрать(мир, дом, игроков)) != null) {
            this.где = новая;
            this.назначена = false;
            this.новуюСказать = true;
            this.новуюС = мир.getGameTime();
            McFriend.LOGGER.info("Боря: моя кровать — {} (твоя вторая в доме)", новая.toShortString());
            BoryaBed.записать(who, МОЯ, "вторая в доме");
        }
    }

    public static boolean заметилПропажу(BoryaEntity who, BlockPos где, long целаВидел) {
        double даль = who.getEyePosition().distanceTo(Vec3.atCenterOf((Vec3i)где));
        if (даль <= 2.5) {
            return true;
        }
        return целаВидел >= 0L && who.level().getGameTime() - целаВидел <= 40L && BoryaBed.видитМесто(who, где);
    }

    public void глядеть(BoryaEntity who) {
        ServerLevel мир;
        block7: {
            block6: {
                Level Level = who.level();
                if (!(Level instanceof ServerLevel)) break block6;
                мир = (ServerLevel)Level;
                if (this.где != null && this.несу == null) break block7;
            }
            return;
        }
        if (BoryaBed.изголовье(мир, this.где)) {
            if (BoryaBed.видитМесто(who, this.где)) {
                this.целаВидел = мир.getGameTime();
            }
            return;
        }
        if (BoryaBed.заметилПропажу(who, this.где, this.целаВидел)) {
            this.потерял(who, СЛОМАЛИ, "сломали");
        }
    }

    public static boolean видитМесто(BoryaEntity who, BlockPos где) {
        Vec3 середина = Vec3.atCenterOf((Vec3i)где);
        double даль = who.getEyePosition().distanceTo(середина);
        if (даль <= 2.5) {
            return true;
        }
        return даль <= 16.0 && Sights.передГлазами((Entity)who, середина) && Sights.видноВКлетке((Entity)who, где);
    }

    public void нетНаМесте(BoryaEntity who) {
        ServerLevel мир;
        Level Level;
        if (this.где != null && (Level = who.level()) instanceof ServerLevel && !BoryaBed.изголовье(мир = (ServerLevel)Level, this.где)) {
            this.потерял(who, СЛОМАЛИ, "сломали — пришёл, а её нет");
        }
    }

    private void потерял(BoryaEntity who, String событие, String почему) {
        McFriend.LOGGER.info("Боря: кровать {} больше не моя — {}", this.где.toShortString(), почему);
        if (событие != null) {
            BoryaBed.записать(who, событие, почему);
        }
        if (СЛОМАЛИ.equals(событие) && !who.isSleeping() && Remark.сказать(who, Lines.КРОВАТЬ_СЛОМАЛИ, ГДЕ_БЫЛА)) {
            who.смотретьПокаГоворит(new Vec3((double)this.где.getX() + 0.5, (double)this.где.getY() + 0.3, (double)this.где.getZ() + 0.5), ГДЕ_БЫЛА);
        }
        this.где = null;
        this.назначена = false;
        this.новуюСказать = false;
    }

    public void сказатьПроНовую(BoryaEntity who) {
        if (!this.новуюСказать || this.где == null) {
            return;
        }
        if (this.где.equals(who.getSleepingPos().orElse(null)) || who.level().getGameTime() - this.новуюС > 6000L) {
            this.новуюСказать = false;
            return;
        }
        if (who.isSleeping() || who.вОбмороке() || who.bubble().говорит()) {
            return;
        }
        Task дело = who.tasks().current();
        if (who.злится() || who.fleeing() || дело != null && !(дело instanceof NothingToDo) && !(дело instanceof Sleep) && !"ходить за мной".equals(дело.name())) {
            return;
        }
        if (this.где.distToCenterSqr(who.position()) > 36.0 || who.level().getNearestPlayer((Entity)who, 16.0) == null) {
            return;
        }
        if (Remark.сказать(who, Lines.НОВАЯ_КРОВАТЬ, НОВАЯ, Set.of("сам"))) {
            this.новуюСказать = false;
            who.смотретьПокаГоворит(new Vec3((double)this.где.getX() + 0.5, (double)this.где.getY() + 0.3, (double)this.где.getZ() + 0.5), НОВАЯ);
        }
    }

    private static void записать(BoryaEntity who, String событие, String как) {
        who.diary().write(who.level().getGameTime(), событие, как, "кровать", 1, "кровать");
    }

    static int кроватейВДоме(ServerLevel мир, HomeMemory.Дом дом) {
        Placed поставил = Placed.of(мир);
        return (int)мир.getPoiManager().findAllClosestFirstWithType(тип -> тип.is(PoiTypes.HOME), где -> поставил.есть((BlockPos)где) && BoryaBed.изголовье(мир, где) && BoryaBed.вДоме(дом, где), BlockPos.containing((double)дом.x(), (double)дом.низ(), (double)дом.z()), 48, PoiManager.Occupancy.ANY).count();
    }

    public static Set<BlockPos> кроватиТвои(ServerLevel мир, BoryaEntity who) {
        HashSet<BlockPos> твои = new HashSet<BlockPos>(BoryaBed.кроватиИгроков(мир));
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null) {
            return твои;
        }
        BlockPos своя = who.кровать().где();
        Placed поставил = Placed.of(мир);
        мир.getPoiManager().findAllClosestFirstWithType(тип -> тип.is(PoiTypes.HOME), где -> поставил.есть((BlockPos)где) && BoryaBed.изголовье(мир, где) && BoryaBed.вДоме(дом, где) && !где.equals(своя), BlockPos.containing((double)дом.x(), (double)дом.низ(), (double)дом.z()), 48, PoiManager.Occupancy.ANY).forEach(пара -> твои.add((BlockPos)пара.getSecond()));
        return твои;
    }

    static BlockPos выбрать(ServerLevel мир, HomeMemory.Дом дом, Set<BlockPos> игроков) {
        if (BoryaBed.кроватейВДоме(мир, дом) < 2) {
            return null;
        }
        BlockPos от = null;
        for (BlockPos к : игроков) {
            if (!BoryaBed.вДоме(дом, к)) continue;
            от = к;
            break;
        }
        if (от == null) {
            от = BlockPos.containing((double)дом.x(), (double)дом.низ(), (double)дом.z());
        }
        Placed поставил = Placed.of(мир);
        return мир.getPoiManager().findAllClosestFirstWithType(тип -> тип.is(PoiTypes.HOME), где -> !игроков.contains(где) && поставил.есть((BlockPos)где) && BoryaBed.изголовье(мир, где) && BoryaBed.вДоме(дом, где), от, 48, PoiManager.Occupancy.ANY).map(пара -> (BlockPos)пара.getSecond()).findFirst().orElse(null);
    }

    public BlockPos замена(ServerLevel мир) {
        return мир.getDefaultClockTime() / 24000L == this.ночьЗамены ? this.замена : null;
    }

    public void замена(ServerLevel мир, BlockPos где) {
        this.замена = где.immutable();
        this.ночьЗамены = мир.getDefaultClockTime() / 24000L;
    }

    public void ворчит(BoryaEntity who, ServerLevel мир, String кто) {
        long ночь = мир.getDefaultClockTime() / 24000L;
        if (ночь == this.ночьВорчал) {
            return;
        }
        this.ночьВорчал = ночь;
        McFriend.LOGGER.info("Боря: в моей кровати {} — ворчу, лягу в другую", кто);
        BoryaBed.записать(who, ЗАНЯЛ, кто);
    }

    public static String ктоВней(ServerLevel мир, BlockPos где) {
        for (ServerPlayer игрок : мир.players()) {
            if (!игрок.isSleeping() || !где.equals(игрок.getSleepingPos().orElse(null))) continue;
            return "ты";
        }
        return мир.getEntitiesOfClass(LivingEntity.class, new AABB(где).inflate(1.0), е -> е.isSleeping() && где.equals(е.getSleepingPos().orElse(null))).stream().map(е -> е.getName().getString()).findFirst().orElse(null);
    }

    public static Set<BlockPos> кроватиИгроков(ServerLevel мир) {
        HashSet<BlockPos> все = new HashSet<BlockPos>();
        for (ServerPlayer игрок : мир.getServer().getPlayerList().getPlayers()) {
            ServerPlayer.RespawnConfig cfg = игрок.getRespawnConfig();
            if (cfg == null || cfg.respawnData().dimension() != мир.dimension()) continue;
            все.add(cfg.respawnData().pos());
        }
        return все;
    }

    public static boolean изголовье(ServerLevel мир, BlockPos где) {
        BlockState s = мир.getBlockState(где);
        return s.getBlock() instanceof BedBlock && s.getValue((Property)BedBlock.PART) == BedPart.HEAD;
    }

    public static boolean вДоме(HomeMemory.Дом дом, BlockPos p) {
        if (p.getY() < дом.низ() - 1 || p.getY() > дом.верх()) {
            return false;
        }
        float[] x = дом.углыX();
        float[] z = дом.углыZ();
        int n = x.length;
        double px = (double)p.getX() + 0.5;
        double pz = (double)p.getZ() + 0.5;
        if (n < 3) {
            return false;
        }
        for (int i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            if (!((double)(x[j] - x[i]) * (pz - (double)z[i]) - (double)(z[j] - z[i]) * (px - (double)x[i]) < -1.0E-9)) continue;
            return false;
        }
        return true;
    }

    public static boolean подДождём(ServerLevel мир, BlockPos голова) {
        BlockState s = мир.getBlockState(голова);
        if (!(s.getBlock() instanceof BedBlock)) {
            return false;
        }
        BlockPos ноги = голова.relative(((Direction)s.getValue((Property)BedBlock.FACING)).getOpposite());
        return Weather.падает((Level)мир, голова.above()) == Biome.Precipitation.RAIN || Weather.падает((Level)мир, ноги.above()) == Biome.Precipitation.RAIN;
    }

    public boolean несёт() {
        return this.несу != null;
    }

    public Block несу() {
        return this.несу;
    }

    public BlockPos взялОтсюда() {
        return this.взялОтсюда;
    }

    public BlockPos несуВ() {
        return this.несуВ;
    }

    public Direction несуСмотрит() {
        return this.несуСмотрит;
    }

    public void несуВ(BlockPos голова, Direction смотрит) {
        this.несуВ = голова.immutable();
        this.несуСмотрит = смотрит;
    }

    public boolean можноПеренести(ServerLevel мир) {
        return мир.getDefaultClockTime() / 24000L != this.ночьПереносов || this.переносов < 2;
    }

    public void взял(BoryaEntity who, ServerLevel мир, BlockPos куда, Direction смотрит) {
        if (this.где == null || !BoryaBed.изголовье(мир, this.где)) {
            return;
        }
        BlockPos голова = this.где;
        BlockState s = мир.getBlockState(голова);
        BlockPos ноги = голова.relative(((Direction)s.getValue((Property)BedBlock.FACING)).getOpposite());
        BlockState н = мир.getBlockState(ноги);
        long ночь = мир.getDefaultClockTime() / 24000L;
        if (ночь != this.ночьПереносов) {
            this.ночьПереносов = ночь;
            this.переносов = 0;
        }
        ++this.переносов;
        this.несу = s.getBlock();
        this.взялОтсюда = голова.immutable();
        this.несуВ(куда, смотрит);
        this.где = null;
        this.назначена = false;
        who.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack((ItemLike)this.несу));
        who.setDropChance(EquipmentSlot.OFFHAND, 2.0f);
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        мир.destroyBlock(голова, false, (Entity)who, 512);
        if (н.getBlock() instanceof BedBlock) {
            мир.levelEvent(2001, ноги, Block.getId((BlockState)н));
            if (мир.getBlockState(ноги).getBlock() instanceof BedBlock) {
                мир.removeBlock(ноги, false);
            }
        }
        McFriend.LOGGER.info("Боря: снял кровать {} — несу под навес в {}", голова.toShortString(), куда.toShortString());
    }

    public void поставил(BoryaEntity who, BlockPos голова, String как) {
        this.где = голова.immutable();
        this.назначена = true;
        this.несу = null;
        this.взялОтсюда = null;
        this.несуВ = null;
        this.несуСмотрит = null;
        BoryaBed.изРук(who);
        McFriend.LOGGER.info("Боря: поставил кровать {} — {}", голова.toShortString(), как);
        BoryaBed.записать(who, ПЕРЕНЁС, как);
    }

    public void мокну(BoryaEntity who, String почему) {
        McFriend.LOGGER.info("Боря: сплю под дождём — {}", почему);
        BoryaBed.записать(who, МОКНУ, почему);
    }

    public static void поставить(ServerLevel мир, BoryaEntity who, Block кровать, BlockPos голова, Direction смотрит) {
        BlockState s = (BlockState)кровать.defaultBlockState().setValue((Property)BedBlock.FACING, (Comparable)смотрит);
        BlockPos ноги = голова.relative(смотрит.getOpposite());
        мир.setBlock(ноги, (BlockState)s.setValue((Property)BedBlock.PART, (Comparable)BedPart.FOOT), 3);
        мир.setBlock(голова, (BlockState)s.setValue((Property)BedBlock.PART, (Comparable)BedPart.HEAD), 3);
        SoundType звук = s.getSoundType();
        мир.playSound(null, голова, звук.getPlaceSound(), SoundSource.BLOCKS, (звук.getVolume() + 1.0f) / 2.0f, звук.getPitch() * 0.8f);
        мир.gameEvent((Holder)GameEvent.BLOCK_PLACE, голова, GameEvent.Context.of((Entity)who, (BlockState)s));
    }

    public static Vec3 середина(BlockPos голова, Direction смотрит) {
        return Vec3.atLowerCornerOf((Vec3i)голова).add(0.5 - (double)смотрит.getStepX() * 0.5, 0.5625, 0.5 - (double)смотрит.getStepZ() * 0.5);
    }

    public static boolean никого(ServerLevel мир, BoryaEntity who, BlockPos голова, BlockPos ноги) {
        AABB где = new AABB(голова).minmax(new AABB(ноги));
        return мир.getEntitiesOfClass(LivingEntity.class, где, е -> е != who).isEmpty();
    }

    public void положитьРядом(BoryaEntity who, ServerLevel мир, String почему) {
        if (this.несу == null) {
            return;
        }
        Место место = BoryaBed.местоРядом(who, мир);
        if (место != null) {
            who.swing(InteractionHand.OFF_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            BoryaBed.поставить(мир, who, this.несу, место.голова(), место.смотрит());
            this.поставил(who, место.голова(), "рядом с собой — " + почему);
            return;
        }
        BoryaBed.изРук(who);
        ItemStack осталось = who.stow(new ItemStack((ItemLike)this.несу));
        if (осталось.isEmpty()) {
            McFriend.LOGGER.info("Боря: кровать поставить негде — убрал в мешок, поставлю, как найду место ({})", почему);
        } else {
            who.drop(осталось, false, net.minecraft.util.Prediction.SERVER_ONLY);
            McFriend.LOGGER.info("Боря: кровать поставить негде, мешок полон — бросил под ноги ({})", почему);
        }
        this.несу = null;
        this.взялОтсюда = null;
        this.несуВ = null;
        this.несуСмотрит = null;
    }

    public boolean изМешка(BoryaEntity who, ServerLevel мир) {
        if (this.где != null || this.несу != null || мир.isBrightOutside()) {
            return false;
        }
        int слот = -1;
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            if (!net.donila.friend.item.ItemKinds.bed(who.bag().getItem(i).getItem())) continue;
            слот = i;
            break;
        }
        if (слот < 0) {
            return false;
        }
        Место место = BoryaBed.местоРядом(who, мир);
        if (место == null) {
            return false;
        }
        ItemStack кровать = who.bag().getItem(слот);
        Block какая = net.donila.friend.item.ItemKinds.bedBlock(кровать.getItem());
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        BoryaBed.поставить(мир, who, какая, место.голова(), место.смотрит());
        кровать.shrink(1);
        who.bag().setItem(слот, кровать.isEmpty() ? ItemStack.EMPTY : кровать);
        this.поставил(who, место.голова(), "из мешка");
        return true;
    }

    private static Место местоРядом(BoryaEntity who, ServerLevel мир) {
        BlockPos у = who.blockPosition();
        BlockPos лучшая = null;
        Direction лучшаяСмотрит = null;
        double лучше = Double.MAX_VALUE;
        for (int dy = -1; dy <= 1; ++dy) {
            for (int dx = -4; dx <= 4; ++dx) {
                for (int dz = -4; dz <= 4; ++dz) {
                    BlockPos голова = у.offset(dx, dy, dz);
                    for (Direction смотрит : Direction.Plane.HORIZONTAL) {
                        BlockPos ноги = голова.relative(смотрит.getOpposite());
                        if (!BoryaBed.влезет(мир, голова) || !BoryaBed.влезет(мир, ноги) || !BoryaBed.никого(мир, who, голова, ноги)) continue;
                        boolean сухо = !BoryaBed.подДождёмКлетка(мир, голова) && !BoryaBed.подДождёмКлетка(мир, ноги);
                        double d = голова.distSqr((Vec3i)у);
                        double d2 = сухо ? 10000.0 : 0.0;
                        double даль = d - d2;
                        if (!(даль < лучше)) continue;
                        лучше = даль;
                        лучшая = голова;
                        лучшаяСмотрит = смотрит;
                    }
                }
            }
        }
        return лучшая == null ? null : new Место(лучшая.immutable(), лучшаяСмотрит);
    }

    private static void изРук(BoryaEntity who) {
        if (net.donila.friend.item.ItemKinds.bed(who.getOffhandItem().getItem())) {
            who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        }
    }

    private static boolean влезет(ServerLevel мир, BlockPos к) {
        BlockState s = мир.getBlockState(к);
        BlockPos под = к.below();
        return s.getFluidState().isEmpty() && (s.isAir() || s.canBeReplaced()) && мир.getBlockState(под).isFaceSturdy((BlockGetter)мир, под, Direction.UP);
    }

    private static boolean подДождёмКлетка(ServerLevel мир, BlockPos к) {
        return Weather.падает((Level)мир, к) == Biome.Precipitation.RAIN;
    }

    public void save(CompoundTag tag) {
        if (this.где == null && this.несу == null) {
            return;
        }
        CompoundTag к = new CompoundTag();
        if (this.где != null) {
            к.putLong("где", this.где.asLong());
            к.putBoolean("назначена", this.назначена);
        }
        if (this.несу != null) {
            к.putString("несу", BuiltInRegistries.BLOCK.getKey(this.несу).toString());
            if (this.взялОтсюда != null) {
                к.putLong("откуда", this.взялОтсюда.asLong());
            }
            if (this.несуВ != null && this.несуСмотрит != null) {
                к.putLong("куда", this.несуВ.asLong());
                к.putInt("смотрит", this.несуСмотрит.get2DDataValue());
            }
        }
        tag.put("Кровать", (Tag)к);
    }

    public void load(CompoundTag tag) {
        if (!tag.contains("Кровать")) {
            return;
        }
        CompoundTag к = tag.getCompoundOrEmpty("Кровать");
        this.где = к.contains("где") ? BlockPos.of((long)к.getLongOr("где", 0L)) : null;
        this.назначена = к.getBooleanOr("назначена", false);
        if (к.contains("несу")) {
            Block какая = (Block)BuiltInRegistries.BLOCK.getValue(Identifier.parse((String)к.getStringOr("несу", "")));
            this.несу = какая instanceof BedBlock ? какая : Blocks.BED.red();
            BlockPos blockPos = this.взялОтсюда = к.contains("откуда") ? BlockPos.of((long)к.getLongOr("откуда", 0L)) : null;
            if (к.contains("куда")) {
                this.несуВ = BlockPos.of((long)к.getLongOr("куда", 0L));
                this.несуСмотрит = Direction.from2DDataValue((int)к.getIntOr("смотрит", 0));
            }
        }
    }

    static {
        Diary.класс(МОЯ, Diary.Класс.ВПЕЧАТЛЕНИЯ);
        Diary.класс(ЗАНЯЛ, Diary.Класс.ВПЕЧАТЛЕНИЯ);
        Diary.класс(СЛОМАЛИ, Diary.Класс.ВПЕЧАТЛЕНИЯ);
        Diary.класс(ПЕРЕНЁС, Diary.Класс.ВПЕЧАТЛЕНИЯ);
        Diary.класс(МОКНУ, Diary.Класс.ВПЕЧАТЛЕНИЯ);
    }

    private record Место(BlockPos голова, Direction смотрит) {
    }
}

