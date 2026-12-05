package com.min01.unleashed.tags;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public class UnleashedEntityTypeTags 
{
	public static final TagKey<EntityType<?>> NOX_CULTISTS = create("nox_cultists");
	
	public static TagKey<EntityType<?>> create(String name) 
	{
		return TagKey.create(Registries.ENTITY_TYPE, BossesUnleashed.location(name));
	}
}
