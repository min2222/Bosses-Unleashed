package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.MadLumberjackEntity;
import com.min01.unleashed.util.UnleashedUtil;

public class BruteGrabGoal extends AbstractAnimationGoal<MadLumberjackEntity>
{
	public BruteGrabGoal(MadLumberjackEntity mob) 
	{
		super(mob);
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(8);
	}
	
	@Override
	public boolean canUse() 
	{
		return super.canUse() && this.mob.getPhase() >= 2 && this.mob.distanceTo(this.mob.getTarget()) >= 15.0F && this.mob.getRandom().nextInt(4) == 0;
	}
	
	@Override
	public void run() 
	{
		if(this.mob.getTarget() != null)
		{
			float dist = this.mob.distanceTo(this.mob.getTarget()) / 4.0F;
			UnleashedUtil.dashToward(this.mob, dist, 0.25F);
		}
	}

	@Override
	public int getDuration()
	{
		return 40;
	}
	
	@Override
	public int getDelay() 
	{
		return 15;
	}

	@Override
	public int getInterval() 
	{
		return 20;
	}
}
