/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class Stamp
extends Item {
    private static final Path FOLDER = Path.of("Z:/polygon/следы", new String[0]);
    private static final Map<UUID, Integer> PICKED = new HashMap<UUID, Integer>();
    private static final int MAX_BLOCKS = 20000;

    public Stamp(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult useOnBlock(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (level.isClientSide() || player == null) {
            return InteractionResult.SUCCESS;
        }
        List<Path> worlds = Stamp.worlds(player);
        if (worlds.isEmpty()) {
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            Stamp.next(player, worlds);
            return InteractionResult.SUCCESS;
        }
        this.put(level, player, worlds.get(Stamp.pick(player, worlds)), context.getClickedPos().above());
        return InteractionResult.SUCCESS;
    }

    public InteractionResult use(Level Level, Player user, InteractionHand InteractionHand) {
        ItemStack held = user.getItemInHand(InteractionHand);
        if (Level.isClientSide()) {
            return InteractionResult.SUCCESS.heldItemTransformedTo(held);
        }
        List<Path> worlds = Stamp.worlds(user);
        if (worlds.isEmpty()) {
            return InteractionResult.SUCCESS.heldItemTransformedTo(held);
        }
        int now = Stamp.pick(user, worlds);
        Stamp.say(user, "Оттиск. Выбран: " + Stamp.name(worlds.get(now)), ChatFormatting.GOLD);
        for (int i = 0; i < worlds.size(); ++i) {
            Stamp.say(user, (i == now ? "  > " : "    ") + Stamp.name(worlds.get(i)), i == now ? ChatFormatting.YELLOW : ChatFormatting.GRAY);
        }
        Stamp.say(user, "тычок по блоку — поставить, шифт-тычок — следующий", ChatFormatting.DARK_GRAY);
        return InteractionResult.SUCCESS.heldItemTransformedTo(held);
    }

    private void put(Level level, Player player, Path file, BlockPos where) {
        JsonObject root;
        try {
            root = JsonParser.parseString((String)Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        catch (IOException e) {
            Stamp.say(player, "не прочёлся файл: " + e.getMessage(), ChatFormatting.RED);
            return;
        }
        JsonArray blocks = root.getAsJsonObject("мир").getAsJsonArray("блоки");
        if (blocks.size() > 20000) {
            Stamp.say(player, "слишком большой мир: " + blocks.size() + " блоков, предел 20000", ChatFormatting.RED);
            return;
        }
        int lowX = Integer.MAX_VALUE;
        int lowY = Integer.MAX_VALUE;
        int lowZ = Integer.MAX_VALUE;
        for (JsonElement each : blocks) {
            JsonArray at = each.getAsJsonObject().getAsJsonArray("м");
            lowX = Math.min(lowX, at.get(0).getAsInt());
            lowY = Math.min(lowY, at.get(1).getAsInt());
            lowZ = Math.min(lowZ, at.get(2).getAsInt());
        }
        int shiftX = where.getX() - lowX;
        int shiftY = where.getY() - lowY;
        int shiftZ = where.getZ() - lowZ;
        int placed = 0;
        int failed = 0;
        for (JsonElement each : blocks) {
            JsonObject block = each.getAsJsonObject();
            JsonArray at = block.getAsJsonArray("м");
            BlockPos to = new BlockPos(at.get(0).getAsInt() + shiftX, at.get(1).getAsInt() + shiftY, at.get(2).getAsInt() + shiftZ);
            BlockState state = Stamp.state(block);
            if (state == null) {
                ++failed;
                continue;
            }
            level.setBlock(to, state, 3);
            ++placed;
        }
        Stamp.mark(level, root, "старт", shiftX, shiftY, shiftZ, Blocks.STAINED_GLASS.lime());
        Stamp.mark(level, root, "цель", shiftX, shiftY, shiftZ, Blocks.STAINED_GLASS.red());
        Stamp.say(player, "Поставлен «" + Stamp.name(file) + "»: блоков " + placed + (String)(failed > 0 ? ", не понял " + failed : ""), ChatFormatting.GREEN);
        Stamp.say(player, "зелёный столбик — начало, красный — цель", ChatFormatting.GRAY);
        McFriend.LOGGER.info("Оттиск: {} — {} блоков в {}", new Object[]{Stamp.name(file), placed, where});
    }

    private static BlockState state(JsonObject block) {
        if (block.has("состояние")) {
            try {
                return BlockStateParser.parseForBlock((HolderLookup)BuiltInRegistries.BLOCK, (String)block.get("состояние").getAsString(), (boolean)false).blockState();
            }
            catch (Exception e) {
                return null;
            }
        }
        if (!block.has("id")) {
            return null;
        }
        Optional<Block> found = BuiltInRegistries.BLOCK.getOptional(Identifier.parse((String)block.get("id").getAsString()));
        return found.map(Block::defaultBlockState).orElse(null);
    }

    private static void mark(Level level, JsonObject root, String which, int shiftX, int shiftY, int shiftZ, Block glass) {
        JsonObject search = root.getAsJsonObject("поиск");
        if (search == null || !search.has(which)) {
            return;
        }
        JsonArray at = search.getAsJsonArray(which);
        BlockPos to = new BlockPos(at.get(0).getAsInt() + shiftX, at.get(1).getAsInt() + shiftY, at.get(2).getAsInt() + shiftZ);
        for (int up = 0; up < 3; ++up) {
            BlockPos cell = to.above(up);
            if (!level.getBlockState(cell).isAir()) continue;
            level.setBlock(cell, glass.defaultBlockState(), 3);
        }
    }

    private static List<Path> worlds(Player player) {
        ArrayList<Path> out = new ArrayList<Path>();
        try (Stream<Path> list = Files.list(FOLDER);){
            list.filter(each -> {
                String name = each.getFileName().toString();
                return name.startsWith("след-") && name.endsWith(".json");
            }).sorted().forEach(out::add);
        }
        catch (IOException e) {
            Stamp.say(player, "не читается папка " + String.valueOf(FOLDER) + ": " + e.getMessage(), ChatFormatting.RED);
        }
        if (out.isEmpty()) {
            Stamp.say(player, "в " + String.valueOf(FOLDER) + " нет ни одного следа", ChatFormatting.RED);
        }
        return out;
    }

    private static int pick(Player player, List<Path> worlds) {
        return PICKED.getOrDefault(player.getUUID(), 0) % worlds.size();
    }

    private static void next(Player player, List<Path> worlds) {
        int now = (Stamp.pick(player, worlds) + 1) % worlds.size();
        PICKED.put(player.getUUID(), now);
        Stamp.say(player, "Оттиск: выбран «" + Stamp.name(worlds.get(now)) + "»", ChatFormatting.YELLOW);
    }

    private static String name(Path file) {
        String full = file.getFileName().toString();
        return full.substring("след-".length(), full.length() - ".json".length());
    }

    private static void say(Player player, String what, ChatFormatting colour) {
        player.sendSystemMessage((Component)Component.literal((String)what).withStyle(colour));
    }
}

