package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.MiniJellyfishEntity;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.world.phys.Vec3;

public class MiniJellyfishDashGoal extends AbstractAnimationGoal<MiniJellyfishEntity>
{
	public MiniJellyfishDashGoal(MiniJellyfishEntity mob)
	{
		super(mob);
	}
	
	@Override
	public void tick() 
	{
		super.tick();
		this.mob.lookAt(Anchor.EYES, this.mob.position().add(this.mob.getDeltaMovement().scale(100)));
	}

	@Override
	public void run() 
	{
		if(this.mob.getTarget() != null)
		{
			Vec3 motion = UnleashedUtil.getVelocityTowards(this.mob.position(), this.mob.getTarget().getEyePosition(), 1.5F);
			this.mob.setDeltaMovement(motion);
		}
		this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_DASH.get(), 1.5F, 1.0F);
	}

	@Override
	public int getDuration()
	{
		return 20;
	}
	
	@Override
	public int getDelay() 
	{
		return 1;
	}

	@Override
	public int getInterval() 
	{
		return 30;
	}
}