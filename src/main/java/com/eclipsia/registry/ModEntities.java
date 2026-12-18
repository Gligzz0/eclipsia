package com.eclipsia.registry;

import com.eclipsia.Eclipsia;
import com.eclipsia.entity.BlackSun;
import com.eclipsia.entity.LunarJelly;
import com.eclipsia.entity.ShadowStalker;
import com.eclipsia.entity.ShellBeetle;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, Eclipsia.MODID);

    private static ResourceKey<EntityType<?>> key(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Eclipsia.MODID, name));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<LunarJelly>> LUNAR_JELLY = ENTITIES.register("lunar_jelly",
            () -> EntityType.Builder.of(LunarJelly::new, MobCategory.MONSTER).sized(1.0f, 1.0f).clientTrackingRange(8).build(key("lunar_jelly")));

    public static final DeferredHolder<EntityType<?>, EntityType<ShadowStalker>> SHADOW_STALKER = ENTITIES.register("shadow_stalker",
            () -> EntityType.Builder.of(ShadowStalker::new, MobCategory.MONSTER).sized(0.6f, 2.2f).clientTrackingRange(10).build(key("shadow_stalker")));

    public static final DeferredHolder<EntityType<?>, EntityType<ShellBeetle>> SHELL_BEETLE = ENTITIES.register("shell_beetle",
            () -> EntityType.Builder.of(ShellBeetle::new, MobCategory.MONSTER).sized(1.5f, 1.1f).clientTrackingRange(8).build(key("shell_beetle")));

    public static final DeferredHolder<EntityType<?>, EntityType<BlackSun>> BLACK_SUN = ENTITIES.register("black_sun",
            () -> EntityType.Builder.of(BlackSun::new, MobCategory.MONSTER).sized(3.0f, 3.0f).fireImmune().clientTrackingRange(16).build(key("black_sun")));
}
