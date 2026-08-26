package com.min01.unleashed.entity.ai.goal;

import java.util.List;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.living.NoxEntity.SwingType;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NoxSwingGoal extends AbstractAnimationGoal<NoxEntity>
{
	public boolean dash;
	public SwingType type = SwingType.SINGLE;
	
	public NoxSwingGoal(NoxEntity mob)
	{
		super(mob);
	}
	
	@Override
	public void start() 
	{
		this.type = SwingType.getRandom(this.mob);
		super.start();
		this.mob.setAnimationState(this.type.getAnimationState());
	}
	
	@Override
	public boolean canUse()
	{
		return super.canUse() && this.mob.isWithinMeleeAttackRange(this.mob.getTarget());
	}
	
	@Override
	public void tick() 
	{
		if(this.type.test(this.mob.getAnimationTick(), this.getDuration()))
		{
			if(!this.dash)
			{
				UnleashedUtil.dashToward(this.mob, 0.5F, 0.0F);
				this.dash = true;
			}
			Vec3 pos = this.mob.modelPartPos.getPos("weapon");
			if(this.mob.getPhase() > 0)
			{
				pos = this.mob.modelPartPos.getPos("weapon2");
			}
			float size = 2.5F;
			List<LivingEntity> list = this.mob.level.getEntitiesOfClass(LivingEntity.class, new AABB(-size, -size, -size, size, size, size).move(pos), t -> t != this.mob && !t.isAlliedTo(this.mob));
			list.forEach(t -> 
			{
				this.mob.doHurtTarget(t);
			});
		}
		else
		{
			this.dash = false;
		}
	}

	@Override
	public int getDuration()
	{
		return this.type.getDuration();
	}

	@Override
	public int getInterval() 
	{
		return this.type.getInterval();
	}
}