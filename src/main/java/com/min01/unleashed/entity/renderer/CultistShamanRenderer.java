package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.living.CultistShamanEntity;
import com.min01.unleashed.entity.model.CultistShamanModel;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CultistShamanRenderer extends MobRenderer<CultistShamanEntity, CultistShamanModel>
{
	public CultistShamanRenderer(Context pContext) 
	{
		super(pContext, new CultistShamanModel(pContext.bakeLayer(CultistShamanModel.LAYER_LOCATION)), 0.5F);
	}
	
	@Override
	protected float getFlipDegrees(CultistShamanEntity pLivingEntity)
	{
		return 0;
	}

	@Override
	public ResourceLocation getTextureLocation(CultistShamanEntity pEntity) 
	{
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MOD_ID, "textures/entity/cultist_shaman.png");
	}
}
