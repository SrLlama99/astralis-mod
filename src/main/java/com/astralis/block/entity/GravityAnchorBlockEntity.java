package com.astralis.block.entity;

import com.astralis.block.GravityAnchorBlock;
import com.astralis.registry.AstralisBlockEntities;
import com.astralis.registry.AstralisEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class GravityAnchorBlockEntity extends BlockEntity {
	private static final double RADIUS = 10.0;

	public GravityAnchorBlockEntity(BlockPos pos, BlockState state) {
		super(AstralisBlockEntities.GRAVITY_ANCHOR, pos, state);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, GravityAnchorBlockEntity be) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		int mode = state.getValue(GravityAnchorBlock.MODE);
		if (mode == 0) {
			return;
		}

		long tick = serverLevel.getGameTime();
		AABB box = new AABB(pos).inflate(RADIUS);
		Vec3 center = Vec3.atCenterOf(pos);

		if (mode == 1) {
			// Low-gravity field
			if (tick % 10 == 0) {
				List<LivingEntity> entities = serverLevel.getEntitiesOfClass(LivingEntity.class, box);
				for (LivingEntity entity : entities) {
					entity.addEffect(new MobEffectInstance(AstralisEffects.GRAVITY_FLUX, 35, 0, true, false, true));
				}
				serverLevel.sendParticles(
					ParticleTypes.END_ROD,
					center.x,
					center.y + 0.8,
					center.z,
					4,
					2.5,
					1.0,
					2.5,
					0.02
				);
			}
		} else if (mode == 2) {
			// Gravity well: pulls items and hostile mobs toward the anchor
			if (tick % 2 == 0) {
				List<Entity> entities = serverLevel.getEntitiesOfClass(
					Entity.class,
					box,
					e -> e instanceof ItemEntity || e instanceof Enemy
				);
				for (Entity entity : entities) {
					Vec3 toCenter = center.subtract(entity.position());
					double dist = toCenter.length();
					if (dist > 1.2 && dist <= RADIUS) {
						Vec3 pull = toCenter.normalize().scale(entity instanceof ItemEntity ? 0.12 : 0.08);
						entity.setDeltaMovement(entity.getDeltaMovement().add(pull));
						entity.hurtMarked = true;
					}
				}
			}
			if (tick % 8 == 0) {
				serverLevel.sendParticles(
					ParticleTypes.PORTAL,
					center.x,
					center.y + 0.6,
					center.z,
					8,
					1.2,
					1.0,
					1.2,
					0.15
				);
			}
		}
	}
}
