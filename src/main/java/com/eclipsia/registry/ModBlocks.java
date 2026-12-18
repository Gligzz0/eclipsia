package com.eclipsia.registry;

import com.eclipsia.Eclipsia;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Eclipsia.MODID);

    public static final DeferredBlock<Block> UMBRAL_STONE = BLOCKS.registerSimpleBlock("umbral_stone",
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(2.5f, 7.0f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<Block> UMBRAL_BRICKS = BLOCKS.registerSimpleBlock("umbral_bricks",
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(2.5f, 7.0f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_BRICKS));
    public static final DeferredBlock<Block> LUNAR_STONE = BLOCKS.registerSimpleBlock("lunar_stone",
            p -> p.mapColor(MapColor.SNOW).strength(2.0f, 6.0f).requiresCorrectToolForDrops().sound(SoundType.CALCITE));
    public static final DeferredBlock<Block> LUNARITE_ORE = BLOCKS.registerSimpleBlock("lunarite_ore",
            p -> p.mapColor(MapColor.COLOR_PURPLE).strength(3.5f, 4.0f).requiresCorrectToolForDrops().sound(SoundType.AMETHYST).lightLevel(s -> 4));
    public static final DeferredBlock<Block> LUNARITE_BLOCK = BLOCKS.registerSimpleBlock("lunarite_block",
            p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(5.0f, 8.0f).requiresCorrectToolForDrops().sound(SoundType.AMETHYST).lightLevel(s -> 7));
    public static final DeferredBlock<Block> MOON_LANTERN = BLOCKS.registerSimpleBlock("moon_lantern",
            p -> p.mapColor(MapColor.SNOW).strength(1.0f, 1.0f).sound(SoundType.GLASS).lightLevel(s -> 15));
}
