package net.donila.friend.neoforge;

import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("mcfriend")
public final class McFriendNeoForge {
    public static final Logger LOGGER = LoggerFactory.getLogger("mcfriend");
    public static volatile boolean registering = false;

    public McFriendNeoForge() {
        LOGGER.info("Боря: инициализация NeoForge-порта");
        Bridge.init();
        try {
            registering = true;
            new net.donila.friend.McFriend().onInitialize();
        } catch (Throwable t) {
            LOGGER.error("Боря: ошибка инициализации серверной части", t);
        } finally {
            registering = false;
        }
        if (FMLEnvironment.dist.isClient()) {
            try {
                ClientBridge.init();
                new net.donila.friend.client.McFriendClient().onInitializeClient();
            } catch (Throwable t) {
                LOGGER.error("Боря: ошибка инициализации клиентской части", t);
            }
        }
    }
}
