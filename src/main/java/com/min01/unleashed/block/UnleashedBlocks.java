package com.min01.unleashed.block;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedBlocks 
{
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, BossesUnleashed.MOD_ID);

    public static final RegistryObject<Block> EMBER_ALTAR = BLOCKS.register("ember_altar", () -> new EmberAltarBlock(BlockBehaviour.Properties.copy(Blocks.BEDROCK)));
}
