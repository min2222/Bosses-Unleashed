package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CultistShamanEntity;
import com.min01.unleashed.entity.projectile.ArcanaOrbEntity;

public class CultistShamanRangedAttackGoal extends AbstractAnimationGoal<CultistShamanEntity>
{
	public CultistShamanRangedAttackGoal(CultistShamanEntity mob) 
	{
		super(mob);
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(2);
	}
	
	@Override
	public boolean canUse() 
	{
		return super.canUse() && this.mob.distanceTo(this.mob.getTarget()) >= 4.0F && this.mob.distanceTo(this.mob.getTarget()) <= 10.0F;
	}
	
	@Override
	public void run() 
	{
		ArcanaOrbEntity orb = new ArcanaOrbEntity(UnleashedEntities.ARCANA_ORB.get(), this.mob.level);
		orb.setOwner(this.mob);
		orb.setDamage(8.0F);
		orb.setPos(this.mob.getEyePosition());
		orb.shootFromRotation(this.mob, this.mob.getXRot(), this.mob.getYHeadRot(), 0.0F, 1.0F, 1.0F);
		this.mob.level.addFreshEntity(orb);
	}

	@Override
	public int getDuration() 
	{
		return 20;
	}
	
	@Override
	public int getDelay() 
	{
		return 12;
	}

	@Override
	public int getInterval() 
	{
		return 20;
	}
}
