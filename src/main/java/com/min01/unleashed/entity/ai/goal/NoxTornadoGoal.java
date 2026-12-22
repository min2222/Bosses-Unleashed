package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.entity.living.NoxEntity;

public class NoxTornadoGoal extends AbstractAnimationGoal<NoxEntity>
{
	public NoxTornadoGoal(NoxEntity mob) 
	{
		super(mob);
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(11);
	}
	
	@Override
	public boolean canUse() 
	{
		return super.canUse() && this.mob.getPhase() > 0 && this.mob.distanceTo(this.mob.getTarget()) <= 8.0F;
	}

	@Override
	public int getDuration() 
	{
		return CommonUtil.convertToTick(0.8F);
	}

	@Override
	public int getInterval() 
	{
		return 600;
	}
}
