package com.min01.unleashed.world;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.world.structure.ChurchPiece;
import com.min01.unleashed.world.structure.ChurchStructure;
import com.min01.unleashed.world.structure.WormholePiece;
import com.min01.unleashed.world.structure.WormholeStructure;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedStructures
{
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, BossesUnleashed.MOD_ID);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE_TYPES = DeferredRegister.create(Registries.STRUCTURE_PIECE, BossesUnleashed.MOD_ID);
    
    public static final RegistryObject<StructureType<ChurchStructure>> CHURCH = STRUCTURE_TYPES.register("church", () -> () -> ChurchStructure.CODEC);
    public static final RegistryObject<StructurePieceType.StructureTemplateType> CHURCH_PIECE = STRUCTURE_PIECE_TYPES.register("church_piece", () -> ChurchPiece::new);
    
    public static final RegistryObject<StructureType<WormholeStructure>> WORMHOLE = STRUCTURE_TYPES.register("wormhole", () -> () -> WormholeStructure.CODEC);
    public static final RegistryObject<StructurePieceType.StructureTemplateType> WORMHOLE_PIECE = STRUCTURE_PIECE_TYPES.register("wormhole_piece", () -> WormholePiece::new);
}
