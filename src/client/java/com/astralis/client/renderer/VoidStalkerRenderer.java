package com.astralis.client.renderer;

import com.astralis.AstralisMod;
import com.astralis.client.model.VoidStalkerModel;
import com.astralis.entity.VoidStalkerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class VoidStalkerRenderer extends MobRenderer<VoidStalkerEntity, LivingEntityRenderState, VoidStalkerModel> {
	private static final Identifier TEXTURE = AstralisMod.id("textures/entity/void_stalker.png");

	public VoidStalkerRenderer(EntityRendererProvider.Context context) {
		super(context, new VoidStalkerModel(context.bakeLayer(VoidStalkerModel.LAYER_LOCATION)), 0.55F);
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
