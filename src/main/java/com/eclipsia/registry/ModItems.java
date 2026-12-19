package com.eclipsia.registry;

import java.util.EnumMap;
import java.util.List;

import com.eclipsia.Eclipsia;
import com.eclipsia.item.AstrolabeItem;
import com.eclipsia.item.ModFoodItem;
import com.eclipsia.item.SigilItem;
import com.eclipsia.item.StolenSunItem;
import net.minecraft.util.Util;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Eclipsia.MODID);

    // ---------- materiais ----------
    public static final TagKey<Item> LUNARITE_REPAIR =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Eclipsia.MODID, "lunarite_repair"));

    public static final ToolMaterial LUNARITE_TOOLS =
            new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1800, 9.0F, 3.5F, 18, LUNARITE_REPAIR);

    public static final ResourceKey<EquipmentAsset> LUNARITE_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(Eclipsia.MODID, "lunarite"));

    public static final ArmorMaterial LUNARITE_ARMOR = new ArmorMaterial(38, Util.make(new EnumMap<>(ArmorType.class), map -> {
        map.put(ArmorType.BOOTS, 3);
        map.put(ArmorType.LEGGINGS, 6);
        map.put(ArmorType.CHESTPLATE, 8);
        map.put(ArmorType.HELMET, 3);
        map.put(ArmorType.BODY, 11);
    }), 20, SoundEvents.ARMOR_EQUIP_DIAMOND, 3.0F, 0.1F, LUNARITE_REPAIR, LUNARITE_ASSET);

    // ---------- itens simples (materiais) ----------
    public static final DeferredItem<Item> LUNARITE_SHARD = ITEMS.registerItem("lunarite_shard", Item::new);
    public static final DeferredItem<Item> MOON_TEAR = ITEMS.registerItem("moon_tear", Item::new);
    public static final DeferredItem<Item> UMBRAL_THREAD = ITEMS.registerItem("umbral_thread", Item::new);
    public static final DeferredItem<Item> BEETLE_SHELL = ITEMS.registerItem("beetle_shell", Item::new);
    public static final DeferredItem<Item> BLACK_SUN_CORE = ITEMS.registerItem("black_sun_core",
            p -> new Item(p.rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));

    // ---------- ferramentas e armas ----------
    public static final DeferredItem<Item> LUNARITE_SWORD = ITEMS.registerItem("lunarite_sword",
            p -> new Item(p.sword(LUNARITE_TOOLS, 3.0F, -2.4F)));
    public static final DeferredItem<Item> LUNARITE_PICKAXE = ITEMS.registerItem("lunarite_pickaxe",
            p -> new Item(p.pickaxe(LUNARITE_TOOLS, 1.0F, -2.8F)));
    public static final DeferredItem<Item> UMBRAL_SCYTHE = ITEMS.registerItem("umbral_scythe",
            p -> new Item(p.sword(LUNARITE_TOOLS, 5.0F, -2.8F).rarity(Rarity.RARE)
                    .component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("item.eclipsia.umbral_scythe.lore"))))));

    // ---------- armadura ----------
    public static final DeferredItem<Item> LUNARITE_HELMET = ITEMS.registerItem("lunarite_helmet",
            p -> new Item(p.humanoidArmor(LUNARITE_ARMOR, ArmorType.HELMET)));
    public static final DeferredItem<Item> LUNARITE_CHESTPLATE = ITEMS.registerItem("lunarite_chestplate",
            p -> new Item(p.humanoidArmor(LUNARITE_ARMOR, ArmorType.CHESTPLATE)));
    public static final DeferredItem<Item> LUNARITE_LEGGINGS = ITEMS.registerItem("lunarite_leggings",
            p -> new Item(p.humanoidArmor(LUNARITE_ARMOR, ArmorType.LEGGINGS)));
    public static final DeferredItem<Item> LUNARITE_BOOTS = ITEMS.registerItem("lunarite_boots",
            p -> new Item(p.humanoidArmor(LUNARITE_ARMOR, ArmorType.BOOTS)));

    // ---------- comidas ----------
    public static final DeferredItem<Item> MOON_CAKE = ITEMS.registerItem("moon_cake",
            p -> new ModFoodItem(p.food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.8f).alwaysEdible().build()),
                    new MobEffectInstance(MobEffects.NIGHT_VISION, 1800, 0), new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0)));
    public static final DeferredItem<Item> UMBRAL_JERKY = ITEMS.registerItem("umbral_jerky",
            p -> new ModFoodItem(p.food(new FoodProperties.Builder().nutrition(6).saturationModifier(1.0f).build()),
                    new MobEffectInstance(MobEffects.STRENGTH, 600, 0), new MobEffectInstance(MobEffects.DARKNESS, 80, 0)));
    public static final DeferredItem<Item> JELLY_CANDY = ITEMS.registerItem("jelly_candy",
            p -> new ModFoodItem(p.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4f).alwaysEdible().build()),
                    new MobEffectInstance(MobEffects.LEVITATION, 60, 0), new MobEffectInstance(MobEffects.REGENERATION, 160, 1)));

    // ---------- itens especiais ----------
    public static final DeferredItem<Item> ECLIPSE_ASTROLABE = ITEMS.registerItem("eclipse_astrolabe",
            p -> new AstrolabeItem(p.stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> BLACK_SUN_SIGIL = ITEMS.registerItem("black_sun_sigil",
            p -> new SigilItem(p.rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final DeferredItem<Item> STOLEN_SUN = ITEMS.registerItem("stolen_sun",
            p -> new StolenSunItem(p.stacksTo(1).rarity(Rarity.EPIC).fireResistant()
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .component(DataComponents.LORE, new ItemLore(List.of(
                            Component.translatable("item.eclipsia.stolen_sun.lore1"),
                            Component.translatable("item.eclipsia.stolen_sun.lore2"))))));

    // ---------- ovos de invocação ----------
    public static final DeferredItem<Item> LUNAR_JELLY_SPAWN_EGG = ITEMS.registerItem("lunar_jelly_spawn_egg",
            p -> new SpawnEggItem(p.spawns(ModEntities.LUNAR_JELLY.get())));
    public static final DeferredItem<Item> SHADOW_STALKER_SPAWN_EGG = ITEMS.registerItem("shadow_stalker_spawn_egg",
            p -> new SpawnEggItem(p.spawns(ModEntities.SHADOW_STALKER.get())));
    public static final DeferredItem<Item> SHELL_BEETLE_SPAWN_EGG = ITEMS.registerItem("shell_beetle_spawn_egg",
            p -> new SpawnEggItem(p.spawns(ModEntities.SHELL_BEETLE.get())));
    public static final DeferredItem<Item> BLACK_SUN_SPAWN_EGG = ITEMS.registerItem("black_sun_spawn_egg",
            p -> new SpawnEggItem(p.spawns(ModEntities.BLACK_SUN.get())));

    // ---------- itens de bloco ----------
    public static final DeferredItem<BlockItem> UMBRAL_STONE = ITEMS.registerSimpleBlockItem("umbral_stone", ModBlocks.UMBRAL_STONE);
    public static final DeferredItem<BlockItem> UMBRAL_BRICKS = ITEMS.registerSimpleBlockItem("umbral_bricks", ModBlocks.UMBRAL_BRICKS);
    public static final DeferredItem<BlockItem> LUNAR_STONE = ITEMS.registerSimpleBlockItem("lunar_stone", ModBlocks.LUNAR_STONE);
    public static final DeferredItem<BlockItem> LUNARITE_ORE = ITEMS.registerSimpleBlockItem("lunarite_ore", ModBlocks.LUNARITE_ORE);
    public static final DeferredItem<BlockItem> LUNARITE_BLOCK = ITEMS.registerSimpleBlockItem("lunarite_block", ModBlocks.LUNARITE_BLOCK);
    public static final DeferredItem<BlockItem> MOON_LANTERN = ITEMS.registerSimpleBlockItem("moon_lantern", ModBlocks.MOON_LANTERN);
}
