package com.astralis.item;

import com.astralis.mechanic.AstralPortalHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class AstralKeyItem extends Item {
	public AstralKeyItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos clicked = context.getClickedPos();
		BlockPos inside = clicked.relative(context.getClickedFace());
		Player player = context.getPlayer();

		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		if (AstralPortalHelper.tryActivatePortal(level, inside)) {
			if (player != null) {
				player.sendOverlayMessage(
					Component.translatable("message.astralis.portal_opened").withStyle(ChatFormatting.LIGHT_PURPLE)
				);
			}
			return InteractionResult.CONSUME;
		}

		if (player != null) {
			player.sendOverlayMessage(
				Component.translatable("message.astralis.portal_hint").withStyle(ChatFormatting.AQUA)
			);
		}
		return InteractionResult.PASS;
	}
}
