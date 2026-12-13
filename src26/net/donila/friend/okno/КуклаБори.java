/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.Objects;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.donila.friend.animation.SwingOverrideAccess;
import net.donila.friend.okno.ОкноБориФигура;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class КуклаБори
extends BoryaEntity {
    private float плавает;
    private float плавалО;
    private boolean вВоде;
    private Direction кровать;
    private boolean приняла;

    public КуклаБори(Level мир) {
        super((EntityType<? extends BoryaEntity>)ModEntities.BORYA, мир);
    }

    public void принять(ОкноБориФигура ф) {
        for (int i = 0; i < ОкноБориФигура.МЕСТА.size() && i < ф.вещи().size(); ++i) {
            EquipmentSlot место = ОкноБориФигура.МЕСТА.get(i);
            ItemStack пришла = ф.вещи().get(i);
            if (ItemStack.matches((ItemStack)this.getItemBySlot(место), (ItemStack)пришла)) continue;
            this.setItemSlot(место, пришла.copy());
        }
        SynchedEntityData.DataItem<?>[] мои = ((SynchedEntityDataAccess)this.getEntityData()).mcfriend$все();
        ArrayList новые = new ArrayList();
        for (SynchedEntityData.DataValue<?> ч : ф.числа()) {
            SynchedEntityData.DataItem<?> моё = ч.id() >= 0 && ч.id() < мои.length ? мои[ч.id()] : null;
            if (моё == null || моё.getAccessor().serializer() != ч.serializer() || КуклаБори.равны(моё.getValue(), ч.value())) continue;
            новые.add(ч);
        }
        if (!новые.isEmpty()) {
            this.getEntityData().assignValues(новые);
        }
        if (this.приняла) {
            this.xo = this.getX();
            this.yo = this.getY();
            this.zo = this.getZ();
        } else {
            this.xo = ф.x();
            this.yo = ф.y();
            this.zo = ф.z();
        }
        this.setPos(ф.x(), ф.y(), ф.z());
        this.yRotO = this.приняла ? this.getYRot() : ф.поворот();
        this.xRotO = this.приняла ? this.getXRot() : ф.наклон();
        this.yBodyRotO = this.приняла ? this.yBodyRot : ф.тело();
        this.yHeadRotO = this.приняла ? this.yHeadRot : ф.голова();
        this.setYRot(ф.поворот());
        this.setXRot(ф.наклон());
        this.yBodyRot = ф.тело();
        this.yHeadRot = ф.голова();
        this.calculateEntityAnimation(false);
        if (this.приняла && ф.боль() > this.hurtTime) {
            this.walkAnimation.setSpeed(1.5f);
        }
        ((SwingOverrideAccess)this).mcfriend$swingOverride(ф.замах());
        this.setLivingEntityFlag(1, ф.тянет() > 0);
        this.setLivingEntityFlag(2, !ф.правой());
        this.useItem = ф.тянет() > 0 && ф.вещи().size() > 1 ? ф.вещи().get(ф.правой() ? 0 : 1) : ItemStack.EMPTY;
        this.hurtTime = ф.боль();
        this.deathTime = ф.смерть();
        this.плавалО = this.приняла ? this.плавает : ф.плавает();
        this.плавает = ф.плавает();
        this.вВоде = ф.вВоде();
        this.useItemRemaining = ф.тянет();
        this.кровать = ф.кровать() >= 0 ? Direction.from2DDataValue((int)ф.кровать()) : null;
        this.tickCount = ф.тик();
        this.приняла = true;
        if (this.level().isClientSide()) {
            this.eyes().tick();
        }
    }

    private static boolean равны(Object было, Object пришло) {
        if (было instanceof ItemStack) {
            ItemStack а = (ItemStack)было;
            if (пришло instanceof ItemStack) {
                ItemStack б = (ItemStack)пришло;
                return ItemStack.matches((ItemStack)а, (ItemStack)б);
            }
        }
        return Objects.equals(было, пришло);
    }

    public float getSwimAmount(float tickDelta) {
        return Mth.lerp((float)tickDelta, (float)this.плавалО, (float)this.плавает);
    }

    public boolean isTouchingWater() {
        return this.вВоде;
    }

    @Override
    public Direction getSleepingDirection() {
        return this.кровать;
    }
}

