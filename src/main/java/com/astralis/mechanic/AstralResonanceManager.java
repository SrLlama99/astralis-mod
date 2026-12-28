package com.astralis.mechanic;

import com.astralis.entity.AstralMeteorEntity;
import com.astralis.registry.AstralisAttachments;
import com.astralis.registry.AstralisBlocks;
import com.astralis.registry.AstralisEffects;
import com.astralis.registry.AstralisItems;
import com.astralis.registry.AstralisWorldgen;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AstralResonanceManager {
	public record EchoSnapshot(Vec3 pos, float health, ResourceKey<Level> dimension) {}

	private static final Map<UUID, Deque<EchoSnapshot>> ECHO_HISTORY = new HashMap<>();
	private static final int ECHO_HISTORY_MAX = 16; // 16 snapshots * 5 ticks = 80 ticks (4 seconds)

	private AstralResonanceManager() {}

	public static int getResonance(Player player) {
		return player.getAttachedOrCreate(AstralisAttachments.ASTRAL_RESONANCE);
	}

	public static void setResonance(Player player, int amount) {
		int clamped = Math.max(0, Math.min(AstralisAttachments.MAX_RESONANCE, amount));
		player.setAttached(AstralisAttachments.ASTRAL_RESONANCE, clamped);
	}

	public static void addResonance(Player player, int delta) {
		setResonance(player, getResonance(player) + delta);
	}

	public static boolean consumeResonance(Player player, int cost) {
		if (player.getAbilities().instabuild) {
			return true;
		}
		int current = getResonance(player);
		if (current < cost) {
			if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.sendOverlayMessage(
					Component.translatable("message.astralis.insufficient_resonance", cost, current)
						.withStyle(ChatFormatting.LIGHT_PURPLE)
				);
			}
			return false;
		}
		setResonance(player, current - cost);
		return true;
	}

	public static boolean hasFullAstraliteArmor(Player player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(AstralisItems.ASTRALITE_HELMET)
			&& player.getItemBySlot(EquipmentSlot.CHEST).is(AstralisItems.ASTRALITE_CHESTPLATE)
			&& player.getItemBySlot(EquipmentSlot.LEGS).is(AstralisItems.ASTRALITE_LEGGINGS)
			&& player.getItemBySlot(EquipmentSlot.FEET).is(AstralisItems.ASTRALITE_BOOTS);
	}

	public static EchoSnapshot getOldestEcho(ServerPlayer player) {
		Deque<EchoSnapshot> history = ECHO_HISTORY.get(player.getUUID());
		if (history == null || history.isEmpty()) {
			return null;
		}
		return history.peekFirst();
	}

	public static void onServerTick(MinecraftServer server) {
		long tick = server.getTickCount();

		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			ServerLevel level = player.level();

			// Record echo recall snapshots every 5 ticks
			if (tick % 5 == 0) {
				Deque<EchoSnapshot> history = ECHO_HISTORY.computeIfAbsent(player.getUUID(), id -> new ArrayDeque<>());
				history.addLast(new EchoSnapshot(player.position(), player.getHealth(), level.dimension()));
				while (history.size() > ECHO_HISTORY_MAX) {
					history.removeFirst();
				}
			}

			// Full Astralite Armor set bonus: Starwalker
			boolean fullArmor = hasFullAstraliteArmor(player);
			if (fullArmor) {
				if (player.hasEffect(AstralisEffects.ASTRAL_CORROSION)) {
					player.removeEffect(AstralisEffects.ASTRAL_CORROSION);
				}
				// Mid-air crouch gliding cushion
				if (!player.onGround() && player.isShiftKeyDown() && player.getDeltaMovement().y < -0.12) {
					Vec3 vel = player.getDeltaMovement();
					player.setDeltaMovement(vel.x * 1.01, -0.12, vel.z * 1.01);
					player.resetFallDistance();
					player.hurtMarked = true;
					if (tick % 3 == 0) {
						level.sendParticles(
							ParticleTypes.END_ROD,
							player.getX(),
							player.getY() + 0.1,
							player.getZ(),
							2,
							0.25,
							0.05,
							0.25,
							0.01
						);
					}
				}
			}

			// Passive Resonance regeneration every 20 ticks (1 second)
			if (tick % 20 == 0) {
				int regen = 0;
				boolean inAstralRift = level.dimension().equals(AstralisWorldgen.ASTRAL_RIFT_LEVEL);
				if (inAstralRift) {
					regen += 6;
				} else if (level.isDarkOutside() && level.canSeeSky(player.blockPosition())) {
					regen += 3;
				} else {
					regen += 1;
				}

				if (fullArmor) {
					regen += 4;
				}

				// Check for nearby Astral Pylons within 6 blocks
				BlockPos center = player.blockPosition();
				int pylons = 0;
				for (BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -3, -6), center.offset(6, 3, 6))) {
					if (level.getBlockState(pos).is(AstralisBlocks.ASTRAL_PYLON)) {
						pylons++;
						if (pylons >= 4) break;
					}
				}
				if (pylons > 0) {
					regen += pylons * 5;
					level.sendParticles(
						ParticleTypes.ENCHANT,
						player.getX(),
						player.getY() + 1.1,
						player.getZ(),
						3,
						0.4,
						0.5,
						0.4,
						0.02
					);
				}

				if (regen > 0) {
					addResonance(player, regen);
				}
			}

			// Passive Gravity Talisman effect if held in offhand or mainhand
			if (tick % 20 == 0 && (player.getOffhandItem().is(AstralisItems.GRAVITY_TALISMAN)
				|| player.getMainHandItem().is(AstralisItems.GRAVITY_TALISMAN))) {
				player.addEffect(new MobEffectInstance(AstralisEffects.GRAVITY_FLUX, 45, 0, true, false, true));
			}
		}

		// Rare natural Overworld Meteor Shower at night (~once every ~15 minutes of night time)
		if (tick % 200 == 0) {
			ServerLevel overworld = server.overworld();
			if (overworld.isDarkOutside() && !overworld.players().isEmpty() && overworld.getRandom().nextInt(180) == 0) {
				ServerPlayer target = overworld.players().get(overworld.getRandom().nextInt(overworld.players().size()));
				if (overworld.canSeeSky(target.blockPosition())) {
					spawnMeteorShowerNear(overworld, target, 3);
					target.sendSystemMessage(
						Component.translatable("message.astralis.meteor_shower_natural")
							.withStyle(ChatFormatting.AQUA)
					);
				}
			}
		}
	}

	public static void spawnMeteorShowerNear(ServerLevel level, ServerPlayer origin, int count) {
		level.playSound(
			null,
			origin.blockPosition(),
			SoundEvents.LIGHTNING_BOLT_THUNDER,
			SoundSource.WEATHER,
			1.5f,
			1.3f
		);
		for (int i = 0; i < count; i++) {
			double offsetX = (level.getRandom().nextDouble() - 0.5) * 64.0;
			double offsetZ = (level.getRandom().nextDouble() - 0.5) * 64.0;
			// Keep at least 12 blocks away so we don't directly snipe the player's house/head
			if (Math.hypot(offsetX, offsetZ) < 12.0) {
				offsetX += offsetX >= 0 ? 14.0 : -14.0;
			}
			double spawnX = origin.getX() + offsetX;
			double spawnY = Math.min(level.getMaxY() - 5, origin.getY() + 65 + i * 12);
			double spawnZ = origin.getZ() + offsetZ;

			AstralMeteorEntity meteor = new AstralMeteorEntity(level, spawnX, spawnY, spawnZ);
			meteor.setDeltaMovement(
				(level.getRandom().nextDouble() - 0.5) * 0.35,
				-0.95 - level.getRandom().nextDouble() * 0.35,
				(level.getRandom().nextDouble() - 0.5) * 0.35
			);
			level.addFreshEntity(meteor);
		}
	}
}
