/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;

public final class PlayerTrace {
    private static final DateTimeFormatter ИМЯ = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final DateTimeFormatter ЧАСЫ = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Map<UUID, BufferedWriter> ПИШЕМ = new HashMap<UUID, BufferedWriter>();

    private PlayerTrace() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> dispatcher.register((LiteralArgumentBuilder)Commands.literal((String)"запись").executes(c -> {
            ServerPlayer кто = ((CommandSourceStack)c.getSource()).getPlayerOrException();
            ((CommandSourceStack)c.getSource()).sendSuccess(() -> Component.literal((String)PlayerTrace.переключить(кто)), false);
            return 1;
        })));
        ServerTickEvents.END_SERVER_TICK.register(PlayerTrace::тик);
        ServerLifecycleEvents.SERVER_STOPPING.register(сервер -> PlayerTrace.закрытьВсё());
        // Автозапись при входе убрана: раньше она включалась для каждого
        // игрока без спроса и писала координаты на диск 10 раз в секунду
        // (flush в главном потоке). Теперь запись — только по /запись.
        ServerPlayConnectionEvents.DISCONNECT.register((связь, сервер) -> {
            BufferedWriter был = ПИШЕМ.remove(связь.getPlayer().getUUID());
            if (был != null) {
                PlayerTrace.закрыть(был);
            }
        });
        PlayerBlockBreakEvents.AFTER.register((мир, игрок, где, что, блок) -> {
            if (игрок instanceof ServerPlayer) {
                ServerPlayer кто = (ServerPlayer)игрок;
                PlayerTrace.строка(кто, String.format(Locale.ROOT, "ломает %d %d %d %d %s", кто.level().getGameTime(), где.getX(), где.getY(), где.getZ(), PlayerTrace.имя(что.getBlock())));
            }
        });
        UseBlockCallback.EVENT.register((игрок, мир, рука, удар) -> {
            if (!мир.isClientSide() && игрок instanceof ServerPlayer) {
                ServerPlayer кто = (ServerPlayer)игрок;
                BlockPos где = удар.getBlockPos();
                PlayerTrace.строка(кто, String.format(Locale.ROOT, "ставит %d %s | нажал %d %d %d %s | там %s", кто.level().getGameTime(), PlayerTrace.предмет(игрок.getItemInHand(рука)), где.getX(), где.getY(), где.getZ(), удар.getDirection().getName(), PlayerTrace.имя(мир.getBlockState(где).getBlock())));
            }
            return InteractionResult.PASS;
        });
        UseItemCallback.EVENT.register((игрок, мир, рука) -> {
            if (!мир.isClientSide() && игрок instanceof ServerPlayer) {
                ServerPlayer кто = (ServerPlayer)игрок;
                PlayerTrace.строка(кто, String.format(Locale.ROOT, "жмёт %d %s", кто.level().getGameTime(), PlayerTrace.предмет(игрок.getItemInHand(рука))));
            }
            return InteractionResult.PASS;
        });
    }

    private static String переключить(ServerPlayer кто) {
        BufferedWriter был = ПИШЕМ.remove(кто.getUUID());
        if (был != null) {
            PlayerTrace.закрыть(был);
            return "Запись выключена.";
        }
        String файл = PlayerTrace.начать(кто);
        return файл.startsWith("Не вышло") ? файл : "Запись включена: " + файл + ". Выключить — /запись.";
    }

    private static String начать(ServerPlayer кто) {
        try {
            Path папка = FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("игрок");
            Files.createDirectories(папка, new FileAttribute[0]);
            Path файл = папка.resolve(LocalDateTime.now().format(ИМЯ) + ".txt");
            BufferedWriter в = Files.newBufferedWriter(файл, StandardCharsets.UTF_8, new OpenOption[0]);
            в.write("# запись игрока " + кто.getName().getString() + ", мир " + String.valueOf(кто.level().dimension().identifier()) + ", начало " + String.valueOf(LocalDateTime.now()) + "\n");
            ПИШЕМ.put(кто.getUUID(), в);
            McFriend.LOGGER.info("Запись игрока: {}", файл);
            return файл.getFileName().toString();
        }
        catch (IOException ошибка) {
            return "Не вышло завести файл записи: " + ошибка.getMessage();
        }
    }

    private static void тик(MinecraftServer сервер) {
        if (ПИШЕМ.isEmpty() || сервер.getTickCount() % 2 != 0) {
            return;
        }
        for (ServerPlayer кто : сервер.getPlayerList().getPlayers()) {
            if (!ПИШЕМ.containsKey(кто.getUUID())) continue;
            PlayerTrace.строка(кто, String.format(Locale.ROOT, "т %d %.2f %.2f %.2f %.0f %.0f | вода %s голова %s воздух %d земля %s крадётся %s бежит %s плывёт %s | хп %.1f | %s", кто.level().getGameTime(), кто.getX(), кто.getY(), кто.getZ(), Float.valueOf(кто.getYRot()), Float.valueOf(кто.getXRot()), PlayerTrace.да(кто.isInWater()), PlayerTrace.да(кто.isEyeInFluid(FluidTags.WATER)), кто.getAirSupply(), PlayerTrace.да(кто.onGround()), PlayerTrace.да(кто.isShiftKeyDown()), PlayerTrace.да(кто.isSprinting()), PlayerTrace.да(кто.isSwimming()), Float.valueOf(кто.getHealth()), PlayerTrace.предмет(кто.getMainHandItem())));
        }
    }

    private static void строка(ServerPlayer кто, String текст) {
        BufferedWriter в = ПИШЕМ.get(кто.getUUID());
        if (в == null) {
            return;
        }
        try {
            в.write(LocalTime.now().format(ЧАСЫ));
            в.write(32);
            в.write(текст);
            в.write(10);
            в.flush();
        }
        catch (IOException ошибка) {
            ПИШЕМ.remove(кто.getUUID());
            PlayerTrace.закрыть(в);
        }
    }

    private static void закрытьВсё() {
        for (BufferedWriter в : ПИШЕМ.values()) {
            PlayerTrace.закрыть(в);
        }
        ПИШЕМ.clear();
    }

    private static void закрыть(BufferedWriter в) {
        try {
            в.close();
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    private static String да(boolean б) {
        return б ? "да" : "нет";
    }

    private static String имя(Block блок) {
        return BuiltInRegistries.BLOCK.getKey(блок).getPath();
    }

    private static String предмет(ItemStack что) {
        return что.isEmpty() ? "пусто" : BuiltInRegistries.ITEM.getKey(что.getItem()).getPath() + "×" + что.getCount();
    }
}

