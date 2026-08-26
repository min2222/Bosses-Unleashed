package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.MadLumberjackEntity;
import com.min01.unleashed.util.UnleashedUtil;

public class LumberjackPhase2Goal extends AbstractAnimationGoal<MadLumberjackEntity>
{
	public LumberjackPhase2Goal(MadLumberjackEntity mob) 
	{
		super(mob);
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setPhase(1);
		//TODO phase2;
	}
	
	@Override
	public boolean canUse() 
	{
		if(this.mob.isAnimationPlaying())
		{
			return false;
		}
		return this.mob.getPhase() == 0 && this.mob.getHealth() <= UnleashedUtil.percent(this.mob.getMaxHealth(), 70.0F);
	}

	@Override
	public int getDuration()
	{
		return 1;
	}

	@Override
	public int getInterval() 
	{
		return 1000;
	}
}
