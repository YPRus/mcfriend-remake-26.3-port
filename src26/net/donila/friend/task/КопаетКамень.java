/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЗапасБлоков;
import net.donila.friend.task.ЗапасДерева;
import net.donila.friend.task.Кирка;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;

public final class КопаетКамень
implements Task {
    static final int RANK = 1;
    static final int ДО_КАМНЯ = 8;
    static final int ВБОК = 10;
    static final double ИСКАТЬ_ДО = 64.0;
    static final int ДОЙТИ = 1200;
    static final int БЕЗ_ТОЛКУ = 600;
    static final double ИДУ_ОТОШЁЛ = 1.5;
    static final int РЯДОМ_СКАЗАТЬ_СНОВА = 600;
    static final int ВБОК_РЯДОМ = 8;
    static final int МЕСТ_ИСКАТЬ = 150;
    static final double ЗАПАС_ОТ_ДОМА = 3.0;
    static final double ТЫ_УШЁЛ = 8.0;
    public static BiConsumer<BlockPos, BlockState> копнул;
    private Шаг шаг;
    private boolean кончил;
    private Player ты;
    private BlockPos верх;
    private Direction куда;
    private int ступеней;
    private final List<BlockPos> клетки = new ArrayList<BlockPos>();
    private Set<Long> свои = new HashSet<Long>();
    private String почемуНет = "";
    private final List<BlockPos> стоять = new ArrayList<BlockPos>();
    private int номер;
    private BlockPos цель;
    private BlockPos стать;
    private int trip = -1;
    private BlockPos послан;
    private long идтиНеРаньше;
    private int неВышло;
    private long шагС;
    private long выкопалВ;
    private int выкопал;
    private int камняВыкопал;
    private int камняБыло;
    private int надо;
    private Vec3 идуОткуда;
    private long рядомСказалВ = -600L;

    @Override
    public String name() {
        return this.шаг == Шаг.ИДТИ ? "идёт за камнем" : "копает себе камень";
    }

    @Override
    public String doing() {
        return (this.ты != null ? "рядом с тобой, " : "") + "надо " + this.надо + ", выкопал камня " + this.камняВыкопал + " (блоков " + this.выкопал + "), клетка " + this.номер + "/" + this.клетки.size() + (String)(this.цель == null ? "" : " " + this.цель.toShortString());
    }

    @Override
    public int rank() {
        return 1;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean копаетРядомСТобой(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof КопаетКамень)) return false;
        КопаетКамень к = (КопаетКамень)task;
        if (к.ты == null) return false;
        return true;
    }

    static boolean тыУшёл(BoryaEntity who) {
        КопаетКамень к;
        Task task = who.tasks().current();
        return task instanceof КопаетКамень && (к = (КопаетКамень)task).тыДалеко(who);
    }

    private boolean тыДалеко(BoryaEntity who) {
        return this.ты != null && this.верх != null && (double)who.distanceTo((Entity)this.ты) > 8.0 && this.ты.position().distanceTo(Vec3.atBottomCenterOf((Vec3i)this.верх)) > 8.0;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerLevel мир;
        block8: {
            block7: {
                Level Level = who.level();
                if (!(Level instanceof ServerLevel)) break block7;
                мир = (ServerLevel)Level;
                if (ДеревянныеВещи.добыча() && !who.ordered() && !who.isSleeping() && !who.isInWater() && !who.вОбмороке() && !who.злится() && Кирка.ступеньКирки() >= 1 && who.естьКирка()) break block8;
            }
            return false;
        }
        ЗапасДерева з = who.запасДерева();
        if (who.дом().дом() == null) {
            this.ты = з.камняРядом() ? з.тыСтоишь() : null;
            return this.ты != null;
        }
        if (з.копатьКамня() <= 0) {
            return false;
        }
        Task сейчас = who.tasks().current();
        if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle)) {
            return false;
        }
        if (!ЗапасБлоков.днём(мир) || Wood.дождь(мир, who) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 5.0) {
            return false;
        }
        this.ты = null;
        return true;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кончил = false;
        this.номер = 0;
        this.цель = null;
        this.стать = null;
        this.trip = -1;
        this.послан = null;
        this.неВышло = 0;
        this.идтиНеРаньше = 0L;
        this.выкопал = 0;
        this.камняВыкопал = 0;
        this.идуОткуда = null;
        this.клетки.clear();
        this.стоять.clear();
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            this.кончил = true;
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        ЗапасДерева з = who.запасДерева();
        this.выкопалВ = this.шагС = мир.getGameTime();
        this.камняБыло = ДеревянныеВещи.камняУНего(who);
        int решил = з.копатьКамня();
        this.надо = решил > 0 ? решил : ДеревянныеВещи.камняНа(ДеревянныеВещи.ждутКамня(ДеревянныеВещи.нужны(who), this.камняБыло));
        з.копатьКамня(0);
        if (this.ты != null && this.надо <= 0) {
            McFriend.LOGGER.info("Боря: камень — рядом с тобой: камня уже хватает ({}), не копаю", this.камняБыло);
            з.камняРядомХватит();
            this.кончил = true;
            return;
        }
        who.строить(who.естьЧемСтроить());
        who.копатьЗаБлоками(true);
        if (this.ты != null) {
            if (!this.лесенкаРядом(мир, who)) {
                McFriend.LOGGER.info("Боря: камень — рядом с тобой до {} вниз камня нет, тут не копаю", 8);
                з.камняРядомПусто();
                this.кончил = true;
                return;
            }
            this.шаг = Шаг.КОПАТЬ;
            if (this.шагС - this.рядомСказалВ >= 600L) {
                this.рядомСказалВ = this.шагС;
                who.ответить(Lines.КАМЕНЬ_РЯДОМ, this.ты);
            }
        } else {
            if (!this.лесенкаДома(мир, who)) {
                this.кончил = true;
                return;
            }
            this.шаг = Шаг.ИДТИ;
            this.идуОткуда = who.position();
        }
        McFriend.LOGGER.info("Боря: камень — {}: копаю себе {} камня, лесенка от {} на {}, ступеней {}, клеток в плане {}", new Object[]{this.ты != null ? "рядом с тобой" : "дома", this.надо, this.верх.toShortString(), this.куда, this.ступеней == 0 ? "до камня" : Integer.valueOf(this.ступеней), this.клетки.size()});
    }

    private boolean лесенкаДома(ServerLevel мир, BoryaEntity who) {
        ЗапасБлоков.Яма место;
        ЗапасДерева з = who.запасДерева();
        HomeMemory.Дом дом = who.дом().дом();
        if (з.лесенка() != null) {
            boolean естьЧто;
            BlockPos б = з.лесенка();
            boolean загружена = мир.isInWorldBounds(б);
            boolean неУДома = ЗапасБлоков.отКраяДома(дом, (double)б.getX() + 0.5, (double)б.getZ() + 0.5) > 32.0;
            boolean план = загружена && неУДома && this.спланировать(мир, б, з.лесенкаКуда(), дом, з.лесенкаГлубже());
            boolean bl = естьЧто = план && this.естьЧтоКопать(мир);
            if (естьЧто) {
                return true;
            }
            McFriend.LOGGER.info("Боря: камень — своя лесенка {} больше не годится ({}), ищу другое место", б.toShortString(), !загружена ? "не загружена" : (!неУДома ? "у дома" : (!план ? "план не вышел: " + this.почемуНет : "всё выкопано, клеток " + this.клетки.size())));
            з.безКамня.add(б);
            з.лесенка(null, Direction.NORTH, 0);
        }
        if ((место = who.запасБлоков().место(who, мир, дом)) != null && this.попробовать(мир, who, дом, КопаетКамень.верх(мир, место.центр.getX(), место.центр.getZ()))) {
            return true;
        }
        int cx = (int)Math.floor(дом.x());
        int cz = (int)Math.floor(дом.z());
        ArrayList<BlockPos> места = new ArrayList<BlockPos>();
        int даль = 88;
        for (int dx = -даль; dx <= даль; dx += 4) {
            for (int dz = -даль; dz <= даль; dz += 4) {
                int x = cx + dx;
                int z = cz + dz;
                double от = ЗапасБлоков.отКраяДома(дом, (double)x + 0.5, (double)z + 0.5);
                if (!(от > 35.0) || !(от <= 64.0) || !мир.hasChunkAt(new BlockPos(x, 0, z))) continue;
                места.add(new BlockPos(x, 0, z));
            }
        }
        места.sort(Comparator.comparingDouble(p -> ЗапасБлоков.отКраяДома(дом, (double)p.getX() + 0.5, (double)p.getZ() + 0.5)));
        for (BlockPos p2 : места.subList(0, Math.min(места.size(), 150))) {
            BlockPos в = КопаетКамень.верх(мир, p2.getX(), p2.getZ());
            if (в == null || !this.попробовать(мир, who, дом, в)) continue;
            return true;
        }
        з.камняНетРядом(мир);
        return false;
    }

    private boolean попробовать(ServerLevel мир, BoryaEntity who, HomeMemory.Дом дом, BlockPos в) {
        ЗапасДерева з = who.запасДерева();
        if (в == null || з.безКамня.stream().anyMatch(б -> б.distSqr((Vec3i)в) < 16.0) || !КопаетКамень.годенВерх(мир, в, дом) || ЗапасБлоков.отКраяДома(дом, (double)в.getX() + 0.5, (double)в.getZ() + 0.5) <= 35.0) {
            return false;
        }
        for (Direction d : КопаетКамень.стороны((double)в.getX() + 0.5 - дом.x(), (double)в.getZ() + 0.5 - дом.z())) {
            if (!this.спланировать(мир, в, d, дом, 0)) continue;
            з.лесенка(в, d, this.ступеней);
            return true;
        }
        з.безКамня.add(в);
        return false;
    }

    private boolean лесенкаРядом(ServerLevel мир, BoryaEntity who) {
        BlockPos тут = this.ты.blockPosition();
        ArrayList<BlockPos> места = new ArrayList<BlockPos>();
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                BlockPos в;
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1 || (в = КопаетКамень.верх(мир, тут.getX() + dx, тут.getZ() + dz)) == null || Math.abs(в.getY() - (тут.getY() - 1)) > 2 || !КопаетКамень.годенВерх(мир, в, null) || !who.запасДерева().безКамня.stream().noneMatch(б -> б.distSqr((Vec3i)в) < 9.0)) continue;
                места.add(в);
            }
        }
        места.sort(Comparator.comparingDouble(p -> p.distToCenterSqr(who.position())));
        for (BlockPos в : места) {
            for (Direction d : КопаетКамень.стороны((double)в.getX() + 0.5 - this.ты.getX(), (double)в.getZ() + 0.5 - this.ты.getZ())) {
                if (!this.спланировать(мир, в, d, null, 0)) continue;
                return true;
            }
        }
        return false;
    }

    private static BlockPos верх(ServerLevel мир, int x, int z) {
        if (!мир.hasChunkAt(new BlockPos(x, 0, z))) {
            return null;
        }
        int y = мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        return new BlockPos(x, y, z);
    }

    private static boolean годенВерх(ServerLevel мир, BlockPos в, HomeMemory.Дом дом) {
        BlockState s = мир.getBlockState(в);
        if (!s.getFluidState().isEmpty() || s.getBlock() instanceof FallingBlock || !s.getBlock().builtInRegistryHolder().is(BlockTags.DIRT) && !s.getBlock().builtInRegistryHolder().is(BlockTags.BASE_STONE_OVERWORLD) && !(s.getBlock() == Blocks.COBBLESTONE) && !(s.getBlock() == Blocks.SNOW_BLOCK)) {
            return false;
        }
        if (Placed.of(мир).естьРядом(в, 2) || дом != null && BoryaBed.вДоме(дом, в)) {
            return false;
        }
        return Terrain.standable((BlockGetter)мир, в.above(), 1.8);
    }

    private static List<Direction> стороны(double dx, double dz) {
        ArrayList<Direction> все = new ArrayList<Direction>(Direction.Plane.HORIZONTAL.stream().toList());
        все.sort(Comparator.comparingDouble(d -> -((double)d.getStepX() * dx + (double)d.getStepZ() * dz)));
        return все;
    }

    private boolean спланировать(ServerLevel мир, BlockPos в, Direction d, HomeMemory.Дом дом, int ступеней) {
        this.клетки.clear();
        this.стоять.clear();
        boolean первый = ступеней <= 0;
        ArrayList<BlockPos> клетки = new ArrayList<BlockPos>();
        ArrayList<BlockPos> стоять = new ArrayList<BlockPos>();
        ArrayList<BlockPos> полы = new ArrayList<BlockPos>();
        BlockPos столб = в;
        int ноги = в.getY() + 1;
        int ступ = 0;
        boolean камень = false;
        while (первый ? !камень : ступ < ступеней) {
            if (++ступ > 8) {
                this.почемуНет = "камня до 8 ступеней нет";
                return false;
            }
            BlockPos с = столб.relative(d);
            BlockPos стой = new BlockPos(столб.getX(), ноги, столб.getZ());
            int н = ноги - 1;
            BlockPos пол = new BlockPos(с.getX(), н - 1, с.getZ());
            for (int h = 2; h >= 0; --h) {
                клетки.add(new BlockPos(с.getX(), н + h, с.getZ()));
                стоять.add(стой);
                полы.add(пол);
            }
            камень = КопаетКамень.даётКамень(мир.getBlockState(new BlockPos(с.getX(), н + 1, с.getZ())));
            столб = с;
            ноги = н;
        }
        int ступенейКлеток = клетки.size();
        for (int j = 0; j < (дом == null ? 8 : 10); ++j) {
            BlockPos с = столб.relative(d);
            BlockPos стой = new BlockPos(столб.getX(), ноги, столб.getZ());
            BlockPos пол = new BlockPos(с.getX(), ноги - 1, с.getZ());
            клетки.add(new BlockPos(с.getX(), ноги + 1, с.getZ()));
            стоять.add(стой);
            полы.add(пол);
            клетки.add(new BlockPos(с.getX(), ноги, с.getZ()));
            стоять.add(стой);
            полы.add(пол);
            столб = с;
        }
        HashSet<Long> план = new HashSet<Long>();
        for (BlockPos к : клетки) {
            план.add(к.asLong());
        }
        Placed поставил = Placed.of(мир);
        int годных = клетки.size();
        for (int i = 0; i < клетки.size(); ++i) {
            if (КопаетКамень.годна(мир, (BlockPos)клетки.get(i), дом, поставил, план, первый) && КопаетКамень.твёрдый(мир, (BlockPos)полы.get(i))) continue;
            if (i < ступенейКлеток) {
                this.почемуНет = "ступень " + (i / 3 + 1) + ", клетка " + ((BlockPos)клетки.get(i)).toShortString() + " " + String.valueOf(мир.getBlockState((BlockPos)клетки.get(i)).getBlock()) + ", пол " + String.valueOf(мир.getBlockState((BlockPos)полы.get(i)).getBlock());
                return false;
            }
            годных = ступенейКлеток + (i - ступенейКлеток) / 2 * 2;
            break;
        }
        this.клетки.addAll(клетки.subList(0, годных));
        this.стоять.addAll(стоять.subList(0, годных));
        this.свои = new HashSet<Long>();
        for (BlockPos к : this.клетки) {
            this.свои.add(к.asLong());
        }
        this.верх = в;
        this.куда = d;
        this.ступеней = ступ;
        return true;
    }

    private boolean естьЧтоКопать(ServerLevel мир) {
        for (BlockPos к : this.клетки) {
            if (КопаетКамень.пусто(мир, к)) continue;
            return true;
        }
        return false;
    }

    static boolean даётКамень(BlockState s) {
        return (s.getBlock() == Blocks.STONE) || (s.getBlock() == Blocks.COBBLESTONE) || (s.getBlock() == Blocks.DEEPSLATE) || (s.getBlock() == Blocks.COBBLED_DEEPSLATE) || (s.getBlock() == Blocks.BLACKSTONE);
    }

    private static boolean пусто(ServerLevel мир, BlockPos к) {
        BlockState s = мир.getBlockState(к);
        return s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty() && s.getCollisionShape((BlockGetter)мир, к).isEmpty();
    }

    private static boolean твёрдый(ServerLevel мир, BlockPos к) {
        BlockState s = мир.getBlockState(к);
        return s.getFluidState().isEmpty() && !s.getCollisionShape((BlockGetter)мир, к).isEmpty();
    }

    private static boolean надЗемлёй(ServerLevel мир, BlockPos к) {
        return к.getY() >= мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, к.getX(), к.getZ());
    }

    private static boolean годна(ServerLevel мир, BlockPos к, HomeMemory.Дом дом, Placed поставил, Set<Long> план, boolean первый) {
        if (!мир.isInWorldBounds(к)) {
            return false;
        }
        BlockState s = мир.getBlockState(к);
        if (КопаетКамень.пусто(мир, к)) {
            return !первый || КопаетКамень.надЗемлёй(мир, к);
        }
        if (!s.getFluidState().isEmpty() || s.getBlock() instanceof FallingBlock || s.getBlock() instanceof InfestedBlock || s.hasBlockEntity() || поставил.есть(к) || дом != null && BoryaBed.вДоме(дом, к)) {
            return false;
        }
        float твёрдость = s.getDestroySpeed((BlockGetter)мир, к);
        if (твёрдость < 0.0f || твёрдость > 3.5f || !s.getBlock().builtInRegistryHolder().is(BlockTags.MINEABLE_WITH_PICKAXE) && !s.getBlock().builtInRegistryHolder().is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return false;
        }
        if (мир.getBlockState(к.above()).getBlock() instanceof FallingBlock) {
            return false;
        }
        for (Direction с : Direction.values()) {
            BlockPos р = к.relative(с);
            BlockState rs = мир.getBlockState(р);
            if (!rs.getFluidState().isEmpty()) {
                return false;
            }
            if (план.contains(р.asLong()) || !КопаетКамень.пусто(мир, р) || КопаетКамень.надЗемлёй(мир, р)) continue;
            return false;
        }
        return true;
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerLevel мир;
        block21: {
            block20: {
                Level Level = who.level();
                if (!(Level instanceof ServerLevel)) break block20;
                мир = (ServerLevel)Level;
                if (!this.кончил) break block21;
            }
            return;
        }
        long сейчас = мир.getGameTime();
        this.идуСказать(who);
        if (this.цель != null && !КопаетКамень.пусто(мир, this.цель) && !КопаетКамень.годна(мир, this.цель, who.дом().дом(), Placed.of(мир), this.свои, false)) {
            McFriend.LOGGER.info("Боря: камень — клетку {} копать уже нельзя, кончаю", this.цель.toShortString());
            мир.destroyBlockProgress(who.getId(), this.цель, -1);
            this.кончил = true;
            return;
        }
        if (this.цель == null) {
            if (!who.onGround()) {
                return;
            }
            if (this.хватает(who)) {
                McFriend.LOGGER.info("Боря: камень — хватает: выкопал камня {}, у меня {}", this.камняВыкопал, ДеревянныеВещи.камняУНего(who));
                if (this.ты != null) {
                    who.запасДерева().камняРядомХватит();
                }
                this.кончил = true;
                return;
            }
            if (this.шаг == Шаг.КОПАТЬ && сейчас - this.выкопалВ > 600L || this.шаг == Шаг.ИДТИ && сейчас - this.шагС > 1200L) {
                McFriend.LOGGER.info("Боря: камень — {} с без толку ({}), бросаю это место", ((сейчас - Math.max(this.выкопалВ, this.шагС)) / 20L), (this.шаг == Шаг.ИДТИ ? "не дошёл" : "ни блока"));
                this.плохое(who);
                this.кончил = true;
                return;
            }
            while (this.номер < this.клетки.size() && КопаетКамень.пусто(мир, this.клетки.get(this.номер))) {
                ++this.номер;
            }
            if (this.номер >= this.клетки.size()) {
                McFriend.LOGGER.info("Боря: камень — лесенка {} кончилась: выкопал камня {}", this.верх.toShortString(), this.камняВыкопал);
                who.запасДерева().безКамня.add(this.верх);
                if (this.ты == null) {
                    who.запасДерева().лесенка(null, Direction.NORTH, 0);
                }
                this.кончил = true;
                return;
            }
            this.цель = this.клетки.get(this.номер);
            this.стать = this.стоять.get(this.номер);
        }
        BlockPos б = this.цель;
        for (Player игрок : мир.players()) {
            if (!игрок.getBoundingBox().intersects(new AABB(б).inflate(0.0, 1.0, 0.0))) continue;
            return;
        }
        if (who.onGround() && Блоки.достать(мир, who.position(), who.getEyePosition(), б)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            if (this.шаг == Шаг.ИДТИ) {
                this.шаг = Шаг.КОПАТЬ;
                this.выкопалВ = сейчас;
            }
            who.копаетДелом();
            BlockState было = мир.getBlockState(б);
            boolean камень = КопаетКамень.даётКамень(было);
            ItemStack рука = who.getMainHandItem();
            if (копнул != null) {
                копнул.accept(б.immutable(), было);
            }
            if (Burrow.выкопать(who, мир, б, this)) {
                ++this.выкопал;
                this.выкопалВ = сейчас;
                this.цель = null;
                if (камень) {
                    ++this.камняВыкопал;
                }
                if (было.getBlock().builtInRegistryHolder().is(BlockTags.MINEABLE_WITH_PICKAXE) && рука == who.getMainHandItem() && net.donila.friend.item.ItemKinds.pickaxe(рука.getItem())) {
                    рука.hurtAndBreak(1, (LivingEntity)who, EquipmentSlot.MAINHAND);
                }
            }
            return;
        }
        this.подойти(who, мир, this.стать, сейчас);
    }

    private boolean хватает(BoryaEntity who) {
        return this.камняВыкопал >= this.надо || ДеревянныеВещи.ждутКамня(ДеревянныеВещи.нужны(who), ДеревянныеВещи.камняУНего(who)).isEmpty();
    }

    private void идуСказать(BoryaEntity who) {
        if (this.идуОткуда == null) {
            return;
        }
        if (this.шаг != Шаг.ИДТИ) {
            this.идуОткуда = null;
            return;
        }
        if (Math.hypot(who.getX() - this.идуОткуда.x, who.getZ() - this.идуОткуда.z) < 1.5) {
            return;
        }
        this.идуОткуда = null;
        if (ДеревянныеВещи.тыРядом(who) == null) {
            return;
        }
        Object знак = new Object();
        who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)this.верх.above()), знак);
        Remark.сказать(who, Lines.КАМЕНЬ_ИДУ, знак);
    }

    private void плохое(BoryaEntity who) {
        if (this.ты != null) {
            who.запасДерева().камняРядомПусто();
            return;
        }
        who.запасДерева().безКамня.add(this.верх);
        who.запасДерева().лесенка(null, Direction.NORTH, 0);
    }

    private void подойти(BoryaEntity who, ServerLevel мир, BlockPos куда, long сейчас) {
        boolean ушла;
        boolean идёт = this.trip >= 0 && who.trip() == this.trip;
        boolean bl = ушла = this.послан == null || !this.послан.equals(куда);
        if ((!идёт || ушла) && сейчас >= this.идтиНеРаньше) {
            if (!идёт && !ушла && this.trip >= 0) {
                ++this.неВышло;
            }
            if (this.неВышло >= 3) {
                McFriend.LOGGER.info("Боря: камень — до {} трижды не дошёл, бросаю это место", куда.toShortString());
                this.плохое(who);
                this.кончил = true;
                return;
            }
            who.вплавь(true);
            who.hurry(this.шаг == Шаг.ИДТИ && who.distanceToSqr(Vec3.atCenterOf((Vec3i)куда)) > 256.0);
            if (who.WalkTo(куда)) {
                this.trip = who.trip();
                this.послан = куда.immutable();
            } else {
                ++this.неВышло;
            }
            this.идтиНеРаньше = сейчас + 20L;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        Level Level;
        if (this.кончил || !((Level = who.level()) instanceof ServerLevel)) {
            return true;
        }
        ServerLevel мир = (ServerLevel)Level;
        if (ЗапасБлоков.закат(мир) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 3.0 || !who.естьКирка() && this.цель != null && КопаетКамень.даётКамень(мир.getBlockState(this.цель))) {
            return true;
        }
        if (мир.isRaining() && мир.isRainingAt(who.blockPosition().above())) {
            return true;
        }
        if (this.ты == null) {
            return false;
        }
        return !this.ты.isAlive() || this.ты.isSpectator() || (double)who.distanceTo((Entity)this.ты) > 24.0 || this.тыДалеко(who);
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        if (this.цель != null) {
            who.level().destroyBlockProgress(who.getId(), this.цель, -1);
        }
        if (this.ты != null && this.ты.isAlive() && (double)who.distanceTo((Entity)this.ты) <= 24.0 && this.тыДалеко(who)) {
            who.ответить(Lines.КАМЕНЬ_УБЕЖАЛ, this.ты);
        }
        if (this.выкопал > 0) {
            McFriend.LOGGER.info("Боря: камень — выкопал {} блоков, камня {}, у меня камня {}", new Object[]{this.выкопал, this.камняВыкопал, ДеревянныеВещи.камняУНего(who)});
        }
        who.hurry(false);
        who.строить(false);
        who.копатьЗаБлоками(false);
        this.trip = -1;
        this.цель = null;
        this.ты = null;
        this.шаг = null;
    }

    private static enum Шаг {
        ИДТИ,
        КОПАТЬ;

    }
}

