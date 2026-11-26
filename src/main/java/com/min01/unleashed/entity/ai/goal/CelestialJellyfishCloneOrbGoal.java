package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.CelestialJellyfishCloneEntity;

import net.minecraft.world.entity.ai.goal.Goal;

public class CelestialJellyfishCloneOrbGoal extends AbstractAnimationGoal<CelestialJellyfishCloneEntity>
{
	public CelestialJellyfishCloneOrbGoal(CelestialJellyfishCloneEntity mob) 
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public void start()
	{
		super.start();
		//no teleport;
		this.mob.setAnimationState(2);
	}
	
	@Override
	public boolean canUse()
	{
		if(this.mob.getCloneId() != 1)
		{
			return false;
		}
		return super.canUse();
	}
	
	@Override
	public void stop()
	{
		super.stop();
		//distance doesn't really matter;
		this.mob.setTeleportPos(this.mob.findTeleportPos());
	}

	@Override
	public int getDuration()
	{
		return 120;
	}
}