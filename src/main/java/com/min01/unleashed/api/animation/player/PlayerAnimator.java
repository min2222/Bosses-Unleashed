package com.min01.unleashed.api.animation.player;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.animation.IAnimatable;
import com.min01.unleashed.api.animation.IAnimatableModel;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdatePlayerAnimationPacket;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.Input;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.PacketDistributor;

public class PlayerAnimator implements IAnimatable
{
	protected final AnimationStateHolder stateHolder;
	protected final LivingEntity entity;
	
	private int animationState;
	private int animationTick;
	
	public PlayerAnimator(AnimationStateHolder stateHolder, LivingEntity entity)
	{
		this.stateHolder = stateHolder;
		this.entity = entity;
	}
	
	public void tick()
	{
		if(this.entity.level.isClientSide)
		{
			this.onAnimationTick();
		}
		
		if(!this.canUse())
		{
			this.reset();
			return;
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
	
	public void write(CompoundTag tag)
	{
		tag.putInt("AnimationState", this.animationState);
		tag.putInt("AnimationTick", this.animationTick);
	}
	
	public void read(CompoundTag tag)
	{
		this.animationState = tag.getInt("AnimationState");
		this.animationTick = tag.getInt("AnimationTick");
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

	@OnlyIn(Dist.CLIENT)
	public void animate(IAnimatableModel<?> model, float ageInTicks)
	{
		
	}
	
	@OnlyIn(Dist.CLIENT)
	public void animate(PlayerModel<?> model, float ageInTicks)
	{
		
	}
	
	public void reset()
	{
		if(this.getAnimationState() != 0)
		{
			this.setAnimationState(0);
			this.setAnimationTick(0);
		}
	}
	
	public boolean canUse()
	{
		return false;
	}
	
	public boolean preventSwing()
	{
		return false;
	}

	public void onMovementInputUpdate(Input input)
	{
		
	}
}