package com.astralis.registry;

import com.astralis.AstralisMod;
import com.astralis.block.entity.GravityAnchorBlockEntity;
import com.astralis.block.entity.StarforgeAltarBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class AstralisBlockEntities {
	public static final BlockEntityType<StarforgeAltarBlockEntity> STARFORGE_ALTAR = Registry.register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE,
		AstralisMod.id("starforge_altar"),
		FabricBlockEntityTypeBuilder.create(StarforgeAltarBlockEntity::new, AstralisBlocks.STARFORGE_ALTAR).build()
	);

	public static final BlockEntityType<GravityAnchorBlockEntity> GRAVITY_ANCHOR = Registry.register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE,
		AstralisMod.id("gravity_anchor"),
		FabricBlockEntityTypeBuilder.create(GravityAnchorBlockEntity::new, AstralisBlocks.GRAVITY_ANCHOR).build()
	);

	private AstralisBlockEntities() {}

	public static void initialize() {
		// Triggers static registration
	}
}
