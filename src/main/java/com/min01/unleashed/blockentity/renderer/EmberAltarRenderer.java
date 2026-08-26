package com.min01.unleashed.blockentity.renderer;

import org.joml.Matrix4f;

import com.min01.unleashed.blockentity.EmberAltarBlockEntity;
import com.min01.unleashed.misc.UnleashedTags;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class EmberAltarRenderer implements BlockEntityRenderer<EmberAltarBlockEntity>
{
	private static final float HALF_SQRT_3 = (float)(Math.sqrt(3.0D) / 2.0D);
	
	public EmberAltarRenderer(BlockEntityRendererProvider.Context pContext) 
	{
		
	}
	
	@Override
	public void render(EmberAltarBlockEntity pBlockEntity, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay) 
	{
		ItemStack stack = pBlockEntity.getItem();
		if(stack.is(UnleashedTags.NOX_SUMMONABLE))
		{
			float animationTick = pBlockEntity.getAnimationTick() + pPartialTick;
			float time = animationTick / 100.0F;
	        float y = 7.0F;
	        float xz = 3.0F;

			Vec3 color = Vec3.fromRGB24(0xff00d4);
			RandomSource random = RandomSource.create(666L);
	        VertexConsumer consumer = pBuffer.getBuffer(RenderType.lightning());
	        
			pPoseStack.pushPose();
			pPoseStack.scale(0.5F, 0.5F, 0.5F);
			pPoseStack.translate(1.0F, 3.0F, 1.0F);
			pPoseStack.translate(0, (animationTick / 20) * (animationTick / 200), 0);
	        if(animationTick >= 20)
	        {
	        	float t = animationTick - 20;
				for(int i = 0; i < t / 10; ++i)
				{
					pPoseStack.pushPose();
		            pPoseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
		            pPoseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
		            pPoseStack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F));
		            pPoseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
		            pPoseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
		            pPoseStack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + time * 90.0F));
		            
			        Matrix4f matrix4f = pPoseStack.last().pose();
			        vertex01(consumer, matrix4f, color);
			        vertex2(consumer, matrix4f, color, y, xz);
			        vertex3(consumer, matrix4f, color, y, xz);
			        vertex01(consumer, matrix4f, color);
			        vertex3(consumer, matrix4f, color, y, xz);
			        vertex4(consumer, matrix4f, color, y, xz);
			        vertex01(consumer, matrix4f, color);
			        vertex4(consumer, matrix4f, color, y, xz);
			        vertex2(consumer, matrix4f, color, y, xz);
			        vertex01(consumer, matrix4f, color);
			        vertex4(consumer, matrix4f, color, y, xz);
			        vertex2(consumer, matrix4f, color, y, xz);
					pPoseStack.popPose();
				}
	        }
			pPoseStack.mulPose(Axis.YP.rotationDegrees(animationTick * (animationTick / 10)));
			Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, pPackedLight, OverlayTexture.NO_OVERLAY, pPoseStack, pBuffer, pBlockEntity.getLevel(), 0);
			pPoseStack.popPose();
		}
	}
	
	private static void vertex01(VertexConsumer pConsumer, Matrix4f pMatrix, Vec3 color)
	{
		pConsumer.vertex(pMatrix, 0.0F, 0.0F, 0.0F).color((float)color.x, (float)color.y, (float)color.z, 1).endVertex();
	}

	private static void vertex2(VertexConsumer pConsumer, Matrix4f pMatrix, Vec3 color, float y, float xz) 
	{
		pConsumer.vertex(pMatrix, -HALF_SQRT_3 * xz, y, -0.5F * xz).color((float)color.x, (float)color.y, (float)color.z, 0).endVertex();
	}

	private static void vertex3(VertexConsumer pConsumer, Matrix4f pMatrix, Vec3 color, float y, float xz)
	{
		pConsumer.vertex(pMatrix, HALF_SQRT_3 * xz, y, -0.5F * xz).color((float)color.x, (float)color.y, (float)color.z, 0).endVertex();
	}

	private static void vertex4(VertexConsumer pConsumer, Matrix4f pMatrix, Vec3 color, float y, float z)
	{
		pConsumer.vertex(pMatrix, 0.0F, y, 1.0F * z).color((float)color.x, (float)color.y, (float)color.z, 0).endVertex();
	}
}
