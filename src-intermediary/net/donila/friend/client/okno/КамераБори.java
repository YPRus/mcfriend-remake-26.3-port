/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.okno;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.client.okno.МирКопия;
import net.donila.friend.client.okno.ОкноБориScreen;
import net.donila.friend.client.okno.СуществаВОкне;
import net.donila.friend.okno.ОкноБориСостояние;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1059;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_1920;
import net.minecraft.class_1921;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_1959;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2343;
import net.minecraft.class_2374;
import net.minecraft.class_243;
import net.minecraft.class_2464;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2826;
import net.minecraft.class_284;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_291;
import net.minecraft.class_293;
import net.minecraft.class_2960;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_3610;
import net.minecraft.class_4076;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_4696;
import net.minecraft.class_5819;
import net.minecraft.class_5944;
import net.minecraft.class_6367;
import net.minecraft.class_6854;
import net.minecraft.class_757;
import net.minecraft.class_761;
import net.minecraft.class_765;
import net.minecraft.class_776;
import net.minecraft.class_778;
import net.minecraft.class_824;
import net.minecraft.class_8251;
import net.minecraft.class_827;
import net.minecraft.class_898;
import net.minecraft.class_9799;
import net.minecraft.class_9801;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

@Environment(value=EnvType.CLIENT)
public final class КамераБори {
    static class_5944 шейдер;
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
    static final float[] ЗЕМЛЯ;
    static final float ПОДСВЕТКА = 0.25f;
    static final int СВЕТ_БОРИ = 11;
    static final int СВЕТ_ВЕЩЕЙ = 9;
    static final int СВЕТ_СУЩЕСТВ = 9;
    private static final class_2960 ДОЖДЬ;
    private static final class_2960 СНЕГ;
    static final int ОСАДКИ_ВОКРУГ = 10;
    private static final float[] СТРУЙКА_X;
    private static final float[] СТРУЙКА_Z;
    static final long СТРОИТЬ_НС = 5000000L;
    static final float МЫШЬ_ВБОК = 240.0f;
    static final float МЫШЬ_ВВЕРХ = 120.0f;
    private static final float ГРАД = (float)Math.PI / 180;
    private static final Long2ObjectOpenHashMap<Сетка> СЕТКИ;
    private static class_9799[] буферы;
    private static class_6367 картинка;
    private static class_6367 маска;
    private static float база;
    private static float тянутоВбок;
    private static float тянутоВверх;
    private static boolean тянут;
    private static long было;
    private static float небо;
    private static float водаТиков;
    private static float водаОт;
    private static float водаДо;
    static final float ВОДА_ОТ = -8.0f;
    static final float ВОДА_ДО = 96.0f;
    private static final КамераЧастиц КАМЕРА_ЧАСТИЦ;

    private КамераБори() {
    }

    static boolean можно() {
        return шейдер != null;
    }

    static void взять() {
        тянут = true;
    }

    static void тянуть(double поШирине, double поВысоте) {
        тянутоВбок += (float)(поШирине * 240.0);
        тянутоВверх = class_3532.method_15363((float)(тянутоВверх + (float)(поВысоте * 120.0)), (float)-25.0f, (float)65.0f);
    }

    static void отпустить() {
        тянут = false;
    }

    static void закрыть() {
        for (Сетка с : СЕТКИ.values()) {
            КамераБори.освободить(с);
        }
        СЕТКИ.clear();
        МирКопия.ОН.убранные.clear();
        if (буферы != null) {
            for (class_9799 б : буферы) {
                б.close();
            }
            буферы = null;
        }
        if (картинка != null) {
            картинка.method_1238();
            картинка = null;
        }
        if (маска != null) {
            маска.method_1238();
            маска = null;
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

    private static void освободить(Сетка с) {
        for (class_291 vb : с.слои()) {
            if (vb == null) continue;
            vb.close();
        }
    }

    static void рисовать(class_332 g, class_1309 кого, int x1, int y1, int x2, int y2, float доля) {
        float[] фон;
        class_310 игра = class_310.method_1551();
        int w = x2 - x1;
        int h = y2 - y1;
        if (w <= 0 || h <= 0 || шейдер == null) {
            return;
        }
        g.method_51452();
        long сейчас = class_156.method_658();
        float dt = было == 0L ? 0.0f : Math.min(0.1f, (float)(сейчас - было) / 1000.0f);
        было = сейчас;
        class_243 он = кого.method_30950(доля);
        float цель = class_3532.method_17821((float)доля, (float)кого.field_6220, (float)кого.field_6283) + 180.0f - 40.0f;
        float f = база = Float.isNaN(база) ? цель : база + class_3532.method_15393((float)(цель - база)) * (1.0f - (float)Math.exp(-dt / 0.5f));
        if (!тянут) {
            float тает = (float)Math.exp(-dt / 0.25f);
            тянутоВбок *= тает;
            тянутоВверх *= тает;
        }
        float поворот = база + тянутоВбок;
        float наклон = class_3532.method_15363((float)(15.0f + тянутоВверх), (float)-10.0f, (float)80.0f);
        class_243 середина = он.method_1031(0.0, (double)(кого.method_17682() * 0.55f), 0.0);
        class_243 камера = середина.method_1020(class_243.method_1030((float)наклон, (float)поворот).method_1021((double)4.2f));
        КамераБори.строить(камера);
        ОкноБориСостояние с = ОкноБориScreen.состояние;
        float солнце = с == null ? 0.0f : с.солнце();
        float дождь = с == null ? 0.0f : с.дождь();
        float гроза = с == null ? 0.0f : с.гроза();
        МирКопия мир = МирКопия.ОН;
        int надГоловой = мир.method_8314(class_1944.field_9284, class_2338.method_49637((double)он.field_1352, (double)(он.field_1351 + (double)кого.method_5751()), (double)он.field_1350));
        небо = Float.isNaN(небо) ? (float)надГоловой : небо + ((float)надГоловой - небо) * (1.0f - (float)Math.exp(-dt / 0.6f));
        float[] вода = КамераБори.вода(мир, камера, dt);
        float[] fArray = фон = вода != null ? вода : КамераБори.фон(мир, он, солнце, дождь, гроза, небо / 15.0f);
        if (картинка == null) {
            картинка = new class_6367(w, h, true, class_310.field_1703);
            маска = new class_6367(w, h, false, class_310.field_1703);
        } else if (КамераБори.картинка.field_1482 != w || КамераБори.картинка.field_1481 != h) {
            картинка.method_1234(w, h, class_310.field_1703);
            маска.method_1234(w, h, class_310.field_1703);
        }
        картинка.method_1236(фон[0], фон[1], фон[2], 1.0f);
        картинка.method_1230(class_310.field_1703);
        картинка.method_1235(true);
        Matrix4f проекция = new Matrix4f().perspective(0.87266463f, (float)w / (float)h, 0.05f, 128.0f);
        Matrix4f вид = new Matrix4f().rotateX(наклон * ((float)Math.PI / 180)).rotateY((поворот + 180.0f) * ((float)Math.PI / 180));
        КамераБори.мир(игра, проекция, вид, камера, середина, он, фон, солнце, дождь, гроза, w, h);
        КамераБори.вещиИБоря(игра, кого, проекция, вид, камера, середина, он, доля, поворот, наклон, фон);
        КамераБори.прозрачное(игра, проекция, вид, камера);
        КамераБори.частицы(игра, проекция, вид, камера, поворот, наклон, доля, фон);
        игра.method_1522().method_1235(true);
        КамераБори.вставить(g, игра, x1, y1, x2, y2);
    }

    private static float[] фон(МирКопия мир, class_243 он, float солнце, float дождь, float гроза, float открыто) {
        float k;
        float серый;
        class_1959 место = мир.место(class_3532.method_15357((double)он.field_1352), class_3532.method_15357((double)он.field_1351), class_3532.method_15357((double)он.field_1350));
        int цвет = место != null ? место.method_8697() : 7907327;
        float яр = 0.18f + 0.82f * class_3532.method_15363((float)(class_3532.method_15362((float)(солнце * ((float)Math.PI * 2))) * 2.0f + 0.5f), (float)0.0f, (float)1.0f);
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
        return new float[]{class_3532.method_16439((float)открыто, (float)пещера, (float)r), class_3532.method_16439((float)открыто, (float)пещера, (float)g), class_3532.method_16439((float)открыто, (float)(пещера * 1.25f), (float)b)};
    }

    private static float[] вода(МирКопия мир, class_243 камера, float dt) {
        class_2338 где = class_2338.method_49638((class_2374)камера);
        class_3610 в = мир.method_8316(где);
        boolean вВоде = в.method_15767(class_3486.field_15517) && камера.field_1351 < (double)((float)где.method_10264() + в.method_15763((class_1922)мир, где));
        float тиков = dt * 20.0f;
        float f = водаТиков = вВоде ? Math.min(600.0f, водаТиков + тиков) : Math.max(0.0f, водаТиков - 10.0f * тиков);
        if (!вВоде) {
            водаДо = 0.0f;
            водаОт = 0.0f;
            return null;
        }
        float зрение = водаТиков >= 600.0f ? 1.0f : class_3532.method_15363((float)(водаТиков / 100.0f), (float)0.0f, (float)1.0f) * 0.6f + (водаТиков < 100.0f ? 0.0f : class_3532.method_15363((float)((водаТиков - 100.0f) / 500.0f), (float)0.0f, (float)1.0f)) * 0.39999998f;
        водаОт = -8.0f;
        водаДо = 96.0f * Math.max(0.25f, зрение);
        class_1959 место = мир.место(где.method_10263(), где.method_10264(), где.method_10260());
        int цвет = место != null ? место.method_8713() : 329011;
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

    private static void строить(class_243 камера) {
        МирКопия мир = МирКопия.ОН;
        for (long где : мир.убранные.toLongArray()) {
            Сетка с = (Сетка)СЕТКИ.remove(где);
            if (с == null) continue;
            КамераБори.освободить(с);
        }
        мир.убранные.clear();
        long начало = System.nanoTime();
        while (!мир.грязные.isEmpty() && System.nanoTime() - начало < 5000000L) {
            Сетка новая;
            long где = КамераБори.ближний(мир.грязные, камера);
            мир.грязные.remove(где);
            Сетка старая = (Сетка)СЕТКИ.remove(где);
            if (старая != null) {
                КамераБори.освободить(старая);
            }
            if ((новая = КамераБори.построить(мир, где, камера)) == null) continue;
            СЕТКИ.put(где, (Object)новая);
        }
    }

    private static long ближний(LongOpenHashSet какие, class_243 камера) {
        long лучший = 0L;
        double ближе = Double.MAX_VALUE;
        LongIterator it = какие.iterator();
        while (it.hasNext()) {
            double dz;
            double dy;
            long где = it.nextLong();
            double dx = (double)(class_4076.method_18688((int)class_4076.method_18686((long)где)) + 8) - камера.field_1352;
            double d = dx * dx + (dy = (double)(class_4076.method_18688((int)class_4076.method_18689((long)где)) + 8) - камера.field_1351) * dy + (dz = (double)(class_4076.method_18688((int)class_4076.method_18690((long)где)) + 8) - камера.field_1350) * dz;
            if (!(d < ближе)) continue;
            ближе = d;
            лучший = где;
        }
        return лучший;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static Сетка построить(МирКопия мир, long где, class_243 камера) {
        class_2826 секция = мир.секция(где);
        if (секция == null || секция.method_38292()) {
            return null;
        }
        class_310 игра = class_310.method_1551();
        class_776 блоки = игра.method_1541();
        List слои = class_1921.method_22720();
        if (буферы == null) {
            буферы = new class_9799[слои.size()];
            for (int i = 0; i < слои.size(); ++i) {
                КамераБори.буферы[i] = new class_9799(((class_1921)слои.get(i)).method_22722());
            }
        }
        class_287[] строят = new class_287[слои.size()];
        class_4587 поза = new class_4587();
        class_5819 случай = class_5819.method_43047();
        int ox = class_4076.method_18688((int)class_4076.method_18686((long)где));
        int oy = class_4076.method_18688((int)class_4076.method_18689((long)где));
        int oz = class_4076.method_18688((int)class_4076.method_18690((long)где));
        class_2338.class_2339 p = new class_2338.class_2339();
        ArrayList<class_2586> вещи = new ArrayList<class_2586>();
        class_778.method_20544();
        try {
            for (int y = 0; y < 16; ++y) {
                for (int z = 0; z < 16; ++z) {
                    for (int x = 0; x < 16; ++x) {
                        class_2343 сущ;
                        class_2586 вещь;
                        class_2248 i3;
                        class_2464 форма;
                        class_2680 блок = секция.method_12254(x, y, z);
                        if (блок.method_26215()) continue;
                        p.method_10103(ox + x, oy + y, oz + z);
                        class_3610 вода = блок.method_26227();
                        if (!вода.method_15769()) {
                            int i2 = КамераБори.слой(слои, class_4696.method_23680((class_3610)вода));
                            блоки.method_3352((class_2338)p, (class_1920)мир, (class_4588)КамераБори.строитель(строят, i2), блок, вода);
                        }
                        if ((форма = блок.method_26217()) == class_2464.field_11458) {
                            int i3 = КамераБори.слой(слои, class_4696.method_23679((class_2680)блок));
                            поза.method_22903();
                            поза.method_46416((float)x, (float)y, (float)z);
                            блоки.method_3355(блок, (class_2338)p, (class_1920)мир, поза, (class_4588)КамераБори.строитель(строят, i3), true, случай);
                            поза.method_22909();
                            continue;
                        }
                        if (форма != class_2464.field_11456 || !((i3 = блок.method_26204()) instanceof class_2343) || (вещь = (сущ = (class_2343)i3).method_10123(p.method_10062(), блок)) == null) continue;
                        вещь.method_31662((class_1937)игра.field_1687);
                        вещи.add(вещь);
                    }
                }
            }
        }
        finally {
            class_778.method_20545();
        }
        class_291[] готово = new class_291[слои.size()];
        for (int i = 0; i < слои.size(); ++i) {
            class_9801 сетка;
            class_9801 class_98012 = сетка = строят[i] == null ? null : строят[i].method_60794();
            if (сетка == null) continue;
            if (слои.get(i) == class_1921.method_23583()) {
                сетка.method_60819(буферы[i], class_8251.method_49906((float)((float)(камера.field_1352 - (double)ox)), (float)((float)(камера.field_1351 - (double)oy)), (float)((float)(камера.field_1350 - (double)oz))));
            }
            class_291 vb = new class_291(class_291.class_8555.field_44793);
            vb.method_1353();
            vb.method_1352(сетка);
            готово[i] = vb;
        }
        class_291.method_1354();
        for (class_9799 б : буферы) {
            б.method_60809();
        }
        return new Сетка(готово, вещи);
    }

    private static class_287 строитель(class_287[] строят, int i) {
        if (строят[i] == null) {
            строят[i] = new class_287(буферы[i], class_293.class_5596.field_27382, class_290.field_1590);
        }
        return строят[i];
    }

    private static int слой(List<class_1921> слои, class_1921 какой) {
        int i = слои.indexOf(какой);
        return i < 0 ? 0 : i;
    }

    private static void мир(class_310 игра, Matrix4f проекция, Matrix4f вид, class_243 камера, class_243 середина, class_243 он, float[] фон, float солнце, float дождь, float гроза, int w, int h) {
        int i;
        class_5944 sh = шейдер;
        List слои = class_1921.method_22720();
        float д = 1.0f - class_3532.method_15363((float)(1.0f - (class_3532.method_15362((float)(солнце * ((float)Math.PI * 2))) * 2.0f + 0.2f)), (float)0.0f, (float)1.0f);
        д *= 1.0f - дождь * 5.0f / 16.0f;
        float темнота = (д *= 1.0f - гроза * 5.0f / 16.0f) * 0.8f + 0.2f;
        float оттенок = class_3532.method_16439((float)0.35f, (float)темнота, (float)1.0f);
        class_243 к = середина.method_1020(камера);
        sh.method_35785("SkyFactor").method_1251(темнота * 0.95f + 0.05f);
        sh.method_35785("SkyTint").method_1249(оттенок, оттенок, 1.0f);
        sh.method_35785("Gamma").method_1251(1.0f);
        sh.method_35785("Lift").method_1251(0.25f);
        sh.method_35785("CutTo").method_1249((float)к.field_1352, (float)к.field_1351, (float)к.field_1350);
        sh.method_35785("CutRadius").method_1251(1.25f);
        sh.method_35785("CutEnd").method_1251(1.0f - 0.45f / (float)к.method_1033());
        sh.method_35785("CutFeet").method_1251((float)(он.field_1351 - камера.field_1351) + 1.05f);
        sh.method_35785("CapTint").method_1254(ЗЕМЛЯ[0], ЗЕМЛЯ[1], ЗЕМЛЯ[2], 1.0f);
        sh.method_35785("MaskSize").method_1255((float)w, (float)h);
        sh.method_35785("FogCenter").method_1249((float)(он.field_1352 - камера.field_1352), (float)(середина.field_1351 - камера.field_1351), (float)(он.field_1350 - камера.field_1350));
        sh.method_35785("FogFrom").method_1251(22.0f);
        sh.method_35785("FogTo").method_1251(30.0f);
        sh.method_35785("FogTint").method_1254(фон[0], фон[1], фон[2], 1.0f);
        sh.method_35785("WaterFrom").method_1251(водаОт);
        sh.method_35785("WaterTo").method_1251(водаДо);
        RenderSystem.setShaderTexture((int)0, (class_2960)class_1059.field_5275);
        int атлас = игра.method_1531().method_4619(class_1059.field_5275).method_4624();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        маска.method_1236(0.0f, 0.0f, 0.0f, 0.0f);
        маска.method_1230(class_310.field_1703);
        маска.method_1235(true);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask((boolean)false);
        for (i = 0; i < слои.size(); ++i) {
            if (КамераБори.сквозь((class_1921)слои.get(i))) continue;
            КамераБори.нарисовать(игра, sh, слои, i, 1.0f, атлас, проекция, вид, камера);
        }
        картинка.method_1235(true);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc((int)515);
        RenderSystem.depthMask((boolean)true);
        GL11.glCullFace((int)1028);
        КамераБори.нарисовать(игра, sh, слои, слои.indexOf(class_1921.method_23577()), 2.0f, маска.method_30277(), проекция, вид, камера);
        GL11.glCullFace((int)1029);
        RenderSystem.disableBlend();
        for (i = 0; i < слои.size(); ++i) {
            if (КамераБори.сквозь((class_1921)слои.get(i))) continue;
            КамераБори.нарисовать(игра, sh, слои, i, 0.0f, атлас, проекция, вид, камера);
        }
        class_291.method_1354();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void частицы(class_310 игра, Matrix4f проекция, Matrix4f вид, class_243 камера, float поворот, float наклон, float доля, float[] фон) {
        if (игра.field_1687 == null) {
            return;
        }
        картинка.method_1235(true);
        Matrix4f былаПроекция = new Matrix4f((Matrix4fc)RenderSystem.getProjectionMatrix());
        class_8251 былаСортировка = RenderSystem.getVertexSorting();
        float туманОт = RenderSystem.getShaderFogStart();
        float туманДо = RenderSystem.getShaderFogEnd();
        float[] туманЦвет = (float[])RenderSystem.getShaderFogColor().clone();
        class_6854 туманФорма = RenderSystem.getShaderFogShape();
        Matrix4fStack стек = RenderSystem.getModelViewStack();
        RenderSystem.setProjectionMatrix((Matrix4f)проекция, (class_8251)class_8251.field_43360);
        стек.pushMatrix();
        стек.identity();
        стек.mul((Matrix4fc)вид);
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setShaderFogStart((float)(водаДо > водаОт ? водаОт : 26.2f));
        RenderSystem.setShaderFogEnd((float)(водаДо > водаОт ? Math.min(водаДо, 34.2f) : 34.2f));
        RenderSystem.setShaderFogColor((float)фон[0], (float)фон[1], (float)фон[2], (float)1.0f);
        RenderSystem.setShaderFogShape((class_6854)class_6854.field_36350);
        RenderSystem.enableDepthTest();
        КАМЕРА_ЧАСТИЦ.поставить(камера, поворот, наклон);
        try {
            игра.field_1713.method_3049(игра.field_1773.method_22974(), (class_4184)КАМЕРА_ЧАСТИЦ, доля);
        }
        finally {
            стек.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix((Matrix4f)былаПроекция, (class_8251)былаСортировка);
            RenderSystem.setShaderFogStart((float)туманОт);
            RenderSystem.setShaderFogEnd((float)туманДо);
            RenderSystem.setShaderFogColor((float)туманЦвет[0], (float)туманЦвет[1], (float)туманЦвет[2], (float)туманЦвет[3]);
            RenderSystem.setShaderFogShape((class_6854)туманФорма);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask((boolean)true);
        }
    }

    private static void прозрачное(class_310 игра, Matrix4f проекция, Matrix4f вид, class_243 камера) {
        class_5944 sh = шейдер;
        List слои = class_1921.method_22720();
        картинка.method_1235(true);
        RenderSystem.setShaderTexture((int)0, (class_2960)class_1059.field_5275);
        int атлас = игра.method_1531().method_4619(class_1059.field_5275).method_4624();
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc((int)515);
        RenderSystem.depthMask((boolean)true);
        RenderSystem.enableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate((int)770, (int)771, (int)1, (int)771);
        sh.method_35785("CutRadius").method_1251(0.0f);
        for (int i = 0; i < слои.size(); ++i) {
            if (!КамераБори.сквозь((class_1921)слои.get(i))) continue;
            КамераБори.нарисовать(игра, sh, слои, i, 0.0f, атлас, проекция, вид, камера);
        }
        sh.method_35785("CutRadius").method_1251(1.25f);
        class_291.method_1354();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    }

    private static boolean сквозь(class_1921 слой) {
        return слой == class_1921.method_23583() || слой == class_1921.method_29997();
    }

    private static void нарисовать(class_310 игра, class_5944 sh, List<class_1921> слои, int i, float режим, int вМаске, Matrix4f проекция, Matrix4f вид, class_243 камера) {
        if (i < 0) {
            return;
        }
        class_1921 слой = слои.get(i);
        игра.method_1531().method_4619(class_1059.field_5275).method_4527(false, слой != class_1921.method_23581());
        sh.method_60897(class_293.class_5596.field_27382, вид, проекция, игра.method_22683());
        sh.method_35785("ColorModulator").method_1254(1.0f, 1.0f, 1.0f, 1.0f);
        sh.method_35785("AlphaCut").method_1251(слой == class_1921.method_23579() ? 0.5f : (слой == class_1921.method_23581() || слой == class_1921.method_29997() ? 0.1f : 0.0f));
        sh.method_35785("Mode").method_1251(режим);
        sh.method_34583("MaskSampler", (Object)вМаске);
        sh.method_34586();
        class_284 сдвиг = sh.field_29482;
        for (Long2ObjectMap.Entry е : СЕТКИ.long2ObjectEntrySet()) {
            class_291 vb = ((Сетка)е.getValue()).слои()[i];
            if (vb == null) continue;
            long где = е.getLongKey();
            if (сдвиг != null) {
                сдвиг.method_1249((float)((double)class_4076.method_18688((int)class_4076.method_18686((long)где)) - камера.field_1352), (float)((double)class_4076.method_18688((int)class_4076.method_18689((long)где)) - камера.field_1351), (float)((double)class_4076.method_18688((int)class_4076.method_18690((long)где)) - камера.field_1350));
                сдвиг.method_1300();
            }
            vb.method_1353();
            vb.method_35665();
        }
        if (сдвиг != null) {
            сдвиг.method_1249(0.0f, 0.0f, 0.0f);
        }
        sh.method_34585();
    }

    private static float дымка(class_243 т, class_243 камера, class_243 он, class_243 середина) {
        double dx = т.field_1352 - (он.field_1352 - камера.field_1352);
        double dy = т.field_1351 - (середина.field_1351 - камера.field_1351);
        double dz = т.field_1350 - (он.field_1350 - камера.field_1350);
        double d = Math.max(Math.sqrt(dx * dx + dz * dz), Math.abs(dy));
        double q = КамераБори.зажать((d - 22.0) / 8.0, 0.0, 1.0);
        return Math.max((float)(q * q * (3.0 - 2.0 * q)), КамераБори.водаДоля(т.method_1033()));
    }

    private static double зажать(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    private static void вДымке(class_4597.class_4598 буфер, float доля, float[] фон, Runnable что) {
        if (доля <= 0.001f) {
            что.run();
            буфер.method_22993();
            return;
        }
        float былоОт = RenderSystem.getShaderFogStart();
        float былоДо = RenderSystem.getShaderFogEnd();
        float[] былЦвет = (float[])RenderSystem.getShaderFogColor().clone();
        RenderSystem.setShaderFogStart((float)-1.0f);
        RenderSystem.setShaderFogEnd((float)0.0f);
        RenderSystem.setShaderFogColor((float)фон[0], (float)фон[1], (float)фон[2], (float)доля);
        что.run();
        буфер.method_22993();
        RenderSystem.setShaderFogStart((float)былоОт);
        RenderSystem.setShaderFogEnd((float)былоДо);
        RenderSystem.setShaderFogColor((float)былЦвет[0], (float)былЦвет[1], (float)былЦвет[2], (float)былЦвет[3]);
    }

    private static void вещиИБоря(class_310 игра, class_1309 кого, Matrix4f проекция, Matrix4f вид, class_243 камера, class_243 середина, class_243 он, float доля, float поворот, float наклон, float[] фон) {
        Matrix4f былаПроекция = new Matrix4f((Matrix4fc)RenderSystem.getProjectionMatrix());
        class_8251 былаСортировка = RenderSystem.getVertexSorting();
        RenderSystem.setProjectionMatrix((Matrix4f)проекция, (class_8251)class_8251.field_43360);
        Matrix4fStack стопка = RenderSystem.getModelViewStack();
        стопка.pushMatrix();
        стопка.set((Matrix4fc)вид);
        RenderSystem.applyModelViewMatrix();
        class_308.method_27869();
        class_4597.class_4598 буфер = игра.method_22940().method_23000();
        class_4587 поза = new class_4587();
        МирКопия мир = МирКопия.ОН;
        class_243 к = середина.method_1020(камера);
        float ноги = (float)(он.field_1351 - камера.field_1351);
        class_824 рисуетВещи = игра.method_31975();
        for (Object с : СЕТКИ.values()) {
            for (class_2586 вещь : ((Сетка)с).вещи()) {
                class_827 р = рисуетВещи.method_3550(вещь);
                class_2338 p = вещь.method_11016();
                float туман = КамераБори.дымка(p.method_46558().method_1020(камера), камера, он, середина);
                if (р == null || туман >= 0.999f || КамераБори.вырезано(p.method_46558().method_1020(камера), к, ноги)) continue;
                поза.method_22903();
                поза.method_22904((double)p.method_10263() - камера.field_1352, (double)p.method_10264() - камера.field_1351, (double)p.method_10260() - камера.field_1350);
                КамераБори.вДымке(буфер, туман, фон, () -> {
                    try {
                        р.method_3569(вещь, доля, поза, (class_4597)буфер, КамераБори.свет(мир, p, 9), class_4608.field_21444);
                    }
                    catch (RuntimeException runtimeException) {
                        // empty catch block
                    }
                });
                поза.method_22909();
            }
        }
        class_898 рисуетСуществ = игра.method_1561();
        рисуетСуществ.method_24196(new Quaternionf().rotationYXZ((float)Math.PI - поворот * ((float)Math.PI / 180), -наклон * ((float)Math.PI / 180), 0.0f));
        рисуетСуществ.method_3948(false);
        for (class_1297 кто : СуществаВОкне.кого()) {
            class_243 где = кто.method_30950(доля);
            class_243 серединаКто = где.method_1031(0.0, (double)кто.method_17682() * 0.5, 0.0).method_1020(камера);
            float туман = КамераБори.дымка(серединаКто, камера, он, середина);
            class_2338 ногиКто = class_2338.method_49637((double)где.field_1352, (double)(где.field_1351 + 0.1), (double)где.field_1350);
            if (туман >= 0.999f || КамераБори.вырезано(серединаКто, к, ноги) || мир.есть(ногиКто) && мир.method_8320(ногиКто).method_26216((class_1922)мир, ногиКто)) continue;
            int светКто = КамераБори.свет(мир, class_2338.method_49637((double)где.field_1352, (double)(где.field_1351 + (double)кто.method_5751()), (double)где.field_1350), 9);
            КамераБори.вДымке(буфер, туман, фон, () -> {
                try {
                    RenderSystem.runAsFancy(() -> рисуетСуществ.method_3954(кто, где.field_1352 - камера.field_1352, где.field_1351 - камера.field_1351, где.field_1350 - камера.field_1350, class_3532.method_16439((float)доля, (float)кто.field_5982, (float)кто.method_36454()), доля, поза, (class_4597)буфер, светКто));
                }
                catch (RuntimeException runtimeException) {
                    // empty catch block
                }
            });
        }
        int свет = КамераБори.свет(мир, class_2338.method_49637((double)он.field_1352, (double)(он.field_1351 + (double)кого.method_5751()), (double)он.field_1350), 11);
        RenderSystem.runAsFancy(() -> рисуетСуществ.method_3954((class_1297)кого, он.field_1352 - камера.field_1352, он.field_1351 - камера.field_1351, он.field_1350 - камера.field_1350, class_3532.method_16439((float)доля, (float)кого.field_5982, (float)кого.method_36454()), доля, поза, (class_4597)буфер, свет));
        буфер.method_22993();
        рисуетСуществ.method_3948(true);
        КамераБори.осадки(игра, мир, камера, доля);
        class_308.method_24211();
        стопка.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix((Matrix4f)былаПроекция, (class_8251)былаСортировка);
    }

    private static void осадки(class_310 игра, МирКопия мир, class_243 камера, float доля) {
        float сила;
        ОкноБориСостояние с = ОкноБориScreen.состояние;
        float f = сила = с == null ? 0.0f : с.дождь();
        if (сила <= 0.0f) {
            return;
        }
        игра.field_1773.method_22974().method_3316();
        int i = class_3532.method_15357((double)камера.field_1352);
        int j = class_3532.method_15357((double)камера.field_1351);
        int k = class_3532.method_15357((double)камера.field_1350);
        int l = 10;
        int m = -1;
        long тики = class_156.method_658() / 50L;
        float g = (float)тики + доля;
        class_289 т = class_289.method_1348();
        class_287 б = null;
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask((boolean)false);
        RenderSystem.setShader(class_757::method_34546);
        class_2338.class_2339 p = new class_2338.class_2339();
        for (int n = k - l; n <= k + l; ++n) {
            for (int o = i - l; o <= i + l; ++o) {
                class_1959 место = мир.место(o, j, n);
                int q = мир.верх(o, n);
                if (место == null || !место.method_48163() || q == Integer.MIN_VALUE) continue;
                int по = (n - k + 16) * 32 + o - i + 16;
                double d = (double)СТРУЙКА_X[по] * 0.5;
                double e = (double)СТРУЙКА_Z[по] * 0.5;
                int r = Math.max(j - l, q);
                int s = Math.max(j + l, q);
                int t = Math.max(q, j);
                if (r == s) continue;
                class_5819 случай = class_5819.method_43049((long)(o * o * 3121 + o * 45238971 ^ n * n * 418711 + n * 13761));
                p.method_10103(o, r, n);
                class_1959.class_1963 что = место.method_48162((class_2338)p);
                float x1 = (float)((double)o - камера.field_1352 - d + 0.5);
                float z1 = (float)((double)n - камера.field_1350 - e + 0.5);
                float x2 = (float)((double)o - камера.field_1352 + d + 0.5);
                float z2 = (float)((double)n - камера.field_1350 + e + 0.5);
                float верх = (float)((double)s - камера.field_1351);
                float низ = (float)((double)r - камера.field_1351);
                double dx = (double)o + 0.5 - камера.field_1352;
                double dz = (double)n + 0.5 - камера.field_1350;
                float даль = (float)Math.sqrt(dx * dx + dz * dz) / (float)l;
                p.method_10103(o, t, n);
                int свет = class_761.method_23794((class_1920)мир, (class_2338)p);
                if (что == class_1959.class_1963.field_9382) {
                    if (m != 0) {
                        if (m >= 0) {
                            class_286.method_43433((class_9801)б.method_60800());
                        }
                        m = 0;
                        RenderSystem.setShaderTexture((int)0, (class_2960)ДОЖДЬ);
                        б = т.method_60827(class_293.class_5596.field_27382, class_290.field_1584);
                    }
                    int u = (int)(тики & 0x1FFFFL);
                    int v = o * o * 3121 + o * 45238971 + n * n * 418711 + n * 13761 & 0xFF;
                    float h = 3.0f + случай.method_43057();
                    float сдвиг = -((float)(u + v) + доля) / 32.0f * h % 32.0f;
                    float а = ((1.0f - даль * даль) * 0.5f + 0.5f) * сила;
                    б.method_22912(x1, верх, z1).method_22913(0.0f, (float)r * 0.25f + сдвиг).method_22915(1.0f, 1.0f, 1.0f, а).method_60803(свет);
                    б.method_22912(x2, верх, z2).method_22913(1.0f, (float)r * 0.25f + сдвиг).method_22915(1.0f, 1.0f, 1.0f, а).method_60803(свет);
                    б.method_22912(x2, низ, z2).method_22913(1.0f, (float)s * 0.25f + сдвиг).method_22915(1.0f, 1.0f, 1.0f, а).method_60803(свет);
                    б.method_22912(x1, низ, z1).method_22913(0.0f, (float)s * 0.25f + сдвиг).method_22915(1.0f, 1.0f, 1.0f, а).method_60803(свет);
                    continue;
                }
                if (что != class_1959.class_1963.field_9383) continue;
                if (m != 1) {
                    if (m >= 0) {
                        class_286.method_43433((class_9801)б.method_60800());
                    }
                    m = 1;
                    RenderSystem.setShaderTexture((int)0, (class_2960)СНЕГ);
                    б = т.method_60827(class_293.class_5596.field_27382, class_290.field_1584);
                }
                float падает = -((float)(тики & 0x1FFL) + доля) / 512.0f;
                float вбок = (float)(случай.method_43058() + (double)g * 0.01 * (double)((float)случай.method_43059()));
                float вниз = (float)(случай.method_43058() + (double)(g * (float)случай.method_43059()) * 0.001);
                float а = ((1.0f - даль * даль) * 0.3f + 0.5f) * сила;
                int небо = ((свет >> 16 & 0xFFFF) * 3 + 240) / 4;
                int факел = ((свет & 0xFFFF) * 3 + 240) / 4;
                б.method_22912(x1, верх, z1).method_22913(0.0f + вбок, (float)r * 0.25f + падает + вниз).method_22915(1.0f, 1.0f, 1.0f, а).method_22921(факел, небо);
                б.method_22912(x2, верх, z2).method_22913(1.0f + вбок, (float)r * 0.25f + падает + вниз).method_22915(1.0f, 1.0f, 1.0f, а).method_22921(факел, небо);
                б.method_22912(x2, низ, z2).method_22913(1.0f + вбок, (float)s * 0.25f + падает + вниз).method_22915(1.0f, 1.0f, 1.0f, а).method_22921(факел, небо);
                б.method_22912(x1, низ, z1).method_22913(0.0f + вбок, (float)s * 0.25f + падает + вниз).method_22915(1.0f, 1.0f, 1.0f, а).method_22921(факел, небо);
            }
        }
        if (m >= 0) {
            class_286.method_43433((class_9801)б.method_60800());
        }
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask((boolean)true);
        игра.field_1773.method_22974().method_3315();
    }

    private static int свет(МирКопия мир, class_2338 p, int неТемнее) {
        return class_765.method_23687((int)Math.max(мир.method_8314(class_1944.field_9282, p), неТемнее), (int)мир.method_8314(class_1944.field_9284, p));
    }

    private static boolean вырезано(class_243 т, class_243 к, float ноги) {
        double l2 = к.method_1027();
        if (l2 < 1.0E-4 || т.field_1351 <= (double)(ноги + 1.05f)) {
            return false;
        }
        double t = т.method_1026(к) / l2;
        return t > 0.0 && t < 1.0 - (double)0.45f / Math.sqrt(l2) && т.method_1022(к.method_1021(t)) < 1.25;
    }

    private static void вставить(class_332 g, class_310 игра, int x1, int y1, int x2, int y2) {
        float gs = (float)игра.method_22683().method_4495();
        float ax = (float)x1 / gs;
        float ay = (float)y1 / gs;
        float bx = (float)x2 / gs;
        float by = (float)y2 / gs;
        Matrix4f m = g.method_51448().method_23760().method_23761();
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.setShader(class_757::method_34542);
        RenderSystem.setShaderTexture((int)0, (int)картинка.method_30277());
        class_287 б = class_289.method_1348().method_60827(class_293.class_5596.field_27382, class_290.field_1585);
        б.method_22918(m, ax, ay, 0.0f).method_22913(0.0f, 1.0f);
        б.method_22918(m, ax, by, 0.0f).method_22913(0.0f, 0.0f);
        б.method_22918(m, bx, by, 0.0f).method_22913(1.0f, 0.0f);
        б.method_22918(m, bx, ay, 0.0f).method_22913(1.0f, 1.0f);
        class_286.method_43433((class_9801)б.method_60800());
        RenderSystem.enableDepthTest();
    }

    static {
        ЗЕМЛЯ = new float[]{0.07f, 0.06f, 0.055f};
        ДОЖДЬ = class_2960.method_60656((String)"textures/environment/rain.png");
        СНЕГ = class_2960.method_60656((String)"textures/environment/snow.png");
        СТРУЙКА_X = new float[1024];
        СТРУЙКА_Z = new float[1024];
        for (int i = 0; i < 32; ++i) {
            for (int j = 0; j < 32; ++j) {
                float f = j - 16;
                float g = i - 16;
                float h = class_3532.method_15355((float)(f * f + g * g));
                КамераБори.СТРУЙКА_X[i << 5 | j] = -g / h;
                КамераБори.СТРУЙКА_Z[i << 5 | j] = f / h;
            }
        }
        СЕТКИ = new Long2ObjectOpenHashMap();
        база = Float.NaN;
        небо = Float.NaN;
        КАМЕРА_ЧАСТИЦ = new КамераЧастиц();
    }

    @Environment(value=EnvType.CLIENT)
    private record Сетка(class_291[] слои, List<class_2586> вещи) {
    }

    @Environment(value=EnvType.CLIENT)
    private static final class КамераЧастиц
    extends class_4184 {
        private КамераЧастиц() {
        }

        void поставить(class_243 где, float поворот, float наклон) {
            this.method_19322(где);
            this.method_19325(поворот, наклон);
        }
    }
}

