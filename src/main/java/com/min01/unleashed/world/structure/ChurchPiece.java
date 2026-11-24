package com.min01.unleashed.world.structure;

import com.min01.unleashed.world.UnleashedStructures;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class ChurchPiece extends TemplateStructurePiece
{
	public ChurchPiece(StructureTemplateManager pStructureTemplateManager, ResourceLocation pLocation, BlockPos pStartPos, Rotation pRotation, int pDown) 
	{
        super(UnleashedStructures.CHURCH_PIECE.get(), 0, pStructureTemplateManager, pLocation, pLocation.toString(), makeSettings(pRotation), makePosition(pLocation, pRotation, pStartPos, pDown));
	}

	public ChurchPiece(StructureTemplateManager pStructureTemplateManager, CompoundTag pTag)
	{
		super(UnleashedStructures.CHURCH_PIECE.get(), pTag, pStructureTemplateManager, location -> 
		{
			return makeSettings(Rotation.valueOf(pTag.getString("Rot")));
		});
	}

	//setKeepLiquids(false) = fix waterlogging inside structure;
	private static StructurePlaceSettings makeSettings(Rotation pRotation)
	{
		return new StructurePlaceSettings().setRotation(pRotation).setMirror(Mirror.NONE).setKeepLiquids(false);
	}

	private static BlockPos makePosition(ResourceLocation pLocation, Rotation rotation, BlockPos pPos, int pDown)
	{
		return pPos.offset(ChurchStructure.OFFSETS.get(pLocation).rotate(rotation)).below(pDown);
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext pContext, CompoundTag pTag)
	{
		super.addAdditionalSaveData(pContext, pTag);
		pTag.putString("Rot", this.placeSettings.getRotation().name());
	}

	@Override
	protected void handleDataMarker(String pName, BlockPos pPos, ServerLevelAccessor pLevel, RandomSource pRandom, BoundingBox pBox)
	{
		
	}
}
