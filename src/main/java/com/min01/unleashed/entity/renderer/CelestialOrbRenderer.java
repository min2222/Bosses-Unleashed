package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.TrailEffect;
import com.min01.unleashed.api.client.TrailRenderer;
import com.min01.unleashed.entity.model.GenericOrbModel;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.misc.UnleashedRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class CelestialOrbRenderer extends EntityRenderer<CelestialOrbEntity>
{
	public static final ResourceLocation TRAIL_TEXTURE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/particle/trail.png");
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
		pPoseStack.scale(size, size, size);
		pPoseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        pPoseStack.mulPose(Axis.XN.rotationDegrees(xRot));
		pPoseStack.translate(0.0F, 1.5F, 0.0F);
		pPoseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
		this.model.renderToBuffer(pPoseStack, pBuffer.getBuffer(UnleashedRenderType.eyesNoAlpha(this.getTextureLocation(pEntity))), pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
		pPoseStack.popPose();
		
        float x = (float) Mth.lerp(pPartialTicks, pEntity.xOld, pEntity.getX());
        float y = (float) Mth.lerp(pPartialTicks, pEntity.yOld, pEntity.getY());
        float z = (float) Mth.lerp(pPartialTicks, pEntity.zOld, pEntity.getZ());
        Vec3 color = Vec3.fromRGB24(8364799);
		pPoseStack.pushPose();
		pEntity.trail.prepareRender(new Vec3(x, y + (pEntity.getBbHeight() / 2), z), pPartialTicks);
        pPoseStack.translate(-x, -y, -z);
        TrailRenderer.render(pEntity.trail, pBuffer.getBuffer(RenderType.entityTranslucent(TRAIL_TEXTURE)), pPoseStack, TrailEffect.TrailOffsetFunction.FACE_CAMERA, false, (float) color.x, (float) color.y, (float) color.z, 1, LightTexture.FULL_BRIGHT);
        pPoseStack.popPose();
	}

	@Override
	public ResourceLocation getTextureLocation(CelestialOrbEntity pEntity) 
	{
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/celestial_orb.png");
	}
}
