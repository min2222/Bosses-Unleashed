package com.min01.unleashed.api.animation;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;

public interface IAnimatable
{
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
	
	default int getPassedTick(int maxTick)
	{
		return maxTick - this.getAnimationTick();
	}
	
	void setAnimationState(int state);
	
	int getAnimationState();
	
	void setAnimationTick(int tick);
	
	int getAnimationTick();

	AnimationStateHolder getStateHolder();
}