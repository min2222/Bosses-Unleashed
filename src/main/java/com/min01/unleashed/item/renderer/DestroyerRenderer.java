package com.min01.unleashed.item.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.item.model.DestroyerModel;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DestroyerRenderer extends BlockEntityWithoutLevelRenderer
{
	private static final ResourceLocation TEXTURE = BossesUnleashed.location("textures/entity/nox.png");

	private final Minecraft minecraft = Minecraft.getInstance();
	private final DestroyerModel model;
	
	public DestroyerRenderer(BlockEntityRenderDispatcher pBlockEntityRenderDispatcher, EntityModelSet pEntityModelSet)
	{
		super(pBlockEntityRenderDispatcher, pEntityModelSet);
		this.model = new DestroyerModel(pEntityModelSet.bakeLayer(DestroyerModel.LAYER_LOCATION));
	}
	
	@Override
	public void renderByItem(ItemStack pStack, ItemDisplayContext pDisplayContext, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay)
	{
		pPoseStack.pushPose();
		this.model.setupAnim(pStack, this.minecraft.getFrameTime());
		this.model.renderToBuffer(pPoseStack, pBuffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), pPackedLight, pPackedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
		pPoseStack.popPose();
	}
}
