package com.min01.unleashed.entity.renderer.layer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.renderer.layer.GlowingLayer;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.model.NoxModel;
import com.min01.unleashed.misc.UnleashedRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class NoxLayer extends GlowingLayer<NoxEntity, NoxModel>
{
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
			ResourceLocation texture = BossesUnleashed.location("textures/entity/nox_layer2.png");
			VertexConsumer consumer = pBuffer.getBuffer(UnleashedRenderType.eyesFix(texture));
			this.getParentModel().renderToBuffer(pPoseStack, consumer, LightTexture.FULL_SKY, OverlayTexture.NO_OVERLAY, this.color, this.color, this.color, 1.0F);
		}
	}
}
