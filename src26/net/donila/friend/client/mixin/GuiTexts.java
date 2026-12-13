/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(value=EnvType.CLIENT)
@Mixin(value={Hud.class})
public interface GuiTexts {
    @Accessor(value="toolHighlightTimer")
    public int mcfriend$таймерИмени();

    @Accessor(value="lastToolHighlight")
    public ItemStack mcfriend$предметИмени();

    @Accessor(value="overlayMessageTime")
    public int mcfriend$таймерСтроки();
}

