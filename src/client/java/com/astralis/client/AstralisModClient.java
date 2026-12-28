package com.astralis.client;

import com.astralis.AstralisMod;
import com.astralis.client.hud.AstralResonanceHud;
import com.astralis.client.model.AstralSentinelModel;
import com.astralis.client.model.NebulaStagModel;
import com.astralis.client.model.StarwispModel;
import com.astralis.client.model.VoidStalkerModel;
import com.astralis.client.renderer.AstralSentinelRenderer;
import com.astralis.client.renderer.NebulaStagRenderer;
import com.astralis.client.renderer.StarwispRenderer;
import com.astralis.client.renderer.VoidStalkerRenderer;
import com.astralis.registry.AstralisEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class AstralisModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Register custom 3D model layers
		ModelLayerRegistry.registerModelLayer(StarwispModel.LAYER_LOCATION, StarwispModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(NebulaStagModel.LAYER_LOCATION, NebulaStagModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(VoidStalkerModel.LAYER_LOCATION, VoidStalkerModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(AstralSentinelModel.LAYER_LOCATION, AstralSentinelModel::createBodyLayer);

		// Register entity renderers
		EntityRendererRegistry.register(AstralisEntities.STARWISP, StarwispRenderer::new);
		EntityRendererRegistry.register(AstralisEntities.NEBULA_STAG, NebulaStagRenderer::new);
		EntityRendererRegistry.register(AstralisEntities.VOID_STALKER, VoidStalkerRenderer::new);
		EntityRendererRegistry.register(AstralisEntities.ASTRAL_SENTINEL, AstralSentinelRenderer::new);
		EntityRendererRegistry.register(AstralisEntities.STARLIGHT_ORB, ctx -> new ThrownItemRenderer<>(ctx, 1.4F, true));
		EntityRendererRegistry.register(AstralisEntities.ASTRAL_METEOR, ctx -> new ThrownItemRenderer<>(ctx, 2.8F, true));

		// Register Astral Resonance HUD bar
		HudElementRegistry.attachElementAfter(
			VanillaHudElements.EXPERIENCE_LEVEL,
			AstralisMod.id("astral_resonance_hud"),
			AstralResonanceHud::render
		);

		AstralisMod.LOGGER.info("Astralis client rendering & HUD initialized!");
	}
}
