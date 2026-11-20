package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.model.GenericOrbModel;
import com.min01.unleashed.entity.projectile.ArcanaOrbEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ArcanaOrbRenderer extends EntityRenderer<ArcanaOrbEntity>
{
	public final GenericOrbModel<ArcanaOrbEntity> model;
	
	public ArcanaOrbRenderer(Context pContext) 
	{
		super(pContext);
		this.model = new GenericOrbModel<>(pContext.bakeLayer(GenericOrbModel.LAYER_LOCATION));
	}
	
	@Override
	public void render(ArcanaOrbEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) 
	{
		float xRot = Mth.lerp(pPartialTicks, pEntity.xRotO, pEntity.getXRot());
		float yRot = Mth.lerp(pPartialTicks, pEntity.yRotO, pEntity.getYRot());
		float size = pEntity.getSize();
		
		pPoseStack.pushPose();
		pPoseStack.scale(size, size, size);
		pPoseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
		//UnleashedClientUtil.drawQuad(pPoseStack, pBuffer.getBuffer(UnleashedRenderType.eyesNoAlpha(this.getTextureLocation(pEntity))), 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, LightTexture.FULL_BRIGHT);
		pPoseStack.popPose();
		
		pPoseStack.pushPose();
		pPoseStack.scale(size, size, size);
		pPoseStack.mulPose(Axis.YP.rotationDegrees(yRot));
		pPoseStack.mulPose(Axis.XN.rotationDegrees(xRot));
		pPoseStack.translate(0.0F, 1.5F, 0.0F);
		pPoseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
		this.model.renderToBuffer(pPoseStack, pBuffer.getBuffer(RenderType.eyes(this.getTextureLocation(pEntity))), pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
		pPoseStack.popPose();
	}

	@Override
	public ResourceLocation getTextureLocation(ArcanaOrbEntity pEntity) 
	{
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/arcana_orb.png");
	}
}
