package net.donila.friend.data;

import com.mojang.serialization.Codec;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;
import net.donila.friend.McFriend;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;

public final class SavedDataSupport {
    private SavedDataSupport() {}

    public static <T extends SavedData> Codec<T> codec(Function<CompoundTag, T> read, Function<T, CompoundTag> write) {
        return CompoundTag.CODEC.xmap(read, write);
    }

    public static <T extends SavedData> T getOrCreate(ServerLevel level, SavedDataType<T> type, String legacyName,
                                                       Function<CompoundTag, T> read) {
        SavedDataStorage storage = level.getDataStorage();
        T existing = storage.get(type);
        if (existing != null) return existing;

        Path legacy = level.getServer().getWorldPath(LevelResource.DATA).resolve(legacyName + ".dat");
        if (Files.isRegularFile(legacy)) {
            try {
                CompoundTag root = storage.readTagFromDisk(legacy, type.dataFixType(),
                    SharedConstants.getCurrentVersion().dataVersion().version());
                T migrated = read.apply(root.getCompoundOrEmpty("data"));
                storage.set(type, migrated);
                McFriend.LOGGER.info("Migrated saved data {} to namespaced 26.3 storage", legacyName);
                return migrated;
            } catch (Exception error) {
                McFriend.LOGGER.error("Could not migrate saved data {}", legacyName, error);
            }
        }
        return storage.computeIfAbsent(type);
    }
}
