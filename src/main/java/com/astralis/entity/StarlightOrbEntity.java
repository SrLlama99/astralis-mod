package com.astralis.entity;

import com.astralis.registry.AstralisEntities;
import com.astralis.registry.AstralisItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class StarlightOrbEntity extends ThrowableProjectile implements ItemSupplier {
	private int lifeTicks = 0;

	public StarlightOrbEntity(EntityType<? extends StarlightOrbEntity> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	public StarlightOrbEntity(Level level, LivingEntity owner) {
		super(AstralisEntities.STARLIGHT_ORB, owner.getX(), owner.getEyeY() - 0.1, owner.getZ(), level);
		this.setOwner(owner);
		this.setNoGravity(true);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		// No extra synched data needed
	}

	@Override
	protected double getDefaultGravity() {
		return 0.0;
	}

	@Override
	public ItemStack getItem() {
		return new ItemStack(AstralisItems.NEBULITE_SHARD);
	}

	@Override
	public void tick() {
		super.tick();
		lifeTicks++;
		if (level().isClientSide()) {
			level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
			if (lifeTicks % 2 == 0) {
				level().addParticle(ParticleTypes.ENCHANT, getX(), getY(), getZ(), 0.0, 0.02, 0.0);
			}
		} else if (lifeTicks > 100) {
			discard();
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (level() instanceof ServerLevel serverLevel) {
			Entity target = result.getEntity();
			Entity owner = getOwner();
			if (target != owner && target instanceof LivingEntity living) {
				float damage = owner instanceof AstralSentinelEntity ? 9.0F : 10.0F;
				living.hurtServer(serverLevel, serverLevel.damageSources().indirectMagic(this, owner), damage);
				living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
				living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 25, 0));
			}
			burst(serverLevel);
		}
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (level() instanceof ServerLevel serverLevel && result.getType() != HitResult.Type.ENTITY) {
			burst(serverLevel);
		}
	}

	private void burst(ServerLevel serverLevel) {
		Entity owner = getOwner();
		AABB box = getBoundingBox().inflate(2.6);
		List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(
			LivingEntity.class,
			box,
			e -> e != owner && e.isAlive()
		);
		for (LivingEntity entity : nearby) {
			entity.hurtServer(serverLevel, serverLevel.damageSources().indirectMagic(this, owner), 5.0F);
		}

		serverLevel.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 24, 0.4, 0.4, 0.4, 0.12);
		serverLevel.sendParticles(ParticleTypes.FIREWORK, getX(), getY(), getZ(), 12, 0.3, 0.3, 0.3, 0.1);
		serverLevel.playSound(null, blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.NEUTRAL, 1.0F, 1.4F);
		discard();
	}
}
