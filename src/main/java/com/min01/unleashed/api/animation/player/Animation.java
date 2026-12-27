package com.min01.unleashed.api.animation.player;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.animation.IAnimatable;
import com.min01.unleashed.api.animation.IAnimatableModel;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class Animation implements IAnimatable
{
	protected final AnimationStateHolder stateHolder = new AnimationStateHolder();
	protected final LivingEntity entity;
	protected final ItemStack stack;
	
	private int animationState;
	private int animationTick;
	
	public Animation()
	{
		this(ItemStack.EMPTY, null);
	}
	
	public Animation(ItemStack stack, LivingEntity entity)
	{
		this.stack = stack;
		this.entity = entity;
	}
	
	public void tick()
	{
		//animation state is always updated;
		if(this.entity.level.isClientSide)
		{
			this.onAnimationTick();
		}
		
		//reset if not holding item;
		if(!this.isHolding())
		{
			this.animationState = 0;
			this.animationTick = 0;
			this.stateHolder.setCurrentState(null);
			this.stateHolder.setPrevState(null);
		}
		else
		{
		    if(this.animationTick > 0)
		    {
	            this.animationTick--;
		    }
		    
		    if(this.animationState != 0 && this.animationTick <= 0)
		    {
	    		//return false to prevent state reset;
		    	if(this.onAnimationEnd(this.animationState))
		    	{
		    		this.animationState = 0;
		    	}
		    }
		}
	}
	
	//for item;
	@OnlyIn(Dist.CLIENT)
	public void animate(IAnimatableModel<ItemStack> model, float ageInTicks)
	{
		
	}
	
	//for player;
	@OnlyIn(Dist.CLIENT)
	public void animate(PlayerModel<?> model, float ageInTicks)
	{
		
	}

	public void animateWhen(AnimationState state, boolean condition, int tickCount)
	{
		state.animateWhen(condition && this.isHolding(), tickCount);
	}
	
	public boolean isHolding()
	{
		return this.canUpdate() && this.entity.isHolding(this.stack.getItem());
	}
	
	public boolean canUpdate()
	{
		return !this.stack.isEmpty() && this.entity != null;
	}
	
	//used in InputEvent.InteractionKeyMappingTriggered#setSwingHand
	public boolean preventSwing()
	{
		return false;
	}
	
	public CompoundTag write()
	{
		CompoundTag tag = new CompoundTag();
		tag.putInt("AnimationState", this.animationState);
		tag.putInt("AnimationTick", this.animationTick);
		return tag;
	}
	
	public void read(CompoundTag tag)
	{
		this.animationState = tag.getInt("AnimationState");
		this.animationTick = tag.getInt("AnimationTick");
	}
	
	public LivingEntity getEntity()
	{
		return this.entity;
	}
	
	public ItemStack getStack()
	{
		return this.stack;
	}

	@Override
	public void setAnimationState(int state)
	{
		this.animationState = state;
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
}
