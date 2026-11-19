package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.entity.WormholeEntity;
import com.min01.unleashed.shader.ExtendedPostChain;
import com.min01.unleashed.shader.UnleashedShaders;
import com.min01.unleashed.util.UnleashedClientUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class WormholeRenderer extends EntityRenderer<WormholeEntity>
{
	public WormholeRenderer(Context pContext) 
	{
		super(pContext);
	}
	
	@Override
	public void render(WormholeEntity pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) 
	{
		RenderSystem.depthMask(false);
		Minecraft minecraft = Minecraft.getInstance();
		ExtendedPostChain shaderChain = UnleashedShaders.getWormhole();
		EffectInstance shader = shaderChain.getMainShader();
		
		Camera camera = minecraft.gameRenderer.getMainCamera();
		Vec3 camPos = camera.getPosition();
		Vec3 pos = pEntity.getPosition(pPartialTick).subtract(camPos);

		pPoseStack.pushPose();
		pPoseStack.translate(pos.x, pos.y + pEntity.getEyeHeight(), pos.z);
		if(shader != null)
		{
			shader.safeGetUniform("InverseTransformMatrix").set(UnleashedClientUtil.getInverseTransformMatrix(pPoseStack.last().pose()));
			shader.safeGetUniform("ProjectionMatrix").set(RenderSystem.getProjectionMatrix());
			shader.safeGetUniform("ViewMatrix").set(pPoseStack.last().pose());
			shaderChain.process(pPartialTick);
			minecraft.getMainRenderTarget().bindWrite(false);
		}
		pPoseStack.popPose();
		RenderSystem.depthMask(true);
	}
	
	@Override
	public ResourceLocation getTextureLocation(WormholeEntity pEntity)
	{
		return null;
	}
}
