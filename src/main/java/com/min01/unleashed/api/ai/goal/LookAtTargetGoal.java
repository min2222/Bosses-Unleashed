package com.min01.unleashed.api.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.entity.animatable.IAnimatableEntity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public class LookAtTargetGoal<T extends Mob & IAnimatableEntity> extends Goal
{
	protected final T mob;
	
	public LookAtTargetGoal(T mob) 
	{
		this.mob = mob;
		this.setFlags(EnumSet.of(Goal.Flag.LOOK));
	}
	
	@Override
	public boolean canUse() 
	{
		return this.mob.canLookAtTarget() && this.mob.getTarget() != null && this.mob.getTarget().isAlive();
	}
	
	@Override
	public void tick() 
	{
		if(this.mob.getTarget() != null)
		{
			this.mob.lookAtTarget();
		}
	}
	
	@Override
	public boolean requiresUpdateEveryTick() 
	{
		return true;
	}
}
