package com.min01.unleashed.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.min01.unleashed.api.animation.player.IPlayerModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.AgeableListModel;

@Mixin(AgeableListModel.class)
public class MixinAgeableListModel
{
	@WrapMethod(method = "renderToBuffer")
	private void bossesunleashed$renderToBuffer(PoseStack pPoseStack, VertexConsumer pBuffer, int pPackedLight, int pPackedOverlay, float pRed, float pGreen, float pBlue, float pAlpha, Operation<Void> original)
	{
		AgeableListModel<?> model = (AgeableListModel<?>) (Object) this;
		if(model instanceof IPlayerModel playerModel)
		{
			//move pivot to bottom of model;
			pPoseStack.translate(0.0F, 1.5F, 0.0F);
			playerModel.bossesunleashed$root().translateAndRotate(pPoseStack);
			//revert;
			pPoseStack.translate(0.0F, -1.5F, 0.0F);
		}
		original.call(pPoseStack, pBuffer, pPackedLight, pPackedOverlay, pRed, pGreen, pBlue, pAlpha);
	}
}
