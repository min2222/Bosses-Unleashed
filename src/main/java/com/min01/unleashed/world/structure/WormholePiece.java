package com.min01.unleashed.world.structure;

import com.min01.unleashed.world.UnleashedStructures;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class WormholePiece extends TemplateStructurePiece
{
	public WormholePiece(StructureTemplateManager pStructureTemplateManager, ResourceLocation pLocation, BlockPos pStartPos) 
	{
        super(UnleashedStructures.WORMHOLE_PIECE.get(), 0, pStructureTemplateManager, pLocation, pLocation.toString(), new StructurePlaceSettings(), pStartPos);
	}

	public WormholePiece(StructureTemplateManager pStructureTemplateManager, CompoundTag pTag)
	{
		super(UnleashedStructures.WORMHOLE_PIECE.get(), pTag, pStructureTemplateManager, location -> 
		{
			return new StructurePlaceSettings();
		});
	}

	@Override
	protected void handleDataMarker(String pName, BlockPos pPos, ServerLevelAccessor pLevel, RandomSource pRandom, BoundingBox pBox)
	{
		
	}
}
