/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.okno;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import net.donila.friend.McFriend;
import net.donila.friend.client.okno.КамераБори;
import net.donila.friend.client.okno.МирКопия;
import net.donila.friend.client.okno.ОкноБориКлиент;
import net.donila.friend.client.okno.СуществаВОкне;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.okno.КуклаБори;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориФигура;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.ЖелезныеВещи;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1041;
import net.minecraft.class_1058;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1723;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2561;
import net.minecraft.class_276;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_293;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3936;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_490;
import net.minecraft.class_5348;
import net.minecraft.class_5481;
import net.minecraft.class_6367;
import net.minecraft.class_757;
import net.minecraft.class_9801;
import org.joml.Matrix4f;

@Environment(value=EnvType.CLIENT)
public final class ОкноБориScreen
extends class_437
implements class_3936<ОкноБори> {
    static volatile ОкноБориСостояние состояние;
    private static КуклаБори кукла;
    private static int куклаЧья;
    private static final ArrayDeque<ОкноБориФигура> ждутКукле;
    static final int КУКЛЕ_ЗАПАС = 3;
    private static final int ШИР = 370;
    private static final int ВЫС = 244;
    private static final int КАРТ_Ш = 374;
    private static final int КАРТ_В = 253;
    private static final class_2960 РАМКА;
    private static final class_2960 ТАБЛИЧКА;
    private static final int ТАБЛ_Ш = 84;
    private static final int ТАБЛ_В = 26;
    private static final int ТАБЛ_X = 143;
    private static final int РАМКА_Ш = 374;
    private static final int РАМКА_В = 248;
    private static final int ПОЛОСА = 12;
    private static final int ПОЛОСА_НИЗ = 13;
    private static final int УГОЛОК = 26;
    private static final int ШАГ_РИСУНКА = 16;
    private static final int ЦX = 185;
    private static final int ЦY = 122;
    private static final int СЖАТО = 14;
    private static final double ФОН_МС = 150.0;
    private static final double УГОЛКИ_МС = 160.0;
    private static final double ПЕРЕЛЁТ = 1.4;
    private static final double ТАБЛ_С = 125.0;
    private static final double ТАБЛ_МС = 210.0;
    private static final double ВНУТРИ_С = 165.0;
    private static final double ВНУТРИ_МС = 150.0;
    private static final double УПРУГОСТЬ = 1.25;
    private static final double ПЕРИОД = 0.8;
    private static final double КОНЕЦ;
    private static final int ТЁМНЫЙ = -15527149;
    private static final long НАЧАТЬ = Long.MIN_VALUE;
    private long откр = Long.MIN_VALUE;
    private long закр = -1L;
    private double закрОт;
    private boolean звукТаблички;
    private class_6367 резкий;
    private static final class_2960 СЕРДЦЕ;
    private static final class_2960 ЕДА;
    private static final class_2960 МОЛНИЯ;
    private static final int БРОНЯ_X = 17;
    private static final int БРОНЯ_Y = 30;
    private static final int БРОНЯ_Я = 32;
    private static final int БРОНЯ_ШАГ = 38;
    private static final int БОРЯ_X1 = 53;
    private static final int БОРЯ_Y1 = 30;
    private static final int БОРЯ_X2 = 197;
    private static final int БОРЯ_Y2 = 176;
    private static final int ИНСТР_X = 17;
    private static final int ИНСТР_Y = 184;
    private static final int ИНСТР_Я = 22;
    private static final int ЩИТ_X = 175;
    private static final int П_X1 = 203;
    private static final int П_X2 = 353;
    private static final int ГДЕ_Y1 = 30;
    private static final int ГДЕ_Y2 = 58;
    private static final int ДЕЛО_Y1 = 62;
    private static final int ДЕЛО_Y2 = 104;
    private static final int ПОЛОСЫ_Y1 = 108;
    private static final int ПОЛОСЫ_Y2 = 170;
    private static final int НУЖНО_Y1 = 174;
    private static final int НУЖНО_Y2 = 206;
    private static final int ЧАСТЕЙ = 10;
    private static final int ЧАСТЬ = 12;
    private static final int ПОДПИСЬ = -4934476;
    private static final int БЕЛЫЙ = -1;
    private static final int РУКА = -1522361;
    private static final class_2960[] СИЛУЭТ;
    private final ОкноБори menu;
    private float k = 1.0f;
    private float x0;
    private float y0;
    private boolean тянем;

    static void фигура(ОкноБориФигура ф) {
        class_310 игра = class_310.method_1551();
        if (игра.field_1687 == null || !(игра.field_1755 instanceof ОкноБориScreen)) {
            return;
        }
        if (кукла == null || кукла.method_37908() != игра.field_1687 || куклаЧья != ф.боря()) {
            кукла = new КуклаБори((class_1937)игра.field_1687);
            куклаЧья = ф.боря();
        }
        ждутКукле.add(ф);
        while (ждутКукле.size() > 3) {
            ждутКукле.poll();
        }
    }

    static void забытьКуклу() {
        ждутКукле.clear();
    }

    public ОкноБориScreen(ОкноБори menu, class_1661 твой, class_2561 title) {
        super(title);
        this.menu = menu;
        МирКопия.ОН.очистить();
        СуществаВОкне.очистить();
    }

    public ОкноБори getMenu() {
        return this.menu;
    }

    public boolean method_25421() {
        return false;
    }

    private void раскладка() {
        class_1041 окно = this.field_22787.method_22683();
        int p = (int)Math.max(1.0, Math.floor(Math.min(0.6 * (double)окно.method_4489() / 370.0, 0.75 * (double)окно.method_4506() / 244.0)));
        double gs = окно.method_4495();
        this.k = (float)((double)p / gs);
        this.x0 = (float)(Math.floor((double)(окно.method_4489() - 370 * p) / 2.0) / gs);
        this.y0 = (float)(Math.floor((double)(окно.method_4506() - 244 * p) / 2.0 + (double)(3 * p)) / gs);
    }

    public void method_25394(class_332 g, int mouseX, int mouseY, float partialTick) {
        double t = this.миг();
        if (this.закр >= 0L && t <= 0.0) {
            return;
        }
        this.фон(g, mouseX, mouseY, partialTick, ОкноБориScreen.плавно(ОкноБориScreen.зажать(t / 150.0, 0.0, 1.0)));
        this.раскладка();
        ОкноБориСостояние с = состояние;
        boolean раскрыта = t >= 160.0;
        class_4587 pose = g.method_51448();
        pose.method_22903();
        pose.method_46416(this.x0, this.y0, 0.0f);
        pose.method_22905(this.k, this.k, 1.0f);
        RenderSystem.enableBlend();
        if (раскрыта) {
            g.method_25290(РАМКА, -2, -7, 0.0f, 0.0f, 374, 253, 374, 253);
            this.ящик(g, 53, 30, 197, 176);
            this.броня(g);
            this.инструменты(g, с);
            this.справа(g, с);
        } else {
            this.рамка(g, t);
        }
        pose.method_22909();
        if (раскрыта) {
            this.боря(g, с, mouseX, mouseY);
            double а = 1.0 - ОкноБориScreen.плавно(ОкноБориScreen.зажать((t - 165.0) / 150.0, 0.0, 1.0));
            if (а > 0.002) {
                pose.method_22903();
                pose.method_46416(this.x0, this.y0, 400.0f);
                pose.method_22905(this.k, this.k, 1.0f);
                g.method_25294(10, 10, 360, 233, (int)Math.round(а * 255.0) << 24 | 0x131313);
                pose.method_22909();
            }
        }
        this.табличка(g, t);
        if (t >= КОНЕЦ && this.закр < 0L) {
            this.подсказка(g, mouseX, mouseY);
        }
    }

    private double миг() {
        long сейчас = class_156.method_658();
        if (this.откр == Long.MIN_VALUE) {
            this.откр = сейчас;
            ОкноБориScreen.звук(class_3417.field_48793, 0.25, 1.0);
        }
        double t = Math.min((double)(сейчас - this.откр), КОНЕЦ);
        if (this.закр >= 0L) {
            return Math.max(0.0, this.закрОт - (double)(сейчас - this.закр));
        }
        if (!this.звукТаблички && t >= 125.0) {
            this.звукТаблички = true;
            ОкноБориScreen.звук(class_3417.field_15197, 0.15, 0.8);
        }
        return t;
    }

    private static void звук(class_3414 з, double громкость, double высота) {
        class_310.method_1551().method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)з, (float)((float)высота), (float)((float)громкость)));
    }

    static double зажать(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    private static double плавно(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static double сПерелётом(double t, double c1) {
        double c3 = c1 + 1.0;
        return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
    }

    private static double упруго(double t, double a, double п) {
        if (t <= 0.0) {
            return 0.0;
        }
        if (t >= 1.0) {
            return 1.0;
        }
        a = Math.max(1.0, a);
        double s = п / (Math.PI * 2) * Math.asin(1.0 / a);
        return a * Math.pow(2.0, -10.0 * t) * Math.sin((t - s) * 2.0 * Math.PI / п) + 1.0;
    }

    private static double ход(double t, double t0, double t1) {
        double p = ОкноБориScreen.зажать((t - t0) / Math.max(1.0, t1 - t0), 0.0, 1.0);
        return p >= 1.0 ? 1.0 : ОкноБориScreen.сПерелётом(p, 1.4);
    }

    private static int[] размер(double t) {
        double ex = ОкноБориScreen.ход(t, 0.0, 96.0);
        double ey = ОкноБориScreen.ход(t, 64.0, 160.0);
        return new int[]{(int)Math.round(14.0 + 173.0 * ex), (int)Math.round(14.0 + 110.0 * ey)};
    }

    private void рамка(class_332 g, double t) {
        int[] пол = ОкноБориScreen.размер(t);
        int x = 185 - пол[0];
        int y = 122 - пол[1];
        int w = 2 * пол[0];
        int h = 2 * пол[1];
        if (w > 24 && h > 25) {
            g.method_25294(x + 12, y + 12, x + w - 12, y + h - 13, -15527149);
        }
        this.вдоль(g, x, y, w, 5, 12);
        this.вдоль(g, x, y + h - 13, w, 240, 13);
        this.поперёк(g, x, y, h, 0, 12);
        this.поперёк(g, x + w - 12, y, h, 362, 12);
        g.method_25290(РАМКА, x, y, 0.0f, 5.0f, 26, 26, 374, 253);
        g.method_25290(РАМКА, x + w - 26, y, 348.0f, 5.0f, 26, 26, 374, 253);
        g.method_25290(РАМКА, x, y + h - 26, 0.0f, 227.0f, 26, 26, 374, 253);
        g.method_25290(РАМКА, x + w - 26, y + h - 26, 348.0f, 227.0f, 26, 26, 374, 253);
    }

    private void вдоль(class_332 g, int x, int y, int w, int v, int tt) {
        int n;
        for (int d = x; d < x + w; d += n) {
            int s;
            for (s = d + 2; s < 26; s += 16) {
            }
            while (s >= 348) {
                s -= 16;
            }
            n = Math.min(x + w - d, 348 - s);
            g.method_25290(РАМКА, d, y, (float)s, (float)v, n, tt, 374, 253);
        }
    }

    private void поперёк(class_332 g, int x, int y, int h, int u, int tt) {
        int n;
        for (int d = y; d < y + h; d += n) {
            int s;
            for (s = d + 7; s < 31; s += 16) {
            }
            while (s >= 227) {
                s -= 16;
            }
            n = Math.min(y + h - d, 227 - s);
            g.method_25290(РАМКА, x, d, (float)u, (float)s, tt, n, 374, 253);
        }
    }

    private void табличка(class_332 g, double t) {
        double м;
        double pt = (t - 125.0) / 210.0;
        if (pt <= 0.0) {
            return;
        }
        double d = м = pt >= 1.0 ? 1.0 : ОкноБориScreen.упруго(pt, 1.25, 0.8);
        if (Math.abs(м - 1.0) < 0.005) {
            м = 1.0;
        }
        if (м <= 0.001) {
            return;
        }
        int верх = t >= 160.0 ? -2 : 122 - ОкноБориScreen.размер(t)[1];
        int тy = верх - 5;
        class_4587 pose = g.method_51448();
        pose.method_22903();
        pose.method_46416(this.x0, this.y0, 500.0f);
        pose.method_22905(this.k, this.k, 1.0f);
        RenderSystem.enableBlend();
        if (м == 1.0) {
            g.method_25290(ТАБЛИЧКА, 143, тy, 0.0f, 0.0f, 84, 26, 84, 26);
        } else {
            pose.method_22904(185.0, (double)тy + 13.0, 0.0);
            pose.method_22905((float)м, (float)м, 1.0f);
            g.method_25290(ТАБЛИЧКА, -42, -13, 0.0f, 0.0f, 84, 26, 84, 26);
        }
        pose.method_22909();
    }

    private void фон(class_332 g, int mouseX, int mouseY, float доля, double аф) {
        boolean таять;
        class_276 мир = this.field_22787.method_1522();
        boolean bl = таять = аф < 1.0;
        if (таять) {
            if (this.резкий == null || this.резкий.field_1482 != мир.field_1482 || this.резкий.field_1481 != мир.field_1481) {
                if (this.резкий != null) {
                    this.резкий.method_1238();
                }
                this.резкий = new class_6367(мир.field_1482, мир.field_1481, false, class_310.field_1703);
            }
            GlStateManager._glBindFramebuffer((int)36008, (int)мир.field_1476);
            GlStateManager._glBindFramebuffer((int)36009, (int)this.резкий.field_1476);
            GlStateManager._glBlitFrameBuffer((int)0, (int)0, (int)мир.field_1482, (int)мир.field_1481, (int)0, (int)0, (int)мир.field_1482, (int)мир.field_1481, (int)16384, (int)9728);
            this.резкий.method_1235(false);
            RenderSystem.colorMask((boolean)false, (boolean)false, (boolean)false, (boolean)true);
            RenderSystem.clearColor((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
            RenderSystem.clear((int)16384, (boolean)class_310.field_1703);
            RenderSystem.colorMask((boolean)true, (boolean)true, (boolean)true, (boolean)true);
            мир.method_1235(false);
        } else if (this.резкий != null) {
            this.резкий.method_1238();
            this.резкий = null;
        }
        this.method_25420(g, mouseX, mouseY, доля);
        g.method_51452();
        if (таять) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(class_757::method_34543);
            RenderSystem.setShaderTexture((int)0, (int)this.резкий.method_30277());
            Matrix4f м = g.method_51448().method_23760().method_23761();
            float a = (float)(1.0 - аф);
            class_287 bb = class_289.method_1348().method_60827(class_293.class_5596.field_27382, class_290.field_1575);
            bb.method_22918(м, 0.0f, 0.0f, 0.0f).method_22913(0.0f, 1.0f).method_22915(1.0f, 1.0f, 1.0f, a);
            bb.method_22918(м, 0.0f, (float)this.field_22790, 0.0f).method_22913(0.0f, 0.0f).method_22915(1.0f, 1.0f, 1.0f, a);
            bb.method_22918(м, (float)this.field_22789, (float)this.field_22790, 0.0f).method_22913(1.0f, 0.0f).method_22915(1.0f, 1.0f, 1.0f, a);
            bb.method_22918(м, (float)this.field_22789, 0.0f, 0.0f).method_22913(1.0f, 1.0f).method_22915(1.0f, 1.0f, 1.0f, a);
            class_286.method_43433((class_9801)bb.method_60800());
        }
    }

    public void method_25393() {
        super.method_25393();
        СуществаВОкне.тик();
        ОкноБориФигура ф = ждутКукле.poll();
        if (ф != null && кукла != null && кукла.method_37908() == this.field_22787.field_1687) {
            кукла.принять(ф);
        }
        if (this.закр >= 0L && this.миг() <= 0.0 && this.field_22787.field_1724 != null) {
            this.field_22787.field_1724.method_7346();
        }
    }

    private void даль(class_332 g, ОкноБориСостояние с, int x, int y) {
        if (this.field_22787.field_1724 == null) {
            return;
        }
        double dx = (double)с.x() + 0.5 - this.field_22787.field_1724.method_23317();
        double dy = (double)с.y() - this.field_22787.field_1724.method_23318();
        double dz = (double)с.z() + 0.5 - this.field_22787.field_1724.method_23321();
        String слова = ОкноБориScreen.далью(Math.sqrt(dx * dx + dy * dy + dz * dz));
        int влезет = 348 - x;
        int ширина = this.field_22793.method_1727(слова);
        if (ширина <= влезет) {
            g.method_51433(this.field_22793, слова, x, y, -1, true);
            return;
        }
        float мельче = (float)влезет / (float)ширина;
        g.method_51448().method_22903();
        class_4587 class_45872 = g.method_51448();
        float f = x;
        float f2 = y;
        Objects.requireNonNull(this.field_22793);
        class_45872.method_46416(f, f2 + (1.0f - мельче) * 9.0f / 2.0f, 0.0f);
        g.method_51448().method_22905(мельче, мельче, 1.0f);
        g.method_51433(this.field_22793, слова, 0, 0, -1, true);
        g.method_51448().method_22909();
    }

    private boolean вКрае() {
        return this.field_22787.field_1687 != null && ДругойМир.Мир.какой((class_1937)this.field_22787.field_1687) == ДругойМир.Мир.КРАЙ;
    }

    private boolean вДругомМире() {
        return this.field_22787.field_1687 != null && !ДругойМир.верхний((class_1937)this.field_22787.field_1687);
    }

    private void шум(class_332 g, int x1, int y1, int x2, int y2) {
        g.method_25294(x1, y1, x2, y2, -15198184);
        int шаг = Math.max(2, Math.round(this.k));
        Random жребий = new Random(class_156.method_658() / 50L);
        for (int y = y1; y < y2; y += шаг) {
            for (int x = x1; x < x2; x += шаг) {
                int v = 40 + жребий.nextInt(200);
                g.method_25294(x, y, Math.min(x + шаг, x2), Math.min(y + шаг, y2), 0xFF000000 | v << 16 | v << 8 | v);
            }
        }
    }

    static String далью(double блоков) {
        long n = Math.round(блоков);
        if (блоков < 1.0) {
            return "рядом с тобой";
        }
        boolean одном = n % 10L == 1L && n % 100L != 11L;
        return "в " + n + (одном ? " блоке" : " блоках") + " от тебя";
    }

    private void ящик(class_332 g, int x1, int y1, int x2, int y2) {
        g.method_25294(x1, y1, x2, y2, -10855846);
        g.method_25294(x1, y1, x2 - 1, y2 - 1, -16053493);
        g.method_25294(x1 + 1, y1 + 1, x2 - 1, y2 - 1, -1072557550);
    }

    private void ячейка(class_332 g, int x, int y, int я) {
        g.method_25294(x, y, x + я, y + я, -9539986);
        g.method_25294(x, y, x + я - 1, y + я - 1, -15066598);
        g.method_25294(x + 1, y + 1, x + я - 1, y + я - 1, -13750738);
    }

    private void вещь(class_332 g, class_1799 что, int x, int y, float мас) {
        if (что.method_7960()) {
            return;
        }
        class_4587 pose = g.method_51448();
        pose.method_22903();
        pose.method_46416((float)x, (float)y, 0.0f);
        pose.method_22905(мас, мас, 1.0f);
        g.method_51427(что, 0, 0);
        g.method_51431(this.field_22793, что, 0, 0);
        pose.method_22909();
    }

    private void броня(class_332 g) {
        for (int i = 0; i < 4; ++i) {
            int x = 17;
            int y = 30 + i * 38;
            class_1799 что = this.menu.method_7611(8 + i).method_7677();
            this.ячейка(g, x, y, 32);
            if (что.method_7960()) {
                RenderSystem.enableBlend();
                g.method_25298(x + 4, y + 4, 0, 24, 24, (class_1058)this.field_22787.method_1549(class_1723.field_21668).apply(СИЛУЭТ[i]));
                continue;
            }
            this.вещь(g, что, x + 4, y + 4, 1.5f);
        }
    }

    private static int инструментX(int i) {
        return i < 7 ? 17 + i * 22 : 175;
    }

    private void инструменты(class_332 g, ОкноБориСостояние с) {
        for (int i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
            class_1799 вРуке;
            int x = ОкноБориScreen.инструментX(i);
            int y = 184;
            class_1799 что = this.menu.method_7611(i).method_7677();
            this.ячейка(g, x, y, 22);
            if (!что.method_7960()) {
                this.вещь(g, что, x + 3, y + 3, 1.0f);
                continue;
            }
            class_1799 class_17992 = вРуке = с == null ? class_1799.field_8037 : ОкноБориScreen.вРукеДля(с, МешокБори.В_ОКНЕ[i]);
            if (!вРуке.method_7960()) {
                g.method_49601(x + 1, y + 1, 20, 20, -1522361);
                this.вещь(g, вРуке, x + 3, y + 3, 1.0f);
                continue;
            }
            RenderSystem.enableBlend();
            g.method_25298(x + 3, y + 3, 0, 16, 16, (class_1058)this.field_22787.method_1549(class_1723.field_21668).apply(МешокБори.контур(МешокБори.В_ОКНЕ[i])));
        }
    }

    private static class_1799 вРукеДля(ОкноБориСостояние с, int ячейка) {
        for (class_1799 что : new class_1799[]{с.вРуке(), с.вЛевой()}) {
            int своя = МешокБори.своя(что);
            if (своя != ячейка || своя == 35) continue;
            return что;
        }
        return class_1799.field_8037;
    }

    private void справа(class_332 g, ОкноБориСостояние с) {
        int x = 208;
        this.ящик(g, 203, 30, 353, 58);
        g.method_51433(this.field_22793, "Где он:", x, 35, -4934476, true);
        this.ящик(g, 203, 62, 353, 104);
        g.method_51433(this.field_22793, "Что делает:", x, 67, -4934476, true);
        this.ящик(g, 203, 108, 353, 170);
        this.ящик(g, 203, 174, 353, 206);
        g.method_51433(this.field_22793, "Ему нужно:", x, 179, -4934476, true);
        if (с == null) {
            return;
        }
        if (this.вКрае()) {
            g.method_51433(this.field_22793, "X: ?   Y: ?   Z: ?", x, 47, -1, true);
        } else {
            g.method_51433(this.field_22793, "X: " + с.x() + "   Y: " + с.y() + "   Z: " + с.z(), x, 47, -1, true);
        }
        if (!this.вДругомМире()) {
            this.даль(g, с, x + this.field_22793.method_1727("Где он: "), 35);
        }
        int ty = 80;
        int тx = x + 20;
        this.значокДела(g, с, x, ty);
        List строки = this.field_22793.method_1728((class_5348)class_2561.method_43470((String)с.дело()), 348 - тx);
        if (строки.size() == 1) {
            g.method_51430(this.field_22793, (class_5481)строки.get(0), тx, ty + 4, -1, true);
        } else {
            for (int i = 0; i < Math.min(2, строки.size()); ++i) {
                g.method_51430(this.field_22793, (class_5481)строки.get(i), тx, ty + i * 10, -1, true);
            }
        }
        this.полоса(g, СЕРДЦЕ, 112, ОкноБориScreen.доля(с.здоровье(), с.здоровьеИз()), -2086872, -38310, -7466992);
        this.полоса(g, ЕДА, 131, ОкноБориScreen.доля(с.сытость(), с.сытостьИз()), -1010146, -15254, -6663672);
        this.полоса(g, МОЛНИЯ, 150, ОкноБориScreen.доля(с.силы(), с.силыИз()), -13719312, -7415553, -15442278);
        if (с.блоки() >= 0.0f) {
            int ny = 188;
            this.вещь(g, new class_1799((class_1935)class_1802.field_8831), x, ny, 1.0f);
            g.method_51433(this.field_22793, "Блоки", x + 20, ny + 4, -1, true);
            int полных = с.блоки() <= 0.0f ? 0 : Math.max(1, Math.round(с.блоки() * 10.0f));
            int px = x + 22 + this.field_22793.method_1727("Блоки") + 6;
            int py = ny + 3;
            int часть = Math.max(4, Math.min(12, (348 - px) / 10));
            for (int i = 0; i < 10; ++i) {
                int x1 = px + i * часть;
                int x2 = x1 + часть - 1;
                g.method_25294(x1, py, x2, py + 10, -16119286);
                if (i < полных) {
                    g.method_25294(x1 + 1, py + 1, x2 - 1, py + 9, -7644629);
                    g.method_25294(x1 + 1, py + 1, x2 - 1, py + 3, -4617643);
                    g.method_25294(x1 + 1, py + 7, x2 - 1, py + 9, -10864616);
                    continue;
                }
                g.method_25294(x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
            }
        }
        if (с.вещи() != 0) {
            boolean мелко = с.блоки() >= 0.0f;
            float мас = мелко ? 0.75f : 1.0f;
            int шаг = мелко ? 13 : 18;
            int vx = мелко ? x + this.field_22793.method_1727("Ему нужно:") + 6 : x;
            int vy = мелко ? 176 : 188;
            for (ДеревянныеВещи.Вещь вещь : ДеревянныеВещи.Вещь.values()) {
                for (ДеревянныеВещи.Ступень ст : ДеревянныеВещи.Ступень.values()) {
                    ДеревянныеВещи.Заказ з = new ДеревянныеВещи.Заказ(вещь, ст);
                    if ((с.вещи() & з.бит()) == 0 || vx + шаг > 351) continue;
                    this.вещь(g, new class_1799((class_1935)з.предмет()), vx, vy, мас);
                    vx += шаг;
                }
            }
            for (Enum enum_ : ЖелезныеВещи.Доспех.values()) {
                if ((с.вещи() & ((ЖелезныеВещи.Доспех)enum_).бит()) == 0 || vx + шаг > 351) continue;
                this.вещь(g, new class_1799((class_1935)((ЖелезныеВещи.Доспех)enum_).предмет()), vx, vy, мас);
                vx += шаг;
            }
        }
    }

    private void значокДела(class_332 g, ОкноБориСостояние с, int x, int y) {
        if (с.значокОсобый() == 1 || с.значокОсобый() == 2) {
            RenderSystem.enableBlend();
            g.method_52706(с.значокОсобый() == 1 ? СЕРДЦЕ : МОЛНИЯ, x - 1, y - 1, 18, 18);
        } else {
            this.вещь(g, с.значок(), x, y, 1.0f);
        }
    }

    private static float доля(float сколько, float из) {
        return из <= 0.0f ? 0.0f : Math.max(0.0f, Math.min(1.0f, сколько / из));
    }

    private void полоса(class_332 g, class_2960 значок, int y, float доля, int цвет, int свет, int тень) {
        int x = 208;
        RenderSystem.enableBlend();
        g.method_52706(значок, x, y, 18, 18);
        int полных = доля <= 0.0f ? 0 : Math.max(1, Math.round(доля * 10.0f));
        int px = x + 24;
        int py = y + 4;
        for (int i = 0; i < 10; ++i) {
            int x1 = px + i * 12;
            int x2 = x1 + 12 - 1;
            g.method_25294(x1, py, x2, py + 10, -16119286);
            if (i < полных) {
                g.method_25294(x1 + 1, py + 1, x2 - 1, py + 9, цвет);
                g.method_25294(x1 + 1, py + 1, x2 - 1, py + 3, свет);
                g.method_25294(x1 + 1, py + 7, x2 - 1, py + 9, тень);
                continue;
            }
            g.method_25294(x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
        }
    }

    private void боря(class_332 g, ОкноБориСостояние с, int mouseX, int mouseY) {
        КуклаБори кого;
        class_1297 найден;
        КуклаБори копия = кукла;
        int чей = с != null ? с.боря() : (копия != null ? куклаЧья : -1);
        class_1297 class_12972 = найден = чей < 0 || this.field_22787.field_1687 == null ? null : this.field_22787.field_1687.method_8469(чей);
        if (найден instanceof class_1309) {
            class_1309 живой = (class_1309)найден;
            v1 = живой;
        } else {
            v1 = кого = копия;
        }
        if (this.вКрае()) {
            this.шум(g, Math.round(this.x0 + 54.0f * this.k), Math.round(this.y0 + 31.0f * this.k), Math.round(this.x0 + 196.0f * this.k), Math.round(this.y0 + 175.0f * this.k));
            return;
        }
        if (кого == null) {
            return;
        }
        if (КамераБори.можно()) {
            double gs = this.field_22787.method_22683().method_4495();
            КамераБори.рисовать(g, (class_1309)кого, (int)Math.round((double)(this.x0 + 54.0f * this.k) * gs), (int)Math.round((double)(this.y0 + 31.0f * this.k) * gs), (int)Math.round((double)(this.x0 + 196.0f * this.k) * gs), (int)Math.round((double)(this.y0 + 175.0f * this.k) * gs), this.field_22787.method_60646().method_60637(false));
            return;
        }
        int x1 = Math.round(this.x0 + 55.0f * this.k);
        int y1 = Math.round(this.y0 + 32.0f * this.k);
        int x2 = Math.round(this.x0 + 195.0f * this.k);
        int y2 = Math.round(this.y0 + 174.0f * this.k);
        int мас = Math.round((float)(y2 - y1) * 0.42f);
        class_490.method_2486((class_332)g, (int)x1, (int)y1, (int)x2, (int)y2, (int)мас, (float)0.0625f, (float)mouseX, (float)mouseY, (class_1309)кого);
    }

    private void подсказка(class_332 g, int mouseX, int mouseY) {
        int x;
        int i;
        float mx = ((float)mouseX - this.x0) / this.k;
        float my = ((float)mouseY - this.y0) / this.k;
        class_1799 над = class_1799.field_8037;
        for (i = 0; i < 4; ++i) {
            x = 17;
            int y = 30 + i * 38;
            if (!(mx >= (float)x) || !(mx < (float)(x + 32)) || !(my >= (float)y) || !(my < (float)(y + 32))) continue;
            над = this.menu.method_7611(8 + i).method_7677();
        }
        for (i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
            x = ОкноБориScreen.инструментX(i);
            if (!(mx >= (float)x) || !(mx < (float)(x + 22)) || !(my >= 184.0f) || !(my < 206.0f)) continue;
            над = this.menu.method_7611(i).method_7677();
            ОкноБориСостояние с = состояние;
            if (!над.method_7960() || с == null) continue;
            над = ОкноБориScreen.вРукеДля(с, МешокБори.В_ОКНЕ[i]);
        }
        if (!над.method_7960()) {
            g.method_51446(this.field_22793, над, mouseX, mouseY);
        }
    }

    private boolean вКамере(double mouseX, double mouseY) {
        double mx = (mouseX - (double)this.x0) / (double)this.k;
        double my = (mouseY - (double)this.y0) / (double)this.k;
        return mx >= 54.0 && mx < 196.0 && my >= 31.0 && my < 175.0;
    }

    public boolean method_25402(double mouseX, double mouseY, int кнопка) {
        if (this.закр >= 0L) {
            return true;
        }
        if (кнопка == 0 && КамераБори.можно() && this.вКамере(mouseX, mouseY)) {
            this.тянем = true;
            КамераБори.взять();
            return true;
        }
        return super.method_25402(mouseX, mouseY, кнопка);
    }

    public boolean method_25403(double mouseX, double mouseY, int кнопка, double dx, double dy) {
        if (this.тянем) {
            КамераБори.тянуть(dx / (double)(144.0f * this.k), dy / (double)(146.0f * this.k));
            return true;
        }
        return super.method_25403(mouseX, mouseY, кнопка, dx, dy);
    }

    public boolean method_25406(double mouseX, double mouseY, int кнопка) {
        if (кнопка == 0 && this.тянем) {
            this.тянем = false;
            КамераБори.отпустить();
            return true;
        }
        return super.method_25406(mouseX, mouseY, кнопка);
    }

    public boolean method_25404(int keyCode, int scanCode, int modifiers) {
        if (this.закр >= 0L) {
            return true;
        }
        if (ОкноБориКлиент.клавиша != null && ОкноБориКлиент.клавиша.method_1417(keyCode, scanCode)) {
            if (!ОкноБориКлиент.зажатаБыла) {
                this.method_25419();
            }
            return true;
        }
        if (this.field_22787.field_1690.field_1822.method_1417(keyCode, scanCode)) {
            this.method_25419();
            return true;
        }
        return super.method_25404(keyCode, scanCode, modifiers);
    }

    public void method_25419() {
        if (this.закр >= 0L) {
            return;
        }
        if (this.откр == Long.MIN_VALUE) {
            this.field_22787.field_1724.method_7346();
            return;
        }
        this.закр = class_156.method_658();
        this.закрОт = Math.min((double)(this.закр - this.откр), КОНЕЦ);
        this.тянем = false;
        КамераБори.отпустить();
        ОкноБориScreen.звук(class_3417.field_48799, 0.25, 1.0);
    }

    public void method_25432() {
        if (this.field_22787.field_1724 != null) {
            this.menu.method_7595((class_1657)this.field_22787.field_1724);
        }
        кукла = null;
        МирКопия.ОН.очистить();
        СуществаВОкне.очистить();
        КамераБори.закрыть();
        if (this.резкий != null) {
            this.резкий.method_1238();
            this.резкий = null;
        }
    }

    static {
        ждутКукле = new ArrayDeque();
        РАМКА = McFriend.id("textures/gui/okno/borya_window_frame.png");
        ТАБЛИЧКА = McFriend.id("textures/gui/okno/borya_window_plaque.png");
        КОНЕЦ = Math.max(335.0, 315.0);
        СЕРДЦЕ = class_2960.method_60656((String)"hud/heart/full");
        ЕДА = class_2960.method_60656((String)"hud/food_full");
        МОЛНИЯ = McFriend.id("okno/energy");
        СИЛУЭТ = new class_2960[]{class_1723.field_21669, class_1723.field_21670, class_1723.field_21671, class_1723.field_21672};
    }
}

