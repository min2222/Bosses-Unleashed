package com.min01.unleashed.misc;

import com.min01.unleashed.api.impl.TierImpl;
import com.min01.unleashed.item.UnleashedItems;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public class UnleashedTiers 
{
	public static final Tier CELESTIAL_JELLYFISH_UMBRELLA = new TierImpl(5, 0, 9.0F, 4.0F, 30, () -> Ingredient.of(UnleashedItems.CELESTIAL_JELLY.get()));
	public static final Tier ARCANA = new TierImpl(5, 0, 9.0F, 4.0F, 20, () -> Ingredient.of(UnleashedItems.DARK_MATTER.get()));
}
