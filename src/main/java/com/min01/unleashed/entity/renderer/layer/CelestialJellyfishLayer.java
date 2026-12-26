package com.min01.unleashed.entity.renderer.layer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.renderer.layer.GlowingLayer;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;

public class CelestialJellyfishLayer extends GlowingLayer<CelestialJellyfishEntity, HierarchicalModel<CelestialJellyfishEntity>>
{
	public CelestialJellyfishLayer(RenderLayerParent<CelestialJellyfishEntity, HierarchicalModel<CelestialJellyfishEntity>> renderer, ResourceLocation texture) 
	{
		super(renderer, texture, 0.3F);
	}

	@Override
	public void render(PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, CelestialJellyfishEntity pLivingEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTicks, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch)
	{
		if(pLivingEntity.getPhase() > 0)
		{
			if(pLivingEntity.isAlive())
			{
				super.render(pPoseStack, pBuffer, pPackedLight, pLivingEntity, pLimbSwing, pLimbSwingAmount, pPartialTicks, pAgeInTicks, pNetHeadYaw, pHeadPitch);
			}
		}
		else
		{
			ResourceLocation location = BossesUnleashed.location("textures/entity/jellyfish.png");
			VertexConsumer consumer = pBuffer.getBuffer(RenderType.eyes(location));
			this.render(pPoseStack, consumer, 0.5F);
		}
	}
}
