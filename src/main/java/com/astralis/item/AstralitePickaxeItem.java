package com.astralis.item;

import com.astralis.mechanic.AstralResonanceManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class AstralitePickaxeItem extends Item {
	public AstralitePickaxeItem(Properties properties) {
		super(properties);
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
		if (!level.isClientSide() && miner instanceof Player player && state.getDestroySpeed(level, pos) >= 2.0F) {
			AstralResonanceManager.addResonance(player, 8);
			player.addEffect(new MobEffectInstance(MobEffects.HASTE, 50, 0, true, false, false));
		}
		return super.mineBlock(stack, level, state, pos, miner);
	}
}
