package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.projectile.EmberFireballEntity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;

public class NoxFireballGoal extends AbstractAnimationGoal<NoxEntity>
{
	public NoxFireballGoal(NoxEntity mob) 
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
		return super.canUse() && (this.mob.distanceTo(this.mob.getTarget()) >= 8.0F || this.mob.distanceTo(this.mob.getTarget()) <= 4.0F);
	}
	
	@Override
	public void run() 
	{
		EmberFireballEntity fireball = new EmberFireballEntity(UnleashedEntities.EMBER_FIREBALL.get(), this.mob.level);
		fireball.setOwner(this.mob);
		fireball.setDamage(UnleashedConfig.noxFireballDamage.get().floatValue());
		fireball.setFireSecond(UnleashedConfig.noxFireballFireDuration.get());
		fireball.setScale(2.0F);
		fireball.setPos(this.mob.getModelPartPos().getPos("groin"));
		fireball.shootFromRotation(this.mob, this.mob.getXRot(), this.mob.getYHeadRot(), 0.0F, 1.5F, 0.0F);
		this.mob.level.addFreshEntity(fireball);
		this.mob.playSound(SoundEvents.FIRECHARGE_USE, 5.0F, 1.0F);
	}

	@Override
	public int getDuration() 
	{
		return CommonUtil.convertToTick(1.75F);
	}

	@Override
	public int getInterval() 
	{
		return 80;
	}
}
