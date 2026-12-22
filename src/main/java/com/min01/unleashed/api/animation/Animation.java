package com.min01.unleashed.api.animation;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.event.PlayerAnimationEvent;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class Animation implements IAnimatable
{
	protected final AnimationStateHolder stateHolder = new AnimationStateHolder();
	
	private int animationState;
	private int animationTick;
	
	@OnlyIn(Dist.CLIENT)
	public void animate(PlayerAnimationEvent event)
	{
		
	}
	
	//client side only;
	protected void animate(LivingEntity entity, ItemStack stack)
	{

	}
	
	//both side;
	protected void tick(LivingEntity entity, ItemStack stack)
	{
		
	}
	
	public void onAnimationTick(LivingEntity entity, ItemStack stack)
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
	    
		this.tick(entity, stack);
		if(entity.level.isClientSide)
		{
			this.animate(entity, stack);
		}
	}
	
	//for player;
	public void animateWhen(AdvancedAnimationState state, boolean condition, Item item, LivingEntity entity, int tickCount)
	{
		state.animateWhen(condition && entity.isHolding(item), tickCount);
	}
	
	//for item;
	public void animateWhen(AdvancedAnimationState state, boolean condition, Item item, ItemStack stack, int tickCount)
	{
		state.animateWhen(condition && stack.is(item), tickCount);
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
