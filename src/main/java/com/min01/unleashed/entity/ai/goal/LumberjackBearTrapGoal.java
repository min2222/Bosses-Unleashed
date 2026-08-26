package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.MadLumberjackEntity;

public class LumberjackBearTrapGoal extends AbstractAnimationGoal<MadLumberjackEntity>
{
	public LumberjackBearTrapGoal(MadLumberjackEntity mob) 
	{
		super(mob);
	}
	
	@Override
	public void start() 
	{
		super.start();
		//TODO deploy animation
	}
	
	@Override
	public boolean canUse() 
	{
		return super.canUse() && this.mob.getPhase() == 1;
	}
	
	@Override
	public void run() 
	{
		/*BearTrapEntity trap = new BearTrapEntity(UnleashedEntities.BEAR_TRAP.get(), this.mob.level);
		trap.setPos(this.mob.position());
		trap.setOwner(this.mob);
		this.mob.level.addFreshEntity(trap);*/
	}

	@Override
	public int getDuration()
	{
		return 1;
	}
	
	@Override
	public int getDelay() 
	{
		return 1;
	}

	@Override
	public int getInterval() 
	{
		return 400;
	}
}
