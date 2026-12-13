/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.okno;

import io.netty.buffer.Unpooled;
import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.donila.friend.client.okno.ОкноБориScreen;
import net.donila.friend.okno.ОкноБориМир;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.lighting.LevelLightEngine;

@Environment(value=EnvType.CLIENT)
public final class МирКопия
implements BlockAndTintGetter {
    public static final МирКопия ОН = new МирКопия();
    private final Long2ObjectOpenHashMap<Кусок> куски = new Long2ObjectOpenHashMap();
    final LongOpenHashSet грязные = new LongOpenHashSet();
    final LongArrayList убранные = new LongArrayList();
    private final Long2IntOpenHashMap верхи = new Long2IntOpenHashMap();
    private int боря = -1;
    private long последнийГде = Long.MIN_VALUE;
    private Кусок последний;

    private МирКопия() {
    }

    static void принять(ОкноБориМир м) {
        Minecraft игра = Minecraft.getInstance();
        if (игра.level == null || !(игра.gui.screen() instanceof ОкноБориScreen)) {
            return;
        }
        // 26.3 собирает секции через фабрику контейнеров уровня: она хранит стратегии
        // палитр блоков и биомов, заменившие прежний Registry<Biome> из 1.21.1.
        ОН.взять(м, игра.level.palettedContainerFactory());
    }

    void взять(ОкноБориМир м, PalettedContainerFactory фабрика) {
        if (м.боря() != this.боря) {
            this.очистить();
            this.боря = м.боря();
        }
        for (long где : м.убрать()) {
            if (this.куски.remove(где) == null) continue;
            this.убранные.add(где);
            this.грязные.remove(где);
            this.соседи(где);
        }
        Iterator<ОкноБориМир.Кусок> iterator = м.куски().iterator();
        while (iterator.hasNext()) {
            ОкноБориМир.Кусок к = iterator.next();
            LevelChunkSection секция = new LevelChunkSection(фабрика);
            try {
                секция.read(new FriendlyByteBuf(Unpooled.wrappedBuffer((byte[])к.блоки())));
            }
            catch (RuntimeException e) {
                continue;
            }
            this.куски.put(к.где(), new Кусок(секция, МирКопия.слой(к.небо()), МирКопия.слой(к.свет())));
            this.грязные.add(к.где());
            this.соседи(к.где());
        }
        this.последнийГде = Long.MIN_VALUE;
        this.последний = null;
        this.верхи.clear();
    }

    private void соседи(long где) {
        for (Direction d : Direction.values()) {
            long сосед = SectionPos.offset((long)где, (Direction)d);
            if (!this.куски.containsKey(сосед)) continue;
            this.грязные.add(сосед);
        }
    }

    private static DataLayer слой(byte[] б) {
        return б.length == 2048 ? new DataLayer(б) : new DataLayer(б.length > 0 ? б[0] & 0xF : 0);
    }

    void очистить() {
        this.убранные.addAll((LongCollection)this.куски.keySet());
        this.куски.clear();
        this.грязные.clear();
        this.боря = -1;
        this.верхи.clear();
        this.последнийГде = Long.MIN_VALUE;
        this.последний = null;
    }

    boolean есть(long где) {
        return this.куски.containsKey(где);
    }

    LevelChunkSection секция(long где) {
        Кусок к = (Кусок)this.куски.get(где);
        return к == null ? null : к.блоки;
    }

    private Кусок кусок(int x, int y, int z) {
        long где = SectionPos.asLong((int)(x >> 4), (int)(y >> 4), (int)(z >> 4));
        if (где != this.последнийГде) {
            this.последний = (Кусок)this.куски.get(где);
            this.последнийГде = где;
        }
        return this.последний;
    }

    int верх(int x, int z) {
        long ключ = (long)x << 32 ^ (long)z & 0xFFFFFFFFL;
        if (this.верхи.containsKey(ключ)) {
            return this.верхи.get(ключ);
        }
        int sx = x >> 4;
        int sz = z >> 4;
        int низ = Integer.MAX_VALUE;
        int верх = Integer.MIN_VALUE;
        LongIterator longIterator = this.куски.keySet().iterator();
        while (longIterator.hasNext()) {
            long где = (Long)longIterator.next();
            if (SectionPos.x((long)где) != sx || SectionPos.z((long)где) != sz) continue;
            низ = Math.min(низ, SectionPos.y((long)где));
            верх = Math.max(верх, SectionPos.y((long)где));
        }
        int ответ = низ == Integer.MAX_VALUE ? Integer.MIN_VALUE : низ << 4;
        block1: for (int sy = верх; sy >= низ && низ != Integer.MAX_VALUE; --sy) {
            Кусок к = (Кусок)this.куски.get(SectionPos.asLong((int)sx, (int)sy, (int)sz));
            if (к == null) continue;
            for (int ly = 15; ly >= 0; --ly) {
                BlockState блок = к.блоки.getBlockState(x & 0xF, ly, z & 0xF);
                if (!net.donila.friend.data.BlockMovement.blocksMovement(блок) && блок.getFluidState().isEmpty()) continue;
                ответ = (sy << 4) + ly + 1;
                break block1;
            }
        }
        this.верхи.put(ключ, ответ);
        return ответ;
    }

    Biome место(int x, int y, int z) {
        Кусок к = this.кусок(x, y, z);
        return к == null ? null : (Biome)к.блоки.getNoiseBiome((x & 0xF) >> 2, (y & 0xF) >> 2, (z & 0xF) >> 2).value();
    }

    public boolean есть(BlockPos p) {
        return this.кусок(p.getX(), p.getY(), p.getZ()) != null;
    }

    public BlockState getBlockState(BlockPos pos) {
        Кусок к = this.кусок(pos.getX(), pos.getY(), pos.getZ());
        return к == null ? Blocks.AIR.defaultBlockState() : к.блоки.getBlockState(pos.getX() & 0xF, pos.getY() & 0xF, pos.getZ() & 0xF);
    }

    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    public int getHeight() {
        return 4096;
    }

    public int getMinY() {
        return -2048;
    }

    /**
     * 26.3 moved per-face directional shading out of {@code BlockRenderView} into a
     * {@link CardinalLighting} record. The old override returned exactly the overworld
     * constants (down 0.5, up 1.0, north/south 0.8, west/east 0.6), which is
     * {@link CardinalLighting#DEFAULT}.
     */
    public CardinalLighting cardinalLighting() {
        return CardinalLighting.DEFAULT;
    }

    public LevelLightEngine getLightEngine() {
        Minecraft игра = Minecraft.getInstance();
        return игра.level != null ? игра.level.getLightEngine() : null;
    }

    public int getLightLevel(LightLayer type, BlockPos pos) {
        Кусок к = this.кусок(pos.getX(), pos.getY(), pos.getZ());
        if (к == null) {
            return type == LightLayer.SKY ? 15 : 0;
        }
        return (type == LightLayer.SKY ? к.небо : к.свет).get(pos.getX() & 0xF, pos.getY() & 0xF, pos.getZ() & 0xF);
    }

    public int getBaseLightLevel(BlockPos pos, int ambientDarkness) {
        return Math.max(this.getLightLevel(LightLayer.BLOCK, pos), this.getLightLevel(LightLayer.SKY, pos) - ambientDarkness);
    }

    public int getBlockTint(BlockPos pos, ColorResolver colorResolver) {
        return this.getColor(pos, colorResolver);
    }

    public int getColor(BlockPos pos, ColorResolver colorResolver) {
        int r = 0;
        int g = 0;
        int b = 0;
        int n = 0;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                Biome место = this.место(pos.getX() + dx, pos.getY(), pos.getZ() + dz);
                if (место == null) continue;
                int c = colorResolver.getColor(место, (double)(pos.getX() + dx), (double)(pos.getZ() + dz));
                r += c >> 16 & 0xFF;
                g += c >> 8 & 0xFF;
                b += c & 0xFF;
                ++n;
            }
        }
        if (n == 0) {
            return 0xFFFFFF;
        }
        return r / n << 16 | g / n << 8 | b / n;
    }

    @Environment(value=EnvType.CLIENT)
    private record Кусок(LevelChunkSection блоки, DataLayer небо, DataLayer свет) {
    }
}

