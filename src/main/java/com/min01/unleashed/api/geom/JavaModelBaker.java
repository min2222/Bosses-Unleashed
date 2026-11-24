package com.min01.unleashed.api.geom;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraftforge.client.model.pipeline.QuadBakingVertexConsumer;

public class JavaModelBaker
{
	public static List<BakedQuad> bake(ModelPart root, TextureAtlasSprite sprite)
	{
		return bake(root, sprite, BlockModelRotation.X0_Y0);
	}

	public static List<BakedQuad> bake(ModelPart root, TextureAtlasSprite sprite, ModelState modelState)
	{
		List<BakedQuad> quads = new ArrayList<>();
		PoseStack poseStack = new PoseStack();

		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.mulPoseMatrix(modelState.getRotation().getMatrix());
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.translate(0.0F, -1.0F, 0.0F);

		ExtendedQuadBakingVertexConsumer consumer = new ExtendedQuadBakingVertexConsumer(quads::add, sprite);
		consumer.setSprite(sprite);
		root.visit(poseStack, (pose, path, index, cube) -> cube.compile(pose, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F));

		return quads;
	}
	
	public static class ExtendedQuadBakingVertexConsumer extends QuadBakingVertexConsumer
	{
	    private final TextureAtlasSprite sprite;
		
		public ExtendedQuadBakingVertexConsumer(Consumer<BakedQuad> quadConsumer, TextureAtlasSprite sprite)
		{
			super(quadConsumer);
			this.sprite = sprite;
		}

		@Override
		public void vertex(float pX, float pY, float pZ, float pRed, float pGreen, float pBlue, float pAlpha, float pTexU, float pTexV, int pOverlayUV, int pLightmapUV, float pNormalX, float pNormalY, float pNormalZ)
		{
			super.vertex(pX, pY, pZ, pRed, pGreen, pBlue, pAlpha, this.sprite.getU(pTexU * 16.0D), this.sprite.getV(pTexV * 16.0D), pOverlayUV, pLightmapUV, pNormalX, pNormalY, pNormalZ);
		}
	}
}