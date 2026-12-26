package com.min01.unleashed.entity.renderer.layer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.renderer.layer.GlowingLayer;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.model.NoxModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;

public class NoxLayer extends GlowingLayer<NoxEntity, NoxModel>
{
	private static final ResourceLocation LAYER_LOCATION = BossesUnleashed.location("textures/entity/nox_layer2.png");
	
	public NoxLayer(RenderLayerParent<NoxEntity, NoxModel> renderer, ResourceLocation texture) 
	{
		super(renderer, texture, 0.8F);
	}
	
	@Override
	public void render(PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, NoxEntity pLivingEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTicks, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) 
	{
		if(pLivingEntity.isAnimationPlaying(-1))
		{
			return;
		}
		if(pLivingEntity.getPhase() < 1)
		{
			super.render(pPoseStack, pBuffer, pPackedLight, pLivingEntity, pLimbSwing, pLimbSwingAmount, pPartialTicks, pAgeInTicks, pNetHeadYaw, pHeadPitch);
		}
		else
		{
			VertexConsumer consumer = pBuffer.getBuffer(RenderType.eyes(LAYER_LOCATION));
			this.render(pPoseStack, consumer, this.color);
		}
	}
}
