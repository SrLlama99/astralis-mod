package com.astralis.block;

import com.astralis.block.entity.GravityAnchorBlockEntity;
import com.astralis.registry.AstralisBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class GravityAnchorBlock extends BaseEntityBlock {
	public static final MapCodec<GravityAnchorBlock> CODEC = simpleCodec(GravityAnchorBlock::new);
	/** 0 = OFF, 1 = LOW GRAVITY FIELD, 2 = GRAVITY WELL (ATTRACTOR) */
	public static final IntegerProperty MODE = IntegerProperty.create("mode", 0, 2);

	public GravityAnchorBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(MODE, 1));
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(MODE);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new GravityAnchorBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return createTickerHelper(type, AstralisBlockEntities.GRAVITY_ANCHOR, GravityAnchorBlockEntity::serverTick);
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
		int nextMode = (state.getValue(MODE) + 1) % 3;
		level.setBlock(pos, state.setValue(MODE, nextMode), 3);
		level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 0.8f, 0.9f + nextMode * 0.25f);

		String key = switch (nextMode) {
			case 1 -> "message.astralis.gravity_anchor.low_gravity";
			case 2 -> "message.astralis.gravity_anchor.attractor";
			default -> "message.astralis.gravity_anchor.off";
		};
		ChatFormatting color = switch (nextMode) {
			case 1 -> ChatFormatting.AQUA;
			case 2 -> ChatFormatting.LIGHT_PURPLE;
			default -> ChatFormatting.GRAY;
		};
		player.sendOverlayMessage(Component.translatable(key).withStyle(color));
		return InteractionResult.CONSUME;
	}
}
