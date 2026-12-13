package net.donila.friend.client;

import net.donila.friend.client.gui.GuiText;
import net.donila.friend.entity.ЗаказДобычиМеню;
import net.donila.friend.net.ЗаказДобычиПакет;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

@Environment(value = EnvType.CLIENT)
public final class ЗаказДобычиScreen extends AbstractContainerScreen<ЗаказДобычиМеню> {
    private static final int ШИРИНА = 176;
    private static final int ВЫСОТА = 190;
    private EditBox блокПоле;
    private EditBox число;
    private String изСлота = "";

    public ЗаказДобычиScreen(ЗаказДобычиМеню меню, Inventory твой, Component title) {
        super(меню, твой, title, ШИРИНА, ВЫСОТА);
        this.inventoryLabelY = ВЫСОТА - 94;
    }

    @Override
    public void init() {
        super.init();
        this.блокПоле = new EditBox(this.font, this.leftPos + 8, this.topPos + 20, 64, 16, Component.literal(net.donila.friend.talk.Язык.т("блок")));
        this.блокПоле.setMaxLength(48);
        this.блокПоле.setValue("stone");
        this.addRenderableWidget(this.блокПоле);
        this.число = new EditBox(this.font, this.leftPos + 8, this.topPos + 45, 60, 16, Component.literal(net.donila.friend.talk.Язык.т("количество")));
        this.число.setMaxLength(4);
        this.число.setValue("64");
        this.addRenderableWidget(this.число);
        this.изСлота = "";
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        context.fill(this.leftPos, this.topPos, this.leftPos + ШИРИНА, this.topPos + ВЫСОТА, 0xC8101010);
        context.outline(this.leftPos, this.topPos, ШИРИНА, ВЫСОТА, 0xFFB89040);
        // Раньше фон рисовался простой заливкой, поэтому слот-образец был
        // невидим до наведения. Теперь у каждого слота есть ванильная рамка.
        Identifier слот = Identifier.withDefaultNamespace("container/slot");
        for (Slot с : this.menu.slots) {
            context.blitSprite(RenderPipelines.GUI_TEXTURED, слот, this.leftPos + с.x - 1, this.topPos + с.y - 1, 18, 18);
        }
        GuiText.text(context, this.font, Component.literal(net.donila.friend.talk.Язык.т("Образец")), this.leftPos + 128, this.topPos + 24, 0xAAAAAA);
        // Кнопки раньше были только в mouseClicked — на экране их не было
        // видно вообще. Рисуем обычные прямоугольники с подписями.
        ЗаказДобычиScreen.кнопка(context, this.font, this.leftPos + 8, this.topPos + 70, 72, net.donila.friend.talk.Язык.т("Начать"), mouseX, mouseY);
        ЗаказДобычиScreen.кнопка(context, this.font, this.leftPos + 92, this.topPos + 70, 72, net.donila.friend.talk.Язык.т("Отмена"), mouseX, mouseY);
    }

    private static void кнопка(GuiGraphicsExtractor context, net.minecraft.client.gui.Font шрифт, int x, int y, int ш, String текст, int мышьX, int мышьY) {
        boolean над = мышьX >= x && мышьX < x + ш && мышьY >= y && мышьY < y + 20;
        context.fill(x, y, x + ш, y + 20, над ? 0xFF5A4A28 : 0xFF3A3020);
        context.outline(x, y, ш, 20, 0xFFB89040);
        GuiText.centered(context, шрифт, Component.literal(текст), x + ш / 2, y + 6, над ? 0xFFFFA0 : 0xFFFFFF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        // Блок из слота перезаписывает поле только когда слот реально изменился.
        if (this.menu.естьОбразец() && !this.menu.блок().equals(this.изСлота)) {
            this.изСлота = this.menu.блок();
            this.блокПоле.setValue(this.изСлота);
        }
        super.extractRenderState(context, mouseX, mouseY, delta);
        GuiText.text(context, this.font, Component.literal(net.donila.friend.talk.Язык.т("Блок: имя или образец в слот")), this.leftPos + 8, this.topPos + 7, 0xFFFFFF);
        GuiText.text(context, this.font, Component.literal(net.donila.friend.talk.Язык.т("Штук (1-128), радиус 48")), this.leftPos + 8, this.topPos + 38, 0xAAAAAA);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int kx = this.leftPos + 8;
        int ky = this.topPos + 70;
        int kx2 = this.leftPos + 92;
        if (mouseX >= kx && mouseX < kx + 72 && mouseY >= ky && mouseY < ky + 20) {
            // Если в слоте лежит образец, он важнее текстового поля: игрок
            // мог не успеть увидеть, как поле перезаписалось.
            String блок = this.menu.естьОбразец() ? this.menu.блок() : this.блокПоле.getValue().trim();
            if (блок.isEmpty()) {
                блок = "stone";
            }
            int n;
            try {
                n = Integer.parseInt(this.число.getValue().trim());
            }
            catch (NumberFormatException fault) {
                n = 64;
            }
            ClientPlayNetworking.send(new ЗаказДобычиПакет(блок, Math.max(1, Math.min(128, n)), false));
            this.onClose();
            return true;
        }
        if (mouseX >= kx2 && mouseX < kx2 + 72 && mouseY >= ky && mouseY < ky + 20) {
            ClientPlayNetworking.send(new ЗаказДобычиПакет("", 0, true));
            this.onClose();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
