package com.min01.unleashed.world.structure;

import java.util.Optional;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.world.UnleashedStructures;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class WormholeStructure extends Structure
{
	public static final Codec<WormholeStructure> CODEC = simpleCodec(WormholeStructure::new);
	private static final ResourceLocation WORMHOLE = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MOD_ID, "wormhole");

	public WormholeStructure(Structure.StructureSettings settings)
	{
		super(settings);
	}

	@Override
	public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext pContext)
	{
		ChunkPos chunkPos = pContext.chunkPos();
		ChunkGenerator generator = pContext.chunkGenerator();
		LevelHeightAccessor heightAccessor = pContext.heightAccessor();
		RandomState state = pContext.randomState();
		StructureTemplateManager manager = pContext.structureTemplateManager();

		BlockPos center = chunkPos.getMiddleBlockPosition(0);
		int height = generator.getFirstOccupiedHeight(center.getX(), center.getZ(), Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, state);
		BlockPos blockPos = chunkPos.getMiddleBlockPosition(height);
		
        if(height <= generator.getMinY())
        {
            return Optional.empty();
        }
        
		//1 block above;
        return Optional.of(new Structure.GenerationStub(blockPos.above(), pBuilder ->
		{
			WormholePiece piece = new WormholePiece(manager, WORMHOLE, blockPos.above());
			pBuilder.addPiece(piece);
		}));
	}

	@Override
	public StructureType<?> type()
	{
		return UnleashedStructures.WORMHOLE.get();
	}
}