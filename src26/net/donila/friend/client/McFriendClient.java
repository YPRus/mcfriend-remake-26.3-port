/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.client.BedPawRenderer;
import net.donila.friend.client.BoryaBagScreen;
import net.donila.friend.client.BoryaRenderer;
import net.donila.friend.client.BoxRenderer;
import net.donila.friend.client.BubbleHud;
import net.donila.friend.client.Bubbles;
import net.donila.friend.client.ChiselRenderer;
import net.donila.friend.client.EyesDebugRenderer;
import net.donila.friend.client.FaceLayer;
import net.donila.friend.client.FrameMeter;
import net.donila.friend.client.FriendRenderer;
import net.donila.friend.client.MarkScreen;
import net.donila.friend.client.PathDebugRenderer;
import net.donila.friend.client.PeeperRenderer;
import net.donila.friend.client.PlacedRenderer;
import net.donila.friend.client.RouteDebugRenderer;
import net.donila.friend.client.Tracer;
import net.donila.friend.client.WalkerRenderer;
import net.donila.friend.client.WalkerWatch;
import net.donila.friend.client.okno.ОкноБориКлиент;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.mind.Settings;
import net.donila.friend.client.wheel.WheelScreen;
import net.donila.friend.client.ВерстакПризрак;
import net.donila.friend.client.КамераПовтора;
import net.donila.friend.client.МирЗагруженКлиент;
import net.donila.friend.client.ПроверкаКлиент;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.ChiselMode;
import net.donila.friend.debug.HoldKeys;
import net.donila.friend.debug.PathReport;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.TraceMode;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.face.Peepers;
import net.donila.friend.home.BoryaBeds;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.PlacedMarks;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.skills.WorldSkills;
import net.donila.friend.skills.ОкноШахты;
import net.donila.friend.task.ВерстакПоказ;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelShow;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

@Environment(value=EnvType.CLIENT)
public class McFriendClient
implements ClientModInitializer {
    private static KeyMapping toggleEyes;
    private static KeyMapping togglePaths;
    private static KeyMapping toggleRoute;
    private static KeyMapping togglePlaced;
    private static KeyMapping openSkills;
    private static KeyMapping openWheel;
    private static KeyMapping openMark;
    private static KeyMapping lowGraphicsKey;
    private static KeyMapping revealSkillsKey;

    /**
     * 26.3 сделал категорию клавиш объектом KeyMapping.Category (идентификатор +
     * языковой ключ key.categories.<ns>.<path>). Регистрируем один раз и
     * переиспользуем во всех наших привязках.
     */
    public static final KeyMapping.Category КАТЕГОРИЯ = KeyMapping.Category.register(McFriend.id("category"));

    /**
     * Раньше команда «/показать_навыки» и клавиша P открывали все ступени
     * Боя и Шахты, даже без очков — игрок думал, что навыки уже выданы.
     * Теперь она только синхронизирует окно с реально открытыми ступенями
     * и ничего не разблокирует.
     */
    public static void показатьНавыки(Minecraft client) {
        FightProgress.показатьСтупень(Math.max(1, Math.min(5, FightProgress.ступень())));
        MineProgress.показатьСтупень(Math.max(1, Math.min(5, MineProgress.ступень())));
        for (String ветка : new String[]{"borya", "garden", "herd", "friend", "build"}) {
            SkillTiers.показать(ветка, Math.max(1, Math.min(5, SkillTiers.ступень(ветка))));
        }
        System.out.println("[Боря] Окно навыков синхронизировано с открытыми ступенями");
        if (client.player != null) {
            client.player.sendSystemMessage((Component)Component.literal(net.donila.friend.talk.Язык.т("Показаны только уже открытые навыки (/показать_навыки)")));
        }
    }

    public void onInitializeClient() {
        // Нельзя читать MinecraftClient.getInstance().options прямо здесь:
        // клиентский entrypoint вызывается из конструктора MinecraftClient,
        // когда поле options ещё null (краш 1.5.8). Ставим язык на первом тике.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options != null) {
                net.donila.friend.talk.Язык.установить(client.options.languageCode);
            }
        });
        EntityRendererRegistry.register(ModEntities.FRIEND, FriendRenderer::new);
        EntityRendererRegistry.register(ModEntities.WALKER, WalkerRenderer::new);
        EntityRendererRegistry.register(ModEntities.BORYA, BoryaRenderer::new);
        MenuScreens.register(BoryaBag.ТИП, BoryaBagScreen::new);
        MenuScreens.register(net.donila.friend.entity.ЗаказДобычиМеню.ТИП, ЗаказДобычиScreen::new);
        EntityRendererRegistry.register(Peepers.PEEPER, PeeperRenderer::new);
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            toggleEyes = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mcfriend.toggle_eyes", InputConstants.Type.KEYBOARD, 295, КАТЕГОРИЯ));
            togglePaths = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mcfriend.toggle_paths", InputConstants.Type.KEYBOARD, 296, КАТЕГОРИЯ));
            toggleRoute = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mcfriend.toggle_route", InputConstants.Type.KEYBOARD, 297, КАТЕГОРИЯ));
            togglePlaced = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mcfriend.toggle_placed", InputConstants.Type.KEYBOARD, 298, КАТЕГОРИЯ));
        }
        SkillsScreen.клавиша = openSkills = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mcfriend.skills", InputConstants.Type.KEYBOARD, 75, КАТЕГОРИЯ));
        WheelScreen.клавиша = openWheel = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mcfriend.wheel", InputConstants.Type.KEYBOARD, 82, КАТЕГОРИЯ));
        ПроверкаКлиент.register();
        openMark = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mcfriend.mark", InputConstants.Type.KEYBOARD, 66, КАТЕГОРИЯ));
        lowGraphicsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mcfriend.low_graphics", InputConstants.Type.KEYBOARD, 71, КАТЕГОРИЯ));
        revealSkillsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mcfriend.reveal_skills", InputConstants.Type.KEYBOARD, 80, КАТЕГОРИЯ));
        ОкноБориКлиент.register();
        net.donila.friend.client.skills.SkillPurchasesClient.register();
        ClientPlayNetworking.registerGlobalReceiver(ОкноШахты.TYPE, (payload, context) -> context.client().execute(() -> {
            SkillsScreen.шахтуСразу = true;
        }));
        ClientPlayNetworking.registerGlobalReceiver(WheelShow.TYPE, (payload, context) -> context.client().execute(() -> {
            if (context.client().gui.screen() == null) {
                context.client().gui.setScreen((Screen)new WheelScreen((WheelShow)payload));
            }
        }));
        ClientPlayNetworking.registerGlobalReceiver(PathReport.TYPE, (payload, context) -> context.client().execute(() -> PathDebugRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(RouteReport.TYPE, (payload, context) -> context.client().execute(() -> RouteDebugRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(ChiselMode.TYPE, (payload, context) -> context.client().execute(() -> ChiselRenderer.showing(payload.on())));
        ClientPlayNetworking.registerGlobalReceiver(TraceMode.TYPE, (payload, context) -> context.client().execute(() -> Tracer.set(context.client(), payload.on())));
        ClientPlayNetworking.registerGlobalReceiver(BoxReport.TYPE, (payload, context) -> context.client().execute(() -> BoxRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(PlacedMarks.TYPE, (payload, context) -> context.client().execute(() -> PlacedRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(BoryaBeds.TYPE, (payload, context) -> context.client().execute(() -> BedPawRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(ВерстакПоказ.TYPE, (payload, context) -> context.client().execute(() -> ВерстакПризрак.показ(payload.on(), payload.печка())));
        ClientPlayNetworking.registerGlobalReceiver(HomeZones.TYPE, (payload, context) -> context.client().execute(() -> PlacedRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(HoldKeys.TYPE, (payload, context) -> context.client().execute(() -> {
            Minecraft client = context.client();
            client.options.keyUp.setDown(payload.forward());
            client.options.keySprint.setDown(payload.sprint());
            client.options.keyJump.setDown(payload.jump());
            if (client.player != null) {
                client.player.setSprinting(payload.sprint());
            }
        }));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            net.donila.friend.client.camera.БоряКамера.выйти(client);
            PathDebugRenderer.forget();
            RouteDebugRenderer.forget();
            BoxRenderer.forget();
            PlacedRenderer.forget();
            BedPawRenderer.forget();
            ВерстакПризрак.forget();
            client.options.keyUp.setDown(false);
            client.options.keySprint.setDown(false);
            client.options.keyJump.setDown(false);
        });
        net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback.EVENT.register((команды, среда) ->
            команды.register(net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal("показать_навыки")
                .executes(с -> {
                    McFriendClient.показатьНавыки(net.minecraft.client.Minecraft.getInstance());
                    return 1;
                })));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (revealSkillsKey != null && revealSkillsKey.consumeClick()) {
                McFriendClient.показатьНавыки(client);
            }
            if (lowGraphicsKey != null && lowGraphicsKey.consumeClick()) {
                Settings s = Settings.get();
                s.lowGraphics = !s.lowGraphics;
                s.save();
                if (client.player != null) {
                    client.player.sendSystemMessage((Component)Component.literal(s.lowGraphics ? net.donila.friend.talk.Язык.т("Лёгкая графика: ВКЛ") : net.donila.friend.talk.Язык.т("Лёгкая графика: ВЫКЛ")));
                }
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(Bubbles::слушать);
        ClientTickEvents.END_CLIENT_TICK.register(net.donila.friend.client.camera.БоряКамера::тик);
        ClientTickEvents.END_CLIENT_TICK.register(МирЗагруженКлиент::тик);
        КамераПовтора.init();
        HudElementRegistry.addLast(McFriend.id("bubble_hud"), (холст, доля) -> BubbleHud.draw(холст));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            net.donila.friend.client.skills.SkillPurchasesClient.tick(client);
            WalkerWatch.tick(client);
            Tracer.tick(client);
            boolean можно = SkillsScreen.можноОткрыть(client);
            while (openSkills.consumeClick()) {
                if (!можно || client.gui.screen() != null) continue;
                client.gui.setScreen((Screen)new SkillsScreen());
            }
            if (client.gui.screen() == null && client.player != null) {
                MineProgress.вИгре();
            }
            if (SkillsScreen.шахтуСразу && client.player != null) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen((Screen)new SkillsScreen());
                } else {
                    Screen patt0$temp = client.gui.screen();
                    if (patt0$temp instanceof SkillsScreen) {
                        SkillsScreen главный = (SkillsScreen)patt0$temp;
                        главный.шахтуЕслиМожно();
                    }
                }
            }
            while (openMark.consumeClick()) {
                if (client.gui.screen() != null || client.player == null) continue;
                MarkScreen.открыть(client);
            }
            boolean колесоМожно = WheelScreen.можноОткрыть(client);
            while (openWheel.consumeClick()) {
                BlockHitResult блок;
                if (!колесоМожно || client.gui.screen() != null || client.player == null) continue;
                HitResult patt0$temp = client.hitResult;
                long смотрю = patt0$temp instanceof BlockHitResult && (блок = (BlockHitResult)patt0$temp).getType() == HitResult.Type.BLOCK ? блок.getBlockPos().asLong() : Long.MIN_VALUE;
                ClientPlayNetworking.send((CustomPacketPayload)new WheelAsk(смотрю));
            }
            while (togglePlaced != null && togglePlaced.consumeClick()) {
                int режим = PlacedRenderer.toggle();
                if (client.player == null) continue;
                LocalPlayer LocalPlayer = client.player;
                LocalPlayer.sendOverlayMessage((Component)Component.literal((String)(switch (режим) {
                    case 1 -> net.donila.friend.talk.Язык.т("[дом] поставленное игроком");
                    case 2 -> net.donila.friend.talk.Язык.т("[дом] примерная зона");
                    default -> net.donila.friend.talk.Язык.т("[дом] скрыто");
                })));
            }
            PlacedRenderer.tick(client);
            while (toggleRoute != null && toggleRoute.consumeClick()) {
                int mode = RouteDebugRenderer.cycle();
                FaceLayer.lasers(mode != 0);
                if (client.player == null) continue;
                LocalPlayer LocalPlayer = client.player;
                LocalPlayer.sendOverlayMessage((Component)Component.literal((String)(switch (mode) {
                    case 1 -> net.donila.friend.talk.Язык.т("[маршрут] плитки");
                    case 2 -> net.donila.friend.talk.Язык.т("[маршрут] плитки с номерами");
                    default -> net.donila.friend.talk.Язык.т("[маршрут] выключено");
                })));
            }
            while (togglePaths != null && togglePaths.consumeClick()) {
                PathDebugRenderer.toggle();
                if (client.player == null) continue;
                client.player.sendOverlayMessage((Component)Component.literal((String)(PathDebugRenderer.isEnabled() ? net.donila.friend.talk.Язык.т("[маршруты] показ включён") : net.donila.friend.talk.Язык.т("[маршруты] показ выключен"))));
            }
            while (toggleEyes != null && toggleEyes.consumeClick()) {
                EyesDebugRenderer.toggle();
                if (client.player == null) continue;
                client.player.sendOverlayMessage((Component)Component.literal((String)(EyesDebugRenderer.isEnabled() ? net.donila.friend.talk.Язык.т("[глаза] показ фильтров включён") : net.donila.friend.talk.Язык.т("[глаза] показ фильтров выключен"))));
            }
        });
        LevelRenderEvents.COLLECT_SUBMITS.register(FrameMeter::frame);
        LevelRenderEvents.COLLECT_SUBMITS.register(ChiselRenderer::render);
        LevelRenderEvents.COLLECT_SUBMITS.register(EyesDebugRenderer::render);
        LevelRenderEvents.COLLECT_SUBMITS.register(PathDebugRenderer::render);
        LevelRenderEvents.COLLECT_SUBMITS.register(BoxRenderer::render);
        LevelRenderEvents.COLLECT_SUBMITS.register(RouteDebugRenderer::render);
        LevelRenderEvents.COLLECT_SUBMITS.register(PlacedRenderer::render);
        LevelRenderEvents.COLLECT_SUBMITS.register(BedPawRenderer::render);
        LevelRenderEvents.COLLECT_SUBMITS.register(ВерстакПризрак::render);
    }
}
