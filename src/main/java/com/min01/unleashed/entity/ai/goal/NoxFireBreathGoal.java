package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.entity.living.NoxEntity;

import net.minecraft.world.entity.ai.goal.Goal;

public class NoxFireBreathGoal extends AbstractAnimationGoal<NoxEntity>
{
	public NoxFireBreathGoal(NoxEntity mob) 
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(7);
	}
	
	@Override
	public boolean canUse() 
	{
		return super.canUse() && this.mob.distanceTo(this.mob.getTarget()) >= 15.0F;
	}

	@Override
	public int getDuration() 
	{
		return CommonUtil.convertToTick(1.5F);
	}
	
	@Override
	public int getInterval()
	{
		return 400;
	}
}
