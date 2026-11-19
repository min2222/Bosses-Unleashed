package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;

import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

public class CelestialJellyfishDashGoal extends AbstractCelestialJellyfishGoal
{
	public CelestialJellyfishDashGoal(CelestialJellyfishEntity mob)
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setTeleportPos(this.mob.findDashPos());
		this.mob.setAnimationState(2);
	}
	
	@Override
	public void tick()
	{
		super.tick();
		if(this.getPassedTick() >= this.getDelay())
		{
			UnleashedUtil.lookAtDirection(this.mob, Anchor.EYES);
			List<LivingEntity> list = this.mob.level.getEntitiesOfClass(LivingEntity.class, this.mob.getBoundingBox().inflate(1.85F), t -> !(t instanceof CelestialJellyfishEntity) && !t.isAlliedTo(this.mob));
			list.forEach(t -> 
			{
				this.mob.doHurtTarget(t);
			});
			if(this.mob.getAnimationTick() % 2 == 0)
			{
				Vec3 lookPos = UnleashedUtil.getViewVector(this.mob.position(), 0.0F, this.mob.getYHeadRot(), 0, 0, -15.0F);
				CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), this.mob.level);
				orb.setDamage(35.0F);
				orb.setSize(3.0F);
				orb.setPos(lookPos);
				orb.setOwner(this.mob);
				this.mob.level.addFreshEntity(orb);
			}
		}
		else if(this.mob.getTarget() != null)
		{
			this.mob.lookAt(Anchor.EYES, this.mob.getTarget().getEyePosition());
			this.mob.yBodyRot = this.mob.yHeadRot;
		}
	}

	@Override
	public void run() 
	{
		UnleashedUtil.dashToward(this.mob, 10.0F, 0.0F);
		this.mob.setShowWarning(false);
		this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_DASH.get(), 1.5F, 1.0F);
		this.mob.setDashCount(this.mob.getDashCount() + 1);
	}
	
	@Override
	public void stop() 
	{
		if(!this.mob.isDashDone())
		{
			return;
		}
		super.stop();
		//close distance due to short deal time;
		this.mob.setTeleportPos(this.mob.findTeleportPos(5, 10));
		this.mob.setDealTime(true);
	}

	@Override
	public int getDuration()
	{
		return 72;
	}
	
	@Override
	public int getDelay() 
	{
		//total 640 tick (320 tick per scale dir), and decrease/increase 20 per tick;
		//so 640 / 20 = 32, took 32 tick per teleport;
		//and 30 tick (1.5 sec) delay before dash;
		return 62;
	}

	@Override
	public int getInterval()
	{
		return 20;
	}
}