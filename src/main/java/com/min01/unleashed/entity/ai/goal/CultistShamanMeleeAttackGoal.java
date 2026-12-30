package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.entity.living.CultistShamanEntity;
import com.min01.unleashed.sound.UnleashedSounds;

import net.minecraft.world.entity.ai.goal.Goal;

public class CultistShamanMeleeAttackGoal extends AbstractAnimationGoal<CultistShamanEntity>
{
	public CultistShamanMeleeAttackGoal(CultistShamanEntity mob) 
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(1);
	}
	
	@Override
	public boolean canUse() 
	{
		return super.canUse() && this.mob.distanceTo(this.mob.getTarget()) <= 2.5F;
	}
	
	@Override
	public void run() 
	{
		if(this.mob.getTarget() != null && this.mob.distanceTo(this.mob.getTarget()) <= 2.5F)
		{
			this.mob.doHurtTarget(this.mob.getTarget());
			this.mob.playSound(UnleashedSounds.NOX_SWING.get(), 3.0F, 1.0F);
		}
	}

	@Override
	public int getDuration() 
	{
		return CommonUtil.convertToTick(1.825F);
	}
	
	@Override
	public int getDelay() 
	{
		return CommonUtil.convertToTick(0.6F);
	}

	@Override
	public int getInterval() 
	{
		return 10;
	}
}
