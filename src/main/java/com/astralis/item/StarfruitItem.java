package com.astralis.item;

import com.astralis.mechanic.AstralResonanceManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class StarfruitItem extends Item {
	public StarfruitItem(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide() && entity instanceof Player player) {
			AstralResonanceManager.addResonance(player, 150);
		}
		return super.finishUsingItem(stack, level, entity);
	}
}
