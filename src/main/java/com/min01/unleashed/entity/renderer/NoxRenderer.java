package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.ModelPartChain;
import com.min01.unleashed.api.client.TrailEffect;
import com.min01.unleashed.api.client.TrailRenderer;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.model.NoxModel;
import com.min01.unleashed.entity.renderer.layer.NoxLayer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class NoxRenderer extends MobRenderer<NoxEntity, NoxModel>
{
	public static final ResourceLocation LAYER_TEXTURE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/nox_layer.png");
	public static final ResourceLocation TRAIL_TEXTURE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/misc/trail.png");
	
	public NoxRenderer(Context pContext) 
	{
		super(pContext, new NoxModel(pContext.bakeLayer(NoxModel.LAYER_LOCATION)), 0.5F);
		this.addLayer(new NoxLayer(this, LAYER_TEXTURE));
	}
	
	@Override
	public void render(NoxEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight)
	{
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
        TrailRenderer.render(pEntity.trail, pBuffer.getBuffer(RenderType.entityTranslucent(TRAIL_TEXTURE)), pPoseStack, TrailEffect.TrailOffsetFunction.FACE_CAMERA, false, (float) color.x, (float) color.y, (float) color.z, 1, LightTexture.FULL_BRIGHT);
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
			return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/nox_phase2.png");
		}
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/nox.png");
	}
}
