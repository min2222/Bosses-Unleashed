package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;

import net.minecraft.world.phys.Vec3;

public abstract class AbstractCelestialJellyfishGoal extends AbstractAnimationGoal<CelestialJellyfishEntity>
{
	public AbstractCelestialJellyfishGoal(CelestialJellyfishEntity mob)
	{
		super(mob);
	}
	
	@Override
	public boolean canUse()
	{
		if(this.mob.getPhase() <= 0 || !this.mob.getTeleportPos().equals(Vec3.ZERO) || this.mob.isDealTime() || this.mob.getPhase() >= 3)
		{
			return false;
		}
		return super.canUse();
	}
}
