package net.donila.friend.box;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Быстрый поиск сундуков рядом: идём по списку блок-сущностей загруженных
 * кусков, а не читаем каждую клетку области. Область 48×48×20 — это ~46 тысяч
 * клеток; блок-сущностей в ней обычно единицы, и поиск становится дешевле в
 * сотни раз.
 */
public final class Сундуки {
    private Сундуки() {
    }

    public static List<BlockPos> вРядом(ServerLevel мир, int cx, int cz, int радиус, int низ, int верх) {
        ArrayList<BlockPos> найдено = new ArrayList<BlockPos>();
        int кусков = (радиус >> 4) + 1;
        int chunkX = cx >> 4;
        int chunkZ = cz >> 4;
        for (int x = chunkX - кусков; x <= chunkX + кусков; ++x) {
            for (int z = chunkZ - кусков; z <= chunkZ + кусков; ++z) {
                LevelChunk кусок = мир.getChunkSource().getChunkNow(x, z);
                if (кусок == null) {
                    continue;
                }
                for (BlockPos p : кусок.getBlockEntities().keySet()) {
                    if (Math.abs(p.getX() - cx) > радиус || Math.abs(p.getZ() - cz) > радиус
                        || p.getY() < низ || p.getY() > верх) {
                        continue;
                    }
                    BlockState состояние = мир.getBlockState(p);
                    if (состояние.getBlock() instanceof ChestBlock) {
                        найдено.add(p);
                    }
                }
            }
        }
        return найдено;
    }
}
