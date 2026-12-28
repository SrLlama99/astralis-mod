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

public class AstralSentinelModel extends EntityModel<LivingEntityRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(AstralisMod.id("astral_sentinel"), "main");

	private final ModelPart monolith;
	private final ModelPart innerHalo;
	private final ModelPart outerHalo;

	public AstralSentinelModel(ModelPart root) {
		super(root);
		this.monolith = root.getChild("monolith");
		this.innerHalo = root.getChild("inner_halo");
		this.outerHalo = root.getChild("outer_halo");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild(
			"monolith",
			CubeListBuilder.create()
				.texOffs(0, 0).addBox(-6.0F, -16.0F, -6.0F, 12.0F, 24.0F, 12.0F)
				.texOffs(0, 36).addBox(-4.0F, -22.0F, -4.0F, 8.0F, 6.0F, 8.0F)
				.texOffs(32, 36).addBox(-4.0F, 8.0F, -4.0F, 8.0F, 6.0F, 8.0F),
			PartPose.offset(0.0F, 4.0F, 0.0F)
		);

		PartDefinition inner = root.addOrReplaceChild("inner_halo", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, 0.0F));
		inner.addOrReplaceChild("in_1", CubeListBuilder.create().texOffs(48, 0).addBox(-2.0F, -10.0F, -13.0F, 4.0F, 14.0F, 3.0F), PartPose.ZERO);
		inner.addOrReplaceChild("in_2", CubeListBuilder.create().texOffs(48, 0).addBox(-2.0F, -10.0F, 10.0F, 4.0F, 14.0F, 3.0F), PartPose.ZERO);
		inner.addOrReplaceChild("in_3", CubeListBuilder.create().texOffs(48, 18).addBox(-13.0F, -10.0F, -2.0F, 3.0F, 14.0F, 4.0F), PartPose.ZERO);
		inner.addOrReplaceChild("in_4", CubeListBuilder.create().texOffs(48, 18).addBox(10.0F, -10.0F, -2.0F, 3.0F, 14.0F, 4.0F), PartPose.ZERO);

		PartDefinition outer = root.addOrReplaceChild("outer_halo", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, 0.0F));
		outer.addOrReplaceChild("out_1", CubeListBuilder.create().texOffs(0, 52).addBox(-16.0F, -2.0F, -16.0F, 32.0F, 3.0F, 3.0F), PartPose.ZERO);
		outer.addOrReplaceChild("out_2", CubeListBuilder.create().texOffs(0, 52).addBox(-16.0F, -2.0F, 13.0F, 32.0F, 3.0F, 3.0F), PartPose.ZERO);

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		super.setupAnim(state);
		float t = state.ageInTicks;
		float hover = Mth.sin(t * 0.08F) * 2.2F;

		this.monolith.y = 4.0F + hover;
		this.monolith.yRot = state.yRot * (Mth.PI / 180.0F) * 0.4F;

		this.innerHalo.y = 2.0F + hover;
		this.innerHalo.yRot = t * 0.08F;

		this.outerHalo.y = 2.0F + hover;
		this.outerHalo.yRot = -t * 0.05F;
		this.outerHalo.xRot = Mth.sin(t * 0.04F) * 0.4F;
		this.outerHalo.zRot = Mth.cos(t * 0.04F) * 0.35F;
	}
}
