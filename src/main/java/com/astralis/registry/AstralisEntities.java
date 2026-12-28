package com.astralis.registry;

import com.astralis.AstralisMod;
import com.astralis.entity.AstralMeteorEntity;
import com.astralis.entity.AstralSentinelEntity;
import com.astralis.entity.NebulaStagEntity;
import com.astralis.entity.StarlightOrbEntity;
import com.astralis.entity.StarwispEntity;
import com.astralis.entity.VoidStalkerEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class AstralisEntities {
	public static final EntityType<StarwispEntity> STARWISP = register(
		"starwisp",
		EntityType.Builder.of(StarwispEntity::new, MobCategory.CREATURE)
			.sized(0.6F, 0.8F)
			.clientTrackingRange(8)
	);

	public static final EntityType<NebulaStagEntity> NEBULA_STAG = register(
		"nebula_stag",
		EntityType.Builder.of(NebulaStagEntity::new, MobCategory.CREATURE)
			.sized(1.1F, 1.85F)
			.passengerAttachments(1.55F)
			.clientTrackingRange(10)
	);

	public static final EntityType<VoidStalkerEntity> VOID_STALKER = register(
		"void_stalker",
		EntityType.Builder.of(VoidStalkerEntity::new, MobCategory.MONSTER)
			.sized(0.75F, 2.2F)
			.clientTrackingRange(10)
	);

	public static final EntityType<AstralSentinelEntity> ASTRAL_SENTINEL = register(
		"astral_sentinel",
		EntityType.Builder.of(AstralSentinelEntity::new, MobCategory.MONSTER)
			.sized(1.6F, 3.2F)
			.fireImmune()
			.clientTrackingRange(16)
	);

	public static final EntityType<StarlightOrbEntity> STARLIGHT_ORB = register(
		"starlight_orb",
		EntityType.Builder.<StarlightOrbEntity>of(StarlightOrbEntity::new, MobCategory.MISC)
			.sized(0.4F, 0.4F)
			.clientTrackingRange(8)
			.updateInterval(5)
	);

	public static final EntityType<AstralMeteorEntity> ASTRAL_METEOR = register(
		"astral_meteor",
		EntityType.Builder.<AstralMeteorEntity>of(AstralMeteorEntity::new, MobCategory.MISC)
			.sized(0.9F, 0.9F)
			.fireImmune()
			.clientTrackingRange(16)
			.updateInterval(4)
	);

	private AstralisEntities() {}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, AstralisMod.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(STARWISP, StarwispEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(NEBULA_STAG, NebulaStagEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(VOID_STALKER, VoidStalkerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ASTRAL_SENTINEL, AstralSentinelEntity.createAttributes());
	}
}
