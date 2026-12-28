package com.astralis.block;

import com.astralis.block.entity.StarforgeAltarBlockEntity;
import com.astralis.registry.AstralisBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class StarforgeAltarBlock extends BaseEntityBlock {
	public static final MapCodec<StarforgeAltarBlock> CODEC = simpleCodec(StarforgeAltarBlock::new);
	private static final VoxelShape SHAPE = Shapes.or(
		Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0),
		Block.box(4.0, 4.0, 4.0, 12.0, 11.0, 12.0),
		Block.box(1.0, 11.0, 1.0, 15.0, 14.0, 15.0)
	);

	public StarforgeAltarBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new StarforgeAltarBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return createTickerHelper(type, AstralisBlockEntities.STARFORGE_ALTAR, StarforgeAltarBlockEntity::serverTick);
	}

	@Override
	protected InteractionResult useItemOn(
		ItemStack stack,
		BlockState state,
		Level level,
		BlockPos pos,
		Player player,
		InteractionHand hand,
		BlockHitResult hit
	) {
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (level.getBlockEntity(pos) instanceof StarforgeAltarBlockEntity altar) {
			return altar.interact(player, hand, stack);
		}
		return InteractionResult.PASS;
	}

	@Override
	protected InteractionResult useWithoutItem(
		BlockState state,
		Level level,
		BlockPos pos,
		Player player,
		BlockHitResult hit
	) {
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (level.getBlockEntity(pos) instanceof StarforgeAltarBlockEntity altar) {
			return altar.interact(player, InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		}
		return InteractionResult.PASS;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(2) == 0) {
			double angle = random.nextDouble() * Math.PI * 2.0;
			double radius = 0.45;
			level.addParticle(
				ParticleTypes.END_ROD,
				pos.getX() + 0.5 + Math.cos(angle) * radius,
				pos.getY() + 1.05 + random.nextDouble() * 0.25,
				pos.getZ() + 0.5 + Math.sin(angle) * radius,
				0.0,
				0.025,
				0.0
			);
		}
	}
}
