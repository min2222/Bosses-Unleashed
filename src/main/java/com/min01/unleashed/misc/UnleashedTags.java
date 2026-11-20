package com.min01.unleashed.misc;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public class UnleashedTags 
{
	public static final TagKey<EntityType<?>> NOX_CULTISTS = createEntityType("nox_cultists");
	
	public static final TagKey<Item> EXPLOSION_IMMUNE = createItem("explosion_immune");
	public static final TagKey<Item> NOX_SUMMONABLE = createItem("nox_summonable");
	
	public static final TagKey<Block> CULTIST_SPAWNABLE = createBlock("cultist_spawnable");
	
	public static final TagKey<Biome> WORMHOLE_SPAWNABLE = createBiome("wormhole_spawnable");
	
	public static TagKey<Item> createItem(String name) 
	{
		return ItemTags.create(ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, name));
	}
	
	public static TagKey<Block> createBlock(String name) 
	{
		return BlockTags.create(ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, name));
	}
	
	public static TagKey<EntityType<?>> createEntityType(String name)
	{
		return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, name));
	}
	
	public static TagKey<Biome> createBiome(String name)
	{
		return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, name));
	}
}
