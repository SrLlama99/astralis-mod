package com.astralis.entity;

import com.astralis.registry.AstralisBlocks;
import com.astralis.registry.AstralisEntities;
import com.astralis.registry.AstralisItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class AstralMeteorEntity extends ThrowableProjectile implements ItemSupplier {
	private int ageTicks = 0;

	public AstralMeteorEntity(EntityType<? extends AstralMeteorEntity> type, Level level) {
		super(type, level);
	}

	public AstralMeteorEntity(Level level, double x, double y, double z) {
		super(AstralisEntities.ASTRAL_METEOR, x, y, z, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {}

	@Override
	protected double getDefaultGravity() {
		return 0.04;
	}

	@Override
	public ItemStack getItem() {
		return new ItemStack(AstralisBlocks.METEORITE_ROCK);
	}

	@Override
	public void tick() {
		super.tick();
		ageTicks++;
		if (level().isClientSide()) {
			for (int i = 0; i < 3; i++) {
				level().addParticle(
					ParticleTypes.FLAME,
					getX() + (random.nextDouble() - 0.5) * 0.6,
					getY() + (random.nextDouble() - 0.5) * 0.6,
					getZ() + (random.nextDouble() - 0.5) * 0.6,
					0.0,
					0.05,
					0.0
				);
				level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0.0, 0.04, 0.0);
			}
		} else if (ageTicks > 300) {
			discard();
		}
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (!(level() instanceof ServerLevel serverLevel)) {
			return;
		}

		BlockPos center = BlockPos.containing(result.getLocation());

		// Visual & sound impact
		serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
		serverLevel.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 40, 1.5, 1.0, 1.5, 0.12);
		serverLevel.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.5, getZ(), 35, 1.8, 1.2, 1.8, 0.14);
		serverLevel.playSound(null, center, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 2.0F, 0.85F);

		// Damage nearby living entities slightly
		List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center).inflate(4.5));
		for (LivingEntity entity : nearby) {
			entity.hurtServer(serverLevel, serverLevel.damageSources().explosion(this, getOwner()), 6.0F);
		}

		// Deposit Meteorite Rock + Astralite Ore cluster safely (without destroying unbreakable blocks)
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				for (int dz = -1; dz <= 1; dz++) {
					if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) > 2) continue;
					BlockPos targetPos = center.offset(dx, dy, dz);
					BlockState existing = serverLevel.getBlockState(targetPos);
					if (existing.getDestroySpeed(serverLevel, targetPos) >= 0 && !existing.is(AstralisBlocks.ASTRAL_PORTAL)) {
						boolean core = (dx == 0 && dy == 0 && dz == 0) || serverLevel.getRandom().nextInt(4) == 0;
						serverLevel.setBlock(
							targetPos,
							core ? AstralisBlocks.ASTRALITE_ORE.defaultBlockState()
								: AstralisBlocks.METEORITE_ROCK.defaultBlockState(),
							3
						);
					}
				}
			}
		}

		// Drop bonus Stardust & Raw Astralite on the surface
		serverLevel.addFreshEntity(new ItemEntity(
			serverLevel,
			center.getX() + 0.5,
			center.getY() + 1.5,
			center.getZ() + 0.5,
			new ItemStack(AstralisItems.STARDUST, 2 + serverLevel.getRandom().nextInt(3))
		));

		discard();
	}
}
