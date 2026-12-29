package com.min01.unleashed.world.placement;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.world.UnleashedPlacementModifierType;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.Structure;

//prevent features generating inside a structure;
public class StructureFilter extends PlacementFilter
{
	//dripstone cave overlap seed: 4966291971430625853, use location command after create world;
	public static final ResourceKey<Structure> CHURCH = ResourceKey.create(Registries.STRUCTURE, BossesUnleashed.location("church"));
	public static final StructureFilter FILTER = StructureFilter.structure(CHURCH);
	
	public static final Codec<StructureFilter> CODEC = ResourceKey.codec(Registries.STRUCTURE).fieldOf("structure").xmap(StructureFilter::new, t -> t.structure).codec();
	
	private final ResourceKey<Structure> structure;

	private StructureFilter(ResourceKey<Structure> structure)
	{
		this.structure = structure;
	}

	public static StructureFilter structure(ResourceKey<Structure> structure)
	{
		return new StructureFilter(structure);
	}

	@Override
	protected boolean shouldPlace(PlacementContext pContext, RandomSource pRandom, BlockPos pPos)
	{
		WorldGenLevel worldGenLevel = pContext.getLevel();
		ServerLevel serverLevel = worldGenLevel.getLevel();
		StructureManager structureManager = serverLevel.structureManager();
        Structure structure = structureManager.registryAccess().registryOrThrow(Registries.STRUCTURE).get(this.structure);
		return !structureManager.getStructureAt(pPos, structure).isValid();
	}

	@Override
	public PlacementModifierType<?> type()
	{
		return UnleashedPlacementModifierType.STRUCTURE_FILTER.get();
	}
}
