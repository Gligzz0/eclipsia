package com.eclipsia.item;

import com.eclipsia.Eclipsia;
import com.eclipsia.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/** Astrolábio do Eclipse: viaja entre o mundo comum e a dimensão Eclipse. */
public class AstrolabeItem extends Item {
    public AstrolabeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel from) || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }
        boolean insideEclipse = from.dimension().equals(Eclipsia.ECLIPSE);
        ServerLevel dest = from.getServer().getLevel(insideEclipse ? Level.OVERWORLD : Eclipsia.ECLIPSE);
        if (dest == null) {
            sp.displayClientMessage(Component.translatable("msg.eclipsia.astrolabe.fail"), true);
            return InteractionResult.FAIL;
        }

        int x = sp.getBlockX();
        int z = sp.getBlockZ();
        int y = dest.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        if (y < 4) {
            y = 100; // sem terreno: cria uma plataforma no ar
        }
        BlockPos feet = new BlockPos(x, y, z);

        // Plataforma segura quando o destino é água/ar
        BlockPos below = feet.below();
        if (dest.getBlockState(below).isAir() || !dest.getBlockState(below).getFluidState().isEmpty()) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    dest.setBlockAndUpdate(below.offset(dx, 0, dz), ModBlocks.UMBRAL_BRICKS.get().defaultBlockState());
                }
            }
        }

        sp.teleport(new TeleportTransition(dest, new Vec3(x + 0.5, y, z + 0.5), Vec3.ZERO,
                sp.getYRot(), sp.getXRot(), TeleportTransition.DO_NOTHING));
        sp.resetFallDistance();
        sp.getCooldowns().addCooldown(sp.getItemInHand(hand), 100);
        sp.displayClientMessage(Component.translatable(insideEclipse
                ? "msg.eclipsia.astrolabe.leave" : "msg.eclipsia.astrolabe.enter"), true);
        return InteractionResult.SUCCESS;
    }
}
