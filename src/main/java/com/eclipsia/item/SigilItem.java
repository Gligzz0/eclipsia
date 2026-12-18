package com.eclipsia.item;

import com.eclipsia.Eclipsia;
import com.eclipsia.entity.BlackSun;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Selo do Sol Negro: invoca o chefe na dimensão Eclipse. */
public class SigilItem extends Item {
    public SigilItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        if (!(level instanceof ServerLevel sl)) {
            return InteractionResult.SUCCESS;
        }
        if (!sl.dimension().equals(Eclipsia.ECLIPSE)) {
            if (player != null) player.displayClientMessage(Component.translatable("msg.eclipsia.sigil.wrong_dimension"), true);
            return InteractionResult.FAIL;
        }
        BlockPos clicked = ctx.getClickedPos();
        if (!sl.getEntitiesOfClass(BlackSun.class, new AABB(clicked).inflate(128)).isEmpty()) {
            if (player != null) player.displayClientMessage(Component.translatable("msg.eclipsia.sigil.already"), true);
            return InteractionResult.FAIL;
        }
        BlockPos at = clicked.above(8);
        Eclipsia.run(sl, "summon eclipsia:black_sun " + at.getX() + " " + at.getY() + " " + at.getZ());
        Eclipsia.run(sl, "title @a[distance=..96] title {\"translate\":\"msg.eclipsia.sigil.title\",\"color\":\"gold\"}");
        Eclipsia.run(sl, "playsound minecraft:entity.wither.spawn hostile @a[distance=..96] " + at.getX() + " " + at.getY() + " " + at.getZ() + " 2 0.6");
        if (player != null && !player.isCreative()) {
            ctx.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
