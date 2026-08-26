package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.model.GenericOrbModel;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.misc.UnleashedRenderType;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class CelestialOrbRenderer extends EntityRenderer<CelestialOrbEntity>
{
	public final GenericOrbModel<CelestialOrbEntity> model;
	
	public CelestialOrbRenderer(Context pContext) 
	{
		super(pContext);
		this.model = new GenericOrbModel<>(pContext.bakeLayer(GenericOrbModel.LAYER_LOCATION));
	}
	
	@Override
	public void render(CelestialOrbEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) 
	{
		float xRot = Mth.lerp(pPartialTicks, pEntity.xRotO, pEntity.getXRot());
		float yRot = Mth.lerp(pPartialTicks, pEntity.yRotO, pEntity.getYRot());
		float size = pEntity.getSize();
		
		pPoseStack.pushPose();
		pPoseStack.scale(-1.0F, -1.0F, 1.0F);
		pPoseStack.scale(size, size, size);
		pPoseStack.translate(0.0F, -1.5F, 0.0F);
		this.model.orb.yRot = (float) Math.toRadians(yRot);
		this.model.orb.xRot = (float) Math.toRadians(xRot);
		this.model.renderToBuffer(pPoseStack, pBuffer.getBuffer(UnleashedRenderType.eyesNoAlpha(this.getTextureLocation(pEntity))), pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
		pPoseStack.popPose();
		
		//TODO
		//UnleashedClientUtil.renderTail(pEntity, pPoseStack, consumer);
	}

	@Override
	public ResourceLocation getTextureLocation(CelestialOrbEntity pEntity) 
	{
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/celestial_orb.png");
	}
}
