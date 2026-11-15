package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CultistShamanEntity;
import com.min01.unleashed.entity.projectile.ArcanaOrbEntity;

import net.minecraft.world.entity.ai.goal.Goal;

public class CultistShamanRangedAttackGoal extends AbstractAnimationGoal<CultistShamanEntity>
{
	public CultistShamanRangedAttackGoal(CultistShamanEntity mob) 
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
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
		return super.canUse() && this.mob.distanceTo(this.mob.getTarget()) >= 4.0F && this.mob.distanceTo(this.mob.getTarget()) <= 8.0F;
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
