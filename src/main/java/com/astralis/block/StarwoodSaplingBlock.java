package com.astralis.block;

import com.astralis.registry.AstralisBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;

public class StarwoodSaplingBlock extends SaplingBlock {
	public StarwoodSaplingBlock(TreeGrower treeGrower, Properties properties) {
		super(treeGrower, properties);
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return super.mayPlaceOn(state, level, pos)
			|| state.is(AstralisBlocks.ASTRAL_TURF)
			|| state.is(AstralisBlocks.ASTRAL_SOIL);
	}
}
