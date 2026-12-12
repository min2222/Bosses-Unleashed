package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CelestialJellyfishCloneEntity;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;

import net.minecraft.world.entity.ai.goal.Goal;

public class CelestialJellyfishCloneGoal extends AbstractAnimationGoal<CelestialJellyfishEntity>
{
	public CelestialJellyfishCloneGoal(CelestialJellyfishEntity mob) 
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setTeleportPos(this.mob.findTeleportPos());
		this.mob.setAnimationState(5);
		if(this.mob.getCloneId() == -1)
		{
			this.mob.setCloneId(this.mob.getRandom().nextBoolean() ? 0 : 1);
		}
	}
	
	@Override
	public boolean canUse()
	{
		if(this.mob.getPhase() < 2)
		{
			return false;
		}
		return super.canUse();
	}
	
	@Override
	public void run() 
	{
		CelestialJellyfishCloneEntity clone = new CelestialJellyfishCloneEntity(UnleashedEntities.CELESTIAL_JELLYFISH_CLONE.get(), this.mob.level);
		clone.setPos(this.mob.position());
		clone.setOwner(this.mob);
		clone.setCloneId(this.mob.getCloneId());
		clone.setVertical(true);
		this.mob.setCloneId(this.mob.getCloneId() == 0 ? 1 : 0);
		this.mob.setCloneCount(this.mob.getCloneCount() + 1);
		this.mob.level.addFreshEntity(clone);
	}
	
	@Override
	public void stop() 
	{
		if(!this.mob.isCloneDone())
		{
			return;
		}
		super.stop();
		//no damage phase;
		this.mob.setTeleportPos(this.mob.findTeleportPos());
	}
	
	@Override
	public int getDuration()
	{
		//delay + 1 sec;
		return this.getDelay() + 20;
	}
	
	@Override
	public int getDelay()
	{
		//32 tick (teleport time) + 40 tick (2 sec);
		return 72;
	}
	
	@Override
	public int getInterval()
	{
		return 100;
	}
}