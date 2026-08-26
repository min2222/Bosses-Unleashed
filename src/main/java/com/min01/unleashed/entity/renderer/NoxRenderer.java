package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.ModelPartChain;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.model.NoxModel;
import com.min01.unleashed.entity.renderer.layer.NoxLayer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class NoxRenderer extends MobRenderer<NoxEntity, NoxModel>
{
	public static final ResourceLocation LAYER_TEXTURE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/nox_layer.png");
	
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
