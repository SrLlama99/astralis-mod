package com.astralis;

import com.astralis.mechanic.AstralResonanceManager;
import com.astralis.registry.AstralisAttachments;
import com.astralis.registry.AstralisBlockEntities;
import com.astralis.registry.AstralisBlocks;
import com.astralis.registry.AstralisCreativeTab;
import com.astralis.registry.AstralisEffects;
import com.astralis.registry.AstralisEntities;
import com.astralis.registry.AstralisItems;
import com.astralis.registry.AstralisWorldgen;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AstralisMod implements ModInitializer {
	public static final String MOD_ID = "astralis";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		AstralisAttachments.initialize();
		AstralisEffects.initialize();
		AstralisBlocks.initialize();
		AstralisBlockEntities.initialize();
		AstralisEntities.initialize();
		AstralisItems.initialize();
		AstralisCreativeTab.initialize();
		AstralisWorldgen.initialize();

		ServerTickEvents.END_SERVER_TICK.register(AstralResonanceManager::onServerTick);

		LOGGER.info("Astralis: Echoes of the Astral Rift initialized!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
