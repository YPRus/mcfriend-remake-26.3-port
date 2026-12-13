/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Теснота;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;

public final class ДругойМир {
    static final double ДОГНАЛ = 10.0;
    static final double ДОШЁЛ = 5.0;
    static final int ДЕРЖАТЬ = 1;
    private boolean домойПешком;
    private BlockPos куда;
    private boolean тыВернулся;
    private final Set<Long> держу = new HashSet<Long>();
    private boolean драконПобеждён;
    public static boolean ТЫ_ВНЕ_ДЛЯ_СТЕНДА;

    public boolean домойПешком() {
        return this.домойПешком;
    }

    public BlockPos куда() {
        return this.куда;
    }

    public static boolean верхний(Level мир) {
        return Мир.какой(мир) == Мир.ВЕРХ;
    }

    public static void подключить() {
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((ты, откуда, куда) -> {
            for (ServerLevel мир : ты.level().getServer().getAllLevels()) {
                if (!ДругойМир.верхний((Level)мир)) continue;
                for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, б -> б.isAlive())) {
                    боря.другойМир().тыПерешёл(боря, Мир.какой((Level)откуда), Мир.какой((Level)куда));
                }
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((кто, край) -> {
            if (!(кто instanceof EnderDragon) || кто.getRemovalReason() != Entity.RemovalReason.KILLED || Мир.какой((Level)край) != Мир.КРАЙ || край.players().isEmpty()) {
                return;
            }
            for (ServerLevel мир : край.getServer().getAllLevels()) {
                if (!ДругойМир.верхний((Level)мир)) continue;
                for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, б -> б.isAlive())) {
                    if (боря.met().встреч(Lines.ШАХТА_ДРАКОН) != 0) continue;
                    боря.другойМир().драконПобеждён = true;
                    McFriend.LOGGER.info("Боря: дракон в Крае убит, пока ты там — при встрече порадуюсь");
                }
            }
        });
    }

    public void тыПерешёл(BoryaEntity who, Мир откуда, Мир куда) {
        boolean провожали;
        if (куда == Мир.ВЕРХ) {
            if (this.домойПешком && откуда != Мир.ВЕРХ) {
                this.тыВернулся = true;
                McFriend.LOGGER.info("Боря: ты вернулся из {}, я иду домой — догонишь, пойду с тобой", (откуда == Мир.АД ? "ада" : "Края"));
            }
            return;
        }
        if (откуда != Мир.ВЕРХ) {
            return;
        }
        boolean кнопка = who.switched("ходить за мной");
        boolean вместеВШахте = who.шахта().заперта();
        boolean bl = провожали = who.проводить() != BoryaEntity.Проводить.НЕТ && Теснота.подЗемлёй(who.level(), who.blockPosition());
        if (кнопка) {
            who.flip("ходить за мной", false);
        }
        BlockPos домой = this.домой(who);
        if (куда == Мир.КРАЙ) {
            this.домойПешком = false;
            this.тыВернулся = false;
            boolean перенёс = Teleport.вМир(who, домой, "ты ушёл в Край — сразу " + (who.дом().дом() != null ? "домой" : "к точке появления мира"));
            McFriend.LOGGER.info("Боря: ты в Крае — кнопка {}, {}", (кнопка ? "погасла" : "не была"), (перенёс ? "перенёсся" : "перенестись не вышло"));
            this.держатьСразу(who);
            return;
        }
        if (кнопка || вместеВШахте || провожали) {
            this.домойПешком = true;
            this.куда = домой;
            this.тыВернулся = false;
            who.проводить(BoryaEntity.Проводить.НЕТ);
            who.stop();
            McFriend.LOGGER.info("Боря: ты ушёл в ад ({}) — иду {} пешком, {}", new Object[]{кнопка ? "с кнопкой" : (вместеВШахте ? "шахта вместе" : "проводы"), who.дом().дом() != null ? "домой" : "к точке появления", домой.toShortString()});
        } else {
            McFriend.LOGGER.info("Боря: ты ушёл в ад — живу, как жил");
        }
        this.держатьСразу(who);
    }

    private void держатьСразу(BoryaEntity who) {
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            this.держать(мир, who);
        }
    }

    private BlockPos домой(BoryaEntity who) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом != null) {
            return BlockPos.containing((double)дом.x(), (double)дом.низ(), (double)дом.z());
        }
        return who.level().getServer().getRespawnData().pos();
    }

    public void tick(BoryaEntity who) {
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        if (who.tickCount % 10 == 0 && this.домойПешком) {
            this.дорогаДомой(мир, who);
        }
        if (who.tickCount % 20 == 0) {
            this.держать(мир, who);
            this.радоватьсяПобеде(мир, who);
        }
    }

    private void радоватьсяПобеде(ServerLevel мир, BoryaEntity who) {
        if (!this.драконПобеждён) {
            return;
        }
        if (who.met().встреч(Lines.ШАХТА_ДРАКОН) > 0) {
            this.драконПобеждён = false;
            return;
        }
        if (who.isSleeping() || who.вОбмороке()) {
            return;
        }
        Player ты = мир.getNearestPlayer((Entity)who, 10.0);
        if (ты == null || ты.isSpectator() || !ты.isAlive() || !who.hasLineOfSight((Entity)ты)) {
            return;
        }
        if (Remark.сказать(who, Lines.ШАХТА_ДРАКОН, null)) {
            who.met().встретил(Lines.ШАХТА_ДРАКОН);
            this.драконПобеждён = false;
            McFriend.LOGGER.info("Боря: ты вернулся из Края с победой — радуюсь");
        }
    }

    private void дорогаДомой(ServerLevel мир, BoryaEntity who) {
        double dz;
        if (this.куда == null) {
            this.домойПешком = false;
            return;
        }
        double dx = (double)this.куда.getX() + 0.5 - who.getX();
        if (Math.sqrt(dx * dx + (dz = (double)this.куда.getZ() + 0.5 - who.getZ()) * dz) <= 5.0) {
            this.домойПешком = false;
            this.тыВернулся = false;
            who.stop();
            McFriend.LOGGER.info("Боря: дошёл {} пешком", (who.дом().дом() != null ? "домой" : "до точки появления"));
            return;
        }
        if (!this.тыВернулся) {
            return;
        }
        Player ты = мир.getNearestPlayer((Entity)who, 10.0);
        if (ты == null || ты.isSpectator() || !ты.isAlive() || !who.hasLineOfSight((Entity)ты)) {
            return;
        }
        this.домойПешком = false;
        this.тыВернулся = false;
        who.stop();
        who.flip("ходить за мной", true);
        who.заМнойОтсюда(ты.blockPosition(), мир.getGameTime());
        boolean сказал = Remark.сказать(who, Lines.ШАХТА_ВЕРНУЛСЯ, null);
        McFriend.LOGGER.info("Боря: ты догнал меня по дороге домой — снова «иди за мной»{}", (сказал ? ", рад" : ""));
    }

    private void держать(ServerLevel мир, BoryaEntity who) {
        boolean надо = this.домойПешком;
        for (ServerPlayer игрок : мир.getServer().getPlayerList().getPlayers()) {
            if (ДругойМир.верхний(игрок.level())) continue;
            надо = true;
        }
        if (ТЫ_ВНЕ_ДЛЯ_СТЕНДА) {
            надо = true;
        }
        HashSet<Long> куски = new HashSet<Long>();
        if (надо && ДругойМир.верхний((Level)мир)) {
            ChunkPos ц = who.chunkPosition();
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    куски.add(ChunkPos.pack((int)(ц.x() + dx), (int)(ц.z() + dz)));
                }
            }
        }
        Iterator<Long> iterator = куски.iterator();
        while (iterator.hasNext()) {
            long к = (Long)iterator.next();
            if (this.держу.contains(к) || мир.getChunkSource().getForceLoadedChunks().contains(к)) continue;
            мир.setChunkForced(ChunkPos.getX((long)к), ChunkPos.getZ((long)к), true);
            this.держу.add(к);
        }
        iterator = Set.copyOf(this.держу).iterator();
        while (iterator.hasNext()) {
            long к = (Long)iterator.next();
            if (куски.contains(к)) continue;
            мир.setChunkForced(ChunkPos.getX((long)к), ChunkPos.getZ((long)к), false);
            this.держу.remove(к);
        }
    }

    public void отпустить(BoryaEntity who) {
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        Iterator<Long> iterator = this.держу.iterator();
        while (iterator.hasNext()) {
            long к = iterator.next();
            мир.setChunkForced(ChunkPos.getX((long)к), ChunkPos.getZ((long)к), false);
        }
        this.держу.clear();
    }

    public int держим() {
        return this.держу.size();
    }

    public void save(CompoundTag tag) {
        CompoundTag моё = new CompoundTag();
        моё.putBoolean("домойПешком", this.домойПешком);
        моё.putBoolean("тыВернулся", this.тыВернулся);
        моё.putBoolean("драконПобеждён", this.драконПобеждён);
        if (this.куда != null) {
            моё.putLong("куда", this.куда.asLong());
        }
        моё.putLongArray("держу", this.держу.stream().mapToLong(Long::longValue).toArray());
        tag.put("mcfriend_другой_мир", (Tag)моё);
    }

    public void load(CompoundTag tag) {
        if (!tag.contains("mcfriend_другой_мир")) {
            return;
        }
        CompoundTag моё = tag.getCompoundOrEmpty("mcfriend_другой_мир");
        this.домойПешком = моё.getBooleanOr("домойПешком", false);
        this.тыВернулся = моё.getBooleanOr("тыВернулся", false);
        this.драконПобеждён = моё.getBooleanOr("драконПобеждён", false);
        this.куда = моё.contains("куда") ? BlockPos.of((long)моё.getLongOr("куда", 0L)) : null;
        this.держу.clear();
        for (long к : моё.getLongArray("держу").orElse(new long[0])) {
            this.держу.add(к);
        }
    }

    public static enum Мир {
        ВЕРХ,
        АД,
        КРАЙ;


        public static Мир какой(Level мир) {
            return мир.dimensionTypeRegistration().is(BuiltinDimensionTypes.NETHER) ? АД : (мир.dimensionTypeRegistration().is(BuiltinDimensionTypes.END) ? КРАЙ : ВЕРХ);
        }
    }
}

