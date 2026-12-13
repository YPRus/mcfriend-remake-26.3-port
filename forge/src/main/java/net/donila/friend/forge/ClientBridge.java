package net.donila.friend.forge;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Клиентская половина моста. Загружается только когда Dist.CLIENT. */
public final class ClientBridge {
    private ClientBridge() {}

    public static final List<Consumer<Minecraft>> CLIENT_TICK_POST = new ArrayList<>();
    // Forge 52.1 больше не публикует RenderGuiEvent; оставляем очередь, но не проигрываем её.
    public static final List<BiConsumer<net.minecraft.client.gui.GuiGraphics, net.minecraft.client.DeltaTracker>> HUD_RENDER = new ArrayList<>();
    public static final List<Consumer<net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext>> WORLD_RENDER = new ArrayList<>();
    public static final List<BiConsumer<ClientPacketListener, Minecraft>> CLIENT_DISCONNECT = new ArrayList<>();
    public static final List<KeyMapping> KEY_MAPPINGS = new ArrayList<>();
    public static final List<RendererRegistration> RENDERERS = new ArrayList<>();

    public interface RendererRegistration {
        void register(EntityRenderersEvent.RegisterRenderers event);
    }

    public static void init() {
        var bus = MinecraftForge.EVENT_BUS;
        bus.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase != TickEvent.Phase.END) return;
            for (var c : CLIENT_TICK_POST) {
                try { c.accept(Minecraft.getInstance()); }
                catch (Throwable t) { McFriendForge.LOGGER.error("mcfriend client tick failed", t); }
            }
        });
        bus.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            for (var c : CLIENT_DISCONNECT) {
                try { c.accept(connection, Minecraft.getInstance()); }
                catch (Throwable t) { McFriendForge.LOGGER.error("mcfriend client disconnect failed", t); }
            }
        });

        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener((RegisterKeyMappingsEvent e) -> KEY_MAPPINGS.forEach(e::register));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            for (var r : RENDERERS) {
                try { r.register(e); }
                catch (Throwable t) { McFriendForge.LOGGER.error("mcfriend renderer registration failed", t); }
            }
        });
        McFriendForge.LOGGER.info("Боря: клиентский мост инициализирован, renderers={}, keys={}",
                RENDERERS.size(), KEY_MAPPINGS.size());
    }

    public static <T extends Entity> void addRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        RENDERERS.add(e -> e.registerEntityRenderer(type, provider));
    }
}
