package com.astralis.registry;

import com.astralis.AstralisMod;
import com.astralis.item.AstralKeyItem;
import com.astralis.item.AstralitePickaxeItem;
import com.astralis.item.AstraliteSwordItem;
import com.astralis.item.CelestialAstrolabeItem;
import com.astralis.item.ChronoHourglassItem;
import com.astralis.item.GravityTalismanItem;
import com.astralis.item.RiftBlinkBladeItem;
import com.astralis.item.StardustElixirItem;
import com.astralis.item.StarfruitItem;
import com.astralis.item.StarlightStaffItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.function.Function;

public final class AstralisItems {
	// Raw Materials & Crafting Components
	public static final Item RAW_ASTRALITE = register("raw_astralite", Item::new, new Item.Properties());
	public static final Item ASTRALITE_INGOT = register("astralite_ingot", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item NEBULITE_SHARD = register("nebulite_shard", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item VOID_ESSENCE = register("void_essence", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item STARDUST = register("stardust", Item::new, new Item.Properties());
	public static final Item CELESTIAL_CORE = register("celestial_core", Item::new, new Item.Properties().stacksTo(16).rarity(Rarity.RARE));
	public static final Item HEART_OF_THE_COSMOS = register("heart_of_the_cosmos", Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));

	// Astralite Tools & Weapons
	public static final Item ASTRALITE_SWORD = register(
		"astralite_sword",
		AstraliteSwordItem::new,
		new Item.Properties().sword(AstralisMaterials.ASTRALITE_TOOL, 3.0F, -2.2F).fireResistant().rarity(Rarity.RARE)
	);
	public static final Item ASTRALITE_PICKAXE = register(
		"astralite_pickaxe",
		AstralitePickaxeItem::new,
		new Item.Properties().pickaxe(AstralisMaterials.ASTRALITE_TOOL, 1.0F, -2.8F).fireResistant().rarity(Rarity.RARE)
	);
	public static final Item ASTRALITE_AXE = register(
		"astralite_axe",
		Item::new,
		new Item.Properties().axe(AstralisMaterials.ASTRALITE_TOOL, 5.5F, -2.9F).fireResistant().rarity(Rarity.RARE)
	);
	public static final Item ASTRALITE_SHOVEL = register(
		"astralite_shovel",
		Item::new,
		new Item.Properties().shovel(AstralisMaterials.ASTRALITE_TOOL, 1.5F, -3.0F).fireResistant().rarity(Rarity.RARE)
	);
	public static final Item ASTRALITE_HOE = register(
		"astralite_hoe",
		Item::new,
		new Item.Properties().hoe(AstralisMaterials.ASTRALITE_TOOL, -4.0F, 0.0F).fireResistant().rarity(Rarity.RARE)
	);

	// Astralite Armor Set
	public static final Item ASTRALITE_HELMET = register(
		"astralite_helmet",
		Item::new,
		new Item.Properties().humanoidArmor(AstralisMaterials.ASTRALITE_ARMOR, ArmorType.HELMET).fireResistant().rarity(Rarity.RARE)
	);
	public static final Item ASTRALITE_CHESTPLATE = register(
		"astralite_chestplate",
		Item::new,
		new Item.Properties().humanoidArmor(AstralisMaterials.ASTRALITE_ARMOR, ArmorType.CHESTPLATE).fireResistant().rarity(Rarity.RARE)
	);
	public static final Item ASTRALITE_LEGGINGS = register(
		"astralite_leggings",
		Item::new,
		new Item.Properties().humanoidArmor(AstralisMaterials.ASTRALITE_ARMOR, ArmorType.LEGGINGS).fireResistant().rarity(Rarity.RARE)
	);
	public static final Item ASTRALITE_BOOTS = register(
		"astralite_boots",
		Item::new,
		new Item.Properties().humanoidArmor(AstralisMaterials.ASTRALITE_ARMOR, ArmorType.BOOTS).fireResistant().rarity(Rarity.RARE)
	);

	// Cosmic Relics & Active Items
	public static final Item STARLIGHT_STAFF = register(
		"starlight_staff",
		StarlightStaffItem::new,
		new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)
	);
	public static final Item RIFT_BLINK_BLADE = register(
		"rift_blink_blade",
		RiftBlinkBladeItem::new,
		new Item.Properties().sword(AstralisMaterials.ASTRALITE_TOOL, 4.5F, -2.0F).fireResistant().rarity(Rarity.EPIC)
	);
	public static final Item CHRONO_HOURGLASS = register(
		"chrono_hourglass",
		ChronoHourglassItem::new,
		new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)
	);
	public static final Item ASTRAL_KEY = register(
		"astral_key",
		AstralKeyItem::new,
		new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE)
	);
	public static final Item CELESTIAL_ASTROLABE = register(
		"celestial_astrolabe",
		CelestialAstrolabeItem::new,
		new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE)
	);
	public static final Item GRAVITY_TALISMAN = register(
		"gravity_talisman",
		GravityTalismanItem::new,
		new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE)
	);

	// Consumables
	public static final Item STARFRUIT = register(
		"starfruit",
		StarfruitItem::new,
		new Item.Properties()
			.food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).alwaysEdible().build())
			.rarity(Rarity.UNCOMMON)
	);
	public static final Item STARDUST_ELIXIR = register(
		"stardust_elixir",
		StardustElixirItem::new,
		new Item.Properties()
			.stacksTo(16)
			.food(
				new FoodProperties.Builder().nutrition(2).saturationModifier(0.4F).alwaysEdible().build(),
				Consumables.DEFAULT_DRINK
			)
			.rarity(Rarity.RARE)
	);

	// Spawn Eggs
	public static final Item STARWISP_SPAWN_EGG = register(
		"starwisp_spawn_egg",
		SpawnEggItem::new,
		new Item.Properties().spawnEgg(AstralisEntities.STARWISP)
	);
	public static final Item NEBULA_STAG_SPAWN_EGG = register(
		"nebula_stag_spawn_egg",
		SpawnEggItem::new,
		new Item.Properties().spawnEgg(AstralisEntities.NEBULA_STAG)
	);
	public static final Item VOID_STALKER_SPAWN_EGG = register(
		"void_stalker_spawn_egg",
		SpawnEggItem::new,
		new Item.Properties().spawnEgg(AstralisEntities.VOID_STALKER)
	);
	public static final Item ASTRAL_SENTINEL_SPAWN_EGG = register(
		"astral_sentinel_spawn_egg",
		SpawnEggItem::new,
		new Item.Properties().spawnEgg(AstralisEntities.ASTRAL_SENTINEL)
	);

	private AstralisItems() {}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, AstralisMod.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void initialize() {
		// Triggers static registration
	}
}
