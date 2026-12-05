package com.min01.unleashed.entity.renderer.layer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.renderer.layer.GlowingLayer;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.misc.UnleashedRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class CelestialJellyfishLayer extends GlowingLayer<CelestialJellyfishEntity, HierarchicalModel<CelestialJellyfishEntity>>
{
	public CelestialJellyfishLayer(RenderLayerParent<CelestialJellyfishEntity, HierarchicalModel<CelestialJellyfishEntity>> renderer, ResourceLocation texture) 
	{
		super(renderer, texture, 0.3F);
	}
	
	@Override
	public void render(PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn, CelestialJellyfishEntity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch)
	{
		if(entity.getPhase() > 0)
		{
			if(entity.isAlive())
			{
				super.render(poseStack, bufferIn, packedLightIn, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
			}
		}
		else
		{
			float color = 0.5F;
			ResourceLocation location = BossesUnleashed.location("textures/entity/jellyfish.png");
			VertexConsumer consumer = bufferIn.getBuffer(UnleashedRenderType.eyesFix(location));
			this.getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_SKY, OverlayTexture.NO_OVERLAY, color, color, color, 1.0F);
		}
	}
}
