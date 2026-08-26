package com.min01.unleashed.block;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.blockentity.EmberAltarBlockEntity;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedBlocks 
{
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, BossesUnleashed.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BossesUnleashed.MODID);

    public static final RegistryObject<Block> EMBER_ALTAR = BLOCKS.register("ember_altar", () -> new EmberAltarBlock(BlockBehaviour.Properties.copy(Blocks.BEDROCK)));
    public static final RegistryObject<BlockEntityType<EmberAltarBlockEntity>> EMBER_ALTAR_BLOCK_ENTITY = BLOCK_ENTITIES.register("ember_altar", () -> BlockEntityType.Builder.of(EmberAltarBlockEntity::new, EMBER_ALTAR.get()).build(null));
}
