package com.min01.unleashed.world;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.world.placement.StructureFilter;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedPlacementModifierType
{
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIER_TYPES = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, BossesUnleashed.MOD_ID);
    public static final RegistryObject<PlacementModifierType<StructureFilter>> STRUCTURE_FILTER = PLACEMENT_MODIFIER_TYPES.register("structure", () -> () -> StructureFilter.CODEC);
}
