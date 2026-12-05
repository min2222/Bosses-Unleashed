package com.min01.unleashed.misc;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

public class UnleashedDamageTypes
{
	public static final ResourceKey<DamageType> ARCANA_FLAME = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MOD_ID, "arcana_flame"));
	
	public static DamageSource arcanaFlame(RegistryAccess access) 
	{
		return new DamageSource(access.registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ARCANA_FLAME));
	}
}
