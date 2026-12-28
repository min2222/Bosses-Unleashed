package com.min01.unleashed.capabilities;

import com.min01.unleashed.api.animation.player.Animation;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdatePlayerAnimationPacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.PacketDistributor;

public class PlayerAnimationCapabilityImpl implements IPlayerAnimationCapability
{
	private Animation animation = new Animation();
	private LivingEntity entity;
	
	@Override
	public void setEntity(LivingEntity entity)
	{
		this.entity = entity;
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
	public void tick()
	{
		if(this.animation.canUpdate())
		{
		    this.animation.tick();
		    this.sendUpdatePacket();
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
	
	private void sendUpdatePacket()
	{
		if(!this.entity.level.isClientSide)
		{
			UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> this.entity), new UpdatePlayerAnimationPacket(this.entity.getUUID(), this.getAnimationState(), this.getAnimationTick()));
		}
	}
}
