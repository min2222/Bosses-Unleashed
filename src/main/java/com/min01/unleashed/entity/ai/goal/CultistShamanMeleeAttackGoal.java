package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.CultistShamanEntity;

public class CultistShamanMeleeAttackGoal extends AbstractAnimationGoal<CultistShamanEntity>
{
	public CultistShamanMeleeAttackGoal(CultistShamanEntity mob) 
	{
		super(mob);
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(1);
	}
	
	@Override
	public boolean canUse() 
	{
		return super.canUse() && this.mob.isWithinMeleeAttackRange(this.mob.getTarget());
	}
	
	@Override
	public void run() 
	{
		if(this.mob.getTarget() != null && this.mob.isWithinMeleeAttackRange(this.mob.getTarget()))
		{
			this.mob.doHurtTarget(this.mob.getTarget());
		}
	}

	@Override
	public int getDuration() 
	{
		return 37;
	}
	
	@Override
	public int getDelay() 
	{
		return 12;
	}

	@Override
	public int getInterval() 
	{
		return 10;
	}
}
