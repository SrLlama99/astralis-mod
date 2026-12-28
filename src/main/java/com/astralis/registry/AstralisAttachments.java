package com.astralis.registry;

import com.astralis.AstralisMod;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;

public final class AstralisAttachments {
	public static final int MAX_RESONANCE = 1000;

	public static final AttachmentType<Integer> ASTRAL_RESONANCE = AttachmentRegistry.create(
		AstralisMod.id("astral_resonance"),
		builder -> builder
			.initializer(() -> 100)
			.persistent(Codec.INT)
			.copyOnDeath()
			.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly())
	);

	private AstralisAttachments() {}

	public static void initialize() {
		// Triggers static initialization and attachment registration
	}
}
