/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import io.netty.buffer.Unpooled;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.okno.ОкноБориМир;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.core.Position;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.lighting.LayerLightEventListener;

public final class МирВокругБори {
    public static final int ВОКРУГ = 2;
    public static final int ВВЕРХ_ВНИЗ = 1;
    static final int ПРЕДЕЛ = 700000;
    static final long ЗАЛИВАТЬ_РАЗ_В = 20L;
    static final Map<Integer, Видно> ВИДНО = new HashMap<Integer, Видно>();
    static final int ДОЛИТЬ_ДО = 32768;

    private МирВокругБори() {
    }

    public static boolean видноБоре(BoryaEntity боря, double x, double y, double z) {
        Видно в = ВИДНО.get(боря.getId());
        return в == null || в.виден(Mth.floor((double)x), Mth.floor((double)y), Mth.floor((double)z), false);
    }

    static boolean открыт(ServerLevel мир, BlockState что, BlockPos где) {
        return что.isAir() || !что.getFluidState().isEmpty() || !(что.canOcclude() && что.isCollisionShapeFullBlock((BlockGetter)мир, где));
    }

    static Видно залить(ServerLevel мир, BoryaEntity боря, int sx, int sy, int sz) {
        int x0 = sx - 2 << 4;
        int y0 = sy - 1 << 4;
        int z0 = sz - 2 << 4;
        Видно в = new Видно(x0, y0, z0, 80, 48);
        LevelChunkSection[] секции = new LevelChunkSection[75];
        for (int dx = 0; dx <= 4; ++dx) {
            for (int dz = 0; dz <= 4; ++dz) {
                LevelChunk чанк = мир.getChunkSource().getChunkNow(sx - 2 + dx, sz - 2 + dz);
                for (int dy = 0; dy <= 2; ++dy) {
                    int y = sy - 1 + dy;
                    if (чанк == null || y < мир.getMinSectionY() || y >= мир.getMaxSectionY()) continue;
                    секции[(dx * 3 + dy) * 5 + dz] = чанк.getSection(чанк.getSectionIndexFromSectionY(y));
                }
            }
        }
        int[] очередь = new int[в.шир * в.выс * в.шир];
        int голова = 0;
        int хвост = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (BlockPos с : List.of(боря.blockPosition(), BlockPos.containing((Position)боря.getEyePosition()))) {
            int i = в.где(с.getX(), с.getY(), с.getZ());
            if (i < 0 || в.залито.get(i)) continue;
            в.залито.set(i);
            очередь[хвост++] = i;
        }
        int[][] стороны = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
        while (голова < хвост) {
            int i = очередь[голова++];
            int dz = i % в.шир;
            int dy = i / в.шир % в.выс;
            int dx = i / (в.шир * в.выс);
            for (int[] ст : стороны) {
                BlockState что;
                LevelChunkSection секция;
                int j;
                int nx = dx + ст[0];
                int ny = dy + ст[1];
                int nz = dz + ст[2];
                if (nx < 0 || ny < 0 || nz < 0 || nx >= в.шир || ny >= в.выс || nz >= в.шир || в.залито.get(j = (nx * в.выс + ny) * в.шир + nz) || (секция = секции[((nx >> 4) * 3 + (ny >> 4)) * 5 + (nz >> 4)]) == null || !МирВокругБори.открыт(мир, что = секция.getBlockState(nx & 0xF, ny & 0xF, nz & 0xF), (BlockPos)p.set(x0 + nx, y0 + ny, z0 + nz))) continue;
                в.залито.set(j);
                очередь[хвост++] = j;
            }
        }
        return в;
    }

    static boolean долить(ServerLevel мир, Видно в, SectionPos sp) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        ArrayDeque<int[]> очередь = new ArrayDeque<int[]>();
        int долито = 0;
        for (int y = 0; y < 16; ++y) {
            for (int z = 0; z < 16; ++z) {
                for (int x = 0; x < 16; ++x) {
                    BlockState что;
                    int bz;
                    int by;
                    int bx = sp.minBlockX() + x;
                    int i = в.где(bx, by = sp.minBlockY() + y, bz = sp.minBlockZ() + z);
                    if (i < 0 || в.залито.get(i) || !МирВокругБори.уЗалитого(в, bx, by, bz) || (что = МирВокругБори.состояние(мир, q, bx, by, bz)) == null || !МирВокругБори.открыт(мир, что, (BlockPos)p.set(bx, by, bz))) continue;
                    в.залито.set(i);
                    очередь.add(new int[]{bx, by, bz});
                    ++долито;
                }
            }
        }
        int[][] стороны = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
        while (!очередь.isEmpty() && долито < 32768) {
            int[] к = (int[])очередь.poll();
            for (int[] ст : стороны) {
                BlockState что;
                int nx = к[0] + ст[0];
                int ny = к[1] + ст[1];
                int nz = к[2] + ст[2];
                int j = в.где(nx, ny, nz);
                if (j < 0 || в.залито.get(j) || (что = МирВокругБори.состояние(мир, q, nx, ny, nz)) == null || !МирВокругБори.открыт(мир, что, (BlockPos)p.set(nx, ny, nz))) continue;
                в.залито.set(j);
                очередь.add(new int[]{nx, ny, nz});
                ++долито;
            }
        }
        return долито > 0;
    }

    private static boolean уЗалитого(Видно в, int x, int y, int z) {
        return в.залит(x + 1, y, z) || в.залит(x - 1, y, z) || в.залит(x, y + 1, z) || в.залит(x, y - 1, z) || в.залит(x, y, z + 1) || в.залит(x, y, z - 1);
    }

    private static BlockState состояние(ServerLevel мир, BlockPos.MutableBlockPos q, int x, int y, int z) {
        if (y < мир.getMinY() || y >= мир.getMaxY() + 1) {
            return null;
        }
        LevelChunk чанк = мир.getChunkSource().getChunkNow(x >> 4, z >> 4);
        return чанк == null ? null : чанк.getBlockState((BlockPos)q.set(x, y, z));
    }

    static LevelChunkSection скрыть(ServerLevel мир, LevelChunkSection было, SectionPos sp, Видно в) {
        LevelChunkSection стало = null;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockState камень = Blocks.STONE.defaultBlockState();
        BlockState сланец = Blocks.DEEPSLATE.defaultBlockState();
        for (int y = 0; y < 16; ++y) {
            int by = sp.minBlockY() + y;
            BlockState вместо = by < 0 ? сланец : камень;
            for (int z = 0; z < 16; ++z) {
                for (int x = 0; x < 16; ++x) {
                    BlockState что = было.getBlockState(x, y, z);
                    int bx = sp.minBlockX() + x;
                    int bz = sp.minBlockZ() + z;
                    if (что == вместо || в.виден(bx, by, bz, МирВокругБори.открыт(мир, что, (BlockPos)p.set(bx, by, bz)))) continue;
                    if (стало == null) {
                        стало = МирВокругБори.копия(мир, было);
                    }
                    стало.setBlockState(x, y, z, вместо, false);
                }
            }
        }
        if (стало == null) {
            return было;
        }
        стало.recalcBlockCounts();
        return стало;
    }

    /**
     * Копия секции для «скрытой» версии, которую видит только окно.
     *
     * <p>{@code LevelChunkSection#copy()} создаёт секцию через приватный конструктор, который
     * не проходит через инициализацию служебных данных сторонних модов. Lithium вешает на
     * {@code setBlockState} обновление счётчиков случайного тика и падал с
     * {@code NullPointerException: "data" is null}, как только окно пыталось спрятать блок
     * (crash-2026-12-13_19.24.45-server). Конструктор с фабрикой контейнеров такую
     * инициализацию выполняет, поэтому копируем через сериализацию — ровно так же, как это
     * делает клиент при приёме секции.
     */
    private static LevelChunkSection копия(ServerLevel мир, LevelChunkSection было) {
        LevelChunkSection стало = new LevelChunkSection(мир.palettedContainerFactory());
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer(было.getSerializedSize()));
        было.write(buf);
        стало.read(buf);
        return стало;
    }

    public static ОкноБориМир что(Послано было, BoryaEntity боря) {
        long[] убрать;
        boolean залил;
        Level Level = боря.level();
        if (!(Level instanceof ServerLevel)) {
            return null;
        }
        ServerLevel мир = (ServerLevel)Level;
        if (было.боря != боря.getId() || было.мир != мир.dimension()) {
            было.куски.clear();
            было.боря = боря.getId();
            было.мир = мир.dimension();
        }
        int sx = SectionPos.blockToSectionCoord((int)боря.getBlockX());
        int sy = SectionPos.blockToSectionCoord((int)боря.getBlockY());
        int sz = SectionPos.blockToSectionCoord((int)боря.getBlockZ());
        long сейчас = мир.getGameTime();
        long стоит = боря.blockPosition().asLong();
        boolean bl = залил = было.видно == null || было.видноГде != стоит || сейчас - было.видноВ >= 20L || сейчас < было.видноВ;
        if (залил) {
            было.видно = МирВокругБори.залить(мир, боря, sx, sy, sz);
            было.видноГде = стоит;
            было.видноВ = сейчас;
            ++было.видноНомер;
            ВИДНО.put(боря.getId(), было.видно);
        }
        HashMap<Long, ОкноБориМир.Кусок> сырые = new HashMap<Long, ОкноБориМир.Кусок>();
        boolean долил = false;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                LevelChunk чанк = мир.getChunkSource().getChunkNow(sx + dx, sz + dz);
                if (чанк == null) continue;
                for (int dy = -1; dy <= 1; ++dy) {
                    int y = sy + dy;
                    if (y < мир.getMinSectionY() || y >= мир.getMaxSectionY()) continue;
                    long где2 = SectionPos.asLong((int)(sx + dx), (int)y, (int)(sz + dz));
                    ОкноБориМир.Кусок как = МирВокругБори.снять(мир, где2, чанк.getSection(чанк.getSectionIndexFromSectionY(y)));
                    сырые.put(где2, как);
                    Снимок прежний = было.снимки.get(где2);
                    if (залил || было.видно == null || прежний == null || прежний.сырой() == МирВокругБори.отпечаток(как)) continue;
                    долил |= МирВокругБори.долить(мир, было.видно, SectionPos.of((long)где2));
                }
            }
        }
        if (долил) {
            ++было.видноНомер;
        }
        HashSet<Long> нужны = new HashSet<Long>();
        ArrayList<ОкноБориМир.Кусок> куски = new ArrayList<ОкноБориМир.Кусок>();
        int размер = 0;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                LevelChunk чанк = мир.getChunkSource().getChunkNow(sx + dx, sz + dz);
                if (чанк == null) continue;
                for (int dy = -1; dy <= 1; ++dy) {
                    int y = sy + dy;
                    if (y < мир.getMinSectionY() || y >= мир.getMaxSectionY()) continue;
                    long где3 = SectionPos.asLong((int)(sx + dx), (int)y, (int)(sz + dz));
                    нужны.add(где3);
                    ОкноБориМир.Кусок к = МирВокругБори.снятьДляОкна(мир, чанк, где3, было, (ОкноБориМир.Кусок)сырые.get(где3));
                    int отпечаток = МирВокругБори.отпечаток(к);
                    Integer прежний = было.куски.get(где3);
                    if (прежний != null && прежний == отпечаток) continue;
                    int вес = к.блоки().length + к.небо().length + к.свет().length + 16;
                    if (!куски.isEmpty() && размер + вес > 700000) continue;
                    куски.add(к);
                    размер += вес;
                    было.куски.put(где3, отпечаток);
                }
            }
        }
        for (long где4 : убрать = было.куски.keySet().stream().filter(где -> !нужны.contains(где)).mapToLong(Long::longValue).toArray()) {
            было.куски.remove(где4);
            было.снимки.remove(где4);
        }
        return куски.isEmpty() && убрать.length == 0 ? null : new ОкноБориМир(боря.getId(), куски, убрать);
    }

    static ОкноБориМир.Кусок снятьДляОкна(ServerLevel мир, LevelChunk чанк, long где, Послано было) {
        return МирВокругБори.снятьДляОкна(мир, чанк, где, было, null);
    }

    static ОкноБориМир.Кусок снятьДляОкна(ServerLevel мир, LevelChunk чанк, long где, Послано было, ОкноБориМир.Кусок уже) {
        LevelChunkSection секция = чанк.getSection(чанк.getSectionIndexFromSectionY(SectionPos.y((long)где)));
        ОкноБориМир.Кусок как = уже != null ? уже : МирВокругБори.снять(мир, где, секция);
        int сырой = МирВокругБори.отпечаток(как);
        Снимок прежний = было.снимки.get(где);
        if (прежний != null && прежний.сырой() == сырой && прежний.заливка() == было.видноНомер) {
            return прежний.кусок();
        }
        LevelChunkSection скрытый = было.видно == null ? секция : МирВокругБори.скрыть(мир, секция, SectionPos.of((long)где), было.видно);
        ОкноБориМир.Кусок вОкно = скрытый == секция ? как : МирВокругБори.снять(мир, где, скрытый);
        было.снимки.put(где, new Снимок(сырой, было.видноНомер, вОкно));
        return вОкно;
    }

    public static ОкноБориМир.Кусок снять(ServerLevel мир, LevelChunk чанк, long где) {
        return МирВокругБори.снять(мир, где, чанк.getSection(чанк.getSectionIndexFromSectionY(SectionPos.y((long)где))));
    }

    static ОкноБориМир.Кусок снять(ServerLevel мир, long где, LevelChunkSection секция) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer((int)секция.getSerializedSize()));
        секция.write(buf);
        byte[] блоки = new byte[buf.readableBytes()];
        buf.readBytes(блоки);
        SectionPos sp = SectionPos.of((long)где);
        return new ОкноБориМир.Кусок(где, блоки, МирВокругБори.свет(мир, LightLayer.SKY, sp), МирВокругБори.свет(мир, LightLayer.BLOCK, sp));
    }

    static byte[] свет(ServerLevel мир, LightLayer слой, SectionPos sp) {
        byte[] байты;
        LayerLightEventListener слушатель = мир.getLightEngine().getLayerListener(слой);
        DataLayer данные = слушатель.getDataLayerData(sp);
        if (данные != null) {
            if (данные.getData() == null) {
                return new byte[]{(byte)данные.get(0, 0, 0)};
            }
            байты = данные.copy().getData();
        } else {
            if (слой == LightLayer.BLOCK) {
                return new byte[]{0};
            }
            байты = new byte[2048];
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int z = 0; z < 16; ++z) {
                for (int x = 0; x < 16; ++x) {
                    int v = слушатель.getLightValue((BlockPos)p.set(sp.minBlockX() + x, sp.minBlockY(), sp.minBlockZ() + z));
                    for (int y = 0; y < 16; ++y) {
                        МирВокругБори.положить(байты, x, y, z, v);
                    }
                }
            }
        }
        byte первый = байты[0];
        if ((первый & 0xF) == (первый >> 4 & 0xF)) {
            for (byte b : байты) {
                if (b == первый) continue;
                return байты;
            }
            return new byte[]{(byte)(первый & 0xF)};
        }
        return байты;
    }

    static void положить(byte[] байты, int x, int y, int z, int v) {
        int i = y << 8 | z << 4 | x;
        int сдвиг = (i & 1) << 2;
        байты[i >> 1] = (byte)(байты[i >> 1] & ~(15 << сдвиг) | (v & 0xF) << сдвиг);
    }

    static int отпечаток(ОкноБориМир.Кусок к) {
        return (Arrays.hashCode(к.блоки()) * 31 + Arrays.hashCode(к.небо())) * 31 + Arrays.hashCode(к.свет());
    }

    static final class Видно {
        final int x0;
        final int y0;
        final int z0;
        final int шир;
        final int выс;
        final BitSet залито;

        Видно(int x0, int y0, int z0, int шир, int выс) {
            this.x0 = x0;
            this.y0 = y0;
            this.z0 = z0;
            this.шир = шир;
            this.выс = выс;
            this.залито = new BitSet(шир * выс * шир);
        }

        int где(int x, int y, int z) {
            int dx = x - this.x0;
            int dy = y - this.y0;
            int dz = z - this.z0;
            return dx < 0 || dy < 0 || dz < 0 || dx >= this.шир || dy >= this.выс || dz >= this.шир ? -1 : (dx * this.выс + dy) * this.шир + dz;
        }

        boolean залит(int x, int y, int z) {
            int i = this.где(x, y, z);
            return i >= 0 && this.залито.get(i);
        }

        boolean виден(int x, int y, int z, boolean открыт) {
            if (this.залит(x, y, z)) {
                return true;
            }
            return !открыт && (this.залит(x + 1, y, z) || this.залит(x - 1, y, z) || this.залит(x, y + 1, z) || this.залит(x, y - 1, z) || this.залит(x, y, z + 1) || this.залит(x, y, z - 1));
        }
    }

    public static final class Послано {
        int боря = -1;
        ResourceKey<Level> мир;
        final Map<Long, Integer> куски = new HashMap<Long, Integer>();
        Видно видно;
        long видноГде = Long.MIN_VALUE;
        long видноВ = Long.MIN_VALUE;
        int видноНомер;
        final Map<Long, Снимок> снимки = new HashMap<Long, Снимок>();
    }

    record Снимок(int сырой, int заливка, ОкноБориМир.Кусок кусок) {
    }
}

