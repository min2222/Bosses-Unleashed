package com.min01.unleashed.entity.renderer.layer;

import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.model.CelestialJellyfishModel;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;

public class CelestialJellyfishLayer extends GlowingLayer<CelestialJellyfishEntity, CelestialJellyfishModel>
{
	public CelestialJellyfishLayer(RenderLayerParent<CelestialJellyfishEntity, CelestialJellyfishModel> renderer, ResourceLocation texture) 
	{
		super(renderer, texture, 0.3F);
	}
	
	@Override
	public void render(PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn, CelestialJellyfishEntity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch)
	{
		if(entity.isAlive())
		{
			super.render(poseStack, bufferIn, packedLightIn, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
		}
	}
}
