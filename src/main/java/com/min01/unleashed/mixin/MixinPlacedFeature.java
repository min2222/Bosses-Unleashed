package com.min01.unleashed.mixin;

import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.min01.unleashed.world.placement.StructureFilter;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;

@Mixin(PlacedFeature.class)
public class MixinPlacedFeature
{
	@ModifyVariable(method = "placeWithContext", at = @At("STORE"), ordinal = 0)
	private Stream<BlockPos> bossesunleashed$placeWithContext(Stream<BlockPos> original, PlacementContext pContext, RandomSource pSource)
	{
		return original.flatMap(pPos ->
		{
			//hardcoded for now;
			return StructureFilter.FILTER.getPositions(pContext, pSource, pPos);
		});
	}
}
