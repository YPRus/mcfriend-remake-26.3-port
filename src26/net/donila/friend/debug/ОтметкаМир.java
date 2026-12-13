/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.nio.file.CopyOption;
import java.util.Iterator;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.EntityType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;

public final class ОтметкаМир {
    static final int КУСКОВ = 2;
    private static final DateTimeFormatter КОГДА = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private ОтметкаМир() {
    }

    public static Path папка() {
        return FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("отметки");
    }

    public static void сохранить(MinecraftServer сервер, int номер) {
        long начал = System.nanoTime();
        try {
            long байт;
            Path куда = ОтметкаМир.папка().resolve(LocalDateTime.now().format(КОГДА) + "_" + номер);
            Files.createDirectories(куда, new FileAttribute[0]);
            LinkedHashMap<ServerLevel, Set<ChunkPos>> куски = new LinkedHashMap<ServerLevel, Set<ChunkPos>>();
            StringBuilder что = new StringBuilder();
            ServerLevel верх = сервер.overworld();
            что.append(String.format(Locale.ROOT, "отметка %d; мир «%s», зерно %d; игровое время %d, день %d, время дня %d, %s%n", номер, сервер.getWorldData().getLevelName(), верх.getSeed(), верх.getGameTime(), верх.getDefaultClockTime() / 24000L, верх.getDefaultClockTime() % 24000L, верх.isThundering() ? "гроза" : (верх.isRaining() ? "дождь" : "ясно")));
            for (ServerPlayer игрок : сервер.getPlayerList().getPlayers()) {
                ОтметкаМир.вокруг(куски, игрок.level(), игрок.chunkPosition());
                NbtIo.writeCompressed((CompoundTag)ОтметкаМир.слепок(игрок), (Path)куда.resolve("ты.nbt"));
                что.append(String.format(Locale.ROOT, "ты: %.2f %.2f %.2f, %s%n", игрок.getX(), игрок.getY(), игрок.getZ(), игрок.level().dimension().identifier()));
            }
            int борь = 0;
            for (ServerLevel мир : сервер.getAllLevels()) {
                for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, кто -> true)) {
                    ОтметкаМир.вокруг(куски, (ServerLevel)мир, боря.chunkPosition());
                    CompoundTag весь = ОтметкаМир.слепок(боря);
                    весь.putString("id", EntityType.getKey(боря.getType()).toString());
                    NbtIo.writeCompressed((CompoundTag)весь, (Path)куда.resolve("боря-" + ++борь + ".nbt"));
                    что.append(String.format(Locale.ROOT, "Боря %d: %.2f %.2f %.2f, %s, дело «%s»%n", борь, боря.getX(), боря.getY(), боря.getZ(), мир.dimension().identifier(), боря.tasks().now()));
                }
            }
            int всего = 0;
            for (Map.Entry<ServerLevel, Set<ChunkPos>> entry : куски.entrySet()) {
                ServerLevel мир = (ServerLevel)entry.getKey();
                ListTag список = new ListTag();
                for (ChunkPos p : entry.getValue()) {
                    LevelChunk кусок = мир.getChunkSource().getChunkNow(p.x(), p.z());
                    if (кусок == null) continue;
                    список.add(SerializableChunkData.copyOf(мир, (ChunkAccess)кусок).write());
                }
                CompoundTag всё = new CompoundTag();
                всё.putString("мир", мир.dimension().identifier().toString());
                всё.put("куски", (Tag)список);
                NbtIo.writeCompressed((CompoundTag)всё, (Path)куда.resolve("куски-" + ОтметкаМир.имяФайла(мир) + ".nbt"));
                всего += список.size();
                что.append(String.format(Locale.ROOT, "куски %s: %d из %d%n", мир.dimension().identifier(), список.size(), ((Set)entry.getValue()).size()));
            }
            верх.getDataStorage().scheduleSave().join();
            Path данные = сервер.getWorldPath(LevelResource.ROOT).resolve("data");
            Path path = куда.resolve("данные");
            Files.createDirectories(path, new FileAttribute[0]);
            if (Files.isDirectory(данные, new LinkOption[0])) {
                try (Stream<Path> файлы = Files.list(данные);){
                    Iterator<Path> итератор = файлы.iterator();
                    while (итератор.hasNext()) {
                        Path ф2 = итератор.next();
                        if (!ф2.getFileName().toString().startsWith("mcfriend_")) continue;
                        Files.copy(ф2, path.resolve(ф2.getFileName()), new CopyOption[0]);
                    }
                }
            }
            Files.writeString(куда.resolve("что.txt"), (CharSequence)что.toString(), new OpenOption[0]);
            try (Stream<Path> все = Files.walk(куда, new FileVisitOption[0]);){
                байт = все.filter(x$0 -> Files.isRegularFile(x$0, new LinkOption[0])).mapToLong(ф -> ф.toFile().length()).sum();
            }
            McFriend.LOGGER.info("ОТМЕТКА {} | снимок мира: {} — кусков {}, Борь {}, {} КБ, {} мс", new Object[]{номер, куда.getFileName(), всего, борь, байт / 1024L, (System.nanoTime() - начал) / 1000000L});
        }
        catch (Exception беда) {
            McFriend.LOGGER.warn("ОТМЕТКА {} | снимок мира не сохранился: {}", номер, беда.toString());
        }
    }

    private static CompoundTag слепок(net.minecraft.world.entity.Entity кто) {
        net.minecraft.world.level.storage.TagValueOutput вывод = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, кто.level().registryAccess());
        кто.saveWithoutId(вывод);
        return вывод.buildResult();
    }

    private static void вокруг(Map<ServerLevel, Set<ChunkPos>> куски, ServerLevel мир, ChunkPos середина) {
        Set свои = куски.computeIfAbsent(мир, м -> new LinkedHashSet());
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                свои.add(new ChunkPos(середина.x() + dx, середина.z() + dz));
            }
        }
    }

    private static String имяФайла(ServerLevel мир) {
        return мир.dimension().identifier().toString().replace(':', '_').replace('/', '_');
    }
}

