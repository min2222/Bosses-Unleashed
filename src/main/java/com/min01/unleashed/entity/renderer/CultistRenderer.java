package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.living.CultistEntity;
import com.min01.unleashed.entity.model.CultistModel;
import com.min01.unleashed.entity.renderer.layer.CultistItemInHandLayer;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CultistRenderer extends MobRenderer<CultistEntity, CultistModel>
{
	public CultistRenderer(Context pContext) 
	{
		super(pContext, new CultistModel(pContext.bakeLayer(CultistModel.LAYER_LOCATION)), 0.5F);
		this.addLayer(new CultistItemInHandLayer(this));
	}
	
	@Override
	protected float getFlipDegrees(CultistEntity pLivingEntity)
	{
		return 0;
	}

	@Override
	public ResourceLocation getTextureLocation(CultistEntity pEntity) 
	{
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MOD_ID, "textures/entity/cultist.png");
	}
}
