package com.astralis.block;

import com.astralis.registry.AstralisBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;

public class LuminousBlossomBlock extends FlowerBlock {
	public LuminousBlossomBlock(Holder<MobEffect> effect, float seconds, Properties properties) {
		super(effect, seconds, properties);
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return super.mayPlaceOn(state, level, pos)
			|| state.is(AstralisBlocks.ASTRAL_TURF)
			|| state.is(AstralisBlocks.ASTRAL_SOIL)
			|| state.is(AstralisBlocks.VOIDSTONE);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(4) == 0) {
			level.addParticle(
				ParticleTypes.END_ROD,
				pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4,
				pos.getY() + 0.5 + random.nextDouble() * 0.3,
				pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4,
				0.0,
				0.02,
				0.0
			);
		}
	}
}
