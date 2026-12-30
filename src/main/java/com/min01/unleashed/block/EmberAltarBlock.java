package com.min01.unleashed.block;

import com.min01.unleashed.block.entity.EmberAltarBlockEntity;
import com.min01.unleashed.block.entity.UnleashedBlockEntities;
import com.min01.unleashed.item.UnleashedItems;
import com.min01.unleashed.sound.UnleashedSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class EmberAltarBlock extends BaseEntityBlock implements SimpleWaterloggedBlock
{
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	
	public static final VoxelShape BOTTOM_AABB = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 4.0D, 14.0D);
	public static final VoxelShape MIDDLE_AABB = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 12.0D, 12.0D);
	public static final VoxelShape TOP_AABB = Block.box(0.0D, 10.0D, 0.0D, 16.0D, 16.0D, 16.0D);
	
	public static final VoxelShape AABB = Shapes.or(BOTTOM_AABB, MIDDLE_AABB, TOP_AABB);
	
	public EmberAltarBlock(BlockBehaviour.Properties pProperties)
	{
		super(pProperties);
	}
	
	@Override
	public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) 
	{
		return AABB;
	}
	
	@Override
	public RenderShape getRenderShape(BlockState pState)
	{
		return RenderShape.MODEL;
	}
	
	@Override
	public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) 
	{
		return new EmberAltarBlockEntity(pPos, pState);
	}
	
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType)
    {
    	return createTickerHelper(pBlockEntityType, UnleashedBlockEntities.EMBER_ALTAR.get(), EmberAltarBlockEntity::tick);
    }
    
    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit)
    {
		BlockEntity blockEntity = pLevel.getBlockEntity(pPos);

		if(!(blockEntity instanceof EmberAltarBlockEntity altar) || pPlayer.isShiftKeyDown())
		{
			return InteractionResult.FAIL;
		}

		ItemStack current = altar.getItem();
		ItemStack stack = pPlayer.getItemInHand(pHand);

		//only allow mask to prevent accidentally put other items;
		if(current.isEmpty() && stack.is(UnleashedItems.MASK_OF_BLASPHEMY.get()))
		{
			altar.setItem(stack.copyWithCount(1));
			if(!pPlayer.getAbilities().instabuild)
			{
				stack.shrink(1);
			}
			pLevel.playSound(pPlayer, pPos, UnleashedSounds.MASK_OFFERING.get(), SoundSource.MASTER, 5.0F, 1.0F);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
    }
	
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext)
    {
    	LevelAccessor level = pContext.getLevel();
    	BlockPos pos = pContext.getClickedPos();
    	return this.defaultBlockState().setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
    }
    
    @Override
    public FluidState getFluidState(BlockState pState)
    {
    	return pState.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder)
    {
    	pBuilder.add(WATERLOGGED);
    }
}
