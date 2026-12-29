package com.min01.unleashed.api.client;

import net.minecraft.resources.ResourceLocation;

public interface IGlowingArmor
{
	ResourceLocation getGlowingArmorTexture(boolean isLayer2);
	
	default float getColor()
	{
		return 1.0F;
	}
}
