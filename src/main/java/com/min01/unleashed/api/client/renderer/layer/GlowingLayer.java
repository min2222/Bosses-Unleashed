package com.min01.unleashed.api.client.renderer.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class GlowingLayer<T extends Entity, M extends EntityModel<T>> extends RenderLayer<T, M>
{
	protected final ResourceLocation texture;
	protected final float color;

	public GlowingLayer(RenderLayerParent<T, M> renderer, ResourceLocation texture)
	{
		this(renderer, texture, 1.0F);
	}
	
	public GlowingLayer(RenderLayerParent<T, M> renderer, ResourceLocation texture, float color)
	{
		super(renderer);
		this.texture = texture;
		this.color = color;
	}

	@Override
	public void render(PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, T pLivingEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTicks, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) 
	{
		VertexConsumer consumer = pBuffer.getBuffer(RenderType.eyes(this.texture));
		this.render(pPoseStack, consumer, this.color);
	}
	
	public void render(PoseStack poseStack, VertexConsumer consumer, float color)
	{
		this.getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color, color, color, 1.0F);
	}
}
