package com.min01.unleashed.entity.model;

import org.joml.Vector3f;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.animation.CultistShamanAnimation;
import com.min01.unleashed.entity.living.CultistShamanEntity;
import com.min01.unleashed.util.UnleashedClientUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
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
import net.minecraft.world.entity.AnimationState;

public class CultistShamanModel extends HierarchicalModel<CultistShamanEntity>
{
	private static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "cultist_shaman"), "main");

	public final ModelPart root;
	public final ModelPart shaman;
	public final ModelPart torso;
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart right_arm;
	public final ModelPart weapon;
	public final ModelPart left_arm;
	public final ModelPart lower_body;
	public final ModelPart left_leg;
	public final ModelPart right_leg;

	public CultistShamanModel(ModelPart root) 
	{
		this.root = root.getChild("root");
		this.shaman = this.root.getChild("shaman");
		this.torso = this.shaman.getChild("torso");
		this.body = this.torso.getChild("body");
		this.head = this.torso.getChild("head");
		this.right_arm = this.torso.getChild("right arm");
		this.weapon = this.right_arm.getChild("weapon");
		this.left_arm = this.torso.getChild("left arm");
		this.lower_body = this.shaman.getChild("lower-body");
		this.left_leg = this.lower_body.getChild("left leg");
		this.right_leg = this.lower_body.getChild("right leg");
	}

	public static LayerDefinition createBodyLayer()
	{
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition shaman = root.addOrReplaceChild("shaman", CubeListBuilder.create(), PartPose.offset(1.0F, -12.0F, 0.0F));

		PartDefinition torso = shaman.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(-1.0F, 0.0F, 0.0F));

		torso.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 40).addBox(-4.0F, -6.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F))
		.texOffs(0, 16).addBox(-4.0F, -6.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.0F, 0.0F));

		torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(32, 24).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, -12.0F, 0.0F));

		PartDefinition right_arm = torso.addOrReplaceChild("right arm", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(48, 0).addBox(-4.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.24F)), PartPose.offset(-4.0F, -10.0F, 0.0F));

		right_arm.addOrReplaceChild("weapon", CubeListBuilder.create().texOffs(37, 49).addBox(-1.0F, -1.0F, -13.0F, 2.0F, 2.0F, 19.0F, new CubeDeformation(0.0F))
		.texOffs(60, 40).addBox(0.0F, -9.0F, -18.0F, 0.0F, 18.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 8.0F, 0.0F));

		torso.addOrReplaceChild("left arm", CubeListBuilder.create().texOffs(16, 32).addBox(0.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(60, 12).addBox(0.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.24F)), PartPose.offset(4.0F, -10.0F, 0.0F));

		PartDefinition lower_body = shaman.addOrReplaceChild("lower-body", CubeListBuilder.create(), PartPose.offset(1.0F, 0.0F, 0.0F));

		PartDefinition left_leg = lower_body.addOrReplaceChild("left leg", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		left_leg.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(18, 51).addBox(-1.5F, -6.0F, -2.5F, 4.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 5.5F, 0.0F, 0.0F, 0.0F, -0.1745F));

		PartDefinition right_leg = lower_body.addOrReplaceChild("right leg", CubeListBuilder.create().texOffs(24, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 0.0F, 0.0F));

		right_leg.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 51).addBox(-2.5F, -6.0F, -2.5F, 4.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 5.5F, 0.0F, 0.0F, 0.0F, 0.1745F));

		return LayerDefinition.create(meshdefinition, 80, 70);
	}

	@Override
	public void setupAnim(CultistShamanEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch)
	{
		this.root().getAllParts().forEach(ModelPart::resetPose);
		UnleashedClientUtil.animateHead(this.head, netHeadYaw, headPitch);

		float weight = 1.0F - Math.min(limbSwingAmount * 2.5F, 1.0F);
		this.animateIdle(entity.idleAnimationState, CultistShamanAnimation.IDLE, ageInTicks, weight);
		this.animate(entity.swingAnimationState, CultistShamanAnimation.SWING, ageInTicks);
		this.animate(entity.shootAnimationState, CultistShamanAnimation.SHOOT, ageInTicks);
		this.animate(entity.deathAnimationState, CultistShamanAnimation.DEATH, ageInTicks);
		this.animateWalk(CultistShamanAnimation.WALK, limbSwing, limbSwingAmount, 2.5F, 2.5F);
	}
	
	public void animateIdle(AnimationState animationState, AnimationDefinition definition, float ageInTicks, float weight) 
	{
		animationState.updateTime(ageInTicks, 1.0F);
		animationState.ifStarted(t -> 
		{
			KeyframeAnimations.animate(this, definition, animationState.getAccumulatedTime(), weight, ANIMATION_VECTOR_CACHE);
		});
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