package com.astralis.client.model;

import com.astralis.AstralisMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class StarwispModel extends EntityModel<LivingEntityRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(AstralisMod.id("starwisp"), "main");

	private final ModelPart core;
	private final ModelPart ring;

	public StarwispModel(ModelPart root) {
		super(root);
		this.core = root.getChild("core");
		this.ring = root.getChild("ring");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild(
			"core",
			CubeListBuilder.create()
				.texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F)
				.texOffs(24, 0).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 2.0F, 4.0F)
				.texOffs(24, 6).addBox(-2.0F, 3.0F, -2.0F, 4.0F, 2.0F, 4.0F),
			PartPose.offset(0.0F, 16.0F, 0.0F)
		);

		PartDefinition ring = root.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));
		ring.addOrReplaceChild("orb_n", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
		ring.addOrReplaceChild("orb_s", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, -1.0F, 5.0F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
		ring.addOrReplaceChild("orb_e", CubeListBuilder.create().texOffs(8, 14).addBox(5.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
		ring.addOrReplaceChild("orb_w", CubeListBuilder.create().texOffs(8, 14).addBox(-7.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);

		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		super.setupAnim(state);
		float t = state.ageInTicks;
		float bob = Mth.sin(t * 0.14F) * 1.6F;
		this.core.y = 16.0F + bob;
		this.core.yRot = t * 0.06F;
		this.ring.y = 16.0F + bob;
		this.ring.yRot = -t * 0.16F;
		this.ring.xRot = Mth.sin(t * 0.09F) * 0.35F;
	}
}
