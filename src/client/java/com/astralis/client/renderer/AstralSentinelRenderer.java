package com.astralis.client.renderer;

import com.astralis.AstralisMod;
import com.astralis.client.model.AstralSentinelModel;
import com.astralis.entity.AstralSentinelEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class AstralSentinelRenderer extends MobRenderer<AstralSentinelEntity, LivingEntityRenderState, AstralSentinelModel> {
	private static final Identifier TEXTURE = AstralisMod.id("textures/entity/astral_sentinel.png");

	public AstralSentinelRenderer(EntityRendererProvider.Context context) {
		super(context, new AstralSentinelModel(context.bakeLayer(AstralSentinelModel.LAYER_LOCATION)), 1.1F);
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
	protected int getBlockLightLevel(AstralSentinelEntity entity, BlockPos pos) {
		return 15;
	}
}
