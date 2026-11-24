package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.world.entity.ai.goal.Goal;

public class CelestialJellyfishDashGoal extends AbstractCelestialJellyfishGoal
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
	public void run() 
	{
		UnleashedUtil.dashToward(this.mob, 10.0F, 0.0F);
		this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_DASH.get(), 1.5F, 1.0F);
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
		//close distance due to short deal time;
		this.mob.setTeleportPos(this.mob.findTeleportPos(5, 10));
		this.mob.setDealTime(true);
	}

	@Override
	public int getDuration()
	{
		return 72;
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
		int dealTime = this.mob.getPhase() == 2 ? UnleashedConfig.phase2DealTime.get() : UnleashedConfig.phase1DealTime.get();
		//deal time + 32 (teleport tick) + 200 tick (actual interval);
		return (dealTime + 32) + 200;
	}
}