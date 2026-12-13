/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.client.gui.GuiText;
import org.joml.Matrix3x2fc;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix3x2f;
import net.donila.friend.client.gui.GuiPose;
import net.donila.friend.client.gui.GuiRender;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.client.skills.Branches;
import net.donila.friend.client.skills.FightScreen;
import net.donila.friend.client.skills.SkillSounds;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillTiers;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import com.mojang.math.Axis;

@Environment(value=EnvType.CLIENT)
public class BranchScreen
extends Screen {
    private static final int ШИР = 370;
    private static final int ВЫС = 244;
    private static final int РАМКА = 9;
    private static final int ШАПКА = 40;
    private static final int КОЛ = 70;
    private static final int ШАГ = 46;
    private static final int КАРТ_Ш = 374;
    private static final int КАРТ_В = 253;
    private static final Identifier КРИТ = Identifier.withDefaultNamespace((String)"textures/particle/critical_hit.png");
    private static final Identifier ВЗМАХ = Identifier.withDefaultNamespace((String)"textures/particle/sweep_3.png");
    private static final Identifier ОПЫТ_ФОН = Identifier.withDefaultNamespace((String)"hud/experience_bar_background");
    private static final Identifier ОПЫТ = Identifier.withDefaultNamespace((String)"hud/experience_bar_progress");
    private final Screen родитель;
    private final Branches.Ветка ветка;
    private static final int ВЫЕЗД = 160;
    private static final int ВОЗВРАТ = 120;
    private static final int ПОДСКАЗКА_МС = 160;
    private static final float РОСТ_ЗНАЧКА = 0.12f;
    private final Map<String, Ход> ход = new HashMap<String, Ход>();
    private Branches.Узел под;
    private long подсказкаС;

    public BranchScreen(Screen родитель, Branches.Ветка ветка) {
        super((Component)Component.literal((String)ветка.название()));
        this.родитель = родитель;
        this.ветка = ветка;
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.родитель);
    }

    public boolean isPauseScreen() {
        return false;
    }

    private Branches.Вид вид(Branches.Узел n) {
        if (n.вид() == Branches.Вид.ПУСТО) {
            return Branches.Вид.ПУСТО;
        }
        return OpenSkills.открыт(this.ветка.id(), n.id()) ? Branches.Вид.ЕСТЬ : Branches.Вид.МОЖНО;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button == net.donila.friend.client.gui.MouseButtons.ЛЕВАЯ && this.под != null && this.вид(this.под) == Branches.Вид.МОЖНО && this.можно(this.под)) {
            SkillPurchasesClient.buy(this.minecraft, this.ветка.id(), this.под.id(), () -> {
                this.minecraft.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((Holder)SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
                SkillSounds.звук(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.22, 1.1);
                SkillSounds.звук(SoundEvents.AMETHYST_BLOCK_CHIME, 0.5, 1.0);
            });
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static int цх(Branches.Узел n) {
        return 10 + n.ст() * 70 - 35;
    }

    private static int цу(Branches.Узел n) {
        return 72 + n.ряд() * 46;
    }

    private float масштаб() {
        Window окно = this.minecraft.getWindow();
        return (float)((double)FightScreen.пикселейНаТочку(окно, 370, 244) / окно.getGuiScale());
    }

    private Ход ход(Branches.Узел n) {
        return this.ход.computeIfAbsent(n.id(), id -> new Ход());
    }

    private static double сПерелётом(double t) {
        double c1 = 1.70158;
        double c3 = c1 + 1.0;
        return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
    }

    private static double плавно(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static int рост(double v) {
        return v > 0.66 ? 2 : (v > 0.2 ? 1 : 0);
    }

    private void навести(Branches.Узел над, long now) {
        for (Branches.Узел n : this.ветка.узлы()) {
            Ход х = this.ход(n);
            int цель = n == над ? 1 : 0;
            if (х.цель == цель) continue;
            х.цель = цель;
            х.от = х.v;
            х.t0 = now;
            х.идёт = true;
        }
    }

    private void шаг(long now) {
        for (Ход х : this.ход.values()) {
            if (!х.идёт) continue;
            double t = Math.min(1.0, (double)(now - х.t0) / (double)(х.цель == 1 ? 160 : 120));
            х.v = х.цель == 1 ? х.от + (1.0 - х.от) * BranchScreen.сПерелётом(t) : х.от * (1.0 - BranchScreen.плавно(t));
            х.идёт = t < 1.0;
        }
    }

    private Branches.Узел найти(double x, double y) {
        if (this.под != null && Math.hypot(x + 0.5 - (double)BranchScreen.цх(this.под), y + 0.5 - (double)BranchScreen.цу(this.под)) <= 19.0) {
            return this.под;
        }
        for (Branches.Узел n : this.ветка.узлы()) {
            if (!(Math.hypot(x + 0.5 - (double)BranchScreen.цх(n), y + 0.5 - (double)BranchScreen.цу(n)) <= 16.0)) continue;
            return n;
        }
        return null;
    }

    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        long now = Util.getMillis();
        float k = this.масштаб();
        Window окно = this.minecraft.getWindow();
        double gs = окно.getGuiScale();
        double p = (double)k * gs;
        float x0 = (float)(Math.floor(((double)окно.getWidth() - 370.0 * p) / 2.0) / gs);
        float y0 = (float)(Math.floor(((double)окно.getHeight() - 244.0 * p) / 2.0 + 3.0 * p) / gs);
        Branches.Узел над = this.найти(((float)mouseX - x0) / k, ((float)mouseY - y0) / k);
        if (над != this.под) {
            this.под = над;
            this.навести(над, now);
            if (над != null) {
                SkillSounds.звук((SoundEvent)SoundEvents.NOTE_BLOCK_HAT.value(), 0.15, 1.6 * ((double)SkillSounds.разброс() * 0.05 + 1.0));
                this.подсказкаС = now;
            }
        }
        this.шаг(now);
        Matrix3x2fStack pose = context.pose();
        pose.pushMatrix();
        GuiPose.translate(pose, x0, y0);
        GuiPose.scale(pose, k, k);
        context.blit(RenderPipelines.GUI_TEXTURED, this.ветка.окно(), -2, -7, 0.0f, 0.0f, 374, 253, 374, 253);
        this.шапка(context);
        this.связи(context);
        for (Branches.Узел n : this.ветка.узлы()) {
            this.кружок(context, n, BranchScreen.рост(this.ход((Branches.Узел)n).v));
        }
        ArrayList<Branches.Узел> поПорядку = new ArrayList<Branches.Узел>(this.ветка.узлы());
        поПорядку.sort((a, b) -> Double.compare(this.ход((Branches.Узел)a).v, this.ход((Branches.Узел)b).v));
        for (Branches.Узел n : поПорядку) {
            this.значок(context, n, this.ход((Branches.Узел)n).v);
        }
        this.опыт(context);
        if (this.под != null) {
            this.подсказка(context, this.под, now, ((float)this.width - x0) / k);
        }
        pose.popMatrix();
    }

    /**
     * В текстуре окна наверху запечена табличка «Боря», и она оставалась
     * одинаковой во всех ветках. Закрашиваем её и пишем название ветки.
     * Ширина с запасом: «Животноводство» длиннее старой таблички.
     */
    private void шапка(GuiGraphicsExtractor g) {
        int x1 = 137;
        int x2 = 233;
        int y1 = -5;
        int y2 = 17;
        g.fill(x1, y1, x2, y2, 0xFF1B1409);
        g.outline(x1, y1, x2 - x1, y2 - y1, 0xFFC9A24A);
        g.outline(x1 + 1, y1 + 1, x2 - x1 - 2, y2 - y1 - 2, 0xFF5A4520);
        String имя = this.ветка.название();
        GuiText.centered(g, this.font, имя, (x1 + x2) / 2, (y1 + y2) / 2 - 4, 0xFFFFD966);
    }

    private void связи(GuiGraphicsExtractor g) {
        for (int r = 0; r < 4; ++r) {
            if (this.ветка.безСвязей().contains(r)) continue;
            Branches.Узел пред = null;
            for (int ст = 1; ст <= 5; ++ст) {
                Branches.Узел n = this.узел(r, ст);
                if (n == null) continue;
                if (пред != null) {
                    int x1 = BranchScreen.цх(пред);
                    int x2 = BranchScreen.цх(n);
                    int y = BranchScreen.цу(n);
                    boolean вкл = this.вид(пред) == Branches.Вид.ЕСТЬ && this.вид(n) == Branches.Вид.ЕСТЬ;
                    g.fill(x1 - 1, y - 1, x2 + 2, y + 2, -956301312);
                    g.fill(x1, y, x2 + 1, y + 1, вкл ? -1 : -8224120);
                }
                пред = n;
            }
        }
    }

    private Branches.Узел узел(int ряд, int ст) {
        for (Branches.Узел n : this.ветка.узлы()) {
            if (n.ряд() != ряд || n.ст() != ст) continue;
            return n;
        }
        return null;
    }

    private void кружок(GuiGraphicsExtractor g, Branches.Узел n, int рост) {
        int cx = BranchScreen.цх(n);
        int cy = BranchScreen.цу(n);
        g.blitSprite(RenderPipelines.GUI_TEXTURED, McFriend.id("skills/branch_shadow"), cx - 26, cy - 24, 52, 52);
        Branches.Вид в = this.вид(n);
        if (в == Branches.Вид.ЕСТЬ) {
            g.blitSprite(RenderPipelines.GUI_TEXTURED, McFriend.id("skills/branch_gold_" + рост), cx - 24, cy - 24, 48, 48);
        }
        g.blitSprite(RenderPipelines.GUI_TEXTURED, McFriend.id(в == Branches.Вид.ПУСТО ? "skills/branch_empty_" + рост : "skills/borya_3_" + рост), cx - 24, cy - 24, 48, 48);
    }

    private void значок(GuiGraphicsExtractor g, Branches.Узел n, double f) {
        boolean веер;
        if (n.вид() == Branches.Вид.ПУСТО) {
            GuiText.text(g, this.font, "?", BranchScreen.цх(n) - 2, BranchScreen.цу(n) - 4, 0x9A9A9A, true);
            return;
        }
        float cx = (float)BranchScreen.цх(n) + n.sx();
        float cy = (float)BranchScreen.цу(n) + n.sy() - (float)Math.max(0.0, f);
        float к = 1.0f + 0.12f * (float)f;
        if (n.иконка() != null) {
            // Спрайты сердец/лиц — не предметы, рисуем их самой текстурой.
            // f здесь — анимация наведения (0 у обычного узла), поэтому
            // альфу от неё брать нельзя: иконки «Дружбы» были невидимы.
            int sz = (int)(32.0f * к);
            g.blitSprite(RenderPipelines.GUI_TEXTURED, (Identifier)n.иконка(), (int)(cx - (float)sz / 2.0f), (int)(cy - (float)sz / 2.0f), sz, sz);
            return;
        }
        float кт = 1.0f + 0.04f * (float)f;
        float сдв = 2.0f + (float)Math.max(0.0, f);
        float ал = (float)Math.min(1.0, Math.max(0.0, f * 4.0));
        float тень = 0.6f - 0.1f * (float)Math.max(0.0, f);
        boolean bl = веер = !n.веер().isEmpty() && f > 0.001;
        if (веер) {
            for (Branches.Веер в : n.веер()) {
                this.предмет(g, в.что(), cx + сдв, cy + сдв, кт, в.угол() * (float)f, n.рукX(), n.рукY(), 0.0f, 0.0f, 0.0f, 0.0f, ал * тень);
            }
        }
        this.предмет(g, n.значок(), cx + сдв, cy + сдв, кт, 0.0f, n.рукX(), n.рукY(), 1.0f, 0.0f, 0.0f, 0.0f, тень);
        if (веер) {
            for (Branches.Веер в : n.веер()) {
                this.предмет(g, в.что(), cx, cy, к, в.угол() * (float)f, n.рукX(), n.рукY(), 2.0f, 1.0f, 1.0f, 1.0f, ал);
            }
        }
        if (n.знак() == Branches.Знак.ВЗМАХ) {
            this.поверх(g, ВЗМАХ, cx, cy, к, 0, 0, 16, 32, 3.0f, 0.75f);
        }
        this.предмет(g, n.значок(), cx, cy, к, 0.0f, n.рукX(), n.рукY(), 4.0f, 1.0f, 1.0f, 1.0f, 1.0f);
        if (n.знак() == Branches.Знак.КРИТ) {
            this.поверх(g, КРИТ, cx, cy, к, 8, 0, 8, 8, 400.0f, 1.0f);
        }
    }

    private void предмет(GuiGraphicsExtractor g, ItemStack s, float x, float y, float мас, float угол, float px, float py, float z, float r, float gg, float b, float a) {
        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        GuiPose.translate(pose, x + px * мас, y + py * мас);
        if (угол != 0.0f) {
            GuiPose.rotate(pose, (float)Math.toRadians(угол));
        }
        GuiPose.translate(pose, -16.0f * мас - px * мас, -16.0f * мас - py * мас);
        GuiPose.scale(pose, 2.0f * мас, 2.0f * мас);
        g.item(s, 0, 0);
        pose.popMatrix();
    }

    private void поверх(GuiGraphicsExtractor g, Identifier tex, float x, float y, float мас, int u, int v, int размер, int текстура, float z, float a) {
        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        GuiPose.translate(pose, x - 16.0f * мас, y - 16.0f * мас);
        GuiPose.scale(pose, 2.0f * мас, 2.0f * мас);
        g.blit(RenderPipelines.GUI_TEXTURED, tex, u, v, 0.0f, 0.0f, размер, размер, текстура, текстура);
        pose.popMatrix();
    }

    private void опыт(GuiGraphicsExtractor g) {
        int очки;
        int ox = 185;
        int oy = 40;
        g.blitSprite(RenderPipelines.GUI_TEXTURED, ОПЫТ_ФОН, ox - 91, oy, 182, 5);
        boolean своя = BranchPoints.своя(this.ветка.id());
        // Показываем заработанные очки ветки (неистраченные + покупки), а не
        // «ступень»: она упиралась в 3, хотя узлов пять, и три очка всё ещё
        // выглядели как первый уровень. Шкала — из пяти делений.
        int заработано = своя ? Math.min(5, BranchPoints.заработано(this.ветка.id())) : BoryaProgress.заработано();
        float доля = своя ? (float)заработано / 5.0f : BoryaProgress.доля();
        int пw = (int)Math.floor(182.0f * доля);
        if (пw > 0) {
            g.blitSprite(RenderPipelines.GUI_TEXTURED, ОПЫТ, ox - 91, oy, пw, 5);
        }
        очки = своя ? BranchPoints.очки(this.ветка.id()) : BoryaProgress.очки();
        if (очки > 0) {
            String тк = net.donila.friend.talk.Язык.т("Очки: ") + очки;
            GuiText.text(g, this.font, тк, 353 - this.font.width(тк), oy - 2, 8453920, true);
        }
        String ур = String.valueOf(заработано);
        int ux = ox - this.font.width(ур) / 2 + 1;
        int uy = oy - 9;
        GuiText.text(g, this.font, ур, ux + 1, uy, 0, false);
        GuiText.text(g, this.font, ур, ux - 1, uy, 0, false);
        GuiText.text(g, this.font, ур, ux, uy + 1, 0, false);
        GuiText.text(g, this.font, ур, ux, uy - 1, 0, false);
        GuiText.text(g, this.font, ур, ux, uy, 8453920, false);
    }

    private String предыдущий(Branches.Узел n) {
        Branches.Узел пред = this.узел(n.ряд(), n.ст() - 1);
        // Не понижаем регистр: в «Дружбе» римские цифры должны оставаться
        // заглавными — «Сначала: Сердце II», как и название ступени.
        return пред == null ? "" : пред.имя();
    }

    /**
     * Ветки сада/стада/дружбы покупаются по порядку. Исключение — старые
     * сохранения, где из-за прежней ошибки уже куплен узел дальше: тогда
     * недостающий узел разрешаем докупить, чтобы не запереть прогресс.
     */
    private String предок(Branches.Узел n) {
        if (this.ужеДальше(n)) {
            return null;
        }
        Branches.Узел пред = this.узел(n.ряд(), n.ст() - 1);
        return пред == null ? null : пред.id();
    }

    private boolean ужеДальше(Branches.Узел n) {
        for (Branches.Узел m : this.ветка.узлы()) {
            if (m.ряд() == n.ряд() && m.ст() > n.ст()
                && OpenSkills.открыт(this.ветка.id(), m.id())) {
                return true;
            }
        }
        return false;
    }

    private boolean можно(Branches.Узел n) {
        if (BranchPoints.своя(this.ветка.id())) {
            return BranchPoints.доступен(this.ветка.id(), n.id(), this.предок(n));
        }
        return BoryaProgress.доступен(this.ветка.id(), n.id());
    }

    private List<FightScreen.Строка> строки(Branches.Узел n) {
        FightScreen.Строка как;
        if (n.вид() == Branches.Вид.ПУСТО) {
            return List.of(new FightScreen.Строка(net.donila.friend.talk.Язык.т(this.ветка.ряды().get(n.ряд())) + net.donila.friend.talk.Язык.т(" — ступень ") + n.ст(), 0xFFFFFF), new FightScreen.Строка("Что здесь будет — решим.", 0xAAAAAA));
        }
        if (this.вид(n) == Branches.Вид.ЕСТЬ) {
            как = new FightScreen.Строка("Взято", 0x55FF55);
        } else if (!this.можно(n)) {
            как = new FightScreen.Строка(net.donila.friend.talk.Язык.т("Сначала: ") + this.предыдущий(n), 0x8A8A8A);
        } else {
            int очки = BranchPoints.своя(this.ветка.id()) ? BranchPoints.очки(this.ветка.id()) : BoryaProgress.очки();
            if (очки <= 0) {
                String чем = net.donila.friend.talk.Язык.т(switch (this.ветка.id()) {
                    case "build" -> "закончи постройку";
                    case "friend" -> "побудь рядом с Борей";
                    case "garden" -> "поработай на грядках";
                    case "herd" -> "покорми зверей";
                    default -> "заработай его делом ветки";
                });
                как = new FightScreen.Строка(net.donila.friend.talk.Язык.т("Нужно очко — ") + чем, 0xFFAA00);
            } else {
                как = new FightScreen.Строка("Можно взять — нужно очко", 0xFFAA00);
                как.хвост = net.donila.friend.talk.Язык.т("твое");
                как.хвост2 = net.donila.friend.talk.Язык.т(". Нагибайся");
            }
        }
        ArrayList<FightScreen.Строка> стр = new ArrayList<FightScreen.Строка>();
        стр.add(new FightScreen.Строка(n.имя(), 0xFFFFFF));
        // Длинные описания (особенно «Строительство») не влезали в 370 px
        // и уезжали за край экрана — переносим по словам.
        for (net.minecraft.util.FormattedCharSequence кусок : this.font.split(Component.literal(n.что()), 220)) {
            стр.add(new FightScreen.Строка(BranchScreen.строка(кусок), 0xAAAAAA));
        }
        // В ветке Бори навыки идут по рядам, но сами ряды друг от друга
        // независимы: «Защита» не требует «Инструментов». Игроки этого
        // не понимали и думали, что всё надо качать строго по порядку.
        if ("borya".equals(this.ветка.id())) {
            for (net.minecraft.util.FormattedCharSequence кусок : this.font.split(Component.literal(net.donila.friend.talk.Язык.т("Ряды независимы — любой можно начинать первым.")), 220)) {
                стр.add(new FightScreen.Строка(BranchScreen.строка(кусок), 0x7A7A7A));
            }
        }
        стр.add(как);
        return стр;
    }

    private void подсказка(GuiGraphicsExtractor g, Branches.Узел n, long now, float справа) {
        List<FightScreen.Строка> строки = this.строки(n);
        double τ = (double)(now - this.подсказкаС) - 6000.0;
        for (FightScreen.Строка строка : строки) {
            if (строка.хвост == null) continue;
            строка.шире = FightScreen.зажать(τ / 300.0, 0.0, 1.0);
            строка.хвостА = BranchScreen.плавно(FightScreen.зажать((τ - 300.0) / 2500.0, 0.0, 1.0));
            double τ2 = τ - 7800.0;
            строка.шире2 = FightScreen.зажать(τ2 / 300.0, 0.0, 1.0);
            строка.хвост2А = BranchScreen.плавно(FightScreen.зажать((τ2 - 300.0) / 2500.0, 0.0, 1.0));
        }
        int w = 0;
        for (FightScreen.Строка s : строки) {
            w = Math.max(w, this.ширина(s));
        }
        int n2 = строки.size() == 1 ? 8 : строки.size() * 10;
        int cx = BranchScreen.цх(n);
        int cy = BranchScreen.цу(n);
        int ay = cy - 12;
        boolean вправо = (float)(cx + 12 + w + 8) <= справа;
        int ox = вправо ? cx + 12 : cx - 12;
        int x = вправо ? ox + 4 : ox - w - 4;
        // Не даём подсказке уйти за край окна.
        int правыйКрай = (int)справа - w - 2;
        if (правыйКрай < 2) {
            правыйКрай = 2;
        }
        x = Math.max(2, Math.min(x, правыйКрай));
        int y = Math.max(2, ay - n2 - 4);
        double p = Math.min(1.0, (double)(now - this.подсказкаС) / 160.0);
        double м = Math.max(0.0, BranchScreen.сПерелётом(p));
        if (м < 0.01) {
            return;
        }
        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        GuiPose.translate(pose, (float)ox, (float)ay);
        GuiPose.scale(pose, (float)м, (float)м);
        GuiPose.translate(pose, (float)(-ox), (float)(-ay));
        // 26.3 turns the identifier into "tooltip/<path>_background", so the vanilla sprite is
        // selected by passing null. The old call passed "tooltip/background" and produced
        // "minecraft:tooltip/tooltip/background_background", which does not exist: the tooltip
        // background rendered as the magenta missing-texture placeholder.
        TooltipRenderUtil.extractTooltipBackground((GuiGraphicsExtractor)g, (int)x, (int)y, (int)w, (int)n2, null);
        int yy = y;
        for (int i = 0; i < строки.size(); ++i) {
            FightScreen.Строка s = строки.get(i);
            int c = 0xFF000000 | s.c;
            GuiText.text(g, this.font, s.t, x, yy, c, true);
            if (s.хвост != null) {
                this.текст(g, s.хвост, x + this.font.width(s.t) + 4, yy, FightScreen.сАльфой(c, s.хвостА));
            }
            if (s.хвост2 != null && s.хвост2А > 0.0) {
                int x2 = x + this.font.width(s.t) + 4 + this.font.width(s.хвост);
                this.текст(g, s.хвост2, x2, yy, FightScreen.сАльфой(c, s.хвост2А));
                FightScreen.картинка(g, FightScreen.ТРОЛЛЬ, x2 + this.font.width(s.хвост2) + 4, (double)(yy + 4) - 6.0, FightScreen.КАРТИНКА_Ш, 12.0, 0, 0, 68, 64, 68, 64);
            }
            yy += 10 + (i == 0 ? 2 : 0);
        }
        pose.popMatrix();
    }

    private static String строка(net.minecraft.util.FormattedCharSequence t) {
        StringBuilder s = new StringBuilder();
        t.accept((i, style, cp) -> {
            s.appendCodePoint(cp);
            return true;
        });
        return s.toString();
    }

    private int ширина(FightScreen.Строка s) {
        int w = this.font.width(s.t);
        if (s.хвост != null && s.шире > 0.0) {
            w += (int)Math.round((double)(4 + this.font.width(s.хвост)) * s.шире);
        }
        if (s.хвост2 != null && s.шире2 > 0.0) {
            w += (int)Math.round((double)(this.font.width(s.хвост2) + 4 + FightScreen.КАРТИНКА_Ш) * s.шире2);
        }
        return w;
    }

    private void текст(GuiGraphicsExtractor g, String s, int x, int y, int argb) {
        if (argb >>> 24 >= 4) {
            GuiText.text(g, this.font, s, x, y, argb, true);
        }
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Ход {
        int цель;
        double от;
        double v;
        long t0 = -1L;
        boolean идёт;

        private Ход() {
        }
    }
}

