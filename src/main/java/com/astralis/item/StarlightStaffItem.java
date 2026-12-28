package com.astralis.item;

import com.astralis.entity.StarlightOrbEntity;
import com.astralis.mechanic.AstralResonanceManager;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class StarlightStaffItem extends Item {
	private static final int RESONANCE_COST = 35;

	public StarlightStaffItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide()) {
			if (!AstralResonanceManager.consumeResonance(player, RESONANCE_COST)) {
				return InteractionResult.FAIL;
			}

			StarlightOrbEntity orb = new StarlightOrbEntity(level, player);
			Vec3 look = player.getLookAngle();
			orb.setPos(
				player.getX() + look.x * 0.8,
				player.getEyeY() - 0.1 + look.y * 0.8,
				player.getZ() + look.z * 0.8
			);
			orb.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.85F, 0.5F);
			level.addFreshEntity(orb);

			level.playSound(
				null,
				player.getX(),
				player.getY(),
				player.getZ(),
				SoundEvents.AMETHYST_BLOCK_CHIME,
				SoundSource.PLAYERS,
				1.0F,
				1.35F
			);
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 12);
		}
		return InteractionResult.SUCCESS;
	}
}
