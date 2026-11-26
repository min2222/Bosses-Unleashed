package com.min01.unleashed.entity.model;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations;
import com.min01.unleashed.entity.animation.NoxAnimation;
import com.min01.unleashed.entity.animation.NoxAnimation2;
import com.min01.unleashed.entity.living.NoxEntity;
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

public class NoxModel extends HierarchicalModel<NoxEntity> 
{
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "nox"), "main");

	public final ModelPart root;
	public final ModelPart nox;
	public final ModelPart groin;
	public final ModelPart fire4;
	public final ModelPart fire3;
	public final ModelPart torso;
	public final ModelPart arm1;
	public final ModelPart hand1;
	public final ModelPart middle;
	public final ModelPart weapon;
	public final ModelPart eye;
	public final ModelPart weapon2;
	public final ModelPart mouth;
	public final ModelPart head;
	public final ModelPart fire1;
	public final ModelPart fire2;
	public final ModelPart arm2;
	public final ModelPart hand2;

	public NoxModel(ModelPart root) 
	{
		this.root = root.getChild("root");
		this.nox = this.root.getChild("nox");
		this.groin = this.nox.getChild("groin");
		this.fire4 = this.groin.getChild("fire4");
		this.fire3 = this.groin.getChild("fire3");
		this.torso = this.nox.getChild("torso");
		this.arm1 = this.torso.getChild("arm1");
		this.hand1 = this.arm1.getChild("hand1");
		this.middle = this.hand1.getChild("middle");
		this.weapon = this.middle.getChild("weapon");
		this.eye = this.weapon.getChild("eye");
		this.weapon2 = this.hand1.getChild("weapon2");
		this.mouth = this.torso.getChild("mouth");
		this.head = this.torso.getChild("head");
		this.fire1 = this.head.getChild("fire1");
		this.fire2 = this.head.getChild("fire2");
		this.arm2 = this.torso.getChild("arm2");
		this.hand2 = this.arm2.getChild("hand2");
	}

	public static LayerDefinition createBodyLayer()
	{
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition nox = root.addOrReplaceChild("nox", CubeListBuilder.create(), PartPose.offset(0.0F, -18.0F, 0.0F));

		PartDefinition groin = nox.addOrReplaceChild("groin", CubeListBuilder.create().texOffs(48, 49).addBox(-6.0F, 0.0F, -8.0F, 12.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, 4.0F));

		PartDefinition fire4 = groin.addOrReplaceChild("fire4", CubeListBuilder.create(), PartPose.offset(0.0F, 10.0F, -4.0F));

		fire4.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(34, 0).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.6109F, 0.0F));

		PartDefinition fire3 = groin.addOrReplaceChild("fire3", CubeListBuilder.create(), PartPose.offset(0.0F, 10.0F, -4.0F));

		fire3.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(34, 0).mirror().addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, -0.6109F, 0.0F));

		PartDefinition torso = nox.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(0.0F, -10.0F, 4.0F));

		PartDefinition arm1 = torso.addOrReplaceChild("arm1", CubeListBuilder.create().texOffs(64, 15).addBox(-9.0F, 2.0F, -5.0F, 9.0F, 1.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(82, 83).addBox(-1.0F, -5.0F, -5.0F, 1.0F, 7.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(30, 78).addBox(-8.0F, -4.0F, -4.0F, 7.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(-7.0F, -7.0F, -4.0F));

		arm1.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(2, 103).mirror().addBox(-2.5F, -4.5F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-4.5F, -3.5F, 0.0F, 0.0F, -0.7854F, 0.0F));

		arm1.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(2, 103).mirror().addBox(-2.5F, -4.5F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-4.5F, -3.5F, 0.0F, 0.0F, 0.7854F, 0.0F));

		PartDefinition hand1 = arm1.addOrReplaceChild("hand1", CubeListBuilder.create().texOffs(0, 89).addBox(-3.0F, 0.875F, -2.875F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(88, 58).addBox(-3.5F, -1.125F, -3.375F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(48, 100).addBox(-3.0F, 4.875F, 1.125F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(48, 100).addBox(-3.0F, 4.875F, -2.875F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(48, 100).addBox(-3.0F, 4.875F, -0.875F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 12.125F, -0.125F));

		PartDefinition middle = hand1.addOrReplaceChild("middle", CubeListBuilder.create(), PartPose.offset(0.0F, 4.875F, -10.875F));

		PartDefinition weapon = middle.addOrReplaceChild("weapon", CubeListBuilder.create().texOffs(0, 52).addBox(-4.0F, -7.0F, -33.0F, 8.0F, 15.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(66, 0).addBox(-4.5F, 4.0F, -34.0F, 9.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 8.0F, 0.0F, 0.0F, 0.6981F));

		weapon.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(18, 18).addBox(-1.0F, -1.0F, -16.5F, 2.0F, 2.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-1.0F, -1.0F, -4.5F, 2.0F, 2.0F, 30.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -8.5F, 0.0F, 0.0F, -3.1416F));

		weapon.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(99, 87).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 9.1F, -29.0F));

		PartDefinition weapon2 = hand1.addOrReplaceChild("weapon2", CubeListBuilder.create().texOffs(76, 77).addBox(0.0F, -12.125F, -47.875F, 0.0F, 25.0F, 26.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.0F, 0.0F));

		weapon2.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(18, 18).addBox(-1.0F, -1.0F, -16.5F, 2.0F, 2.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-1.0F, -1.0F, -4.5F, 2.0F, 2.0F, 30.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.125F, -19.375F, 0.0F, 0.0F, -3.1416F));

		torso.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(0, 32).addBox(-7.0F, -9.25F, -8.0F, 14.0F, 10.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(48, 32).addBox(-7.0F, 0.75F, -8.0F, 14.0F, 7.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(0, 18).addBox(-1.5F, -6.75F, -8.1F, 3.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.75F, -1.0F));

		PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, -10.0F, -4.0F));

		head.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(104, 0).addBox(0.0F, -4.0F, 0.0F, 12.0F, 11.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -9.0F, -6.0F, 0.0F, -0.3927F, 0.0F));

		head.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(104, 11).mirror().addBox(-12.0F, -4.0F, 0.0F, 12.0F, 11.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -9.0F, -6.0F, 0.0F, 0.3927F, 0.0F));

		PartDefinition fire1 = head.addOrReplaceChild("fire1", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, 0.0F));

		fire1.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -16.0F, 0.0F, 12.0F, 18.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, -0.4363F, 0.0F));

		PartDefinition fire2 = head.addOrReplaceChild("fire2", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, 0.0F));

		fire2.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-6.0F, -16.0F, 0.0F, 12.0F, 18.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.4363F, 0.0F));

		PartDefinition arm2 = torso.addOrReplaceChild("arm2", CubeListBuilder.create().texOffs(0, 75).addBox(1.0F, -4.0F, -4.0F, 7.0F, 6.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(60, 83).addBox(0.0F, -5.0F, -5.0F, 1.0F, 7.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(32, 67).addBox(0.0F, 2.0F, -5.0F, 9.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(7.0F, -7.0F, -4.0F));

		arm2.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(2, 103).addBox(-2.5F, -4.5F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.5F, -3.5F, 0.0F, 0.0F, -0.7854F, 0.0F));

		arm2.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(2, 103).addBox(-2.5F, -4.5F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.5F, -3.5F, 0.0F, 0.0F, 0.7854F, 0.0F));

		arm2.addOrReplaceChild("hand2", CubeListBuilder.create().texOffs(88, 58).mirror().addBox(-3.5F, -1.125F, -3.375F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 89).mirror().addBox(-3.0F, 0.875F, -2.875F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(48, 100).mirror().addBox(-3.0F, 4.875F, -0.875F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(48, 100).mirror().addBox(-3.0F, 4.875F, -2.875F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(48, 100).mirror().addBox(-3.0F, 4.875F, 1.125F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(4.0F, 12.125F, -0.125F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(NoxEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) 
	{
		this.root().getAllParts().forEach(ModelPart::resetPose);
		UnleashedClientUtil.animateHead(this.head, netHeadYaw, headPitch);
		
		boolean isPhase2 = entity.getPhase() > 0;
		this.weapon.visible = !isPhase2;
		this.weapon2.visible = isPhase2;
		
		if(entity.deathTime >= 20)
		{
			this.weapon2.visible = false;
		}
		
		float partialTicks = ageInTicks - entity.tickCount;
		float speed = entity.animationState.speed(partialTicks);
		float position = entity.animationState.position(partialTicks);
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
		float limb = Math.min(walkSpeed * 2.5F, 1.0F);
		
		float weight = 1.0F - Math.max(Math.max(anim, limb), dead);
		
		AdvancedKeyframeAnimations.animateIdle(this, entity.idleAnimationState, isPhase2 ? NoxAnimation2.IDLE_PHASE2 : NoxAnimation.IDLE, ageInTicks, weight);
		AdvancedKeyframeAnimations.animate(this, entity.swingAnimationState, isPhase2 ? NoxAnimation2.SWING_PHASE2 : NoxAnimation.SWING, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.hitCombo2AnimationState, isPhase2 ? NoxAnimation2.HIT_COMBO2_PHASE2 : NoxAnimation.HIT_COMBO2, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.hitCombo3AnimationState, isPhase2 ? NoxAnimation2.HIT_COMBO3_PHASE2 : NoxAnimation.HIT_COMBO3, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.hitCombo4AnimationState, NoxAnimation2.HIT_COMBO4, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.smashAnimationState, NoxAnimation.SMASH, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.orbShootAnimationState, isPhase2 ? NoxAnimation2.ORB_SHOOT_PHASE2 : NoxAnimation.ORB_SHOOT, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.laserStartAnimationState, isPhase2 ? NoxAnimation2.LASER_START_PHASE2 : NoxAnimation.LASER_START, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.laserShootingAnimationState, isPhase2 ? NoxAnimation2.LASER_SHOOTING_PHASE2 : NoxAnimation.LASER_SHOOTING, ageInTicks, position, animSpeed, 1.0F, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.laserEndAnimationState, isPhase2 ? NoxAnimation2.LASER_END_PHASE2 : NoxAnimation.LASER_END, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.phase2AnimationState, NoxAnimation.PHASE2, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.tornadoStartAnimationState, NoxAnimation2.TORNADO_START, ageInTicks, animSpeed, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.tornadoSpinningAnimationState, NoxAnimation2.TORNADO_SPINNING, ageInTicks, position, animSpeed, 1.0F, 1.0F);
		AdvancedKeyframeAnimations.animate(this, entity.deathAnimationState, NoxAnimation2.DEATH, ageInTicks, death, 1.0F);
		this.animateWalk(isPhase2 ? NoxAnimation2.MOVE_PHASE2 : NoxAnimation.MOVE, limbSwing, walkSpeed, 2.5F, 2.5F);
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