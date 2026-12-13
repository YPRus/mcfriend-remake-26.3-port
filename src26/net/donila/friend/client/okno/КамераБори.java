/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.okno;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import net.donila.friend.McFriend;
import net.donila.friend.client.okno.МирКопия;
import net.donila.friend.client.okno.ОкноБориScreen;
import net.donila.friend.client.okno.СуществаВОкне;
import net.donila.friend.mind.Settings;
import net.donila.friend.okno.ОкноБориСостояние;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticlesRenderState;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector3fc;
import org.joml.Vector4f;

@Environment(value=EnvType.CLIENT)
public final class КамераБори {
    static final float ВПОЛОБОРОТА = 40.0f;
    static final float НАКЛОН = 15.0f;
    static final float НАКЛОН_МИН = -10.0f;
    static final float НАКЛОН_МАКС = 80.0f;
    static final float ДАЛЬ = 4.2f;
    static final float ОБЗОР = 50.0f;
    static final float ТУМАН_ОТ = 22.0f;
    static final float ТУМАН_ДО = 30.0f;
    static final float ВЫРЕЗ = 1.25f;
    static final float ВЫРЕЗ_НЕ_ДОХОДЯ = 0.45f;
    static final float ВЫРЕЗ_ВЫШЕ_НОГ = 1.05f;
    static final float[] ЗЕМЛЯ = {0.07f, 0.06f, 0.055f};
    static final float ПОДСВЕТКА = 0.25f;
    static final int СВЕТ_БОРИ = 11;
    static final int СВЕТ_ВЕЩЕЙ = 9;
    static final int СВЕТ_СУЩЕСТВ = 9;
    static final int ОСАДКИ_ВОКРУГ = 10;
    static final long СТРОИТЬ_НС = 5000000L;
    static final float МЫШЬ_ВБОК = 240.0f;
    static final float МЫШЬ_ВВЕРХ = 120.0f;
    static final float ВОДА_ОТ = -8.0f;
    static final float ВОДА_ДО = 96.0f;
    private static final float ГРАД = (float)Math.PI / 180;
    private static final Long2ObjectOpenHashMap<Сетка> СЕТКИ = new Long2ObjectOpenHashMap<Сетка>();
    /*
     * 26.3 не имеет ни immediate-mode GL, ни клиентских core-шейдеров. Сцена окна
     * собирается как submit-узлы (блоки, жидкости, блок-сущности, сущности,
     * частицы) и рисуется в собственную GPU-текстуру через RenderPass.
     * Геометрия секций тесселируется один раз при перестройке секции (как
     * закешированные VertexBuffer в 1.21.1), поэтому кадр только копирует вершины.
     * Отдельная «маска» больше не рисуется: шейдера с MaskSampler в 26.3 нет, её
     * содержимое никто не читал, а проход стоил полного второго рендера мира.
     */
    private static BlockStateModelSet наборМоделей;
    private static ModelBlockRenderer рендерерБлоков;
    private static ModelManager модельныйМенеджер;
    private static FluidRenderer жидкости;
    private static ProjectionMatrixBuffer проекции;
    private static GpuTexture картинка;
    private static GpuTextureView картинкаВид;
    private static GpuTexture глубина;
    private static GpuTextureView глубинаВид;
    private static GpuSampler выборка;
    private static final SubmitNodeStorage отправки = new SubmitNodeStorage();
    private static final ParticlesRenderState частицыКадр = new ParticlesRenderState();
    private static final WeatherRenderState погодаКадр = new WeatherRenderState();
    private static final CameraRenderState камераКадр = new CameraRenderState();
    private static float база;
    private static float тянутоВбок;
    private static float тянутоВверх;
    private static boolean тянут;
    private static long было;
    private static float небо;
    private static float водаТиков;
    private static float водаОт;
    private static float водаДо;
    private static final КамераЧастиц КАМЕРА_ЧАСТИЦ = new КамераЧастиц();

    private КамераБори() {
    }

    static boolean можно() {
        // Лёгкая графика (Settings.lowGraphics) отключает тяжёлое окно: экран тогда
        // показывает дешёвый 2D-превью через InventoryScreen, как раньше без шейдера.
        return !Settings.get().lowGraphics && КамераБори.готово();
    }

    /**
     * Ресурсы окна (резолвер моделей, тесселятор жидкостей, буфер проекции) живут
     * столько же, сколько ModelManager: при перезагрузке ресурсов кэш секций
     * сбрасывается, чтобы не держать части моделей из старого атласа.
     */
    private static boolean готово() {
        Minecraft игра = Minecraft.getInstance();
        ModelManager менеджер = игра.getModelManager();
        if (менеджер == null) {
            return false;
        }
        if (модельныйМенеджер != менеджер) {
            модельныйМенеджер = менеджер;
            наборМоделей = менеджер.getBlockStateModelSet();
            рендерерБлоков = new ModelBlockRenderer(true, true, игра.getBlockColors());
            жидкости = new FluidRenderer(менеджер.getFluidStateModelSet());
            СЕТКИ.clear();
            if (проекции == null) {
                проекции = new ProjectionMatrixBuffer("mcfriend okno camera");
            }
            if (выборка == null) {
                выборка = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            }
        }
        return наборМоделей != null;
    }

    static void взять() {
        тянут = true;
    }

    static void тянуть(double поШирине, double поВысоте) {
        тянутоВбок += (float)(поШирине * 240.0);
        тянутоВверх = Mth.clamp((float)(тянутоВверх + (float)(поВысоте * 120.0)), (float)-25.0f, (float)65.0f);
    }

    static void отпустить() {
        тянут = false;
    }

    static void закрыть() {
        СЕТКИ.clear();
        МирКопия.ОН.убранные.clear();
        КамераБори.освободитьЦели();
        if (проекции != null) {
            проекции.close();
            проекции = null;
        }
        база = Float.NaN;
        небо = Float.NaN;
        водаТиков = 0.0f;
        водаДо = 0.0f;
        водаОт = 0.0f;
        тянутоВбок = 0.0f;
        тянутоВверх = 0.0f;
        тянут = false;
        было = 0L;
    }

    static void рисовать(GuiGraphicsExtractor g, LivingEntity кого, int x1, int y1, int x2, int y2, float доля) {
        Minecraft игра = Minecraft.getInstance();
        int w = x2 - x1;
        int h = y2 - y1;
        if (w <= 0 || h <= 0 || !КамераБори.готово() || игра.level == null) {
            return;
        }
        long сейчас = Util.getMillis();
        float dt = было == 0L ? 0.0f : Math.min(0.1f, (float)(сейчас - было) / 1000.0f);
        было = сейчас;
        Vec3 он = кого.getPosition(доля);
        float цель = Mth.rotLerp((float)доля, (float)кого.yBodyRotO, (float)кого.yBodyRot) + 180.0f - 40.0f;
        float f = база = Float.isNaN(база) ? цель : база + Mth.wrapDegrees((float)(цель - база)) * (1.0f - (float)Math.exp(-dt / 0.5f));
        if (!тянут) {
            float тает = (float)Math.exp(-dt / 0.25f);
            тянутоВбок *= тает;
            тянутоВверх *= тает;
        }
        float поворот = база + тянутоВбок;
        float наклон = Mth.clamp((float)(15.0f + тянутоВверх), (float)-10.0f, (float)80.0f);
        Vec3 середина = он.add(0.0, (double)(кого.getBbHeight() * 0.55f), 0.0);
        Vec3 камера = середина.subtract(Vec3.directionFromRotation((float)наклон, (float)поворот).scale((double)4.2f));
        камера = КамераБори.свободно(середина, камера);
        КамераБори.строить(камера);
        ОкноБориСостояние с = ОкноБориScreen.состояние;
        float солнце = с == null ? 0.0f : с.солнце();
        float дождь = с == null ? 0.0f : с.дождь();
        float гроза = с == null ? 0.0f : с.гроза();
        МирКопия мир = МирКопия.ОН;
        int надГоловой = мир.getLightLevel(LightLayer.SKY, BlockPos.containing((double)он.x, (double)(он.y + (double)кого.getEyeHeight()), (double)он.z));
        небо = Float.isNaN(небо) ? (float)надГоловой : небо + ((float)надГоловой - небо) * (1.0f - (float)Math.exp(-dt / 0.6f));
        float[] вода = КамераБори.вода(мир, камера, dt);
        float[] фон = вода != null ? вода : КамераБори.фон(мир, он, солнце, дождь, гроза, небо / 15.0f);
        КамераБори.обеспечить(w, h);
        if (картинка == null) {
            return;
        }
        Matrix4f проекция = new Matrix4f().perspective(0.87266463f, (float)w / (float)h, 0.05f, 128.0f);
        Matrix4f вид = new Matrix4f().rotateX(наклон * ((float)Math.PI / 180)).rotateY((поворот + 180.0f) * ((float)Math.PI / 180));
        КамераБори.собрать(игра, кого, мир, камера, середина, он, доля, фон, проекция, вид, поворот, наклон);
        КамераБори.вставить(g, игра, x1, y1, x2, y2);
    }

    private static void обеспечить(int w, int h) {
        GpuDevice устройство = RenderSystem.getDevice();
        boolean новая = картинка == null || картинка.getWidth(0) != w || картинка.getHeight(0) != h;
        if (!новая) {
            return;
        }
        КамераБори.освободитьЦели();
        картинка = устройство.createTexture("mcfriend okno color",
                GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_RENDER_ATTACHMENT,
                GpuFormat.RGBA8_UNORM, w, h, 1, 1);
        картинкаВид = устройство.createTextureView(картинка);
        глубина = устройство.createTexture("mcfriend okno depth",
                GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_RENDER_ATTACHMENT,
                GpuFormat.D32_FLOAT, w, h, 1, 1);
        глубинаВид = устройство.createTextureView(глубина);
    }

    private static void освободитьЦели() {
        if (картинка != null) {
            картинка.close();
            картинка = null;
        }
        if (картинкаВид != null) {
            картинкаВид.close();
            картинкаВид = null;
        }
        if (глубина != null) {
            глубина.close();
            глубина = null;
        }
        if (глубинаВид != null) {
            глубинаВид.close();
            глубинаВид = null;
        }
    }

    private static float[] фон(МирКопия мир, Vec3 он, float солнце, float дождь, float гроза, float открыто) {
        float k;
        float серый;
        Biome место = мир.место(Mth.floor((double)он.x), Mth.floor((double)он.y), Mth.floor((double)он.z));
        int цвет = место != null ? КамераБори.цвет(место, EnvironmentAttributes.SKY_COLOR) : 7907327;
        float яр = 0.18f + 0.82f * Mth.clamp((float)(Mth.cos((float)(солнце * ((float)Math.PI * 2))) * 2.0f + 0.5f), (float)0.0f, (float)1.0f);
        float r = (float)(цвет >> 16 & 0xFF) / 255.0f * яр;
        float g = (float)(цвет >> 8 & 0xFF) / 255.0f * яр;
        float b = (float)(цвет & 0xFF) / 255.0f * яр;
        if (дождь > 0.0f) {
            серый = (r * 0.3f + g * 0.59f + b * 0.11f) * 0.6f;
            k = 1.0f - дождь * 0.75f;
            r = r * k + серый * (1.0f - k);
            g = g * k + серый * (1.0f - k);
            b = b * k + серый * (1.0f - k);
        }
        if (гроза > 0.0f) {
            серый = (r * 0.3f + g * 0.59f + b * 0.11f) * 0.2f;
            k = 1.0f - гроза * 0.75f;
            r = r * k + серый * (1.0f - k);
            g = g * k + серый * (1.0f - k);
            b = b * k + серый * (1.0f - k);
        }
        float пещера = 0.035f;
        return new float[]{Mth.lerp((float)открыто, (float)пещера, (float)r), Mth.lerp((float)открыто, (float)пещера, (float)g), Mth.lerp((float)открыто, (float)(пещера * 1.25f), (float)b)};
    }

    /**
     * Цвет биома в 26.3 приезжает не из {@code Biome#getSkyColor}, а из
     * {@code EnvironmentAttributes}: небо — SKY_COLOR, туман воды — WATER_FOG_COLOR.
     */
    private static int цвет(Biome место, EnvironmentAttribute<Vector3fc> какой) {
        EnvironmentAttributeMap.Entry<Vector3fc, ?> запись = место.getAttributes().get(какой);
        Vector3fc значение = запись == null ? какой.defaultValue() : запись.applyModifier(какой.defaultValue());
        int r = Mth.clamp((int)(значение.x() * 255.0f), 0, 255);
        int g = Mth.clamp((int)(значение.y() * 255.0f), 0, 255);
        int b = Mth.clamp((int)(значение.z() * 255.0f), 0, 255);
        return r << 16 | g << 8 | b;
    }

    private static float[] вода(МирКопия мир, Vec3 камера, float dt) {
        BlockPos где = BlockPos.containing((Position)камера);
        FluidState в = мир.getFluidState(где);
        boolean вВоде = в.is(FluidTags.WATER) && камера.y < (double)((float)где.getY() + в.getHeight(мир, где));
        float тиков = dt * 20.0f;
        float f = водаТиков = вВоде ? Math.min(600.0f, водаТиков + тиков) : Math.max(0.0f, водаТиков - 10.0f * тиков);
        if (!вВоде) {
            водаДо = 0.0f;
            водаОт = 0.0f;
            return null;
        }
        float зрение = водаТиков >= 600.0f ? 1.0f : Mth.clamp((float)(водаТиков / 100.0f), (float)0.0f, (float)1.0f) * 0.6f + (водаТиков < 100.0f ? 0.0f : Mth.clamp((float)((водаТиков - 100.0f) / 500.0f), (float)0.0f, (float)1.0f)) * 0.39999998f;
        водаОт = -8.0f;
        водаДо = 96.0f * Math.max(0.25f, зрение);
        Biome место = мир.место(где.getX(), где.getY(), где.getZ());
        int цвет = место != null ? КамераБори.цвет(место, EnvironmentAttributes.WATER_FOG_COLOR) : 329011;
        float r = (float)(цвет >> 16 & 0xFF) / 255.0f;
        float g = (float)(цвет >> 8 & 0xFF) / 255.0f;
        float b = (float)(цвет & 0xFF) / 255.0f;
        if (r > 0.0f && g > 0.0f && b > 0.0f) {
            float w = Math.min(1.0f / r, Math.min(1.0f / g, 1.0f / b));
            r = r * (1.0f - зрение) + r * w * зрение;
            g = g * (1.0f - зрение) + g * w * зрение;
            b = b * (1.0f - зрение) + b * w * зрение;
        }
        return new float[]{r, g, b};
    }

    private static float водаДоля(double отКамеры) {
        return водаДо > водаОт ? (float)КамераБори.зажать((отКамеры - (double)водаОт) / (double)(водаДо - водаОт), 0.0, 1.0) : 0.0f;
    }

    private static void строить(Vec3 камера) {
        МирКопия мир = МирКопия.ОН;
        for (long где : мир.убранные.toLongArray()) {
            СЕТКИ.remove(где);
        }
        мир.убранные.clear();
        long начало = System.nanoTime();
        while (!мир.грязные.isEmpty() && System.nanoTime() - начало < 5000000L) {
            long где = КамераБори.ближний(мир.грязные, камера);
            мир.грязные.remove(где);
            СЕТКИ.remove(где);
            Сетка новая = КамераБори.построить(мир, где);
            if (новая == null) continue;
            СЕТКИ.put(где, новая);
        }
    }

    private static long ближний(LongOpenHashSet какие, Vec3 камера) {
        long лучший = 0L;
        double ближе = Double.MAX_VALUE;
        LongIterator it = какие.iterator();
        while (it.hasNext()) {
            double dz;
            double dy;
            long где = it.nextLong();
            double dx = (double)(SectionPos.sectionToBlockCoord((int)SectionPos.x((long)где)) + 8) - камера.x;
            double d = dx * dx + (dy = (double)(SectionPos.sectionToBlockCoord((int)SectionPos.y((long)где)) + 8) - камера.y) * dy + (dz = (double)(SectionPos.sectionToBlockCoord((int)SectionPos.z((long)где)) + 8) - камера.z) * dz;
            if (!(d < ближе)) continue;
            ближе = d;
            лучший = где;
        }
        return лучший;
    }

    /**
     * Раскладывает секцию в готовые вершины: блоки и жидкости тесселируются один раз
     * за перестройку секции, а не каждый кадр. Раньше здесь хранились
     * {@code BlockModelRenderState}, и каждый кадр каждый блок снова превращался в
     * submit-узлы — на 5x5 чанков это сотни тысяч узлов за кадр и падение до 3-5 fps.
     * 1.21.1 рисовал ровно такие же закешированные вершины из VertexBuffer.
     */
    private static Сетка построить(МирКопия мир, long где) {
        LevelChunkSection секция = мир.секция(где);
        if (секция == null || секция.hasOnlyAir()) {
            return null;
        }
        Minecraft игра = Minecraft.getInstance();
        if (игра.level == null || рендерерБлоков == null || наборМоделей == null) {
            return null;
        }
        int ox = SectionPos.sectionToBlockCoord((int)SectionPos.x((long)где));
        int oy = SectionPos.sectionToBlockCoord((int)SectionPos.y((long)где));
        int oz = SectionPos.sectionToBlockCoord((int)SectionPos.z((long)где));
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        Запись[] слои = new Запись[ChunkSectionLayer.values().length];
        Запись жидкостиСекции = new Запись();
        ArrayList<BlockEntity> вещи = new ArrayList<BlockEntity>();
        BlockQuadOutput выход = (x, y, z, квад, узор) ->
                КамераБори.слой(слои, квад.materialInfo().layer()).putBlockBakedQuad(x, y, z, квад, узор);
        for (int y = 0; y < 16; ++y) {
            for (int z = 0; z < 16; ++z) {
                for (int x = 0; x < 16; ++x) {
                    BlockState блок = секция.getBlockState(x, y, z);
                    if (блок.isAir()) continue;
                    p.set(ox + x, oy + y, oz + z);
                    FluidState вода = блок.getFluidState();
                    if (!вода.isEmpty()) {
                        // Жидкость пишет вершины в абсолютных координатах блока; переносим
                        // их в координаты секции, чтобы вся секция рисовалась одним узлом.
                        Запись капли = new Запись();
                        жидкости.tesselate(мир, p, (ChunkSectionLayer слой) -> капли, блок, вода);
                        if (!капли.пусто()) {
                            капли.добавитьВ(жидкостиСекции, -(float)ox, -(float)oy, -(float)oz);
                        }
                    }
                    if (блок.getRenderShape() == RenderShape.MODEL) {
                        рендерерБлоков.tesselateBlock(выход, (float)x, (float)y, (float)z, мир, p, блок,
                                наборМоделей.get(блок), блок.getSeed(p));
                    }
                    // 26.3 убрал RenderShape.ENTITYBLOCK_ANIMATED: блок-сущности
                    // рисуются своим рендерером независимо от формы блока.
                    if (!(блок.getBlock() instanceof EntityBlock)) continue;
                    BlockEntity вещь = ((EntityBlock)блок.getBlock()).newBlockEntity(p.immutable(), блок);
                    if (вещь == null) continue;
                    вещь.setLevel(игра.level);
                    вещи.add(вещь);
                }
            }
        }
        return new Сетка(слои, жидкостиСекции, вещи, ox, oy, oz);
    }

    private static Запись слой(Запись[] слои, ChunkSectionLayer слой) {
        int i = слой.ordinal();
        Запись запись = слои[i];
        if (запись == null) {
            запись = new Запись();
            слои[i] = запись;
        }
        return запись;
    }

    private static void собрать(Minecraft игра, LivingEntity кого, МирКопия мир, Vec3 камера, Vec3 середина, Vec3 он,
            float доля, float[] фон, Matrix4f проекция, Matrix4f вид, float поворот, float наклон) {
        long т0 = System.nanoTime();
        double предел2 = (double)ТУМАН_ДО * (double)ТУМАН_ДО + 768.0;
        PoseStack поза = new PoseStack();
        int секций = 0;
        for (Сетка с : СЕТКИ.values()) {
            double dx = (double)с.ox + 8.0 - камера.x;
            double dy = (double)с.oy + 8.0 - камера.y;
            double dz = (double)с.oz + 8.0 - камера.z;
            if (dx * dx + dy * dy + dz * dz > предел2) continue;
            ++секций;
            поза.pushPose();
            поза.translate((double)с.ox - камера.x, (double)с.oy - камера.y, (double)с.oz - камера.z);
            // Один submit-узел на слой секции вместо узла на каждый блок: вершины уже
            // тесселированы при постройке секции, кадр их только копирует.
            for (int i = 0; i < с.слои.length; ++i) {
                Запись запись = с.слои[i];
                if (запись == null || запись.пусто()) continue;
                RenderType тип = КамераБори.тип(ChunkSectionLayer.values()[i]);
                отправки.submitCustomGeometry(поза, тип, запись::вылить);
            }
            if (!с.жидкости.пусто()) {
                отправки.submitCustomGeometry(поза, RenderTypes.translucentMovingBlock(), с.жидкости::вылить);
            }
            поза.popPose();
        }
        long т1 = System.nanoTime();
        КамераБори.настроитьКамеру(камера, поворот, наклон, проекция, вид);
        КамераБори.вещи(игра, мир, камера, середина, он, доля, поза);
        КамераБори.существа(игра, мир, камера, середина, он, доля, поза, кого);
        long т2 = System.nanoTime();
        КамераБори.частицы(игра, камера, доля, проекция, вид);
        КамераБори.осадки(игра, мир, камера, доля);
        long т3 = System.nanoTime();
        КамераБори.нарисовать(игра, проекция, вид, картинкаВид, new Vector4f(фон[0], фон[1], фон[2], 1.0f), отправки, true);
        long т4 = System.nanoTime();
        КамераБори.учёт(секций, т0, т1, т2, т3, т4);
    }

    private static RenderType тип(ChunkSectionLayer слой) {
        return switch (слой) {
            case SOLID -> RenderTypes.solidMovingBlock();
            case CUTOUT -> RenderTypes.cutoutMovingBlock();
            case TRANSLUCENT -> RenderTypes.translucentMovingBlock();
        };
    }

    private static void настроитьКамеру(Vec3 камера, float поворот, float наклон, Matrix4f проекция, Matrix4f вид) {
        CameraRenderState к = камераКадр;
        к.pos = камера;
        к.xRot = наклон;
        к.yRot = поворот;
        к.initialized = true;
        к.isFirstPerson = false;
        к.smartCull = false;
        к.orientation = new Quaternionf().rotationYXZ((float)Math.PI - поворот * ГРАД, -наклон * ГРАД, 0.0f);
        к.projectionMatrix = проекция;
        к.viewRotationMatrix = вид;
    }

    private static void нарисовать(Minecraft игра, Matrix4f проекция, Matrix4f вид, GpuTextureView цель,
            Vector4f очистка, SubmitNodeStorage что, boolean сПогодой) {
        FeatureRenderDispatcher диспетчер = игра.gameRenderer.featureRenderDispatcher();
        Matrix4fStack стек = RenderSystem.getModelViewStack();
        стек.pushMatrix();
        стек.identity();
        стек.mul(вид);
        RenderSystem.backupProjectionMatrix();
        GpuBufferSlice буферПроекции = проекции.getBuffer(проекция);
        RenderSystem.setProjectionMatrix(буферПроекции, ProjectionType.PERSPECTIVE);
        GpuDevice устройство = RenderSystem.getDevice();
        FeatureRenderDispatcher.PreparedFrame кадр = диспетчер.prepareFrame(что);
        try {
            // Очистка идёт тем же кодировщиком и через сам проход. Раньше цвет и глубина
            // чистились отдельным кодировщиком, который никогда не отправлялся (submit),
            // а проход создавался с Optional.empty() — то есть без очистки вовсе. Текстура
            // оставалась нулевой, глубина — мусором, поэтому превью было пустым.
            CommandEncoder кодировщик = устройство.createCommandEncoder();
            try (RenderPass проход = кодировщик.createRenderPass(() -> "Borya window", цель,
                    Optional.of(очистка), глубинаВид, OptionalDouble.of(1.0))) {
                RenderSystem.bindDefaultUniforms(проход);
                FeatureRenderDispatcher.renderAllFeatures(проход, кадр);
                if (сПогодой) {
                    КамераБори.дождь(игра, проход);
                }
            }
            кодировщик.submit();
        }
        finally {
            кадр.close();
            стек.popMatrix();
            RenderSystem.restoreProjectionMatrix();
        }
    }

    private static void вещи(Minecraft игра, МирКопия мир, Vec3 камера, Vec3 середина, Vec3 он, float доля, PoseStack поза) {
        игра.getBlockEntityRenderDispatcher().prepare(камера);
        for (Сетка с : СЕТКИ.values()) {
            for (BlockEntity вещь : с.вещи) {
                BlockPos p = вещь.getBlockPos();
                Vec3 центр = new Vec3((double)p.getX() + 0.5, (double)p.getY() + 0.5, (double)p.getZ() + 0.5).subtract(камера);
                float туман = КамераБори.дымка(центр, камера, он, середина);
                if (туман >= 0.999f) continue;
                BlockEntityRenderState состояние = игра.getBlockEntityRenderDispatcher().tryExtractRenderState(вещь, доля, null, false);
                if (состояние == null) continue;
                состояние.lightCoords = КамераБори.свет(мир, p, 9);
                поза.pushPose();
                поза.translate((double)p.getX() - камера.x, (double)p.getY() - камера.y, (double)p.getZ() - камера.z);
                игра.getBlockEntityRenderDispatcher().submit(состояние, поза, отправки, камераКадр);
                поза.popPose();
            }
        }
    }

    private static void существа(Minecraft игра, МирКопия мир, Vec3 камера, Vec3 середина, Vec3 он, float доля, PoseStack поза,
            LivingEntity борис) {
        EntityRenderDispatcher рисует = игра.getEntityRenderDispatcher();
        for (Entity кто : СуществаВОкне.кого()) {
            Vec3 где = кто.getPosition(доля);
            Vec3 серединаКто = где.add(0.0, (double)кто.getBbHeight() * 0.5, 0.0).subtract(камера);
            if (КамераБори.дымка(серединаКто, камера, он, середина) >= 0.999f) continue;
            BlockPos ногиКто = BlockPos.containing((double)где.x, (double)(где.y + 0.1), (double)где.z);
            if (мир.есть(ногиКто) && мир.getBlockState(ногиКто).isSolidRender()) continue;
            EntityRenderState состояние = рисует.extractEntity(кто, доля);
            if (состояние == null) continue;
            состояние.lightCoords = КамераБори.свет(мир, BlockPos.containing((double)где.x, (double)(где.y + (double)кто.getEyeHeight()), (double)где.z), 9);
            состояние.distanceToCameraSq = где.distanceToSqr(камера);
            рисует.submit(состояние, камераКадр, где.x - камера.x, где.y - камера.y, где.z - камера.z, поза, отправки);
        }
        // Сам Боря рисуется всегда, без отсечения туманом и вырезом: он центр окна.
        EntityRenderState сам = рисует.extractEntity(net.donila.friend.client.preview.PreviewIdentities.обеспечить(борис), доля);
        if (сам == null) {
            return;
        }
        сам.lightCoords = КамераБори.свет(мир, BlockPos.containing((double)он.x, (double)(он.y + (double)борис.getEyeHeight()), (double)он.z), 11);
        сам.distanceToCameraSq = он.distanceToSqr(камера);
        рисует.submit(сам, камераКадр, он.x - камера.x, он.y - камера.y, он.z - камера.z, поза, отправки);
    }

    private static void частицы(Minecraft игра, Vec3 камера, float доля, Matrix4f проекция, Matrix4f вид) {
        if (игра.level == null) {
            return;
        }
        КАМЕРА_ЧАСТИЦ.поставить(камера);
        частицыКадр.reset();
        Frustum видно = new Frustum(проекция, вид);
        видно.prepare(камера.x, камера.y, камера.z);
        игра.particleEngine.extract(частицыКадр, видно, КАМЕРА_ЧАСТИЦ, доля);
        частицыКадр.submit(отправки, камераКадр);
    }

    /**
     * Осадки рисует штатный 26.3 WeatherEffectRenderer: колонки дождя/снега считаются
     * по копии мира (высота, биом, осадки), как раньше, а геометрию, текстуры и
     * конвейер берёт ваниль. Результат рисуется в тот же проход после submit-узлов.
     */
    private static void осадки(Minecraft игра, МирКопия мир, Vec3 камера, float доля) {
        ОкноБориСостояние с = ОкноБориScreen.состояние;
        float сила = с == null ? 0.0f : с.дождь();
        погодаКадр.reset();
        погодаЖдёт = null;
        if (сила <= 0.0f) {
            return;
        }
        WeatherRenderState кадр = погодаКадр;
        кадр.intensity = сила;
        кадр.radius = ОСАДКИ_ВОКРУГ;
        int i = Mth.floor((double)камера.x);
        int j = Mth.floor((double)камера.y);
        int k = Mth.floor((double)камера.z);
        int l = ОСАДКИ_ВОКРУГ;
        long тики = игра.level.getGameTime();
        float g = (float)тики + доля;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int n = k - l; n <= k + l; ++n) {
            for (int o = i - l; o <= i + l; ++o) {
                Biome место = мир.место(o, j, n);
                int q = мир.верх(o, n);
                if (место == null || !место.hasPrecipitation() || q == Integer.MIN_VALUE) continue;
                int r = Math.max(j - l, q);
                int s = Math.max(j + l, q);
                if (r == s) continue;
                RandomSource случай = RandomSource.create((long)(o * o * 3121 + o * 45238971 ^ n * n * 418711 + n * 13761));
                p.set(o, r, n);
                Biome.Precipitation что = место.getPrecipitationAt(BlockPos.containing((double)o, (double)r, (double)n), r);
                int свет = КамераБори.свет(мир, p, 0);
                if (что == Biome.Precipitation.RAIN) {
                    int u = (int)(тики & 0x1FFFFL);
                    int v = o * o * 3121 + o * 45238971 + n * n * 418711 + n * 13761 & 0xFF;
                    float h = 3.0f + случай.nextFloat();
                    float сдвиг = -((float)(u + v) + доля) / 32.0f * h % 32.0f;
                    кадр.rainColumns.add(new WeatherEffectRenderer.ColumnInstance(o, n, r, s, 0.0f, сдвиг, свет));
                    continue;
                }
                if (что != Biome.Precipitation.SNOW) continue;
                float падает = -((float)(тики & 0x1FFL) + доля) / 512.0f;
                float вбок = (float)(случай.nextDouble() + (double)g * 0.01 * (double)((float)случай.nextGaussian()));
                float вниз = (float)(случай.nextDouble() + (double)(g * (float)случай.nextGaussian()) * 0.001);
                int факел = (LightCoordsUtil.block(свет) * 3 + 15) / 4;
                int небо = (LightCoordsUtil.sky(свет) * 3 + 15) / 4;
                кадр.snowColumns.add(new WeatherEffectRenderer.ColumnInstance(o, n, r, s, вбок, падает + вниз,
                        LightCoordsUtil.pack(факел, небо)));
            }
        }
        if (кадр.rainColumns.isEmpty() && кадр.snowColumns.isEmpty()) {
            return;
        }
        игра.levelRenderer.weatherEffectRenderer().prepare(камера, кадр);
        погодаЖдёт = кадр;
    }

    private static WeatherRenderState погодаЖдёт;

    private static void дождь(Minecraft игра, RenderPass проход) {
        WeatherRenderState кадр = погодаЖдёт;
        погодаЖдёт = null;
        if (кадр == null) {
            return;
        }
        игра.levelRenderer.weatherEffectRenderer().render(кадр, проход);
    }

    private static float дымка(Vec3 т, Vec3 камера, Vec3 он, Vec3 середина) {
        double dx = т.x - (он.x - камера.x);
        double dy = т.y - (середина.y - камера.y);
        double dz = т.z - (он.z - камера.z);
        double d = Math.max(Math.sqrt(dx * dx + dz * dz), Math.abs(dy));
        double q = КамераБори.зажать((d - 22.0) / 8.0, 0.0, 1.0);
        return Math.max((float)(q * q * (3.0 - 2.0 * q)), КамераБори.водаДоля(т.length()));
    }

    private static double зажать(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    private static int свет(МирКопия мир, BlockPos p, int неТемнее) {
        return LightCoordsUtil.pack((int)Math.max(мир.getLightLevel(LightLayer.BLOCK, p), неТемнее), (int)мир.getLightLevel(LightLayer.SKY, p));
    }

    /**
     * Троттледная диагностика стоимости кадра окна: секции/сущности/частицы/проход.
     * Печатается не чаще раза в 5 секунд, чтобы сама не влияла на кадры.
     */
    private static void учёт(int секций, long т0, long т1, long т2, long т3, long т4) {
        long сейчас = System.currentTimeMillis();
        if (сейчас - учётБыл < 5000L) {
            return;
        }
        учётБыл = сейчас;
        McFriend.LOGGER.info("ОКНО | кадр {} мс: блоки {} ({} секций), сущности {} , частицы+осадки {}, проход {}",
                String.format("%.1f", (т4 - т0) / 1e6),
                String.format("%.1f", (т1 - т0) / 1e6), секций,
                String.format("%.1f", (т2 - т1) / 1e6),
                String.format("%.1f", (т3 - т2) / 1e6),
                String.format("%.1f", (т4 - т3) / 1e6));
    }

    private static long учётБыл;

    /**
     * Не даёт камере окна оказаться внутри блока: в лесу она попадала в ствол или
     * листву, и центральное превью выглядело пустым/чёрным. Идём от Бори к желаемой
     * точке и останавливаемся перед первым непроходимым блоком.
     */
    private static Vec3 свободно(Vec3 от, Vec3 куда) {
        МирКопия мир = МирКопия.ОН;
        int шагов = 12;
        Vec3 последняя = от;
        for (int i = 1; i <= шагов; ++i) {
            Vec3 точка = от.add(куда.subtract(от).scale((double)i / (double)шагов));
            BlockPos где = BlockPos.containing(точка);
            if (!мир.есть(где)) continue;
            if (!мир.getBlockState(где).getCollisionShape(мир, где).isEmpty()) {
                return последняя;
            }
            последняя = точка;
        }
        return куда;
    }

    private static void вставить(GuiGraphicsExtractor g, Minecraft игра, int x1, int y1, int x2, int y2) {
        if (картинкаВид == null) {
            return;
        }
        float gs = (float)игра.getWindow().getGuiScale();
        int ax = Math.round((float)x1 / gs);
        int ay = Math.round((float)y1 / gs);
        int bx = Math.round((float)x2 / gs);
        int by = Math.round((float)y2 / gs);
        // Текстурная цель хранится снизу вверх, поэтому V идёт от 1 к 0.
        g.blit(картинкаВид, выборка, ax, ay, bx - ax, by - ay, 0.0f, 1.0f, 1.0f, 0.0f);
    }

    /** Готовая геометрия одной секции: вершины по слоям, жидкости плюс блок-сущности. */
    private record Сетка(Запись[] слои, Запись жидкости, List<BlockEntity> вещи, int ox, int oy, int oz) {
    }

    /**
     * Копит вершины в плоском массиве, чтобы кадр мог отдать их без единого
     * выделения памяти. Формат записи: x, y, z, u, v, свет, цвет, nx, ny, nz.
     */
    private static final class Запись implements VertexConsumer {
        private static final int ШАГ = 10;
        private float[] данные = new float[ШАГ * 64];
        private int мест;
        private int начало;

        boolean пусто() {
            return this.мест == 0;
        }

        /** Переносит вершины другой записи со сдвигом — жидкости приходят в абсолютных координатах. */
        void добавитьВ(Запись цель, float dx, float dy, float dz) {
            for (int i = 0; i < this.мест; i += ШАГ) {
                цель.рост();
                int к = цель.мест;
                цель.данные[к] = this.данные[i] + dx;
                цель.данные[к + 1] = this.данные[i + 1] + dy;
                цель.данные[к + 2] = this.данные[i + 2] + dz;
                System.arraycopy(this.данные, i + 3, цель.данные, к + 3, ШАГ - 3);
                цель.мест += ШАГ;
            }
        }

        private void рост() {
            if (this.мест + ШАГ <= this.данные.length) {
                return;
            }
            this.данные = java.util.Arrays.copyOf(this.данные, this.данные.length * 2);
        }

        void вылить(PoseStack.Pose поза, VertexConsumer out) {
            float[] д = this.данные;
            for (int i = 0; i < this.мест; i += ШАГ) {
                out.addVertex(поза, д[i], д[i + 1], д[i + 2])
                        .setColor((int)д[i + 6])
                        .setUv(д[i + 3], д[i + 4])
                        .setLight((int)д[i + 5])
                        .setNormal(д[i + 7], д[i + 8], д[i + 9]);
            }
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.рост();
            this.начало = this.мест;
            this.данные[this.мест] = x;
            this.данные[this.мест + 1] = y;
            this.данные[this.мест + 2] = z;
            this.данные[this.мест + 3] = 0.0f;
            this.данные[this.мест + 4] = 0.0f;
            this.данные[this.мест + 5] = (float)0xF000F0;
            this.данные[this.мест + 6] = (float)-1;
            this.данные[this.мест + 7] = 0.0f;
            this.данные[this.мест + 8] = 0.0f;
            this.данные[this.мест + 9] = 1.0f;
            this.мест += ШАГ;
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this.setColor(a << 24 | r << 16 | g << 8 | b);
        }

        @Override
        public VertexConsumer setColor(int argb) {
            this.данные[this.начало + 6] = (float)argb;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.данные[this.начало + 3] = u;
            this.данные[this.начало + 4] = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            this.данные[this.начало + 5] = (float)(u & 0xFFFF | v << 16);
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.данные[this.начало + 7] = x;
            this.данные[this.начало + 8] = y;
            this.данные[this.начало + 9] = z;
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }
    }

    @Environment(value=EnvType.CLIENT)
    private static final class КамераЧастиц
    extends Camera {
        private КамераЧастиц() {
        }

        void поставить(Vec3 где) {
            this.setPosition(где);
            this.setRotation(0.0f, 0.0f);
        }
    }
}
