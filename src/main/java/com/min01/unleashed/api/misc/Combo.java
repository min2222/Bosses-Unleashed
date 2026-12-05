package com.min01.unleashed.api.misc;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.ai.goal.AbstractForceTriggerableGoal;
import com.min01.unleashed.api.entity.animatable.IAnimatable;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

//trigger another goal after end of current one, for boss monsters;
public abstract class Combo<T extends Mob & IAnimatable>
{
	public abstract void combo(T mob, AbstractAnimationGoal<T> goal);
	
	public void forceTrigger(T mob, Class<? extends Goal> goal)
	{
		AbstractForceTriggerableGoal.forceTriggerGoal(mob, goal.getName());
	}
}
