/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import java.io.IOException;
import java.util.function.Function;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Проверка;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.server.MinecraftServer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.storage.LevelStorageSource;

@Environment(value=EnvType.CLIENT)
public final class ПроверкаКлиент {
    private static KeyMapping клавиша;
    private static int вошёлТиков;
    private static final int ДАТЬ_ПРОГРУЗИТЬСЯ = 40;
    private static boolean удалитьУход;
    private static int удалитьЧерез;

    private ПроверкаКлиент() {
    }

    public static void register() {
        if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
            return;
        }
        клавиша = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mcfriend.check", InputConstants.Type.KEYBOARD, 79, McFriendClient.КАТЕГОРИЯ));
        ClientTickEvents.END_CLIENT_TICK.register(ПроверкаКлиент::тик);
        ScreenEvents.AFTER_INIT.register((игра, экран, ширина, высота) -> {
            if (экран instanceof TitleScreen) {
                ScreenKeyboardEvents.afterKeyPress((Screen)экран).register((э, событие) -> {
                    if (клавиша.matches(событие) && игра.gui.screen() == э) {
                        if (событие.hasControlDown() && событие.hasShiftDown()) {
                            ПроверкаКлиент.открытьУход(игра);
                        } else {
                            ПроверкаКлиент.открыть(игра);
                        }
                    }
                });
            }
        });
    }

    private static void тик(Minecraft игра) {
        IntegratedServer идёт = игра.getSingleplayerServer();
        if (идёт != null && Проверка.мусорный((MinecraftServer)идёт)) {
            удалитьУход = true;
        }
        if (удалитьУход && идёт == null && игра.gui.screen() instanceof TitleScreen && --удалитьЧерез <= 0) {
            удалитьЧерез = 20;
            boolean bl = удалитьУход = !ПроверкаКлиент.удалитьМирУхода(игра);
        }
        while (клавиша.consumeClick()) {
            if (игра.gui.screen() != null || игра.player == null) continue;
            ПроверкаКлиент.поставить(игра, InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT));
        }
        if (вошёлТиков >= 0 && игра.player != null && игра.gui.screen() == null && ++вошёлТиков >= 40) {
            вошёлТиков = -1;
            ПроверкаКлиент.поставить(игра, false);
        }
    }

    private static void поставить(Minecraft игра, boolean дальше) {
        IntegratedServer сервер = игра.getSingleplayerServer();
        if (сервер != null) {
            сервер.execute(() -> Проверка.клавиша((MinecraftServer)сервер, дальше));
        }
    }

    private static void открытьУход(Minecraft игра) {
        if (!ПроверкаКлиент.удалитьМирУхода(игра)) {
            return;
        }
        вошёлТиков = 0;
        LevelSettings настройки = new LevelSettings("Боря: проверка ухода", GameType.SURVIVAL, new LevelSettings.DifficultySettings(Difficulty.NORMAL, false, false), true, WorldDataConfiguration.DEFAULT);
        Function<HolderLookup.Provider, WorldDimensions> измерения = WorldPresets::createNormalWorldDimensions;
        игра.createWorldOpenFlows().createFreshLevel("borya-uhod-proverka", настройки, new WorldOptions(20261031L, true, false), измерения, (Screen)new TitleScreen());
    }

    private static boolean удалитьМирУхода(Minecraft игра) {
        if (!игра.getLevelSource().levelExists("borya-uhod-proverka")) {
            return true;
        }
        try (LevelStorageSource.LevelStorageAccess доступ = игра.getLevelSource().createAccess("borya-uhod-proverka")) {
            доступ.deleteLevel();
            McFriend.LOGGER.info("ПРОВЕРКА | мусорный мир «{}» удалён", "Боря: проверка ухода");
            return true;
        }
        catch (IOException | RuntimeException беда) {
            McFriend.LOGGER.warn("ПРОВЕРКА | мусорный мир «{}» не удалил: {}", "Боря: проверка ухода", беда.toString());
            return false;
        }
    }

    private static void открыть(Minecraft игра) {
        вошёлТиков = 0;
        if (игра.getLevelSource().levelExists("Проверка")) {
            игра.createWorldOpenFlows().openWorld("Проверка", () -> игра.gui.setScreen((Screen)new TitleScreen()));
            return;
        }
        LevelSettings настройки = new LevelSettings("Проверка", GameType.SURVIVAL, new LevelSettings.DifficultySettings(Difficulty.NORMAL, false, false), true, WorldDataConfiguration.DEFAULT);
        Function<HolderLookup.Provider, WorldDimensions> измерения = WorldPresets::createNormalWorldDimensions;
        игра.createWorldOpenFlows().createFreshLevel("Проверка", настройки, new WorldOptions(20261031L, true, false), измерения, (Screen)new TitleScreen());
    }

    static {
        вошёлТиков = -1;
    }
}

