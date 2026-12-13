/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;

@Environment(value=EnvType.CLIENT)
final class BoryaModel
extends PlayerModel {
    private static final float РУКА_ВПЕРЁД = -0.8f;
    private float доляКадра;

    BoryaModel(ModelPart корень) {
        super(корень, true);
    }

    public void setupAnim(AvatarRenderState renderState) {
        BoryaRenderState who = (BoryaRenderState) renderState;
        // Анимации добавляют смещения к pivot, поэтому перед каждым кадром
        // возвращаем части к базовой позе — иначе покачивание накапливалось бы.
        for (ModelPart часть : List.of(this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg)) {
            часть.resetPose();
        }
        super.setupAnim(who);
        if (who.sleeping) {
            for (ModelPart часть : List.of(this.rightArm, this.leftArm, this.rightLeg, this.leftLeg)) {
                часть.xRot = 0.0f;
                часть.yRot = 0.0f;
                часть.zRot = 0.0f;
            }
            return;
        }
        if (who.showingItem || who.offhandDisplayItem) {
            this.leftArm.xRot = -0.8f;
            this.leftArm.yRot = 0.0f;
            this.leftArm.zRot = 0.0f;
        }
        // Анимации из Blockbench/Bedrock: idle, walk, attack, mine.
        BoryaAnim.применить(this, who);
    }
}
