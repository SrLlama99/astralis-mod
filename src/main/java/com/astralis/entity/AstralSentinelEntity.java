package com.astralis.entity;

import com.astralis.registry.AstralisEffects;
import com.astralis.registry.AstralisEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class AstralSentinelEntity extends Monster {
	private static final EntityDataAccessor<Boolean> SUPERNOVA = SynchedEntityData.defineId(
		AstralSentinelEntity.class,
		EntityDataSerializers.BOOLEAN
	);

	private final ServerBossEvent bossEvent = new ServerBossEvent(
		this.getUUID(),
		Component.translatable("entity.astralis.astral_sentinel").withStyle(ChatFormatting.LIGHT_PURPLE),
		BossEvent.BossBarColor.PURPLE,
		BossEvent.BossBarOverlay.NOTCHED_10
	);

	private int orbCooldown = 45;
	private int shockwaveCooldown = 120;
	private int summonCooldown = 220;

	public AstralSentinelEntity(EntityType<? extends AstralSentinelEntity> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl(this, 16, true);
		this.setNoGravity(true);
		this.xpReward = 120;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 280.0)
			.add(Attributes.FLYING_SPEED, 0.55)
			.add(Attributes.MOVEMENT_SPEED, 0.35)
			.add(Attributes.ATTACK_DAMAGE, 10.0)
			.add(Attributes.ARMOR, 10.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 0.85)
			.add(Attributes.FOLLOW_RANGE, 40.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(SUPERNOVA, false);
	}

	public boolean isSupernova() {
		return this.entityData.get(SUPERNOVA);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
		nav.setCanOpenDoors(false);
		nav.setCanFloat(true);
		return nav;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new WaterAvoidingRandomFlyingGoal(this, 1.0));
		this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 24.0F));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossEvent.removePlayer(player);
	}

	@Override
	protected void customServerAiStep(ServerLevel serverLevel) {
		super.customServerAiStep(serverLevel);

		float healthRatio = this.getHealth() / this.getMaxHealth();
		this.bossEvent.setProgress(healthRatio);

		// Transition into Phase 2: Supernova!
		if (!isSupernova() && healthRatio <= 0.5F) {
			this.entityData.set(SUPERNOVA, true);
			this.bossEvent.setColor(BossEvent.BossBarColor.PINK);
			this.bossEvent.setName(
				Component.translatable("entity.astralis.astral_sentinel.supernova").withStyle(ChatFormatting.GOLD)
			);
			serverLevel.playSound(null, blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5F, 1.4F);
			serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1.5, getZ(), 1, 0, 0, 0, 0);
			serverLevel.sendParticles(ParticleTypes.FIREWORK, getX(), getY() + 1.5, getZ(), 50, 1.5, 1.5, 1.5, 0.2);
		}

		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) {
			return;
		}

		// Hover and orbit smoothly around the target
		double desiredY = target.getY() + 3.2;
		double angle = (tickCount * (isSupernova() ? 0.07 : 0.04));
		double orbitRadius = isSupernova() ? 7.5 : 9.0;
		double destX = target.getX() + Math.cos(angle) * orbitRadius;
		double destZ = target.getZ() + Math.sin(angle) * orbitRadius;
		Vec3 toDest = new Vec3(destX - getX(), desiredY - getY(), destZ - getZ());
		if (toDest.lengthSqr() > 0.25) {
			setDeltaMovement(toDest.normalize().scale(isSupernova() ? 0.28 : 0.20));
		}
		getLookControl().setLookAt(target, 30.0F, 30.0F);

		// Attack 1: Starlight Orb Barrage
		orbCooldown--;
		if (orbCooldown <= 0) {
			int volley = isSupernova() ? 3 : 1;
			Vec3 aim = target.getEyePosition().subtract(getEyePosition()).normalize();
			for (int i = 0; i < volley; i++) {
				StarlightOrbEntity orb = new StarlightOrbEntity(serverLevel, this);
				orb.setPos(getX(), getEyeY(), getZ());
				double spread = (i - (volley - 1) * 0.5) * 0.22;
				Vec3 dir = aim.yRot((float) spread);
				orb.shoot(dir.x, dir.y, dir.z, isSupernova() ? 1.55F : 1.25F, 1.5F);
				serverLevel.addFreshEntity(orb);
			}
			serverLevel.playSound(null, blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 1.5F);
			orbCooldown = isSupernova() ? 36 : 55;
		}

		// Attack 2: Gravity Shockwave
		shockwaveCooldown--;
		if (shockwaveCooldown <= 0) {
			AABB blastBox = getBoundingBox().inflate(10.0);
			List<Player> players = serverLevel.getEntitiesOfClass(Player.class, blastBox);
			for (Player player : players) {
				Vec3 push = player.position().subtract(position()).normalize().scale(0.8).add(0, 0.65, 0);
				player.setDeltaMovement(player.getDeltaMovement().add(push));
				player.hurtMarked = true;
				player.addEffect(new MobEffectInstance(AstralisEffects.ASTRAL_CORROSION, 100, 0));
			}
			serverLevel.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.2, getZ(), 45, 2.5, 0.8, 2.5, 0.18);
			serverLevel.playSound(null, blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.0F, 1.6F);
			shockwaveCooldown = isSupernova() ? 100 : 140;
		}

		// Attack 3 (Phase 2 only): Summon Void Stalker minion
		if (isSupernova()) {
			summonCooldown--;
			if (summonCooldown <= 0) {
				List<VoidStalkerEntity> existing = serverLevel.getEntitiesOfClass(
					VoidStalkerEntity.class,
					getBoundingBox().inflate(24.0)
				);
				if (existing.size() < 2) {
					VoidStalkerEntity stalker = AstralisEntities.VOID_STALKER.create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
					if (stalker != null) {
						stalker.setPos(
							getX() + (random.nextDouble() - 0.5) * 6.0,
							target.getY() + 0.5,
							getZ() + (random.nextDouble() - 0.5) * 6.0
						);
						serverLevel.addFreshEntity(stalker);
						serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, stalker.getX(), stalker.getY() + 1.0, stalker.getZ(), 25, 0.5, 0.8, 0.5, 0.12);
					}
				}
				summonCooldown = 260;
			}
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (level().isClientSide() && tickCount % 2 == 0) {
			double angle = tickCount * 0.2;
			level().addParticle(
				isSupernova() ? ParticleTypes.FLAME : ParticleTypes.END_ROD,
				getX() + Math.cos(angle) * 1.4,
				getY() + 1.5,
				getZ() + Math.sin(angle) * 1.4,
				0.0,
				0.03,
				0.0
			);
		}
	}

	@Override
	protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.BEACON_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.AMETHYST_BLOCK_HIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENDER_DRAGON_DEATH;
	}
}
