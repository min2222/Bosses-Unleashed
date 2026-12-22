package com.min01.unleashed.api.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.entity.animatable.IAnimatableEntity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public class MoveToTargetGoal<T extends Mob & IAnimatableEntity> extends Goal
{
	protected final T mob;
	
	public MoveToTargetGoal(T mob) 
	{
		this.mob = mob;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public boolean canUse() 
	{
		return this.mob.canMoveToTarget() && this.mob.getTarget() != null && this.mob.getTarget().isAlive();
	}
	
	@Override
	public void tick() 
	{
		if(this.mob.getTarget() != null)
		{
			this.mob.moveToTarget();
		}
	}
	
	@Override
	public boolean requiresUpdateEveryTick() 
	{
		return true;
	}
	
	@Override
	public void stop() 
	{
		this.mob.getNavigation().stop();
	}
}
