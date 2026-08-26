package com.min01.unleashed.entity.renderer;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.model.JellyfishModel;
import com.min01.unleashed.entity.renderer.layer.GlowingLayer;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class JellyfishRenderer extends MobRenderer<CelestialJellyfishEntity, JellyfishModel>
{
	public JellyfishRenderer(Context pContext) 
	{
		super(pContext, new JellyfishModel(pContext.bakeLayer(JellyfishModel.LAYER_LOCATION)), 0.0F);
		this.addLayer(new GlowingLayer<>(this, ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/jellyfish.png"), 0.5F));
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
		return ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/entity/jellyfish.png");
	}
}
