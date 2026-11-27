package com.min01.unleashed.api.entity;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.CurrentAnimationState;
import com.min01.unleashed.api.client.ModelPartPos;

import net.minecraft.world.entity.Mob;

public interface IAnimatable
{
	default Mob mob()
	{
		return (Mob) this;
	}
	
	default void onAnimationStart(int animationState)
    {
    	
    }
	
	default void onAnimationTick()
    {
    	
    }
	
	default boolean onAnimationEnd(int animationState)
    {
    	return true;
    }
	
	default void stopAllAnimationStates()
	{
		
	}
	
	default boolean isAnimationPlaying()
	{
		return this.getAnimationTick() > 0;
	}
	
	default boolean canUse()
	{
		return true;
	}
	
	default boolean canMove()
	{
		return true;
	}
	
	default boolean canLook()
	{
		return true;
	}
	
	void setAnimationTick(int tick);
	
	int getAnimationTick();
	
	CurrentAnimationState getCurrentAnimation();
	
	ModelPartPos getModelPartPos();
	
	default int convertToTick(float seconds)
	{
    	return (int) Math.ceil(seconds * 20);
	}
	
	default void moveToTarget()
	{
		this.mob().getNavigation().moveTo(this.mob().getTarget(), 1.0F);
	}

	default void lookAtTarget()
	{
		this.mob().lookAt(this.mob().getTarget(), 30.0F, 30.0F);
		this.mob().getLookControl().setLookAt(this.mob().getTarget(), 30.0F, 30.0F);
	}
}
