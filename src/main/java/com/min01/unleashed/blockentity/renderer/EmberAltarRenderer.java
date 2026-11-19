package com.min01.unleashed.blockentity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.blockentity.EmberAltarBlockEntity;
import com.min01.unleashed.entity.model.MaskModel;
import com.min01.unleashed.misc.UnleashedTags;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class EmberAltarRenderer implements BlockEntityRenderer<EmberAltarBlockEntity>
{
	private static final ResourceLocation MASK_TEXTURE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/mask.png");
	private static final ResourceLocation MASK_ALPHA_TEXTURE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/mask_alpha.png");
	private final MaskModel model;
	
	public EmberAltarRenderer(BlockEntityRendererProvider.Context pContext) 
	{
		this.model = new MaskModel(pContext.bakeLayer(MaskModel.LAYER_LOCATION));
	}
	
	@Override
	public void render(EmberAltarBlockEntity pBlockEntity, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay) 
	{
		ItemStack stack = pBlockEntity.getItem();
		if(stack.is(UnleashedTags.NOX_SUMMONABLE))
		{
			float animationTick = pBlockEntity.getAnimationTick() + pPartialTick;
			if(animationTick > 60)
			{
				return;
			}
			pPoseStack.pushPose();
			pPoseStack.scale(-0.5F, -0.5F, 0.5F);
			pPoseStack.translate(-1.0F, -3.5F, 1.0F);
			pPoseStack.translate(0, -((animationTick / 20) * 0.2F), 0);
			pPoseStack.mulPose(Axis.YP.rotationDegrees(animationTick * (animationTick / 10)));
			
			VertexConsumer alphaConsumer = pBuffer.getBuffer(RenderType.dragonExplosionAlpha(MASK_ALPHA_TEXTURE));
			this.model.renderToBuffer(pPoseStack, alphaConsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, pBlockEntity.getAlpha());
			
			VertexConsumer decalConsumer = pBuffer.getBuffer(RenderType.entityDecal(MASK_TEXTURE));
			this.model.renderToBuffer(pPoseStack, decalConsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
			
			pPoseStack.popPose();
		}
	}
}
