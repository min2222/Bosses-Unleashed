package com.min01.unleashed.api.ai.goal;

import com.min01.unleashed.api.entity.animatable.IAnimatable;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.WrappedGoal;

public abstract class AbstractForceTriggerableGoal<T extends Mob & IAnimatable> extends AbstractAnimationGoal<T>
{
	protected boolean forceTriggered;
	
	public AbstractForceTriggerableGoal(T mob) 
	{
		super(mob);
	}
	
	@Override
	public boolean canUse() 
	{
		if(this.forceTriggered)
		{
			return true;
		}
		return super.canUse() && this.canTrigger();
	}
	
	@Override
	public void stop()
	{
		super.stop();
		this.forceTriggered = false;
	}
	
	public void forceTrigger()
	{
		this.forceTriggered = true;
	}
	
	public abstract boolean canTrigger();
	
	public static void forceTriggerGoal(Mob mob, String goalName)
	{
		for(WrappedGoal wrappedGoal : mob.goalSelector.getAvailableGoals())
		{
			if(wrappedGoal.getGoal() instanceof AbstractForceTriggerableGoal goal)
			{
				if(goal.getClass().getName().equals(goalName))
				{
					goal.forceTrigger();
				}
			}
		}
	}
}
