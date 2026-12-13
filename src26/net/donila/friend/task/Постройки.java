/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Met;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Теснота;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.InteractionResult;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;

public final class Постройки {
    static final int ДАЛЬ = 10;
    static final double ВНУТРИ = 6.0;
    static final long ПАУТИНА_РАЗ_В = 2400L;
    public static final double ОТ_СПАВНЕРА = 5.0;
    static final int КАНЬОН_ГЛУБЖЕ = 12;
    static final double ОГРОМНАЯ_ВВЕРХ = 10.0;
    static final long ЛАВА_РАЗ_В = 3600L;
    static final double ТЫ_СДВИНУЛСЯ = 0.3;
    static final int ТЫ_СТОИШЬ = 60;
    private final Set<String> сказано = new HashSet<String>();
    private final Map<Long, String> спавнеры = new HashMap<Long, String>();
    private final Set<Long> темницы = new HashSet<Long>();
    private boolean жеодуВидел;
    private long паутинаВ = -4611686018427387904L;
    private long лаваВ = -4611686018427387904L;
    private final Map<Long, BlockPos> вошёл = new HashMap<Long, BlockPos>();
    private final Map<Long, TrialSpawnerState> испытания = new HashMap<Long, TrialSpawnerState>();
    private final Map<Long, VaultState> хранилища = new HashMap<Long, VaultState>();
    private boolean тьма;
    private boolean присев;
    private Обзор обзор = Обзор.ПУСТО;
    private boolean естьВстреча;
    private Vec3 тыБыл;
    private long тыСтоишьС;
    private List<Vec3> линия;
    private double поЛинии;
    private long варденВ = -4611686018427387904L;
    private static final Set<UUID> ТРОНУТЫ = Collections.synchronizedSet(new HashSet());
    static final double ЛАВА_ТЫ_БЛИЖЕ = 8.0;
    static final int ОГРОМНАЯ_ШАР = 12;
    static final double ОГРОМНАЯ_ВОЗДУХА = 0.45;
    static final double У_ЖЕОДЫ = 6.0;
    private static final List<Ждём> ЖДЁМ = new ArrayList<Ждём>();

    public boolean естьВстреча() {
        return this.естьВстреча;
    }

    static StructureStart постройка(ServerLevel мир, BlockPos где, ResourceKey<Structure> какая) {
        StructureStart s = мир.structureManager().getStructureWithPieceAt(где, h -> h.is(какая));
        return s.isValid() ? s : null;
    }

    static StructureStart постройка(ServerLevel мир, BlockPos где, TagKey<Structure> род) {
        StructureStart s = мир.structureManager().getStructureWithPieceAt(где, род);
        return s.isValid() ? s : null;
    }

    static StructurePiece кусок(StructureStart s, BlockPos где) {
        for (StructurePiece p : s.getPieces()) {
            if (!p.getBoundingBox().isInside((Vec3i)где)) continue;
            return p;
        }
        return null;
    }

    static long ключ(StructureStart s) {
        return s.getChunkPos().pack();
    }

    public static boolean вТьме(Entity who) {
        return who.level().getBiome(who.blockPosition()).is(Biomes.DEEP_DARK);
    }

    public static float тише(Entity who) {
        return who instanceof BoryaEntity && Постройки.вТьме(who) ? 0.33333334f : 1.0f;
    }

    public boolean тьма() {
        return this.тьма;
    }

    public boolean присев() {
        return this.присев;
    }

    public void tick(BoryaEntity who) {
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        long сейчас = мир.getGameTime();
        if (who.tickCount % 10 == 0) {
            boolean была = this.тьма;
            this.тьма = Постройки.вТьме((Entity)who);
            if (была != this.тьма) {
                who.applyDefaultSpeed();
                McFriend.LOGGER.info("Боря: {}", (this.тьма ? "вошёл в глубокую тьму" : "вышел из глубокой тьмы"));
            }
            this.следитьЗаТобой(who, сейчас);
            this.отметитьВход(мир, who);
        }
        if (this.тьма) {
            who.eyes().бой(16);
            BlockPos цель = who.цельХода();
            this.присев = цель != null && Vec3.atBottomCenterOf((Vec3i)цель).distanceTo(who.position()) <= 6.0;
        } else {
            this.присев = false;
        }
        this.вестиПоРельсам(who);
        if (who.tickCount % 10 == 0) {
            this.паутина(who, сейчас);
            this.испытанияИХранилища(мир, who);
            this.факел(мир, who);
        }
        if (who.tickCount % 20 != 0) {
            return;
        }
        if (!Теснота.подЗемлёй((Level)мир, who.blockPosition()) || ПодЗемлёй.ты(who) == null) {
            this.обзор = Обзор.ПУСТО;
            this.естьВстреча = false;
            return;
        }
        this.обзор = this.осмотреть(мир, who);
        this.забытьДальнее(who);
        boolean bl = this.естьВстреча = this.встреча(мир, who) != null;
        if (!ПодЗемлёй.свободен(who) || who.bubble().говорит()) {
            return;
        }
        this.сказатьЧтоВидит(мир, who, сейчас);
    }

    private void следитьЗаТобой(BoryaEntity who, long сейчас) {
        Player ты = ПодЗемлёй.ты(who);
        if (ты == null) {
            this.тыБыл = null;
            return;
        }
        if (this.тыБыл == null || ты.position().distanceTo(this.тыБыл) > 0.3) {
            this.тыБыл = ты.position();
            this.тыСтоишьС = сейчас;
        }
    }

    public boolean тыСтоишь(BoryaEntity who) {
        return this.тыБыл != null && who.level().getGameTime() - this.тыСтоишьС >= 60L;
    }

    private void отметитьВход(ServerLevel мир, BoryaEntity who) {
        BlockPos ноги = who.blockPosition();
        for (ResourceKey какая : List.of(BuiltinStructures.STRONGHOLD, BuiltinStructures.ANCIENT_CITY, BuiltinStructures.TRIAL_CHAMBERS)) {
            StructureStart s = Постройки.постройка(мир, ноги, (ResourceKey<Structure>)какая);
            if (s == null) continue;
            this.вошёл.putIfAbsent(Постройки.ключ(s), ноги);
        }
    }

    private boolean внутри(StructureStart s, BoryaEntity who) {
        BlockPos вход = this.вошёл.get(Постройки.ключ(s));
        return вход != null && Vec3.atBottomCenterOf((Vec3i)вход).distanceTo(who.position()) >= 6.0;
    }

    private void забытьДальнее(BoryaEntity who) {
        BlockPos я = who.blockPosition();
        this.вошёл.values().removeIf(где -> где.distSqr((Vec3i)я) > 90000.0);
        this.испытания.keySet().removeIf(к -> BlockPos.of((long)к).distSqr((Vec3i)я) > 4096.0);
        this.хранилища.keySet().removeIf(к -> BlockPos.of((long)к).distSqr((Vec3i)я) > 4096.0);
    }

    private Обзор осмотреть(ServerLevel мир, BoryaEntity who) {
        BlockPos ц = BlockPos.containing((Position)who.getEyePosition());
        ArrayList<BlockPos> спавнеры = new ArrayList<BlockPos>();
        ArrayList<BlockPos> рельсы = new ArrayList<BlockPos>();
        ArrayList<BlockPos> подпорки = new ArrayList<BlockPos>();
        ArrayList<BlockPos> паутина = new ArrayList<BlockPos>();
        ArrayList<BlockPos> полки = new ArrayList<BlockPos>();
        ArrayList<BlockPos> рамки = new ArrayList<BlockPos>();
        ArrayList<BlockPos> крикуны = new ArrayList<BlockPos>();
        ArrayList<BlockPos> испытания = new ArrayList<BlockPos>();
        ArrayList<BlockPos> хранилища = new ArrayList<BlockPos>();
        ArrayList<BlockPos> кристаллы = new ArrayList<BlockPos>();
        ArrayList<BlockPos> аметист = new ArrayList<BlockPos>();
        ArrayList<BlockPos> кости = new ArrayList<BlockPos>();
        ArrayList<BlockPos> обсидиан = new ArrayList<BlockPos>();
        ArrayList<BlockPos> скалк = new ArrayList<BlockPos>();
        ArrayList<BlockPos> мох = new ArrayList<BlockPos>();
        ArrayList<BlockPos> залы = new ArrayList<BlockPos>();
        BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos();
        for (int dx = -10; dx <= 10; ++dx) {
            for (int dy = -10; dy <= 10; ++dy) {
                for (int dz = -10; dz <= 10; ++dz) {
                    ArrayList<BlockPos> куда = null;
                    if (dx * dx + dy * dy + dz * dz > 100) continue;
                    к.set(ц.getX() + dx, ц.getY() + dy, ц.getZ() + dz);
                    BlockState s = мир.getBlockState((BlockPos)к);
                    if (s.isAir()) continue;
                    ArrayList<BlockPos> arrayList = (s.getBlock() == Blocks.SPAWNER) ? спавнеры : (s.getBlock().builtInRegistryHolder().is(BlockTags.RAILS) ? рельсы : (s.getBlock().builtInRegistryHolder().is(BlockTags.WOODEN_FENCES) ? подпорки : ((s.getBlock() == Blocks.COBWEB) ? паутина : ((s.getBlock() == Blocks.BOOKSHELF) ? полки : ((s.getBlock() == Blocks.END_PORTAL_FRAME) ? рамки : ((s.getBlock() == Blocks.SCULK_SHRIEKER) ? крикуны : ((s.getBlock() == Blocks.TRIAL_SPAWNER) ? испытания : ((s.getBlock() == Blocks.VAULT) ? хранилища : (Постройки.кристалл(s) ? кристаллы : ((s.getBlock() == Blocks.AMETHYST_BLOCK) || (s.getBlock() == Blocks.BUDDING_AMETHYST) ? аметист : ((s.getBlock() == Blocks.BONE_BLOCK) ? кости : ((s.getBlock() == Blocks.OBSIDIAN) || (s.getBlock() == Blocks.CRYING_OBSIDIAN) ? обсидиан : ((s.getBlock() == Blocks.SCULK) || (s.getBlock() == Blocks.SCULK_SENSOR) || (s.getBlock() == Blocks.SCULK_CATALYST) || (s.getBlock() == Blocks.SCULK_VEIN) ? скалк : ((s.getBlock() == Blocks.MOSSY_COBBLESTONE) ? мох : (куда = (s.getBlock() == Blocks.DECORATED_POT) || (s.getBlock() == Blocks.COPPER_BULB.waxed().unaffected()) || (s.getBlock() == Blocks.COPPER_BULB.waxed().oxidized()) || (s.getBlock() == Blocks.CHISELED_COPPER.waxed().unaffected()) || (s.getBlock() == Blocks.CHISELED_TUFF) || (s.getBlock() == Blocks.CHISELED_TUFF_BRICKS) ? залы : null)))))))))))))));
                    if (куда == null) continue;
                    куда.add(к.immutable());
                }
            }
        }
        Vec3 глаза = who.getEyePosition();
        Comparator<BlockPos> ближе = Comparator.comparingDouble(р -> Vec3.atCenterOf((Vec3i)р).distanceToSqr(глаза));
        for (List список : List.of(спавнеры, рельсы, подпорки, паутина, полки, рамки, крикуны, испытания, хранилища, кристаллы, аметист, кости, обсидиан, скалк, мох, залы)) {
            список.sort(ближе);
        }
        return new Обзор(спавнеры, рельсы, подпорки, паутина, полки, рамки, крикуны, испытания, хранилища, кристаллы, аметист, кости, обсидиан, скалк, мох, залы);
    }

    public static boolean кристалл(BlockState s) {
        return (s.getBlock() == Blocks.AMETHYST_CLUSTER) || (s.getBlock() == Blocks.LARGE_AMETHYST_BUD) || (s.getBlock() == Blocks.MEDIUM_AMETHYST_BUD) || (s.getBlock() == Blocks.SMALL_AMETHYST_BUD);
    }

    static List<BlockPos> видные(ServerLevel мир, BoryaEntity who, List<BlockPos> что, int n) {
        ArrayList<BlockPos> видно = new ArrayList<BlockPos>();
        Vec3 глаза = who.getEyePosition();
        for (BlockPos р : что) {
            if (!Постройки.видно((Level)мир, (Entity)who, глаза, р)) continue;
            видно.add(р);
            if (видно.size() < n) continue;
            break;
        }
        return видно;
    }

    static boolean видно(Level мир, Entity who, Vec3 глаза, BlockPos к) {
        BlockHitResult удар = мир.clip(new ClipContext(глаза, Vec3.atCenterOf((Vec3i)к), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, who));
        return удар.getType() == HitResult.Type.MISS || удар.getBlockPos().equals(к);
    }

    ПодЗемлёй.Встреча встреча(ServerLevel мир, BoryaEntity who) {
        BlockPos ноги = who.blockPosition();
        Met met = who.met();
        StructureStart город = Постройки.постройка(мир, ноги, (ResourceKey<Structure>)BuiltinStructures.ANCIENT_CITY);
        if (город != null && met.встреч(Lines.ШАХТА_ГОРОД) == 0 && this.внутри(город, who)) {
            return Постройки.первая(Lines.ШАХТА_ГОРОД);
        }
        if (город == null && this.тьма && met.встреч(Lines.ШАХТА_ТЬМА) == 0) {
            return Постройки.первая(Lines.ШАХТА_ТЬМА);
        }
        StructureStart крепость = Постройки.постройка(мир, ноги, (ResourceKey<Structure>)BuiltinStructures.STRONGHOLD);
        if (крепость != null && met.встреч(Lines.ШАХТА_КРЕПОСТЬ) == 0 && this.внутри(крепость, who)) {
            return Постройки.первая(Lines.ШАХТА_КРЕПОСТЬ);
        }
        StructureStart залы = Постройки.постройка(мир, ноги, (ResourceKey<Structure>)BuiltinStructures.TRIAL_CHAMBERS);
        if (залы != null && met.встреч(Lines.ШАХТА_ЗАЛЫ) == 0 && this.внутри(залы, who)) {
            return Постройки.первая(Lines.ШАХТА_ЗАЛЫ);
        }
        StructureStart шахта = Постройки.постройка(мир, ноги, (TagKey<Structure>)StructureTags.MINESHAFT);
        if (шахта != null && met.встреч(Lines.ШАХТА_ЗАБРОШЕННАЯ) == 0 && !this.цели(мир, who, Lines.ШАХТА_ЗАБРОШЕННАЯ).isEmpty()) {
            return Постройки.первая(Lines.ШАХТА_ЗАБРОШЕННАЯ);
        }
        if (met.встреч(Lines.ШАХТА_ТЕМНИЦА) == 0 && this.темницаЧиста(мир, who) != null) {
            return Постройки.первая(Lines.ШАХТА_ТЕМНИЦА);
        }
        if (!this.жеодуВидел && met.встреч(Lines.ШАХТА_ЖЕОДА) == 0 && Постройки.вЖеоде(мир, who) && Постройки.видные(мир, who, Постройки.вместе(this.обзор.кристаллы(), this.обзор.аметист()), 4).size() >= 4) {
            return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, Lines.ШАХТА_ЖЕОДА, "общее", null, Set.of("первый взгляд"), Set.of("первый взгляд"));
        }
        if (met.встреч(Lines.ШАХТА_КОСТИ) == 0 && Постройки.видные(мир, who, this.обзор.кости(), 2).size() >= 2) {
            return Постройки.первая(Lines.ШАХТА_КОСТИ);
        }
        if (met.встреч(Lines.ШАХТА_КАНЬОН) == 0 && Постройки.каньон(мир, who) != null) {
            return Постройки.первая(Lines.ШАХТА_КАНЬОН);
        }
        if (met.встреч(Lines.ШАХТА_ОГРОМНАЯ) == 0 && город == null && !this.тьма && крепость == null && залы == null && Постройки.огромная(мир, who)) {
            return Постройки.первая(Lines.ШАХТА_ОГРОМНАЯ);
        }
        Entity тележка = this.тележка(мир, who);
        if (тележка != null) {
            StructureStart её = Постройки.постройка(мир, тележка.blockPosition(), (TagKey<Structure>)StructureTags.MINESHAFT);
            boolean снова = её != null && this.сказано.contains("m:" + Постройки.ключ(её));
            return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.СТОЯ, Lines.ШАХТА_ТЕЛЕЖКА, "общее", тележка, снова ? Set.of("снова") : Set.of(), Set.of());
        }
        return null;
    }

    private static ПодЗемлёй.Встреча первая(Identifier вид) {
        return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, вид, "общее", null);
    }

    private static List<BlockPos> вместе(List<BlockPos> а, List<BlockPos> б) {
        ArrayList<BlockPos> всё = new ArrayList<BlockPos>(а);
        всё.addAll(б);
        return всё;
    }

    void начато(BoryaEntity who, ПодЗемлёй.Встреча в) {
        Level Level;
        if (Lines.ШАХТА_ТЕЛЕЖКА.equals(в.вид()) && в.моб() != null && (Level = who.level()) instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            this.сказано.add("c:" + String.valueOf(в.моб().getUUID()));
            StructureStart её = Постройки.постройка(мир, в.моб().blockPosition(), (TagKey<Structure>)StructureTags.MINESHAFT);
            if (её != null) {
                this.сказано.add("m:" + Постройки.ключ(её));
            }
        }
    }

    boolean засчитать(BoryaEntity who, Identifier вид) {
        if (Lines.ШАХТА_ЖЕОДА.equals(вид)) {
            this.жеодуВидел = true;
            return true;
        }
        if (Lines.ШАХТА_ГОРОД.equals(вид)) {
            who.met().встретил(Lines.ШАХТА_ТЬМА);
        }
        return false;
    }

    List<Vec3> цели(ServerLevel мир, BoryaEntity who, Identifier вид) {
        List<BlockPos> что;
        if (Lines.ШАХТА_ЗАБРОШЕННАЯ.equals(вид)) {
            List<BlockPos> р = Постройки.видные(мир, who, this.обзор.рельсы(), 2);
            List<BlockPos> п = Постройки.видные(мир, who, this.обзор.подпорки(), 2);
            List<BlockPos> в = Постройки.видные(мир, who, this.обзор.паутина(), 2);
            что = new ArrayList<BlockPos>();
            for (int i = 0; i < 2; ++i) {
                for (List<BlockPos> из : List.of(р, п, в)) {
                    if (i >= из.size()) continue;
                    что.add(из.get(i));
                }
            }
        } else if (Lines.ШАХТА_ЖЕОДА.equals(вид)) {
            что = Постройки.видные(мир, who, Постройки.вместе(this.обзор.кристаллы(), this.обзор.аметист()), 4);
        } else if (Lines.ШАХТА_КОСТИ.equals(вид)) {
            что = Постройки.видные(мир, who, this.обзор.кости(), 4);
        } else if (Lines.ШАХТА_ТЕМНИЦА.equals(вид)) {
            что = Постройки.видные(мир, who, this.обзор.мох(), 4);
        } else if (Lines.ШАХТА_ЗАЛЫ.equals(вид)) {
            что = Постройки.видные(мир, who, Постройки.вместе(this.обзор.залы(), this.обзор.испытания()), 4);
        } else if (Lines.ШАХТА_ГОРОД.equals(вид) || Lines.ШАХТА_ТЬМА.equals(вид)) {
            что = Постройки.видные(мир, who, Постройки.вместе(this.обзор.скалк(), this.обзор.крикуны()), 4);
        } else {
            if (Lines.ШАХТА_КАНЬОН.equals(вид)) {
                BlockPos дно = Постройки.каньон(мир, who);
                return дно == null ? List.of() : List.of(Vec3.atCenterOf((Vec3i)дно));
            }
            return List.of();
        }
        ArrayList<Vec3> точки = new ArrayList<Vec3>();
        for (BlockPos р : что) {
            точки.add(Vec3.atCenterOf((Vec3i)р));
        }
        return List.copyOf(точки);
    }

    List<Vec3> рельсы(ServerLevel мир, BoryaEntity who) {
        ArrayList<Vec3> точки = new ArrayList<Vec3>();
        for (BlockPos р : Постройки.видные(мир, who, this.обзор.рельсы(), 3)) {
            точки.add(Vec3.atBottomCenterOf((Vec3i)р).add(0.0, 0.1, 0.0));
        }
        return точки;
    }

    private Entity тележка(ServerLevel мир, BoryaEntity who) {
        AbstractMinecartContainer ближняя = null;
        double ближе = Double.MAX_VALUE;
        for (AbstractMinecartContainer т2 : мир.getEntitiesOfClass(AbstractMinecartContainer.class, who.getBoundingBox().inflate(12.0), т -> т.isAlive() && т.getType() == net.minecraft.world.entity.EntityTypes.CHEST_MINECART)) {
            double даль = т2.distanceToSqr((Entity)who);
            if (даль >= ближе || даль > 144.0 || т2.getLootTable() == null || ТРОНУТЫ.contains(т2.getUUID()) || this.сказано.contains("c:" + String.valueOf(т2.getUUID())) || !ПодЗемлёй.видноЕго((Level)мир, who, (Entity)т2)) continue;
            ближе = даль;
            ближняя = т2;
        }
        return ближняя;
    }

    private BlockPos темницаЧиста(ServerLevel мир, BoryaEntity who) {
        for (long к : this.темницы) {
            BlockPos где = BlockPos.of((long)к);
            if (где.distSqr((Vec3i)who.blockPosition()) > 100.0 || мир.getBlockState(где).is(Blocks.SPAWNER) || !Постройки.видно((Level)мир, (Entity)who, who.getEyePosition(), где) || !мир.getEntitiesOfClass(Mob.class, new AABB(где).inflate(10.0), м -> м.isAlive() && м instanceof Enemy).isEmpty()) continue;
            return где;
        }
        return null;
    }

    static BlockPos каньон(ServerLevel мир, BoryaEntity who) {
        return who.onGround() ? Постройки.каньон(мир, who.blockPosition()) : null;
    }

    public static BlockPos каньон(ServerLevel мир, BlockPos ноги) {
        BlockPos ближнееДно = Постройки.обрыв(мир, ноги);
        if (ближнееДно == null) {
            return null;
        }
        double sx = 0.0;
        double sz = 0.0;
        double sxx = 0.0;
        double szz = 0.0;
        double sxz = 0.0;
        int n = 0;
        for (int dx = -12; dx <= 12; ++dx) {
            for (int dz = -12; dz <= 12; ++dz) {
                if (dx * dx + dz * dz > 144 || Постройки.дно(мир, ноги.getX() + dx, ноги.getY(), ноги.getZ() + dz) == null) continue;
                ++n;
                sx += (double)dx;
                sz += (double)dz;
                sxx += (double)(dx * dx);
                szz += (double)(dz * dz);
                sxz += (double)(dx * dz);
            }
        }
        if (n < 12) {
            return null;
        }
        double mx = sx / (double)n;
        double mz = sz / (double)n;
        double a = sxx / (double)n - mx * mx;
        double c = szz / (double)n - mz * mz;
        double b = sxz / (double)n - mx * mz;
        double след = a + c;
        double корень = Math.sqrt(Math.max(0.0, (a - c) * (a - c) / 4.0 + b * b));
        double l1 = след / 2.0 + корень;
        double l2 = след / 2.0 - корень;
        if (l2 > 9.0 || l1 < 4.0 * Math.max(l2, 0.25)) {
            return null;
        }
        return ближнееДно;
    }

    public static BlockPos обрыв(ServerLevel мир, BlockPos ноги) {
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                BlockPos дно = Постройки.дно(мир, ноги.getX() + dx, ноги.getY(), ноги.getZ() + dz);
                if (дно == null) continue;
                return дно;
            }
        }
        return null;
    }

    static BlockPos дно(ServerLevel мир, int x, int y, int z) {
        BlockState s;
        int пусто;
        BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos(x, y - 1, z);
        for (пусто = 0; пусто < 64 && к.getY() > мир.getMinY() && (s = мир.getBlockState((BlockPos)к)).getCollisionShape((BlockGetter)мир, (BlockPos)к).isEmpty() && s.getFluidState().isEmpty(); ++пусто) {
            к.move(0, -1, 0);
        }
        return пусто >= 12 ? к.immutable() : null;
    }

    private static BlockPos лаваВнизу(ServerLevel мир, BoryaEntity who) {
        return Постройки.лаваВнизу(мир, who.blockPosition(), who.getEyePosition(), (Entity)who);
    }

    private static BlockPos лаваВнизу(ServerLevel мир, BlockPos ноги, Vec3 глаза, Entity кто) {
        for (int dx = -6; dx <= 6; ++dx) {
            for (int dz = -6; dz <= 6; ++dz) {
                Vec3 верх;
                BlockPos дно = Постройки.дно(мир, ноги.getX() + dx, ноги.getY(), ноги.getZ() + dz);
                if (дно == null || !мир.getFluidState(дно).is(FluidTags.LAVA) || мир.clip(new ClipContext(глаза, верх = Vec3.atCenterOf((Vec3i)дно).add(0.0, 0.6, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, кто)).getType() != HitResult.Type.MISS) continue;
                return дно;
            }
        }
        return null;
    }

    static boolean огромная(ServerLevel мир, BoryaEntity who) {
        return Постройки.огромная(мир, who.getEyePosition(), (Entity)who);
    }

    public static boolean огромная(ServerLevel мир, Vec3 глаза, Entity who) {
        Vec3 Vec3 = new Vec3(0.0, 1.0, 0.0);
        if (Постройки.луч(мир, who, глаза, Vec3, 40.0) < 10.0) {
            return false;
        }
        BlockPos ц = BlockPos.containing((Position)глаза);
        BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos();
        int всего = 0;
        int воздуха = 0;
        int r = 12;
        for (int dx = -r; dx <= r; dx += 2) {
            for (int dy = -r; dy <= r; dy += 2) {
                for (int dz = -r; dz <= r; dz += 2) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    ++всего;
                    к.set(ц.getX() + dx, ц.getY() + dy, ц.getZ() + dz);
                    if (!мир.getBlockState((BlockPos)к).isAir()) continue;
                    ++воздуха;
                }
            }
        }
        return (double)воздуха >= (double)всего * 0.45;
    }

    private static double луч(ServerLevel мир, Entity who, Vec3 от, Vec3 куда, double даль) {
        BlockHitResult удар = мир.clip(new ClipContext(от, от.add(куда.scale(даль)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, who == null ? CollisionContext.empty() : CollisionContext.of((Entity)who)));
        return удар.getType() == HitResult.Type.MISS ? даль : удар.getLocation().distanceTo(от);
    }

    private void сказатьЧтоВидит(ServerLevel мир, BoryaEntity who, long сейчас) {
        Object крикун;
        BlockPos первая;
        StructureStart её;
        String ключ;
        List<BlockPos> рамки;
        StructurePiece кусок;
        StructureStart крепость;
        List<Vec3> линия;
        for (BlockPos где : Постройки.видные(мир, who, this.обзор.спавнеры(), 3)) {
            String чей = Постройки.чейСпавнер((Level)мир, где);
            this.спавнеры.putIfAbsent(где.asLong(), чей == null ? "" : чей);
            if (Постройки.темничный(чей) && Постройки.постройка(мир, где, (TagKey<Structure>)StructureTags.MINESHAFT) == null && Постройки.постройка(мир, где, (ResourceKey<Structure>)BuiltinStructures.STRONGHOLD) == null && Постройки.постройка(мир, где, (ResourceKey<Structure>)BuiltinStructures.TRIAL_CHAMBERS) == null) {
                this.темницы.add(где.asLong());
            }
            if (!this.сказано.add("s:" + где.asLong()) || !this.проСпавнер(who, где, чей)) continue;
            return;
        }
        StructureStart шахта = Постройки.постройка(мир, who.blockPosition(), (TagKey<Structure>)StructureTags.MINESHAFT);
        if (шахта != null && who.met().встреч(Lines.ШАХТА_ЗАБРОШЕННАЯ) > 0 && !this.сказано.contains("r:" + Постройки.ключ(шахта)) && (линия = this.линияРельсов(мир, who)).size() >= 4) {
            this.линия = линия;
            this.поЛинии = 0.0;
            who.смотретьПокаГоворит(линия.get(0), this);
            if (Remark.сказать(who, Lines.ШАХТА_РЕЛЬСЫ, this)) {
                this.сказано.add("r:" + Постройки.ключ(шахта));
                McFriend.LOGGER.info("Боря: рельсы — гляжу вдоль, {} точек, от {}", линия.size(), BlockPos.containing((Position)((Position)линия.get(0))).toShortString());
                return;
            }
            this.линия = null;
        }
        if ((крепость = Постройки.постройка(мир, who.blockPosition(), (ResourceKey<Structure>)BuiltinStructures.STRONGHOLD)) != null && (кусок = Постройки.кусок(крепость, who.blockPosition())) != null && кусок.getType() == StructurePieceType.STRONGHOLD_LIBRARY) {
            String ключ2 = "l:" + кусок.getBoundingBox().getCenter().asLong();
            List<BlockPos> полки = Постройки.видные(мир, who, this.обзор.полки(), 5);
            if (полки.size() >= 5 && !this.сказано.contains(ключ2)) {
                who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)((Vec3i)полки.get(0))), this);
                if (Remark.сказать(who, Lines.ШАХТА_БИБЛИОТЕКА, this)) {
                    this.сказано.add(ключ2);
                    return;
                }
            }
        }
        if ((рамки = Постройки.видные(мир, who, this.обзор.рамки(), 12)).size() >= 2 && !this.сказано.contains(ключ = "f:" + ((её = Постройки.постройка(мир, первая = рамки.get(0), (ResourceKey<Structure>)BuiltinStructures.STRONGHOLD)) != null ? Постройки.ключ(её) : первая.asLong()))) {
            who.смотретьПокаГоворит(Постройки.середина(рамки), this);
            if (Remark.сказать(who, Lines.ШАХТА_РАМКА, this)) {
                this.сказано.add(ключ);
                return;
            }
        }
        List<BlockPos> крикуныВидимые = Постройки.видные(мир, who, this.обзор.крикуны(), 1);
        if (who.met().встреч(Lines.ШАХТА_КРИКУН) == 0 && !крикуныВидимые.isEmpty()) {
            who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)крикуныВидимые.get(0)), this);
            if (Remark.сказать(who, Lines.ШАХТА_КРИКУН, this)) {
                who.met().встретил(Lines.ШАХТА_КРИКУН);
                return;
            }
        }
        for (BlockPos камень : Постройки.видные(мир, who, this.обзор.обсидиан(), 3)) {
            StructureStart портал = Постройки.постройка(мир, камень, (TagKey<Structure>)StructureTags.RUINED_PORTAL);
            if (портал == null || this.сказано.contains("p:" + Постройки.ключ(портал))) continue;
            who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)камень), this);
            if (!Remark.сказать(who, Lines.ШАХТА_РАЗРУШЕННЫЙ_ПОРТАЛ, this)) continue;
            this.сказано.add("p:" + Постройки.ключ(портал));
            return;
        }
        Player тыЛава = ПодЗемлёй.ты(who);
        if (сейчас - this.лаваВ >= 3600L && тыЛава != null && (double)тыЛава.distanceTo((Entity)who) <= 8.0 && тыЛава.onGround() && Постройки.обрыв(мир, тыЛава.blockPosition()) != null) {
            BlockPos лава = Постройки.лаваВнизу(мир, тыЛава.blockPosition(), тыЛава.getEyePosition(), (Entity)тыЛава);
            if (лава == null) {
                лава = Постройки.лаваВнизу(мир, who.blockPosition(), who.getEyePosition(), (Entity)who);
            }
            if (лава != null) {
                who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)лава), this);
                if (Remark.сказать(who, Lines.ШАХТА_КАНЬОН_ЛАВА, this)) {
                    this.лаваВ = сейчас;
                }
            }
        }
    }

    private static Vec3 середина(List<BlockPos> что) {
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;
        for (BlockPos р : что) {
            x += (double)р.getX() + 0.5;
            y += (double)р.getY() + 0.5;
            z += (double)р.getZ() + 0.5;
        }
        return new Vec3(x / (double)что.size(), y / (double)что.size(), z / (double)что.size());
    }

    public static String чейСпавнер(Level мир, BlockPos где) {
        BlockEntity blockEntity = мир.getBlockEntity(где);
        if (!(blockEntity instanceof SpawnerBlockEntity)) {
            return null;
        }
        SpawnerBlockEntity с = (SpawnerBlockEntity)blockEntity;
        return Постройки.чей(с);
    }

    static String чей(SpawnerBlockEntity с) {
        net.minecraft.world.level.storage.TagValueOutput вывод = net.minecraft.world.level.storage.TagValueOutput.createWithContext((net.minecraft.util.ProblemReporter)net.minecraft.util.ProblemReporter.DISCARDING, (net.minecraft.core.HolderLookup.Provider)((net.minecraft.world.level.Level)с.getLevel()).registryAccess()); с.getSpawner().save((net.minecraft.world.level.storage.ValueOutput)вывод); CompoundTag т = вывод.buildResult();
        String id = т.getCompoundOrEmpty("SpawnData").getCompoundOrEmpty("entity").getStringOr("id", "");
        return id.isEmpty() ? null : id;
    }

    static boolean темничный(String чей) {
        return "minecraft:zombie".equals(чей) || "minecraft:skeleton".equals(чей) || "minecraft:spider".equals(чей);
    }

    private boolean проСпавнер(BoryaEntity who, BlockPos где, String чей) {
        String string;
        if (чей == null) {
            string = null;
        } else {
            switch (чей) {
                case "minecraft:zombie": {
                    string = "зомби";
                    break;
                }
                case "minecraft:skeleton": {
                    string = "скелет";
                    break;
                }
                case "minecraft:spider": {
                    string = "паук";
                    break;
                }
                default: {
                    string = null;
                }
            }
        }
        String метка = string;
        who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)где), this);
        boolean сказал = "minecraft:cave_spider".equals(чей) ? Remark.сказать(who, Lines.ШАХТА_СПАВНЕР_ПАУКОВ, this) : метка != null && Remark.сказать(who, Lines.ШАХТА_СПАВНЕР, this, Set.of(метка), Set.of(метка));
        McFriend.LOGGER.info("Боря: спавнер {} ({}) — {}", new Object[]{где.toShortString(), чей, сказал ? "сказал" : "фраз нет, молчу"});
        return сказал;
    }

    private void факел(ServerLevel мир, BoryaEntity who) {
        if (who.met().встреч(Lines.ШАХТА_ФАКЕЛ) > 0 || ПодЗемлёй.ты(who) == null) {
            return;
        }
        BlockPos лезут = this.лезут(мир, who);
        if (лезут == null) {
            return;
        }
        who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)лезут), this);
        if (Remark.сказать(who, Lines.ШАХТА_ФАКЕЛ, this)) {
            who.met().встретил(Lines.ШАХТА_ФАКЕЛ);
            McFriend.LOGGER.info("Боря: из спавнера {} лезут — про факел", лезут.toShortString());
        }
    }

    private BlockPos лезут(ServerLevel мир, BoryaEntity who) {
        for (Map.Entry<Long, String> е : this.спавнеры.entrySet()) {
            BlockPos где = BlockPos.of((long)е.getKey());
            if (где.distSqr((Vec3i)who.blockPosition()) > 256.0 || !мир.getBlockState(где).is(Blocks.SPAWNER) || мир.getEntitiesOfClass(Mob.class, new AABB(где).inflate(4.0), м -> м.isAlive() && м instanceof Enemy && м.tickCount < 60).isEmpty()) continue;
            return где;
        }
        return null;
    }

    private List<Vec3> линияРельсов(ServerLevel мир, BoryaEntity who) {
        List<BlockPos> видно = Постройки.видные(мир, who, this.обзор.рельсы(), 1);
        if (видно.isEmpty()) {
            return List.of();
        }
        ArrayList<BlockPos> путь = new ArrayList<BlockPos>();
        HashSet<BlockPos> было = new HashSet<BlockPos>();
        BlockPos сейчас = видно.get(0);
        Vec3 глаза = who.getEyePosition();
        while (сейчас != null && путь.size() < 16) {
            путь.add(сейчас);
            было.add(сейчас);
            BlockPos дальше = null;
            double дальшеОт = -1.0;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                for (int dy = -1; dy <= 1; ++dy) {
                    double от;
                    BlockPos р = сейчас.relative(d).above(dy);
                    if (было.contains(р) || !мир.getBlockState(р).is(BlockTags.RAILS) || !Постройки.видно((Level)мир, (Entity)who, глаза, р) || !((от = Vec3.atCenterOf((Vec3i)р).distanceToSqr(глаза)) > дальшеОт)) continue;
                    дальшеОт = от;
                    дальше = р;
                }
            }
            сейчас = дальше;
        }
        ArrayList<Vec3> точки = new ArrayList<Vec3>();
        for (BlockPos р : путь) {
            точки.add(Vec3.atBottomCenterOf((Vec3i)р).add(0.0, 0.1, 0.0));
        }
        return точки;
    }

    private void вестиПоРельсам(BoryaEntity who) {
        if (this.линия == null) {
            return;
        }
        if (!who.bubble().моя(this) && who.bubble().чья() != this) {
            this.линия = null;
            return;
        }
        if (who.bubble().чья() != this) {
            return;
        }
        this.поЛинии += 0.125;
        int n = this.линия.size();
        double круг = (double)(n - 1) * 2.0;
        double т = this.поЛинии % круг;
        double где = т <= (double)(n - 1) ? т : круг - т;
        int i = (int)Math.floor(где);
        Vec3 а = this.линия.get(Math.min(i, n - 1));
        Vec3 б = this.линия.get(Math.min(i + 1, n - 1));
        who.смотретьДальше(а.lerp(б, где - (double)i), this);
    }

    private void паутина(BoryaEntity who, long сейчас) {
        if (сейчас - this.паутинаВ < 2400L || ПодЗемлёй.ты(who) == null) {
            return;
        }
        BlockPos ноги = who.blockPosition();
        if (!who.level().getBlockState(ноги).is(Blocks.COBWEB) && !who.level().getBlockState(ноги.above()).is(Blocks.COBWEB)) {
            return;
        }
        if (Remark.сказать(who, Lines.ШАХТА_ПАУТИНА, this)) {
            this.паутинаВ = сейчас;
            McFriend.LOGGER.info("Боря: застрял в паутине");
        }
    }

    private void испытанияИХранилища(ServerLevel мир, BoryaEntity who) {
        TrialSpawnerState было;
        TrialSpawnerState стало;
        BlockState s;
        if (ПодЗемлёй.ты(who) == null) {
            return;
        }
        for (BlockPos где : this.обзор.испытания()) {
            s = мир.getBlockState(где);
            if (!(s.getBlock() == Blocks.TRIAL_SPAWNER)) continue;
            стало = (TrialSpawnerState)s.getValue((Property)TrialSpawnerBlock.STATE);
            было = this.испытания.put(где.asLong(), стало);
            if (было == стало || стало != TrialSpawnerState.ACTIVE) continue;
            who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)где), this);
            Remark.сказать(who, Lines.ШАХТА_ИСПЫТАНИЕ, this);
            McFriend.LOGGER.info("Боря: испытательный спавнер {} ожил", где.toShortString());
            return;
        }
        for (BlockPos где : this.обзор.хранилища()) {
            s = мир.getBlockState(где);
            if (!(s.getBlock() == Blocks.VAULT)) continue;
            VaultState сталоV = s.getValue(VaultBlock.STATE);
            VaultState былоВ = this.хранилища.put(где.asLong(), сталоV);
            if (былоВ == null || былоВ == сталоV || сталоV != VaultState.UNLOCKING) continue;
            who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)где), this);
            Remark.сказать(who, Lines.ШАХТА_ХРАНИЛИЩЕ, this);
            McFriend.LOGGER.info("Боря: хранилище {} открылось ключом", где.toShortString());
            return;
        }
    }

    public boolean звенеть(BoryaEntity who) {
        if (!this.жеодуВидел || who.met().встреч(Lines.ШАХТА_ЖЕОДА) > 0 || !who.onGround()) {
            return false;
        }
        BlockState под = who.level().getBlockState(who.blockPosition().below());
        return (под.getBlock() == Blocks.AMETHYST_BLOCK) || (под.getBlock() == Blocks.BUDDING_AMETHYST);
    }

    public boolean играть(BoryaEntity who) {
        ServerLevel мир;
        Level Level;
        return who.met().встреч(Lines.ШАХТА_ЖЕОДА) > 0 && this.тыУЖеоды(who) && !this.обзор.кристаллы().isEmpty() && (Level = who.level()) instanceof ServerLevel && !Постройки.видные(мир = (ServerLevel)Level, who, this.обзор.кристаллы(), 1).isEmpty();
    }

    public boolean тыУЖеоды(BoryaEntity who) {
        Player ты = ПодЗемлёй.ты(who);
        if (ты == null) {
            return false;
        }
        for (List<BlockPos> что : List.of(this.обзор.кристаллы(), this.обзор.аметист())) {
            for (BlockPos к : что) {
                if (!(Vec3.atCenterOf((Vec3i)к).distanceTo(ты.position()) <= 6.0)) continue;
                return true;
            }
        }
        return false;
    }

    static boolean вЖеоде(ServerLevel мир, BoryaEntity who) {
        BlockPos ноги = who.blockPosition();
        if (Постройки.блокЖеоды(мир.getBlockState(ноги.below())) || Постройки.блокЖеоды(мир.getBlockState(ноги))) {
            return true;
        }
        BlockPos голова = ноги.above();
        int стен = 0;
        block0: for (Direction d : Direction.values()) {
            for (int i = 1; i <= 5; ++i) {
                BlockState s = мир.getBlockState(голова.relative(d, i));
                if (s.isAir()) continue;
                if (!Постройки.блокЖеоды(s)) continue block0;
                ++стен;
                continue block0;
            }
        }
        return стен >= 4;
    }

    static boolean блокЖеоды(BlockState s) {
        return (s.getBlock() == Blocks.AMETHYST_BLOCK) || (s.getBlock() == Blocks.BUDDING_AMETHYST) || (s.getBlock() == Blocks.CALCITE) || (s.getBlock() == Blocks.SMOOTH_BASALT) || Постройки.кристалл(s);
    }

    public List<BlockPos> кристаллы(BoryaEntity who) {
        List<BlockPos> list;
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            list = Постройки.видные(мир, who, this.обзор.кристаллы(), 6);
        } else {
            list = List.of();
        }
        return list;
    }

    public List<BlockPos> аметист() {
        return this.обзор.аметист();
    }

    public static boolean заметил(BoryaEntity who, Mob м, Object чья) {
        Identifier вид = null;
        Object object = м instanceof Slime && !(м instanceof MagmaCube) ? Lines.ШАХТА_СЛИЗЕНЬ : (м.getType() == net.minecraft.world.entity.EntityTypes.BREEZE ? Lines.ШАХТА_БРИЗ : (вид = м.getType() == net.minecraft.world.entity.EntityTypes.WARDEN ? Lines.ШАХТА_ВАРДЕН : null));
        if (вид == null) {
            return false;
        }
        long сейчас = who.level().getGameTime();
        if (Lines.ШАХТА_ВАРДЕН.equals(вид)) {
            if (сейчас - who.постройки().варденВ >= 200L && Remark.сказать(who, вид, чья)) {
                who.постройки().варденВ = сейчас;
                McFriend.LOGGER.info("Боря: Варден — «уходим»");
            }
            who.подЗемлёй().сказалПро(м);
            return true;
        }
        if (who.met().встреч(вид) > 0) {
            return false;
        }
        if (Remark.сказать(who, вид, null)) {
            who.met().встретил(вид);
            who.подЗемлёй().сказалПро(м);
            McFriend.LOGGER.info("Боря: {} впервые", вид.getPath());
            return true;
        }
        return false;
    }

    void спавнерСломан(BoryaEntity who, BlockPos где, String чей) {
        this.спавнеры.remove(где.asLong());
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            if (Постройки.темничный(чей) && Постройки.постройка(мир, где, (TagKey<Structure>)StructureTags.MINESHAFT) == null && Постройки.постройка(мир, где, (ResourceKey<Structure>)BuiltinStructures.STRONGHOLD) == null) {
                this.темницы.add(где.asLong());
            }
        }
        if (ПодЗемлёй.ты(who) != null && Remark.сказать(who, Lines.ШАХТА_СПАВНЕР_СЛОМАН, this)) {
            McFriend.LOGGER.info("Боря: ты сломал спавнер {} ({}) — рад", где.toShortString(), чей);
        }
    }

    void чешуйница(BoryaEntity who) {
        if (who.met().встреч(Lines.ШАХТА_ЧЕШУЙНИЦА) == 0 && ПодЗемлёй.ты(who) != null && Remark.сказать(who, Lines.ШАХТА_ЧЕШУЙНИЦА, this)) {
            who.met().встретил(Lines.ШАХТА_ЧЕШУЙНИЦА);
            McFriend.LOGGER.info("Боря: чешуйница из камня в крепости");
        }
    }

    void портал(BoryaEntity who, boolean край, BlockPos где) {
        boolean дом;
        if (ПодЗемлёй.ты(who) == null) {
            return;
        }
        who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)где), this);
        boolean bl = дом = who.дом().дом() != null;
        boolean сказал = край ? Remark.сказать(who, Lines.ШАХТА_ПОРТАЛ_КРАЙ, this, дом ? Set.of("дом") : Set.of()) : Remark.сказать(who, Lines.ШАХТА_ПОРТАЛ_АД, this);
        McFriend.LOGGER.info("Боря: портал {} открылся у {} — {}", new Object[]{край ? "в Край" : "в ад", где.toShortString(), сказал ? "сказал" : "не сказал"});
    }

    public static void подключить() {
        PlayerBlockBreakEvents.AFTER.register((мир, ты, где, что, блок) -> {
            ServerLevel сервер;
            block10: {
                block9: {
                    if (!(мир instanceof ServerLevel)) break block9;
                    сервер = (ServerLevel)мир;
                    if (!ты.isSpectator()) break block10;
                }
                return;
            }
            if (что.is(Blocks.SPAWNER)) {
                String string;
                if (блок instanceof SpawnerBlockEntity) {
                    SpawnerBlockEntity с = (SpawnerBlockEntity)блок;
                    string = Постройки.чей(с);
                } else {
                    string = null;
                }
                String чей = string;
                for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, new AABB(где).inflate(24.0), entity -> !entity.isSpectator())) {
                    боря.постройки().спавнерСломан(боря, где, чей);
                }
            }
            if (что.getBlock() instanceof InfestedBlock && Постройки.постройка(сервер, где, (ResourceKey<Structure>)BuiltinStructures.STRONGHOLD) != null) {
                for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, new AABB(где).inflate(16.0), entity -> !entity.isSpectator())) {
                    боря.постройки().чешуйница(боря);
                }
            }
        });
        UseBlockCallback.EVENT.register((ты, мир, рука, удар) -> {
            ServerLevel сервер;
            block7: {
                block6: {
                    if (мир.isClientSide() || !(мир instanceof ServerLevel)) break block6;
                    сервер = (ServerLevel)мир;
                    if (!ты.isSpectator()) break block7;
                }
                return InteractionResult.PASS;
            }
            ItemStack вРуке = ты.getItemInHand(рука);
            BlockPos где = удар.getBlockPos();
            BlockState s = мир.getBlockState(где);
            if ((s.getBlock() == Blocks.END_PORTAL_FRAME) && (вРуке.getItem() == Items.ENDER_EYE) && !((Boolean)s.getValue((Property)EndPortalFrameBlock.HAS_EYE)).booleanValue()) {
                ЖДЁМ.add(new Ждём(сервер, где, true, сервер.getGameTime() + 5L));
            } else if ((вРуке.getItem() == Items.FLINT_AND_STEEL) || (вРуке.getItem() == Items.FIRE_CHARGE)) {
                ЖДЁМ.add(new Ждём(сервер, где.relative(удар.getDirection()), false, сервер.getGameTime() + 5L));
            }
            return InteractionResult.PASS;
        });
        UseEntityCallback.EVENT.register((ты, мир, рука, кто, удар) -> {
            if (!мир.isClientSide() && кто.getType() == net.minecraft.world.entity.EntityTypes.CHEST_MINECART) {
                ТРОНУТЫ.add(кто.getUUID());
            }
            return InteractionResult.PASS;
        });
        AttackEntityCallback.EVENT.register((ты, мир, рука, кто, удар) -> {
            if (!мир.isClientSide() && кто.getType() == net.minecraft.world.entity.EntityTypes.CHEST_MINECART) {
                ТРОНУТЫ.add(кто.getUUID());
            }
            return InteractionResult.PASS;
        });
        ServerTickEvents.END_SERVER_TICK.register(сервер -> {
            if (ЖДЁМ.isEmpty()) {
                return;
            }
            for (Ждём ж : List.copyOf(ЖДЁМ)) {
                BlockPos портал = Постройки.найтиПортал(ж.мир(), ж.где(), ж.край());
                if (портал != null) {
                    ЖДЁМ.remove(ж);
                    for (BoryaEntity боря : ж.мир().getEntitiesOfClass(BoryaEntity.class, new AABB(портал).inflate(32.0), entity -> !entity.isSpectator())) {
                        боря.постройки().портал(боря, ж.край(), портал);
                    }
                    continue;
                }
                if (ж.мир().getGameTime() <= ж.до()) continue;
                ЖДЁМ.remove(ж);
            }
        });
    }

    private static BlockPos найтиПортал(ServerLevel мир, BlockPos где, boolean край) {
        int r = край ? 3 : 2;
        for (BlockPos р : BlockPos.betweenClosed((BlockPos)где.offset(-r, -r, -r), (BlockPos)где.offset(r, r, r))) {
            BlockState s = мир.getBlockState(р);
            if (!(край ? (s.getBlock() == Blocks.END_PORTAL) : (s.getBlock() == Blocks.NETHER_PORTAL))) continue;
            return р.immutable();
        }
        return null;
    }

    public static boolean уСпавнера(BoryaEntity who, BlockPos место) {
        for (long к : who.постройки().спавнеры.keySet()) {
            BlockPos где = BlockPos.of((long)к);
            if (!(Vec3.atCenterOf((Vec3i)где).distanceTo(Vec3.atBottomCenterOf((Vec3i)место)) < 5.0) || !who.level().getBlockState(где).is(Blocks.SPAWNER)) continue;
            return true;
        }
        return false;
    }

    public void save(CompoundTag tag) {
        CompoundTag моё = new CompoundTag();
        ListTag сказано = new ListTag();
        for (String с : this.сказано) {
            сказано.add(StringTag.valueOf((String)с));
        }
        моё.put("сказано", (Tag)сказано);
        ListTag спавнеры = new ListTag();
        for (Map.Entry<Long, String> е : this.спавнеры.entrySet()) {
            CompoundTag с = new CompoundTag();
            с.putLong("где", е.getKey().longValue());
            с.putString("чей", е.getValue());
            спавнеры.add(с);
        }
        моё.put("спавнеры", (Tag)спавнеры);
        моё.putLongArray("темницы", this.темницы.stream().mapToLong(Long::longValue).toArray());
        моё.putBoolean("жеодуВидел", this.жеодуВидел);
        tag.put("mcfriend_постройки", (Tag)моё);
    }

    public void load(CompoundTag tag) {
        if (!tag.contains("mcfriend_постройки")) {
            return;
        }
        CompoundTag моё = tag.getCompoundOrEmpty("mcfriend_постройки");
        this.сказано.clear();
        for (Tag с : моё.getListOrEmpty("сказано")) {
            this.сказано.add(с.asString().orElse(""));
        }
        this.спавнеры.clear();
        for (Tag т : моё.getListOrEmpty("спавнеры")) {
            CompoundTag с = (CompoundTag)т;
            this.спавнеры.put(с.getLongOr("где", 0L), с.getStringOr("чей", ""));
        }
        this.темницы.clear();
        for (long к : моё.getLongArray("темницы").orElse(new long[0])) {
            this.темницы.add(к);
        }
        this.жеодуВидел = моё.getBooleanOr("жеодуВидел", false);
    }

    public void забыть() {
        this.сказано.clear();
        this.спавнеры.clear();
        this.темницы.clear();
        this.жеодуВидел = false;
        this.вошёл.clear();
        this.паутинаВ = -4611686018427387904L;
        this.лаваВ = -4611686018427387904L;
        this.варденВ = -4611686018427387904L;
    }

    public String обзорСтрокой() {
        Обзор о = this.обзор;
        return "спавнеров " + о.спавнеры().size() + ", рельсов " + о.рельсы().size() + ", подпорок " + о.подпорки().size() + ", паутины " + о.паутина().size() + ", полок " + о.полки().size() + ", рамок " + о.рамки().size() + ", крикунов " + о.крикуны().size() + ", кристаллов " + о.кристаллы().size() + ", аметиста " + о.аметист().size() + ", костей " + о.кости().size() + ", обсидиана " + о.обсидиан().size() + ", скалка " + о.скалк().size() + (this.тьма ? ", тьма" : "");
    }

    record Обзор(List<BlockPos> спавнеры, List<BlockPos> рельсы, List<BlockPos> подпорки, List<BlockPos> паутина, List<BlockPos> полки, List<BlockPos> рамки, List<BlockPos> крикуны, List<BlockPos> испытания, List<BlockPos> хранилища, List<BlockPos> кристаллы, List<BlockPos> аметист, List<BlockPos> кости, List<BlockPos> обсидиан, List<BlockPos> скалк, List<BlockPos> мох, List<BlockPos> залы) {
        static final Обзор ПУСТО = new Обзор(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }

    private record Ждём(ServerLevel мир, BlockPos где, boolean край, long до) {
    }
}

