package com.eclipsia;

import com.eclipsia.registry.ModBlocks;
import com.eclipsia.registry.ModEntities;
import com.eclipsia.registry.ModItems;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

/** Eclipsia: Reino do Eclipse - classe principal do mod. */
@Mod(Eclipsia.MODID)
public class Eclipsia {
    public static final String MODID = "eclipsia";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** Chave da dimensão "Eclipse" (definida em data/eclipsia/dimension/eclipse.json). */
    public static final ResourceKey<Level> ECLIPSE =
            ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(MODID, "eclipse"));

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("eclipsia",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.eclipsia"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> ModItems.ECLIPSE_ASTROLABE.get().getDefaultInstance())
                    .displayItems((params, output) -> ModItems.ITEMS.getEntries().forEach(h -> output.accept(h.get())))
                    .build());

    public Eclipsia(IEventBus modBus) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        TABS.register(modBus);
    }

    /** Executa um comando como o servidor (robusto contra mudanças de API de spawn/som). */
    public static void run(ServerLevel level, String command) {
        MinecraftServer server = level.getServer();
        CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput().withLevel(level);
        server.getCommands().performPrefixedCommand(source, command);
    }
}
