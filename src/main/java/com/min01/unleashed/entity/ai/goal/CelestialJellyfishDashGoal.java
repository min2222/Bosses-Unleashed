package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.util.CombatUtil;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.sound.UnleashedSounds;

import net.minecraft.world.entity.ai.goal.Goal;

public class CelestialJellyfishDashGoal extends AbstractAnimationGoal<CelestialJellyfishEntity>
{
	public CelestialJellyfishDashGoal(CelestialJellyfishEntity mob)
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setTeleportPos(this.mob.findDashPos());
		this.mob.setAnimationState(2);
	}
	
	@Override
	public boolean canUse()
	{
		//0 = dash;
		//can't use if last summoned clone was dash;
		if(this.mob.getCloneId() == 0 || this.mob.getCloneCount() > 0)
		{
			return false;
		}
		return super.canUse();
	}

	@Override
	public void run() 
	{
		CombatUtil.dashToward(this.mob, 10.0F, 0.0F);
		this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_DASH.get(), 3.0F, 1.0F);
		this.mob.setDashCount(this.mob.getDashCount() + 1);
	}
	
	@Override
	public void stop() 
	{
		if(!this.mob.isDashDone())
		{
			return;
		}
		super.stop();
		//close distance due to short damage phase;
		this.mob.setTeleportPos(this.mob.findTeleportPos(5, 10));
		this.mob.setDamagePhase(true);
	}

	@Override
	public int getDuration()
	{
		//10 tick (0.5 sec) after dash;
		return this.getDelay() + 10;
	}
	
	@Override
	public int getDelay() 
	{
		//total 640 tick (320 tick per scale dir), and decrease/increase 20 per tick;
		//so 640 / 20 = 32, 32 tick per teleport;
		//and 30 tick (1.5 sec) delay before dash;
		return 62;
	}
	
	@Override
	public int getInterval()
	{
		return 500;
	}
}