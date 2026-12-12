package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.projectile.CelestialExplosionEntity;
import com.min01.unleashed.util.UnleashedClientUtil;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CelestialExplosionRenderer extends EntityRenderer<CelestialExplosionEntity>
{
	private static final ResourceLocation WHITE = BossesUnleashed.location("textures/misc/white.png");
	
	public CelestialExplosionRenderer(Context pContext)
	{
		super(pContext);
	}
	
	@Override
	public void render(CelestialExplosionEntity pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) 
	{
        Vec3 color = Vec3.fromRGB24(8364799);
        float scale = 24.0F * (pEntity.tickCount + pPartialTick - 1.0F) / 30.0F;
        float alpha = 0.8F * (1.0F - (pEntity.tickCount + pPartialTick - 1.0F) / 30.0F);

		pPoseStack.pushPose();
        UnleashedClientUtil.drawBox(AABB.ofSize(Vec3.ZERO, scale, scale, scale), pPoseStack, pBuffer.getBuffer(RenderType.entityCutoutNoCull(WHITE)), (float) color.x, (float) color.y, (float) color.z, alpha, LightTexture.FULL_BRIGHT);
        pPoseStack.popPose();
	}

	@Override
	public ResourceLocation getTextureLocation(CelestialExplosionEntity pEntity) 
	{
		return null;
	}
}
