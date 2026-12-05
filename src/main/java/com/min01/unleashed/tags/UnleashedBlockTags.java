package com.min01.unleashed.tags;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class UnleashedBlockTags 
{
	public static final TagKey<Block> CULTIST_SPAWNABLE = create("cultist_spawnable");
	
	public static TagKey<Block> create(String name) 
	{
		return BlockTags.create(BossesUnleashed.location(name));
	}
}
