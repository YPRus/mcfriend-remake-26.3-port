/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.nio.file.CopyOption;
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
import net.minecraft.class_1299;
import net.minecraft.class_1923;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2507;
import net.minecraft.class_2520;
import net.minecraft.class_2791;
import net.minecraft.class_2818;
import net.minecraft.class_2852;
import net.minecraft.class_3218;
import net.minecraft.class_5218;
import net.minecraft.server.MinecraftServer;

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
            LinkedHashMap<class_3218, Set<class_1923>> куски = new LinkedHashMap<class_3218, Set<class_1923>>();
            StringBuilder что = new StringBuilder();
            class_3218 верх = сервер.method_30002();
            что.append(String.format(Locale.ROOT, "отметка %d; мир «%s», зерно %d; игровое время %d, день %d, время дня %d, %s%n", номер, сервер.method_27728().method_150(), верх.method_8412(), верх.method_8510(), верх.method_8532() / 24000L, верх.method_8532() % 24000L, верх.method_8546() ? "гроза" : (верх.method_8419() ? "дождь" : "ясно")));
            for (Object игрок : сервер.method_3760().method_14571()) {
                ОтметкаМир.вокруг(куски, игрок.method_51469(), игрок.method_31476());
                class_2507.method_30614((class_2487)игрок.method_5647(new class_2487()), (Path)куда.resolve("ты.nbt"));
                что.append(String.format(Locale.ROOT, "ты: %.2f %.2f %.2f, %s%n", игрок.method_23317(), игрок.method_23318(), игрок.method_23321(), игрок.method_51469().method_27983().method_29177()));
            }
            int борь = 0;
            for (Object мир : сервер.method_3738()) {
                for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, кто -> true)) {
                    ОтметкаМир.вокруг(куски, (class_3218)мир, боря.method_31476());
                    class_2487 весь = боря.method_5647(new class_2487());
                    весь.method_10582("id", class_1299.method_5890((class_1299)боря.method_5864()).toString());
                    class_2507.method_30614((class_2487)весь, (Path)куда.resolve("боря-" + ++борь + ".nbt"));
                    что.append(String.format(Locale.ROOT, "Боря %d: %.2f %.2f %.2f, %s, дело «%s»%n", борь, боря.method_23317(), боря.method_23318(), боря.method_23321(), мир.method_27983().method_29177(), боря.tasks().now()));
                }
            }
            int всего = 0;
            for (Map.Entry entry : куски.entrySet()) {
                class_3218 мир = (class_3218)entry.getKey();
                class_2499 список = new class_2499();
                for (class_1923 p : (Set)entry.getValue()) {
                    class_2818 кусок = мир.method_14178().method_21730(p.field_9181, p.field_9180);
                    if (кусок == null) continue;
                    список.add((Object)class_2852.method_12410((class_3218)мир, (class_2791)кусок));
                }
                class_2487 всё = new class_2487();
                всё.method_10582("мир", мир.method_27983().method_29177().toString());
                всё.method_10566("куски", (class_2520)список);
                class_2507.method_30614((class_2487)всё, (Path)куда.resolve("куски-" + ОтметкаМир.имяФайла(мир) + ".nbt"));
                всего += список.size();
                что.append(String.format(Locale.ROOT, "куски %s: %d из %d%n", мир.method_27983().method_29177(), список.size(), ((Set)entry.getValue()).size()));
            }
            верх.method_17983().method_125();
            Path данные = сервер.method_27050(class_5218.field_24188).resolve("data");
            Path path = куда.resolve("данные");
            Files.createDirectories(path, new FileAttribute[0]);
            if (Files.isDirectory(данные, new LinkOption[0])) {
                try (Stream<Path> файлы = Files.list(данные);){
                    for (Path ф2 : файлы::iterator) {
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
            McFriend.LOGGER.warn("ОТМЕТКА {} | снимок мира не сохранился: {}", (Object)номер, (Object)беда.toString());
        }
    }

    private static void вокруг(Map<class_3218, Set<class_1923>> куски, class_3218 мир, class_1923 середина) {
        Set свои = куски.computeIfAbsent(мир, м -> new LinkedHashSet());
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                свои.add(new class_1923(середина.field_9181 + dx, середина.field_9180 + dz));
            }
        }
    }

    private static String имяФайла(class_3218 мир) {
        return мир.method_27983().method_29177().toString().replace(':', '_').replace('/', '_');
    }
}

