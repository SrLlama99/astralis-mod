package com.astralis.registry;

import com.astralis.AstralisMod;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class AstralisWorldgen {
	public static final ResourceKey<Level> ASTRAL_RIFT_LEVEL = ResourceKey.create(
		Registries.DIMENSION,
		AstralisMod.id("astral_rift")
	);

	public static final ResourceKey<DimensionType> ASTRAL_RIFT_TYPE = ResourceKey.create(
		Registries.DIMENSION_TYPE,
		AstralisMod.id("astral_rift")
	);

	public static final ResourceKey<ConfiguredFeature<?, ?>> STARWOOD_TREE_CONFIGURED = ResourceKey.create(
		Registries.CONFIGURED_FEATURE,
		AstralisMod.id("starwood_tree")
	);

	public static final ResourceKey<PlacedFeature> ORE_ASTRALITE_PLACED = ResourceKey.create(
		Registries.PLACED_FEATURE,
		AstralisMod.id("ore_astralite")
	);

	private AstralisWorldgen() {}

	public static void initialize() {
		// Inject Astralite Ore into all Overworld biomes!
		BiomeModifications.addFeature(
			BiomeSelectors.foundInOverworld(),
			GenerationStep.Decoration.UNDERGROUND_ORES,
			ORE_ASTRALITE_PLACED
		);
	}
}
