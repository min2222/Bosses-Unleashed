package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.entity.projectile.CelestialExplosionEntity;
import com.min01.unleashed.util.UnleashedClientUtil;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class CelestialExplosionRenderer extends EntityRenderer<CelestialExplosionEntity>
{
	public CelestialExplosionRenderer(Context pContext)
	{
		super(pContext);
	}
	
	@Override
	public void render(CelestialExplosionEntity pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) 
	{
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        
        pPoseStack.pushPose();

        RenderSystem.enableBlend();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);

        Vec3 color = Vec3.fromRGB24(8364799);
        
        float latStep = (float) Math.PI / 20;
        float longStep = (float) Math.PI / 20;

        float sphereRadius = 24.0F * (pEntity.tickCount + pPartialTick - 1) / 30;
        float alpha = 0.8F * (1 - (pEntity.tickCount + pPartialTick - 1) / 30);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buffer = tess.getBuilder();
        UnleashedClientUtil.drawSphere(pPoseStack, buffer, sphereRadius, latStep, longStep, true, (float) color.x, (float) color.y, (float) color.z, alpha);
        UnleashedClientUtil.drawSphere(pPoseStack, buffer, sphereRadius, latStep, longStep, false, (float) color.x, (float) color.y, (float) color.z, alpha);

        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.disableBlend();

        pPoseStack.popPose();
	}

	@Override
	public ResourceLocation getTextureLocation(CelestialExplosionEntity pEntity) 
	{
		return null;
	}
}
