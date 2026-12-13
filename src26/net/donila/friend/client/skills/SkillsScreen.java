/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.client.gui.GuiText;
import net.donila.friend.client.gui.GuiPose;
import net.donila.friend.client.gui.GuiRender;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.mind.Settings;
import net.donila.friend.client.skills.BoryaFace;
import net.donila.friend.client.skills.BranchScreen;
import net.donila.friend.client.skills.Branches;
import net.donila.friend.client.skills.FightScreen;
import net.donila.friend.client.skills.MineScreen;
import net.donila.friend.client.skills.SkillArt;
import net.donila.friend.client.skills.SkillBranches;
import net.donila.friend.client.skills.SkillClip;
import net.donila.friend.client.skills.SkillGaze;
import net.donila.friend.client.skills.SkillHover;
import net.donila.friend.client.skills.SkillOpening;
import net.donila.friend.client.skills.SkillSounds;
import net.donila.friend.client.skills.SkillUpgrades;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.face.Eyes;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillTiers;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import com.mojang.math.Axis;
import net.minecraft.world.level.Level;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

@Environment(value=EnvType.CLIENT)
public class SkillsScreen
extends Screen {
    private static final int R1 = 15;
    private static final int S = 48;
    private static final int C = 24;
    private static final int РОСТ = 33;
    private static final int СГЛАЖ = 3;
    private static final Identifier КНОПКА;
    private static final Identifier КНОПКА_НАД;
    private static final Identifier КНОПКА_НЕЛЬЗЯ;
    private static final float РОСТ_ЗНАЧКА = 0.3f;
    private static final float ВИГЛ_СДВИГ = 1.2f;
    private static final double ВИГЛ_ПОВОРОТ;
    private static final int ПОЛЕ = 8;
    private static final float[] ЗОЛОТОЙ_БЛЕСК;
    public static KeyMapping клавиша;
    private static boolean ждётОтпускания;
    private boolean клавишаОтпущена;
    public static volatile boolean шахтуСразу;
    private SkillArt арт;
    private SkillClip клип;
    private SkillUpgrades повышения;
    private SkillOpening появление;
    private final SkillGaze взгляд = new SkillGaze();
    private final Eyes.Кукла кукла = new Eyes.Кукла();
    private long открыт = Long.MIN_VALUE;
    private final Map<String, double[]> сдвиг = new HashMap<String, double[]>();
    private final Map<String, SkillHover> наведение = new LinkedHashMap<String, SkillHover>();
    private final Map<String, Boolean> над = new HashMap<String, Boolean>();
    private int W = 400;
    private int H = 260;
    private int s = 1;
    private double f = 1.0;
    private static final List<List<Точка>> КОЛЬЦА;
    private static final long МУТНЕЕТ_МС = 300L;
    private final Map<String, long[]> тряска = new HashMap<String, long[]>();
    private final Map<String, Boolean> надЗапертой = new HashMap<String, Boolean>();
    private final Map<String, SkillArt.Картинка> мордочки = new HashMap<String, SkillArt.Картинка>();
    private SkillArt.Текстура живаяТ;
    private SkillArt.Текстура живаяК;
    private String живаяКлюч;
    private double значокДx;
    private double значокДy;
    private final Map<String, SkillArt.Текстура> трещины = new HashMap<String, SkillArt.Текстура>();
    private final Map<String, SkillArt.Текстура> трещиныКруга = new HashMap<String, SkillArt.Текстура>();
    private final Map<String, String> трещиныКлюч = new HashMap<String, String>();
    private int[] текстураБлеска;
    private final Map<String, boolean[]> маски = new HashMap<String, boolean[]>();
    private final Map<String, SkillArt.Текстура> блески = new HashMap<String, SkillArt.Текстура>();
    private final int[] пикселиБлеска = new int[1024];
    private int размерБлеска = 128;
    private static final Identifier ЗАМОК;
    private static final long ЛОМКА_МС = 900L;
    private final Map<String, SkillArt.Картинка> тусклые = new HashMap<String, SkillArt.Картинка>();
    private static final List<double[]> ОСКОЛКИ_ЗАМКА;
    private static final List<double[]> ИСКРЫ_ЗАМКА;
    private static final String[] ЗАМОК_КЛЕТКИ;
    private BoryaEntity боря;
    private boolean позади;

    public SkillsScreen() {
        super((Component)Component.translatable((String)"screen.mcfriend.skills"));
        this.клавишаОтпущена = клавиша == null || !SkillsScreen.клавишаНажата(this.minecraft);
    }

    private static boolean клавишаНажата(Minecraft игра) {
        if (клавиша == null) {
            return false;
        }
        InputConstants.Key к = InputConstants.getKey(клавиша.saveString());
        return к.getType() == InputConstants.Type.KEYBOARD && к.getValue() >= 0 && InputConstants.isKeyDown(к.getValue());
    }

    public void шахтуЕслиМожно() {
        if (!шахтуСразу || this.minecraft == null || this.minecraft.gui.screen() != this || this.появление == null || !this.появление.встали(Util.getMillis()) || this.заперто()) {
            return;
        }
        шахтуСразу = false;
        this.позади = true;
        this.minecraft.gui.setScreen((Screen)new MineScreen(this));
    }

    public static boolean можноОткрыть(Minecraft игра) {
        if (ждётОтпускания && !SkillsScreen.клавишаНажата(игра)) {
            ждётОтпускания = false;
        }
        return !ждётОтпускания;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        int scanCode = event.keycode();
        int modifiers = event.modifiers();
        if (клавиша != null && клавиша.matches(event)) {
            if (this.клавишаОтпущена && !this.заперто()) {
                ждётОтпускания = true;
                this.onClose();
            }
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        int keyCode = event.key();
        int scanCode = event.keycode();
        int modifiers = event.modifiers();
        if (клавиша != null && клавиша.matches(event)) {
            this.клавишаОтпущена = true;
        }
        return super.keyReleased(event);
    }

    public boolean isPauseScreen() {
        return this.повышения != null && this.повышения.занят();
    }

    public boolean shouldCloseOnEsc() {
        return !this.заперто();
    }

    private boolean заперто() {
        return this.повышения != null && this.повышения.занят();
    }

    protected void init() {
        // 26.3 убрал Screen#onDisplayed, поэтому флаг «мы позади ветки» больше никто
        // не сбрасывал: после возврата из BranchScreen экран считал себя перекрытым,
        // мышь уезжала в -10000 и главный экран навыков полностью переставал
        // реагировать. init() вызывается при каждом setScreen — это верная точка.
        this.позади = false;
        if (this.арт == null) {
            this.арт = new SkillArt();
            this.клип = SkillClip.загрузить(this.minecraft.getResourceManager());
            for (SkillBranches.Ветка в : SkillBranches.ВСЕ) {
                this.наведение.put(в.id(), new SkillHover(в));
            }
            this.повышения = new SkillUpgrades(this.наведение.values());
            this.появление = new SkillOpening(SkillBranches.ВСЕ);
            this.заготовить();
        }
    }

    private void заготовить() {
        for (SkillBranches.Ветка в : SkillBranches.ВСЕ) {
            for (int ступень = SkillTiers.показано(в.id()); ступень <= SkillTiers.ступень(в.id()); ++ступень) {
                SkillBranches.Ступень с = в.ступени().get(ступень - 1);
                String ключ = в.id() + ступень;
                SkillArt.Картинка к = this.картинкаЗначка(с, ступень);
                this.значокПоТочкам(ключ, к);
                this.значокКрупно(ключ, к);
                for (SkillBranches.Доля д : с.лут()) {
                    if (д.что().equals("шерсть")) continue;
                    this.предмет(д.что());
                }
                if (!в.id().equals("borya") || ступень < 2) continue;
                this.ошейник(ступень);
            }
        }
        if (SkillTiers.ступень("borya") > SkillTiers.показано("borya")) {
            this.значокКрупно("borya1", this.мордочка(1, false));
        }
        for (int i = 0; i < 10; ++i) {
            this.стадия(i);
        }
        this.белая();
        this.вспышка();
        this.предмет("poisonous_potato");
        for (String шерсть : new String[]{"white_wool", "light_gray_wool", "gray_wool", "black_wool", "brown_wool", "pink_wool"}) {
            this.кубик(шерсть);
        }
        if (this.клип != null) {
            for (int i = 0; i < this.клип.кадров; ++i) {
                if (!this.клип.эффект[i]) continue;
                this.слеш(i);
            }
        }
        this.частицаИгры("heart");
        this.частицаИгры("critical_hit");
    }

    private SkillArt.Текстура предмет(String имя) {
        return this.арт.текстура("пр_" + имя, this.арт.картинка(Identifier.withDefaultNamespace((String)("textures/item/" + имя + ".png"))), 1, 0, false);
    }

    private SkillArt.Текстура кубик(String имя) {
        return this.арт.текстура("куб_" + имя, this.арт.картинка(McFriend.id("textures/gui/skills/cube_" + имя + ".png")), 1, 0, true);
    }

    private SkillArt.Текстура слеш(int i) {
        return this.арт.текстура("slash_" + i, this.арт.картинка(McFriend.id("textures/gui/skills/slash_" + i + ".png")), 1, 0, true);
    }

    private SkillArt.Картинка стадия(int i) {
        return this.арт.картинка(Identifier.withDefaultNamespace((String)("textures/block/destroy_stage_" + i + ".png")));
    }

    private SkillArt.Текстура белая() {
        return this.арт.текстура("белая", new SkillArt.Картинка(1, 1, new int[]{-1}), 1, 0, false);
    }

    private SkillArt.Текстура вспышка() {
        return this.арт.текстура("вспышка", SkillArt.круг(64), 1, 2, true);
    }

    private SkillArt.Текстура ошейник(int ступень) {
        return this.арт.текстура("ошейник" + ступень, this.мордочка(ступень, true), 2, 8, true);
    }

    private SkillArt.Текстура частицаИгры(String имя) {
        return this.арт.текстура("ч_" + имя, this.арт.картинка(Identifier.withDefaultNamespace((String)("textures/particle/" + имя + ".png"))), 1, 0, false);
    }

    private void масштаб() {
        Window окно = this.minecraft.getWindow();
        int PW = окно.getWidth();
        int PH = окно.getHeight();
        int s = 1;
        while (PW / (s + 1) >= 420 && PH / (s + 1) >= 300) {
            ++s;
        }
        this.s = s;
        this.W = PW / s;
        this.H = PH / s;
        this.f = (double)s / окно.getGuiScale();
    }

    private double[] мышь() {
        if (this.позади) {
            return new double[]{-10000.0, -10000.0};
        }
        Window окно = this.minecraft.getWindow();
        // Content lives in framebuffer/s space (the pose is scaled by s/guiScale), so the cursor has
        // to be converted from screen pixels to framebuffer pixels before dividing by s.
        double px = this.minecraft.mouseHandler.xpos() * (double)окно.getWidth() / (double)Math.max(1, окно.getScreenWidth());
        double py = this.minecraft.mouseHandler.ypos() * (double)окно.getHeight() / (double)Math.max(1, окно.getScreenHeight());
        return new double[]{Math.floor(px / (double)this.s), Math.floor(py / (double)this.s)};
    }

    private float поТочкам(double v) {
        return (float)(Math.floor(v * (double)this.s + 0.5) / (double)this.s);
    }

    private Раскладка раскладка() {
        double ry;
        double yT = 46.0;
        double yB = this.H - 63;
        double cx = Math.floor((double)this.W / 2.0);
        double cy = (yT + yB) / 2.0;
        double rx = ry = Math.min((yB - yT) / 2.0, (Math.floor((double)this.W / 2.0) - 58.0) / Math.sin(1.0471975511965976));
        double сверху = cy - ry + 15.0 + 16.0;
        double снизу = cy + ry - 15.0 - 8.0;
        double K = Math.max(1.5, Math.min((снизу - сверху) / 33.0, (rx * Math.sin(1.0471975511965976) - 15.0 - 12.0) / 7.0));
        int footY = (int)Math.round((сверху + снизу) / 2.0 + 16.0 * K);
        ArrayList<Место> места = new ArrayList<Место>();
        for (SkillBranches.Ветка в : SkillBranches.ВСЕ) {
            double a = Math.toRadians(в.угол());
            места.add(new Место(в, (int)Math.round(cx + rx * Math.sin(a)), (int)Math.round(cy - ry * Math.cos(a))));
        }
        return new Раскладка(K, (int)cx, footY, места);
    }

    private boolean надВеткой(Место м, SkillHover h, double мx, double мy) {
        int з = h.былНад ? 3 : 0;
        double пол = Math.max((double)this.font.width(м.ветка().название()) / 2.0 + 2.0, 10.5) + (double)з;
        return Math.hypot(мx - (double)м.x(), мy - (double)м.y()) <= (double)(19 + з) || Math.abs(мx - (double)м.x()) <= пол && мy >= (double)м.y() && мy <= (double)(м.y() + 15 + 16 + з);
    }

    private static List<Точка> кольцо(int рост) {
        Круг обводка = new Круг(15.5 + (double)рост);
        Круг край = new Круг(18 + рост);
        ArrayList<Точка> список = new ArrayList<Точка>();
        for (int py = 0; py < 48; ++py) {
            for (int px = 0; px < 48; ++px) {
                boolean шкала;
                boolean наКраю = край.на(px, py);
                boolean bl = шкала = край.внутри(px, py) && !обводка.на(px, py) && !обводка.внутри(px, py);
                if (!наКраю && !шкала) continue;
                double угол = Math.atan2((double)px + 0.5 - 24.0, -((double)py + 0.5 - 24.0));
                if (угол < 0.0) {
                    угол += Math.PI * 2;
                }
                список.add(new Точка(px, py, (float)(угол / (Math.PI * 2)), наКраю));
            }
        }
        return список;
    }

    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        if (Settings.get().lowGraphics) {
            super.extractBackground(context, mouseX, mouseY, delta);
            return;
        }
        double q = this.открыт == Long.MIN_VALUE ? 1.0 : SkillHover.плавно(Math.max(0.0, Math.min(1.0, (double)(Util.getMillis() - this.открыт) / 300.0)));
        if (q >= 1.0 || this.minecraft.level == null) {
            super.extractBackground(context, mouseX, mouseY, delta);
            return;
        }
        // 1.21.1 copied the world framebuffer into a private render target, blurred that copy and
        // faded it in. 26.3 has no framebuffer readback for screens; the vanilla blurred-background
        // pass produces the same "blurred world behind the panel" image, so the cross-fade is
        // reproduced by darkening on top of it. Opening still animates over 300 ms.
        this.extractBlurredBackground(context);
        int a = (int)Math.round(0x66 * q);
        if (a > 0) {
            context.fill(0, 0, this.width, this.height, a << 24);
        }
    }

    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        long now = Util.getMillis();
        if (this.открыт == Long.MIN_VALUE) {
            this.открыт = now;
        }
        this.масштаб();
        Раскладка L = this.раскладка();
        double[] мышь = this.мышь();
        this.появление.кадр(now);
        double ростБори = this.появление.боря(now);
        for (Место м : L.места()) {
            this.сдвиг.put(м.ветка().id(), this.появление.кружок(м.ветка().id(), now, м.x(), м.y(), L.cx(), L.footY(), L.K() * ростБори, this.взгляд.тело()));
        }
        if (!this.позади) {
            this.повышения.кадр(now, this::старыйЗначок);
        }
        this.замокБоя(now);
        for (Место м : L.места()) {
            boolean над;
            SkillHover h = this.наведение.get(м.ветка().id());
            boolean bl = над = !this.скрыт(м) && this.надВеткой(м, h, мышь[0], мышь[1]);
            if (SkillsScreen.заперта(м.ветка().id())) {
                if (над && !Boolean.TRUE.equals(this.надЗапертой.get(м.ветка().id()))) {
                    h.дёрг = now;
                    SkillSounds.звук(SoundEvents.CHEST_LOCKED, 0.35, 1.0);
                }
                this.надЗапертой.put(м.ветка().id(), над);
                над = false;
            }
            this.над.put(м.ветка().id(), над);
            h.кадр(над, now, this.клип);
        }
        this.взгляд.кадр(now, мышь[0], мышь[1], L.cx(), L.footY(), L.K(), this.наведение.values(), this.кукла);
        Matrix3x2fStack pose = context.pose();
        pose.pushMatrix();
        GuiPose.scale(pose, (float)this.f, (float)this.f);
        int свет = (int)Math.round(46.0 * L.K());
        context.blitSprite(RenderPipelines.GUI_TEXTURED, McFriend.id("skills/glow"), L.cx() - свет, (int)Math.round((double)L.footY() - 14.0 * L.K()) - свет, 2 * свет, 2 * свет);
        int тw = (int)Math.round(20.0 * L.K() * ростБори);
        int тh = Math.max(2, (int)Math.round(4.4 * L.K() * ростБори));
        if (тw >= 2) {
            context.blitSprite(RenderPipelines.GUI_TEXTURED, McFriend.id("skills/shadow"), L.cx() - тw / 2, L.footY() - тh / 2, тw, тh);
        }
        for (Место м : L.места()) {
            this.частицы(context, м, now);
        }
        for (Место м : L.места()) {
            this.кружок(context, м, now);
        }
        for (Место м : L.места()) {
            this.значок(context, м, now, мышь);
        }
        for (Место м : L.места()) {
            this.замокНаКружке(context, м, now);
        }
        for (Место м : L.места()) {
            this.сердцаИЗвёзды(context, м, now);
        }
        pose.pushMatrix();
        GuiPose.translate(pose, 0.0f, 0.0f);
        for (Место м : L.места()) {
            this.надписи(context, м, now);
        }
        GuiText.centered(context, this.font, this.title, this.W / 2, 6, 0xFFFFFF);
        int bx = (this.W - 200) / 2;
        int by = this.H - 27;
        boolean наКнопке = мышь[0] >= (double)bx && мышь[0] < (double)(bx + 200) && мышь[1] >= (double)by && мышь[1] < (double)(by + 20);
        boolean заперто = this.заперто();
        context.blitSprite(RenderPipelines.GUI_TEXTURED, заперто ? КНОПКА_НЕЛЬЗЯ : (наКнопке ? КНОПКА_НАД : КНОПКА), bx, by, 200, 20);
        GuiText.centered(context, this.font, CommonComponents.GUI_DONE, bx + 100, by + 6, заперто ? 0xA0A0A0 : 0xFFFFFF);
        pose.popMatrix();
        pose.popMatrix();
        this.боря(context, L, ростБори);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (Boolean.getBoolean("mcfriend.debug.input")) {
            net.donila.friend.McFriend.LOGGER.info("CLICK | but={} at={},{} hover={} locked={} faces={}", button, mouseX, mouseY, this.над, this.заперто(), this.наведение.keySet());
        }
        if (button == net.donila.friend.client.gui.MouseButtons.ЛЕВАЯ) {
            this.масштаб();
            double[] мышь = this.мышь();
            int bx = (this.W - 200) / 2;
            int by = this.H - 27;
            if (мышь[0] >= (double)bx && мышь[0] < (double)(bx + 200) && мышь[1] >= (double)by && мышь[1] < (double)(by + 20)) {
                if (this.заперто()) {
                    return true;
                }
                this.minecraft.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((Holder)SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
                this.onClose();
                return true;
            }
            if (!this.заперто()) {
                Branches.Ветка окно;
                if (Boolean.TRUE.equals(this.над.get("fight")) && OpenSkills.бой() && !this.тёмный(this.наведение.get("fight"))) {
                    this.позади = true;
                    this.minecraft.gui.setScreen((Screen)new FightScreen(this));
                    return true;
                }
                if (Boolean.TRUE.equals(this.над.get("mine")) && !SkillsScreen.заперта("mine") && !this.тёмный(this.наведение.get("mine"))) {
                    this.позади = true;
                    this.minecraft.gui.setScreen((Screen)new MineScreen(this));
                    return true;
                }
                Branches.Ветка ветка = окно = Boolean.TRUE.equals(this.над.get("borya")) ? Branches.БОРЯ : null;
                if (окно == null) {
                    for (SkillBranches.Ветка в : SkillBranches.ВСЕ) {
                        if (! Boolean.TRUE.equals(this.над.get(в.id())) || SkillsScreen.заперта(в.id())) continue;
                        окно = SkillsScreen.веткаДля(в);
                        break;
                    }
                }
                if (окно != null) {
                    this.minecraft.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((Holder)SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
                    this.minecraft.gui.setScreen((Screen)new BranchScreen(this, окно));
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private long[] тряска(SkillHover h, long now) {
        long[] т = this.тряска.computeIfAbsent(h.ветка.id(), k -> new long[3]);
        if (now >= h.тряскаДо) {
            т[1] = 0L;
            т[0] = 0L;
        } else if (now >= т[2] || т[2] - now > 17L) {
            т[0] = Math.round(SkillSounds.случ(-1.0, 1.0));
            т[1] = Math.round(SkillSounds.случ(-1.0, 1.0));
            т[2] = now + 17L;
        }
        return т;
    }

    private boolean скрыт(Место м) {
        double[] д = this.сдвиг.get(м.ветка().id());
        return д != null && д[2] != 0.0;
    }

    private void кружок(GuiGraphicsExtractor g, Место м, long now) {
        if (this.скрыт(м)) {
            return;
        }
        double[] д = this.сдвиг.get(м.ветка().id());
        net.donila.friend.client.gui.GuiPoseCompat.push(g);
        net.donila.friend.client.gui.GuiPoseCompat.translate(g, this.поТочкам((double)м.x() + д[0]) - (float)м.x(), this.поТочкам((double)м.y() + д[1]) - (float)м.y());
        this.кружокНаМесте(g, м, now);
        net.donila.friend.client.gui.GuiPoseCompat.pop(g);
    }

    private void кружокНаМесте(GuiGraphicsExtractor g, Место м, long now) {
        SkillArt.Текстура тр;
        SkillBranches.Ветка в = м.ветка();
        SkillHover h = this.наведение.get(в.id());
        boolean над = this.над.get(в.id());
        int рост = h.рост(над);
        long[] т = this.тряска(h, now);
        int x0 = м.x() - 24 + (int)т[0];
        int y0 = м.y() - 24 + (int)т[1];
        for (Точка т2 : КОЛЬЦА.get(рост)) {
            int цвет = т2.край() ? (над ? -1 : -1728053248) : (т2.доля() < SkillsScreen.опыт(в) ? 0xFF000000 | в.цвет() : 0x6B000000);
            g.fill(x0 + т2.x(), y0 + т2.y(), x0 + т2.x() + 1, y0 + т2.y() + 1, цвет);
        }
        boolean тёмный = this.тёмный(h);
        String медальон = в.id() + "_" + h.видимая() + "_" + рост;
        if (тёмный || this.ломка(h, now)) {
            this.медальонБоя(g, медальон, x0, y0, тёмный, SkillsScreen.поп(h, now), SkillsScreen.бел(h, now));
        } else {
            g.blitSprite(RenderPipelines.GUI_TEXTURED, McFriend.id("skills/" + медальон), x0, y0, 48, 48);
        }
        if (h.пов != null && !h.пов.разбит && now - h.пов.t0 < 690L && (тр = this.трещиныКруга(в.id(), h.пов.старая, рост, SkillsScreen.стадияТрещин(now - h.пов.t0))) != null) {
            SkillArt.квадУмножить(g, new Matrix3x2f(g.pose()), тр, x0, y0, x0 + 48, y0 + 48);
        }
        GuiText.centered(g, this.font, в.название(), м.x(), м.y() + 15 + 7, над ? 0xFFFF55 : (тёмный ? 0x8A8A8A : 0xFFFFFF));
        if (SkillsScreen.заперта(в.id()) && Boolean.TRUE.equals(this.надЗапертой.get(в.id()))) {
            GuiText.centered(g, this.font, net.donila.friend.talk.Язык.т("Откроется позже"), м.x(), м.y() + 15 + 18, 0xAAAAAA);
        }
    }

    private void надписи(GuiGraphicsExtractor g, Место м, long now) {
        if (this.скрыт(м)) {
            return;
        }
        double[] д = this.сдвиг.get(м.ветка().id());
        net.donila.friend.client.gui.GuiPoseCompat.push(g);
        net.donila.friend.client.gui.GuiPoseCompat.translate(g, this.поТочкам((double)м.x() + д[0]) - (float)м.x(), this.поТочкам((double)м.y() + д[1]) - (float)м.y());
        this.надписиНаМесте(g, м, now);
        net.donila.friend.client.gui.GuiPoseCompat.pop(g);
    }

    private void надписиНаМесте(GuiGraphicsExtractor g, Место м, long now) {
        SkillBranches.Ветка в = м.ветка();
        SkillHover h = this.наведение.get(в.id());
        if (SkillsScreen.заперта(в.id())) {
            return;
        }
        String ls = String.valueOf(SkillsScreen.уровень(в));
        int bw = this.font.width(ls) + 5;
        int bx = м.x() + 5;
        int by = м.y() + 6;
        g.fill(bx - 1, by - 1, bx + bw + 1, by + 11, 0xFF000000 | в.цвет());
        g.fill(bx, by, bx + bw, by + 10, -15987698);
        GuiText.text(g, this.font, ls, bx + 3, by + 1, 8453920, true);
        if (SkillsScreen.очки(в) > 0) {
            int прыг = Math.sin((double)now / 260.0) > 0.0 ? -1 : 0;
            g.blitSprite(RenderPipelines.GUI_TEXTURED, McFriend.id("skills/plus"), м.x() - 4, м.y() - 15 - 13 - h.рост(this.над.get(в.id())) + прыг, 8, 8);
        }
    }

    static boolean заперта(String id) {
        return switch (id) {
            // Шахта, как и бой, открывается всегда: раньше на вкладке висел
            // замок, клик по нему ничего не делал, и игроки решали, что шахта
            // сломана. Внутри всё равно видно, что куплено, а что нет.
            case "mine" -> false;
            // Бой открывается только после покупки навыка «Бой». Раньше клик
            // по запертой вкладке проваливался в общий BranchScreen и показывал
            // пять ступеней с пустым незеритовым мечом.
            case "fight" -> !OpenSkills.бой();
            // Раньше эти ветки были захардкожены как «запертые» — из-за этого
            // садоводство/животноводство/дружба были просто недоступны.
            default -> false;
        };
    }

    private static Branches.Ветка веткаДля(SkillBranches.Ветка в) {
        ArrayList<Branches.Узел> узлы = new ArrayList<Branches.Узел>();
        int ст = 0;
        for (SkillBranches.Ступень с : в.ступени()) {
            ++ст;
            String ид = с.значок();
            Identifier иконка = null;
            ItemStack значок = ItemStack.EMPTY;
            if (с.спрайт()) {
                // heart_1..heart_5 / face_1..face_5 — это спрайты, а не предметы.
                // Раньше они падали на одну и ту же золотую мотыгу.
                иконка = McFriend.id("skills/" + ид);
            } else {
                Identifier вещь = Identifier.tryParse(ид);
                if (вещь != null) {
                    значок = new ItemStack((net.minecraft.world.level.ItemLike)BuiltInRegistries.ITEM.getValue(вещь));
                }
            }
            if (иконка == null && значок.isEmpty()) {
                значок = new ItemStack((net.minecraft.world.level.ItemLike)Items.BOOK);
            }
            String имя = "build".equals(в.id()) ? SkillsScreen.имяСтройки(ст) : SkillsScreen.имяШага(ид, ст);
            String что = "build".equals(в.id()) ? SkillsScreen.описСтройки(ст) : SkillsScreen.описШага(в.id(), ид, ст, с);
            узлы.add(new Branches.Узел(ид, 0, ст, Branches.Вид.МОЖНО, значок, 0.0f, 0.0f, -11.0f, 13.0f, List.of(), true, Branches.Знак.НИЧЕГО, имя, что, иконка));
        }
        return new Branches.Ветка(в.id(), в.название(), McFriend.id("textures/gui/skills/branch_borya.png"), List.copyOf(узлы), List.of(в.название(), net.donila.friend.talk.Язык.т("Ступень 1"), net.donila.friend.talk.Язык.т("Ступень 2"), net.donila.friend.talk.Язык.т("Ступень 3")), Set.of());
    }

    private static String имяСтройки(int ст) {
        return net.donila.friend.talk.Язык.т(switch (ст) {
            case 1 -> "Строитель";
            case 2 -> "Скорость";
            case 3 -> "Сам добывает";
            case 4 -> "Склад";
            default -> "Торговец";
        });
    }

    private static String описСтройки(int ст) {
        return net.donila.friend.talk.Язык.т(switch (ст) {
            case 1 -> "Боря берётся строить фармы, дома и торговые зоны. Очко даётся за каждую готовую постройку.";
            case 2 -> "Боря ставит блоки вдвое быстрее.";
            case 3 -> "Не хватает материалов — Боря добывает блоки и ищет их в ближних сундуках сам.";
            case 4 -> "Боря ищет материалы в сундуках подальше от стройки.";
            default -> "Готовая торговая зона обзаводится жителем.";
        });
    }

    private static String имяШага(String ид, int ст) {
        if (ид.startsWith("heart")) {
            String[] рим = new String[]{"I", "II", "III", "IV", "V"};
            return net.donila.friend.talk.Язык.т("Сердце ") + рим[Math.min(ст - 1, 4)];
        }
        if (ид.startsWith("face")) {
            return net.donila.friend.talk.Язык.т("Лицо Бори ") + ст;
        }
        Identifier вещь = Identifier.tryParse(ид);
        return вещь == null ? ид : new ItemStack((net.minecraft.world.level.ItemLike)BuiltInRegistries.ITEM.getValue(вещь)).getHoverName().getString();
    }

    private static String описШага(String ветка, String ид, int ст, SkillBranches.Ступень с) {
        if (с.лут().isEmpty()) {
            if ("friend".equals(ветка)) {
                return net.donila.friend.talk.Язык.т("Боря всё сильнее привязывается к тебе: дари ему цветы, и дружба растёт. Уровень ") + ст + ".";
            }
            return net.donila.friend.talk.Язык.т("Прокачка Бори. Уровень ") + ст + ".";
        }
        StringBuilder б = new StringBuilder(net.donila.friend.talk.Язык.т("Боря приносит: "));
        int n = Math.min(4, с.лут().size());
        for (int i = 0; i < n; ++i) {
            if (i > 0) {
                б.append(", ");
            }
            String что = с.лут().get(i).что();
            Identifier вещь = Identifier.tryParse(что);
            б.append(вещь == null ? что : new ItemStack((net.minecraft.world.level.ItemLike)BuiltInRegistries.ITEM.getValue(вещь)).getHoverName().getString());
        }
        if (с.лут().size() > n) {
            б.append(net.donila.friend.talk.Язык.т(" и др."));
        }
        return б.toString();
    }

    private static int уровень(SkillBranches.Ветка в) {
        return switch (в.id()) {
            case "fight" -> FightProgress.уровень();
            case "mine" -> MineProgress.уровень();
            case "borya" -> BoryaProgress.заработано();
            // Сад/стадо/дружба/стройка: уровень = заработанные очки ветки
            // (неистраченные + покупки), максимум 5. Раньше здесь был 0, и
            // ветка с тремя очками писала «0», а внутри окна — «1».
            default -> Math.min(5, BranchPoints.заработано(в.id()));
        };
    }

    private static float опыт(SkillBranches.Ветка в) {
        return switch (в.id()) {
            case "fight" -> FightProgress.доля();
            case "mine" -> MineProgress.доля();
            case "borya" -> BoryaProgress.доля();
            default -> Math.min(5, BranchPoints.заработано(в.id())) / 5.0f;
        };
    }

    private static int очки(SkillBranches.Ветка в) {
        return switch (в.id()) {
            case "fight" -> FightProgress.очки();
            case "mine" -> MineProgress.очки();
            case "borya" -> BoryaProgress.очки();
            case "build" -> BranchPoints.очки("build");
            default -> 0;
        };
    }

    private SkillArt.Картинка картинкаЗначка(SkillBranches.Ступень с, int ступень) {
        if (!с.спрайт()) {
            return this.арт.картинка(Identifier.withDefaultNamespace((String)("textures/item/" + с.текстура() + ".png")));
        }
        if (с.значок().startsWith("face_")) {
            return this.мордочка(ступень, false);
        }
        return this.арт.картинка(McFriend.id("textures/gui/sprites/skills/" + с.значок() + ".png"));
    }

    private SkillArt.Картинка мордочка(int ступень, boolean толькоОшейник) {
        return this.мордочки.computeIfAbsent(ступень + (толькоОшейник ? "о" : ""), k -> {
            SkillArt.Картинка шкура = this.арт.картинка(McFriend.id("textures/entity/borya2.png"));
            if (шкура == null) {
                return null;
            }
            return new SkillArt.Картинка(64, 64, BoryaFace.нарисовать(шкура.p(), шкура.w(), ступень, new double[2][2], 0.0, толькоОшейник));
        });
    }

    private SkillArt.Текстура значокПоТочкам(String ключ, SkillArt.Картинка к) {
        return к == null ? null : this.арт.текстура(ключ + "|т", к, 1, 0, false);
    }

    private SkillArt.Текстура значокКрупно(String ключ, SkillArt.Картинка к) {
        return к == null ? null : this.арт.текстура(ключ + "|к", к, Math.max(1, 128 / к.w()), 8, true);
    }

    private void значок(GuiGraphicsExtractor g, Место м, long now, double[] мышь) {
        Matrix3x2fStack pose = g.pose();
        if (this.скрыт(м)) {
            return;
        }
        double[] д = this.сдвиг.get(м.ветка().id());
        this.значокДx = д[0];
        this.значокДy = д[1];
        pose.pushMatrix();
        GuiPose.translate(pose, (float)д[0], (float)д[1]);
        double поп = SkillsScreen.поп(this.наведение.get(м.ветка().id()), now);
        if (поп != 1.0) {
            GuiPose.translate(pose, (float)м.x(), (float)м.y());
            GuiPose.scale(pose, (float)поп, (float)поп);
            GuiPose.translate(pose, (float)(-м.x()), (float)(-м.y()));
        }
        this.значокНаМесте(g, м, now, мышь);
        pose.popMatrix();
    }

    private void значокНаМесте(GuiGraphicsExtractor g, Место м, long now, double[] мышь) {
        Matrix3x2fStack pose = g.pose();
        SkillArt.Текстура тень;
        SkillArt.Текстура т;
        SkillArt.Текстура тк;
        boolean гладко;
        double дрожь;
        boolean мордаПов;
        long tп;
        SkillBranches.Ветка в = м.ветка();
        SkillHover h = this.наведение.get(в.id());
        boolean над = this.над.get(в.id());
        int ступень = h.видимая();
        SkillBranches.Ступень с = в.ступени().get(ступень - 1);
        double f = h.f(над);
        SkillHover.Повышение пов = h.пов;
        long l = tп = пов == null ? 0x1FFFFFFFFFFFFFFFL : now - пов.t0;
        if (h.бой && this.клип != null && пов == null && this.мечКлипом(g, м, h, с, ступень, над, now)) {
            this.осколкиИВспышка(g, м, h, now);
            return;
        }
        boolean трещит = пов != null && tп < 690L;
        double появ = пов != null && !трещит ? Math.min(1.0, (double)(tп - 690L) / 420.0) : 1.0;
        boolean bl = мордаПов = h.мордочка && пов != null && (трещит || появ < 1.0);
        double мас = мордаПов ? (трещит ? 1.0 : 1.0 - 0.25 * Math.pow(1.0 - появ, 3.0) + 0.3 * Math.sin(Math.PI * появ) * (1.0 - появ)) : (появ < 1.0 ? Math.max(0.0, SkillHover.сПерелётом(появ)) : 1.0);
        double d = дрожь = трещит ? 1.6 * (double)tп / 690.0 : 0.0;
        double векоПов = !мордаПов ? 0.0 : (трещит ? 0.6 * SkillHover.плавно((double)tп / 690.0) : (появ < 0.3 ? 1.0 : 0.0));
        double sx0 = с.dx();
        double sy0 = с.dy();
        if (мордаПов && !трещит) {
            SkillBranches.Ступень было = в.ступени().get(пов.старая - 1);
            double q = SkillHover.плавно(появ);
            sx0 = (double)было.dx() + (sx0 - (double)было.dx()) * q;
            sy0 = (double)было.dy() + (sy0 - (double)было.dy()) * q;
        }
        double sx = дрожь > 0.0 ? sx0 + (double)SkillSounds.случ(-дрожь, дрожь) : sx0;
        double sy = дрожь > 0.0 ? sy0 + (double)SkillSounds.случ(-дрожь, дрожь) : sy0;
        double пр = h.протяжка(над, now);
        double бт = h.биение(над, now);
        double кк = (1.0 + h.н.протяжка() * пр) * (1.0 + 0.16 * бт);
        double cx = (double)м.x() + sx;
        double cy = (double)м.y() + sy - 1.5 * f + 1.5 * пр;
        double z = 32.0 * (1.0 + (double)0.3f * f) * мас * кк;
        double zт = 32.0 * (1.0 + 0.1 * f) * мас;
        double сдв = 2.0 + 2.0 * f;
        double сек = (double)now / 1000.0 * h.н.скоростьВигла();
        double сила = h.н.силаВигла() * f;
        double wx = (double)1.2f * сила * SkillHover.шум(сек, 1.37);
        double wy = (double)1.2f * сила * SkillHover.шум(сек, 2.71);
        double dt = h.значокБыло == Long.MIN_VALUE ? 0.0 : (double)Math.min(100L, now - h.значокБыло);
        h.значокБыло = now;
        h.уголКирки = над ? h.уголУдара(now) : h.уголКирки * Math.pow(0.8, dt * 60.0 / 1000.0);
        double wr = ВИГЛ_ПОВОРОТ * сила * SkillHover.шум(сек, 5.19) + h.уголКирки;
        double р = 1.0 + (double)0.3f * f;
        double ox = h.удар || h.бой ? -10.0 * р : 0.0;
        double oy = h.удар || h.бой ? 13.0 * р : 0.0;
        boolean bl2 = гладко = f > 0.001 || Math.abs(h.уголКирки) > 0.001 || бт > 0.001 || пов != null;
        if (трещит && !мордаПов) {
            SkillBranches.Ступень было = в.ступени().get(пов.старая - 1);
            SkillArt.Картинка старый = this.картинкаЗначка(было, пов.старая);
            т = тк = this.трещиныЗначка(в.id(), в.id() + пов.старая, старый, SkillsScreen.стадияТрещин(tп));
            тень = this.значокКрупно(в.id() + пов.старая, старый);
        } else if (h.мордочка) {
            boolean живая;
            int лицо = мордаПов ? 1 : ступень;
            double веко = Math.max(h.живаяМордочка(над, мышь[0], мышь[1], (double)м.x() + this.значокДx + sx, (double)м.y() + this.значокДy + sy, f, now), векоПов);
            boolean bl3 = живая = веко != 0.0 || h.мзр[0][0] != 0.0 || h.мзр[0][1] != 0.0 || h.мзр[1][0] != 0.0 || h.мзр[1][1] != 0.0;
            if (живая && this.живаяМордочка(лицо, h.мзр, веко)) {
                т = this.живаяТ;
                тк = this.живаяК;
            } else {
                т = this.значокПоТочкам("borya" + лицо, this.мордочка(лицо, false));
                тк = this.значокКрупно("borya" + лицо, this.мордочка(лицо, false));
            }
            тень = this.значокКрупно("borya" + лицо, this.мордочка(лицо, false));
        } else {
            boolean тёмный = this.тёмный(h);
            String ключ = в.id() + ступень + (тёмный ? "|тёмный" : "");
            SkillArt.Картинка к = тёмный ? this.тёмныйЗначок(с, ступень) : this.картинкаЗначка(с, ступень);
            т = this.значокПоТочкам(ключ, к);
            тк = тень = this.значокКрупно(ключ, к);
        }
        if (т == null || тк == null || тень == null) {
            return;
        }
        if (!гладко) {
            float X = this.поТочкам(cx);
            float Y = this.поТочкам(cy);
            float Xт = this.поТочкам((double)м.x() + sx + 2.0);
            float Yт = this.поТочкам((double)м.y() + sy + 2.0);
            Matrix3x2f база = new Matrix3x2f(pose);
            SkillArt.квад(g, база, т, Xт - 16.0f, Yт - 16.0f, Xт + 16.0f, Yт + 16.0f, 0.0f, 0.0f, 0.0f, 0.6f, false);
            SkillArt.квад(g, база, т, X - 16.0f, Y - 16.0f, X + 16.0f, Y + 16.0f, 1.0f, 1.0f, 1.0f, 1.0f, false);
            if (с.блеск() && !this.тёмный(h)) {
                this.блеск(g, база, h, с, ступень, X - 16.0f, Y - 16.0f, X + 16.0f, Y + 16.0f, now);
            }
            this.осколкиИВспышка(g, м, h, now);
            return;
        }
        float тн = (float)(0.6 - 0.15 * f);
        this.повёрнутый(g, тень, (double)м.x() + sx + wx + сдв, (double)м.y() + sy + wy + сдв, zт, wr, ox * zт / Math.max(z, 1.0E-6), oy * zт / Math.max(z, 1.0E-6), 0.0f, 0.0f, 0.0f, тн);
        double X = cx + wx;
        double Y = cy + wy;
        if (z > 0.0) {
            this.повёрнутый(g, тк, X, Y, z, wr, ox, oy, 1.0f, 1.0f, 1.0f, 1.0f);
            if (мордаПов) {
                this.ошейникПовышения(g, h, tп, X, Y, z, wr);
            } else if (с.блеск() && !трещит && !this.тёмный(h)) {
                pose.pushMatrix();
                GuiPose.translate(pose, (float)(X + ox), (float)(Y + oy));
                GuiPose.rotate(pose, (float)wr);
                this.блеск(g, new Matrix3x2f(g.pose()), h, с, ступень, (float)(-z / 2.0 - ox), (float)(-z / 2.0 - oy), (float)(z / 2.0 - ox), (float)(z / 2.0 - oy), now);
                pose.popMatrix();
            }
        }
        this.осколкиИВспышка(g, м, h, now);
    }

    private static int стадияТрещин(long tп) {
        return (int)Math.max(0.0, Math.min(9.0, Math.floor(10.0 * (double)tп / 690.0)));
    }

    private SkillArt.Картинка старыйЗначок(SkillHover h) {
        int старая = h.пов.старая;
        return h.мордочка ? this.мордочка(старая, true) : this.картинкаЗначка(h.ветка.ступени().get(старая - 1), старая);
    }

    private SkillArt.Текстура трещиныЗначка(String id, String ключ, SkillArt.Картинка значок, int стадия) {
        SkillArt.Картинка ст = this.стадия(стадия);
        if (значок == null || ст == null) {
            return null;
        }
        String к = ключ + "|" + стадия;
        SkillArt.Текстура т = this.трещины.get(id);
        int крупно = Math.max(1, 128 / значок.w());
        if (т == null) {
            т = this.арт.новая(SkillArt.трещины(значок, ст), крупно, 8, true);
            this.трещины.put(id, т);
        } else if (!к.equals(this.трещиныКлюч.get("з" + id))) {
            this.арт.залить(т, SkillArt.трещины(значок, ст), крупно, 8, true);
        }
        this.трещиныКлюч.put("з" + id, к);
        return т;
    }

    private SkillArt.Текстура трещиныКруга(String id, int старая, int рост, int стадия) {
        SkillArt.Картинка ст = this.стадия(стадия);
        SkillArt.Картинка медальон = this.арт.картинка(McFriend.id("textures/gui/sprites/skills/" + id + "_" + старая + "_" + рост + ".png"));
        if (ст == null || медальон == null) {
            return null;
        }
        String к = старая + "|" + рост + "|" + стадия;
        SkillArt.Текстура т = this.трещиныКруга.get(id);
        if (т == null) {
            т = this.арт.новая(SkillArt.трещиныКруга(ст, медальон), 1, 0, false);
            this.трещиныКруга.put(id, т);
        } else if (!к.equals(this.трещиныКлюч.get("к" + id))) {
            this.арт.залить(т, SkillArt.трещиныКруга(ст, медальон), 1, 0, false);
        }
        this.трещиныКлюч.put("к" + id, к);
        return т;
    }

    private void ошейникПовышения(GuiGraphicsExtractor g, SkillHover h, long tп, double X, double Y, double z, double wr) {
        Matrix3x2fStack pose = g.pose();
        SkillArt.Текстура т;
        SkillHover.Повышение п = h.пов;
        double мас = 1.0;
        if (tп < 690L) {
            if (п.старая < 2) {
                return;
            }
            т = this.трещиныЗначка("borya", "ошейник" + п.старая, this.мордочка(п.старая, true), SkillsScreen.стадияТрещин(tп));
        } else {
            т = this.ошейник(п.в);
            мас = Math.max(0.0, SkillHover.сПерелётом(Math.min(1.0, (double)(tп - 690L) / 420.0)));
        }
        if (т == null) {
            return;
        }
        double ox = 0.0 * z;
        double oy = 0.359375 * z;
        pose.pushMatrix();
        GuiPose.translate(pose, (float)X, (float)Y);
        GuiPose.rotate(pose, (float)wr);
        GuiPose.translate(pose, (float)ox, (float)oy);
        GuiPose.scale(pose, (float)мас, (float)мас);
        SkillArt.квад(g, new Matrix3x2f(pose), т, (float)(-z / 2.0 - ox), (float)(-z / 2.0 - oy), (float)(z / 2.0 - ox), (float)(z / 2.0 - oy), 1.0f, 1.0f, 1.0f, 1.0f, false);
        pose.popMatrix();
    }

    private void осколкиИВспышка(GuiGraphicsExtractor g, Место м, SkillHover h, long now) {
        Matrix3x2fStack pose = g.pose();
        List<double[]> осколки;
        Matrix3x2f база = new Matrix3x2f(pose);
        if (h.пов != null && h.пов.разбит) {
            double t = now - h.пов.t0 - 690L;
            SkillArt.Текстура в = this.вспышка();
            if (t >= 0.0 && t < 260.0 && в != null) {
                float a = (float)(0.8 * (1.0 - t / 260.0));
                float r = 18.5f;
                SkillArt.квад(g, база, в, (float)м.x() - r, (float)м.y() - r, (float)м.x() + r, (float)м.y() + r, a, a, a, a, false);
            }
        }
        SkillArt.Текстура белая = (осколки = h.осколкиКадр(now)).isEmpty() ? null : this.белая();
        for (double[] о : осколки) {
            float a = (float)о[2];
            int c = (int)о[3];
            float x = this.поТочкам((double)м.x() + о[0]);
            float y = this.поТочкам((double)м.y() + о[1]);
            SkillArt.квад(g, база, белая, x, y, x + 2.0f, y + 2.0f, (float)(c >> 16 & 0xFF) / 255.0f * a, (float)(c >> 8 & 0xFF) / 255.0f * a, (float)(c & 0xFF) / 255.0f * a, a, false);
        }
    }

    private void повёрнутый(GuiGraphicsExtractor g, SkillArt.Текстура т,
            double x, double y, double z, double угол, double ox, double oy, float r, float gg, float b, float a) {
        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        GuiPose.translate(pose, (float)(x + ox), (float)(y + oy));
        GuiPose.rotate(pose, (float)угол);
        float h = (float)(z / 2.0);
        SkillArt.квад(g, new Matrix3x2f(pose), т, (float)((double)(-h) - ox), (float)((double)(-h) - oy), (float)((double)h - ox), (float)((double)h - oy), r * a, gg * a, b * a, a, false);
        pose.popMatrix();
    }

    private boolean живаяМордочка(int ступень, double[][] зр, double веко) {
        String ключ = BoryaFace.ключ(ступень, зр, веко);
        if (!ключ.equals(this.живаяКлюч)) {
            SkillArt.Картинка шкура = this.арт.картинка(McFriend.id("textures/entity/borya2.png"));
            if (шкура == null) {
                return false;
            }
            SkillArt.Картинка к = new SkillArt.Картинка(64, 64, BoryaFace.нарисовать(шкура.p(), шкура.w(), ступень, зр, веко, false));
            if (this.живаяТ == null) {
                this.живаяТ = this.арт.новая(к, 1, 0, false);
                this.живаяК = this.арт.новая(к, 2, 8, true);
            } else {
                this.арт.залить(this.живаяТ, к, 1, 0, false);
                this.арт.залить(this.живаяК, к, 2, 8, true);
            }
            this.живаяКлюч = ключ;
        }
        return true;
    }

    private void блеск(GuiGraphicsExtractor g, Matrix3x2f м, SkillHover h, SkillBranches.Ступень с, int ступень, float x0, float y0, float x1, float y1, long now) {
        String ключ;
        boolean[] маска;
        if (this.текстураБлеска == null) {
            SkillArt.Картинка т = this.арт.картинка(Identifier.withDefaultNamespace((String)"textures/misc/enchanted_glint_item.png"));
            if (т == null || т.w() != т.h()) {
                return;
            }
            this.текстураБлеска = SkillArt.подготовитьБлеск(т);
            this.размерБлеска = т.w();
        }
        if ((маска = this.маски.computeIfAbsent(ключ = h.ветка.id() + ступень, k -> {
            SkillArt.Картинка к = h.мордочка ? this.мордочка(ступень, true) : this.картинкаЗначка(с, ступень);
            return к == null ? null : SkillArt.маска32(к);
        })) == null) {
            return;
        }
        SkillArt.блеск(this.текстураБлеска, this.размерБлеска, маска, (float[])(с.золото() ? ЗОЛОТОЙ_БЛЕСК : null), now, this.пикселиБлеска);
        SkillArt.Картинка кадр = new SkillArt.Картинка(32, 32, this.пикселиБлеска);
        SkillArt.Текстура т = this.блески.get(h.ветка.id());
        if (т == null) {
            т = this.арт.новая(кадр, 1, 0, false);
            this.блески.put(h.ветка.id(), т);
        } else {
            this.арт.залить(т, кадр, 1, 0, false);
        }
        SkillArt.квад(g, м, т, x0, y0, x1, y1, 1.0f, 1.0f, 1.0f, 1.0f, true);
    }

    private static double[] покойМеча(Место м, SkillBranches.Ступень с) {
        double x = (float)м.x() + с.dx();
        double y = (float)м.y() + с.dy();
        return new double[]{x - 16.0, y - 16.0, x + 16.0, y - 16.0, x - 16.0, y + 16.0};
    }

    private static Matrix3x2f поУглам(Matrix3x2fc база, double[] т, double dx, double dy) {
        return new Matrix3x2f(база).mul(new Matrix3x2f((float)(т[2] - т[0]), (float)(т[3] - т[1]), (float)(т[4] - т[0]), (float)(т[5] - т[1]), (float)(т[0] + dx), (float)(т[1] + dy)));
    }

    private boolean мечКлипом(GuiGraphicsExtractor g, Место м, SkillHover h, SkillBranches.Ступень с, int ступень, boolean над, long now) {
        Matrix3x2fStack pose = g.pose();
        SkillClip к = this.клип;
        SkillHover.МечКадр мк = h.мечКадр(над, now, к, м.x(), м.y(), SkillsScreen.покойМеча(м, с));
        if (мк == null) {
            return false;
        }
        double[] т = мк.т();
        boolean тёмный = this.тёмный(h);
        String ключ = h.ветка.id() + ступень + (тёмный ? "|тёмный" : "");
        SkillArt.Текстура тк = this.значокКрупно(ключ, тёмный ? this.тёмныйЗначок(с, ступень) : this.картинкаЗначка(с, ступень));
        if (тк == null) {
            return false;
        }
        double tн = мк.tн();
        double сд = 2.0 + 2.0 * tн;
        Matrix3x2f база = new Matrix3x2f(pose);
        float тень = (float)((0.6 - 0.15 * tн) * мк.прозр());
        float п = (float)мк.прозр();
        SkillArt.квад(g, SkillsScreen.поУглам(база, т, сд, сд), тк, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f, тень, false);
        if (к.под) {
            this.эффектКлипа(g, база, м, h, now);
        }
        Matrix3x2f мм = SkillsScreen.поУглам(база, т, 0.0, 0.0);
        SkillArt.квад(g, мм, тк, 0.0f, 0.0f, 1.0f, 1.0f, п, п, п, п, false);
        if (с.блеск() && !тёмный) {
            this.блеск(g, мм, h, с, ступень, 0.0f, 0.0f, 1.0f, 1.0f, now);
        }
        return true;
    }

    private void эффектКлипа(GuiGraphicsExtractor g, Matrix3x2f база, Место м, SkillHover h, long now) {
        if (h.клипНачало == Long.MIN_VALUE || h.клипНазад || !h.слеш) {
            return;
        }
        SkillClip к = this.клип;
        int i = h.кадрКлипа(now, к);
        if (i < 0 || i >= к.кадров || !к.эффект[i]) {
            return;
        }
        SkillArt.Текстура т = this.слеш(i);
        if (т != null) {
            SkillArt.квад(g, база, т, (float)м.x() + к.эx, (float)м.y() + к.эy, (float)м.x() + к.эx + к.эw, (float)м.y() + к.эy + к.эh, 1.0f, 1.0f, 1.0f, 1.0f, false);
        }
        h.эффектКадр = now;
    }

    private void замокБоя(long now) {
        SkillHover h = this.наведение.get("fight");
        if (h == null) {
            return;
        }
        if (!OpenSkills.бой()) {
            FightProgress.замокСломан(false);
            h.замок = SkillHover.Замок.ЗАПЕРТ;
            h.сломан = Long.MIN_VALUE;
            return;
        }
        if (h.сломан != Long.MIN_VALUE && !FightProgress.замокСломан()) {
            FightProgress.замокСломан(true);
        }
        if (FightProgress.замокСломан()) {
            h.замок = SkillHover.Замок.НЕТ;
            return;
        }
        h.замок = SkillHover.Замок.ЛОМАЕТСЯ;
        if (!h.сам && h.клипНачало == Long.MIN_VALUE && !h.клипНазад && h.пов == null && this.клип != null && !this.повышения.занят() && this.появление.встали(now)) {
            h.клипСам(now);
        }
    }

    private boolean тёмный(SkillHover h) {
        return h.бой && h.замок != SkillHover.Замок.НЕТ && h.сломан == Long.MIN_VALUE || SkillsScreen.заперта(h.ветка.id());
    }

    private boolean ломка(SkillHover h, long now) {
        return h.бой && h.сломан != Long.MIN_VALUE && now - h.сломан < 900L;
    }

    private static double поп(SkillHover h, long now) {
        if (h == null || !h.бой || h.сломан == Long.MIN_VALUE) {
            return 1.0;
        }
        double τ = now - h.сломан;
        double п = τ < 70.0 ? 1.0 + 0.16 * (1.0 - Math.pow(1.0 - τ / 70.0, 2.0)) : 1.0 + FightScreen.качание((τ - 70.0) / 1000.0, 0.16, 9.0, 24.1660973353061);
        return Math.abs(п - 1.0) < 0.004 ? 1.0 : п;
    }

    private static double бел(SkillHover h, long now) {
        if (h == null || !h.бой || h.сломан == Long.MIN_VALUE) {
            return 0.0;
        }
        double τ = now - h.сломан;
        return τ < 260.0 ? 0.9 * Math.pow(1.0 - τ / 260.0, 2.0) : 0.0;
    }

    private void медальонБоя(GuiGraphicsExtractor g, String имя, int x0, int y0, boolean тёмный, double поп, double бел) {
        SkillArt.Картинка к = this.арт.картинка(McFriend.id("textures/gui/sprites/skills/" + имя + ".png"));
        if (к == null) {
            return;
        }
        SkillArt.Текстура т = тёмный ? this.арт.текстура(имя + "|тёмный", this.тусклые.computeIfAbsent(имя, и -> SkillArt.тусклее(к, 0.45, 0.35)), 1, 0, false) : this.арт.текстура(имя + "|т", к, 1, 0, false);
        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        float cx = (float)x0 + 24.0f;
        float cy = (float)y0 + 24.0f;
        GuiPose.translate(pose, cx, cy);
        GuiPose.scale(pose, (float)поп, (float)поп);
        GuiPose.translate(pose, -cx, -cy);
        SkillArt.квад(g, new Matrix3x2f(pose), т, (float)x0, (float)y0, (float)(x0 + 48), (float)(y0 + 48), 1.0f, 1.0f, 1.0f, 1.0f, false);
        if (бел > 0.0) {
            SkillArt.Текстура б = this.арт.текстура(имя + "|белый", SkillArt.белая(к), 1, 0, false);
            float a = (float)бел;
            SkillArt.квад(g, new Matrix3x2f(pose), б, (float)x0, (float)y0, (float)(x0 + 48), (float)(y0 + 48), a, a, a, a, false);
        }
        pose.popMatrix();
    }

    private SkillArt.Картинка тёмныйЗначок(SkillBranches.Ступень с, int ступень) {
        SkillArt.Картинка к = this.картинкаЗначка(с, ступень);
        return к == null ? null : this.тусклые.computeIfAbsent("значок" + с.значок() + ступень, и -> SkillArt.тусклее(к, 0.45, 0.45));
    }

    private void замокНаКружке(GuiGraphicsExtractor g, Место м, long now) {
        SkillHover h = this.наведение.get(м.ветка().id());
        boolean замок = this.тёмный(h);
        boolean ломка = this.ломка(h, now);
        if (!замок && !ломка || this.скрыт(м)) {
            return;
        }
        double[] д = this.сдвиг.get(м.ветка().id());
        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        GuiPose.translate(pose, this.поТочкам((double)м.x() + д[0]) - (float)м.x(), this.поТочкам((double)м.y() + д[1]) - (float)м.y());
        int cx = м.x();
        int cy = м.y();
        if (замок) {
            int dx = 0;
            int dy = 0;
            if (h.дёрг != Long.MIN_VALUE && now - h.дёрг < 300L) {
                double тд = now - h.дёрг;
                double a = 1.5 * (1.0 - тд / 300.0);
                dx = (int)Math.round(a * Math.sin(тд * 0.11));
                dy = (int)Math.round(a * 0.6 * Math.cos(тд * 0.17));
            }
            g.blitSprite(RenderPipelines.GUI_TEXTURED, ЗАМОК, cx - 4 + dx, cy - 6 + dy, 10, 14);
            g.blitSprite(RenderPipelines.GUI_TEXTURED, ЗАМОК, cx - 5 + dx, cy - 7 + dy, 10, 14);
        }
        if (ломка) {
            double τв = now - h.сломан;
            double τ = τв / 1000.0;
            for (double[] о : ОСКОЛКИ_ЗАМКА) {
                pose.pushMatrix();
                GuiPose.translate(pose, this.поТочкам((double)cx + о[2] + о[4] * τ), this.поТочкам((double)cy + о[3] + о[5] * τ + 450.0 * τ * τ));
                g.blitSprite(RenderPipelines.GUI_TEXTURED, ЗАМОК, (int)о[0], (int)о[1], 10, 14);
                pose.popMatrix();
            }
            SkillArt.Текстура белая = this.белая();
            for (double[] и : ИСКРЫ_ЗАМКА) {
                if (τв > и[4]) continue;
                double q = τв / и[4];
                float a = (float)(q < 0.7 ? 1.0 : Math.max(0.0, 1.0 - (q - 0.7) / 0.3));
                float x = this.поТочкам((double)cx + и[0] + и[2] * τ);
                float y = this.поТочкам((double)cy + и[1] + и[3] * τ + 450.0 * τ * τ);
                int c = (int)и[6];
                SkillArt.квад(g, new Matrix3x2f(pose), белая, x, y, x + (float)и[5], y + (float)и[5], (float)(c >> 16 & 0xFF) / 255.0f * a, (float)(c >> 8 & 0xFF) / 255.0f * a, (float)(c & 0xFF) / 255.0f * a, a, false);
            }
        }
        pose.popMatrix();
    }

    private void частицы(GuiGraphicsExtractor g, Место м, long now) {
        Matrix3x2fStack pose = g.pose();
        SkillHover h = this.наведение.get(м.ветка().id());
        Matrix3x2f база = new Matrix3x2f(pose);
        for (SkillHover.Видна в : h.частицыКадр(now)) {
            SkillHover.Частица ч = в.ч();
            float a = (float)в.a();
            SkillArt.Текстура т = ч.куб ? this.кубик(ч.имя) : this.предмет(ч.имя);
            float x = this.поТочкам((double)м.x() + в.x() - 8.0);
            float y = this.поТочкам((double)м.y() + в.y() - 8.0);
            if (т == null) continue;
            SkillArt.квад(g, база, т, x, y, x + 16.0f, y + 16.0f, a, a, a, a, false);
        }
    }

    private void сердцаИЗвёзды(GuiGraphicsExtractor g, Место м, long now) {
        Matrix3x2fStack pose = g.pose();
        List<double[]> звёзды;
        SkillHover h = this.наведение.get(м.ветка().id());
        Matrix3x2f база = new Matrix3x2f(pose);
        List<double[]> сердца = h.сердцаКадр(now);
        if (!сердца.isEmpty()) {
            SkillArt.Текстура т = this.частицаИгры("heart");
            for (double[] с : сердца) {
                float a = (float)с[2];
                float x = this.поТочкам((double)м.x() + с[0] - 4.0);
                float y = this.поТочкам((double)м.y() + с[1] - 4.0);
                if (т == null) continue;
                SkillArt.квад(g, база, т, x, y, x + 8.0f, y + 8.0f, a, a, a, a, false);
            }
        }
        if (h.бой && this.клип != null && h.клипНачало != Long.MIN_VALUE && h.эффектКадр != now) {
            this.эффектКлипа(g, база, м, h, now);
        }
        if (!(звёзды = h.звёздыКадр(now)).isEmpty()) {
            SkillArt.Текстура т = this.частицаИгры("critical_hit");
            for (double[] з : звёзды) {
                float a = (float)з[2];
                float x = this.поТочкам((double)м.x() + з[0] - 4.0);
                float y = this.поТочкам((double)м.y() + з[1] - 4.0);
                if (т == null) continue;
                SkillArt.квад(g, база, т, x, y, x + 8.0f, y + 8.0f, a, a, a, a, false);
            }
        }
    }

    private BoryaEntity свойБоря() {
        if (this.боря == null && this.minecraft.level != null) {
            this.боря = net.donila.friend.client.preview.PreviewIdentities.подготовить((BoryaEntity)ModEntities.BORYA.create((Level)this.minecraft.level, net.donila.friend.entity.EntityCreation.DIRECT_REQUEST));
            if (this.боря != null) {
                this.боря.eyes().кукла(this.кукла);
            }
        }
        if (this.боря != null) {
            this.боря.tickCount = (int)(Util.getMillis() / 50L);
            float тело = (float)(180.0 - this.взгляд.тело());
            float голова = (float)(180.0 - this.взгляд.голова());
            float наклон = (float)(-this.взгляд.наклон());
            this.боря.yBodyRot = this.боря.yBodyRotO = тело;
            this.боря.setYRot(тело);
            this.боря.yRotO = тело;
            this.боря.yHeadRot = this.боря.yHeadRotO = голова;
            this.боря.setXRot(наклон);
            this.боря.xRotO = наклон;
        }
        return this.боря;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void боря(GuiGraphicsExtractor g, Раскладка L, double рост) {
        BoryaEntity боря = this.свойБоря();
        if (боря == null || L.K() * рост * (double)this.s < 0.05) {
            return;
        }
        float K = (float)L.K();
        int x0 = Math.round((float)((double)((float)L.cx() - 13.0f * K) * this.f));
        int x1 = Math.round((float)((double)((float)L.cx() + 13.0f * K) * this.f));
        // 26.3 centres the entity's origin (its feet) in the picture-in-picture box, while 1.21.1
        // drawEntity placed the feet at the given y. Use a symmetric box so the feet land on footY.
        int y0 = Math.round((float)((double)((float)L.footY() - 20.0f * K) * this.f));
        int y1 = Math.round((float)((double)((float)L.footY() + 20.0f * K) * this.f));
        // 1.21.1 rendered Borya into a private render target and blitted it. 26.3 exposes the same
        // offscreen entity pass as a picture-in-picture render state, so the manual target, its
        // projection swap, mipmap setup and full-screen quad are one queued entity draw.
        EntityRenderState состояние = this.minecraft.getEntityRenderDispatcher().extractEntity(боря, 1.0f);
        // Vanilla previews clear the world-space shadow pieces and the outline so the picture-in-picture
        // pass draws only the entity, with its own shadow placed by the GUI renderer.
        состояние.shadowPieces.clear();
        состояние.outlineColor = 0;
        g.entity(состояние, (float)(16.0f * K * рост), new Vector3f(),
                new Quaternionf().rotateZ((float)Math.PI), new Quaternionf(), x0, y0, x1, y1);
    }

    void отпустить() {
        this.позади = false;
        this.removed();
    }

    public void removed() {
        if (this.позади) {
            return;
        }
        if (this.арт != null) {
            this.арт.close();
            this.арт = null;
        }
        this.живаяК = null;
        this.живаяТ = null;
        this.живаяКлюч = null;
        this.блески.clear();
        this.трещины.clear();
        this.трещиныКруга.clear();
        this.трещиныКлюч.clear();
        super.removed();
    }

    static {
        int i;
        КНОПКА = Identifier.withDefaultNamespace((String)"widget/button");
        КНОПКА_НАД = Identifier.withDefaultNamespace((String)"widget/button_highlighted");
        КНОПКА_НЕЛЬЗЯ = Identifier.withDefaultNamespace((String)"widget/button_disabled");
        ВИГЛ_ПОВОРОТ = Math.toRadians(6.0);
        ЗОЛОТОЙ_БЛЕСК = new float[]{1.25f, 1.05f, 0.5f};
        КОЛЬЦА = List.of(SkillsScreen.кольцо(0), SkillsScreen.кольцо(1), SkillsScreen.кольцо(2));
        ЗАМОК = Identifier.withDefaultNamespace((String)"container/cartography_table/locked");
        ОСКОЛКИ_ЗАМКА = new ArrayList<double[]>();
        ИСКРЫ_ЗАМКА = new ArrayList<double[]>();
        ЗАМОК_КЛЕТКИ = new String[]{".###.", "#####", "##.##", "#####", "#####", "#####", "#####"};
        FightScreen.Случай с = new FightScreen.Случай(12345.0);
        for (int j = 0; j < 7; ++j) {
            for (i = 0; i < 5; ++i) {
                if (ЗАМОК_КЛЕТКИ[j].charAt(i) != '#') continue;
                double xx = 2 * i;
                double y = 2 * j;
                double dx = xx + 1.0 - 5.0;
                double dy = y + 1.0 - 7.0;
                double дл = Math.hypot(dx, dy);
                double ск = 40.0 + 50.0 * с.next();
                дл = дл == 0.0 ? 1.0 : дл;
                ОСКОЛКИ_ЗАМКА.add(new double[]{xx, y, xx - 5.0, y - 7.0, dx / дл * ск + 25.0 + (с.next() - 0.5) * 30.0, dy / дл * ск * 0.5 - 90.0 - 60.0 * с.next()});
            }
        }
        int[] ЦВ = new int[]{-1, -7859, -3168};
        for (i = 0; i < 12; ++i) {
            double у = (-200.0 + 220.0 * ((double)i + с.next()) / 12.0) * Math.PI / 180.0;
            double ск = 55.0 + 50.0 * с.next();
            ИСКРЫ_ЗАМКА.add(new double[]{13.0 * Math.cos(у), 13.0 * Math.sin(у), Math.cos(у) * ск, Math.sin(у) * ск - 50.0 - 60.0 * с.next(), 520.0 + 240.0 * с.next(), с.next() < 0.7 ? 2.0 : 1.0, ЦВ[i % 3]});
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record Место(SkillBranches.Ветка ветка, int x, int y) {
    }

    @Environment(value=EnvType.CLIENT)
    private record Раскладка(double K, int cx, int footY, List<Место> места) {
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Круг {
        private final Set<Long> на = new HashSet<Long>();
        private final Map<Integer, int[]> ряды = new HashMap<Integer, int[]>();

        Круг(double ρ) {
            int y;
            for (int x = 0; x <= (y = (int)Math.round(Math.sqrt(Math.max(0.0, ρ * ρ - ((double)x + 0.5) * ((double)x + 0.5))) - 0.5)); ++x) {
                for (int[] ab : new int[][]{{x, y}, {y, x}}) {
                    this.точка(24 + ab[0], 24 + ab[1]);
                    this.точка(23 - ab[0], 24 + ab[1]);
                    this.точка(24 + ab[0], 23 - ab[1]);
                    this.точка(23 - ab[0], 23 - ab[1]);
                }
            }
        }

        private static long ключ(int x, int y) {
            return (long)x << 32 ^ (long)y & 0xFFFFFFFFL;
        }

        private void точка(int x, int y) {
            this.на.add(Круг.ключ(x, y));
            int[] r = this.ряды.computeIfAbsent(y, k -> new int[]{x, x});
            r[0] = Math.min(r[0], x);
            r[1] = Math.max(r[1], x);
        }

        boolean на(int x, int y) {
            return this.на.contains(Круг.ключ(x, y));
        }

        boolean внутри(int x, int y) {
            int[] r = this.ряды.get(y);
            return r != null && x > r[0] && x < r[1] && !this.на(x, y);
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record Точка(int x, int y, float доля, boolean край) {
    }
}
