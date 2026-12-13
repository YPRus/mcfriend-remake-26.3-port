/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Zones;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.donila.friend.data.SavedDataSupport;

public final class Presence
extends SavedData {
    private static final String ИМЯ = "mcfriend_presence";
    public static final SavedDataType<Presence> FACTORY = new SavedDataType<>(Identifier.withDefaultNamespace(ИМЯ), Presence::new, SavedDataSupport.codec(Presence::load, value -> value.writeNbt(new CompoundTag())), null);
    public static final long ПОЛУРАСПАД = 120000L;
    private static final int РЯДОМ = 6;
    private static final int КЛЕТКА = 2;
    private static final double ЗАБЫТО = 1.0;
    private final Map<UUID, Long2ObjectOpenHashMap<Копилка>> игроки = new HashMap<UUID, Long2ObjectOpenHashMap<Копилка>>();

    public static Presence of(ServerLevel level) {
        return SavedDataSupport.getOrCreate(level, FACTORY, ИМЯ, Presence::load);
    }

    public static void тик(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) {
            return;
        }
        for (ServerPlayer игрок : server.getPlayerList().getPlayers()) {
            if (игрок.isSpectator()) continue;
            ServerLevel level = игрок.level();
            BlockPos где = игрок.blockPosition();
            if (!Placed.of(level).естьРядом(где, 6)) continue;
            Presence.of(level).побыть(игрок.getUUID(), где, net.donila.friend.data.WeatherSupport.isNight(level) ? 2.0 : 1.0, level.getGameTime());
        }
        if (server.getTickCount() % 1200 == 0) {
            for (ServerLevel level : server.getAllLevels()) {
                Presence.of(level).подмести(level.getGameTime());
            }
        }
    }

    private static long клетка(BlockPos где) {
        return BlockPos.asLong((int)(где.getX() >> 2), (int)(где.getY() >> 2), (int)(где.getZ() >> 2));
    }

    private static double тает(double секунд, long было, long сейчас) {
        return секунд * Math.pow(0.5, (double)Math.max(0L, сейчас - было) / 120000.0);
    }

    public void побыть(UUID кто, BlockPos где, double секунд, long сейчас) {
        Копилка к = (Копилка)this.игроки.computeIfAbsent(кто, u -> new Long2ObjectOpenHashMap()).computeIfAbsent(Presence.клетка(где), ключ -> new Копилка());
        к.секунд = Presence.тает(к.секунд, к.тик, сейчас) + секунд;
        к.тик = сейчас;
        this.setDirty();
    }

    public double сколько(UUID кто, Zones.Зона зона, int запас, long сейчас) {
        double сумма = 0.0;
        for (Map.Entry<UUID, Long2ObjectOpenHashMap<Копилка>> игрок : this.игроки.entrySet()) {
            if (кто != null && !кто.equals(игрок.getKey())) continue;
            for (Long2ObjectMap.Entry е : игрок.getValue().long2ObjectEntrySet()) {
                long ключ = е.getLongKey();
                double cx = (double)(BlockPos.getX((long)ключ) << 2) + 2.0;
                double cy = (double)(BlockPos.getY((long)ключ) << 2) + 2.0;
                double cz = (double)(BlockPos.getZ((long)ключ) << 2) + 2.0;
                if (cy < (double)(зона.низ() - запас) || cy > (double)(зона.верх() + запас) || !HomeGuess.рядом(зона, cx, cz, запас)) continue;
                сумма += Presence.тает(((Копилка)е.getValue()).секунд, ((Копилка)е.getValue()).тик, сейчас);
            }
        }
        return сумма;
    }

    public long последний(UUID кто, double x, double z, int низ, int верх, double радиус) {
        Long2ObjectOpenHashMap<Копилка> клетки = this.игроки.get(кто);
        long когда = Long.MIN_VALUE;
        if (клетки == null) {
            return когда;
        }
        for (Long2ObjectMap.Entry е : клетки.long2ObjectEntrySet()) {
            long ключ = е.getLongKey();
            double cx = (double)(BlockPos.getX((long)ключ) << 2) + 2.0;
            double cy = (double)(BlockPos.getY((long)ключ) << 2) + 2.0;
            double cz = (double)(BlockPos.getZ((long)ключ) << 2) + 2.0;
            if (!(cy >= (double)низ - радиус) || !(cy <= (double)верх + радиус) || !(Math.hypot(cx - x, cz - z) <= радиус)) continue;
            когда = Math.max(когда, ((Копилка)е.getValue()).тик);
        }
        return когда;
    }

    public void подмести(long сейчас) {
        boolean было = false;
        for (Long2ObjectOpenHashMap<Копилка> клетки : this.игроки.values()) {
            было |= клетки.values().removeIf(к -> Presence.тает(к.секунд, к.тик, сейчас) < 1.0);
        }
        this.игроки.values().removeIf(Map::isEmpty);
        if (было) {
            this.setDirty();
        }
    }

    public CompoundTag writeNbt(CompoundTag nbt) {
        ListTag список = new ListTag();
        for (Map.Entry<UUID, Long2ObjectOpenHashMap<Копилка>> игрок : this.игроки.entrySet()) {
            int n = игрок.getValue().size();
            long[] ключи = new long[n];
            int[] секунды = new int[n];
            long[] тики = new long[n];
            int i = 0;
            for (Long2ObjectMap.Entry е : игрок.getValue().long2ObjectEntrySet()) {
                ключи[i] = е.getLongKey();
                секунды[i] = Float.floatToIntBits((float)((Копилка)е.getValue()).секунд);
                тики[i] = ((Копилка)е.getValue()).тик;
                ++i;
            }
            CompoundTag один = new CompoundTag();
            один.store("player", net.minecraft.core.UUIDUtil.CODEC, игрок.getKey());
            один.put("cells", (Tag)new LongArrayTag(ключи));
            один.put("seconds", (Tag)new IntArrayTag(секунды));
            один.put("ticks", (Tag)new LongArrayTag(тики));
            список.add(один);
        }
        nbt.put("players", (Tag)список);
        return nbt;
    }

    public static Presence load(CompoundTag tag) {
        Presence p = new Presence();
        ListTag список = tag.getListOrEmpty("players");
        for (int i = 0; i < список.size(); ++i) {
            CompoundTag один = список.getCompoundOrEmpty(i);
            long[] ключи = один.getLongArray("cells").orElse(new long[0]);
            int[] секунды = один.getIntArray("seconds").orElse(new int[0]);
            long[] тики = один.getLongArray("ticks").orElse(new long[0]);
            Long2ObjectOpenHashMap клетки = new Long2ObjectOpenHashMap();
            for (int j = 0; j < Math.min(ключи.length, Math.min(секунды.length, тики.length)); ++j) {
                Копилка к = new Копилка();
                к.секунд = Float.intBitsToFloat(секунды[j]);
                к.тик = тики[j];
                клетки.put(ключи[j], к);
            }
            if (клетки.isEmpty()) continue;
            p.игроки.put(один.read("player", net.minecraft.core.UUIDUtil.CODEC).orElseThrow(), (Long2ObjectOpenHashMap<Копилка>)клетки);
        }
        return p;
    }

    private static final class Копилка {
        double секунд;
        long тик;

        private Копилка() {
        }
    }
}

