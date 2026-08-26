package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.entity.living.CelestialJellyfishEntity;

//TODO
public class CelestialJellyfishCloneGoal extends AbstractCelestialJellyfishGoal
{
	public CelestialJellyfishCloneGoal(CelestialJellyfishEntity mob) 
	{
		super(mob);
	}
	
	@Override
	public void start() 
	{
		super.start();
	}
	
	@Override
	public boolean canUse()
	{
		if(this.mob.isClone())
		{
			return false;
		}
		return false; //super.canUse() && this.mob.getPhase() > 1;
	}
	
	@Override
	public void tick() 
	{
		super.tick();
	}
	
	@Override
	public void run() 
	{
		super.run();
	}
	
	@Override
	public void stop() 
	{
		super.stop();
	}
	
	@Override
	public int getDuration() 
	{
		return 0;
	}
	
	@Override
	public int getDelay()
	{
		return super.getDelay();
	}

	@Override
	public int getInterval() 
	{
		return 0;
	}
}
