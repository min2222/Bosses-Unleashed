package com.min01.unleashed.api.animation.item;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class AnimatableItemRenderer<T extends AnimatableItemModel> extends BlockEntityWithoutLevelRenderer
{
	private final T model;
	private final ResourceLocation texture;
	
	public AnimatableItemRenderer(BlockEntityRenderDispatcher pBlockEntityRenderDispatcher, EntityModelSet pEntityModelSet, T model, ResourceLocation texture)
	{
		super(pBlockEntityRenderDispatcher, pEntityModelSet);
		this.model = model;
		this.texture = texture;
	}
	
	@Override
	public void renderByItem(ItemStack pStack, ItemDisplayContext pDisplayContext, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay)
	{
		pPoseStack.pushPose();
		pPoseStack.scale(-1.0F, -1.0F, 1.0F);
		pPoseStack.translate(-0.5F, -1.5F, 0.5F);
		this.model.setupAnim(pStack, this.model.getAgeInTicks(pStack));
		this.model.renderToBuffer(pPoseStack, pBuffer.getBuffer(RenderType.entityCutoutNoCull(this.texture)), pPackedLight, pPackedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
		pPoseStack.popPose();
	}
}
