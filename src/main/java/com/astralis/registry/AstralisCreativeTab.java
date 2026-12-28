package com.astralis.registry;

import com.astralis.AstralisMod;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

public final class AstralisCreativeTab {
	public static final ResourceKey<CreativeModeTab> ASTRALIS_TAB_KEY = ResourceKey.create(
		Registries.CREATIVE_MODE_TAB,
		AstralisMod.id("astralis_tab")
	);

	public static final CreativeModeTab ASTRALIS_TAB = Registry.register(
		BuiltInRegistries.CREATIVE_MODE_TAB,
		ASTRALIS_TAB_KEY,
		FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.astralis.astralis_tab"))
			.icon(() -> new ItemStack(AstralisItems.HEART_OF_THE_COSMOS))
			.displayItems((params, output) -> {
				// Relics & Active Items
				output.accept(AstralisItems.ASTRAL_KEY);
				output.accept(AstralisItems.STARLIGHT_STAFF);
				output.accept(AstralisItems.RIFT_BLINK_BLADE);
				output.accept(AstralisItems.CHRONO_HOURGLASS);
				output.accept(AstralisItems.CELESTIAL_ASTROLABE);
				output.accept(AstralisItems.GRAVITY_TALISMAN);

				// Tools & Armor
				output.accept(AstralisItems.ASTRALITE_SWORD);
				output.accept(AstralisItems.ASTRALITE_PICKAXE);
				output.accept(AstralisItems.ASTRALITE_AXE);
				output.accept(AstralisItems.ASTRALITE_SHOVEL);
				output.accept(AstralisItems.ASTRALITE_HOE);
				output.accept(AstralisItems.ASTRALITE_HELMET);
				output.accept(AstralisItems.ASTRALITE_CHESTPLATE);
				output.accept(AstralisItems.ASTRALITE_LEGGINGS);
				output.accept(AstralisItems.ASTRALITE_BOOTS);

				// Materials & Consumables
				output.accept(AstralisItems.RAW_ASTRALITE);
				output.accept(AstralisItems.ASTRALITE_INGOT);
				output.accept(AstralisItems.NEBULITE_SHARD);
				output.accept(AstralisItems.VOID_ESSENCE);
				output.accept(AstralisItems.STARDUST);
				output.accept(AstralisItems.CELESTIAL_CORE);
				output.accept(AstralisItems.HEART_OF_THE_COSMOS);
				output.accept(AstralisItems.STARFRUIT);
				output.accept(AstralisItems.STARDUST_ELIXIR);

				// Functional & Building Blocks
				output.accept(AstralisBlocks.STARFORGE_ALTAR);
				output.accept(AstralisBlocks.ASTRAL_PYLON);
				output.accept(AstralisBlocks.GRAVITY_ANCHOR);
				output.accept(AstralisBlocks.STARLIGHT_LANTERN);
				output.accept(AstralisBlocks.ASTRALITE_ORE);
				output.accept(AstralisBlocks.DEEPSLATE_ASTRALITE_ORE);
				output.accept(AstralisBlocks.VOIDSTONE_ASTRALITE_ORE);
				output.accept(AstralisBlocks.ASTRALITE_BLOCK);
				output.accept(AstralisBlocks.NEBULITE_BLOCK);
				output.accept(AstralisBlocks.NEBULITE_CLUSTER);
				output.accept(AstralisBlocks.METEORITE_ROCK);
				output.accept(AstralisBlocks.ASTRAL_TURF);
				output.accept(AstralisBlocks.ASTRAL_SOIL);
				output.accept(AstralisBlocks.VOIDSTONE);
				output.accept(AstralisBlocks.VOIDSTONE_BRICKS);
				output.accept(AstralisBlocks.CHISELED_VOIDSTONE);
				output.accept(AstralisBlocks.STARWOOD_LOG);
				output.accept(AstralisBlocks.STARWOOD_PLANKS);
				output.accept(AstralisBlocks.STARWOOD_STAIRS);
				output.accept(AstralisBlocks.STARWOOD_SLAB);
				output.accept(AstralisBlocks.STARWOOD_LEAVES);
				output.accept(AstralisBlocks.STARWOOD_SAPLING);
				output.accept(AstralisBlocks.LUMINOUS_BLOSSOM);

				// Spawn Eggs
				output.accept(AstralisItems.STARWISP_SPAWN_EGG);
				output.accept(AstralisItems.NEBULA_STAG_SPAWN_EGG);
				output.accept(AstralisItems.VOID_STALKER_SPAWN_EGG);
				output.accept(AstralisItems.ASTRAL_SENTINEL_SPAWN_EGG);
			})
			.build()
	);

	private AstralisCreativeTab() {}

	public static void initialize() {
		// Also expose Astralis items in their corresponding vanilla Creative tabs for quick access
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
			entries.accept(AstralisItems.ASTRALITE_SWORD);
			entries.accept(AstralisItems.RIFT_BLINK_BLADE);
			entries.accept(AstralisItems.STARLIGHT_STAFF);
			entries.accept(AstralisItems.ASTRALITE_HELMET);
			entries.accept(AstralisItems.ASTRALITE_CHESTPLATE);
			entries.accept(AstralisItems.ASTRALITE_LEGGINGS);
			entries.accept(AstralisItems.ASTRALITE_BOOTS);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
			entries.accept(AstralisItems.ASTRALITE_PICKAXE);
			entries.accept(AstralisItems.ASTRALITE_AXE);
			entries.accept(AstralisItems.ASTRALITE_SHOVEL);
			entries.accept(AstralisItems.ASTRALITE_HOE);
			entries.accept(AstralisItems.ASTRAL_KEY);
			entries.accept(AstralisItems.CHRONO_HOURGLASS);
			entries.accept(AstralisItems.CELESTIAL_ASTROLABE);
			entries.accept(AstralisItems.GRAVITY_TALISMAN);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
			entries.accept(AstralisBlocks.ASTRALITE_BLOCK);
			entries.accept(AstralisBlocks.NEBULITE_BLOCK);
			entries.accept(AstralisBlocks.VOIDSTONE);
			entries.accept(AstralisBlocks.VOIDSTONE_BRICKS);
			entries.accept(AstralisBlocks.CHISELED_VOIDSTONE);
			entries.accept(AstralisBlocks.METEORITE_ROCK);
			entries.accept(AstralisBlocks.STARWOOD_LOG);
			entries.accept(AstralisBlocks.STARWOOD_PLANKS);
			entries.accept(AstralisBlocks.STARWOOD_STAIRS);
			entries.accept(AstralisBlocks.STARWOOD_SLAB);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries -> {
			entries.accept(AstralisBlocks.ASTRALITE_ORE);
			entries.accept(AstralisBlocks.DEEPSLATE_ASTRALITE_ORE);
			entries.accept(AstralisBlocks.VOIDSTONE_ASTRALITE_ORE);
			entries.accept(AstralisBlocks.ASTRAL_TURF);
			entries.accept(AstralisBlocks.ASTRAL_SOIL);
			entries.accept(AstralisBlocks.NEBULITE_CLUSTER);
			entries.accept(AstralisBlocks.STARWOOD_LEAVES);
			entries.accept(AstralisBlocks.STARWOOD_SAPLING);
			entries.accept(AstralisBlocks.LUMINOUS_BLOSSOM);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
			entries.accept(AstralisBlocks.STARFORGE_ALTAR);
			entries.accept(AstralisBlocks.ASTRAL_PYLON);
			entries.accept(AstralisBlocks.GRAVITY_ANCHOR);
			entries.accept(AstralisBlocks.STARLIGHT_LANTERN);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries -> {
			entries.accept(AstralisItems.STARFRUIT);
			entries.accept(AstralisItems.STARDUST_ELIXIR);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
			entries.accept(AstralisItems.RAW_ASTRALITE);
			entries.accept(AstralisItems.ASTRALITE_INGOT);
			entries.accept(AstralisItems.NEBULITE_SHARD);
			entries.accept(AstralisItems.VOID_ESSENCE);
			entries.accept(AstralisItems.STARDUST);
			entries.accept(AstralisItems.CELESTIAL_CORE);
			entries.accept(AstralisItems.HEART_OF_THE_COSMOS);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> {
			entries.accept(AstralisItems.STARWISP_SPAWN_EGG);
			entries.accept(AstralisItems.NEBULA_STAG_SPAWN_EGG);
			entries.accept(AstralisItems.VOID_STALKER_SPAWN_EGG);
			entries.accept(AstralisItems.ASTRAL_SENTINEL_SPAWN_EGG);
		});
	}
}
