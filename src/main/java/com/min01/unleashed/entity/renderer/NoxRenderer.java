package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.ModelPartChain;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.model.NoxModel;
import com.min01.unleashed.entity.renderer.layer.NoxLayer;
import com.min01.unleashed.misc.UnleashedRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class NoxRenderer extends MobRenderer<NoxEntity, NoxModel>
{
	public static final ResourceLocation NOX_TEXTURE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/nox.png");
	public static final ResourceLocation PHASE2_TEXTURE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/nox_phase2.png");
	public static final ResourceLocation ALPHA_TEXTURE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/nox_alpha.png");
	public static final ResourceLocation LAYER_TEXTURE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/nox_layer.png");
	public static final ResourceLocation TRAIL_TEXTURE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/particle/trail.png");
	
	public NoxRenderer(Context pContext) 
	{
		super(pContext, new NoxModel(pContext.bakeLayer(NoxModel.LAYER_LOCATION)), 0.5F);
		this.addLayer(new NoxLayer(this, LAYER_TEXTURE));
	}
	
	@Override
	public void render(NoxEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight)
	{
		if(pEntity.isAnimationPlaying(-1))
		{
			float yBodyRot = Mth.rotLerp(pPartialTicks, pEntity.yBodyRotO, pEntity.yBodyRot);
			float yHeadRot = Mth.rotLerp(pPartialTicks, pEntity.yHeadRotO, pEntity.yHeadRot);
			float yRot = yHeadRot - yBodyRot;
			
			float alpha = Math.max(pEntity.getAnimationTick() / 30.0F, 0.0F);
			
			pPoseStack.pushPose();
			pPoseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yRot));
			pPoseStack.scale(-1.0F, -1.0F, 1.0F);
			pPoseStack.translate(0.0F, -1.5F, 0.0F);
			VertexConsumer alphaConsumer = pBuffer.getBuffer(RenderType.dragonExplosionAlpha(ALPHA_TEXTURE));
			this.model.setupAnim(pEntity, 0.0F, 0.0F, pEntity.tickCount + pPartialTicks, 0.0F, 0.0F);
			this.model.renderToBuffer(pPoseStack, alphaConsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, alpha);
			
			VertexConsumer decalConsumer = pBuffer.getBuffer(RenderType.entityDecal(NOX_TEXTURE));
			this.model.renderToBuffer(pPoseStack, decalConsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
			
			VertexConsumer eyeConsumer = pBuffer.getBuffer(UnleashedRenderType.entityDecalEyes(LAYER_TEXTURE));
			this.model.renderToBuffer(pPoseStack, eyeConsumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.8F, 0.8F, 0.8F, 1.0F);
			pPoseStack.popPose();
			return;
		}
		super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
		ModelPartChain.setPos(pEntity, this.model.root);

        float x = (float) Mth.lerp(pPartialTicks, pEntity.xOld, pEntity.getX());
        float y = (float) Mth.lerp(pPartialTicks, pEntity.yOld, pEntity.getY());
        float z = (float) Mth.lerp(pPartialTicks, pEntity.zOld, pEntity.getZ());
        Vec3 color = Vec3.fromRGB24(0xff00d4);
        Vec3 modelPos = pEntity.modelPartPos.getPos("eye");
		pPoseStack.pushPose();
		pEntity.trail.prepareRender(modelPos, pPartialTicks);
        pPoseStack.translate(-x, -y, -z);
        //TrailRenderer.render(pEntity.trail, pBuffer.getBuffer(RenderType.entityTranslucent(TRAIL_TEXTURE)), pPoseStack, TrailEffect.TrailOffsetFunction.FACE_CAMERA, false, (float) color.x, (float) color.y, (float) color.z, 1, LightTexture.FULL_BRIGHT);
        pPoseStack.popPose();
	}
	
	@Override
	protected float getFlipDegrees(NoxEntity pLivingEntity)
	{
		return 0.0F;
	}
	
	@Override
	protected RenderType getRenderType(NoxEntity pLivingEntity, boolean pBodyVisible, boolean pTranslucent, boolean pGlowing) 
	{
		return RenderType.entityTranslucent(this.getTextureLocation(pLivingEntity));
	}

	@Override
	public ResourceLocation getTextureLocation(NoxEntity pEntity) 
	{
		if(pEntity.getPhase() >= 1)
		{
			return PHASE2_TEXTURE;
		}
		return NOX_TEXTURE;
	}
}
