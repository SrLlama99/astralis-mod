package com.astralis.registry;

import com.astralis.AstralisMod;
import com.astralis.block.AstralPortalBlock;
import com.astralis.block.AstralPylonBlock;
import com.astralis.block.GravityAnchorBlock;
import com.astralis.block.LuminousBlossomBlock;
import com.astralis.block.NebuliteClusterBlock;
import com.astralis.block.StarforgeAltarBlock;
import com.astralis.block.StarwoodLeavesBlock;
import com.astralis.block.StarwoodSaplingBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.Optional;
import java.util.function.Function;

public final class AstralisBlocks {
	public static final TreeGrower STARWOOD_TREE_GROWER = new TreeGrower(
		"astralis_starwood",
		Optional.empty(),
		Optional.of(AstralisWorldgen.STARWOOD_TREE_CONFIGURED),
		Optional.empty()
	);

	// Ores & Mineral Blocks
	public static final Block ASTRALITE_ORE = register(
		"astralite_ore",
		props -> new DropExperienceBlock(UniformInt.of(4, 8), props),
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.STONE)
			.strength(4.0F, 6.0F)
			.requiresCorrectToolForDrops()
			.lightLevel(state -> 4)
			.sound(SoundType.STONE),
		true
	);

	public static final Block DEEPSLATE_ASTRALITE_ORE = register(
		"deepslate_astralite_ore",
		props -> new DropExperienceBlock(UniformInt.of(4, 8), props),
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.DEEPSLATE)
			.strength(5.5F, 6.5F)
			.requiresCorrectToolForDrops()
			.lightLevel(state -> 5)
			.sound(SoundType.DEEPSLATE),
		true
	);

	public static final Block VOIDSTONE_ASTRALITE_ORE = register(
		"voidstone_astralite_ore",
		props -> new DropExperienceBlock(UniformInt.of(5, 9), props),
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_PURPLE)
			.strength(5.0F, 7.0F)
			.requiresCorrectToolForDrops()
			.lightLevel(state -> 7)
			.sound(SoundType.AMETHYST),
		true
	);

	public static final Block ASTRALITE_BLOCK = register(
		"astralite_block",
		Block::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_CYAN)
			.strength(6.0F, 12.0F)
			.requiresCorrectToolForDrops()
			.lightLevel(state -> 8)
			.sound(SoundType.METAL),
		true
	);

	public static final Block NEBULITE_BLOCK = register(
		"nebulite_block",
		Block::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_MAGENTA)
			.strength(3.5F, 6.0F)
			.requiresCorrectToolForDrops()
			.lightLevel(state -> 11)
			.sound(SoundType.AMETHYST),
		true
	);

	public static final Block NEBULITE_CLUSTER = register(
		"nebulite_cluster",
		NebuliteClusterBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_MAGENTA)
			.strength(2.0F, 4.0F)
			.noOcclusion()
			.lightLevel(state -> 12)
			.sound(SoundType.AMETHYST_CLUSTER),
		true
	);

	public static final Block METEORITE_ROCK = register(
		"meteorite_rock",
		Block::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLACK)
			.strength(4.5F, 10.0F)
			.requiresCorrectToolForDrops()
			.lightLevel(state -> 3)
			.sound(SoundType.BASALT),
		true
	);

	// Terrain & Stone
	public static final Block ASTRAL_TURF = register(
		"astral_turf",
		Block::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_PURPLE)
			.strength(0.8F)
			.lightLevel(state -> 2)
			.sound(SoundType.GRASS),
		true
	);

	public static final Block ASTRAL_SOIL = register(
		"astral_soil",
		Block::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.TERRACOTTA_PURPLE)
			.strength(0.7F)
			.sound(SoundType.GRAVEL),
		true
	);

	public static final Block VOIDSTONE = register(
		"voidstone",
		Block::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLACK)
			.strength(3.0F, 8.0F)
			.requiresCorrectToolForDrops()
			.sound(SoundType.DEEPSLATE),
		true
	);

	public static final Block VOIDSTONE_BRICKS = register(
		"voidstone_bricks",
		Block::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLACK)
			.strength(3.5F, 10.0F)
			.requiresCorrectToolForDrops()
			.sound(SoundType.DEEPSLATE_BRICKS),
		true
	);

	public static final Block CHISELED_VOIDSTONE = register(
		"chiseled_voidstone",
		Block::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_PURPLE)
			.strength(3.5F, 10.0F)
			.requiresCorrectToolForDrops()
			.lightLevel(state -> 4)
			.sound(SoundType.DEEPSLATE_BRICKS),
		true
	);

	// Starwood Wood Set
	public static final Block STARWOOD_LOG = register(
		"starwood_log",
		RotatedPillarBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLUE)
			.strength(2.5F)
			.sound(SoundType.WOOD),
		true
	);

	public static final Block STARWOOD_PLANKS = register(
		"starwood_planks",
		Block::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLUE)
			.strength(2.2F, 3.5F)
			.sound(SoundType.WOOD),
		true
	);

	public static final Block STARWOOD_LEAVES = register(
		"starwood_leaves",
		StarwoodLeavesBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_MAGENTA)
			.strength(0.2F)
			.randomTicks()
			.noOcclusion()
			.lightLevel(state -> 6)
			.sound(SoundType.GRASS)
			.pushReaction(PushReaction.DESTROY),
		true
	);

	public static final Block STARWOOD_SAPLING = register(
		"starwood_sapling",
		props -> new StarwoodSaplingBlock(STARWOOD_TREE_GROWER, props),
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_CYAN)
			.noCollision()
			.randomTicks()
			.instabreak()
			.lightLevel(state -> 5)
			.sound(SoundType.GRASS)
			.pushReaction(PushReaction.DESTROY),
		true
	);

	public static final Block STARWOOD_STAIRS = register(
		"starwood_stairs",
		props -> new StairBlock(STARWOOD_PLANKS.defaultBlockState(), props),
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLUE)
			.strength(2.2F, 3.5F)
			.sound(SoundType.WOOD),
		true
	);

	public static final Block STARWOOD_SLAB = register(
		"starwood_slab",
		SlabBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLUE)
			.strength(2.2F, 3.5F)
			.sound(SoundType.WOOD),
		true
	);

	// Flora & Lighting
	public static final Block LUMINOUS_BLOSSOM = register(
		"luminous_blossom",
		props -> new LuminousBlossomBlock(AstralisEffects.STARLIGHT_BLESSING, 8.0F, props),
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_CYAN)
			.noCollision()
			.instabreak()
			.lightLevel(state -> 10)
			.sound(SoundType.GRASS)
			.pushReaction(PushReaction.DESTROY),
		true
	);

	public static final Block STARLIGHT_LANTERN = register(
		"starlight_lantern",
		Block::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_LIGHT_BLUE)
			.strength(1.5F)
			.lightLevel(state -> 15)
			.sound(SoundType.GLASS),
		true
	);

	// Functional / Mechanic Blocks
	public static final Block STARFORGE_ALTAR = register(
		"starforge_altar",
		StarforgeAltarBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_PURPLE)
			.strength(5.0F, 20.0F)
			.requiresCorrectToolForDrops()
			.noOcclusion()
			.lightLevel(state -> 11)
			.sound(SoundType.DEEPSLATE_BRICKS),
		true
	);

	public static final Block ASTRAL_PYLON = register(
		"astral_pylon",
		AstralPylonBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_CYAN)
			.strength(3.0F, 8.0F)
			.noOcclusion()
			.lightLevel(state -> 13)
			.sound(SoundType.AMETHYST),
		true
	);

	public static final Block GRAVITY_ANCHOR = register(
		"gravity_anchor",
		GravityAnchorBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLUE)
			.strength(4.5F, 12.0F)
			.requiresCorrectToolForDrops()
			.lightLevel(state -> state.getValue(GravityAnchorBlock.MODE) == 0 ? 2 : 12)
			.sound(SoundType.METAL),
		true
	);

	public static final Block ASTRAL_PORTAL = register(
		"astral_portal",
		AstralPortalBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_PURPLE)
			.noCollision()
			.strength(-1.0F, 3600000.0F)
			.noOcclusion()
			.lightLevel(state -> 14)
			.sound(SoundType.GLASS)
			.pushReaction(PushReaction.BLOCK),
		false
	);

	private AstralisBlocks() {}

	private static Block register(
		String name,
		Function<BlockBehaviour.Properties, Block> factory,
		BlockBehaviour.Properties properties,
		boolean registerItem
	) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, AstralisMod.id(name));
		Block block = factory.apply(properties.setId(blockKey));
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

		if (registerItem) {
			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, AstralisMod.id(name));
			Item.Properties itemProps = new Item.Properties().setId(itemKey).useBlockDescriptionPrefix();
			BlockItem blockItem = new BlockItem(block, itemProps);
			blockItem.registerBlocks(Item.BY_BLOCK, blockItem);
			Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
		}

		return block;
	}

	public static void initialize() {
		// Triggers static registration
	}
}
