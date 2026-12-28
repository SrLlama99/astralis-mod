package com.astralis.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;

public class StarwoodLeavesBlock extends LeavesBlock {
	public static final MapCodec<StarwoodLeavesBlock> CODEC = simpleCodec(StarwoodLeavesBlock::new);

	public StarwoodLeavesBlock(Properties properties) {
		super(0.02f, properties);
	}

	@Override
	public MapCodec<? extends LeavesBlock> codec() {
		return CODEC;
	}

	@Override
	protected void spawnFallingLeavesParticle(Level level, BlockPos pos, RandomSource random) {
		level.addParticle(
			ParticleTypes.END_ROD,
			pos.getX() + random.nextDouble(),
			pos.getY() - 0.05,
			pos.getZ() + random.nextDouble(),
			(random.nextDouble() - 0.5) * 0.02,
			-0.02,
			(random.nextDouble() - 0.5) * 0.02
		);
	}
}
