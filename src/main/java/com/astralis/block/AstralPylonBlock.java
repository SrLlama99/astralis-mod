package com.astralis.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AstralPylonBlock extends Block {
	private static final VoxelShape SHAPE = Shapes.or(
		Block.box(3.0, 0.0, 3.0, 13.0, 3.0, 13.0),
		Block.box(5.0, 3.0, 5.0, 11.0, 15.0, 11.0)
	);

	public AstralPylonBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(3) == 0) {
			level.addParticle(
				ParticleTypes.END_ROD,
				pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4,
				pos.getY() + 1.0 + random.nextDouble() * 0.25,
				pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4,
				0.0,
				0.03,
				0.0
			);
		}
	}
}
