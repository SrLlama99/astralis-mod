package com.astralis.mechanic;

import com.astralis.block.AstralPortalBlock;
import com.astralis.registry.AstralisBlocks;
import com.astralis.registry.AstralisWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AstralPortalHelper {
	private static final Map<UUID, Long> PORTAL_COOLDOWNS = new HashMap<>();
	private static final long COOLDOWN_TICKS = 80L;

	private AstralPortalHelper() {}

	public static boolean tryActivatePortal(Level level, BlockPos clickedInside) {
		if (tryActivateAxis(level, clickedInside, Direction.Axis.X)) {
			return true;
		}
		return tryActivateAxis(level, clickedInside, Direction.Axis.Z);
	}

	private static boolean tryActivateAxis(Level level, BlockPos start, Direction.Axis axis) {
		if (!level.getBlockState(start).isAir()) {
			return false;
		}
		Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		Direction left = right.getOpposite();

		// Find bottom of frame
		BlockPos bottom = start;
		int downSteps = 0;
		while (downSteps < 10 && level.getBlockState(bottom.below()).isAir()) {
			bottom = bottom.below();
			downSteps++;
		}
		if (!isFrameBlock(level.getBlockState(bottom.below()))) {
			return false;
		}

		// Find left edge
		BlockPos leftEdge = bottom;
		int leftSteps = 0;
		while (leftSteps < 10 && level.getBlockState(leftEdge.relative(left)).isAir()) {
			leftEdge = leftEdge.relative(left);
			leftSteps++;
		}
		if (!isFrameBlock(level.getBlockState(leftEdge.relative(left)))) {
			return false;
		}

		// Measure width
		int width = 0;
		BlockPos cursor = leftEdge;
		while (width < 10 && level.getBlockState(cursor).isAir()) {
			width++;
			cursor = cursor.relative(right);
		}
		if (width < 2 || width > 10 || !isFrameBlock(level.getBlockState(cursor))) {
			return false;
		}

		// Measure height
		int height = 0;
		BlockPos heightCursor = leftEdge;
		while (height < 10 && level.getBlockState(heightCursor).isAir()) {
			height++;
			heightCursor = heightCursor.above();
		}
		if (height < 3 || height > 10 || !isFrameBlock(level.getBlockState(heightCursor))) {
			return false;
		}

		// Verify entire frame perimeter and empty interior
		for (int w = 0; w < width; w++) {
			BlockPos colBase = leftEdge.relative(right, w);
			if (!isFrameBlock(level.getBlockState(colBase.below()))) return false;
			if (!isFrameBlock(level.getBlockState(colBase.above(height)))) return false;
			for (int h = 0; h < height; h++) {
				if (!level.getBlockState(colBase.above(h)).isAir()) return false;
			}
		}
		for (int h = 0; h < height; h++) {
			if (!isFrameBlock(level.getBlockState(leftEdge.above(h).relative(left)))) return false;
			if (!isFrameBlock(level.getBlockState(leftEdge.above(h).relative(right, width)))) return false;
		}

		// Fill interior with Astral Portal blocks
		BlockState portalState = AstralisBlocks.ASTRAL_PORTAL.defaultBlockState().setValue(AstralPortalBlock.AXIS, axis);
		for (int w = 0; w < width; w++) {
			BlockPos colBase = leftEdge.relative(right, w);
			for (int h = 0; h < height; h++) {
				level.setBlock(colBase.above(h), portalState, 3);
			}
		}

		level.playSound(null, leftEdge, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0f, 1.25f);
		return true;
	}

	public static boolean isFrameBlock(BlockState state) {
		return state.is(AstralisBlocks.VOIDSTONE_BRICKS) || state.is(AstralisBlocks.CHISELED_VOIDSTONE);
	}

	public static void teleportEntity(Entity entity, ServerLevel currentLevel) {
		long now = currentLevel.getGameTime();
		Long last = PORTAL_COOLDOWNS.get(entity.getUUID());
		if (last != null && now - last < COOLDOWN_TICKS) {
			return;
		}

		boolean inAstralRift = currentLevel.dimension().equals(AstralisWorldgen.ASTRAL_RIFT_LEVEL);
		ServerLevel targetLevel = inAstralRift
			? currentLevel.getServer().overworld()
			: currentLevel.getServer().getLevel(AstralisWorldgen.ASTRAL_RIFT_LEVEL);

		if (targetLevel == null) {
			return;
		}

		PORTAL_COOLDOWNS.put(entity.getUUID(), now);

		int targetX = entity.getBlockX();
		int targetZ = entity.getBlockZ();
		BlockPos arrivalPos = findOrBuildArrivalPortal(targetLevel, targetX, targetZ, !inAstralRift);

		Vec3 dest = new Vec3(arrivalPos.getX() + 0.5, arrivalPos.getY() + 0.2, arrivalPos.getZ() + 1.5);
		TeleportTransition transition = new TeleportTransition(
			targetLevel,
			dest,
			Vec3.ZERO,
			entity.getYRot(),
			entity.getXRot(),
			TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
		);

		Entity teleported = entity.teleport(transition);
		if (teleported != null) {
			PORTAL_COOLDOWNS.put(teleported.getUUID(), targetLevel.getGameTime());
			targetLevel.sendParticles(
				ParticleTypes.REVERSE_PORTAL,
				dest.x,
				dest.y + 1.0,
				dest.z,
				40,
				0.6,
				0.9,
				0.6,
				0.08
			);
		}
	}

	private static BlockPos findOrBuildArrivalPortal(ServerLevel level, int x, int z, boolean enteringRift) {
		// Search nearby for an existing Astral Portal
		int searchRadius = 24;
		int minY = Math.max(level.getMinY() + 10, enteringRift ? 40 : 40);
		int maxY = Math.min(level.getMaxY() - 10, 180);

		for (int dx = -searchRadius; dx <= searchRadius; dx += 2) {
			for (int dz = -searchRadius; dz <= searchRadius; dz += 2) {
				for (int y = minY; y <= maxY; y += 2) {
					BlockPos check = new BlockPos(x + dx, y, z + dz);
					if (level.getBlockState(check).is(AstralisBlocks.ASTRAL_PORTAL)) {
						return check;
					}
				}
			}
		}

		// Find safe ground or pick Y=100 in the Astral Rift floating islands
		int baseY = enteringRift ? 100 : 80;
		for (int y = 160; y >= 50; y--) {
			BlockPos p = new BlockPos(x, y, z);
			if (!level.getBlockState(p).isAir()
				&& level.getBlockState(p).blocksMotion()
				&& level.getBlockState(p.above()).isAir()
				&& level.getBlockState(p.above(2)).isAir()) {
				baseY = y + 1;
				break;
			}
		}

		BlockPos origin = new BlockPos(x, baseY, z);

		// Build a 5x5 safe Voidstone Bricks landing platform with a ready-made return portal!
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				level.setBlock(origin.offset(dx, -1, dz), AstralisBlocks.VOIDSTONE_BRICKS.defaultBlockState(), 3);
				for (int dy = 0; dy <= 4; dy++) {
					level.setBlock(origin.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
				}
			}
		}

		// Build 4x5 portal frame along X axis at dz = 0
		for (int dx = -1; dx <= 2; dx++) {
			level.setBlock(origin.offset(dx, -1, 0), AstralisBlocks.VOIDSTONE_BRICKS.defaultBlockState(), 3);
			level.setBlock(origin.offset(dx, 3, 0), AstralisBlocks.VOIDSTONE_BRICKS.defaultBlockState(), 3);
		}
		for (int dy = 0; dy <= 2; dy++) {
			level.setBlock(origin.offset(-1, dy, 0), AstralisBlocks.VOIDSTONE_BRICKS.defaultBlockState(), 3);
			level.setBlock(origin.offset(2, dy, 0), AstralisBlocks.VOIDSTONE_BRICKS.defaultBlockState(), 3);
		}

		BlockState portalState = AstralisBlocks.ASTRAL_PORTAL.defaultBlockState()
			.setValue(AstralPortalBlock.AXIS, Direction.Axis.X);
		for (int dx = 0; dx <= 1; dx++) {
			for (int dy = 0; dy <= 2; dy++) {
				level.setBlock(origin.offset(dx, dy, 0), portalState, 3);
			}
		}

		// Decorative Astral Pylons on two corners of the arrival platform!
		level.setBlock(origin.offset(-2, 0, 2), AstralisBlocks.ASTRAL_PYLON.defaultBlockState(), 3);
		level.setBlock(origin.offset(2, 0, 2), AstralisBlocks.ASTRAL_PYLON.defaultBlockState(), 3);

		return origin;
	}
}
