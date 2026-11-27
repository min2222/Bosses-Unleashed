package com.min01.unleashed.api.animation;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.CurrentAnimationState;
import com.min01.unleashed.api.entity.IAnimatable;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;

//modified version of WalkAnimationState
public class AdvancedAnimationState extends AnimationState
{
	//fields from WalkAnimationState;
	protected float speedOld;
	protected float speed;
	protected float position;
	
	//parameters from HierarchicalModel#animateWalk
	protected float scaleFactor = 1.0F;
	protected float maxSpeed = 1.0F;
	
	//additional properties;
	protected float lerpSpeed = 1.0F;
	protected float playSpeed = 4.0F;
	protected boolean looping;
	//if this is idle anim;
	protected boolean idle;
	//if this is walk anim;
	protected boolean walk;
	//prevent idle and walk anim playing;
	protected boolean hold;
	
	//max tick;
	protected int animationLength;
	//current tick;
	protected int animationTick;
	
	//current animation;
	protected CurrentAnimationState currentState;
	
	public AdvancedAnimationState(float seconds)
	{
		//convert to tick;
		this.animationLength = (int) Math.ceil(seconds * 20);
	}
	
	public AdvancedAnimationState(int tick)
	{
		//or just raw tick;
		this.animationLength = tick;
	}
	
	public AdvancedAnimationState()
	{
		//loop doesn't need real length;
		this.animationLength = 1;
		this.looping = true;
	}
	
	public AdvancedAnimationState factor(float factor)
	{
		this.scaleFactor = factor;
		this.maxSpeed = factor;
		return this;
	}
	
	public AdvancedAnimationState scaleFactor(float scaleFactor)
	{
		this.scaleFactor = scaleFactor;
		return this;
	}
	
	public AdvancedAnimationState maxSpeed(float maxSpeed)
	{
		this.maxSpeed = maxSpeed;
		return this;
	}
	
	public AdvancedAnimationState lerpSpeed(float lerpSpeed)
	{
		this.lerpSpeed = lerpSpeed;
		return this;
	}
	
	public AdvancedAnimationState playSpeed(float playSpeed)
	{
		this.playSpeed = playSpeed;
		return this;
	}
	
	public AdvancedAnimationState idle()
	{
		this.idle = true;
		return this;
	}
	
	public AdvancedAnimationState walk()
	{
		this.walk = true;
		return this;
	}
	
	public AdvancedAnimationState hold()
	{
		this.hold = true;
		return this;
	}
	
	@Override
	public void start(int pTickCount)
	{
		super.start(pTickCount);
		//initialize value;
		this.animationTick = this.animationLength;
		
		//update to one currently playing;
		//walk and idle anim must call update before call start; 
		if(this.currentState != null)
		{
			//exclude walk and idle;
			if(!this.walk && !this.idle)
			{
				this.currentState.setCurrentState(this);
			}
			//separated for mob that use multiple idle and walk;
			if(this.walk)
			{
				this.currentState.setWalkState(this);
			}
			if(this.idle)
			{
				this.currentState.setIdleState(this);
			}
		}
	}
	
	@Override
	public void stop()
	{
		super.stop();
		//reset to 0;
		this.animationTick = 0;
		//shouldn't reset current animation;
	}
	
	public void update(IAnimatable animatable)
	{
		this.currentState = animatable.getCurrentAnimation();
		//keep 1.0 speed for loop;
		if(this.animationTick > 0 && !this.looping)
		{
			this.animationTick--;
		}
		this.updateAnimation(this.animationTick);
	}
	
    //same logic with LivingEntity#updateWalkAnimation;
    public void updateAnimation(float animationTick)
    {
        float speed = Math.min(animationTick * this.playSpeed, 1.0F);
        this.update(speed, this.lerpSpeed);
    }

	public void update(float pNewSpeed, float pPartialTick)
	{
		this.speedOld = this.speed;
		this.speed += (pNewSpeed - this.speed) * pPartialTick;
		this.position += this.speed;
	}

    public float getScaleFactor()
	{
		return this.scaleFactor;
	}
    
    public float getMaxSpeed()
	{
		return this.maxSpeed;
	}
    
    public int getAnimationLength()
    {
    	return this.animationLength;
    }
	
	public void setSpeed(float pSpeed)
	{
		this.speed = pSpeed;
	}

	public float speed()
	{
		return this.speed;
	}

	public float speed(float pPartialTick)
	{
		return Math.min(Mth.lerp(pPartialTick, this.speedOld, this.speed), 1.0F);
	}

	public float position()
	{
		return this.position;
	}

	public float position(float pPartialTick)
	{
		return this.position - this.speed * (1.0F - pPartialTick);
	}
	
	public boolean isMoving()
	{
		return this.speed > 1.0E-5F;
	}
}