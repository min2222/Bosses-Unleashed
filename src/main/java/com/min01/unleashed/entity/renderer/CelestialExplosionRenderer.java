package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.projectile.CelestialExplosionEntity;
import com.min01.unleashed.misc.UnleashedRenderType;
import com.min01.unleashed.util.UnleashedClientUtil;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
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
        float time = (Minecraft.getInstance().level.getGameTime() + pPartialTick) / 20.0F;
        RenderType renderType = UnleashedRenderType.eyesFix(ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/misc/white.png"));
        pPoseStack.pushPose();
        UnleashedClientUtil.drawSphere(pEntity.tickCount, 24, 24, 0.0F, pPoseStack, pBuffer, Vec3.fromRGB24(8364799), 1, pPackedLight, renderType, time, Vec3.ZERO);
        pPoseStack.popPose();
	}

	@Override
	public ResourceLocation getTextureLocation(CelestialExplosionEntity pEntity) 
	{
		return null;
	}
}
