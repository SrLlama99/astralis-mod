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

public class NebulaStagModel extends EntityModel<LivingEntityRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(AstralisMod.id("nebula_stag"), "main");

	private final ModelPart head;
	private final ModelPart legFL;
	private final ModelPart legFR;
	private final ModelPart legBL;
	private final ModelPart legBR;

	public NebulaStagModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.legFL = root.getChild("leg_fl");
		this.legFR = root.getChild("leg_fr");
		this.legBL = root.getChild("leg_bl");
		this.legBR = root.getChild("leg_br");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild(
			"body",
			CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.5F, -4.0F, -9.0F, 9.0F, 8.0F, 18.0F)
				.texOffs(36, 0).addBox(-1.5F, -3.5F, 8.5F, 3.0F, 4.0F, 3.0F),
			PartPose.offset(0.0F, 10.0F, 0.0F)
		);

		PartDefinition head = root.addOrReplaceChild(
			"head",
			CubeListBuilder.create()
				.texOffs(0, 26).addBox(-2.5F, -10.0F, -3.0F, 5.0F, 10.0F, 5.0F)
				.texOffs(20, 26).addBox(-3.0F, -13.0F, -8.0F, 6.0F, 5.0F, 8.0F),
			PartPose.offset(0.0F, 8.0F, -7.5F)
		);

		// Glowing crystalline antlers!
		head.addOrReplaceChild(
			"antler_l",
			CubeListBuilder.create()
				.texOffs(48, 0).addBox(1.5F, -21.0F, -4.0F, 1.5F, 9.0F, 1.5F)
				.texOffs(48, 12).addBox(2.5F, -19.0F, -6.5F, 1.5F, 4.0F, 1.5F)
				.texOffs(48, 18).addBox(3.5F, -23.0F, -3.0F, 1.5F, 5.0F, 1.5F),
			PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.18F)
		);
		head.addOrReplaceChild(
			"antler_r",
			CubeListBuilder.create()
				.texOffs(48, 0).addBox(-3.0F, -21.0F, -4.0F, 1.5F, 9.0F, 1.5F)
				.texOffs(48, 12).addBox(-4.0F, -19.0F, -6.5F, 1.5F, 4.0F, 1.5F)
				.texOffs(48, 18).addBox(-5.0F, -23.0F, -3.0F, 1.5F, 5.0F, 1.5F),
			PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.18F)
		);

		CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F);
		root.addOrReplaceChild("leg_fl", leg, PartPose.offset(3.0F, 12.0F, -6.5F));
		root.addOrReplaceChild("leg_fr", leg, PartPose.offset(-3.0F, 12.0F, -6.5F));
		root.addOrReplaceChild("leg_bl", leg, PartPose.offset(3.0F, 12.0F, 6.5F));
		root.addOrReplaceChild("leg_br", leg, PartPose.offset(-3.0F, 12.0F, 6.5F));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		super.setupAnim(state);
		this.head.yRot = state.yRot * (Mth.PI / 180.0F);
		this.head.xRot = state.xRot * (Mth.PI / 180.0F);

		float walkPos = state.walkAnimationPos;
		float walkSpeed = state.walkAnimationSpeed;
		this.legFL.xRot = Mth.cos(walkPos * 0.6662F) * 1.1F * walkSpeed;
		this.legBR.xRot = Mth.cos(walkPos * 0.6662F) * 1.1F * walkSpeed;
		this.legFR.xRot = Mth.cos(walkPos * 0.6662F + Mth.PI) * 1.1F * walkSpeed;
		this.legBL.xRot = Mth.cos(walkPos * 0.6662F + Mth.PI) * 1.1F * walkSpeed;
	}
}
