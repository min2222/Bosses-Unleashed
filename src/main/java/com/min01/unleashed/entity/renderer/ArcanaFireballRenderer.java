package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.projectile.ArcanaFireballEntity;
import com.min01.unleashed.util.UnleashedClientUtil;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class ArcanaFireballRenderer extends EntityRenderer<ArcanaFireballEntity>
{
	private static final ResourceLocation WHITE = BossesUnleashed.location("textures/misc/white.png");
	
	public ArcanaFireballRenderer(Context pContext)
	{
		super(pContext);
	}
	
	@Override
	public void render(ArcanaFireballEntity pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight)
	{
        float scale = pEntity.getScale();
        float factor = 0.1F;
        Vec3 color = Vec3.fromRGB24(0xff00d4);
        
        pPoseStack.pushPose();
        pPoseStack.scale(scale * factor, scale * factor, scale * factor);
        pPoseStack.translate(0.0F, scale, 0.0F);
        UnleashedClientUtil.drawSphere(pPoseStack, pBuffer.getBuffer(RenderType.eyes(WHITE)), scale, (float) color.x, (float) color.y, (float) color.z, 0.8F, LightTexture.FULL_BRIGHT);
        pPoseStack.popPose();
	}

	@Override
	public ResourceLocation getTextureLocation(ArcanaFireballEntity pEntity)
	{
		return null;
	}
}
