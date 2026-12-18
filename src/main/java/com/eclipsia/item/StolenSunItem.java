package com.eclipsia.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * Sol de Bolso Roubado: surrupiado do chefe Sol Negro.
 * Queima monstros por perto, dá velocidade e regeneração... mas às vezes o sol dá um tapa em você.
 */
public class StolenSunItem extends Item {
    public StolenSunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel sl) {
            for (Monster m : sl.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(16))) {
                m.igniteForSeconds(8.0F);
                m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
            }
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            sl.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 60, 2.5, 1.0, 2.5, 0.05);

            if (sl.getRandom().nextInt(6) == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 2));
                player.displayClientMessage(Component.translatable("msg.eclipsia.stolen_sun.slap"), true);
            } else {
                player.displayClientMessage(Component.translatable("msg.eclipsia.stolen_sun.use"), true);
            }
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 600);
        }
        return InteractionResult.SUCCESS;
    }
}
