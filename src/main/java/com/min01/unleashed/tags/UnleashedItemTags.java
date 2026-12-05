package com.min01.unleashed.tags;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class UnleashedItemTags 
{
	public static final TagKey<Item> EXPLOSION_IMMUNE = create("explosion_immune");
	
	public static TagKey<Item> create(String name) 
	{
		return ItemTags.create(BossesUnleashed.location(name));
	}
}
