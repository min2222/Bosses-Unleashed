package com.min01.unleashed.misc;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

public class UnleashedDamageTypes
{
	public static final ResourceKey<DamageType> EMBER = create("ember");
	
	public static DamageSource ember(RegistryAccess access) 
	{
		return new DamageSource(access.registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(EMBER));
	}
	
	public static ResourceKey<DamageType> create(String name)
	{
		return ResourceKey.create(Registries.DAMAGE_TYPE, BossesUnleashed.location(name));
	}
}
