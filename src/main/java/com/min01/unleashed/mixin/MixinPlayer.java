package com.min01.unleashed.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.min01.unleashed.world.UnleashedWorlds;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

@Mixin(Player.class)
public class MixinPlayer
{
	//cause player can't respawn on barrier block;
    @ModifyReturnValue(method = "findRespawnPositionAndUseSpawnBlock", at = @At("RETURN"))
    private static Optional<Vec3> bossesunleashed$findRespawnPositionAndUseSpawnBlock(Optional<Vec3> original, ServerLevel pServerLevel, BlockPos pSpawnBlockPos, float pPlayerOrientation, boolean pIsRespawnForced, boolean pRespawnAfterWinningTheGame)
    {
    	if(pServerLevel.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
    	{
    		return Optional.of(new Vec3(pSpawnBlockPos.getX() + 0.5D, pSpawnBlockPos.getY() + 0.1D, pSpawnBlockPos.getZ() + 0.5D));
    	}
    	return original;
    }
}
