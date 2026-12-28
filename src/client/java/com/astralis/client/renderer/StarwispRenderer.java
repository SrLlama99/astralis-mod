package com.astralis.client.renderer;

import com.astralis.AstralisMod;
import com.astralis.client.model.StarwispModel;
import com.astralis.entity.StarwispEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class StarwispRenderer extends MobRenderer<StarwispEntity, LivingEntityRenderState, StarwispModel> {
	private static final Identifier TEXTURE = AstralisMod.id("textures/entity/starwisp.png");

	public StarwispRenderer(EntityRendererProvider.Context context) {
		super(context, new StarwispModel(context.bakeLayer(StarwispModel.LAYER_LOCATION)), 0.35F);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return TEXTURE;
	}

	@Override
	protected int getBlockLightLevel(StarwispEntity entity, BlockPos pos) {
		return 15;
	}
}
