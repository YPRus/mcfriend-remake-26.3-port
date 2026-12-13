/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import java.util.Iterator;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.entity.Появление;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориМир;
import net.donila.friend.okno.ОкноБориОткрыть;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;
import net.donila.friend.task.Task;
import net.donila.friend.task.Вернуть;
import net.donila.friend.task.Получил;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.Container;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

public final class ОкноБориСервер {
    static final int ЧАСТО = 10;

    private ОкноБориСервер() {
    }

    public static void register() {
        ОкноБори.ТИП.getClass();
        PayloadTypeRegistry.serverboundPlay().register(ОкноБориОткрыть.TYPE, ОкноБориОткрыть.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ОкноБориСостояние.TYPE, ОкноБориСостояние.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ОкноБориФигура.TYPE, ОкноБориФигура.CODEC);
        // Legacy codecs let this client decode packets from older 26.3 builds.
        PayloadTypeRegistry.clientboundPlay().register(ОкноБориМир.TYPE, ОкноБориМир.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ОкноБориСущества.TYPE, ОкноБориСущества.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ОкноБориОткрыть.TYPE, (просьба, context) -> context.server().execute(() -> ОкноБориСервер.открыть(context.player())));
        ServerTickEvents.END_SERVER_TICK.register(ОкноБориСервер::тик);
    }

    public static BoryaEntity чей(ServerPlayer игрок) {
        BoryaEntity свой = Появление.найтиПоХозяину(игрок.level().getServer(), игрок.getUUID());
        if (свой != null || Появление.естьЗапись(игрок)) {
            return свой;
        }
        return игрок.level().getEntities(ModEntities.BORYA, б -> б.isAlive() && б.хозяин() == null
                && б.distanceToSqr(игрок) <= 4096.0).stream()
                .min(Comparator.comparingDouble(игрок::distanceToSqr)).orElse(null);
    }

    static void открыть(ServerPlayer игрок) {
        BoryaEntity боря = ОкноБориСервер.чей(игрок);
        if (боря == null) {
            игрок.sendOverlayMessage(Component.translatable(Появление.естьЗапись(игрок)
                    ? "mcfriend.camera.out_of_range" : "mcfriend.camera.no_companion"));
            return;
        }
        игрок.openMenu(ПростыеМеню.провайдер(
                Component.literal("Боря"),
                (id, твой, кто) -> new ОкноБори(id, твой, боря)));
        ServerPlayNetworking.send((ServerPlayer)игрок, (CustomPacketPayload)ОкноБориСостояние.из(боря));
        ServerPlayNetworking.send((ServerPlayer)игрок, (CustomPacketPayload)ОкноБориФигура.из(боря));
    }

    static Set<Integer> вРуках(BoryaEntity боря) {
        HashSet<Integer> заняты = new HashSet<Integer>();
        int правая = МешокБори.своя(боря.getMainHandItem());
        if (правая >= 0 && правая != 35) {
            заняты.add(правая);
        }
        Task дело = боря.tasks().current();
        if ((боря.getOffhandItem().getItem() == Items.SHIELD) && !(дело instanceof Получил) && !(дело instanceof Вернуть)) {
            заняты.add(34);
        }
        return заняты;
    }

    static void тик(MinecraftServer сервер) {
        Object окно;
        AbstractContainerMenu AbstractContainerMenu;
        for (ServerPlayer игрок : сервер.getPlayerList().getPlayers()) {
            AbstractContainerMenu = игрок.containerMenu;
            if (!(AbstractContainerMenu instanceof ОкноБори) || ((ОкноБори)((окно = (ОкноБори)AbstractContainerMenu))).чей() == null) continue;
            ServerPlayNetworking.send((ServerPlayer)игрок, (CustomPacketPayload)ОкноБориФигура.из(((ОкноБори)(окно)).чей()));
        }
        if (сервер.getTickCount() % 10 != 0) {
            return;
        }
        for (ServerLevel мир : сервер.getAllLevels()) {
            Iterator<? extends BoryaEntity> iterator = мир.getEntities(ModEntities.BORYA, б -> б.isAlive()).iterator();
            while (iterator.hasNext()) {
                BoryaEntity боря = iterator.next();
                Container Container = боря.bag();
                if (!(Container instanceof МешокБори)) continue;
                МешокБори мешок = (МешокБори)Container;
                мешок.прибрать(ОкноБориСервер.вРуках(боря));
            }
        }
        for (ServerPlayer игрок : сервер.getPlayerList().getPlayers()) {
            AbstractContainerMenu = игрок.containerMenu;
            if (!(AbstractContainerMenu instanceof ОкноБори) || ((ОкноБори)((окно = (ОкноБори)AbstractContainerMenu))).чей() == null) continue;
            ServerPlayNetworking.send((ServerPlayer)игрок, (CustomPacketPayload)ОкноБориСостояние.из(((ОкноБори)(окно)).чей()));
        }
    }
}

