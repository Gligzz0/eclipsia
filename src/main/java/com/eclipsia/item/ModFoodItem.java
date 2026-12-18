package com.eclipsia.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Comida que aplica efeitos ao ser consumida. */
public class ModFoodItem extends Item {
    private final MobEffectInstance[] effects;

    public ModFoodItem(Properties properties, MobEffectInstance... effects) {
        super(properties);
        this.effects = effects;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            for (MobEffectInstance e : effects) {
                entity.addEffect(new MobEffectInstance(e));
            }
        }
        return result;
    }
}
