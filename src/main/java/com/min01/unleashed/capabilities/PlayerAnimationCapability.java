package com.min01.unleashed.capabilities;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.animation.IAnimatable;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdatePlayerAnimationPacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.network.PacketDistributor;

@AutoRegisterCapability
public class PlayerAnimationCapability implements INBTSerializable<CompoundTag>, IAnimatable
{
	public static final ResourceLocation ID = BossesUnleashed.location("player_animation");

	private final AnimationStateHolder stateHolder = new AnimationStateHolder();
	private int animationState;
	private int animationTick;
	private LivingEntity entity;
	
	@Override
	public CompoundTag serializeNBT() 
	{
		CompoundTag tag = new CompoundTag();
		tag.putInt("AnimationState", this.animationState);
		tag.putInt("AnimationTick", this.animationTick);
		return tag;
	}

	@Override
	public void deserializeNBT(CompoundTag nbt)
	{
		this.animationState = nbt.getInt("AnimationState");
		this.animationTick = nbt.getInt("AnimationTick");
	}
	
	public void setEntity(LivingEntity entity)
	{
		this.entity = entity;
	}
	
	public void tick()
	{
		if(this.entity.level.isClientSide)
		{
			this.onAnimationTick();
		}
		
    	if(this.getAnimationTick() > 0)
    	{
    		this.setAnimationTick(this.getAnimationTick() - 1);
    	}
    	
    	if(this.getAnimationState() != 0 && this.getAnimationTick() <= 0)
		{
    		//return false to prevent state reset;
			if(this.onAnimationEnd(this.getAnimationState()))
			{
				this.setAnimationState(0);
			}
		}
	}

	@Override
	public void setAnimationState(int state) 
	{
		this.animationState = state;
		this.sendUpdatePacket();
	}

	@Override
	public int getAnimationState() 
	{
		return this.animationState;
	}
	
	@Override
	public void setAnimationTick(int tick) 
	{
		this.animationTick = tick;
		this.sendUpdatePacket();
	}
	
	@Override
	public int getAnimationTick()
	{
		return this.animationTick;
	}

	@Override
	public AnimationStateHolder getStateHolder()
	{
		return this.stateHolder;
	}
	
	private void sendUpdatePacket()
	{
		if(!this.entity.level.isClientSide)
		{
			UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> this.entity), new UpdatePlayerAnimationPacket(this.entity.getUUID(), this.getAnimationState(), this.getAnimationTick()));
		}
	}
}
