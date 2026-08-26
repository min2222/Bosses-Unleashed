package com.min01.unleashed.entity.ai.goal;

import java.util.List;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.NoxEntity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NoxSmashGoal extends AbstractAnimationGoal<NoxEntity>
{
	public NoxSmashGoal(NoxEntity mob)
	{
		super(mob);
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(5);
	}
	
	@Override
	public boolean canUse()
	{
		return super.canUse() && this.mob.getPhase() < 1 && this.mob.distanceTo(this.mob.getTarget()) <= 5.0F;
	}
	
	@Override
	public void run()
	{
		Vec3 pos = this.mob.modelPartPos.getPos("weapon");
		float size = 4.0F;
		List<LivingEntity> list = this.mob.level.getEntitiesOfClass(LivingEntity.class, new AABB(-size, -size, -size, size, size, size).move(pos), t -> t != this.mob && !t.isAlliedTo(this.mob));
		list.forEach(t -> 
		{
			this.mob.doHurtTarget(t);
		});
	}

	@Override
	public int getDuration()
	{
		return 38;
	}
	
	@Override
	public int getDelay() 
	{
		return 14;
	}

	@Override
	public int getInterval() 
	{
		return 30;
	}
}