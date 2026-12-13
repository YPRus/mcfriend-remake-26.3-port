/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.talk.Sounds;
import net.donila.friend.task.BedCarry;
import net.donila.friend.task.BedShelter;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Hide;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

public final class Sleep
implements Task {
    static final int RANK = 3;
    static final int ДАЛЬ = 48;
    static final double ЛЕЧЬ = 2.0;
    static final double ЛЕЧЬ_ПО_ВЫСОТЕ = 1.5;
    static final long НОЧЬ_С = 12542L;
    static final long НОЧЬ_ДО = 23460L;
    public static final int ПРОВЕРЯТЬ = 20;
    static final int ИДТИ = 1200;
    private int идтиТиков = 1200;
    static final int ИСКАТЬ = 300;
    private final BedShelter навес = new BedShelter();
    private boolean ищет;
    private int искал;
    private int смотрел;
    static final int ПРИЦЕЛ = 8;
    static final int ЛОМАТЬ = 30;
    static final int ВЗМАХ = 6;
    private int ломал = -1;
    private boolean чужая;
    private long чужаяЦелаВидел = -1L;
    private int ворчал = -1;
    static final int ВОРЧАТЬ = 40;
    private Object взгляд;
    private long лёгВ = -1L;
    private boolean заТобойЛёг;
    private boolean лёгСТобой;
    public static final int ДОМ_ОЧЕНЬ_ДАЛЕКО = 300;
    private boolean лёгДнём;
    private boolean лёгВПути;
    private boolean вШахте;
    private boolean тыПоставил;
    static final double ВШАХТЕ_ДО = 7.0;
    private static final Object ИДУ_СПАТЬ_ЧЬЯ = new Object();
    private boolean лёгСухим;
    private boolean промок;
    public static final double ЖДАТЬ_У_КРОВАТИ = 16.0;
    public static final long РАЗБУДИЛИ = 1200L;
    static final long РАЗБУДИЛИ_БЕЗ_СИЛ = 200L;
    static final double ВЫСПАЛСЯ = 9.0;
    private boolean желает;
    private boolean пожелал;
    private boolean мокнет;
    private boolean мокнетБезСил;
    static final double СИЛ_НЕСТИ = 1.0;
    private boolean уступает;
    private Player уступаетКому;
    private long уступилДо = -1L;
    private boolean уступилСказал;
    private Player уступилКому;
    private BlockPos уступил;
    static final int УСТУПИЛ_ЖДАТЬ = 160;
    private int гонит = -1;
    static final int ГНАТЬ = 30;
    static final long УСТУПИТЬ = 200L;
    private BedShelter.Место куда;
    private BlockPos кровать;
    private BlockPos найдена;
    private boolean лёг;
    private boolean кончил;
    private int trip = -1;
    private int шёл;
    private final Set<BlockPos> плохие = new HashSet<BlockPos>();
    private long ночьПлохих = -1L;
    static final int РЯДОМ_НИЧЬЯ = 24;
    static final int СПИТ_ДОЛГО = 100;
    private boolean немогуЛечь;
    static final double МОНСТРЫ_ВБОК = 8.0;
    static final double МОНСТРЫ_ВЫСОТА = 5.0;
    static final double ПОЖЕЛАТЬ_РЯДОМ = 16.0;
    static final double УШЁЛ = 6.0;
    private Player ворчалСтоя;

    static boolean неЛожится(ServerLevel мир, BoryaEntity who) {
        long в = who.разбудилиВ();
        if (в < 0L) {
            return false;
        }
        double сил = who.meters().value("энергия");
        long прошло = мир.getGameTime() - в;
        if (сил < 3.0 || who.разбудилиБезСил()) {
            return прошло < 200L;
        }
        if (сил < 9.0 || !who.разбудилиДоУтра()) {
            return прошло < 1200L;
        }
        if (мир.isBrightOutside()) {
            who.разбудилиЗабыть();
            return false;
        }
        return true;
    }

    @Override
    public String name() {
        return "спать";
    }

    @Override
    public int rank() {
        return this.лёг ? 50 : (this.занятКроватью() ? 15 : 3);
    }

    @Override
    public String doing() {
        if (this.лёг) {
            return "спит";
        }
        if (this.ворчал >= 0) {
            return "ворчит: в его кровати лежат";
        }
        if (this.гонит >= 0) {
            return "прогоняет жителя из своей кровати";
        }
        return this.кровать == null ? "" : (this.чужая ? "идёт в другую кровать " : "идёт к кровати ") + this.кровать.toShortString();
    }

    boolean занятКроватью() {
        return this.ищет || this.ломал >= 0 || this.ворчал >= 0 || this.гонит >= 0 || this.уступилДо >= 0L;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Level Level;
        if (who.isSleeping()) {
            return true;
        }
        if (who.tickCount % 20 != 0 || !((Level = who.level()) instanceof ServerLevel)) {
            return false;
        }
        ServerLevel мир = (ServerLevel)Level;
        if (who.вПутиДомой() && !Tiredness.устал(who)) {
            return false;
        }
        if (who.hurtTime > 0) {
            return false;
        }
        BlockPos ждал = who.ждётНочиУ();
        if (!(ждал == null || Tiredness.устал(who) && мир.getBlockState(ждал).getBlock() instanceof BedBlock)) {
            who.ждётНочиУ(null);
        }
        if (!Sleep.пораПоВремени(мир, who)) {
            return false;
        }
        if (who.ждётНочиУ() != null && !Sleep.пораЛечь(мир, who) && (Sleep.ждётРядом(who) || who.tasks().current() instanceof Hide)) {
            return false;
        }
        if (мир.getGameTime() < who.обиделсяДо()) {
            return false;
        }
        if (Sleep.неЛожится(мир, who) && !Sleep.тыЛёг(мир, who)) {
            return false;
        }
        Task сейчас = who.tasks().current();
        if (!(сейчас == null || сейчас instanceof NothingToDo || сейчас instanceof HomeIdle || Tiredness.устал(who))) {
            return false;
        }
        who.кровать().проверить(who);
        who.кровать().изМешка(who, мир);
        BlockPos куда = Sleep.кудаЛечь(мир, who);
        if (куда == null || this.плохие(мир).contains(куда) || !Sleep.пораСпать(who)) {
            return false;
        }
        this.найдена = куда;
        return true;
    }

    static boolean можноСпать(ServerLevel мир) {
        return !мир.isBrightOutside();
    }

    public static boolean ждётРядом(BoryaEntity who) {
        double dz;
        BlockPos кровать = who.ждётНочиУ();
        if (кровать == null) {
            return false;
        }
        Vec3 к = Vec3.atBottomCenterOf((Vec3i)кровать);
        double dx = who.getX() - к.x;
        return dx * dx + (dz = who.getZ() - к.z) * dz <= 256.0;
    }

    static boolean тыЛёг(ServerLevel мир, BoryaEntity who) {
        for (ServerPlayer игрок : мир.players()) {
            if (!игрок.isSleeping() || !(игрок.distanceToSqr((Entity)who) <= 2304.0)) continue;
            return true;
        }
        return false;
    }

    static boolean пораПоВремени(ServerLevel мир, BoryaEntity who) {
        if (who.свояШахта().вПоходе()) {
            return Tiredness.отдыхает(who);
        }
        if (who.шахта().заперта() || who.заМнойДалеко()) {
            return Sleep.кроватьВШахте(мир, who) != null || Sleep.можноСпать(мир) && Sleep.тыЛёг(мир, who);
        }
        boolean заМной = who.switched("ходить за мной");
        if (Tiredness.отдыхает(who) || Tiredness.устал(who) && !заМной) {
            return true;
        }
        if (!Sleep.можноСпать(мир)) {
            return false;
        }
        return Sleep.ночь(мир) && !заМной && !who.шахта().сам().тренировочнаяНочь(who) || Sleep.тыЛёг(мир, who);
    }

    static boolean вПутиДалеко(BoryaEntity who) {
        HomeMemory.Дом д = who.дом().дом();
        return who.вПутиДомой() && д != null && Math.hypot(who.getX() - д.x(), who.getZ() - д.z()) > 32.0;
    }

    static boolean пораЛечь(ServerLevel мир, BoryaEntity who) {
        if (who.шахта().заперта() || who.заМнойДалеко()) {
            return Sleep.кроватьВШахте(мир, who) != null || Sleep.можноСпать(мир) && Sleep.тыЛёг(мир, who);
        }
        if (Sleep.вПутиДалеко(who) && Tiredness.устал(who)) {
            return true;
        }
        if (Tiredness.отдыхает(who)) {
            return true;
        }
        if (!Sleep.можноСпать(мир)) {
            return false;
        }
        boolean заМной = who.switched("ходить за мной");
        return Sleep.ночь(мир) && !заМной && (!who.шахта().сам().тренировочнаяНочь(who) || Tiredness.устал(who)) || Sleep.тыЛёг(мир, who);
    }

    public static boolean естьГдеЛечь(BoryaEntity who) {
        ServerLevel мир;
        Level Level = who.level();
        return Level instanceof ServerLevel && Sleep.кудаЛечь(мир = (ServerLevel)Level, who) != null;
    }

    public static boolean домОченьДалеко(BoryaEntity who) {
        BlockPos своя = who.кровать().где();
        return своя != null && своя.distSqr((Vec3i)who.blockPosition()) > 90000.0;
    }

    static String случайСна(BoryaEntity who, boolean сТобой) {
        double сил = who.meters().value("энергия");
        return сТобой ? "лёг с тобой" : (сил <= 1.0 ? "без сил" : (сил < 5.0 ? "уставший" : "бодрый"));
    }

    static BlockPos кудаЛечь(ServerLevel мир, BoryaEntity who) {
        boolean своейНет;
        BlockPos своя = who.кровать().где();
        long сейчас = мир.getGameTime();
        if (who.шахта().заперта()) {
            BlockPos вШахте = Sleep.кроватьВШахте(мир, who);
            if (вШахте != null) {
                return вШахте;
            }
            if (!Sleep.тыЛёг(мир, who)) {
                return null;
            }
            BlockPos ничья = Sleep.ничьяРядом(мир, who, сейчас, 24, false, true);
            return ничья != null ? ничья : Sleep.сЖителемРядом(мир, who, сейчас, 24);
        }
        if (своя != null && who.кровать().доступна(своя, мир) && !who.кровать().уступлена(своя, сейчас) && своя.distSqr((Vec3i)who.blockPosition()) <= 2304.0 && (Sleep.свободна(мир, своя) || Sleep.занятаЖителем(мир, своя) || !BoryaBed.изголовье(мир, своя) || Sleep.занятаИгроком(мир, своя) && Sleep.кудаВместо(мир, who, своя) != null)) {
            return своя;
        }
        boolean bl = своейНет = своя == null || !who.кровать().доступна(своя, мир) || своя.distSqr((Vec3i)who.blockPosition()) > 2304.0;
        if (Tiredness.устал(who)) {
            BlockPos рядом = Sleep.ничьяРядом(мир, who, сейчас, 48, Tiredness.безСил(who), true);
            if (рядом != null) {
                return рядом;
            }
            BlockPos сЖителем = Sleep.сЖителемРядом(мир, who, сейчас, 48);
            if (сЖителем != null) {
                return сЖителем;
            }
            if (Sleep.вПутиДалеко(who)) {
                return null;
            }
            if (своя != null && who.кровать().доступна(своя, мир) && !who.кровать().уступлена(своя, сейчас) && своя.distSqr((Vec3i)who.blockPosition()) <= 90000.0 && (Sleep.свободна(мир, своя) || Sleep.занятаЖителем(мир, своя) || !BoryaBed.изголовье(мир, своя))) {
                return своя;
            }
            return null;
        }
        if (своейНет || who.switched("ходить за мной") && Sleep.тыЛёг(мир, who)) {
            BlockPos ничья = Sleep.ничьяРядом(мир, who, сейчас);
            if (ничья == null) {
                ничья = Sleep.ничьяРядом(мир, who, сейчас, 24, false, true);
            }
            return ничья != null ? ничья : Sleep.сЖителемРядом(мир, who, сейчас, 24);
        }
        return null;
    }

    public static BlockPos кроватьВШахте(ServerLevel мир, BoryaEntity who) {
        if (!who.шахта().заперта() || !Tiredness.устал(who)) {
            return null;
        }
        BlockPos твоя = who.кирка().тыПоставилКровать(who);
        if (твоя != null && Sleep.свободна(мир, твоя) && who.кровать().доступна(твоя, мир)) {
            return твоя;
        }
        return Tiredness.безСил(who) ? Sleep.ничьяРядом(мир, who, мир.getGameTime(), 24, false, false) : null;
    }

    static BlockPos ничьяРядом(ServerLevel мир, BoryaEntity who, long сейчас) {
        return Sleep.ничьяРядом(мир, who, сейчас, 24, false, false);
    }

    static BlockPos ничьяРядом(ServerLevel мир, BoryaEntity who, long сейчас, int даль, boolean твоюМожно, boolean жителяМожно) {
        Set игроков = твоюМожно ? Set.of() : BoryaBed.кроватиТвои(мир, who);
        return мир.getPoiManager().findClosest(тип -> тип.is(PoiTypes.HOME), где -> Sleep.свободна(мир, где) && !игроков.contains(где) && who.кровать().доступна((BlockPos)где, мир) && !who.кровать().уступлена((BlockPos)где, сейчас), who.blockPosition(), даль, жителяМожно ? PoiManager.Occupancy.ANY : PoiManager.Occupancy.HAS_SPACE).orElse(null);
    }

    static BlockPos сЖителемРядом(ServerLevel мир, BoryaEntity who, long сейчас, int даль) {
        Set<BlockPos> игроков = BoryaBed.кроватиТвои(мир, who);
        return мир.getPoiManager().findClosest(тип -> тип.is(PoiTypes.HOME), где -> Sleep.занятаЖителем(мир, где) && !игроков.contains(где) && who.кровать().доступна((BlockPos)где, мир) && !who.кровать().уступлена((BlockPos)где, сейчас), who.blockPosition(), даль, PoiManager.Occupancy.ANY).orElse(null);
    }

    static boolean занятаЖителем(ServerLevel мир, BlockPos где) {
        return Sleep.занявший(мир, где) instanceof Villager;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean спитДолго(BoryaEntity who) {
        if (!who.isSleeping()) return false;
        Task task = who.tasks().current();
        if (!(task instanceof Sleep)) return false;
        Sleep сон = (Sleep)task;
        if (!сон.лёг) return false;
        if (сон.лёгВ < 0L) return false;
        if (who.level().getGameTime() - сон.лёгВ < 100L) return false;
        return true;
    }

    public static boolean идётСпать(BoryaEntity who) {
        Task сейчас = who.tasks().current();
        return who.isSleeping() || сейчас instanceof Sleep || сейчас instanceof BedCarry || Sleep.пораСпать(who);
    }

    public static boolean пораСпать(BoryaEntity who) {
        ServerLevel мир;
        block3: {
            block2: {
                Level Level = who.level();
                if (!(Level instanceof ServerLevel)) break block2;
                мир = (ServerLevel)Level;
                if (!who.ordered() && !who.isSleeping() && Sleep.пораПоВремени(мир, who)) break block3;
            }
            return false;
        }
        return Sleep.кудаЛечь(мир, who) != null;
    }

    static BlockPos кудаВместо(ServerLevel мир, BoryaEntity who, BlockPos своя) {
        BlockPos пара = Sleep.парная(мир, своя);
        if (пара != null && Sleep.свободна(мир, пара)) {
            return пара;
        }
        long сейчас = мир.getGameTime();
        BlockPos свободная = мир.getPoiManager().findClosest(тип -> тип.is(PoiTypes.HOME), где -> !где.equals(своя) && Sleep.свободна(мир, где) && who.кровать().доступна((BlockPos)где, мир) && !who.кровать().уступлена((BlockPos)где, сейчас), своя, 48, PoiManager.Occupancy.HAS_SPACE).orElse(null);
        if (свободная != null) {
            return свободная;
        }
        if (пара != null && Sleep.занятаЖителем(мир, пара)) {
            return пара;
        }
        return мир.getPoiManager().findClosest(тип -> тип.is(PoiTypes.HOME), где -> !где.equals(своя) && Sleep.занятаЖителем(мир, где) && who.кровать().доступна((BlockPos)где, мир) && !who.кровать().уступлена((BlockPos)где, сейчас), своя, 48, PoiManager.Occupancy.ANY).orElse(null);
    }

    static BlockPos парная(ServerLevel мир, BlockPos голова) {
        BlockState s = мир.getBlockState(голова);
        if (!(s.getBlock() instanceof BedBlock)) {
            return null;
        }
        Direction смотрит = (Direction)s.getValue((Property)BedBlock.FACING);
        for (Direction бок : new Direction[]{смотрит.getClockWise(), смотрит.getCounterClockWise()}) {
            BlockPos рядом = голова.relative(бок);
            BlockState т = мир.getBlockState(рядом);
            if (!(т.getBlock() instanceof BedBlock) || т.getValue((Property)BedBlock.PART) != BedPart.HEAD || т.getValue((Property)BedBlock.FACING) != смотрит) continue;
            return рядом;
        }
        return null;
    }

    static LivingEntity занявший(ServerLevel мир, BlockPos где) {
        for (ServerPlayer игрок : мир.players()) {
            if (!игрок.isSleeping() || !где.equals(игрок.getSleepingPos().orElse(null))) continue;
            return игрок;
        }
        return мир.getEntitiesOfClass(LivingEntity.class, new AABB(где).inflate(1.0), е -> е.isSleeping() && где.equals(е.getSleepingPos().orElse(null))).stream().findFirst().orElse(null);
    }

    @Override
    public void begin(BoryaEntity who) {
        BlockPos blockPos;
        this.кончил = false;
        this.немогуЛечь = false;
        this.шёл = 0;
        this.trip = -1;
        this.ищет = false;
        this.ломал = -1;
        this.гонит = -1;
        this.желает = false;
        this.пожелал = false;
        this.мокнет = false;
        this.мокнетБезСил = false;
        this.уступает = false;
        this.уступаетКому = null;
        this.уступилДо = -1L;
        this.уступилКому = null;
        this.уступил = null;
        this.заТобойЛёг = false;
        this.лёгСТобой = false;
        if (Tiredness.отдыхает(who) && who.switched("ходить за мной") && Sleep.естьГдеЛечь(who) && !who.шахта().заперта() && !who.заМнойДалеко()) {
            who.flip("ходить за мной", false);
            McFriend.LOGGER.info("Боря: сил нет — иду спать, «ходи за мной» снял");
        }
        this.лёг = who.isSleeping();
        if (this.лёг) {
            this.кровать = who.getSleepingPos().orElse(null);
            this.лёгВ = who.level().getGameTime();
            this.лёгДнём = who.level().isBrightOutside();
            this.лёгВПути = Sleep.вПутиДалеко(who);
            this.заТобойЛёг = who.switched("ходить за мной") && !Tiredness.отдыхает(who);
            this.лёгСТобой = this.заТобойЛёг || Sleep.мирГроза(who) && Sleep.тыЛёгРядом(who);
            boolean bl = this.вШахте = who.шахта().заперта() && Tiredness.устал(who) && !Sleep.тыЛёгРядом(who);
            if (this.вШахте) {
                this.заТобойЛёг = false;
                this.лёгСТобой = false;
            }
            this.тыПоставил = false;
            who.bubble().спит(true);
            McFriend.LOGGER.info("Боря: сплю дальше");
            return;
        }
        this.кровать = this.найдена;
        this.лёгВ = -1L;
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мирШ = (ServerLevel)Level;
            blockPos = Sleep.кроватьВШахте(мирШ, who);
        } else {
            blockPos = null;
        }
        BlockPos вШахте = blockPos;
        this.вШахте = вШахте != null && вШахте.equals(this.кровать) && !Sleep.тыЛёгРядом(who);
        this.тыПоставил = this.вШахте && who.кирка().тыПоставилКровать(who) != null && this.кровать.equals(who.кирка().тыПоставилКровать(who));
        this.чужая = this.кровать != null && !this.кровать.equals(who.кровать().где());
        this.ворчал = -1;
        if (this.кровать == null || !((Level = who.level()) instanceof ServerLevel)) {
            this.кончил = true;
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        if (BoryaBed.изголовье(мир, this.кровать) && !Sleep.свободна(мир, this.кровать)) {
            BlockPos пара = Sleep.парная(мир, this.кровать);
            if (пара != null && Sleep.свободна(мир, пара) && !Sleep.занятаЖителем(мир, this.кровать)) {
                McFriend.LOGGER.info("Боря: на моей половине двойной лежат — лягу на другую {}", пара.toShortString());
                this.кровать = пара;
                this.чужая = true;
                who.кровать().замена(мир, пара);
            } else if (!Sleep.занятаИгроком(мир, this.кровать) && !Sleep.занятаЖителем(мир, this.кровать)) {
                this.кончил = true;
                return;
            }
        } else if (this.чужая) {
            who.кровать().замена(мир, this.кровать);
        }
        who.безЛопаты(true);
        who.вплавь(true);
        if (!who.WalkTo(this.кровать)) {
            this.неПройти(who, "ноги не взяли цель");
            return;
        }
        this.trip = who.trip();
        this.идтиТиков = 1200 + (int)(Math.sqrt(this.кровать.distSqr((Vec3i)who.blockPosition())) / 3.0 * 20.0);
        if (Tiredness.безСил(who)) {
            this.пожелал |= Remark.сказать(who, Lines.БЕЗ_СИЛ, null);
        } else if (Tiredness.устал(who) && мир.isRainingAt(who.blockPosition().above())) {
            this.пожелал |= Remark.сказать(who, Lines.СПАТЬ_ПОД_ДОЖДЁМ, null);
        } else if (Sleep.ночь(мир) && Sleep.кому(мир, who) == null) {
            this.пожелал |= Remark.сказать(who, Lines.ИДУ_СПАТЬ, ИДУ_СПАТЬ_ЧЬЯ);
        }
        McFriend.LOGGER.info("Боря: иду спать — кровать {}", this.кровать.toShortString());
    }

    @Override
    public void tick(BoryaEntity who) {
        Level Level;
        if (this.кончил || this.кровать == null || !((Level = who.level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        if (this.лёг) {
            if (!who.isSleeping()) {
                this.встал(who, "разбудили");
                if (who.hurtTime > 0) {
                    Remark.сказать(who, Lines.УДАРИЛИ_СОННОГО, null, Set.of(Sleep.случайСна(who, this.лёгСТобой)));
                }
                return;
            }
            if (this.уступает) {
                this.уступить(who, мир);
                return;
            }
            if (this.заТобойЛёг && who.switched("ходить за мной") && Sleep.тыУшёл(мир, who)) {
                who.stopSleeping();
                this.встал(who, "ты встал и ушёл — иду за тобой");
                this.сказатьВставая(who, мир);
                return;
            }
            if (this.вШахте) {
                if (who.meters().value("энергия") >= 7.0) {
                    who.stopSleeping();
                    this.встал(who, "в шахте выспался до 7");
                    who.кирка().проснулсяВШахте(who, мир, this.кровать);
                }
                return;
            }
            if (this.лёгДнём && Sleep.ночь(мир)) {
                this.лёгДнём = false;
            }
            if (!this.промок && this.лёгСухим && who.tickCount % 20 == 0 && BoryaBed.подДождём(мир, this.кровать)) {
                this.промок = true;
            }
            if (мир.isBrightOutside()) {
                if (this.лёгДнём && (Tiredness.отдыхает(who) || this.лёгВПути && who.meters().value("энергия") < 5.0)) {
                    return;
                }
                who.stopSleeping();
                this.встал(who, this.лёгДнём ? "отдохнул до 5" : "утро");
                if (!this.лёгДнём) {
                    boolean невыспался = !this.промок && who.meters().value("энергия") < 5.0;
                    who.обУсталости().утром(who, невыспался ? Lines.НЕ_ВЫСПАЛСЯ : (this.промок ? Lines.ПРОМОК_ВО_СНЕ : Lines.УТРО));
                }
            }
            return;
        }
        if (this.уступилДо >= 0L) {
            this.уступилИдти(who, мир);
            return;
        }
        if (!Sleep.пораПоВремени(мир, who)) {
            if (this.идёт(who)) {
                who.stop();
            }
            this.навес.бросить();
            this.кончил = true;
            McFriend.LOGGER.info("Боря: не пора спать — не иду (утро, или ты встал)");
            return;
        }
        if (this.желает) {
            if (who.bubble().моя(this)) {
                return;
            }
            this.желает = false;
        }
        if (this.гонит >= 0) {
            this.гнать(who, мир);
            return;
        }
        if (this.ломал >= 0) {
            this.ломать(who, мир);
            return;
        }
        if (this.ищет) {
            this.искатьНавес(who, мир);
            return;
        }
        if (this.ворчал >= 0) {
            this.ворчать(who, мир);
            return;
        }
        if (this.ворчитСтоя(who)) {
            return;
        }
        if (!this.чужая && who.tickCount % 20 == 0) {
            who.кровать().проверить(who);
            if (!this.кровать.equals(who.кровать().где())) {
                if (this.идёт(who)) {
                    who.stop();
                }
                this.кончил = true;
                if (who.кровать().где() != null) {
                    Remark.сказать(who, Lines.КРОВАТЬ_СМЕНИЛАСЬ_В_ПУТИ, null);
                }
                McFriend.LOGGER.info("Боря: кровать {} больше не моя — иду к своей", this.кровать.toShortString());
                return;
            }
        }
        if (BoryaBed.изголовье(мир, this.кровать) && this.чужая && BoryaBed.видитМесто(who, this.кровать)) {
            this.чужаяЦелаВидел = мир.getGameTime();
        }
        if (!BoryaBed.изголовье(мир, this.кровать)) {
            if (this.чужая && BoryaBed.заметилПропажу(who, this.кровать, this.чужаяЦелаВидел)) {
                if (this.идёт(who)) {
                    who.stop();
                }
                if (!this.вместо(who, мир)) {
                    this.неДошёл(who, "кровать на ночь сломали, другой нет");
                }
                return;
            }
        } else if (!Sleep.свободна(мир, this.кровать)) {
            if (this.чужая && !Sleep.занятаЖителем(мир, this.кровать)) {
                if (this.идёт(who)) {
                    who.stop();
                }
                if (!this.вместо(who, мир)) {
                    this.неДошёл(who, "и эту кровать заняли, другой нет");
                }
                return;
            }
            if (!Sleep.занятаИгроком(мир, this.кровать) && !Sleep.занятаЖителем(мир, this.кровать)) {
                if (this.идёт(who)) {
                    who.stop();
                }
                this.неДошёл(who, "кровать занята или её нет");
                return;
            }
        }
        if (Sleep.рядом(who, this.кровать)) {
            if (this.идёт(who)) {
                who.stop();
            }
            if (!BoryaBed.изголовье(мир, this.кровать)) {
                if (this.чужая) {
                    if (!this.вместо(who, мир)) {
                        this.неДошёл(who, "кровать на ночь сломали, другой нет");
                    }
                } else {
                    who.кровать().нетНаМесте(who);
                    this.кончил = true;
                }
                return;
            }
            if (!Sleep.пораЛечь(мир, who)) {
                this.ждать(who);
                return;
            }
            if (!this.чужая && Sleep.занятаИгроком(мир, this.кровать)) {
                this.ворчал = 0;
                return;
            }
            if (Sleep.занятаЖителем(мир, this.кровать)) {
                this.гонит = 0;
                return;
            }
            if (!this.чужая && !this.мокнет && BoryaBed.подДождём(мир, this.кровать)) {
                if (who.meters().value("энергия") < 1.0) {
                    who.кровать().мокну(who, "сил нет переносить");
                    this.мокнет = true;
                    this.мокнетБезСил = true;
                } else if (who.кровать().можноПеренести(мир)) {
                    this.ищет = true;
                    this.искал = 0;
                    this.смотрел = 0;
                    this.навес.искать(who, this.кровать, Set.of());
                    McFriend.LOGGER.info("Боря: на кровать {} льёт — ищу навес", this.кровать.toShortString());
                    return;
                }
            }
            this.лечь(who);
            return;
        }
        if (!this.идёт(who)) {
            this.неПройти(who, String.format(Locale.ROOT, "ноги встали в %.1f бл от кровати", who.position().distanceTo(Vec3.atBottomCenterOf((Vec3i)this.кровать))));
            return;
        }
        if (++this.шёл > this.идтиТиков) {
            who.stop();
            this.неПройти(who, "за " + this.идтиТиков / 20 + " с не дошёл");
        }
    }

    private void искатьНавес(BoryaEntity who, ServerLevel мир) {
        if (!Sleep.свободна(мир, this.кровать)) {
            this.ищет = false;
            this.навес.бросить();
            this.неДошёл(who, "кровать занята или её нет");
            return;
        }
        if (!BoryaBed.подДождём(мир, this.кровать)) {
            this.ищет = false;
            this.навес.бросить();
            McFriend.LOGGER.info("Боря: дождь над кроватью кончился — ложусь");
            this.лечь(who);
            return;
        }
        BlockState s = мир.getBlockState(this.кровать);
        Vec3 середина = BoryaBed.середина(this.кровать, (Direction)s.getValue((Property)BedBlock.FACING));
        this.глядеть(who, середина);
        ++this.смотрел;
        this.навес.tick(who);
        BedShelter.Место место = this.навес.место();
        if (место != null && (this.смотрел < 8 || Gaze.вбокДо((Mob)who, середина) > 15.0) && this.смотрел < 30) {
            return;
        }
        if (место != null) {
            this.ищет = false;
            this.куда = место;
            this.ломал = 0;
            Remark.сказать(who, Lines.НЕСУ_КРОВАТЬ, null);
            return;
        }
        if (this.навес.нет() || ++this.искал > 300) {
            String почему = this.навес.нет() ? this.навес.итог() : "искал 15 с";
            this.ищет = false;
            this.навес.бросить();
            who.кровать().мокну(who, почему);
            this.мокнет = true;
            this.лечь(who);
        }
    }

    private void ломать(BoryaEntity who, ServerLevel мир) {
        if (!Sleep.свободна(мир, this.кровать)) {
            this.трещиныПрочь(who, мир);
            this.ломал = -1;
            this.неДошёл(who, "кровать занята или её нет");
            return;
        }
        BlockState s = мир.getBlockState(this.кровать);
        Direction смотрит = (Direction)s.getValue((Property)BedBlock.FACING);
        BlockPos ноги = this.кровать.relative(смотрит.getOpposite());
        this.глядеть(who, BoryaBed.середина(this.кровать, смотрит));
        if (this.ломал % 6 == 0) {
            who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            SoundType звук = s.getSoundType();
            мир.playSound(null, this.кровать, звук.getHitSound(), SoundSource.BLOCKS, (звук.getVolume() + 1.0f) / 8.0f, звук.getPitch() * 0.5f);
            Vec3 середина = BoryaBed.середина(this.кровать, смотрит);
            мир.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, s), середина.x, середина.y + 0.1, середина.z, 6, 0.3, 0.05, 0.3, 0.02);
        }
        ++this.ломал;
        int стадия = Math.min(9, this.ломал * 10 / 30);
        мир.destroyBlockProgress(who.getId(), this.кровать, стадия);
        мир.destroyBlockProgress(-1 - who.getId(), ноги, стадия);
        who.кровать().трещины(стадия);
        if (this.ломал < 30) {
            return;
        }
        this.трещиныПрочь(who, мир);
        this.ломал = -1;
        who.кровать().проверить(who);
        if (!this.кровать.equals(who.кровать().где())) {
            this.ужеНеМоя(who);
            return;
        }
        who.кровать().мимоСнял(Gaze.вбокДо((Mob)who, BoryaBed.середина(this.кровать, смотрит)));
        who.кровать().взял(who, мир, this.куда.голова(), this.куда.смотрит());
        this.неГлядеть(who);
        this.кровать = null;
        this.кончил = true;
    }

    private void трещиныПрочь(BoryaEntity who, ServerLevel мир) {
        мир.destroyBlockProgress(who.getId(), this.кровать, -1);
        BlockState s = мир.getBlockState(this.кровать);
        if (s.getBlock() instanceof BedBlock) {
            мир.destroyBlockProgress(-1 - who.getId(), this.кровать.relative(((Direction)s.getValue((Property)BedBlock.FACING)).getOpposite()), -1);
        }
        who.кровать().трещины(-1);
    }

    private void ворчать(BoryaEntity who, ServerLevel мир) {
        LivingEntity кто = Sleep.занявший(мир, this.кровать);
        BlockState s = мир.getBlockState(this.кровать);
        Vec3 смотреть = s.getBlock() instanceof BedBlock ? BoryaBed.середина(this.кровать, (Direction)s.getValue((Property)BedBlock.FACING)) : Vec3.atCenterOf((Vec3i)this.кровать);
        if (кто != null) {
            this.глядеть(who, (Entity)кто);
        } else {
            this.глядеть(who, смотреть);
        }
        if (this.ворчал == 0) {
            who.кровать().ворчит(who, мир, кто == null ? "кто-то" : (кто instanceof ServerPlayer ? "ты" : кто.getName().getString()));
            if (!Remark.сказать(who, Lines.КРОВАТЬ_ЗАНЯЛ, this)) {
                Sounds.голосом((Entity)who, "ворчит");
            }
        }
        if (++this.ворчал < 40) {
            return;
        }
        this.ворчал = -1;
        who.кровать().мимоВорча(Gaze.вбокДо((Mob)who, смотреть));
        this.неГлядеть(who);
        if (Sleep.свободна(мир, this.кровать)) {
            return;
        }
        if (!this.вместо(who, мир)) {
            this.кончил = true;
            McFriend.LOGGER.info("Боря: в моей кровати лежат, а другой свободной нет — не сплю");
        }
    }

    private boolean вместо(BoryaEntity who, ServerLevel мир) {
        BlockPos куда;
        BlockPos своя = who.кровать().где();
        BlockPos blockPos = куда = своя == null ? null : Sleep.кудаВместо(мир, who, своя);
        if (куда == null || this.плохие(мир).contains(куда)) {
            return false;
        }
        this.кровать = куда;
        this.чужая = true;
        this.шёл = 0;
        who.кровать().замена(мир, куда);
        if (!who.WalkTo(куда)) {
            return false;
        }
        this.trip = who.trip();
        McFriend.LOGGER.info("Боря: иду спать в другую — {}", куда.toShortString());
        return true;
    }

    private Mob монстрУКровати(BoryaEntity who) {
        return who.level().getEntitiesOfClass(Mob.class, new AABB(this.кровать).inflate(8.0, 5.0, 8.0), Enemies::злой).stream().min(Comparator.comparingDouble(arg_0 -> ((BoryaEntity)who).distanceToSqr(arg_0))).orElse(null);
    }

    private void лечь(BoryaEntity who) {
        ServerLevel м;
        boolean спасибо;
        Mob монстр = this.монстрУКровати(who);
        if (монстр != null) {
            if (!this.немогуЛечь) {
                this.немогуЛечь = true;
                McFriend.LOGGER.info("Боря: у кровати {} — не могу лечь", монстр.getType().getDescription().getString());
                Remark.сказать(who, Lines.БОЙ_НЕ_ЛЕЧЬ, this);
            }
            if (who.tickCount % 60 < 20) {
                this.глядеть(who, монстр.getEyePosition());
            } else {
                this.неГлядеть(who);
            }
            return;
        }
        if (this.немогуЛечь) {
            this.немогуЛечь = false;
            this.неГлядеть(who);
            McFriend.LOGGER.info("Боря: монстры ушли — ложусь");
        }
        if (!this.чужая) {
            who.кровать().проверить(who);
            if (!this.кровать.equals(who.кровать().где())) {
                this.ужеНеМоя(who);
                return;
            }
        }
        if (!this.пожелал && this.мокнет && Remark.сказать(who, this.мокнетБезСил ? Lines.МОКНУ_БЕЗ_СИЛ : Lines.МОКНУ, this)) {
            this.пожелал = true;
            this.желает = true;
            return;
        }
        if (!this.пожелал && who.level().isBrightOutside() && Tiredness.отдыхает(who) && Remark.сказать(who, Lines.СПЛЮ_ДНЁМ, this)) {
            this.пожелал = true;
            this.желает = true;
            return;
        }
        boolean своё = who.bubble().моя(this);
        if (who.bubble().говорит() && !своё) {
            return;
        }
        boolean bl = спасибо = this.тыПоставил && !своё && !this.пожелал && !this.кровать.equals(who.кирка().поблагодарилЗа) && Remark.сказать(who, Lines.СОН_ТЫ_ПОСТАВИЛ, this);
        if (спасибо) {
            who.кирка().поблагодарилЗа = this.кровать.immutable();
        }
        this.пожелал |= спасибо;
        boolean желаю = !спасибо && !своё && !this.пожелал && this.пожелать(who);
        this.пожелал |= желаю;
        this.неГлядеть(who);
        who.startSleeping(this.кровать);
        who.разбудилиЗабыть();
        who.bubble().спит(true, желаю || своё || спасибо);
        this.лёг = true;
        this.лёгСТобой = !this.вШахте && who.switched("ходить за мной") && !Tiredness.отдыхает(who) || Sleep.мирГроза(who) && Sleep.тыЛёгРядом(who);
        this.лёгВ = who.level().getGameTime();
        this.заТобойЛёг = !this.вШахте && who.switched("ходить за мной") && !Tiredness.отдыхает(who);
        this.лёгДнём = who.level().isBrightOutside();
        this.лёгВПути = Sleep.вПутиДалеко(who);
        Level Level = who.level();
        this.лёгСухим = !(Level instanceof ServerLevel && BoryaBed.подДождём(м = (ServerLevel)Level, this.кровать));
        this.промок = false;
        who.ждётНочиУ(null);
        McFriend.LOGGER.info("Боря: лёг спать — кровать {}", this.кровать.toShortString());
    }

    private boolean пожелать(BoryaEntity who) {
        Identifier вид;
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel мир = (ServerLevel)Level;
        ServerPlayer ты = Sleep.кому(мир, who);
        long сейчас = мир.getGameTime();
        BlockPos пара = Sleep.парная(мир, this.кровать);
        boolean рядомНаДвойной = false;
        for (ServerPlayer игрок : мир.players()) {
            if (пара == null || !игрок.isSleeping() || !пара.equals(игрок.getSleepingPos().orElse(null))) continue;
            ты = игрок;
            рядомНаДвойной = true;
            break;
        }
        вид = рядомНаДвойной ? Lines.ДВОЙНАЯ : (мир.isThundering() && !Sleep.ночь(мир) ? Lines.ГРОЗА_ДНЁМ : Lines.СПОКОЙНОЙ_НОЧИ);
        if (who.шахта().сам().хотелДраться(who)) {
            вид = Lines.БОЙ_ХОТЕЛ_ДРАТЬСЯ;
        }
        if (ты == null || !Lines.знаем(вид) || !who.said().можно(вид, сейчас)) {
            return false;
        }
        Lines.Фраза фраза = Lines.про(вид, (Entity)who, who.met(), who.getRandom());
        if (фраза.пусто()) {
            return false;
        }
        who.said().сказал(вид, сейчас);
        who.met().встретил(вид);
        who.bubble().сказатьСЛицом(фраза, this);
        who.diary().write(сейчас, "сказал игроку", "«" + фраза.текст() + "»", "", 1, this.name(), "ты уже лёг спать, и я лёг");
        McFriend.LOGGER.info("Боря: «{}» — ты уже лежишь", фраза.текст());
        return true;
    }

    private static ServerPlayer кому(ServerLevel мир, BoryaEntity who) {
        for (ServerPlayer игрок : мир.players()) {
            if (!игрок.isSleeping() || !((double)игрок.distanceTo((Entity)who) <= 16.0)) continue;
            return игрок;
        }
        return null;
    }

    private void гнать(BoryaEntity who, ServerLevel мир) {
        LivingEntity кто = Sleep.занявший(мир, this.кровать);
        if (!(кто instanceof Villager)) {
            this.гонит = -1;
            this.неГлядеть(who);
            return;
        }
        Villager житель = (Villager)кто;
        this.глядеть(who, (Entity)житель);
        if (this.гонит == 0) {
            this.сказатьЖителю(who, мир);
        }
        if (++this.гонит < 30) {
            return;
        }
        житель.stopSleeping();
        житель.getBrain().getMemory(MemoryModuleType.HOME).filter(дом -> дом.pos().equals(this.кровать) && дом.dimension() == мир.dimension()).ifPresent(дом -> {
            житель.getBrain().eraseMemory(MemoryModuleType.HOME);
            мир.getPoiManager().release(this.кровать);
        });
        this.гонит = -1;
        this.неГлядеть(who);
        McFriend.LOGGER.info("Боря: прогнал жителя из {} кровати {}", (this.чужая ? "чужой" : "своей"), this.кровать.toShortString());
    }

    private void ждать(BoryaEntity who) {
        boolean уже = this.кровать.equals(who.ждётНочиУ());
        who.ждётНочиУ(this.кровать);
        this.неГлядеть(who);
        this.кончил = true;
        McFriend.LOGGER.info("Боря: устал — жду ночи у кровати {}, брожу рядом", this.кровать.toShortString());
        if (!уже) {
            Remark.сказать(who, Lines.ЖДУ_НОЧИ, null);
        }
    }

    public static boolean разбудить(BoryaEntity who, Player ты) {
        Task task;
        if (!who.isSleeping() || !((task = who.tasks().current()) instanceof Sleep)) {
            return false;
        }
        Sleep сон = (Sleep)task;
        double сил = who.meters().value("энергия");
        who.разбудили(who.level().getGameTime(), сил >= 9.0, сил < 3.0);
        who.stopSleeping();
        сон.встал(who, "разбудил ты — колесом");
        who.ворчать(Lines.РАЗБУДИЛ, Set.of(Lines.меткаЭнергии(сил)), ты);
        return true;
    }

    static boolean тыУшёл(ServerLevel мир, BoryaEntity who) {
        ServerPlayer ближний = null;
        double ближе = Double.MAX_VALUE;
        for (ServerPlayer игрок : мир.players()) {
            double даль = игрок.distanceToSqr((Entity)who);
            if (игрок.isSpectator() || !(даль < ближе)) continue;
            ближе = даль;
            ближний = игрок;
        }
        return ближний != null && !ближний.isSleeping() && ближе > 36.0;
    }

    private void сказатьВставая(BoryaEntity who, ServerLevel мир) {
        long сейчас = мир.getGameTime();
        if (!Lines.знаем(Lines.ВСТАЛ_ЗА_ТОБОЙ) || !who.said().можно(Lines.ВСТАЛ_ЗА_ТОБОЙ, сейчас)) {
            return;
        }
        Lines.Фраза фраза = Lines.про(Lines.ВСТАЛ_ЗА_ТОБОЙ, (Entity)who, who.met(), who.getRandom());
        if (!фраза.пусто()) {
            who.said().сказал(Lines.ВСТАЛ_ЗА_ТОБОЙ, сейчас);
            who.met().встретил(Lines.ВСТАЛ_ЗА_ТОБОЙ);
            who.bubble().сказатьСЛицом(фраза, this);
        }
    }

    private void сказатьЖителю(BoryaEntity who, ServerLevel мир) {
        Lines.Фраза фраза;
        Identifier вид;
        long сейчас = мир.getGameTime();
        Identifier identifier = вид = this.чужая ? Lines.ЖИТЕЛЬ_В_ЧУЖОЙ : Lines.ЖИТЕЛЬ_В_КРОВАТИ;
        if (Lines.знаем(вид) && who.said().можно(вид, сейчас) && !(фраза = Lines.про(вид, (Entity)who, who.met(), who.getRandom())).пусто()) {
            who.said().сказал(вид, сейчас);
            who.met().встретил(вид);
            who.bubble().сказатьСЛицом(фраза, this);
            return;
        }
        Sounds.голосом((Entity)who, "ворчит");
    }

    public static boolean уступить(BoryaEntity who, BlockPos кровать, Player ты) {
        Task task = who.tasks().current();
        if (!who.isSleeping() || !кровать.equals(who.getSleepingPos().orElse(null)) || !(task instanceof Sleep)) {
            return false;
        }
        Sleep сон = (Sleep)task;
        if (!сон.лёг) {
            return false;
        }
        сон.уступает = true;
        сон.уступаетКому = ты;
        return true;
    }

    private void уступить(BoryaEntity who, ServerLevel мир) {
        boolean сказал;
        this.уступает = false;
        this.желает = false;
        BlockPos была = this.кровать;
        who.stopSleeping();
        who.bubble().спит(false);
        this.лёг = false;
        this.лёгВ = -1L;
        String чья = была.equals(who.кровать().где()) ? "своя" : (BoryaBed.кроватиИгроков(мир).contains(была) ? "твоя" : "ничья");
        Player ты = this.уступаетКому;
        this.уступаетКому = null;
        boolean bl = сказал = ты != null ? who.ворчать(Lines.УСТУПИЛ, Set.of(чья), ты) : Remark.сказать(who, Lines.УСТУПИЛ, this, Set.of(чья));
        if (!сказал) {
            Sounds.голосом((Entity)who, "ворчит");
        }
        long сейчас = мир.getGameTime();
        who.кровать().уступил(была, сейчас + 200L);
        this.уступилДо = сейчас + (long)(сказал ? 160 : 20);
        this.уступилСказал = сказал;
        this.уступилКому = ты;
        this.уступил = была;
        if (ты != null) {
            this.глядеть(who, (Entity)ты);
        }
    }

    private void уступилИдти(BoryaEntity who, ServerLevel мир) {
        long сейчас = мир.getGameTime();
        if (!(сейчас >= this.уступилДо || this.уступилСказал && who.ворчитНа() == null)) {
            if (this.уступилКому != null && this.уступилКому.isAlive()) {
                this.глядеть(who, (Entity)this.уступилКому);
            }
            return;
        }
        BlockPos была = this.уступил;
        this.уступилДо = -1L;
        this.уступилКому = null;
        this.уступил = null;
        this.неГлядеть(who);
        BlockPos другая = мир.getPoiManager().findClosest(тип -> тип.is(PoiTypes.HOME), где -> !где.equals(была) && Sleep.свободна(мир, где) && who.кровать().доступна((BlockPos)где, мир) && !who.кровать().уступлена((BlockPos)где, сейчас) && !this.плохие(мир).contains(где), была, 48, PoiManager.Occupancy.HAS_SPACE).orElse(null);
        McFriend.LOGGER.info("Боря: ты хочешь в кровать {}, где я сплю, — уступаю, {}", была.toShortString(), другая == null ? "другой нет, стою" : "иду в " + другая.toShortString());
        if (другая == null || !who.WalkTo(другая)) {
            this.кончил = true;
            return;
        }
        this.кровать = другая;
        this.чужая = !другая.equals(who.кровать().где());
        this.шёл = 0;
        this.trip = who.trip();
        if (this.чужая) {
            who.кровать().замена(мир, другая);
        }
    }

    private void встал(BoryaEntity who, String почему) {
        who.bubble().спит(false);
        this.лёг = false;
        this.кончил = true;
        McFriend.LOGGER.info("Боря: проснулся — {}", почему);
    }

    private void глядеть(BoryaEntity who, Vec3 куда) {
        Gaze.глазами(who, куда);
        this.взгляд = who.eyes().точка();
    }

    private void глядеть(BoryaEntity who, Entity кто) {
        Gaze.глазами(who, кто);
        this.взгляд = кто;
    }

    private void неГлядеть(BoryaEntity who) {
        Gaze.отпустить(who, this.взгляд);
        this.взгляд = null;
    }

    private void неПройти(BoryaEntity who, String почему) {
        Remark.сказать(who, Lines.КРОВАТЬ_НЕ_ПРОЙТИ, null);
        this.неДошёл(who, почему);
    }

    private void ужеНеМоя(BoryaEntity who) {
        this.кончил = true;
        if (who.кровать().где() != null) {
            Remark.сказать(who, Lines.КРОВАТЬ_УЖЕ_НЕ_МОЯ, null);
        }
        McFriend.LOGGER.info("Боря: у самой кровати {} — уже не моя", this.кровать.toShortString());
    }

    private void неДошёл(BoryaEntity who, String почему) {
        this.неГлядеть(who);
        this.кончил = true;
        this.плохие.add(this.кровать);
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            if (this.кровать.equals(who.кровать().где())) {
                who.кровать().недоступна(this.кровать, мир);
            }
        }
        McFriend.LOGGER.info("Боря: до кровати {} не дошёл — {}", this.кровать.toShortString(), почему);
    }

    @Override
    public void end(BoryaEntity who) {
        ServerLevel мир;
        if (who.isSleeping()) {
            who.stopSleeping();
        }
        who.bubble().спит(false);
        who.bubble().оборвать(Sleep.ИДУ_СПАТЬ_ЧЬЯ);
        if (this.лёг && who.hurtTime > 0) {
            long сейчас = who.level().getGameTime();
            Entity напал = who.getLastHurtByMob();
            // CFR не связал два перехода: оба вели к общему сообщению.
            if (напал instanceof Player && who.ударВоСне(сейчас) >= 3) {
                Player ты = (Player)напал;
                who.ударыВоСнеЗабыть();
                who.обиделсяДо(сейчас + 1200L);
                who.ворчать(Lines.ДАЛ_СДАЧИ, Set.of(), ты);
                who.датьСдачи(ты);
            }
            Remark.сказать(who, Lines.УДАРИЛИ_СОННОГО, null, Set.of(Sleep.случайСна(who, this.лёгСТобой)));
        }
        if (this.идёт(who)) {
            who.stop();
        }
        this.навес.бросить();
        this.ищет = false;
        if (this.ломал >= 0 && this.кровать != null && who.level() instanceof ServerLevel) {
            мир = (ServerLevel)who.level();
            this.трещиныПрочь(who, мир);
        }
        this.ломал = -1;
        this.ворчал = -1;
        this.гонит = -1;
        this.желает = false;
        this.уступает = false;
        this.уступаетКому = null;
        this.уступилДо = -1L;
        this.уступилКому = null;
        this.уступил = null;
        this.лёгВ = -1L;
        this.чужая = false;
        this.неГлядеть(who);
        who.безЛопаты(false);
        who.вплавь(false);
        this.лёг = false;
        this.trip = -1;
        this.кровать = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    private boolean идёт(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    private boolean ворчитСтоя(BoryaEntity who) {
        Player ты = who.ворчитНа();
        if (ты != null && who.bubble().чья() == who.ворчание()) {
            if (this.ворчалСтоя == null) {
                this.ворчалСтоя = ты;
                if (this.идёт(who)) {
                    who.stop();
                }
            }
            Gaze.глазами(who, (Entity)ты);
            return true;
        }
        if (this.ворчалСтоя == null) {
            return false;
        }
        Gaze.отпустить(who, this.ворчалСтоя);
        this.ворчалСтоя = null;
        if (!this.идёт(who) && !Sleep.рядом(who, this.кровать)) {
            if (!who.WalkTo(this.кровать)) {
                this.неПройти(who, "договорил — а ноги не взяли цель");
                return true;
            }
            this.trip = who.trip();
        }
        return false;
    }

    private Set<BlockPos> плохие(ServerLevel мир) {
        long ночьСейчас = мир.getDefaultClockTime() / 24000L;
        if (ночьСейчас != this.ночьПлохих) {
            this.плохие.clear();
            this.ночьПлохих = ночьСейчас;
        }
        return this.плохие;
    }

    BlockPos любаяРядом(ServerLevel мир, BoryaEntity who) {
        Set<BlockPos> игроков = BoryaBed.кроватиИгроков(мир);
        Set<BlockPos> не = this.плохие(мир);
        return мир.getPoiManager().findClosest(тип -> тип.is(PoiTypes.HOME), где -> !игроков.contains(где) && !не.contains(где) && Sleep.свободна(мир, где), who.blockPosition(), 48, PoiManager.Occupancy.HAS_SPACE).orElse(null);
    }

    static boolean занятаИгроком(ServerLevel мир, BlockPos где) {
        return Sleep.занявший(мир, где) instanceof ServerPlayer;
    }

    static boolean свободна(ServerLevel мир, BlockPos где) {
        BlockState s = мир.getBlockState(где);
        return s.getBlock() instanceof BedBlock && s.getValue((Property)BedBlock.PART) == BedPart.HEAD && (Boolean)s.getValue((Property)BedBlock.OCCUPIED) == false;
    }

    static boolean рядом(BoryaEntity who, BlockPos кровать) {
        if (Sleep.близко(who, кровать)) {
            return true;
        }
        BlockState s = who.level().getBlockState(кровать);
        if (s.getBlock() instanceof BedBlock && s.hasProperty((Property)BedBlock.FACING)) {
            return Sleep.близко(who, кровать.relative(((Direction)s.getValue((Property)BedBlock.FACING)).getOpposite()));
        }
        return false;
    }

    private static boolean близко(BoryaEntity who, BlockPos клетка) {
        double dz;
        Vec3 к = Vec3.atBottomCenterOf((Vec3i)клетка);
        double dx = who.getX() - к.x;
        return Math.sqrt(dx * dx + (dz = who.getZ() - к.z) * dz) <= 2.0 && Math.abs(who.getY() - к.y) <= 1.5;
    }

    private static boolean мирГроза(BoryaEntity who) {
        ServerLevel мир;
        Level Level = who.level();
        return Level instanceof ServerLevel && (мир = (ServerLevel)Level).isThundering() && !Sleep.ночь(мир);
    }

    private static boolean тыЛёгРядом(BoryaEntity who) {
        ServerLevel мир;
        Level Level = who.level();
        return Level instanceof ServerLevel && Sleep.тыЛёг(мир = (ServerLevel)Level, who);
    }

    static boolean ночь(ServerLevel мир) {
        long t = мир.getDefaultClockTime() % 24000L;
        return t >= 12542L && t < 23460L;
    }
}

