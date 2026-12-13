/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wood;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.wood.Axes;
import net.donila.friend.wood.Trees;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.donila.friend.data.SavedDataSupport;
import net.minecraft.world.level.Level;

public final class Chops {
    static final int ПОМНИТ = 5;
    public static final long ПЕРЕРЫВ = 600L;
    private static volatile Помнит сейчас = new Помнит();

    private Chops() {
    }

    public static void register() {
        ServerLevelEvents.LOAD.register((сервер, мир) -> {
            if (мир.dimension() == Level.OVERWORLD) {
                сейчас = Помнит.of(мир);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(сервер -> {
            сейчас = new Помнит();
        });
        PlayerBlockBreakEvents.AFTER.register((мир, игрок, где, что, блок) -> {
            ServerLevel сервер;
            ServerPlayer кто;
            block5: {
                block4: {
                    if (!(игрок instanceof ServerPlayer)) break block4;
                    кто = (ServerPlayer)игрок;
                    if (!(мир instanceof ServerLevel)) break block4;
                    сервер = (ServerLevel)мир;
                    if (Trees.бревно(что)) break block5;
                }
                return;
            }
            if (!Chops.листваРядом(сервер, где)) {
                return;
            }
            Помнит.of(сервер).рубка(кто.getUUID(), new Рубка(сервер.getGameTime(), где.immutable(), что.getBlock(), Axes.ступень(кто.getMainHandItem())));
        });
    }

    static boolean листваРядом(ServerLevel мир, BlockPos где) {
        for (BlockPos p : BlockPos.betweenClosed((BlockPos)где.offset(-2, -1, -2), (BlockPos)где.offset(2, 3, 2))) {
            if (!Trees.живаяЛиства(мир.getBlockState(p))) continue;
            return true;
        }
        return false;
    }

    public static Set<Block> породы(ServerLevel мир, UUID кто) {
        Object object;
        LinkedHashSet<Block> породы = new LinkedHashSet<Block>(Помнит.of(мир).породы(кто));
        if (кто != null && (object = мир.getPlayerByUUID(кто)) instanceof ServerPlayer) {
            ServerPlayer игрок = (ServerPlayer)object;
            for (ItemStack s : игрок.getInventory().getNonEquipmentItems()) {
                Item item;
                if (!s.typeHolder().is(ItemTags.LOGS) || !((item = s.getItem()) instanceof BlockItem)) continue;
                BlockItem б = (BlockItem)item;
                породы.add(б.getBlock());
            }
        }
        return породы;
    }

    public static long серия(UUID кто) {
        return сейчас.серия(кто);
    }

    public static void забыть(UUID кто) {
        сейчас.забыть(кто);
    }

    public static void рубил(ServerPlayer кто, BlockPos где, Block порода, int топор) {
        Помнит.of(кто.level()).рубка(кто.getUUID(), new Рубка(кто.level().getGameTime(), где.immutable(), порода, топор));
    }

    public static Рубка последняя(UUID кто) {
        return сейчас.последняя(кто);
    }

    public static final class Помнит
    extends SavedData {
        static final String ИМЯ = "mcfriend_chops";
        static final SavedDataType<Помнит> FACTORY = new SavedDataType<>(Identifier.withDefaultNamespace(ИМЯ), Помнит::new, SavedDataSupport.codec(Помнит::load, value -> value.writeNbt(new CompoundTag())), null);
        private final Map<UUID, Deque<Identifier>> породы = new HashMap<UUID, Deque<Identifier>>();
        private final Map<UUID, Deque<Рубка>> рубки = new HashMap<UUID, Deque<Рубка>>();
        private final Map<UUID, Long> серии = new HashMap<UUID, Long>();
        static final String РУБКИ = "рубки";
        static final String СЕРИИ = "серии";

        public static Помнит of(ServerLevel мир) {
            return SavedDataSupport.getOrCreate(мир.getServer().overworld(), FACTORY, ИМЯ, Помнит::load);
        }

        void рубка(UUID кто, Рубка р) {
            Deque мои = this.рубки.computeIfAbsent(кто, к -> new ArrayDeque());
            if (мои.isEmpty() || р.когда() - ((Рубка)мои.peekFirst()).когда() > 600L) {
                this.серии.put(кто, р.когда());
            }
            мои.addFirst(р);
            while (мои.size() > 40) {
                мои.removeLast();
            }
            this.срубил(кто, р.порода());
            this.setDirty();
        }

        Рубка последняя(UUID кто) {
            Deque<Рубка> мои = this.рубки.get(кто);
            return мои == null || мои.isEmpty() ? null : мои.peekFirst();
        }

        long серия(UUID кто) {
            return this.серии.getOrDefault(кто, -1L);
        }

        void забыть(UUID кто) {
            boolean было = this.рубки.remove(кто) != null;
            if (было |= this.серии.remove(кто) != null) {
                this.setDirty();
            }
        }

        void срубил(UUID кто, Block порода) {
            Deque мои;
            Identifier имя = BuiltInRegistries.BLOCK.getKey(порода);
            if (имя.equals((мои = this.породы.computeIfAbsent(кто, к -> new ArrayDeque())).peekFirst())) {
                return;
            }
            мои.remove(имя);
            мои.addFirst(имя);
            while (мои.size() > 5) {
                мои.removeLast();
            }
            this.setDirty();
        }

        public List<Block> породы(UUID кто) {
            ArrayList<Block> всё = new ArrayList<Block>();
            for (Identifier имя : (Deque<Identifier>)this.породы.getOrDefault(кто, new ArrayDeque<Identifier>())) {
                BuiltInRegistries.BLOCK.getOptional(имя).ifPresent(всё::add);
            }
            return всё;
        }

        public CompoundTag writeNbt(CompoundTag nbt) {
            for (Map.Entry<UUID, Deque<Identifier>> entry : this.породы.entrySet()) {
                ListTag ListTag = new ListTag();
                for (Identifier имя : entry.getValue()) {
                    ListTag.add(StringTag.valueOf((String)имя.toString()));
                }
                nbt.put(entry.getKey().toString(), (Tag)ListTag);
            }
            CompoundTag рубки = new CompoundTag();
            for (Map.Entry<UUID, Deque<Рубка>> entry : this.рубки.entrySet()) {
                ListTag список = new ListTag();
                for (Рубка р : entry.getValue()) {
                    CompoundTag одна = new CompoundTag();
                    одна.putLong("когда", р.когда());
                    одна.putLong("где", р.где().asLong());
                    одна.putString("порода", BuiltInRegistries.BLOCK.getKey(р.порода()).toString());
                    одна.putInt("топор", р.топор());
                    список.add(одна);
                }
                рубки.put(entry.getKey().toString(), (Tag)список);
            }
            nbt.put(РУБКИ, (Tag)рубки);
            CompoundTag CompoundTag = new CompoundTag();
            this.серии.forEach((кто, с) -> CompoundTag.putLong(кто.toString(), с.longValue()));
            nbt.put(СЕРИИ, (Tag)CompoundTag);
            return nbt;
        }

        public static Помнит load(CompoundTag tag) {
            Identifier имя;
            Помнит п = new Помнит();
            CompoundTag рубки = tag.getCompoundOrEmpty(РУБКИ);
            for (String кто : рубки.keySet()) {
                try {
                    ArrayDeque<Рубка> мои = new ArrayDeque<Рубка>();
                    for (Tag т : рубки.getListOrEmpty(кто)) {
                        CompoundTag одна = (CompoundTag)т;
                        имя = Identifier.tryParse((String)одна.getStringOr("порода", ""));
                        Block порода = имя == null ? null : (Block)BuiltInRegistries.BLOCK.getOptional(имя).orElse(null);
                        if (порода == null) continue;
                        мои.addLast(new Рубка(одна.getLongOr("когда", 0L), BlockPos.of((long)одна.getLongOr("где", 0L)), порода, одна.getIntOr("топор", 0)));
                    }
                    п.рубки.put(UUID.fromString(кто), мои);
                }
                catch (IllegalArgumentException мои) {}
            }
            CompoundTag серии = tag.getCompoundOrEmpty(СЕРИИ);
            for (String кто : серии.keySet()) {
                try {
                    п.серии.put(UUID.fromString(кто), серии.getLongOr(кто, 0L));
                }
                catch (IllegalArgumentException illegalArgumentException) {}
            }
            for (String кто : tag.keySet()) {
                try {
                    ArrayDeque<Identifier> мои = new ArrayDeque<Identifier>();
                    for (Tag т : tag.getListOrEmpty(кто)) {
                        имя = Identifier.tryParse((String)т.asString().orElse(""));
                        if (имя == null) continue;
                        мои.addLast(имя);
                    }
                    п.породы.put(UUID.fromString(кто), мои);
                }
                catch (IllegalArgumentException illegalArgumentException) {}
            }
            return п;
        }
    }

    public record Рубка(long когда, BlockPos где, Block порода, int топор) {
    }
}

