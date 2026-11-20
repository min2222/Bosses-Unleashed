package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.projectile.ArcanaOrbEntity;

import net.minecraft.world.entity.ai.goal.Goal;

public class NoxShootOrbGoal extends AbstractAnimationGoal<NoxEntity>
{
	public NoxShootOrbGoal(NoxEntity mob) 
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(6);
	}
	
	@Override
	public boolean canUse() 
	{
		return super.canUse() && this.mob.distanceTo(this.mob.getTarget()) <= 20.0F && this.mob.distanceTo(this.mob.getTarget()) >= 6.0F;
	}
	
	@Override
	public void tick()
	{
		super.tick();
	}
	
	@Override
	public void run() 
	{
		ArcanaOrbEntity orb = new ArcanaOrbEntity(UnleashedEntities.ARCANA_ORB.get(), this.mob.level);
		orb.setOwner(this.mob);
		orb.setDamage(10.0F);
		orb.setSize(3.0F);
		if(this.mob.getPhase() >= 1)
		{
			orb.setDamage(14.0F);
			orb.setSize(5.0F);
		}
		orb.setPos(this.mob.modelPartPos.getPos("groin"));
		orb.shootFromRotation(this.mob, this.mob.getXRot(), this.mob.getYHeadRot(), 0.0F, 1.5F, 0.0F);
		this.mob.level.addFreshEntity(orb);
	}

	@Override
	public int getDuration() 
	{
		return 26;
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
