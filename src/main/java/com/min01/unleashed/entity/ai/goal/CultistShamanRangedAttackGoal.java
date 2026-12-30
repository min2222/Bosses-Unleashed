package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CultistShamanEntity;
import com.min01.unleashed.entity.projectile.EmberFireballEntity;

import net.minecraft.sounds.SoundEvents;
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
		EmberFireballEntity fireball = new EmberFireballEntity(UnleashedEntities.EMBER_FIREBALL.get(), this.mob.level);
		fireball.setOwner(this.mob);
		fireball.setDamage(6.0F);
		fireball.setScale(2.0F);
		fireball.setPos(this.mob.getEyePosition());
		fireball.shootFromRotation(this.mob, this.mob.getXRot(), this.mob.getYHeadRot(), 0.0F, 1.0F, 0.25F);
		fireball.setSpawnPillar(false);
		this.mob.level.addFreshEntity(fireball);
		this.mob.playSound(SoundEvents.FIRECHARGE_USE, 3.0F, 1.0F);
	}
	
	@Override
	public int getDelay() 
	{
		return CommonUtil.convertToTick(0.6F);
	}
}
