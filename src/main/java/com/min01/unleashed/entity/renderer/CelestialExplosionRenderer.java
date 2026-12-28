package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.entity.projectile.CelestialExplosionEntity;
import com.min01.unleashed.util.UnleashedClientUtil;
import com.mojang.blaze3d.vertex.PoseStack;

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
        Vec3 color = Vec3.fromRGB24(8364799);
        float tick = pEntity.tickCount + pPartialTick;
        float scale = (tick / 30.0F) * 16.0F;
        float alpha = 1.0F - (tick / 30.0F);
        
        UnleashedClientUtil.drawSphere(pPoseStack, pBuffer, scale, (float) color.x, (float) color.y, (float) color.z, alpha);
	}

	@Override
	public ResourceLocation getTextureLocation(CelestialExplosionEntity pEntity) 
	{
		return null;
	}
}
