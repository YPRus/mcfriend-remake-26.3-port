/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.okno;

import net.donila.friend.client.gui.GuiText;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import net.donila.friend.McFriend;
import net.minecraft.core.Holder;
import net.donila.friend.client.okno.ОкноБориКлиент;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.world.entity.Entity;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import org.joml.Matrix3x2fStack;

@Environment(value=EnvType.CLIENT)
public final class ОкноБориScreen
extends Screen
implements MenuAccess<ОкноБори> {
    static volatile ОкноБориСостояние состояние;
    private static КуклаБори кукла;
    private static int куклаЧья;
    private static final ArrayDeque<ОкноБориФигура> ждутКукле;
    static final int КУКЛЕ_ЗАПАС = 3;
    private static final int ШИР = 370;
    private static final int ВЫС = 244;
    private static final int КАРТ_Ш = 374;
    private static final int КАРТ_В = 253;
    private static final Identifier РАМКА;
    private static final Identifier ТАБЛИЧКА;
    private static final Identifier КНОПКА;
    private static final Identifier КНОПКА_НАД;
    private static final Identifier КНОПКА_НЕЛЬЗЯ;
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

    private static final Identifier СЕРДЦЕ;
    private static final Identifier ЕДА;
    private static final Identifier МОЛНИЯ;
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
    private static final Identifier[] СИЛУЭТ;
    private final ОкноБори menu;
    private float k = 1.0f;
    private float x0;
    private float y0;
    private boolean тянем;

    static void фигура(ОкноБориФигура ф) {
        Minecraft игра = Minecraft.getInstance();
        if (игра.level == null || !(игра.gui.screen() instanceof ОкноБориScreen)) {
            return;
        }
        if (кукла == null || кукла.level() != игра.level || куклаЧья != ф.боря()) {
            кукла = new КуклаБори((Level)игра.level);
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

    public ОкноБориScreen(ОкноБори menu, Inventory твой, Component title) {
        super(title);
        this.menu = menu;
    }

    @Override
    public ОкноБори getMenu() {
        return this.menu;
    }

    public boolean isPauseScreen() {
        return false;
    }

    private void раскладка() {
        Window окно = this.minecraft.getWindow();
        int p = (int)Math.max(1.0, Math.floor(Math.min(0.6 * (double)окно.getWidth() / 370.0, 0.75 * (double)окно.getHeight() / 244.0)));
        double gs = окно.getGuiScale();
        this.k = (float)((double)p / gs);
        this.x0 = (float)(Math.floor((double)(окно.getWidth() - 370 * p) / 2.0) / gs);
        this.y0 = (float)(Math.floor((double)(окно.getHeight() - 244 * p) / 2.0 + (double)(3 * p)) / gs);
    }

    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        double t = this.миг();
        if (this.закр >= 0L && t <= 0.0) {
            return;
        }
        this.раскладка();
        ОкноБориСостояние с = состояние;
        boolean раскрыта = t >= 160.0;
        Matrix3x2fStack pose = context.pose();
        pose.pushMatrix();
        pose.translate(this.x0, this.y0);
        pose.scale(this.k, this.k);
        if (раскрыта) {
            context.blit(RenderPipelines.GUI_TEXTURED, РАМКА, -2, -7, 0.0f, 0.0f, 374, 253, 374, 253);
            this.ящик(context, 53, 30, 197, 176);
            this.броня(context);
            this.инструменты(context, с);
            this.справа(context, с);
        } else {
            this.рамка(context, t);
        }
        pose.popMatrix();
        if (раскрыта) {
            // Кнопка камеры живёт в тех же координатах содержимого, что и остальное окно:
            // без этой позы она рисовалась в координатах экрана, а попадание мыши считалось
            // в координатах содержимого — отсюда смещение кнопки относительно клика.
            pose.pushMatrix();
            pose.translate(this.x0, this.y0);
            pose.scale(this.k, this.k);
            this.боря(context, с, mouseX, mouseY);
            pose.popMatrix();
            double а = 1.0 - ОкноБориScreen.плавно(ОкноБориScreen.зажать((t - 165.0) / 150.0, 0.0, 1.0));
            if (а > 0.002) {
                pose.pushMatrix();
                pose.translate(this.x0, this.y0);
                pose.scale(this.k, this.k);
                context.fill(10, 10, 360, 233, (int)Math.round(а * 255.0) << 24 | 0x131313);
                pose.popMatrix();
            }
        }
        this.табличка(context, t);
        if (t >= КОНЕЦ && this.закр < 0L) {
            this.подсказка(context, mouseX, mouseY);
        }
    }

    private double миг() {
        long сейчас = Util.getMillis();
        if (this.откр == Long.MIN_VALUE) {
            this.откр = сейчас;
            ОкноБориScreen.звук(SoundEvents.VAULT_OPEN_SHUTTER, 0.25, 1.0);
        }
        double t = Math.min((double)(сейчас - this.откр), КОНЕЦ);
        if (this.закр >= 0L) {
            return Math.max(0.0, this.закрОт - (double)(сейчас - this.закр));
        }
        if (!this.звукТаблички && t >= 125.0) {
            this.звукТаблички = true;
            ОкноБориScreen.звук(SoundEvents.ITEM_PICKUP, 0.15, 0.8);
        }
        return t;
    }

    private static void звук(SoundEvent з, double громкость, double высота) {
        Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI(з, (float)высота, (float)громкость));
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

    private void рамка(GuiGraphicsExtractor g, double t) {
        int[] пол = ОкноБориScreen.размер(t);
        int x = 185 - пол[0];
        int y = 122 - пол[1];
        int w = 2 * пол[0];
        int h = 2 * пол[1];
        if (w > 24 && h > 25) {
            g.fill(x + 12, y + 12, x + w - 12, y + h - 13, -15527149);
        }
        this.вдоль(g, x, y, w, 5, 12);
        this.вдоль(g, x, y + h - 13, w, 240, 13);
        this.поперёк(g, x, y, h, 0, 12);
        this.поперёк(g, x + w - 12, y, h, 362, 12);
        g.blit(RenderPipelines.GUI_TEXTURED, РАМКА, x, y, 0.0f, 5.0f, 26, 26, 374, 253);
        g.blit(RenderPipelines.GUI_TEXTURED, РАМКА, x + w - 26, y, 348.0f, 5.0f, 26, 26, 374, 253);
        g.blit(RenderPipelines.GUI_TEXTURED, РАМКА, x, y + h - 26, 0.0f, 227.0f, 26, 26, 374, 253);
        g.blit(RenderPipelines.GUI_TEXTURED, РАМКА, x + w - 26, y + h - 26, 348.0f, 227.0f, 26, 26, 374, 253);
    }

    private void вдоль(GuiGraphicsExtractor g, int x, int y, int w, int v, int tt) {
        int n;
        for (int d = x; d < x + w; d += n) {
            int s;
            for (s = d + 2; s < 26; s += 16) {
            }
            while (s >= 348) {
                s -= 16;
            }
            n = Math.min(x + w - d, 348 - s);
            g.blit(RenderPipelines.GUI_TEXTURED, РАМКА, d, y, (float)s, (float)v, n, tt, 374, 253);
        }
    }

    private void поперёк(GuiGraphicsExtractor g, int x, int y, int h, int u, int tt) {
        int n;
        for (int d = y; d < y + h; d += n) {
            int s;
            for (s = d + 7; s < 31; s += 16) {
            }
            while (s >= 227) {
                s -= 16;
            }
            n = Math.min(y + h - d, 227 - s);
            g.blit(RenderPipelines.GUI_TEXTURED, РАМКА, x, d, (float)u, (float)s, tt, n, 374, 253);
        }
    }

    private void табличка(GuiGraphicsExtractor g, double t) {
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
        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        pose.translate(this.x0, this.y0);
        pose.scale(this.k, this.k);
        if (м == 1.0) {
            g.blit(RenderPipelines.GUI_TEXTURED, ТАБЛИЧКА, 143, тy, 0.0f, 0.0f, 84, 26, 84, 26);
        } else {
            pose.translate(185.0f, (float)тy + 13.0f);
            pose.scale((float)м, (float)м);
            g.blit(RenderPipelines.GUI_TEXTURED, ТАБЛИЧКА, -42, -13, 0.0f, 0.0f, 84, 26, 84, 26);
        }
        pose.popMatrix();
    }

    /*
     * 26.3 не даёт экрану прочитать кадровый буфер, поэтому «замороженная» копия
     * фона при открытии окна заменена затемнением поверх ванильного размытого фона.
     * Это уже задокументированное ограничение порта.
     */
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        // Vanilla calls this once per frame before extractRenderState; doing it from
        // extractRenderState as well would submit a second blur, which 26.3 forbids.
        super.extractBackground(g, mouseX, mouseY, delta);
        double t = this.миг();
        double аф = ОкноБориScreen.плавно(ОкноБориScreen.зажать(t / 150.0, 0.0, 1.0));
        float a = (float)(1.0 - аф);
        if (a > 0.002f) {
            g.fill(0, 0, this.width, this.height, (int)Math.round(a * 255.0f) << 24);
        }
    }

    public void tick() {
        super.tick();
        ОкноБориФигура ф = ждутКукле.poll();
        if (ф != null && кукла != null && кукла.level() == this.minecraft.level) {
            кукла.принять(ф);
        }
        if (this.закр >= 0L && this.миг() <= 0.0 && this.minecraft.player != null) {
            this.minecraft.player.clientSideCloseContainer();
        }
    }

    private void даль(GuiGraphicsExtractor g, ОкноБориСостояние с, int x, int y) {
        if (this.minecraft.player == null) {
            return;
        }
        double dx = (double)с.x() + 0.5 - this.minecraft.player.getX();
        double dy = (double)с.y() - this.minecraft.player.getY();
        double dz = (double)с.z() + 0.5 - this.minecraft.player.getZ();
        String слова = ОкноБориScreen.далью(Math.sqrt(dx * dx + dy * dy + dz * dz));
        int влезет = 348 - x;
        int ширина = this.font.width(слова);
        if (ширина <= влезет) {
            GuiText.text(g, this.font, слова, x, y, -1, true);
            return;
        }
        float мельче = (float)влезет / (float)ширина;
        Matrix3x2fStack поза = g.pose();
        поза.pushMatrix();
        поза.translate((float)x, (float)y + (1.0f - мельче) * 9.0f / 2.0f);
        поза.scale(мельче, мельче);
        GuiText.text(g, this.font, слова, 0, 0, -1, true);
        поза.popMatrix();
    }

    private boolean вКрае() {
        return this.minecraft.level != null && ДругойМир.Мир.какой((Level)this.minecraft.level) == ДругойМир.Мир.КРАЙ;
    }

    private boolean вДругомМире() {
        return this.minecraft.level != null && !ДругойМир.верхний((Level)this.minecraft.level);
    }

    private void шум(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2) {
        g.fill(x1, y1, x2, y2, -15198184);
        int шаг = Math.max(2, Math.round(this.k));
        Random жребий = new Random(Util.getMillis() / 50L);
        for (int y = y1; y < y2; y += шаг) {
            for (int x = x1; x < x2; x += шаг) {
                int v = 40 + жребий.nextInt(200);
                g.fill(x, y, Math.min(x + шаг, x2), Math.min(y + шаг, y2), 0xFF000000 | v << 16 | v << 8 | v);
            }
        }
    }

    static String далью(double блоков) {
        long n = Math.round(блоков);
        if (блоков < 1.0) {
            return net.donila.friend.talk.Язык.т("рядом с тобой");
        }
        if (net.donila.friend.talk.Язык.английский()) {
            return "in " + n + (n == 1L ? " block" : " blocks") + " from you";
        }
        boolean одном = n % 10L == 1L && n % 100L != 11L;
        return "в " + n + (одном ? " блоке" : " блоках") + " от тебя";
    }

    private void ящик(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2) {
        g.fill(x1, y1, x2, y2, -10855846);
        g.fill(x1, y1, x2 - 1, y2 - 1, -16053493);
        g.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, -1072557550);
    }

    private void ячейка(GuiGraphicsExtractor g, int x, int y, int я) {
        g.fill(x, y, x + я, y + я, -9539986);
        g.fill(x, y, x + я - 1, y + я - 1, -15066598);
        g.fill(x + 1, y + 1, x + я - 1, y + я - 1, -13750738);
    }

    private void вещь(GuiGraphicsExtractor g, ItemStack что, int x, int y, float мас) {
        if (что.isEmpty()) {
            return;
        }
        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        pose.translate((float)x, (float)y);
        pose.scale(мас, мас);
        g.item(что, 0, 0);
        g.itemDecorations(this.font, что, 0, 0);
        pose.popMatrix();
    }

    private void броня(GuiGraphicsExtractor g) {
        for (int i = 0; i < 4; ++i) {
            int x = 17;
            int y = 30 + i * 38;
            ItemStack что = this.menu.getSlot(8 + i).getItem();
            this.ячейка(g, x, y, 32);
            if (что.isEmpty()) {
                // Слоты пустой брони — спрайты GUI-атласа (как в ванильном инвентаре).
                g.blitSprite(RenderPipelines.GUI_TEXTURED, СИЛУЭТ[i], x + 4, y + 4, 24, 24);
                continue;
            }
            this.вещь(g, что, x + 4, y + 4, 1.5f);
        }
    }

    private static int инструментX(int i) {
        return i < 7 ? 17 + i * 22 : 175;
    }

    private void инструменты(GuiGraphicsExtractor g, ОкноБориСостояние с) {
        for (int i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
            ItemStack вРуке;
            int x = ОкноБориScreen.инструментX(i);
            int y = 184;
            ItemStack что = this.menu.getSlot(i).getItem();
            this.ячейка(g, x, y, 22);
            if (!что.isEmpty()) {
                this.вещь(g, что, x + 3, y + 3, 1.0f);
                continue;
            }
            ItemStack itemStack = вРуке = с == null ? ItemStack.EMPTY : ОкноБориScreen.вРукеДля(с, МешокБори.В_ОКНЕ[i]);
            if (!вРуке.isEmpty()) {
                g.outline(x + 1, y + 1, 20, 20, -1522361);
                this.вещь(g, вРуке, x + 3, y + 3, 1.0f);
                continue;
            }
            this.контур(g, i, x + 3, y + 3);
        }
    }

    /**
     * 26.3 перенёс контуры пустых слотов из атласа блоков ({@code item/empty_slot_*})
     * в GUI-атлас как спрайты {@code container/slot/*}; в атласе блоков 26.3 лежат
     * только текстуры блоков, поэтому прежний SpriteId давал missing-texture.
     * Свои три контура (лук, стрелы, блоки) остались обычными PNG мода и
     * рисуются напрямую через TextureManager.
     */
    private static boolean свойКонтур(int ячейка) {
        Identifier свой = МешокБори.контур(МешокБори.В_ОКНЕ[ячейка]);
        return свой != null && свой.getNamespace().equals(McFriend.MOD_ID);
    }

    private static Identifier контурСлота(int ячейка) {
        Identifier свой = МешокБори.контур(МешокБори.В_ОКНЕ[ячейка]);
        if (свой == null) {
            return Identifier.withDefaultNamespace("container/slot/sword");
        }
        if (свой.getNamespace().equals(McFriend.MOD_ID)) {
            return свой;
        }
        // item/empty_slot_pickaxe -> container/slot/pickaxe (ванильные имена 26.3).
        String путь = свой.getPath();
        String имя = путь.startsWith("item/empty_slot_") ? путь.substring("item/empty_slot_".length())
                : путь.startsWith("item/empty_armor_slot_") ? путь.substring("item/empty_armor_slot_".length())
                : путь;
        return Identifier.withDefaultNamespace("container/slot/" + имя);
    }

    /** Рисует контур слота: ванильные — спрайтом GUI-атласа, свои — обычной текстурой. */
    private void контур(GuiGraphicsExtractor g, int ячейка, int x, int y) {
        Identifier свой = МешокБори.контур(МешокБори.В_ОКНЕ[ячейка]);
        if (ОкноБориScreen.свойКонтур(ячейка)) {
            Identifier текстура = McFriend.id("textures/" + свой.getPath() + ".png");
            g.blit(RenderPipelines.GUI_TEXTURED, текстура, x, y, 0.0f, 0.0f, 16, 16, 16, 16);
            return;
        }
        g.blitSprite(RenderPipelines.GUI_TEXTURED, ОкноБориScreen.контурСлота(ячейка), x, y, 16, 16);
    }

    private static ItemStack вРукеДля(ОкноБориСостояние с, int ячейка) {
        for (ItemStack что : new ItemStack[]{с.вРуке(), с.вЛевой()}) {
            int своя = МешокБори.своя(что);
            if (своя != ячейка || своя == 35) continue;
            return что;
        }
        return ItemStack.EMPTY;
    }

    private void справа(GuiGraphicsExtractor g, ОкноБориСостояние с) {
        int x = 208;
        this.ящик(g, 203, 30, 353, 58);
        String где = net.donila.friend.talk.Язык.т("Где он:");
        String что = net.donila.friend.talk.Язык.т("Что делает:");
        String нужно = net.donila.friend.talk.Язык.т("Ему нужно:");
        GuiText.text(g, this.font, где, x, 35, -4934476, true);
        this.ящик(g, 203, 62, 353, 104);
        GuiText.text(g, this.font, что, x, 67, -4934476, true);
        this.ящик(g, 203, 108, 353, 170);
        this.ящик(g, 203, 174, 353, 206);
        GuiText.text(g, this.font, нужно, x, 179, -4934476, true);
        if (с == null) {
            return;
        }
        if (this.вКрае()) {
            GuiText.text(g, this.font, "X: ?   Y: ?   Z: ?", x, 47, -1, true);
        } else {
            GuiText.text(g, this.font, "X: " + с.x() + "   Y: " + с.y() + "   Z: " + с.z(), x, 47, -1, true);
        }
        if (!this.вДругомМире()) {
            this.даль(g, с, x + this.font.width(где + " "), 35);
        }
        int ty = 80;
        int тx = x + 20;
        this.значокДела(g, с, x, ty);
        List строки = this.font.split((FormattedText)Component.literal((String)net.donila.friend.talk.Язык.т(с.дело())), 348 - тx);
        if (строки.size() == 1) {
            GuiText.text(g, this.font, (FormattedCharSequence)строки.get(0), тx, ty + 4, -1, true);
        } else {
            for (int i = 0; i < Math.min(2, строки.size()); ++i) {
                GuiText.text(g, this.font, (FormattedCharSequence)строки.get(i), тx, ty + i * 10, -1, true);
            }
        }
        // Здоровье — по одному квадратику на 2 HP: с «Долгожителем» (+4 сердца)
        // шкала становится длиннее, а не остаётся теми же 10 квадратиками.
        int сердца = Math.max(10, Math.round(с.здоровьеИз() / 2.0f));
        this.полоса(g, СЕРДЦЕ, 112, ОкноБориScreen.доля(с.здоровье(), с.здоровьеИз()), -2086872, -38310, -7466992, сердца);
        this.полоса(g, ЕДА, 131, ОкноБориScreen.доля(с.сытость(), с.сытостьИз()), -1010146, -15254, -6663672, 10);
        this.полоса(g, МОЛНИЯ, 150, ОкноБориScreen.доля(с.силы(), с.силыИз()), -13719312, -7415553, -15442278, 10);
        if (с.блоки() >= 0.0f) {
            int ny = 188;
            this.вещь(g, new ItemStack((ItemLike)Items.DIRT), x, ny, 1.0f);
            GuiText.text(g, this.font, net.donila.friend.talk.Язык.т("Блоки"), x + 20, ny + 4, -1, true);
            int полных = с.блоки() <= 0.0f ? 0 : Math.max(1, Math.round(с.блоки() * 10.0f));
            int px = x + 22 + this.font.width(net.donila.friend.talk.Язык.т("Блоки")) + 6;
            int py = ny + 3;
            int часть = Math.max(4, Math.min(12, (348 - px) / 10));
            for (int i = 0; i < 10; ++i) {
                int x1 = px + i * часть;
                int x2 = x1 + часть - 1;
                g.fill(x1, py, x2, py + 10, -16119286);
                if (i < полных) {
                    g.fill(x1 + 1, py + 1, x2 - 1, py + 9, -7644629);
                    g.fill(x1 + 1, py + 1, x2 - 1, py + 3, -4617643);
                    g.fill(x1 + 1, py + 7, x2 - 1, py + 9, -10864616);
                    continue;
                }
                g.fill(x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
            }
        }
        if (с.вещи() != 0) {
            boolean мелко = с.блоки() >= 0.0f;
            float мас = мелко ? 0.75f : 1.0f;
            int шаг = мелко ? 13 : 18;
            int vx = мелко ? x + this.font.width(нужно) + 6 : x;
            int vy = мелко ? 176 : 188;
            for (ДеревянныеВещи.Вещь вещь : ДеревянныеВещи.Вещь.values()) {
                for (ДеревянныеВещи.Ступень ст : ДеревянныеВещи.Ступень.values()) {
                    ДеревянныеВещи.Заказ з = new ДеревянныеВещи.Заказ(вещь, ст);
                    if ((с.вещи() & з.бит()) == 0 || vx + шаг > 351) continue;
                    this.вещь(g, new ItemStack((ItemLike)з.предмет()), vx, vy, мас);
                    vx += шаг;
                }
            }
            for (Enum enum_ : ЖелезныеВещи.Доспех.values()) {
                if ((с.вещи() & ((ЖелезныеВещи.Доспех)enum_).бит()) == 0 || vx + шаг > 351) continue;
                this.вещь(g, new ItemStack((ItemLike)((ЖелезныеВещи.Доспех)enum_).предмет()), vx, vy, мас);
                vx += шаг;
            }
        }
    }

    private void значокДела(GuiGraphicsExtractor g, ОкноБориСостояние с, int x, int y) {
        if (с.значокОсобый() == 1 || с.значокОсобый() == 2) {
            g.blitSprite(RenderPipelines.GUI_TEXTURED, с.значокОсобый() == 1 ? СЕРДЦЕ : МОЛНИЯ, x - 1, y - 1, 18, 18);
        } else {
            this.вещь(g, с.значок(), x, y, 1.0f);
        }
    }

    private static float доля(float сколько, float из) {
        return из <= 0.0f ? 0.0f : Math.max(0.0f, Math.min(1.0f, сколько / из));
    }

    private void полоса(GuiGraphicsExtractor g, Identifier значок, int y, float доля, int цвет, int свет, int тень, int сегментов) {
        int x = 208;
        g.blitSprite(RenderPipelines.GUI_TEXTURED, значок, x, y, 18, 18);
        int n = Math.max(1, сегментов);
        int полных = доля <= 0.0f ? 0 : Math.max(1, Math.round(доля * (float)n));
        int px = x + 24;
        int py = y + 4;
        int часть = Math.max(4, Math.min(12, (348 - px) / n));
        for (int i = 0; i < n; ++i) {
            int x1 = px + i * часть;
            int x2 = x1 + часть - 1;
            g.fill(x1, py, x2, py + 10, -16119286);
            if (i < полных) {
                g.fill(x1 + 1, py + 1, x2 - 1, py + 9, цвет);
                g.fill(x1 + 1, py + 1, x2 - 1, py + 3, свет);
                g.fill(x1 + 1, py + 7, x2 - 1, py + 9, тень);
                continue;
            }
            g.fill(x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
        }
    }

    private void боря(GuiGraphicsExtractor g, ОкноБориСостояние с, int mouseX, int mouseY) {
        КуклаБори копия = кукла;
        int чей = с != null ? с.боря() : (копия != null ? куклаЧья : -1);
        Entity найден = чей < 0 || this.minecraft.level == null ? null : this.minecraft.level.getEntity(чей);
        КуклаБори кого = найден instanceof КуклаБори ? (КуклаБори)найден : копия;
        if (this.вКрае()) {
            this.шум(g, Math.round(this.x0 + 54.0f * this.k), Math.round(this.y0 + 31.0f * this.k), Math.round(this.x0 + 196.0f * this.k), Math.round(this.y0 + 175.0f * this.k));
            return;
        }
        if (кого == null) {
            return;
        }
        // Вместо сломанного офскрин-превью — кнопка входа в режим камеры. Рисует мир
        // штатная ванильная камера, поэтому шейдеры, туман и оптимизации работают как обычно.
        this.кнопкаКамеры(g, mouseX, mouseY, чей);
    }

    /** Прямоугольник кнопки «глазами Бори» в координатах содержимого окна. */
    private static final int КАМЕРА_X = 60;
    private static final int КАМЕРА_Y = 74;
    private static final int КАМЕРА_W = 130;
    private static final int КАМЕРА_H = 20;

    private boolean надКамерой(double mouseX, double mouseY) {
        double mx = ((double)mouseX - (double)this.x0) / (double)this.k;
        double my = ((double)mouseY - (double)this.y0) / (double)this.k;
        return mx >= (double)КАМЕРА_X && mx < (double)(КАМЕРА_X + КАМЕРА_W)
                && my >= (double)КАМЕРА_Y && my < (double)(КАМЕРА_Y + КАМЕРА_H);
    }

    private BoryaEntity цельКамеры(int id) {
        if (id >= 0 && this.minecraft.level != null && this.minecraft.level.getEntity(id) instanceof BoryaEntity боря
                && боря.isAlive() && this.minecraft.level.hasChunkAt(боря.blockPosition())) {
            return боря;
        }
        return null;
    }

    private void кнопкаКамеры(GuiGraphicsExtractor g, int mouseX, int mouseY, int чей) {
        boolean можно = this.цельКамеры(чей) != null;
        boolean над = можно && this.надКамерой(mouseX, mouseY);
        g.blitSprite(RenderPipelines.GUI_TEXTURED,
                !можно ? КНОПКА_НЕЛЬЗЯ : (над ? КНОПКА_НАД : КНОПКА),
                КАМЕРА_X, КАМЕРА_Y, КАМЕРА_W, КАМЕРА_H);
        String подпись = net.donila.friend.talk.Язык.т("Глазами Бори");
        GuiText.centered(g, this.font, подпись, КАМЕРА_X + КАМЕРА_W / 2, КАМЕРА_Y + 6,
                можно ? 0xFFFFFF : 0xA0A0A0);
        String подсказка = можно ? net.donila.friend.talk.Язык.т("V — вид, H — выйти")
                : Component.translatable("mcfriend.camera.out_of_range_short").getString();
        GuiText.centered(g, this.font, подсказка,
                КАМЕРА_X + КАМЕРА_W / 2, КАМЕРА_Y + 24, 0x9A9A9A);
    }

    private void подсказка(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int x;
        int i;
        float mx = ((float)mouseX - this.x0) / this.k;
        float my = ((float)mouseY - this.y0) / this.k;
        ItemStack над = ItemStack.EMPTY;
        for (i = 0; i < 4; ++i) {
            x = 17;
            int y = 30 + i * 38;
            if (!(mx >= (float)x) || !(mx < (float)(x + 32)) || !(my >= (float)y) || !(my < (float)(y + 32))) continue;
            над = this.menu.getSlot(8 + i).getItem();
        }
        for (i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
            x = ОкноБориScreen.инструментX(i);
            if (!(mx >= (float)x) || !(mx < (float)(x + 22)) || !(my >= 184.0f) || !(my < 206.0f)) continue;
            над = this.menu.getSlot(i).getItem();
            ОкноБориСостояние с = состояние;
            if (!над.isEmpty() || с == null) continue;
            над = ОкноБориScreen.вРукеДля(с, МешокБори.В_ОКНЕ[i]);
        }
        if (!над.isEmpty()) {
            g.setTooltipForNextFrame(this.font, над, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (this.закр >= 0L) {
            return true;
        }
        if (button == net.donila.friend.client.gui.MouseButtons.ЛЕВАЯ && this.надКамерой(mouseX, mouseY)) {
            int чей = состояние != null ? состояние.боря() : this.куклаЧья;
            BoryaEntity боря = this.цельКамеры(чей);
            if (боря != null) {
                this.minecraft.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((Holder)SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
                // Экран закрываем до входа в режим: иначе камера останется под интерфейсом.
                this.minecraft.gui.setScreen(null);
                net.donila.friend.client.camera.БоряКамера.войти(this.minecraft, боря);
            } else if (this.minecraft.player != null) {
                this.minecraft.player.sendSystemMessage(Component.translatable("mcfriend.camera.out_of_range"));
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        int scanCode = event.keycode();
        int modifiers = event.modifiers();
        if (this.закр >= 0L) {
            return true;
        }
        if (ОкноБориКлиент.клавиша != null && ОкноБориКлиент.клавиша.matches(event)) {
            if (!ОкноБориКлиент.зажатаБыла) {
                this.onClose();
            }
            return true;
        }
        if (this.minecraft.options.keyInventory.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        if (this.закр >= 0L) {
            return;
        }
        if (this.откр == Long.MIN_VALUE) {
            this.minecraft.player.clientSideCloseContainer();
            return;
        }
        this.закр = Util.getMillis();
        this.закрОт = Math.min((double)(this.закр - this.откр), КОНЕЦ);
        ОкноБориScreen.звук(SoundEvents.VAULT_CLOSE_SHUTTER, 0.25, 1.0);
    }

    public void removed() {
        if (this.minecraft.player != null) {
            this.menu.removed((Player)this.minecraft.player);
        }
        кукла = null;
        состояние = null;
        забытьКуклу();
    }

    static {
        ждутКукле = new ArrayDeque();
        РАМКА = McFriend.id("textures/gui/okno/borya_window_frame.png");
        ТАБЛИЧКА = McFriend.id("textures/gui/okno/borya_window_plaque.png");
        КОНЕЦ = Math.max(335.0, 315.0);
        СЕРДЦЕ = Identifier.withDefaultNamespace((String)"hud/heart/full");
        ЕДА = Identifier.withDefaultNamespace((String)"hud/food_full");
        МОЛНИЯ = McFriend.id("okno/energy");
        СИЛУЭТ = new Identifier[]{InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS};
        КНОПКА = Identifier.withDefaultNamespace((String)"widget/button");
        КНОПКА_НАД = Identifier.withDefaultNamespace((String)"widget/button_highlighted");
        КНОПКА_НЕЛЬЗЯ = Identifier.withDefaultNamespace((String)"widget/button_disabled");
    }
}
