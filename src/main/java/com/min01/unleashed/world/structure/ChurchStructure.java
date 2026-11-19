package com.min01.unleashed.world.structure;

import java.util.Map;
import java.util.Optional;

import com.google.common.collect.ImmutableMap;
import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.world.UnleashedStructures;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class ChurchStructure extends Structure
{
	public static final Codec<ChurchStructure> CODEC = simpleCodec(ChurchStructure::new);
	private static final ResourceLocation CHURCH_TOP = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "church_top");
	private static final ResourceLocation CHURCH_FLOOR1 = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "church_floor1");
	private static final ResourceLocation CHURCH_FLOOR2 = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "church_floor2");
	private static final ResourceLocation CHURCH_FLOOR3 = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "church_floor3");
	public static final Map<ResourceLocation, BlockPos> OFFSETS = ImmutableMap.of(CHURCH_TOP, BlockPos.ZERO, CHURCH_FLOOR1, new BlockPos(-20, 0, -34), CHURCH_FLOOR2, new BlockPos(-14, 0, -64), CHURCH_FLOOR3, new BlockPos(-53, 0, -78));

	public ChurchStructure(Structure.StructureSettings settings)
	{
		super(settings);
	}

	//not direct copy, just got some idea;
	//https://github.com/TelepathicGrunt/RepurposedStructures/blob/1.20.1-MDG/common/src/main/java/com/telepathicgrunt/repurposedstructures/world/structures/GenericJigsawStructure.java
	//https://github.com/TelepathicGrunt/RepurposedStructures/blob/1.20.1-MDG/common/src/main/java/com/telepathicgrunt/repurposedstructures/world/structures/MansionStructure.java
	@Override
	public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext pContext)
	{
		ChunkPos chunkPos = pContext.chunkPos();
		ChunkGenerator generator = pContext.chunkGenerator();
		LevelHeightAccessor heightAccessor = pContext.heightAccessor();
		RandomState state = pContext.randomState();
		WorldgenRandom random = pContext.random();
		Rotation rotation = Rotation.getRandom(random);

		BlockPos center = chunkPos.getMiddleBlockPosition(0);
		
		//corner of church entrance, not full bounding box of church_top structure;
		BlockPos pos1 = this.offsetPos(center, new BlockPos(13, 0, 45), rotation);
		BlockPos pos2 = this.offsetPos(center, new BlockPos(-13, 0, 45), rotation);
		BlockPos pos3 = this.offsetPos(center, new BlockPos(13, 0, 0), rotation);
		BlockPos pos4 = this.offsetPos(center, new BlockPos(-13, 0, 0), rotation);
		
		int height1 = this.getHeight(pos1, generator, heightAccessor, state);
		int height2 = this.getHeight(pos2, generator, heightAccessor, state);
		int height3 = this.getHeight(pos3, generator, heightAccessor, state);
		int height4 = this.getHeight(pos4, generator, heightAccessor, state);
		
		//lowest height of 4 corners;
		int minHeight = Math.min(Math.min(height1, height2), Math.min(height3, height4));
		//highest height of 4 corners;
		int maxHeight = Math.max(Math.max(height1, height2), Math.max(height3, height4));
		
		BlockPos blockPos = chunkPos.getMiddleBlockPosition(minHeight);
		
		BlockState topBlock1 = this.getTopBlock(pos1.getX(), minHeight, pos1.getZ(), generator, heightAccessor, state);
		BlockState topBlock2 = this.getTopBlock(pos2.getX(), minHeight, pos2.getZ(), generator, heightAccessor, state);
		BlockState topBlock3 = this.getTopBlock(pos3.getX(), minHeight, pos3.getZ(), generator, heightAccessor, state);
		BlockState topBlock4 = this.getTopBlock(pos4.getX(), minHeight, pos4.getZ(), generator, heightAccessor, state);
		
        if(minHeight <= generator.getMinY())
        {
            return Optional.empty();
        }

		//don't generate if height is too different;
		if(maxHeight - minHeight > 2)
		{
			return Optional.empty();
		}

		//don't generate if any of corner is on fluid;
		if(!topBlock1.getFluidState().isEmpty() || !topBlock2.getFluidState().isEmpty() || !topBlock3.getFluidState().isEmpty() || !topBlock4.getFluidState().isEmpty())
		{
			return Optional.empty();
		}
		
		//1 block above;
        return Optional.of(new Structure.GenerationStub(blockPos.above(), pBuilder ->
		{
			addPieces(pContext, pBuilder, blockPos.above(), rotation);
		}));
	}

	@Override
	public StructureType<?> type()
	{
		return UnleashedStructures.CHURCH.get();
	}
	
	public BlockState getTopBlock(int x, int y, int z, ChunkGenerator generator, LevelHeightAccessor heightAccessor, RandomState state)
	{
		NoiseColumn column = generator.getBaseColumn(x, z, heightAccessor, state);
		return column.getBlock(y);
	}
	
	public int getHeight(BlockPos pos, ChunkGenerator generator, LevelHeightAccessor heightAccessor, RandomState state)
	{
		return generator.getFirstOccupiedHeight(pos.getX(), pos.getZ(), Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, state);
	}
	
	public BlockPos offsetPos(BlockPos pos, BlockPos offset, Rotation rotation)
	{
		return pos.offset(offset.rotate(rotation));
	}

	public static void addPieces(Structure.GenerationContext context, StructurePieceAccessor accessor, BlockPos pos, Rotation rotation)
	{
		addPiece(context, accessor, CHURCH_TOP, pos, rotation, 0);
		addPiece(context, accessor, CHURCH_FLOOR1, pos, rotation, 19);
		addPiece(context, accessor, CHURCH_FLOOR2, pos, rotation, 29);
		addPiece(context, accessor, CHURCH_FLOOR3, pos, rotation, 57);
	}

	public static void addPiece(Structure.GenerationContext context, StructurePieceAccessor accessor, ResourceLocation location, BlockPos pos, Rotation rotation, int down)
	{
		StructureTemplateManager manager = context.structureTemplateManager();
		ChurchPiece piece = new ChurchPiece(manager, location, pos, rotation, down);
		accessor.addPiece(piece);
	}
}