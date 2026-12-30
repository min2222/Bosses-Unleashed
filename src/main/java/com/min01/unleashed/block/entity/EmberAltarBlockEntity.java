package com.min01.unleashed.block.entity;

import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.api.particle.OverrideParticleOption;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.item.UnleashedItems;
import com.min01.unleashed.particle.UnleashedParticles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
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
	private float alpha;
	
	public EmberAltarBlockEntity(BlockPos pPos, BlockState pBlockState)
	{
		super(UnleashedBlockEntities.EMBER_ALTAR.get(), pPos, pBlockState);
	}
	
	public static void tick(Level level, BlockPos pos, BlockState state, EmberAltarBlockEntity altar)
	{
		if(altar.isMask())
		{
			Vec3 vec3 = Vec3.atBottomCenterOf(pos.above());
			altar.animationTick++;
			altar.alpha = Math.min(altar.alpha, 1.0F);
			if(altar.animationTick == 50)
			{
				level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.MASTER, 3.0F, 1.0F);
			}
			if(altar.animationTick >= 50 && altar.animationTick <= 60)
			{
				altar.alpha += 0.1F;
				for(int i = 0; i < 5; i++)
				{
					double offsetX = (level.random.nextDouble() - level.random.nextDouble()) * 0.3F;
					double offsetZ = (level.random.nextDouble() - level.random.nextDouble()) * 0.3F;
					
					double motionX = (level.random.nextDouble() - level.random.nextDouble()) * 0.03F;
					double motionY = level.random.nextDouble() * 0.2F;
					double motionZ = (level.random.nextDouble() - level.random.nextDouble()) * 0.03F;
					
					level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.EMBER.get()), vec3.x + offsetX, vec3.y + 0.25F, vec3.z + offsetZ, motionX, motionY, motionZ);
				}
			}
			if(altar.animationTick == 120)
			{
				level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.MASTER, 3.0F, 1.0F);
			}
			if(altar.animationTick >= 120)
			{
				CameraShakeEntity.cameraShake(level, vec3, 40.0F, 0.08F, 0, 1);
				for(int i = 0; i < 30; i++)
				{
					double offsetX = (level.random.nextDouble() - level.random.nextDouble()) * 0.5F;
					double offsetZ = (level.random.nextDouble() - level.random.nextDouble()) * 0.5F;
					
					double motionX = (level.random.nextDouble() - level.random.nextDouble()) * 0.05F;
					double motionY = level.random.nextDouble() * 0.5F;
					double motionZ = (level.random.nextDouble() - level.random.nextDouble()) * 0.05F;
					level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.EMBER.get()), vec3.x + offsetX, vec3.y + 0.25F, vec3.z + offsetZ, motionX, motionY, motionZ);
				}
			}
			if(altar.animationTick == 160)
			{
				NoxEntity nox = new NoxEntity(UnleashedEntities.NOX.get(), level);
				nox.setPos(vec3);
				nox.spawn();
				level.addFreshEntity(nox);
			}
			if(altar.animationTick >= 280)
			{
				altar.reset();
			}
		}
	}
	
	@Override
	public AABB getRenderBoundingBox() 
	{
		return INFINITE_EXTENT_AABB;
	}
	
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag()
    {
    	return this.saveWithoutMetadata();
    }
	
	@Override
	public void load(CompoundTag pTag)
	{
		super.load(pTag);
		this.stack = ItemStack.of(pTag.getCompound("ItemStack"));
		this.animationTick = pTag.getInt("AnimationTick");
	}
	
	@Override
	protected void saveAdditional(CompoundTag pTag)
	{
		super.saveAdditional(pTag);
		pTag.put("ItemStack", this.stack.save(new CompoundTag()));
		pTag.putInt("AnimationTick", this.animationTick);
	}
	
	public void reset()
	{
		this.setItem(ItemStack.EMPTY);
		this.animationTick = 0;
		this.alpha = 0.0F;
	}
    
    public boolean isMask()
    {
    	return this.getItem().is(UnleashedItems.MASK_OF_BLASPHEMY.get());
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
	
	public float getAlpha()
	{
		return this.alpha;
	}
}
