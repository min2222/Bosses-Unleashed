package com.min01.unleashed.api.ai.goal;

import com.min01.unleashed.api.entity.IAnimatable;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public abstract class AbstractAnimationGoal<T extends Mob & IAnimatable> extends Goal
{
	protected int delay;
	protected int cooldown;
	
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
			return this.mob.tickCount >= this.cooldown;
    	}
		return false;
    }

    //if there is animation that supposed to play after this goal stopped (with onAnimationEnd);
    //using isAnimationPlaying (tick > 0) make goal doesn't stop, since last execution is at tick == 2;
    @Override
    public boolean canContinueToUse() 
    {
    	return this.mob.getAnimationTick() > 2;
    }
    
    @Override
    public void start()
    {
    	this.mob.setAggressive(true);
    	this.mob.setAnimationTick(this.getDuration());
    	this.delay = this.adjustedTickDelay(this.getDelay());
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
		this.mob.setAggressive(false);
    	this.cooldown = this.mob.tickCount + this.getInterval();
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

    public int getDelay()
    {
    	return 20;
    }

    public int getDuration()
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
    	return (int) Math.round(seconds * 20);
    }
}