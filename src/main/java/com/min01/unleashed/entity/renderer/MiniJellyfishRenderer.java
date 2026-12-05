package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.living.MiniJellyfishEntity;
import com.min01.unleashed.entity.model.MiniJellyfishModel;
import com.min01.unleashed.entity.renderer.layer.GlowingLayer;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class MiniJellyfishRenderer extends MobRenderer<MiniJellyfishEntity, MiniJellyfishModel>
{
	public MiniJellyfishRenderer(Context pContext)
	{
		super(pContext, new MiniJellyfishModel(pContext.bakeLayer(MiniJellyfishModel.LAYER_LOCATION)), 0.0F);
		this.addLayer(new GlowingLayer<>(this, ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MOD_ID, "textures/entity/jellyfish.png"), 0.5F));
	}
	
	@Override
	protected int getBlockLightLevel(MiniJellyfishEntity pEntity, BlockPos pPos) 
	{
		return 15;
	}
	
	@Override
	protected RenderType getRenderType(MiniJellyfishEntity pLivingEntity, boolean pBodyVisible, boolean pTranslucent, boolean pGlowing) 
	{
		return RenderType.entityTranslucent(this.getTextureLocation(pLivingEntity));
	}

	@Override
	public ResourceLocation getTextureLocation(MiniJellyfishEntity pEntity)
	{
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MOD_ID, "textures/entity/jellyfish.png");
	}
}
