package com.astralis.registry;

import com.astralis.AstralisMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

public final class AstralisMaterials {
	public static final TagKey<Item> REPAIRS_ASTRALITE = TagKey.create(
		Registries.ITEM,
		AstralisMod.id("repairs_astralite")
	);

	public static final ResourceKey<EquipmentAsset> ASTRALITE_EQUIPMENT_ASSET = ResourceKey.create(
		EquipmentAssets.ROOT_ID,
		AstralisMod.id("astralite")
	);

	public static final ToolMaterial ASTRALITE_TOOL = new ToolMaterial(
		BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
		2450,
		10.0F,
		4.5F,
		20,
		REPAIRS_ASTRALITE
	);

	public static final ArmorMaterial ASTRALITE_ARMOR = new ArmorMaterial(
		42,
		Map.of(
			ArmorType.BOOTS, 4,
			ArmorType.LEGGINGS, 7,
			ArmorType.CHESTPLATE, 9,
			ArmorType.HELMET, 4,
			ArmorType.BODY, 11
		),
		20,
		SoundEvents.ARMOR_EQUIP_NETHERITE,
		3.5F,
		0.15F,
		REPAIRS_ASTRALITE,
		ASTRALITE_EQUIPMENT_ASSET
	);

	private AstralisMaterials() {}
}
