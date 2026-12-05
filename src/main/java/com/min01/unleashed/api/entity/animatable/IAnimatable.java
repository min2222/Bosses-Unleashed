package com.min01.unleashed.api.entity.animatable;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;

import net.minecraft.world.entity.Mob;

public interface IAnimatable
{
	default Mob mob()
	{
		return (Mob) this;
	}
	
	default void onAnimationTick()
    {
    	
    }
	
	default boolean onAnimationEnd(int state)
    {
    	return true;
    }
	
	default boolean isAnimationPlaying()
	{
		return this.getAnimationState() != 0 && this.getAnimationTick() > 0;
	}
	
	default boolean isAnimationPlaying(int state)
	{
		return this.getAnimationState() == state && this.isAnimationPlaying();
	}
	
	default boolean canUse()
	{
		return true;
	}
	
	default boolean canMoveToTarget()
	{
		return true;
	}
	
	default boolean canLookAtTarget()
	{
		return true;
	}
	
	void setAnimationState(int state);
	
	int getAnimationState();
	
	void setAnimationTick(int tick);
	
	int getAnimationTick();

	AnimationStateHolder getStateHolder();

	//helper for get tick of animation length;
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
