package com.astralis.item;

import com.astralis.mechanic.AstralResonanceManager;
import com.astralis.registry.AstralisEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class StardustElixirItem extends Item {
	public StardustElixirItem(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide()) {
			entity.addEffect(new MobEffectInstance(AstralisEffects.STARLIGHT_BLESSING, 900, 0));
			entity.addEffect(new MobEffectInstance(AstralisEffects.GRAVITY_FLUX, 600, 0));
			if (entity instanceof Player player) {
				AstralResonanceManager.addResonance(player, 500);
			}
		}
		return super.finishUsingItem(stack, level, entity);
	}
}
