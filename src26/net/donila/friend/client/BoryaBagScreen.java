/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.client.gui.GuiText;
import net.donila.friend.entity.BoryaBag;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

@Environment(value=EnvType.CLIENT)
public final class BoryaBagScreen
extends AbstractContainerScreen<BoryaBag> {
    private static final Identifier СУНДУК = Identifier.withDefaultNamespace((String)"textures/gui/container/generic_54.png");
    private static final String ПОДПИСЬ = "в руке";
    private static final String БРОНЯ = "броня";
    private static final int ВЛЕВО = 12;
    private static final int ВВЕРХ = 18;
    private static final int ВПРАВО = 28;
    private static final int ВНИЗ = 107;

    public BoryaBagScreen(BoryaBag menu, Inventory твой, Component title) {
        super(menu, твой, title, 176, 204);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
    }

    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        int рядов = 5;
        context.blit(RenderPipelines.GUI_TEXTURED, СУНДУК, x, y, 0, 0, this.imageWidth, рядов * 18 + 17, 256, 256);
        context.blit(RenderPipelines.GUI_TEXTURED, СУНДУК, x, y + рядов * 18 + 17, 0, 126, this.imageWidth, 96, 256, 256);
        context.fill(x + 7 + 144, y + 17 + 54, x + 7 + 162, y + 17 + 72, -3750202);
        int sx = x + -30;
        int sy = y + 18;
        int л = sx - 12;
        int в = sy - 18;
        int п = sx + 28;
        int н = sy + 107;
        context.fill(л, в, п, н, -16777216);
        context.fill(л + 1, в + 1, п - 1, н - 1, -3750202);
        context.fill(л + 1, в + 1, п - 2, в + 2, -1);
        context.fill(л + 1, в + 1, л + 2, н - 2, -1);
        context.fill(л + 2, н - 2, п - 1, н - 1, -11184811);
        context.fill(п - 2, в + 2, п - 1, н - 1, -11184811);
        context.blit(RenderPipelines.GUI_TEXTURED, СУНДУК, sx - 1, sy - 1, 7, 17, 18, 18, 256, 256);
        for (int i = 0; i < 4; ++i) {
            context.blit(RenderPipelines.GUI_TEXTURED, СУНДУК, sx - 1, y + 48 + i * 18 - 1, 7, 17, 18, 18, 256, 256);
        }
    }

    protected void extractLabels(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        super.extractLabels(context, mouseX, mouseY);
        int ширина = this.font.width(net.donila.friend.talk.Язык.т(ПОДПИСЬ));
        GuiText.text(context, this.font, net.donila.friend.talk.Язык.т(ПОДПИСЬ), -22 - ширина / 2, 7, -12566464, false);
        ширина = this.font.width(net.donila.friend.talk.Язык.т(БРОНЯ));
        GuiText.text(context, this.font, net.donila.friend.talk.Язык.т(БРОНЯ), -22 - ширина / 2, 38, -12566464, false);
    }

    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
        int sx = left + -30;
        int sy = top + 18;
        boolean наПлашке = mouseX >= (double)(sx - 12) && mouseX < (double)(sx + 28) && mouseY >= (double)(sy - 18) && mouseY < (double)(sy + 107);
        return !наПлашке && super.hasClickedOutside(mouseX, mouseY, left, top);
    }
}

