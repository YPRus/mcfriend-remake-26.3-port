/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Foe;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={NearestAttackableTargetGoal.class})
public abstract class MobTargetsBorya
extends TargetGoal
implements Enemies.Цель {
    @Shadow
    @Final
    protected Class<?> targetType;
    @Shadow
    protected LivingEntity target;
    @Shadow
    @Final
    protected TargetingConditions targetConditions;

    private MobTargetsBorya(Mob mob, boolean mustSee) {
        super(mob, mustSee);
    }

    @Shadow
    protected abstract AABB getTargetSearchArea(double var1);

    @Inject(method={"findTarget"}, at={@At(value="TAIL")})
    private void mcfriend$иБорю(CallbackInfo info) {
        if (!this.mcfriend$наИгрока() || this.mob.level().isClientSide()) {
            return;
        }
        List<BoryaEntity> бори = this.mob.level().getEntitiesOfClass(BoryaEntity.class, this.getTargetSearchArea(this.getFollowDistance()), боря -> Foe.прячетсяЗа(боря) == null);
        if (бори.isEmpty()) {
            return;
        }
        double x = this.mob.getX();
        double y = this.mob.getEyeY();
        double z = this.mob.getZ();
        BoryaEntity боря2 = Enemies.ближайший(this.mob.level(), бори, this.targetConditions, (LivingEntity)(Object)this.mob, x, y, z);
        if (боря2 != null && (this.target == null || боря2.distanceToSqr(x, y, z) < this.target.distanceToSqr(x, y, z))) {
            this.target = боря2;
        }
    }

    @Override
    public boolean mcfriend$наИгрока() {
        return this.targetType == Player.class || this.targetType == ServerPlayer.class;
    }

    @Override
    public TargetingConditions mcfriend$условия() {
        return this.targetConditions;
    }
}