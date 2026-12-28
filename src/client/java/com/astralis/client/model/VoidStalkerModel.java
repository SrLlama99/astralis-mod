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

public class VoidStalkerModel extends EntityModel<LivingEntityRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(AstralisMod.id("void_stalker"), "main");

	private final ModelPart head;
	private final ModelPart armL;
	private final ModelPart armR;
	private final ModelPart legL;
	private final ModelPart legR;

	public VoidStalkerModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.armL = root.getChild("arm_l");
		this.armR = root.getChild("arm_r");
		this.legL = root.getChild("leg_l");
		this.legR = root.getChild("leg_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild(
			"head",
			CubeListBuilder.create()
				.texOffs(0, 0).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F)
				.texOffs(28, 0).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 3.0F, 4.0F),
			PartPose.offset(0.0F, -5.0F, 0.0F)
		);

		root.addOrReplaceChild(
			"body",
			CubeListBuilder.create()
				.texOffs(0, 16).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 13.0F, 5.0F)
				.texOffs(28, 16).addBox(-1.5F, 2.0F, 2.5F, 3.0F, 8.0F, 2.0F),
			PartPose.offset(0.0F, -5.0F, 0.0F)
		);

		CubeListBuilder arm = CubeListBuilder.create().texOffs(40, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 18.0F, 3.0F);
		root.addOrReplaceChild("arm_l", arm, PartPose.offset(5.5F, -4.0F, 0.0F));
		root.addOrReplaceChild("arm_r", arm, PartPose.offset(-5.5F, -4.0F, 0.0F));

		CubeListBuilder leg = CubeListBuilder.create().texOffs(40, 24).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F);
		root.addOrReplaceChild("leg_l", leg, PartPose.offset(2.2F, 8.0F, 0.0F));
		root.addOrReplaceChild("leg_r", leg, PartPose.offset(-2.2F, 8.0F, 0.0F));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		super.setupAnim(state);
		this.head.yRot = state.yRot * (Mth.PI / 180.0F);
		this.head.xRot = state.xRot * (Mth.PI / 180.0F);

		float walkPos = state.walkAnimationPos;
		float walkSpeed = state.walkAnimationSpeed;
		this.legL.xRot = Mth.cos(walkPos * 0.6662F) * 1.2F * walkSpeed;
		this.legR.xRot = Mth.cos(walkPos * 0.6662F + Mth.PI) * 1.2F * walkSpeed;
		this.armL.xRot = Mth.cos(walkPos * 0.6662F + Mth.PI) * 1.1F * walkSpeed - 0.25F;
		this.armR.xRot = Mth.cos(walkPos * 0.6662F) * 1.1F * walkSpeed - 0.25F;
	}
}
