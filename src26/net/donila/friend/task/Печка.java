/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.ЗапасЖелеза;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gameevent.GameEvent;

public final class Печка {
    public static final int ДАЛЬ = 32;
    public static final int БУЛЫЖНИКА = 8;
    static final int ВХОД = 0;
    static final int ТОПЛИВО = 1;
    static final int ВЫХОД = 2;
    static final int УГОЛЬ_ГОРИТ = 1600;
    static final int ДОСКА_ГОРИТ = 300;
    private static final Map<BlockPos, Сломал> СЛОМАЛ = new HashMap<BlockPos, Сломал>();

    private Печка() {
    }

    static AbstractFurnaceBlockEntity тут(ServerLevel мир, BlockPos p) {
        AbstractFurnaceBlockEntity печь;
        if (p == null || !мир.getBlockState(p).is(Blocks.FURNACE)) {
            return null;
        }
        BlockEntity be = мир.getBlockEntity(p);
        return be instanceof AbstractFurnaceBlockEntity ? (печь = (AbstractFurnaceBlockEntity)be) : null;
    }

    /** Для еды годится и печка, и коптильня: в коптильне мясо жарится вдвое быстрее. */
    static boolean дляЕды(BlockState s) {
        return s.is(Blocks.FURNACE) || s.is(Blocks.SMOKER);
    }

    static AbstractFurnaceBlockEntity тутЕда(ServerLevel мир, BlockPos p) {
        if (p == null || !Печка.дляЕды(мир.getBlockState(p))) {
            return null;
        }
        BlockEntity be = мир.getBlockEntity(p);
        return be instanceof AbstractFurnaceBlockEntity ? (AbstractFurnaceBlockEntity)be : null;
    }

    static boolean свободнаЕда(ServerLevel мир, BlockPos p) {
        AbstractFurnaceBlockEntity печь = Печка.тутЕда(мир, p);
        if (печь == null || !печь.getItem(0).isEmpty() || !печь.getItem(2).isEmpty()) {
            return false;
        }
        for (Direction d : Direction.values()) {
            if (!мир.getBlockState(p.relative(d)).is(Blocks.HOPPER)) continue;
            return false;
        }
        return true;
    }

    static BlockPos свободнаяРядомЕда(ServerLevel мир, BlockPos где, BlockPos кроме) {
        BlockPos лучшая = null;
        double ближе = 1024.0;
        for (int кx = SectionPos.blockToSectionCoord((int)(где.getX() - 32)); кx <= SectionPos.blockToSectionCoord((int)(где.getX() + 32)); ++кx) {
            for (int кz = SectionPos.blockToSectionCoord((int)(где.getZ() - 32)); кz <= SectionPos.blockToSectionCoord((int)(где.getZ() + 32)); ++кz) {
                LevelChunk кусок = мир.getChunkSource().getChunkNow(кx, кz);
                if (кусок == null) continue;
                LevelChunkSection[] части = кусок.getSections();
                for (int ч = 0; ч < части.length; ++ч) {
                    LevelChunkSection часть = части[ч];
                    int низЧасти = SectionPos.sectionToBlockCoord((int)(кусок.getMinSectionY() + ч));
                    if (часть == null || часть.hasOnlyAir() || Math.abs(низЧасти + 8 - где.getY()) > 24 || !часть.maybeHas(Печка::дляЕды)) continue;
                    for (int x = 0; x < 16; ++x) {
                        for (int y = 0; y < 16; ++y) {
                            for (int z = 0; z < 16; ++z) {
                                BlockPos p;
                                double д;
                                if (!Печка.дляЕды(часть.getBlockState(x, y, z)) || !((д = (p = new BlockPos(SectionPos.sectionToBlockCoord((int)кx) + x, низЧасти + y, SectionPos.sectionToBlockCoord((int)кz) + z)).distSqr((Vec3i)где)) <= ближе) || p.equals(кроме) || !Печка.свободнаЕда(мир, p)) continue;
                                ближе = д;
                                лучшая = p;
                            }
                        }
                    }
                }
            }
        }
        return лучшая;
    }

    static int руды(AbstractFurnaceBlockEntity печь) {
        ItemStack s = печь.getItem(0);
        return ЖелезныеВещи.сырьё(s) ? s.getCount() : 0;
    }

    static int слитков(AbstractFurnaceBlockEntity печь) {
        ItemStack s = печь.getItem(2);
        return ЖелезныеВещи.слиток(s) ? s.getCount() : 0;
    }

    static int горит(ServerLevel мир, AbstractFurnaceBlockEntity печь) {
        return печь.saveWithoutMetadata(мир.registryAccess()).getIntOr("lit_time_remaining", 0);
    }

    /**
     * 26.3 заменил {@code AbstractFurnaceBlockEntity#createFuelTimeMap} компонентом
     * {@code DataComponents.COOKING_FUEL}. Здесь берём ту же полную длительность горения предмета;
     * контекстные (loot-зависимые) значения горения в ванильных данных не используются.
     */
    static int топливо(Item вещь) {
        return Печка.топливо(new ItemStack(вещь));
    }

    static int топливо(ItemStack вещь) {
        net.minecraft.world.item.component.CookingFuel топливо = вещь.get(net.minecraft.core.component.DataComponents.COOKING_FUEL);
        if (топливо == null) {
            return 0;
        }
        net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt порция = топливо.burnTime();
        if (порция instanceof net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt.Constant) {
            return ((net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt.Constant)порция).value();
        }
        return 0;
    }

    static int огня(ServerLevel мир, AbstractFurnaceBlockEntity печь) {
        ItemStack s = печь.getItem(1);
        return Печка.горит(мир, печь) + s.getCount() * Печка.топливо(s);
    }

    static boolean свободна(ServerLevel мир, BlockPos p) {
        AbstractFurnaceBlockEntity печь = Печка.тут(мир, p);
        if (печь == null || !печь.getItem(0).isEmpty() || !печь.getItem(2).isEmpty()) {
            return false;
        }
        for (Direction d : Direction.values()) {
            if (!мир.getBlockState(p.relative(d)).is(Blocks.HOPPER)) continue;
            return false;
        }
        return true;
    }

    static BlockPos свободнаяРядом(ServerLevel мир, BlockPos где, BlockPos кроме) {
        BlockPos лучшая = null;
        double ближе = 1024.0;
        for (int кx = SectionPos.blockToSectionCoord((int)(где.getX() - 32)); кx <= SectionPos.blockToSectionCoord((int)(где.getX() + 32)); ++кx) {
            for (int кz = SectionPos.blockToSectionCoord((int)(где.getZ() - 32)); кz <= SectionPos.blockToSectionCoord((int)(где.getZ() + 32)); ++кz) {
                LevelChunk кусок = мир.getChunkSource().getChunkNow(кx, кz);
                if (кусок == null) continue;
                LevelChunkSection[] части = кусок.getSections();
                for (int ч = 0; ч < части.length; ++ч) {
                    LevelChunkSection часть = части[ч];
                    int низЧасти = SectionPos.sectionToBlockCoord((int)(кусок.getMinSectionY() + ч));
                    if (часть == null || часть.hasOnlyAir() || Math.abs(низЧасти + 8 - где.getY()) > 24 || !часть.maybeHas(s -> s.is(Blocks.FURNACE))) continue;
                    for (int x = 0; x < 16; ++x) {
                        for (int y = 0; y < 16; ++y) {
                            for (int z = 0; z < 16; ++z) {
                                BlockPos p;
                                double д;
                                if (!часть.getBlockState(x, y, z).is(Blocks.FURNACE) || !((д = (p = new BlockPos(SectionPos.sectionToBlockCoord((int)кx) + x, низЧасти + y, SectionPos.sectionToBlockCoord((int)кz) + z)).distSqr((Vec3i)где)) <= ближе) || p.equals(кроме) || !Печка.свободна(мир, p)) continue;
                                ближе = д;
                                лучшая = p;
                            }
                        }
                    }
                }
            }
        }
        return лучшая;
    }

    static BlockPos выбрать(BoryaEntity who, ServerLevel мир, BlockPos уДома) {
        ЗапасЖелеза ж = who.запасЖелеза();
        if (ж.плавит() != null) {
            return Печка.тут(мир, ж.плавит()) != null ? ж.плавит() : null;
        }
        BlockPos своя = ж.печка();
        if (своя != null && мир.isInWorldBounds(своя)) {
            if (Печка.тут(мир, своя) == null) {
                ж.печка(null, false);
            } else if (Печка.свободна(мир, своя)) {
                return своя;
            }
        }
        return Печка.свободнаяРядом(мир, уДома, null);
    }

    static boolean вМешке(BoryaEntity who) {
        return Box.has(who.bag(), s -> (s.getItem() == Items.FURNACE));
    }

    static boolean сделать(BoryaEntity who, ServerLevel мир) {
        if (!ДеревянныеВещи.вынутьКамень(who, 8)) {
            return false;
        }
        ItemStack остаток = who.stow(new ItemStack((ItemLike)Items.FURNACE));
        if (!остаток.isEmpty()) {
            who.drop(остаток, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
        McFriend.LOGGER.info("Боря: железо — сделал печку из {} булыжника", 8);
        return true;
    }

    static boolean поставить(BoryaEntity who, ServerLevel мир, BlockPos где) {
        if (!ДеревянныеВещи.можноПоставить(мир, who, где) || Toss.take(who.bag(), new ItemStack((ItemLike)Items.FURNACE), 1).isEmpty()) {
            return false;
        }
        if (!мир.getBlockState(где).isAir()) {
            мир.destroyBlock(где, false, (Entity)who, 512);
        }
        Direction к = Direction.getApproximateNearest((double)(who.getX() - ((double)где.getX() + 0.5)), (double)0.0, (double)(who.getZ() - ((double)где.getZ() + 0.5)));
        BlockState s = (BlockState)Blocks.FURNACE.defaultBlockState().setValue((Property)AbstractFurnaceBlock.FACING, (Comparable)(к.getAxis().isHorizontal() ? к : Direction.NORTH));
        мир.setBlock(где, s, 3);
        мир.playSound(null, где, s.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0f, 0.8f);
        мир.gameEvent((Holder)GameEvent.BLOCK_PLACE, где, GameEvent.Context.of((Entity)who, (BlockState)s));
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        return true;
    }

    static boolean забрать(BoryaEntity who, ServerLevel мир, BlockPos где) {
        AbstractFurnaceBlockEntity печь = Печка.тут(мир, где);
        if (печь == null || !печь.isEmpty()) {
            return false;
        }
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        мир.destroyBlock(где, false, (Entity)who, 512);
        ItemStack остаток = who.stow(new ItemStack((ItemLike)Items.FURNACE));
        if (!остаток.isEmpty()) {
            who.drop(остаток, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
        return true;
    }

    static int положитьРуду(BoryaEntity who, AbstractFurnaceBlockEntity печь, int сколько) {
        Item вид;
        ItemStack вход = печь.getItem(0);
        if (!вход.isEmpty() && !ЖелезныеВещи.сырьё(вход)) {
            return 0;
        }
        Container мешок = who.bag();
        Item item = вид = вход.isEmpty() ? Печка.чегоБольше(мешок, ЖелезныеВещи::сырьё) : вход.getItem();
        if (вид == null) {
            return 0;
        }
        int место = вход.isEmpty() ? new ItemStack((ItemLike)вид).getMaxStackSize() : вход.getMaxStackSize() - вход.getCount();
        ItemStack взял = Toss.take(мешок, new ItemStack((ItemLike)вид), Math.min(сколько, место));
        if (взял.isEmpty()) {
            return 0;
        }
        if (вход.isEmpty()) {
            печь.setItem(0, взял);
        } else {
            вход.grow(взял.getCount());
            печь.setChanged();
        }
        return взял.getCount();
    }

    private static Item чегоБольше(Container мешок, Predicate<ItemStack> что) {
        HashMap<Item, Integer> счёт = new HashMap<Item, Integer>();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            ItemStack s = мешок.getItem(i);
            if (s.isEmpty() || !что.test(s)) continue;
            счёт.merge(s.getItem(), s.getCount(), Integer::sum);
        }
        return счёт.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);
    }

    static boolean топить(BoryaEntity who, ServerLevel мир, AbstractFurnaceBlockEntity печь, int руды) {
        Item уголь;
        int надо = руды * 200 - Печка.огня(мир, печь);
        if (надо <= 0) {
            return true;
        }
        Container мешок = who.bag();
        ItemStack топка = печь.getItem(1);
        уголь = топка.isEmpty() ? Печка.чегоБольше(мешок, ЖелезныеВещи::уголь) : (ЖелезныеВещи.уголь(топка) ? топка.getItem() : null);
        if (уголь != null) {
            надо -= Печка.доложить(who, мир, печь, уголь, (надо + 1600 - 1) / 1600) * 1600;
            топка = печь.getItem(1);
        }
        if (надо <= 0) {
            return true;
        }
        if (надо > 0 && (топка.isEmpty() || ДеревянныеВещи.доска(топка))) {
            Item доска;
            int досок = (надо + 300 - 1) / 300;
            ДеревянныеВещи.вДоски(who, мир, досок);
            Item item = доска = топка.isEmpty() ? Печка.чегоБольше(мешок, ДеревянныеВещи::доска) : топка.getItem();
            if (доска != null) {
                надо -= Печка.доложить(who, мир, печь, доска, досок) * 300;
            }
        }
        // Палки тоже горят (по 100 тиков): раньше без угля и досок Боря
        // отказывался жарить мясо, хотя палок у него полный мешок.
        if (надо > 0 && (топка.isEmpty() || (топка.getItem() == Items.STICK))) {
            int палок = (надо + 100 - 1) / 100;
            Item палка = топка.isEmpty() ? Печка.чегоБольше(мешок, s -> (s.getItem() == Items.STICK)) : топка.getItem();
            if (палка != null) {
                надо -= Печка.доложить(who, мир, печь, палка, палок) * 100;
            }
        }
        return надо <= 0;
    }

    private static int доложить(BoryaEntity who, ServerLevel мир, AbstractFurnaceBlockEntity печь, Item что, int сколько) {
        ItemStack топка = печь.getItem(1);
        if (!топка.isEmpty() && !(топка.getItem() == что)) {
            return 0;
        }
        int место = топка.isEmpty() ? new ItemStack((ItemLike)что).getMaxStackSize() : топка.getMaxStackSize() - топка.getCount();
        ItemStack взял = Toss.take(who.bag(), new ItemStack((ItemLike)что), Math.min(сколько, место));
        if (взял.isEmpty()) {
            return 0;
        }
        if (топка.isEmpty()) {
            печь.setItem(1, взял);
        } else {
            топка.grow(взял.getCount());
            печь.setChanged();
        }
        who.запасЖелеза().положилТопливо(мир, что);
        McFriend.LOGGER.info("Боря: железо — положил в печку топливо: {} × {}", взял.getCount(), что);
        return взял.getCount();
    }

    static boolean естьЧемТопить(BoryaEntity who) {
        return ЖелезныеВещи.угляУНего(who) > 0
            || ДеревянныеВещи.вМешке(who).вДосках() > 0
            || net.donila.friend.box.Box.count(who.bag(), s -> (s.getItem() == Items.STICK)) > 0;
    }

    static int взятьСлитки(BoryaEntity who, AbstractFurnaceBlockEntity печь, int сколько) {
        ItemStack выход = печь.getItem(2);
        if (!ЖелезныеВещи.слиток(выход) || сколько <= 0) {
            return 0;
        }
        int n = Math.min(сколько, выход.getCount());
        ItemStack остаток = who.stow(выход.split(n));
        if (!остаток.isEmpty()) {
            выход.grow(остаток.getCount());
        }
        печь.setChanged();
        return n - остаток.getCount();
    }

    static void убратьМоё(ServerLevel мир, BlockPos где, int сколько) {
        AbstractFurnaceBlockEntity печь = Печка.тут(мир, где);
        if (печь == null) {
            return;
        }
        int осталось = сколько;
        ItemStack выход = печь.getItem(2);
        if (ЖелезныеВещи.слиток(выход)) {
            int n = Math.min(осталось, выход.getCount());
            выход.shrink(n);
            осталось -= n;
        }
        ItemStack вход = печь.getItem(0);
        if (осталось > 0 && ЖелезныеВещи.сырьё(вход)) {
            вход.shrink(Math.min(осталось, вход.getCount()));
        }
        печь.setChanged();
    }

    static ServerPlayer ктоУПечки(ServerLevel мир, BlockPos p) {
        Vec3 центр = Vec3.atCenterOf((Vec3i)p);
        ServerPlayer сМеню = null;
        ServerPlayer ближний = null;
        double ближеМеню = 64.0;
        double ближе = 36.0;
        for (ServerPlayer игрок : мир.players()) {
            if (игрок.isSpectator() || !игрок.isAlive()) continue;
            double д = игрок.distanceToSqr(центр);
            if (игрок.containerMenu instanceof AbstractFurnaceMenu && д <= ближеМеню) {
                ближеМеню = д;
                сМеню = игрок;
            }
            if (!(д <= ближе)) continue;
            ближе = д;
            ближний = игрок;
        }
        return сМеню != null ? сМеню : ближний;
    }

    static int отнять(ServerPlayer игрок, ЗапасЖелеза.Что что, Item вещь, int сколько) {
        int осталось = сколько;
        ItemStack вРуке = игрок.containerMenu.getCarried();
        if (Печка.подходит(вРуке, что, вещь)) {
            int n = Math.min(осталось, вРуке.getCount());
            вРуке.shrink(n);
            осталось -= n;
        }
        Inventory инвентарь = игрок.getInventory();
        for (int круг = 0; круг < 2 && осталось > 0; ++круг) {
            for (int i = 0; i < инвентарь.getContainerSize() && осталось > 0; ++i) {
                boolean годится;
                ItemStack s = инвентарь.getItem(i);
                годится = круг == 0 ? Печка.подходит(s, что, вещь) : (что != ЗапасЖелеза.Что.ТОПЛИВО && ЖелезныеВещи.железо(s));
                if (s.isEmpty() || !годится) continue;
                int n = Math.min(осталось, s.getCount());
                s.shrink(n);
                осталось -= n;
            }
        }
        инвентарь.setChanged();
        игрок.containerMenu.broadcastChanges();
        игрок.inventoryMenu.broadcastChanges();
        return сколько - осталось;
    }

    private static boolean подходит(ItemStack s, ЗапасЖелеза.Что что, Item вещь) {
        if (s.isEmpty()) {
            return false;
        }
        return switch (что) {
            default -> throw new MatchException(null, null);
            case ЗапасЖелеза.Что.СЛИТКИ -> ЖелезныеВещи.слиток(s);
            case ЗапасЖелеза.Что.РУДА -> ЖелезныеВещи.сырьё(s);
            case ЗапасЖелеза.Что.ТОПЛИВО -> s.is(вещь);
        };
    }

    public static void сломал(Level level, Player игрок, BlockPos где, BlockState что) {
        ServerLevel мир;
        block3: {
            block2: {
                if (!(level instanceof ServerLevel)) break block2;
                мир = (ServerLevel)level;
                if ((что.getBlock() == Blocks.FURNACE)) break block3;
            }
            return;
        }
        long сейчас = мир.getGameTime();
        СЛОМАЛ.values().removeIf(с -> сейчас - с.когда() > 200L || сейчас < с.когда());
        СЛОМАЛ.put(где.immutable(), new Сломал(игрок.getUUID(), сейчас));
    }

    static UUID ктоСломал(ServerLevel мир, BlockPos где) {
        Сломал с = СЛОМАЛ.remove(где);
        return с != null && мир.getGameTime() - с.когда() <= 200L && мир.getGameTime() >= с.когда() ? с.кто() : null;
    }

    private record Сломал(UUID кто, long когда) {
    }
}

