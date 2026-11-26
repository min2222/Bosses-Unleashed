package com.min01.unleashed.entity.model;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations;
import com.min01.unleashed.entity.animation.CultistAnimation;
import com.min01.unleashed.entity.living.CultistEntity;
import com.min01.unleashed.util.UnleashedClientUtil;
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
import net.minecraft.resources.ResourceLocation;

public class CultistModel extends HierarchicalModel<CultistEntity> 
{
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "cultist"), "main");

	public final ModelPart root;
	public final ModelPart cultist;
	public final ModelPart torso;
	public final ModelPart body;
	public final ModelPart right_arm;
	public final ModelPart left_arm;
	public final ModelPart head;
	public final ModelPart lower_body;
	public final ModelPart left_leg;
	public final ModelPart right_leg;

	public CultistModel(ModelPart root) 
	{
		this.root = root.getChild("root");
		this.cultist = this.root.getChild("cultist");
		this.torso = this.cultist.getChild("torso");
		this.body = this.torso.getChild("body");
		this.right_arm = this.torso.getChild("right arm");
		this.left_arm = this.torso.getChild("left arm");
		this.head = this.torso.getChild("head");
		this.lower_body = this.cultist.getChild("lower_body");
		this.left_leg = this.lower_body.getChild("left leg");
		this.right_leg = this.lower_body.getChild("right leg");
	}

	public static LayerDefinition createBodyLayer()
	{
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition cultist = root.addOrReplaceChild("cultist", CubeListBuilder.create(), PartPose.offset(0.0F, -14.0F, 0.0F));

		PartDefinition torso = cultist.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(-1.0F, 2.0F, 0.0F));

		torso.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -6.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(32, 40).addBox(-4.0F, -6.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(1.0F, -6.0F, 0.0F));

		torso.addOrReplaceChild("right arm", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(48, 0).addBox(-4.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.24F)), PartPose.offset(-3.0F, -10.0F, 0.0F));

		torso.addOrReplaceChild("left arm", CubeListBuilder.create().texOffs(16, 32).addBox(0.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(60, 12).addBox(0.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.24F)), PartPose.offset(5.0F, -10.0F, 0.0F));

		torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(32, 24).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.25F)), PartPose.offset(1.0F, -12.0F, 0.0F));

		PartDefinition lower_body = cultist.addOrReplaceChild("lower_body", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, 0.0F));

		PartDefinition left_leg = lower_body.addOrReplaceChild("left leg", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 0.0F, 0.0F));

		left_leg.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(18, 51).addBox(-1.5F, -6.0F, -2.5F, 4.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 5.5F, 0.0F, 0.0F, 0.0F, -0.1745F));

		PartDefinition right_leg = lower_body.addOrReplaceChild("right leg", CubeListBuilder.create().texOffs(24, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 0.0F, 0.0F));

		right_leg.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 51).addBox(-2.5F, -6.0F, -2.5F, 4.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 5.5F, 0.0F, 0.0F, 0.0F, 0.1745F));

		return LayerDefinition.create(meshdefinition, 76, 70);
	}

	@Override
	public void setupAnim(CultistEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch)
	{
		this.root().getAllParts().forEach(ModelPart::resetPose);
		UnleashedClientUtil.animateHead(this.head, netHeadYaw, headPitch);

		float partialTicks = ageInTicks - entity.tickCount;
		float speed = entity.animationState.speed(partialTicks);
		float death = entity.deathState.speed(partialTicks);
		if(speed > 1.0F)
		{
			speed = 1.0F;
		}
		
		if(death > 1.0F)
		{
			death = 1.0F;
		}
		
		float animSpeed = Math.max(speed - death, 0.0F);
		float walkSpeed = Math.max(limbSwingAmount - animSpeed, 0.0F);
		
		float anim = Math.min(animSpeed * 1.0F, 1.0F);
		float dead = Math.min(death * 1.0F, 1.0F);
		float limb = Math.min(walkSpeed * 3.5F, 1.0F);
		
		float weight = 1.0F - Math.max(Math.max(anim, limb), dead);
		
		AdvancedKeyframeAnimations.animateIdle(this, entity.idleAnimationState, CultistAnimation.IDLE, ageInTicks, weight);
		AdvancedKeyframeAnimations.animate(this, entity.swingAnimationState, CultistAnimation.SWING, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.stabAnimationState, CultistAnimation.STAB, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.deathAnimationState, CultistAnimation.DEATH, ageInTicks, death, 1.0F);
		
		this.animateWalk(CultistAnimation.WALK, limbSwing, walkSpeed, 3.5F, 3.5F);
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