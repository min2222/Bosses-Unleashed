package com.min01.unleashed.entity.renderer;

import org.joml.Vector2f;
import org.joml.Vector4f;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.ModelPartChain;
import com.min01.unleashed.entity.living.MadLumberjackEntity;
import com.min01.unleashed.entity.model.MadLumberjackModel;
import com.min01.unleashed.misc.UnleashedRenderType;
import com.min01.unleashed.util.UnleashedClientUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class MadLumberjackRenderer extends MobRenderer<MadLumberjackEntity, MadLumberjackModel>
{
	public MadLumberjackRenderer(Context pContext) 
	{
		super(pContext, new MadLumberjackModel(pContext.bakeLayer(MadLumberjackModel.LAYER_LOCATION)), 1.5F);
		//this.addLayer(new MadLumberjackLayer(this));
	}
	
	@Override
	public void render(MadLumberjackEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) 
	{
		super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
		ModelPartChain.setPos(pEntity, this.model.root());
		
		if(pEntity.isAnimationPlaying(4))
		{
			boolean flag = pEntity.getAnimationTick() <= 40 && pEntity.getAnimationTick() >= 37;
			boolean flag1 = pEntity.getAnimationTick() <= 22 && pEntity.getAnimationTick() >= 19;
			int startTick = flag ? 40 : 22;
			if(flag || flag1)
			{
				pPoseStack.pushPose();
				pPoseStack.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.lerp(pPartialTicks, pEntity.yBodyRotO, pEntity.yBodyRot)));
				pPoseStack.scale(-1.0F, -1.0F, 1.0F);
				pPoseStack.translate(0.0F, -1.5F, 0.0F);
				this.model.root.translateAndRotate(pPoseStack);
				this.model.bone.translateAndRotate(pPoseStack);
				this.model.bone2.translateAndRotate(pPoseStack);
				this.model.bone3.translateAndRotate(pPoseStack);
				this.model.bone9.translateAndRotate(pPoseStack);
				this.model.bone10.translateAndRotate(pPoseStack);
				this.model.bone11.translateAndRotate(pPoseStack);
				this.model.shotgun.translateAndRotate(pPoseStack);
				pPoseStack.translate(0.0F, 4.0F, -0.5F);
				Vector4f color = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
				Vector2f size = new Vector2f(1.5F, 1.5F);
				UnleashedClientUtil.drawQuad(pPoseStack, pBuffer.getBuffer(UnleashedRenderType.eyesNoAlpha(this.getShotgunFireTexture(pEntity, startTick))), size, color, LightTexture.FULL_BRIGHT);
				pPoseStack.scale(1.0F, -1.0F, -1.0F);
				pPoseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
				UnleashedClientUtil.drawQuad(pPoseStack, pBuffer.getBuffer(UnleashedRenderType.eyesNoAlpha(this.getShotgunFireTexture(pEntity, startTick))), size, color, LightTexture.FULL_BRIGHT);
				pPoseStack.popPose();
			}
		}
	}
	
	public ResourceLocation getShotgunFireTexture(MadLumberjackEntity pEntity, int startTick) 
	{
		float passedTick = startTick - pEntity.getAnimationTick();
		float lerp = Mth.lerp((float) passedTick / 3.0F, 0, 3);
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/shotgun_fire" + (int) lerp + ".png");
	}

	@Override
	public ResourceLocation getTextureLocation(MadLumberjackEntity pEntity) 
	{
		if(pEntity.getPhase() >= 2)
		{
			return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/infected_brute.png");
		}
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/mad_lumberjack.png");
	}
}
