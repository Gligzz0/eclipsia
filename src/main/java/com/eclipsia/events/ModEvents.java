package com.eclipsia.events;

import com.eclipsia.Eclipsia;
import com.eclipsia.entity.BlackSun;
import com.eclipsia.entity.LunarJelly;
import com.eclipsia.entity.ShadowStalker;
import com.eclipsia.entity.ShellBeetle;
import com.eclipsia.registry.ModEntities;
import com.eclipsia.registry.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Eclipsia.MODID)
public class ModEvents {

    // ---------- atributos e spawn ----------
    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.LUNAR_JELLY.get(), LunarJelly.createAttributes().build());
        event.put(ModEntities.SHADOW_STALKER.get(), ShadowStalker.createAttributes().build());
        event.put(ModEntities.SHELL_BEETLE.get(), ShellBeetle.createAttributes().build());
        event.put(ModEntities.BLACK_SUN.get(), BlackSun.createAttributes().build());
    }

    @SubscribeEvent
    public static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.LUNAR_JELLY.get(), SpawnPlacementTypes.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkAnyLightMonsterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.OR);
        event.register(ModEntities.SHADOW_STALKER.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkAnyLightMonsterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.OR);
        event.register(ModEntities.SHELL_BEETLE.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkAnyLightMonsterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.OR);
    }

    // ---------- mecânicas de dano ----------
    @SubscribeEvent
    public static void damagePre(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        if (victim instanceof BlackSun) {
            // limite de dano por golpe: impede derrotar o chefe com um único ataque
            if (event.getNewDamage() > 30.0f) event.setNewDamage(30.0f);
        } else if (victim instanceof ShellBeetle) {
            Entity src = event.getSource().getDirectEntity();
            if (src != null) {
                Vec3 toSrc = src.position().subtract(victim.position());
                if (toSrc.lengthSqr() > 1.0E-6 && victim.getLookAngle().dot(toSrc.normalize()) > 0.3) {
                    event.setNewDamage(event.getNewDamage() * 0.15f); // carapaça frontal
                }
            }
        }
    }

    @SubscribeEvent
    public static void damagePost(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof ShadowStalker) {
            victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
        } else if (attacker instanceof BlackSun) {
            victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
        } else if (attacker instanceof LivingEntity a && a.getMainHandItem().is(ModItems.UMBRAL_SCYTHE.get())) {
            a.heal(1.5f); // Foice Umbral: rouba vida
        }
    }

    // ---------- bônus do conjunto de armadura de Lunarita ----------
    @SubscribeEvent
    public static void playerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide() || p.tickCount % 40 != 0) return;
        if (p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.LUNARITE_HELMET.get())
                && p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.LUNARITE_CHESTPLATE.get())
                && p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.LUNARITE_LEGGINGS.get())
                && p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.LUNARITE_BOOTS.get())) {
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
            p.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 60, 0, true, false));
        }
    }
}
