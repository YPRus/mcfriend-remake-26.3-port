package net.donila.friend.client;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** Values used by Borya's model and animation player after entity state extraction. */
final class BoryaRenderState extends AvatarRenderState {
    net.minecraft.world.entity.LivingEntity faceEntity;
    boolean showingItem;
    boolean offhandDisplayItem;
    boolean sleeping;
    boolean swimming;
    boolean grounded;
    boolean mainHandSword;
    boolean mainHandTool;
    boolean mainHandEmpty;
    float handSwingProgress;
    float partialTick;
    java.util.List<net.minecraft.util.FormattedCharSequence> bubbleLines = java.util.List.of();
}
