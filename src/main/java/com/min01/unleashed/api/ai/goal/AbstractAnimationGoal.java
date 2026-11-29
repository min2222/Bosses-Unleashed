package com.min01.unleashed.api.ai.goal;

import com.min01.unleashed.api.entity.IAnimatable;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public abstract class AbstractAnimationGoal<T extends Mob & IAnimatable> extends Goal
{
	protected int duration;
	protected int delay;
	protected int interval;
	
	protected final T mob;
	
	public AbstractAnimationGoal(T mob) 
	{
		this.mob = mob;
	}
	
    @Override
    public boolean canUse() 
    {
    	if(!this.mob.canUse())
    	{
    		return false;
    	}
    	LivingEntity target = this.mob.getTarget();
    	if(target != null && target.isAlive()) 
    	{
    		if(this.mob.isAnimationPlaying())
    		{
    			return false;
    		}
			return this.mob.tickCount >= this.interval;
    	}
		return false;
    }

    @Override
    public boolean canContinueToUse() 
    {
    	if(!this.mob.canUse() || this.mob.tickCount < this.interval)
    	{
    		return false;
    	}
    	if(this.mob.getTarget() == null || !this.mob.getTarget().isAlive() || !this.mob.isAlive())
    	{
    		return false;
    	}
    	return this.mob.isAnimationPlaying() && this.duration-- > 0;
    }
    
    @Override
    public void start()
    {
    	this.duration = this.adjustedTickDelay(this.getDuration());
    	this.delay = this.adjustedTickDelay(this.getDelay());
    	this.mob.setAnimationTick(this.getDuration());
    	this.stopNavigation();
    }
	
    @Override
    public void tick() 
    {
    	if(--this.delay == 0) 
    	{
    		this.run();
    	}
    }
    
	@Override
	public void stop()
	{
    	this.interval = this.mob.tickCount + this.getInterval();
	}
	
    public void run()
    {
    	
    }
    
    public void stopNavigation()
    {
    	this.mob.getNavigation().stop();
    }
    
    public void resetDelay(int delay)
    {
    	this.delay = this.adjustedTickDelay(delay);
    }

    public int getDuration()
    {
    	return 20;
    }

    public int getDelay()
    {
    	return 20;
    }

    public int getInterval()
    {
    	return 20;
    }
    
    public int getPassedTick()
    {
    	return this.getDuration() - this.mob.getAnimationTick();
    }
    
    public int convertToTick(float seconds)
    {
    	return this.mob.convertToTick(seconds);
    }
}