/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.donila.friend.data.SavedDataSupport;

public final class OwnLoading
extends SavedData {
    private static final String ИМЯ = "mcfriend_own_loading";
    public static final SavedDataType<OwnLoading> FACTORY = new SavedDataType<>(Identifier.withDefaultNamespace(ИМЯ), OwnLoading::new, SavedDataSupport.codec(OwnLoading::load, value -> value.writeNbt(new CompoundTag())), null);
    /**
     * 26.3 ticket types are value records: the old (name, comparator) pair is gone and the loader asks for
     * loading + simulation flags only. Neither ticket is persisted, so no registry entry is needed.
     */
    public static final TicketType БИЛЕТ = new TicketType(TicketType.NO_TIMEOUT, TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION);
    private static final int БУДИТЬ = 1200;
    public static final TicketType БУДИЛЬНИК = new TicketType(1200L, TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION);
    private final Map<UUID, Long> где = new HashMap<UUID, Long>();
    private final Map<ChunkTicket, Integer> живыеБилеты = new HashMap<>();

    private record ChunkTicket(ChunkPos chunk, int radius) {}

    public static OwnLoading of(ServerLevel level) {
        return SavedDataSupport.getOrCreate(level, FACTORY, ИМЯ, OwnLoading::load);
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(OwnLoading::разбудить);
    }

    private static void разбудить(MinecraftServer server) {
        int радиус = Settings.get().ownLoading();
        for (ServerLevel level : server.getAllLevels()) {
            for (Map.Entry<UUID, Long> е : OwnLoading.of((ServerLevel)level).где.entrySet()) {
                ChunkPos кусок = ChunkPos.unpack(е.getValue().longValue());
                level.getChunkSource().addTicketWithRadius(БУДИЛЬНИК, кусок, радиус);
                McFriend.LOGGER.info("Своя прогрузка: бужу место Бори {} в {}, кусок {}", new Object[]{е.getKey(), level.dimension().identifier(), кусок});
            }
        }
    }

    static void держать(BoryaEntity боря) {
        ServerLevel level = (ServerLevel)боря.level();
        ChunkPos здесь = боря.chunkPosition();
        int радиус = Settings.get().ownLoading();
        if (здесь.equals(боря.билетГде) && радиус == боря.билетРадиус) {
            return;
        }
        OwnLoading данные = OwnLoading.of(level);
        // В 26.3 билет не содержит UUID. Два Бори в одном чанке делят билет.
        ChunkTicket новый = new ChunkTicket(здесь, радиус);
        if (данные.живыеБилеты.merge(новый, 1, Integer::sum) == 1) {
            level.getChunkSource().addTicketWithRadius(БИЛЕТ, здесь, радиус);
        }
        if (боря.билетГде != null) {
            данные.снятьБилет(level.getChunkSource(), боря);
        }
        боря.билетГде = здесь;
        боря.билетРадиус = радиус;
        данные.где.put(боря.getUUID(), здесь.pack());
        данные.setDirty();
    }

    static void отпустить(BoryaEntity боря, Entity.RemovalReason почему) {
        ServerLevel level = (ServerLevel)боря.level();
        OwnLoading данные = OwnLoading.of(level);
        if (боря.билетГде != null) {
            данные.снятьБилет(level.getChunkSource(), боря);
            боря.билетГде = null;
        }
        if (почему == Entity.RemovalReason.UNLOADED_TO_CHUNK || почему == Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
            return;
        }
        if (данные.где.remove(боря.getUUID()) != null) {
            данные.setDirty();
        }
    }

    private void снятьБилет(ServerChunkCache куски, BoryaEntity боря) {
        ChunkTicket билет = new ChunkTicket(боря.билетГде, боря.билетРадиус);
        Integer осталось = this.живыеБилеты.computeIfPresent(билет, (ключ, число) -> число <= 1 ? null : число - 1);
        if (осталось == null) {
            куски.removeTicketWithRadius(БИЛЕТ, билет.chunk(), билет.radius());
        }
    }

    public CompoundTag writeNbt(CompoundTag nbt) {
        CompoundTag все = new CompoundTag();
        for (Map.Entry<UUID, Long> е : this.где.entrySet()) {
            все.putLong(е.getKey().toString(), е.getValue().longValue());
        }
        nbt.put("borya", (Tag)все);
        return nbt;
    }

    public static OwnLoading load(CompoundTag tag) {
        OwnLoading данные = new OwnLoading();
        CompoundTag все = tag.getCompoundOrEmpty("borya");
        for (String ключ : все.keySet()) {
            try {
                данные.где.put(UUID.fromString(ключ), все.getLongOr(ключ, 0L));
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
        return данные;
    }
}

