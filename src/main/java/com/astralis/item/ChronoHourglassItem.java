package com.astralis.item;

import com.astralis.mechanic.AstralResonanceManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class ChronoHourglassItem extends Item {
	private static final int DILATION_COST = 80;
	private static final int RECALL_COST = 120;

	public ChronoHourglassItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}

		if (player.isShiftKeyDown()) {
			// Echo Recall: Rewind 4 seconds!
			AstralResonanceManager.EchoSnapshot echo = AstralResonanceManager.getOldestEcho(serverPlayer);
			if (echo == null || !echo.dimension().equals(serverLevel.dimension())) {
				serverPlayer.sendOverlayMessage(
					Component.translatable("message.astralis.chrono_no_echo").withStyle(ChatFormatting.GRAY)
				);
				return InteractionResult.FAIL;
			}
			if (!AstralResonanceManager.consumeResonance(player, RECALL_COST)) {
				return InteractionResult.FAIL;
			}

			serverLevel.sendParticles(
				ParticleTypes.ENCHANT,
				player.getX(),
				player.getY() + 1.0,
				player.getZ(),
				35,
				0.5,
				0.9,
				0.5,
				0.2
			);

			player.teleportTo(echo.pos().x, echo.pos().y, echo.pos().z);
			player.resetFallDistance();
			if (echo.health() > player.getHealth()) {
				player.setHealth(Math.min(player.getMaxHealth(), echo.health()));
			}

			serverLevel.sendParticles(
				ParticleTypes.END_ROD,
				echo.pos().x,
				echo.pos().y + 1.0,
				echo.pos().z,
				40,
				0.6,
				0.9,
				0.6,
				0.1
			);
			serverLevel.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.1F, 1.5F);
			serverPlayer.sendOverlayMessage(
				Component.translatable("message.astralis.chrono_recalled").withStyle(ChatFormatting.GOLD)
			);
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 100);
			return InteractionResult.SUCCESS;
		}

		// Time Dilation Field
		if (!AstralResonanceManager.consumeResonance(player, DILATION_COST)) {
			return InteractionResult.FAIL;
		}

		AABB area = player.getBoundingBox().inflate(12.0);
		List<LivingEntity> enemies = serverLevel.getEntitiesOfClass(
			LivingEntity.class,
			area,
			e -> e != player && e instanceof Enemy
		);

		for (LivingEntity enemy : enemies) {
			enemy.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 3));
			enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));
			enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
			serverLevel.sendParticles(
				ParticleTypes.END_ROD,
				enemy.getX(),
				enemy.getY() + 1.0,
				enemy.getZ(),
				10,
				0.4,
				0.6,
				0.4,
				0.02
			);
		}

		player.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1));
		player.addEffect(new MobEffectInstance(MobEffects.HASTE, 200, 1));

		serverLevel.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.6F);
		serverPlayer.sendOverlayMessage(
			Component.translatable("message.astralis.chrono_dilation", enemies.size()).withStyle(ChatFormatting.AQUA)
		);
		player.getCooldowns().addCooldown(player.getItemInHand(hand), 120);
		return InteractionResult.SUCCESS;
	}
}
