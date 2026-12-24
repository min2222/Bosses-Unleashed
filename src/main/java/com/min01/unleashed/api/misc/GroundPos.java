package com.min01.unleashed.api.misc;

import java.util.function.BiPredicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

public class GroundPos
{
	public static final BiPredicate<BlockGetter, BlockPos> FULL_BLOCK = (level, mutablePos) -> level.getBlockState(mutablePos).isAir() || !level.getFluidState(mutablePos).isEmpty() || !level.getBlockState(mutablePos).isCollisionShapeFullBlock(level, mutablePos);
	public static final BiPredicate<BlockGetter, BlockPos> FLUID = (level, mutablePos) -> level.getBlockState(mutablePos).isAir() || level.getFluidState(mutablePos).isEmpty() || !level.getBlockState(mutablePos).isCollisionShapeFullBlock(level, mutablePos);

	public static BlockPos getGroundPos(BlockGetter level, Vec3 pos)
    {
		return getPos(level, Direction.DOWN, FULL_BLOCK, pos.x, pos.y, pos.z, Integer.MAX_VALUE).above();
    }
	
	public static BlockPos getSurfacePos(BlockGetter level, Vec3 pos)
    {
		return getPos(level, Direction.DOWN, FLUID, pos.x, pos.y, pos.z, Integer.MAX_VALUE).above();
    }
	
	public static BlockPos getCeilingPos(BlockGetter level, Vec3 pos)
    {
		return getPos(level, Direction.UP, FULL_BLOCK, pos.x, pos.y, pos.z, Integer.MAX_VALUE).below();
    }
	
	//only full collision block;
	public static BlockPos getGroundPos(BlockGetter level, double x, double y, double z)
    {
		//1 block above;
		return getPos(level, Direction.DOWN, FULL_BLOCK, x, y, z, Integer.MAX_VALUE);
    }
	
	//full collision block or fluid;
	public static BlockPos getSurfacePos(BlockGetter level, double x, double y, double z)
    {
		//1 block above;
		return getPos(level, Direction.DOWN, FLUID, x, y, z, Integer.MAX_VALUE);
    }
	
	//upward direction;
	public static BlockPos getCeilingPos(BlockGetter level, double x, double y, double z)
    {
		//1 block above;
		return getPos(level, Direction.UP, FULL_BLOCK, x, y, z, Integer.MAX_VALUE);
    }
	
	public static BlockPos getPos(BlockGetter level, Direction direction, BiPredicate<BlockGetter, BlockPos> predicate, double x, double y, double z, int maxStep)
    {
		int i = 0;
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos(x, y, z);
        do
        {
        	mutablePos.move(direction);
        	i++;
        }
        while(i < maxStep && predicate.test(level, mutablePos) && !level.isOutsideBuildHeight(mutablePos));
        return mutablePos.immutable();
    }
}
