package net.donila.friend.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

/**
 * 26.3 убрал {@code FoodProperties#effects()}: наложенные едой зелья теперь живут в компоненте
 * {@code DataComponents.CONSUMABLE} как {@code ApplyStatusEffectsConsumeEffect}. Этот метод
 * повторяет старую проверку «в еде есть хоть один не полезный эффект».
 */
public final class FoodEffects {
    private FoodEffects() {}

    public static boolean вредит(ItemStack stack) {
        Consumable потребление = (Consumable)stack.get(DataComponents.CONSUMABLE);
        if (потребление == null) {
            return false;
        }
        for (ConsumeEffect эффект : потребление.onConsumeEffects()) {
            if (!(эффект instanceof ApplyStatusEffectsConsumeEffect)) continue;
            for (MobEffectInstance инстанс : ((ApplyStatusEffectsConsumeEffect)эффект).effects()) {
                if (!инстанс.getEffect().value().isBeneficial()) {
                    return true;
                }
            }
        }
        return false;
    }
}