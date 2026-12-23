package com.min01.unleashed.item.model;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.Animation;
import com.min01.unleashed.api.animation.IAnimatableModel;
import com.min01.unleashed.api.animation.item.ItemAnimator;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.Model;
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

public class DestroyerModel extends Model implements IAnimatableModel<ItemStack>
{
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(BossesUnleashed.location("destroyer"), "main");

	public final ModelPart weapon;
	public final ModelPart eye;

	public DestroyerModel(ModelPart root) 
	{
		super(RenderType::entityCutoutNoCull);
		this.weapon = root.getChild("weapon");
		this.eye = this.weapon.getChild("eye");
	}

	public static LayerDefinition createBodyLayer() 
	{
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition weapon = partdefinition.addOrReplaceChild("weapon", CubeListBuilder.create().texOffs(0, 52).addBox(-4.0F, -7.0F, -33.0F, 8.0F, 15.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(66, 0).addBox(-4.5F, 4.0F, -34.0F, 9.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 23.0F, 0.0F, -1.5708F, 0.0F, 0.0F));

		weapon.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(18, 18).addBox(-1.0F, -1.0F, -16.5F, 2.0F, 2.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-1.0F, -1.0F, -4.5F, 2.0F, 2.0F, 30.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -8.5F, 0.0F, 0.0F, -3.1416F));

		weapon.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(99, 87).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 9.1F, -29.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}
	
	@Override
	public void setupAnim(ItemStack stack, float pAgeInTicks)
	{
		Animation animation = ItemAnimator.getAnimation(stack);
		animation.animate(this, pAgeInTicks);
	}
	
	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha)
	{
		weapon.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	@Override
	public ModelPart root()
	{
		return this.weapon;
	}
}