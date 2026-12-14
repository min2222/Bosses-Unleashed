package com.min01.unleashed.entity.model;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.util.ClientUtil;
import com.min01.unleashed.entity.animation.JellyfishAnimation;
import com.min01.unleashed.entity.living.MiniJellyfishEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class MiniJellyfishModel extends HierarchicalModel<MiniJellyfishEntity>
{
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(BossesUnleashed.location("mini_jellyfish"), "main");
	private final ModelPart root;
	private final ModelPart jellyfish;

	public MiniJellyfishModel(ModelPart root) 
	{
		this.root = root.getChild("root");
		this.jellyfish = this.root.getChild("jellyfish");
	}

	public static LayerDefinition createBodyLayer() 
	{
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		root.addOrReplaceChild("jellyfish", CubeListBuilder.create().texOffs(42, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(0, 16).addBox(-6.0F, -3.0F, -6.0F, 12.0F, 6.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-7.0F, 3.0F, -7.0F, 14.0F, 2.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(0, 41).addBox(-5.0F, 4.0F, -5.0F, 10.0F, 13.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -5.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(MiniJellyfishEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) 
	{
		this.root().getAllParts().forEach(ModelPart::resetPose);

		float xRot = Mth.lerp(entity.getAnimationTick() / 10.0F, 0.0F, 90.0F);
		if(entity.getAnimationTick() > 10)
		{
			xRot = Mth.lerp((20 - entity.getAnimationTick()) / 10.0F, 0.0F, 90.0F);
		}
		ClientUtil.animateHead(this.jellyfish, netHeadYaw, headPitch + xRot);
		this.animate(entity.swimAnimationState, JellyfishAnimation.SWIM, ageInTicks);
	}
	
	@Override
	public ModelPart root() 
	{
		return this.root;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha)
	{
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}