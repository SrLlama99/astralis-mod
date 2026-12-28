package com.astralis.item;

import com.astralis.mechanic.AstralResonanceManager;
import com.astralis.registry.AstralisAttachments;
import com.astralis.registry.AstralisWorldgen;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class CelestialAstrolabeItem extends Item {
	private static final int METEOR_COST = 150;

	public CelestialAstrolabeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}

		boolean inRift = serverLevel.dimension().equals(AstralisWorldgen.ASTRAL_RIFT_LEVEL);
		if (!inRift && !serverLevel.isDarkOutside()) {
			int resonance = AstralResonanceManager.getResonance(player);
			serverPlayer.sendOverlayMessage(
				Component.translatable("message.astralis.astrolabe_daytime", resonance, AstralisAttachments.MAX_RESONANCE)
					.withStyle(ChatFormatting.GOLD)
			);
			return InteractionResult.SUCCESS;
		}

		if (!AstralResonanceManager.consumeResonance(player, METEOR_COST)) {
			return InteractionResult.FAIL;
		}

		AstralResonanceManager.spawnMeteorShowerNear(serverLevel, serverPlayer, 5);
		serverPlayer.sendOverlayMessage(
			Component.translatable("message.astralis.meteor_shower_summoned").withStyle(ChatFormatting.AQUA)
		);
		player.getCooldowns().addCooldown(player.getItemInHand(hand), 300);
		return InteractionResult.SUCCESS;
	}
}
