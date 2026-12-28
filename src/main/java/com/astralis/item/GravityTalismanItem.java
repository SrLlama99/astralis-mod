package com.astralis.item;

import com.astralis.mechanic.AstralResonanceManager;
import com.astralis.registry.AstralisEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class GravityTalismanItem extends Item {
	private static final int COST = 40;

	public GravityTalismanItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}
		if (!AstralResonanceManager.consumeResonance(player, COST)) {
			return InteractionResult.FAIL;
		}

		player.addEffect(new MobEffectInstance(AstralisEffects.GRAVITY_FLUX, 500, 0));
		serverLevel.sendParticles(
			ParticleTypes.END_ROD,
			player.getX(),
			player.getY() + 0.8,
			player.getZ(),
			20,
			0.4,
			0.6,
			0.4,
			0.05
		);
		serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS, 1.0F, 1.3F);
		player.getCooldowns().addCooldown(player.getItemInHand(hand), 60);
		return InteractionResult.SUCCESS;
	}
}
