package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.living.MiniJellyfishEntity;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class MiniJellyfishDashGoal extends AbstractAnimationGoal<MiniJellyfishEntity>
{
	public MiniJellyfishDashGoal(MiniJellyfishEntity mob)
	{
		super(mob);
	}
	
	@Override
	public void start()
	{
		super.start();
		this.mob.setAnimationState(1);
		if(this.mob.getTarget() != null)
		{
			LivingEntity target = this.mob.getTarget();
			Vec3 start = this.mob.position();
			Vec3 end = target.position().add(0.0F, target.getBbHeight() / 2.0F, 0.0F);
			
			//basically behind of target;
			Vec2 rotation = UnleashedUtil.lookAt(start, end);
			Vec3 view = UnleashedUtil.getViewVector(end, rotation.x, rotation.y, UnleashedConfig.miniJellyfishDashDist.get());
			
			double speed = UnleashedUtil.getSpeedToward(this.mob, start, view);
			Vec3 motion = UnleashedUtil.getVectorToward(start, view, Math.min(speed, UnleashedConfig.miniJellyfishDashDist.get()));
			
			this.mob.lookAtTarget();
			this.mob.setDeltaMovement(motion);
		}
	}
	
	@Override
	public void tick() 
	{
		super.tick();
		UnleashedUtil.lookAtDirection(this.mob, Anchor.EYES);
	}
	
	@Override
	public boolean requiresUpdateEveryTick()
	{
		return true;
	}

	@Override
	public int getInterval() 
	{
		return UnleashedConfig.miniJellyfishCooldown.get();
	}
}