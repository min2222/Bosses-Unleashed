package com.min01.unleashed.entity.renderer.layer;

import com.min01.unleashed.api.client.renderer.layer.ItemInHandLayer;
import com.min01.unleashed.entity.living.CultistEntity;
import com.min01.unleashed.entity.model.CultistModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class CultistItemInHandLayer extends ItemInHandLayer<CultistEntity, CultistModel>
{
	public CultistItemInHandLayer(RenderLayerParent<CultistEntity, CultistModel> pRenderer)
	{
		super(pRenderer);
	}
	
	@Override
	public void render(PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, CultistEntity pLivingEntity, CultistModel model, float pLimbSwing, float pLimbSwingAmount, float pPartialTick, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch)
	{
		ItemStack stack = pLivingEntity.getMainHandItem();
		if(!stack.isEmpty())
		{
			pPoseStack.pushPose();
			pPoseStack.translate(0, 1.5F, 0);
			model.cultist.translateAndRotate(pPoseStack);
			model.torso.translateAndRotate(pPoseStack);
			model.right_arm.translateAndRotate(pPoseStack);
			pPoseStack.translate(-0.1F, 0.65F, 0);
			pPoseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
			pPoseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
			this.itemInHandRenderer.renderItem(pLivingEntity, stack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, pPoseStack, pBuffer, pPackedLight);
			pPoseStack.popPose();
		}
	}
}
