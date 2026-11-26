package com.min01.unleashed.entity.renderer;

import org.joml.Vector3f;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.util.PositionTypes;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.model.CelestialJellyfishModel;
import com.min01.unleashed.entity.model.JellyfishModel;
import com.min01.unleashed.entity.renderer.layer.CelestialJellyfishLayer;
import com.min01.unleashed.shader.ExtendedPostChain;
import com.min01.unleashed.shader.UnleashedShaders;
import com.min01.unleashed.util.UnleashedClientUtil;
import com.min01.unleashed.util.UnleashedUtil;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class CelestialJellyfishRenderer extends MobRenderer<CelestialJellyfishEntity, HierarchicalModel<CelestialJellyfishEntity>>
{
	private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/misc/white.png");
	private final HierarchicalModel<CelestialJellyfishEntity> celestialJellyfishModel;
	private final HierarchicalModel<CelestialJellyfishEntity> jellyfishModel;
	
	public CelestialJellyfishRenderer(Context pContext)
	{
		super(pContext, new CelestialJellyfishModel(pContext.bakeLayer(CelestialJellyfishModel.LAYER_LOCATION)), 0.0F);
		this.addLayer(new CelestialJellyfishLayer(this, ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/celestial_jellyfish.png")));
		this.celestialJellyfishModel = this.model;
		this.jellyfishModel = new JellyfishModel(pContext.bakeLayer(JellyfishModel.LAYER_LOCATION));
	}
	
	//copied from CreeperRenderer;
	@Override
	protected void scale(CelestialJellyfishEntity pLivingEntity, PoseStack pPoseStack, float pPartialTickTime) 
	{
		if(pLivingEntity.isAnimationPlaying(-2))
		{
			//make sure teleport is finished (32 tick passed);
			if(pLivingEntity.getAnimationTick() <= UnleashedConfig.explosionTime.get())
			{
				float f = pLivingEntity.getSwelling(pPartialTickTime);
				float f1 = 1.0F + Mth.sin(f * 20.0F) * f * 0.001F;
				f = Mth.clamp(f, 0.0F, 1.0F);
				f *= f;
				f *= f;
				float f2 = (1.0F + f * 0.4F) * f1;
				float f3 = (1.0F + f * 0.1F) / f1;
				pPoseStack.scale(f2, f3, f2);
			}
		}
	}
	
	@Override
	public void render(CelestialJellyfishEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) 
	{
		if(pEntity.getPhase() > 0)
		{
			this.model = this.celestialJellyfishModel;
			boolean isWarning = pEntity.isAnimationPlaying(2) && pEntity.getAnimationTick() <= 40 && pEntity.getAnimationTick() > 10;
			if(isWarning && pEntity.isVisible())
			{
		        double y = Mth.lerp(pPartialTicks, pEntity.yOld, pEntity.getY());
		        float scale = (float) pEntity.getBoundingBox().inflate(1.75F).getSize() / 2.0F;
		    	Vec3 camPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
		        pPoseStack.pushPose();
                BlockPos groundPos = UnleashedUtil.getPosition(pEntity.level, pEntity.position(), PositionTypes.GROUND).above();
                pPoseStack.translate(0, -(y - camPos.y), 0);
                pPoseStack.translate(0, groundPos.getY() - camPos.y, 0);
                pPoseStack.translate(0, 0.01F, 0);
                pPoseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                pPoseStack.mulPose(Axis.ZP.rotationDegrees(Mth.rotLerp(pPartialTicks, pEntity.yHeadRotO, pEntity.getYHeadRot())));
                pPoseStack.scale(1.0F, 100.0F, 1.0F);
                pPoseStack.translate(0, scale, 0);
                UnleashedClientUtil.drawQuad(pPoseStack, pBuffer.getBuffer(RenderType.entityTranslucent(WHITE)), scale, scale, 1.0F, 0.0F, 0.0F, 0.5F, pPackedLight);
                pPoseStack.popPose();
			}
		}
		else
		{
			this.model = this.jellyfishModel;
		}
		if(pEntity.explosionTick > 0)
		{
			int tick = 10 - pEntity.explosionTick;
	        RenderSystem.setShader(GameRenderer::getPositionColorShader);

			float offset = pEntity.isVertical() ? 4.5F : 0.0F;

			pPoseStack.pushPose();
			pPoseStack.translate(0, offset, 0);
	        
	        RenderSystem.enableBlend();
	        RenderSystem.enableCull();
	        RenderSystem.enableDepthTest();
	        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);

	        Vec3 color = Vec3.fromRGB24(8364799);
	        
	        float latStep = (float) Math.PI / 20;
	        float longStep = (float) Math.PI / 20;

	        float sphereRadius = 16.0F * (tick + pPartialTicks - 1) / 10;
	        float alpha = 0.8F * (1 - (tick + pPartialTicks - 1) / 10);

	        Tesselator tess = Tesselator.getInstance();
	        BufferBuilder buffer = tess.getBuilder();
	        UnleashedClientUtil.drawSphere(pPoseStack, buffer, sphereRadius, latStep, longStep, true, (float) color.x, (float) color.y, (float) color.z, alpha);
	        UnleashedClientUtil.drawSphere(pPoseStack, buffer, sphereRadius, latStep, longStep, false, (float) color.x, (float) color.y, (float) color.z, alpha);

	        RenderSystem.disableDepthTest();
	        RenderSystem.disableCull();
	        RenderSystem.disableBlend();

	        pPoseStack.popPose();
		}
		if(pEntity.getEffectTick() > 0)
		{
			this.applyGalaxy(pEntity, pPoseStack, pPartialTicks, pEntity.getEffectTick() * 0.1F);
		}
		super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
	}
	
	public void applyGalaxy(CelestialJellyfishEntity pEntity, PoseStack pPoseStack, float pPartialTick, float scale)
	{
		RenderSystem.depthMask(false);
		Minecraft minecraft = Minecraft.getInstance();
		ExtendedPostChain shaderChain = UnleashedShaders.getGalaxy();
		EffectInstance shader = shaderChain.getMainShader();
		
		Camera camera = minecraft.gameRenderer.getMainCamera();
		Vector3f forward = camera.getLookVector();
		float offset = pEntity.isVertical() ? 4.5F : 0.0F;

		pPoseStack.pushPose();
		pPoseStack.translate(0, offset, 0);
		if(shader != null)
		{
			shader.safeGetUniform("InverseTransformMatrix").set(UnleashedClientUtil.getInverseTransformMatrix(pPoseStack.last().pose()));
			shader.safeGetUniform("iTime").set(((minecraft.level.getGameTime() % 2400000) + pPartialTick) / 20.0F);
			shader.safeGetUniform("Scale").set(scale);
			shader.safeGetUniform("CamForward").set(forward.x, forward.y, forward.z);
			shaderChain.process(pPartialTick);
			minecraft.getMainRenderTarget().bindWrite(false);
		}
		pPoseStack.popPose();
		RenderSystem.depthMask(true);
	}
	
	@Override
	protected int getBlockLightLevel(CelestialJellyfishEntity pEntity, BlockPos pPos) 
	{
		return 15;
	}
	
	@Override
	protected RenderType getRenderType(CelestialJellyfishEntity pLivingEntity, boolean pBodyVisible, boolean pTranslucent, boolean pGlowing) 
	{
		return RenderType.entityTranslucent(this.getTextureLocation(pLivingEntity));
	}
	
	@Override
	public ResourceLocation getTextureLocation(CelestialJellyfishEntity pEntity)
	{
		if(pEntity.getPhase() > 0)
		{
			return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/celestial_jellyfish.png");
		}
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/jellyfish.png");
	}
}
