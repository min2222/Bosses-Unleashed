package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.util.CombatUtil;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.living.NoxEntity.SwingType;
import com.min01.unleashed.sound.UnleashedSounds;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NoxSwingGoal extends AbstractAnimationGoal<NoxEntity>
{
	public SwingType type = SwingType.SINGLE;
	
	public NoxSwingGoal(NoxEntity mob)
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}
	
	@Override
	public void start() 
	{
		//before getDuration is called;
		this.type = SwingType.getRandom(this.mob);
		super.start();
		this.mob.setAnimationState(this.type.getAnimationState());
	}
	
	@Override
	public boolean canUse()
	{
		return super.canUse() && this.mob.distanceTo(this.mob.getTarget()) <= 6.0F;
	}
	
	@Override
	public void tick()
	{
		int passedTick = this.getPassedTick();
		for(int[] hit : this.type.getTick())
		{
			int startTick = hit[0];
			int duration = hit[1];
			if(passedTick == startTick - 4)
			{
				double speed = 1.0F;
				if(this.mob.getTarget() != null)
				{
					speed = CommonUtil.getSpeedToward(this.mob, this.mob.position(), this.mob.getTarget().position());
				}
				CombatUtil.dashToward(this.mob, Math.min(speed, 3.0F), 0.0F);
				this.mob.playSound(UnleashedSounds.NOX_SWING.get(), 5.0F, 1.0F);
			}
			if(passedTick <= startTick)
			{
				if(this.mob.getTarget() != null)
				{
					this.mob.lookAtTarget();
				}
			}
			if(passedTick >= startTick && passedTick <= startTick + duration)
			{
				Vec3 pos = this.mob.getModelPartPos().getPos("eye");
				AABB aabb = AABB.ofSize(pos, 3.0F, 3.0F, 3.0F);
				//debug;
				//CommonUtil.spawnDebugParticle(this.mob.level, aabb);
				
				List<LivingEntity> list = this.mob.level.getEntitiesOfClass(LivingEntity.class, aabb, t -> t != this.mob && !t.isAlliedTo(this.mob));
				list.forEach(t -> 
				{
					this.mob.doHurtTarget(t);
				});
			}
		}
	}
	
	//required for lookAtTarget ig?
	@Override
	public boolean requiresUpdateEveryTick()
	{
		return true;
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