package com.min01.unleashed.api.animation.player;

import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.animation.IAnimatable;
import com.min01.unleashed.api.animation.IAnimatableModel;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PlayerAnimation implements IAnimatable
{
	protected final AnimationStateHolder stateHolder = new AnimationStateHolder();
	protected final Item item;
	
	private int animationState;
	private int animationTick;
	
	public PlayerAnimation()
	{
		this(null);
	}
	
	public PlayerAnimation(Item item)
	{
		this.item = item;
	}
	
	//both side;
	protected void tick(LivingEntity entity, ItemStack stack)
	{
		
	}
	
	//client side only;
	protected void animate(LivingEntity entity, ItemStack stack)
	{

	}
	
	public void onAnimationTick(LivingEntity entity, ItemStack stack)
	{
		//animation state should always updating;
		if(entity.level.isClientSide)
		{
			this.animate(entity, stack);
		}

	    //reset animation if not holding item;
	    if(!this.isHolding(entity))
	    {
	    	this.animationState = 0;
	    	this.animationTick = 0;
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
		    
			this.tick(entity, stack);
	    }
	}
	
	//for item;
	@OnlyIn(Dist.CLIENT)
	public void animate(IAnimatableModel<ItemStack> model, float partialTicks)
	{
		
	}
	
	//for player;
	@OnlyIn(Dist.CLIENT)
	public void animate(PlayerModel<?> model, float ageInTicks)
	{
		
	}

	public void animateWhen(AdvancedAnimationState state, boolean condition, LivingEntity entity, int tickCount)
	{
		state.animateWhen(condition && this.isHolding(entity), tickCount);
	}
	
	public boolean isHolding(LivingEntity entity)
	{
		if(this.item == null)
		{
			return false;
		}
		return entity.isHolding(this.item);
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
	
	public Item getItem()
	{
		return this.item;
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
