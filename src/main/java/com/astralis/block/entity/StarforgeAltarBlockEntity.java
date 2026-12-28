package com.astralis.block.entity;

import com.astralis.entity.AstralSentinelEntity;
import com.astralis.mechanic.AstralResonanceManager;
import com.astralis.registry.AstralisBlockEntities;
import com.astralis.registry.AstralisBlocks;
import com.astralis.registry.AstralisEntities;
import com.astralis.registry.AstralisItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Optional;

public class StarforgeAltarBlockEntity extends BlockEntity {
	public record RitualRecipe(Item input, ItemStack output, int baseCost, boolean summonsBoss) {}

	private int ritualTicks = 0;
	private String activeRecipeKey = "";

	public StarforgeAltarBlockEntity(BlockPos pos, BlockState state) {
		super(AstralisBlockEntities.STARFORGE_ALTAR, pos, state);
	}

	public static Optional<RitualRecipe> matchRecipe(Item item) {
		if (item == Items.DIAMOND) {
			return Optional.of(new RitualRecipe(Items.DIAMOND, new ItemStack(AstralisItems.ASTRALITE_INGOT, 2), 150, false));
		}
		if (item == Items.ENDER_EYE) {
			return Optional.of(new RitualRecipe(Items.ENDER_EYE, new ItemStack(AstralisItems.ASTRAL_KEY, 1), 250, false));
		}
		if (item == Items.AMETHYST_SHARD) {
			return Optional.of(new RitualRecipe(Items.AMETHYST_SHARD, new ItemStack(AstralisItems.NEBULITE_SHARD, 2), 100, false));
		}
		if (item == Items.CLOCK) {
			return Optional.of(new RitualRecipe(Items.CLOCK, new ItemStack(AstralisItems.CHRONO_HOURGLASS, 1), 220, false));
		}
		if (item == Items.COMPASS) {
			return Optional.of(new RitualRecipe(Items.COMPASS, new ItemStack(AstralisItems.CELESTIAL_ASTROLABE, 1), 220, false));
		}
		if (item == Items.GOLDEN_APPLE) {
			return Optional.of(new RitualRecipe(Items.GOLDEN_APPLE, new ItemStack(AstralisItems.STARFRUIT, 2), 120, false));
		}
		if (item == Items.NETHER_STAR || item == AstralisBlocks.NEBULITE_BLOCK.asItem()) {
			return Optional.of(new RitualRecipe(item, new ItemStack(AstralisItems.CELESTIAL_CORE, 1), 300, false));
		}
		if (item == AstralisItems.CELESTIAL_CORE) {
			return Optional.of(new RitualRecipe(AstralisItems.CELESTIAL_CORE, ItemStack.EMPTY, 400, true));
		}
		return Optional.empty();
	}

	public InteractionResult interact(Player player, InteractionHand hand, ItemStack stack) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}

		if (ritualTicks > 0) {
			player.sendOverlayMessage(
				Component.translatable("message.astralis.altar_busy").withStyle(ChatFormatting.AQUA)
			);
			return InteractionResult.CONSUME;
		}

		if (stack.isEmpty()) {
			int pylons = countNearbyPylons(serverLevel);
			int discount = Math.min(60, pylons * 15);
			player.sendOverlayMessage(
				Component.translatable("message.astralis.altar_hint", pylons, discount)
					.withStyle(ChatFormatting.LIGHT_PURPLE)
			);
			return InteractionResult.SUCCESS;
		}

		Optional<RitualRecipe> recipeOpt = matchRecipe(stack.getItem());
		if (recipeOpt.isEmpty()) {
			player.sendOverlayMessage(
				Component.translatable("message.astralis.altar_invalid").withStyle(ChatFormatting.GRAY)
			);
			return InteractionResult.PASS;
		}

		RitualRecipe recipe = recipeOpt.get();
		int pylons = countNearbyPylons(serverLevel);
		int cost = Math.max(40, (int) Math.round(recipe.baseCost() * (1.0 - Math.min(0.60, pylons * 0.15))));

		if (!AstralResonanceManager.consumeResonance(player, cost)) {
			return InteractionResult.FAIL;
		}

		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}

		this.ritualTicks = 40;
		this.activeRecipeKey = recipe.input().builtInRegistryHolder().key().identifier().toString();
		setChanged();

		serverLevel.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0f, 1.3f);
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendOverlayMessage(
				Component.translatable(
					recipe.summonsBoss() ? "message.astralis.altar_summoning_boss" : "message.astralis.altar_infusing",
					cost
				).withStyle(recipe.summonsBoss() ? ChatFormatting.DARK_PURPLE : ChatFormatting.AQUA)
			);
		}
		return InteractionResult.CONSUME;
	}

	private int countNearbyPylons(ServerLevel serverLevel) {
		int count = 0;
		for (BlockPos check : BlockPos.betweenClosed(worldPosition.offset(-6, -2, -6), worldPosition.offset(6, 3, 6))) {
			if (serverLevel.getBlockState(check).is(AstralisBlocks.ASTRAL_PYLON)) {
				count++;
				if (count >= 4) break;
			}
		}
		return count;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, StarforgeAltarBlockEntity be) {
		if (!(level instanceof ServerLevel serverLevel) || be.ritualTicks <= 0) {
			return;
		}

		be.ritualTicks--;
		double progress = (40 - be.ritualTicks) / 40.0;
		double angle = progress * Math.PI * 6.0;
		double radius = 1.2 * (1.0 - progress * 0.6);

		serverLevel.sendParticles(
			ParticleTypes.END_ROD,
			pos.getX() + 0.5 + Math.cos(angle) * radius,
			pos.getY() + 1.1 + progress * 1.1,
			pos.getZ() + 0.5 + Math.sin(angle) * radius,
			3,
			0.05,
			0.05,
			0.05,
			0.01
		);
		serverLevel.sendParticles(
			ParticleTypes.ENCHANT,
			pos.getX() + 0.5,
			pos.getY() + 1.4,
			pos.getZ() + 0.5,
			4,
			0.35,
			0.35,
			0.35,
			0.05
		);

		if (be.ritualTicks == 0) {
			be.completeRitual(serverLevel, pos);
		}
	}

	private void completeRitual(ServerLevel serverLevel, BlockPos pos) {
		String key = this.activeRecipeKey;
		this.activeRecipeKey = "";
		setChanged();

		serverLevel.sendParticles(
			ParticleTypes.EXPLOSION,
			pos.getX() + 0.5,
			pos.getY() + 1.5,
			pos.getZ() + 0.5,
			1,
			0.0,
			0.0,
			0.0,
			0.0
		);
		serverLevel.sendParticles(
			ParticleTypes.FIREWORK,
			pos.getX() + 0.5,
			pos.getY() + 1.4,
			pos.getZ() + 0.5,
			35,
			0.4,
			0.4,
			0.4,
			0.12
		);

		if (key.equals(AstralisItems.CELESTIAL_CORE.builtInRegistryHolder().key().identifier().toString())) {
			AstralSentinelEntity boss = AstralisEntities.ASTRAL_SENTINEL.create(serverLevel, EntitySpawnReason.TRIGGERED);
			if (boss != null) {
				boss.setPos(pos.getX() + 0.5, pos.getY() + 2.5, pos.getZ() + 0.5);
				serverLevel.addFreshEntity(boss);
				serverLevel.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5f, 1.15f);
			}
			return;
		}

		ItemStack result = resolveResultByKey(key);
		if (!result.isEmpty()) {
			ItemEntity drop = new ItemEntity(
				serverLevel,
				pos.getX() + 0.5,
				pos.getY() + 1.25,
				pos.getZ() + 0.5,
				result
			);
			drop.setDeltaMovement(0.0, 0.22, 0.0);
			serverLevel.addFreshEntity(drop);
			serverLevel.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0f, 1.4f);
		}
	}

	private ItemStack resolveResultByKey(String key) {
		if (key.equals("minecraft:diamond")) return new ItemStack(AstralisItems.ASTRALITE_INGOT, 2);
		if (key.equals("minecraft:ender_eye")) return new ItemStack(AstralisItems.ASTRAL_KEY, 1);
		if (key.equals("minecraft:amethyst_shard")) return new ItemStack(AstralisItems.NEBULITE_SHARD, 2);
		if (key.equals("minecraft:clock")) return new ItemStack(AstralisItems.CHRONO_HOURGLASS, 1);
		if (key.equals("minecraft:compass")) return new ItemStack(AstralisItems.CELESTIAL_ASTROLABE, 1);
		if (key.equals("minecraft:golden_apple")) return new ItemStack(AstralisItems.STARFRUIT, 2);
		if (key.equals("minecraft:nether_star") || key.equals("astralis:nebulite_block")) {
			return new ItemStack(AstralisItems.CELESTIAL_CORE, 1);
		}
		return ItemStack.EMPTY;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("RitualTicks", this.ritualTicks);
		output.putString("ActiveRecipe", this.activeRecipeKey);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.ritualTicks = input.getIntOr("RitualTicks", 0);
		this.activeRecipeKey = input.getStringOr("ActiveRecipe", "");
	}
}
