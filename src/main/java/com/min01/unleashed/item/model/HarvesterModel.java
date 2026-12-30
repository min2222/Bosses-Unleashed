package com.min01.unleashed.item.model;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.item.AnimatableItemModel;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;

public class HarvesterModel extends AnimatableItemModel
{
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(BossesUnleashed.location("harvester"), "main");

	public final ModelPart root;
	public final ModelPart scythe;

	public HarvesterModel(ModelPart root) 
	{
		super(RenderType::entityCutoutNoCull);
		this.root = root.getChild("root");
		this.scythe = this.root.getChild("scythe");
	}

	public static LayerDefinition createBodyLayer() 
	{
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, -1.5708F, 0.0F, 0.0F));

		PartDefinition scythe = root.addOrReplaceChild("scythe", CubeListBuilder.create().texOffs(76, 77).addBox(0.0F, -12.5F, -42.1667F, 0.0F, 25.0F, 26.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		scythe.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(18, 18).addBox(-1.0F, -1.0F, -16.5F, 2.0F, 2.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-1.0F, -1.0F, -4.5F, 2.0F, 2.0F, 30.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.5F, -13.6667F, 0.0F, 0.0F, -3.1416F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}
	
	@Override
	public void setupAnim(ItemStack stack, float ageInTicks)
	{
		this.root().getAllParts().forEach(ModelPart::resetPose);
		Minecraft minecraft = Minecraft.getInstance();
		PlayerAnimator animator = PlayerAnimation.getAnimator(minecraft.player);
		if(animator != null)
		{
			if(animator.isAnimationPlaying(2))
			{
				this.scythe.z += 7;
			}
			animator.animate(this, ageInTicks);
		}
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