package com.astralis.entity;

import com.astralis.registry.AstralisItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class NebulaStagEntity extends PathfinderMob {
	private static final EntityDataAccessor<Boolean> BEFRIENDED = SynchedEntityData.defineId(
		NebulaStagEntity.class,
		EntityDataSerializers.BOOLEAN
	);

	public NebulaStagEntity(EntityType<? extends NebulaStagEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return PathfinderMob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 36.0)
			.add(Attributes.MOVEMENT_SPEED, 0.30)
			.add(Attributes.JUMP_STRENGTH, 0.92)
			.add(Attributes.STEP_HEIGHT, 1.5)
			.add(Attributes.GRAVITY, 0.045)
			.add(Attributes.SAFE_FALL_DISTANCE, 22.0)
			.add(Attributes.TEMPT_RANGE, 12.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(BEFRIENDED, false);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
		this.goalSelector.addGoal(2, new TemptGoal(this, 1.2, Ingredient.of(AstralisItems.STARFRUIT), false));
		this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.95));
		this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 10.0F));
		this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
	}

	public boolean isBefriended() {
		return this.entityData.get(BEFRIENDED);
	}

	public void setBefriended(boolean value) {
		this.entityData.set(BEFRIENDED, value);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(AstralisItems.STARFRUIT)) {
			if (!level().isClientSide()) {
				if (!player.getAbilities().instabuild) {
					stack.shrink(1);
				}
				this.setBefriended(true);
				this.heal(10.0F);
				if (level() instanceof ServerLevel serverLevel) {
					serverLevel.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.4, getZ(), 8, 0.5, 0.4, 0.5, 0.05);
					serverLevel.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.5, getZ(), 12, 0.5, 0.5, 0.5, 0.06);
				}
				player.sendOverlayMessage(
					Component.translatable("message.astralis.stag_befriended").withStyle(ChatFormatting.LIGHT_PURPLE)
				);
			}
			return InteractionResult.SUCCESS;
		}

		if (isBefriended() && !isVehicle() && !player.isShiftKeyDown()) {
			if (!level().isClientSide()) {
				player.setYRot(this.getYRot());
				player.setXRot(this.getXRot());
				player.startRiding(this);
			}
			return InteractionResult.SUCCESS;
		}

		return super.mobInteract(player, hand);
	}

	@Override
	public LivingEntity getControllingPassenger() {
		if (isBefriended() && getFirstPassenger() instanceof Player player) {
			return player;
		}
		return null;
	}

	@Override
	protected void tickRidden(Player player, Vec3 travelVector) {
		super.tickRidden(player, travelVector);
		this.setRot(player.getYRot(), player.getXRot() * 0.5F);
		this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();

		// Cosmic bound when rider looks slightly upward and moves forward while on ground
		if (this.onGround() && player.zza > 0.1F && player.getXRot() < -25.0F) {
			Vec3 vel = this.getDeltaMovement();
			this.setDeltaMovement(vel.x * 1.15, 0.72, vel.z * 1.15);
		}
	}

	@Override
	protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
		float strafe = player.xxa * 0.5F;
		float forward = player.zza;
		if (forward <= 0.0F) {
			forward *= 0.35F;
		}
		return new Vec3(strafe, 0.0, forward);
	}

	@Override
	protected float getRiddenSpeed(Player player) {
		return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1.25F;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.resetFallDistance();
		if (level().isClientSide() && tickCount % 6 == 0) {
			level().addParticle(
				ParticleTypes.END_ROD,
				getX() + (random.nextDouble() - 0.5) * 0.7,
				getY() + 1.5,
				getZ() + (random.nextDouble() - 0.5) * 0.7,
				0.0,
				0.02,
				0.0
			);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.HORSE_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.HORSE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.HORSE_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Befriended", isBefriended());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setBefriended(input.getBooleanOr("Befriended", false));
	}
}
