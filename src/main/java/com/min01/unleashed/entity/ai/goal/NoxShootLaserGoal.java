package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.projectile.ArcanaLaserEntity;

public class NoxShootLaserGoal extends AbstractAnimationGoal<NoxEntity>
{
	public NoxShootLaserGoal(NoxEntity mob) 
	{
		super(mob);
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
		return super.canUse() && this.mob.getPhase() >= 1 && this.mob.distanceTo(this.mob.getTarget()) >= 7.0F;
	}
	
	@Override
	public boolean canContinueToUse() 
	{
		return super.canContinueToUse() && this.mob.getAnimationState() == 7;
	}
	
	@Override
	public void stop() 
	{
		this.mob.setAggressive(false);
    	this.cooldown = this.mob.tickCount + this.getInterval();
		this.mob.setAnimationState(8);
		this.mob.setAnimationTick(100);
		
		ArcanaLaserEntity laser = new ArcanaLaserEntity(UnleashedEntities.ARCANA_LASER.get(), this.mob.level);
		laser.setOwner(this.mob);
		laser.setPos(this.mob.modelPartPos.getPos("groin"));
		laser.setDamage(4.0F);
		laser.setSize(0.35F);
		this.mob.level.addFreshEntity(laser);
	}

	@Override
	public int getDuration() 
	{
		return 12;
	}

	@Override
	public int getInterval() 
	{
		return 300;
	}
}
