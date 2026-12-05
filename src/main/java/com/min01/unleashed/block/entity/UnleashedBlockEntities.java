package com.min01.unleashed.block.entity;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.block.UnleashedBlocks;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedBlockEntities
{
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BossesUnleashed.MOD_ID);
    
    public static final RegistryObject<BlockEntityType<EmberAltarBlockEntity>> EMBER_ALTAR = BLOCK_ENTITY_TYPES.register("ember_altar", () -> BlockEntityType.Builder.of(EmberAltarBlockEntity::new, UnleashedBlocks.EMBER_ALTAR.get()).build(null));
}
