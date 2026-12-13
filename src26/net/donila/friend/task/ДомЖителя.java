/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Поесть;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

final class ДомЖителя {
    static final int ДАЛЬ_С_КНОПКОЙ = 32;
    static final int ДАЛЬ = 64;
    static final int ВЫШЕ_НИЖЕ = 4;
    static final double ЗЛЫЕ = 24.0;
    static final int ДОЙТИ = 300;
    static final int ВЕСЬ_С_КНОПКОЙ = 600;
    static final long НЕ_ИДТИ = 6000L;
    static final double К_ТЕБЕ_БЕГОМ = 32.0;

    private ДомЖителя() {
    }

    static boolean погода(ServerLevel мир) {
        return мир.isBrightOutside() && !Sleep.ночь(мир) && !мир.isRaining() && !мир.isThundering();
    }

    static boolean злыеРядом(ServerLevel мир, Vec3 где) {
        return !мир.getEntitiesOfClass(Mob.class, new AABB(где, где).inflate(24.0), м -> Enemies.злой(м) && м.distanceToSqr(где) <= 576.0).isEmpty();
    }

    static Сундук найти(BoryaEntity who, ServerLevel мир, boolean кнопка, Map<Long, Long> недостать, long сейчас) {
        if (!ДомЖителя.погода(мир) || ДомЖителя.злыеРядом(мир, who.position())) {
            return null;
        }
        недостать.values().removeIf(до -> до < сейчас);
        int даль = кнопка ? 32 : 64;
        HomeMemory.Дом дом = who.дом().дом();
        BlockPos я = who.blockPosition();
        Placed поставлено = Placed.of(мир);
        Сундук лучший = null;
        double ближе = (double)даль * (double)даль;
        for (int cx = я.getX() - даль >> 4; cx <= я.getX() + даль >> 4; ++cx) {
            for (int cz = я.getZ() - даль >> 4; cz <= я.getZ() + даль >> 4; ++cz) {
                LevelChunk кусок = мир.getChunkSource().getChunkNow(cx, cz);
                if (кусок == null) continue;
                for (BlockEntity ящикВМире : кусок.getBlockEntities().values()) {
                    Container ящик;
                    Structures.Постройка чья;
                    if (!(ящикВМире instanceof ChestBlockEntity)) continue;
                    BlockPos p = ящикВМире.getBlockPos();
                    double d = who.distanceToSqr(Vec3.atCenterOf((Vec3i)p));
                    if (Math.abs(p.getY() - я.getY()) > 4 || d > ближе || недостать.containsKey(p.asLong()) || net.donila.friend.box.Box.trapped((Level)мир, p) || дом != null && BoryaBed.вДоме(дом, p) || !who.шахта().можноТуда(who, p) || !Structures.естьЧасть(мир, p) || (чья = Structures.какая(мир, p)) == null || !"деревня".equals(чья.группа()) || ДомЖителя.злыеРядом(мир, Vec3.atCenterOf((Vec3i)p))) continue;
                    if (ящикВМире instanceof RandomizableContainer) {
                        RandomizableContainer добыча = (RandomizableContainer)ящикВМире;
                        добыча.unpackLootTable(null);
                    }
                    if ((ящик = net.donila.friend.box.Box.at((Level)мир, p)) == null || !net.donila.friend.box.Box.has(ящик, Поесть::можноСамому)) continue;
                    лучший = new Сундук(p.immutable(), поставлено.есть(p));
                    ближе = d;
                }
            }
        }
        return лучший;
    }

    static void кТебе(BoryaEntity who) {
        Player ты = who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, кто -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
        if (ты != null && (double)who.distanceTo((Entity)ты) > 32.0 && Teleport.поближе(who, ты)) {
            McFriend.LOGGER.info("Боря: в деревне злой, а ты далеко — к тебе, незаметно");
        }
    }

    record Сундук(BlockPos где, boolean твой) {
    }
}

