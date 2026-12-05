package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.model.CubeModel;
import com.min01.unleashed.entity.projectile.ArcanaFireballEntity;
import com.min01.unleashed.misc.UnleashedRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ArcanaFireballRenderer extends EntityRenderer<ArcanaFireballEntity>
{
	public final CubeModel<ArcanaFireballEntity> model;
	
	public ArcanaFireballRenderer(Context pContext) 
	{
		super(pContext);
		this.model = new CubeModel<>(pContext.bakeLayer(CubeModel.LAYER_LOCATION));
	}
	
	@Override
	public void render(ArcanaFireballEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) 
	{
		float xRot = Mth.lerp(pPartialTicks, pEntity.xRotO, pEntity.getXRot());
		float yRot = Mth.lerp(pPartialTicks, pEntity.yRotO, pEntity.getYRot());
		float scale = pEntity.getScale();
		
		pPoseStack.pushPose();
		pPoseStack.scale(scale, scale, scale);
		pPoseStack.mulPose(Axis.YP.rotationDegrees(yRot));
		pPoseStack.mulPose(Axis.XN.rotationDegrees(xRot));
		pPoseStack.translate(0.0F, 1.5F, 0.0F);
		pPoseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
		this.model.renderToBuffer(pPoseStack, pBuffer.getBuffer(UnleashedRenderType.eyesNoAlpha(this.getTextureLocation(pEntity))), pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
		pPoseStack.popPose();
	}

	@Override
	public ResourceLocation getTextureLocation(ArcanaFireballEntity pEntity) 
	{
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MOD_ID, "textures/entity/arcana_fireball.png");
	}
}
