package com.min01.unleashed.api.animation;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.entity.animatable.IAnimatable;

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
	public float lerpSpeed = 0.2F;
	//toggle lerp angle;
	public boolean lerpAngle = true;
	//in case rotation value is too large (over 1000 degrees);
	public boolean normalizeAngle;
	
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
	
	public AdvancedAnimationState noLerpAngle()
	{
		this.lerpAngle = false;
		return this;
	}
	
	public AdvancedAnimationState normalizeAngle()
	{
		this.normalizeAngle = true;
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
			if(this.stateHolder.prevState() == null)
			{
				this.stateHolder.setPrevState(this);
			}
			this.started = true;
		}
	}
	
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
		if(this.animatable != null)
		{
			this.animatable.onAnimationTick();
		}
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
	
	public long limbSwing()
	{
		return this.limbSwing;
	}
	
	public float limbSwingAmount()
	{
		return this.limbSwingAmount;
	}

	//dark magic, prevent server crash while preserve logic;
	@OnlyIn(Dist.CLIENT)
	public void setDefinition(AnimationDefinition definition)
	{
		this.definition = definition;
	}

	//dark magic, prevent server crash while preserve logic;
	@OnlyIn(Dist.CLIENT)
	public AnimationDefinition definition()
	{
		return this.definition;
	}
	
	public AnimationStateHolder stateHolder()
	{
		return this.stateHolder;
	}
}