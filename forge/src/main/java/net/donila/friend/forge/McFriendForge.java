package net.donila.friend.forge;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Точка входа Forge-порта. Вся игровая логика берётся из переименованного
 * байткода Fabric-мода (tiny-remapper), шимы net.fabricmc.* переводят её API
 * в события/сеть/регистрации Forge.
 */
@Mod(McFriendForge.MOD_ID)
public final class McFriendForge {
    public static final String MOD_ID = "mcfriend";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static boolean gameInitialized;
    private static boolean clientInitialized;

    public McFriendForge() {
        LOGGER.info("Боря: инициализация Forge-порта");
        Bridge.init();
        initGame();
        FMLJavaModLoadingContext.get().getModEventBus().addListener(
                (net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent e) -> initClient());
    }

    public static void initGame() {
        if (gameInitialized) return;
        gameInitialized = true;
        var registries = RegistryAccessHack.unfreeze();
        try {
            new net.donila.friend.McFriend().onInitialize();
            Bridge.registerPayloads();
            LOGGER.info("Боря: игровая логика Fabric ({} классов) инициализирована", "полная");
        } catch (Throwable t) {
            LOGGER.error("Боря: ошибка инициализации серверной части", t);
        } finally {
            RegistryAccessHack.refreeze(registries);
        }
    }

    private static void initClient() {
        if (!FMLEnvironment.dist.isClient() || clientInitialized) return;
        clientInitialized = true;
        try {
            ClientBridge.init();
            new net.donila.friend.client.McFriendClient().onInitializeClient();
        } catch (Throwable t) {
            LOGGER.error("Боря: ошибка инициализации клиентской части", t);
        }
    }

}
