package com.astralis.client.renderer;

import com.astralis.AstralisMod;
import com.astralis.client.model.NebulaStagModel;
import com.astralis.entity.NebulaStagEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class NebulaStagRenderer extends MobRenderer<NebulaStagEntity, LivingEntityRenderState, NebulaStagModel> {
	private static final Identifier TEXTURE = AstralisMod.id("textures/entity/nebula_stag.png");

	public NebulaStagRenderer(EntityRendererProvider.Context context) {
		super(context, new NebulaStagModel(context.bakeLayer(NebulaStagModel.LAYER_LOCATION)), 0.7F);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return TEXTURE;
	}
}
