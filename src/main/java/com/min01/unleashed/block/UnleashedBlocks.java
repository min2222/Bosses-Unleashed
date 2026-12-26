package com.min01.unleashed.block;

import java.util.function.Supplier;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.item.UnleashedItems;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedBlocks 
{
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, BossesUnleashed.MOD_ID);

    public static final RegistryObject<Block> EMBER_ALTAR = registerBlockItem("ember_altar", () -> new EmberAltarBlock(BlockBehaviour.Properties.copy(Blocks.BEDROCK)));
    
	public static <T extends Block> RegistryObject<T> registerBlockItem(String name, Supplier<T> block)
	{
		return registerBlockItem(name, block, new Item.Properties());
	}
	
	public static <T extends Block> RegistryObject<T> registerBlockItem(String name, Supplier<T> block, Item.Properties properties)
	{
		RegistryObject<T> object = BLOCKS.register(name, block);
		UnleashedItems.ITEMS.register(name, () -> new BlockItem(object.get(), properties));
		return object;
	}
}
