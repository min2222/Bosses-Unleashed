package com.min01.unleashed.api.animation;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.entity.IAnimatable;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.world.entity.AnimationState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

//modified version of AnimationState
public class AdvancedAnimationState extends AnimationState
{
	//dark magic, prevent server crash while preserve logic;
	@OnlyIn(Dist.CLIENT)
	protected AnimationDefinition definition;
	
	//lerp speed in second;
	protected float lerpSpeed = 0.2F;
	
	//stop() doesn't care it was actually started or not;
	protected boolean started;

	//for walk animations;
	protected long limbSwing = -1L;
	protected float limbSwingAmount = -1.0F;
	
	//holder class;
	protected final AnimationStateHolder stateHolder;
	protected IAnimatable animatable;

	public AdvancedAnimationState(IAnimatable animatable)
	{
		this(animatable.getStateHolder());
		this.animatable = animatable;
	}

	//for none entities;
	public AdvancedAnimationState(AnimationStateHolder stateHolder)
	{
		this.stateHolder = stateHolder;
	}
	
	public AdvancedAnimationState lerpSpeed(float lerpSpeed)
	{
		this.lerpSpeed = lerpSpeed;
		return this;
	}
	
	@Override
	public void start(int pTickCount)
	{
		super.start(pTickCount);
		if(!this.started)
		{
			this.stateHolder.setCurrentState(this);
			//init;
			if(this.stateHolder.getPrevState() == null)
			{
				this.stateHolder.setPrevState(this);
			}
			this.started = true;
		}
	}
	
	//only on client side;
	@Override
	public void stop()
	{
		super.stop();
		if(this.started)
		{
			this.stateHolder.setPrevState(this);
			this.started = false;
		}
	}
	
	//start animations before rendering;
	public void onAnimationStart()
	{
		this.animatable.onAnimationTick();
	}
	
	//for walk animations;
	public void setLimbSwing(long limbSwing, float limbSwingAmount)
	{
		this.limbSwing = limbSwing;
		this.limbSwingAmount = limbSwingAmount;
	}
	
	//default is -1;
	public boolean isWalkAnim()
	{
		return this.limbSwing >= 0L && this.limbSwingAmount >= 0.0F;
	}

	//dark magic, prevent server crash while preserve logic;
	@OnlyIn(Dist.CLIENT)
	public void setDefinition(AnimationDefinition definition)
	{
		this.definition = definition;
	}

	//dark magic, prevent server crash while preserve logic;
	@OnlyIn(Dist.CLIENT)
	public AnimationDefinition getDefinition()
	{
		return this.definition;
	}
	
	public IAnimatable getAnimatable()
	{
		return this.animatable;
	}
	
	public AnimationStateHolder getStateHolder()
	{
		return this.stateHolder;
	}
}