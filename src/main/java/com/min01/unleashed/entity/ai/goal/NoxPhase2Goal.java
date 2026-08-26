package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.NoxEntity;

import net.minecraft.world.entity.ai.attributes.Attributes;

public class NoxPhase2Goal extends AbstractAnimationGoal<NoxEntity>
{
	public NoxPhase2Goal(NoxEntity mob) 
	{
		super(mob);
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(10);
	}
	
	@Override
	public boolean canUse() 
	{
		return this.mob.getPhase() < 1 && this.mob.getHealth() <= this.mob.getMaxHealth() / 2.0F;
	}
	
	@Override
	public void run() 
	{
		this.mob.setPhase(1);
		this.mob.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(14.0D);
	}

	@Override
	public int getDuration() 
	{
		return 140;
	}
	
	@Override
	public int getDelay() 
	{
		return 85;
	}

	@Override
	public int getInterval() 
	{
		return 1000;
	}
}
