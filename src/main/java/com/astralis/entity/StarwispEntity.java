package com.astralis.entity;

import com.astralis.mechanic.AstralResonanceManager;
import com.astralis.registry.AstralisEffects;
import com.astralis.registry.AstralisItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

public class StarwispEntity extends PathfinderMob {
	private static final EntityDataAccessor<Boolean> ATTUNED = SynchedEntityData.defineId(
		StarwispEntity.class,
		EntityDataSerializers.BOOLEAN
	);

	private UUID ownerUuid;

	public StarwispEntity(EntityType<? extends StarwispEntity> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl(this, 20, true);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return PathfinderMob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 16.0)
			.add(Attributes.FLYING_SPEED, 0.55)
			.add(Attributes.MOVEMENT_SPEED, 0.35)
			.add(Attributes.TEMPT_RANGE, 12.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ATTUNED, false);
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
		this.goalSelector.addGoal(1, new TemptGoal(this, 1.25, Ingredient.of(AstralisItems.STARDUST, AstralisItems.NEBULITE_SHARD), false));
		this.goalSelector.addGoal(2, new WaterAvoidingRandomFlyingGoal(this, 1.0));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0F));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
	}

	public boolean isAttuned() {
		return this.entityData.get(ATTUNED);
	}

	public void setAttuned(boolean value) {
		this.entityData.set(ATTUNED, value);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level().isClientSide() && (stack.is(AstralisItems.STARDUST) || stack.is(AstralisItems.NEBULITE_SHARD))) {
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
			this.setAttuned(true);
			this.ownerUuid = player.getUUID();
			this.heal(this.getMaxHealth());
			if (level() instanceof ServerLevel serverLevel) {
				serverLevel.sendParticles(ParticleTypes.HEART, getX(), getY() + 0.6, getZ(), 6, 0.3, 0.3, 0.3, 0.05);
				serverLevel.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.5, getZ(), 14, 0.4, 0.4, 0.4, 0.06);
			}
			player.sendOverlayMessage(
				Component.translatable("message.astralis.starwisp_attuned").withStyle(ChatFormatting.AQUA)
			);
			return InteractionResult.CONSUME;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (level().isClientSide()) {
			if (tickCount % 4 == 0) {
				level().addParticle(
					ParticleTypes.END_ROD,
					getX() + (random.nextDouble() - 0.5) * 0.4,
					getY() + 0.3 + (random.nextDouble() - 0.5) * 0.3,
					getZ() + (random.nextDouble() - 0.5) * 0.4,
					0.0,
					0.015,
					0.0
				);
			}
		} else if (level() instanceof ServerLevel serverLevel) {
			// Gentle floating drift
			Vec3 motion = getDeltaMovement();
			if (onGround()) {
				setDeltaMovement(motion.x, 0.12, motion.z);
			}

			// If attuned, follow owner gently and bless them with Resonance!
			if (isAttuned() && ownerUuid != null) {
				Player owner = serverLevel.getPlayerByUUID(ownerUuid);
				if (owner != null && owner.isAlive()) {
					double dist = distanceTo(owner);
					if (dist > 4.0 && dist < 28.0) {
						getNavigation().moveTo(owner.getX(), owner.getY() + 1.8, owner.getZ(), 1.25);
					}
					if (tickCount % 60 == 0 && dist <= 10.0) {
						AstralResonanceManager.addResonance(owner, 25);
						owner.addEffect(new MobEffectInstance(AstralisEffects.STARLIGHT_BLESSING, 140, 0, true, false, true));
						serverLevel.sendParticles(ParticleTypes.ENCHANT, owner.getX(), owner.getY() + 1.2, owner.getZ(), 8, 0.4, 0.5, 0.4, 0.05);
					}
				}
			}
		}
	}

	@Override
	protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
		// Immune to fall damage
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ALLAY_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ALLAY_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Attuned", isAttuned());
		if (ownerUuid != null) {
			output.putString("OwnerUUID", ownerUuid.toString());
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setAttuned(input.getBooleanOr("Attuned", false));
		Optional<String> uuidStr = input.getString("OwnerUUID");
		if (uuidStr.isPresent() && !uuidStr.get().isEmpty()) {
			try {
				ownerUuid = UUID.fromString(uuidStr.get());
			} catch (IllegalArgumentException ignored) {
				ownerUuid = null;
			}
		}
	}
}
