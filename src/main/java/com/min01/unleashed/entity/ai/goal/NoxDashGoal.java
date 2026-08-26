package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.util.UnleashedUtil;

public class NoxDashGoal extends AbstractAnimationGoal<NoxEntity>
{
	public NoxDashGoal(NoxEntity mob) 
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
		return super.canUse() && this.mob.distanceTo(this.mob.getTarget()) >= 12.0F;
	}
	
	@Override
	public void stop()
	{
		super.stop();
		if(this.mob.getTarget() != null)
		{
			float dist = this.mob.distanceTo(this.mob.getTarget()) / 2.0F;
			UnleashedUtil.dashToward(this.mob, dist, 0.0F);
		}
	}

	@Override
	public int getDuration()
	{
		return 17;
	}

	@Override
	public int getInterval() 
	{
		return 40;
	}
}
