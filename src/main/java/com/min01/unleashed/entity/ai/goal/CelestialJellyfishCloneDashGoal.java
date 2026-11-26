package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.CelestialJellyfishCloneEntity;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.world.entity.ai.goal.Goal;

public class CelestialJellyfishCloneDashGoal extends AbstractAnimationGoal<CelestialJellyfishCloneEntity>
{
	public CelestialJellyfishCloneDashGoal(CelestialJellyfishCloneEntity mob)
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setTeleportPos(this.mob.findDashPos());
		this.mob.setAnimationState(1);
	}
	
	@Override
	public boolean canUse()
	{
		if(this.mob.getCloneId() != 0)
		{
			return false;
		}
		return super.canUse();
	}

	@Override
	public void run() 
	{
		UnleashedUtil.dashToward(this.mob, 10.0F, 0.0F);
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
		//distance doesn't really matter;
		this.mob.setTeleportPos(this.mob.findTeleportPos());
	}

	@Override
	public int getDuration()
	{
		//10 (0.5 sec) after dash;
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
}