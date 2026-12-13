/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Set;
import java.util.HashSet;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.donila.friend.data.SavedDataSupport;
import net.minecraft.world.level.Level;

public final class Уход
extends SavedData {
    public static final boolean ВКЛЮЧЁН = true;
    static final int ЧАСТИЦ = 320;
    private static final String ИМЯ = "mcfriend_borya_left";
    private static final SavedDataType<Уход> FACTORY = new SavedDataType<>(Identifier.withDefaultNamespace(ИМЯ), Уход::new, SavedDataSupport.codec(Уход::load, value -> value.writeNbt(new CompoundTag())), null);
    private boolean ушёл;
    private boolean дикийУшёл;
    private final Set<String> хозяеваУшедших = new HashSet<>();

    private Уход() {
    }

    private static Уход load(CompoundTag тег) {
        Уход у = new Уход();
        у.ушёл = тег.getBooleanOr("ушёл", false);
        у.дикийУшёл = тег.getBooleanOr("дикийУшёл", false);
        у.хозяеваУшедших.addAll(тег.getCompoundOrEmpty("ХозяеваУшедших").keySet());
        return у;
    }

    public CompoundTag writeNbt(CompoundTag nbt) {
        nbt.putBoolean("ушёл", this.ушёл);
        nbt.putBoolean("дикийУшёл", this.дикийУшёл);
        CompoundTag хозяева = new CompoundTag();
        this.хозяеваУшедших.forEach(хозяин -> хозяева.putBoolean(хозяин, true));
        nbt.put("ХозяеваУшедших", хозяева);
        return nbt;
    }

    private static Уход of(MinecraftServer сервер) {
        return SavedDataSupport.getOrCreate(сервер.overworld(), FACTORY, ИМЯ, Уход::load);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean ушёл(Level мир) {
        return ушёл(мир, null);
    }

    public static boolean ушёл(Level мир, UUID хозяин) {
        if (!(мир instanceof ServerLevel серверный)) {
            return false;
        }
        Уход у = of(серверный.getServer());
        return у.ушёл || (хозяин == null ? у.дикийУшёл : у.хозяеваУшедших.contains(хозяин.toString()));
    }

    public static void забытьДляПроверки(ServerLevel мир) {
        Уход у = Уход.of(мир.getServer());
        у.ушёл = false;
        у.дикийУшёл = false;
        у.хозяеваУшедших.clear();
        у.setDirty();
    }

    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register((сущность, мир) -> {
            if (сущность instanceof BoryaEntity боря && Уход.ушёл(мир, боря.хозяин())) {
                McFriend.LOGGER.info("Боря: он ушёл из этого мира навсегда — не появляется");
                сущность.discard();
            }
        });
    }

    static void предупредить(BoryaEntity who, Player ты) {
        McFriend.LOGGER.info("Боря: замуровал — ты снова заложил проход: предупреждаю");
        who.bubble().замолчать();
        if (ты != null) {
            who.ворчать(Lines.ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ, Set.of(), ты);
            ты.sendSystemMessage((Component)Component.translatable((String)"mcfriend.walled.warn").withStyle(ChatFormatting.RED));
        } else {
            who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ);
        }
    }

    static void сказатьПрощай(BoryaEntity who, Player ты) {
        who.bubble().замолчать();
        if (ты != null) {
            who.ворчать(Lines.ЗАМУРОВАН_УХОЖУ, Set.of(), ты);
        } else {
            who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_УХОЖУ);
        }
    }

    static void уйти(BoryaEntity who, ServerLevel мир) {
        if (who.isRemoved()) {
            return;
        }
        Vec3 где = who.position();
        мир.sendParticles((ParticleOptions)ParticleTypes.PORTAL, где.x, где.y + (double)who.getBbHeight() * 0.5, где.z, 320, 0.6, (double)who.getBbHeight() * 0.5, 0.6, 0.8);
        мир.playSound(null, где.x, где.y, где.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 1.0f, 1.0f);
        LightningBolt молния = (LightningBolt)net.minecraft.world.entity.EntityTypes.LIGHTNING_BOLT.create((Level)мир, net.donila.friend.entity.EntityCreation.DIRECT_REQUEST);
        if (молния != null) {
            молния.snapTo(где.x, где.y, где.z);
            мир.addFreshEntity((Entity)молния);
        }
        for (ServerPlayer игрок : мир.getServer().getPlayerList().getPlayers()) {
            if (who.хозяин() == null || who.хозяин().equals(игрок.getUUID())) {
                игрок.sendSystemMessage(Component.translatable("mcfriend.walled.left").withStyle(ChatFormatting.RED));
            }
        }
        Уход у = Уход.of(мир.getServer());
        if (who.хозяин() == null) {
            у.дикийУшёл = true;
        } else {
            у.хозяеваУшедших.add(who.хозяин().toString());
        }
        у.setDirty();
        McFriend.LOGGER.info("Боря: ушёл из этого мира навсегда, у {} {} {}", new Object[]{Math.round(где.x), Math.round(где.y), Math.round(где.z)});
        who.discard();
    }
}

