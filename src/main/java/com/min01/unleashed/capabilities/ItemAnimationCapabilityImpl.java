package com.min01.unleashed.capabilities;

import com.min01.unleashed.api.animation.player.Animation;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateItemAnimationPacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;

public class ItemAnimationCapabilityImpl implements IItemAnimationCapability
{
	private ItemStack stack;
	private Animation animation = new Animation();
	
	@Override
	public void setItemStack(ItemStack stack)
	{
		this.stack = stack;
	}
	
	@Override
	public CompoundTag serializeNBT() 
	{
		return this.animation.write();
	}

	@Override
	public void deserializeNBT(CompoundTag nbt)
	{
		this.animation.read(nbt);
	}

	@Override
	public void tick(Entity entity, int slot)
	{
		if(this.animation.canUpdate())
		{
		    this.animation.tick();
		    this.sendUpdatePacket(entity, slot);
		}
	}

	@Override
	public void setAnimationState(int state) 
	{
		this.animation.setAnimationState(state);
	}

	@Override
	public int getAnimationState() 
	{
		return this.animation.getAnimationState();
	}
	
	@Override
	public void setAnimationTick(int tick) 
	{
		this.animation.setAnimationTick(tick);
	}
	
	@Override
	public int getAnimationTick() 
	{
		return this.animation.getAnimationTick();
	}
	
	@Override
	public void setAnimation(Animation animation)
	{
		this.animation = animation;
	}
	
	@Override
	public Animation getAnimation()
	{
		return this.animation;
	}
    
    private void sendUpdatePacket(Entity entity, int slot)
    {
        if(!entity.level.isClientSide)
        {
            UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), new UpdateItemAnimationPacket(entity.getUUID(), this.stack, slot, this.getAnimationState(), this.getAnimationTick()));
        }
    }
}