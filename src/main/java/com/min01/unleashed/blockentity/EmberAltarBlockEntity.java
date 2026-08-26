package com.min01.unleashed.blockentity;

import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.block.UnleashedBlocks;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.misc.UnleashedTags;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateAltarItemPacket;
import com.min01.unleashed.particle.UnleashedParticles;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EmberAltarBlockEntity extends BlockEntity
{
	private ItemStack stack = ItemStack.EMPTY;
	private int animationTick;
	
	public EmberAltarBlockEntity(BlockPos pPos, BlockState pBlockState)
	{
		super(UnleashedBlocks.EMBER_ALTAR_BLOCK_ENTITY.get(), pPos, pBlockState);
	}
	
	public static void tick(Level level, BlockPos pos, BlockState state, EmberAltarBlockEntity altar)
	{
		ItemStack stack = altar.stack;
		if(stack.is(UnleashedTags.NOX_SUMMONABLE))
		{
			Vec3 vec3 = Vec3.atBottomCenterOf(pos.above());
			altar.animationTick++;
			if(altar.animationTick >= 20 && altar.animationTick % 10 == 0)
			{
				CameraShakeEntity.cameraShake(level, vec3, 60.0F, 0.1F, 0, 10);
			}
			if(altar.animationTick >= 100)
			{
				NoxEntity nox = new NoxEntity(UnleashedEntities.NOX.get(), level);
				nox.setPos(vec3);
				UnleashedUtil.createBallParticle(level, UnleashedParticles.ARCANA_FLAME.get(), vec3.add(0, 1.5F, 0), level.random, 0.5D, 4);
				level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE, SoundSource.MASTER);
				level.addFreshEntity(nox);
				altar.setItem(ItemStack.EMPTY);
				altar.animationTick = 0;
				if(!level.isClientSide)
				{
					UnleashedNetwork.sendToAll(new UpdateAltarItemPacket(ItemStack.EMPTY, pos));
				}
			}
		}
	}
	
	@Override
	public AABB getRenderBoundingBox() 
	{
		return INFINITE_EXTENT_AABB;
	}
	
	public void setItem(ItemStack stack)
	{
		this.stack = stack;
	}
	
	public ItemStack getItem()
	{
		return this.stack;
	}
	
	public int getAnimationTick()
	{
		return this.animationTick;
	}
	
	@Override
	protected void saveAdditional(CompoundTag nbt)
	{
		super.saveAdditional(nbt);
		if(!this.stack.isEmpty())
		{
			nbt.put("ItemStack", this.stack.save(new CompoundTag()));
		}
	}
	
	@Override
	public void load(CompoundTag nbt)
	{
		super.load(nbt);
		this.stack = ItemStack.of(nbt.getCompound("ItemStack"));
	}
}
