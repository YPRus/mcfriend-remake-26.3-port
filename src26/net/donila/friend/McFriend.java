/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend;

import java.util.Comparator;
import net.donila.friend.debug.BoryaCommand;
import net.donila.friend.debug.BugReport;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.ChiselMode;
import net.donila.friend.debug.ChiselTest;
import net.donila.friend.debug.HoldKeys;
import net.donila.friend.debug.HomePlots;
import net.donila.friend.debug.JumpTest;
import net.donila.friend.debug.Panel;
import net.donila.friend.debug.PathReport;
import net.donila.friend.debug.PlayerTrace;
import net.donila.friend.debug.Replay;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.SkillsCommand;
import net.donila.friend.debug.SkillsPanel;
import net.donila.friend.debug.SpeedTest;
import net.donila.friend.debug.TickMeter;
import net.donila.friend.debug.TraceMode;
import net.donila.friend.debug.VillagerInBed;
import net.donila.friend.debug.WeatherPanel;
import net.donila.friend.debug.ЛогБеты;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.OwnLoading;
import net.donila.friend.entity.ЗлыеВокругБори;
import net.donila.friend.entity.Появление;
import net.donila.friend.face.Peepers;
import net.donila.friend.home.BoryaBedSync;
import net.donila.friend.home.BoryaBeds;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.Placed;
import net.donila.friend.home.PlacedAsk;
import net.donila.friend.home.PlacedMarks;
import net.donila.friend.home.Presence;
import net.donila.friend.item.ModItems;
import net.donila.friend.mind.Settings;
import net.donila.friend.okno.ОкноБориСервер;
import net.donila.friend.place.Watch;
import net.donila.friend.place.ЦелитсяВБорю;
import net.donila.friend.skills.WorldSkills;
import net.donila.friend.skills.ОкноШахты;
import net.donila.friend.talk.ChatWithBorya;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Sounds;
import net.donila.friend.talk.Talk;
import net.donila.friend.talk.TalkCommand;
import net.donila.friend.talk.TalkPanel;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.ВерстакПоказ;
import net.donila.friend.task.ДелаетВещи;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Печка;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Постройки;
import net.donila.friend.task.Уход;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelPick;
import net.donila.friend.wheel.WheelShow;
import net.donila.friend.wood.Chops;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.InteractionResult;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class McFriend
implements ModInitializer {
    public static final String MOD_ID = "mcfriend";
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"mcfriend");
    private static long lastTickFault = 0L;

    public void onInitialize() {
        ModEntities.register();
        BoryaBag.register();
        Peepers.register();
        Sounds.register();
        boolean client = FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
        if (client) {
            // Отладочные HTTP-панели и браузер — только на клиенте:
            // на выделенном сервере нет Desktop и зачастую нет jdk.httpserver.
            WeatherPanel.register();
            SkillsPanel.register();
            TalkPanel.start();
        }
        OwnLoading.register();
        PlayerTrace.register();
        ЛогБеты.подключить();
        Chops.register();
        VillagerInBed.register();
        SkillsCommand.register();
        BoryaCommand.register();
        net.donila.friend.build.СтройкаКоманда.register();
        BugReport.register();
        Lines.load();
        ChatWithBorya.register();
        PayloadTypeRegistry.clientboundPlay().register(PathReport.TYPE, PathReport.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RouteReport.TYPE, RouteReport.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(HoldKeys.TYPE, HoldKeys.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ChiselMode.TYPE, ChiselMode.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TraceMode.TYPE, TraceMode.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(BoxReport.TYPE, BoxReport.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ВерстакПоказ.TYPE, ВерстакПоказ.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(PlacedAsk.TYPE, PlacedAsk.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlacedMarks.TYPE, PlacedMarks.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(HomeZones.TYPE, HomeZones.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PlacedAsk.TYPE, (ask, context) -> context.server().execute(() -> {
            ServerPlayer игрок = context.player();
            int радиус = Math.max(8, Math.min(64, ask.radius()));
            long[] клетки = Placed.of(игрок.level()).рядом(игрок.blockPosition(), радиус);
            ServerPlayNetworking.send((ServerPlayer)игрок, (CustomPacketPayload)new PlacedMarks(клетки));
            BoryaEntity боря = игрок.level().getEntitiesOfClass(BoryaEntity.class, игрок.getBoundingBox().inflate(64.0), entity -> !entity.isSpectator()).stream().min(Comparator.comparingDouble(arg_0 -> ((ServerPlayer)игрок).distanceToSqr(arg_0))).orElse(null);
            ServerPlayNetworking.send((ServerPlayer)игрок, (CustomPacketPayload)HomeZones.из(HomeGuess.оценить(игрок.level(), игрок.blockPosition(), радиус, игрок), боря == null ? null : боря.дом().дом()));
        }));
        ServerTickEvents.START_SERVER_TICK.register(server -> safeTick("разметка", () -> Placed.сброс()));
        PayloadTypeRegistry.serverboundPlay().register(WheelAsk.TYPE, WheelAsk.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(WheelPick.TYPE, WheelPick.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(WheelShow.TYPE, WheelShow.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(WheelAsk.TYPE, (просьба, context) -> context.server().execute(() -> {
            // Колесо смотрит навыки хозяина, который его крутит.
            WorldSkills.под(context.player().getUUID());
            try {
                Wheel.открыть(context.player(), просьба);
            }
            finally {
                WorldSkills.назад();
            }
        }));
        ServerPlayNetworking.registerGlobalReceiver(WheelPick.TYPE, (выбор, context) -> context.server().execute(() -> {
            WorldSkills.под(context.player().getUUID());
            try {
                Wheel.выбрал(context.player(), выбор);
            }
            finally {
                WorldSkills.назад();
            }
        }));
        PayloadTypeRegistry.serverboundPlay().register(net.donila.friend.net.ЗаказДобычиПакет.TYPE, net.donila.friend.net.ЗаказДобычиПакет.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(net.donila.friend.net.ЗаказДобычиПакет.TYPE, (пакет, context) ->
            context.server().execute(() -> net.donila.friend.net.ЗаказДобычиПакет.принять(пакет, context.player())));
        ОкноБориСервер.register();
        PayloadTypeRegistry.clientboundPlay().register(BoryaBeds.TYPE, BoryaBeds.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(server -> safeTick("кровати", () -> BoryaBedSync.тик(server)));
        ServerPlayConnectionEvents.DISCONNECT.register((обработчик, сервер) -> BoryaBedSync.забыть(обработчик.getPlayer()));
        UseBlockCallback.EVENT.register((игрок, мир, рука, куда) -> {
            if (мир.isClientSide() || !(мир instanceof ServerLevel)) {
                return InteractionResult.PASS;
            }
            ServerLevel сервер = (ServerLevel)мир;
            BlockPos где = куда.getBlockPos();
            BlockState s = сервер.getBlockState(где);
            if (!(s.getBlock() instanceof BedBlock)) {
                return InteractionResult.PASS;
            }
            BlockPos голова = s.getValue((Property)BedBlock.PART) == BedPart.HEAD ? где : где.relative((Direction)s.getValue((Property)BedBlock.FACING));
            for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, new AABB(голова).inflate(2.0), entity -> !entity.isSpectator())) {
                if (!Sleep.уступить(боря, голова, игрок)) continue;
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
        UseBlockCallback.EVENT.register(ДелаетВещи::щелчок);
        ServerTickEvents.END_SERVER_TICK.register(server -> safeTick("присутствие", () -> Presence.тик(server)));
        ServerTickEvents.END_LEVEL_TICK.register(world -> safeTick("злые вокруг Бори", () -> ЗлыеВокругБори.тик(world)));
        ServerTickEvents.START_SERVER_TICK.register(server -> safeTick("замер тиков", () -> TickMeter.begin(server)));
        TalkCommand.register();
        Fight.register();
        WorldSkills.register();
        net.donila.friend.skills.SkillPackets.register();
        Появление.register();
        Уход.register();
        Replay.register();
        HomePlots.register();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            safeTick("разговоры", () -> Talk.tick(server));
            safeTick("тест скорости", SpeedTest::tickAll);
            safeTick("тест прыжка", JumpTest::tickAll);
            safeTick("указка", () -> ModItems.Wand.watchTools(server));
            safeTick("замер тиков", () -> TickMeter.end(server));
        });
        AttackBlockCallback.EVENT.register((player, level, hand, pos, side) -> {
            ChiselTest.began(player, level, pos);
            return InteractionResult.PASS;
        });
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, entity) -> {
            ChiselTest.broke(player, level, pos, state);
            Печка.сломал(level, player, pos, state);
        });
        ModItems.register();
        Watch.register();
        ЦелитсяВБорю.register();
        ПодЗемлёй.подключить();
        Постройки.подключить();
        ДругойМир.подключить();
        Кирка.подключить();
        PayloadTypeRegistry.clientboundPlay().register(ОкноШахты.TYPE, ОкноШахты.CODEC);
        // The debug HTTP servers own non-daemon dispatcher threads; stop them when the game
        // server shuts down so client shutdown never waits on them.
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            net.donila.friend.debug.Panel.stop();
            net.donila.friend.face.FacePanel.stop();
            net.donila.friend.talk.TalkPanel.stop();
        });
        if (client && Settings.get().panelOpen) {
            Panel.start(true);
        }
        LOGGER.info("Мод готов: environment={}", client ? "client" : "server");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    // Сбой в одной вспомогательной системе не должен ронять серверный тик.
    static void safeTick(String what, Runnable job) {
        try {
            job.run();
        }
        catch (RuntimeException fault) {
            long now = System.currentTimeMillis();
            if (now - lastTickFault > 10000L) {
                lastTickFault = now;
                LOGGER.error("mcfriend: сбой в «{}» — тик продолжен", what, (Throwable)fault);
            }
        }
    }
}

