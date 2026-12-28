package com.astralis.item;

import com.astralis.mechanic.AstralResonanceManager;
import com.astralis.registry.AstralisEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class RiftBlinkBladeItem extends Item {
	private static final int BLINK_COST = 50;

	public RiftBlinkBladeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}
		if (!AstralResonanceManager.consumeResonance(player, BLINK_COST)) {
			return InteractionResult.FAIL;
		}

		Vec3 startPos = player.position();
		Vec3 look = player.getLookAngle().normalize();

		// Leave a damaging Starlight Echo blast at departure point
		serverLevel.sendParticles(
			ParticleTypes.REVERSE_PORTAL,
			startPos.x,
			startPos.y + 1.0,
			startPos.z,
			30,
			0.5,
			0.8,
			0.5,
			0.12
		);
		List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(
			LivingEntity.class,
			new AABB(startPos.x - 4, startPos.y - 2, startPos.z - 4, startPos.x + 4, startPos.y + 3, startPos.z + 4),
			e -> e != player && e instanceof Enemy
		);
		for (LivingEntity target : nearby) {
			target.hurtServer(serverLevel, serverLevel.damageSources().playerAttack(player), 8.0F);
			target.addEffect(new MobEffectInstance(AstralisEffects.ASTRAL_CORROSION, 80, 0));
		}

		// Ray-step up to 10 blocks forward for a safe destination
		Vec3 bestPos = startPos;
		for (double dist = 1.0; dist <= 10.0; dist += 0.5) {
			Vec3 candidate = startPos.add(look.scale(dist));
			BlockPos feet = BlockPos.containing(candidate.x, candidate.y, candidate.z);
			BlockPos head = feet.above();
			if (serverLevel.getBlockState(feet).blocksMotion() || serverLevel.getBlockState(head).blocksMotion()) {
				break;
			}
			bestPos = candidate;
		}

		player.teleportTo(bestPos.x, bestPos.y, bestPos.z);
		player.resetFallDistance();
		player.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 1));

		serverLevel.sendParticles(
			ParticleTypes.END_ROD,
			bestPos.x,
			bestPos.y + 1.0,
			bestPos.z,
			25,
			0.4,
			0.8,
			0.4,
			0.08
		);
		serverLevel.playSound(null, bestPos.x, bestPos.y, bestPos.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.4F);

		player.getCooldowns().addCooldown(player.getItemInHand(hand), 30);
		return InteractionResult.SUCCESS;
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		target.addEffect(new MobEffectInstance(AstralisEffects.ASTRAL_CORROSION, 80, 0));
		if (attacker instanceof Player player) {
			AstralResonanceManager.addResonance(player, 20);
		}
		super.postHurtEnemy(stack, target, attacker);
	}
}
