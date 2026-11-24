package com.min01.unleashed.api.impl;

import java.util.function.Supplier;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

//copied from Tiers;
public class TierImpl implements Tier 
{
	private final int level;
	private final int uses;
	private final float speed;
	private final float damage;
	private final int enchantmentValue;
	private final Supplier<Ingredient> repairIngredient;

	public TierImpl(int pLevel, int pUses, float pSpeed, float pDamage, int pEnchantmentValue, Supplier<Ingredient> pRepairIngredient) 
	{
		this.level = pLevel;
		this.uses = pUses;
		this.speed = pSpeed;
		this.damage = pDamage;
		this.enchantmentValue = pEnchantmentValue;
		this.repairIngredient = pRepairIngredient;
	}

	@Override
	public int getLevel() 
	{
		return this.level;
	}

	@Override
	public int getUses() 
	{
		return this.uses;
	}

	@Override
	public float getSpeed() 
	{
		return this.speed;
	}

	@Override
	public float getAttackDamageBonus()
	{
		return this.damage;
	}

	@Override
	public int getEnchantmentValue()
	{
		return this.enchantmentValue;
	}

	@Override
	public Ingredient getRepairIngredient()
	{
		return this.repairIngredient.get();
	}
}
