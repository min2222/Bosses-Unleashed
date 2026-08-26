package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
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
		return super.canUse() && this.mob.getPhase() >= 1 && this.mob.isWithinMeleeAttackRange(this.mob.getTarget());
	}
	
	@Override
	public boolean canContinueToUse() 
	{
		return super.canContinueToUse() && this.mob.getAnimationState() == 11;
	}
	
	@Override
	public void stop() 
	{
		super.stop();
		this.mob.setAnimationState(12);
		this.mob.setAnimationTick(100);
	}

	@Override
	public int getDuration() 
	{
		return 16;
	}

	@Override
	public int getInterval() 
	{
		return 200;
	}
}
