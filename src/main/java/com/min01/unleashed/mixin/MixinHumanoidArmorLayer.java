package com.min01.unleashed.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.min01.unleashed.api.client.IGlowingArmor;
import com.min01.unleashed.misc.UnleashedRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;

@Mixin(HumanoidArmorLayer.class)
public class MixinHumanoidArmorLayer
{
	@WrapMethod(method = "renderModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/item/ArmorItem;Lnet/minecraft/client/model/Model;ZFFFLnet/minecraft/resources/ResourceLocation;)V", remap = false)
	private void bossesunleashed$renderModel(PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, ArmorItem pArmorItem, Model pModel, boolean pWithGlint, float pRed, float pGreen, float pBlue, ResourceLocation armorResource, Operation<Void> original)
	{
		if(pArmorItem instanceof IGlowingArmor armor)
		{
			float color = armor.getColor();
			
			VertexConsumer consumer = pBuffer.getBuffer(RenderType.entityTranslucent(armorResource));
			pModel.renderToBuffer(pPoseStack, consumer, pPackedLight, OverlayTexture.NO_OVERLAY, pRed, pGreen, pBlue, 1.0F);
			
			VertexConsumer eyeConsumer = pBuffer.getBuffer(UnleashedRenderType.eyesFix(armor.getGlowingArmorTexture()));
			pModel.renderToBuffer(pPoseStack, eyeConsumer, LightTexture.FULL_BLOCK, OverlayTexture.NO_OVERLAY, color, color, color, 1.0F);
			return;
		}
		original.call(pPoseStack, pBuffer, pPackedLight, pArmorItem, pModel, pWithGlint, pRed, pGreen, pBlue, armorResource);
	}
}