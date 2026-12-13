package net.donila.friend.client.skills;

import net.donila.friend.skills.SkillPackets;
import net.donila.friend.skills.WorldSkills;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

public final class SkillPurchasesClient {
    private static WorldSkills remoteProfile;
    private static int requestId;
    private static Runnable onSuccess;
    private static long deadline;

    private SkillPurchasesClient() {}

    public static void register() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            remoteProfile = null;
            onSuccess = null;
            WorldSkills.держатьКлиентский(null);
        }));
        ClientPlayNetworking.registerGlobalReceiver(SkillPackets.Progress.TYPE, (packet, context) ->
                context.client().execute(() -> receive(context.client(), packet)));
    }

    public static void tick(Minecraft client) {
        if (client.player == null) {
            return;
        }
        if (client.getSingleplayerServer() != null) {
            WorldSkills.держать(client.player.getUUID());
        } else {
            WorldSkills.держатьКлиентский(profile(client));
        }
        if (onSuccess != null && Util.getMillis() >= deadline) {
            onSuccess = null;
            message(client, "mcfriend.skills.purchase_no_reply");
        }
    }

    static void buy(Minecraft client, String branch, String node, Runnable completed) {
        if (onSuccess != null || client.player == null) {
            return;
        }
        if (!ClientPlayNetworking.canSend(SkillPackets.Buy.TYPE)) {
            message(client, "mcfriend.skills.purchase_no_reply");
            return;
        }
        requestId = requestId == Integer.MAX_VALUE ? 1 : requestId + 1;
        onSuccess = completed;
        deadline = Util.getMillis() + 5000L;
        ClientPlayNetworking.send(new SkillPackets.Buy(requestId, branch, node));
    }

    private static void receive(Minecraft client, SkillPackets.Progress packet) {
        if (client.player == null) {
            return;
        }
        if (client.getSingleplayerServer() == null && packet.profile() != null) {
            profile(client).принятьСнимок(packet.profile());
        }
        if (onSuccess == null || Math.abs(packet.reply()) != requestId) {
            return;
        }
        Runnable completed = onSuccess;
        onSuccess = null;
        if (packet.reply() > 0) {
            completed.run();
        } else {
            message(client, "mcfriend.skills.purchase_rejected");
        }
    }

    private static WorldSkills profile(Minecraft client) {
        if (remoteProfile == null) {
            remoteProfile = WorldSkills.клиентский(client.player.getUUID());
        }
        return remoteProfile;
    }

    private static void message(Minecraft client, String key) {
        if (client.player != null) {
            client.player.sendSystemMessage(Component.translatable(key));
        }
    }
}
