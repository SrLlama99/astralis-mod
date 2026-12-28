package com.astralis.registry;

import com.astralis.AstralisMod;
import com.astralis.mechanic.AstralResonanceManager;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class AstralisEffects {
	public static final Holder<MobEffect> STARLIGHT_BLESSING = register(
		"starlight_blessing",
		new StarlightBlessingEffect()
			.addAttributeModifier(
				Attributes.ATTACK_DAMAGE,
				AstralisMod.id("effect.starlight_blessing.damage"),
				2.0,
				AttributeModifier.Operation.ADD_VALUE
			)
			.addAttributeModifier(
				Attributes.MOVEMENT_SPEED,
				AstralisMod.id("effect.starlight_blessing.speed"),
				0.10,
				AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
			)
	);

	public static final Holder<MobEffect> GRAVITY_FLUX = register(
		"gravity_flux",
		new GravityFluxEffect()
			.addAttributeModifier(
				Attributes.GRAVITY,
				AstralisMod.id("effect.gravity_flux.gravity"),
				-0.65,
				AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
			)
			.addAttributeModifier(
				Attributes.SAFE_FALL_DISTANCE,
				AstralisMod.id("effect.gravity_flux.safe_fall"),
				20.0,
				AttributeModifier.Operation.ADD_VALUE
			)
			.addAttributeModifier(
				Attributes.JUMP_STRENGTH,
				AstralisMod.id("effect.gravity_flux.jump"),
				0.35,
				AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
			)
	);

	public static final Holder<MobEffect> ASTRAL_CORROSION = register(
		"astral_corrosion",
		new AstralCorrosionEffect()
			.addAttributeModifier(
				Attributes.ARMOR,
				AstralisMod.id("effect.astral_corrosion.armor"),
				-4.0,
				AttributeModifier.Operation.ADD_VALUE
			)
	);

	private AstralisEffects() {}

	private static Holder<MobEffect> register(String name, MobEffect effect) {
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, AstralisMod.id(name), effect);
	}

	public static void initialize() {
		// Triggers static registration
	}

	private static class StarlightBlessingEffect extends MobEffect {
		protected StarlightBlessingEffect() {
			super(MobEffectCategory.BENEFICIAL, 0x7CE8FF);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
			return duration % 10 == 0;
		}

		@Override
		public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
			if (entity instanceof ServerPlayer player) {
				AstralResonanceManager.addResonance(player, 6 + amplifier * 4);
			}
			return true;
		}
	}

	private static class GravityFluxEffect extends MobEffect {
		protected GravityFluxEffect() {
			super(MobEffectCategory.BENEFICIAL, 0xA86EFF);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
			return true;
		}

		@Override
		public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
			entity.resetFallDistance();
			return true;
		}
	}

	private static class AstralCorrosionEffect extends MobEffect {
		protected AstralCorrosionEffect() {
			super(MobEffectCategory.HARMFUL, 0xD92BFF);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
			int interval = Math.max(10, 30 >> Math.min(amplifier, 3));
			return duration % interval == 0;
		}

		@Override
		public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
			if (entity instanceof ServerPlayer player && AstralResonanceManager.hasFullAstraliteArmor(player)) {
				return false;
			}
			entity.hurtServer(level, level.damageSources().magic(), 1.5f + amplifier * 0.75f);
			return true;
		}
	}
}
