/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.client.gui.GuiText;
import java.util.List;
import java.util.Objects;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Отметка;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.server.MinecraftServer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Component;

@Environment(value=EnvType.CLIENT)
public final class MarkScreen
extends Screen {
    private static final int ШИРИНА = 360;
    private static final int ВЫСОТА = 80;
    private final int номер;
    private MultiLineEditBox поле;
    private String набрано = "";

    private MarkScreen(int номер) {
        super((Component)Component.translatable((String)"mcfriend.mark.title"));
        this.номер = номер;
    }

    public static void открыть(Minecraft игра) {
        int номер = Отметка.следующая();
        McFriend.LOGGER.info("ОТМЕТКА {} | ==== нажал клавишу, {} FPS ====", номер, игра.getFps());
        IntegratedServer сервер = игра.getSingleplayerServer();
        if (сервер != null) {
            сервер.execute(() -> Отметка.снимок((MinecraftServer)сервер, номер));
        }
        игра.gui.setScreen(new MarkScreen(номер));
    }

    protected void init() {
        if (this.поле != null) {
            this.набрано = this.поле.getValue();
        }
        int ширина = Math.min(360, this.width - 40);
        int слева = (this.width - ширина) / 2;
        int сверху = this.height / 2 - 40;
        this.поле = MultiLineEditBox.builder().setX(слева).setY(сверху).setPlaceholder(Component.empty()).build(this.font, ширина, 80, this.title);
        this.поле.setCharacterLimit(2000);
        this.поле.setValue(this.набрано);
        this.addRenderableWidget(this.поле);
        this.setInitialFocus(this.поле);
        this.addRenderableWidget(Button.builder(Component.translatable("mcfriend.mark.save"), кнопка -> this.onClose()).bounds(this.width / 2 - 60, сверху + 80 + 8, 120, 20).build());
    }

    public boolean keyPressed(KeyEvent event) {
        if ((event.key() == 257 || event.key() == 335) && !this.minecraft.hasShiftDown()) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    public void onClose() {
        Отметка.текст(this.номер, this.поле.getValue());
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.sendSystemMessage(Component.translatable("mcfriend.mark.saved", this.номер));
        }
        super.onClose();
    }

    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        int сверху = this.поле.getY();
        List<FormattedCharSequence> строки = this.font.split((FormattedText)Component.translatable((String)"mcfriend.mark.hint"), Math.min(360, this.width - 40));
        int n = строки.size();
        Objects.requireNonNull(this.font);
        int где = сверху - 8 - n * (9 + 1);
        int n2 = this.width / 2;
        Objects.requireNonNull(this.font);
        GuiText.centered(context, this.font, this.title, n2, где - 9 - 6, 0xFFFFFF);
        for (FormattedCharSequence строка : строки) {
            GuiText.centered(context, this.font, строка, this.width / 2, где, 0xC0C0C0);
            Objects.requireNonNull(this.font);
            где += 9 + 1;
        }
    }
}

