package com.astralis.item;

import com.astralis.mechanic.AstralResonanceManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class AstraliteSwordItem extends Item {
	public AstraliteSwordItem(Properties properties) {
		super(properties);
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
		if (attacker instanceof Player player) {
			AstralResonanceManager.addResonance(player, target.isDeadOrDying() ? 45 : 15);
		}
		if (target.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(
				ParticleTypes.END_ROD,
				target.getX(),
				target.getY() + target.getBbHeight() * 0.5,
				target.getZ(),
				6,
				0.25,
				0.25,
				0.25,
				0.04
			);
		}
		super.postHurtEnemy(stack, target, attacker);
	}
}
