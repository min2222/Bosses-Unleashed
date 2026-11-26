package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

public class CelestialJellyfishOrbGoal extends AbstractAnimationGoal<CelestialJellyfishEntity>
{
	public CelestialJellyfishOrbGoal(CelestialJellyfishEntity mob) 
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public void start()
	{
		super.start();
		this.mob.setTeleportPos(this.mob.findTeleportPos());
		this.mob.setAnimationState(3);
		//reset on start;
		this.mob.setOrbXRot(0.0F);
		this.mob.setOrbYRot(0.0F);
		//clone mode;
		if(this.mob.getCloneId() == 0 && this.mob.getPhase() == 2)
		{
			//100 tick (5 sec) + 32 tick (teleport time);
			this.mob.setAnimationTick(132);
		}
	}
	
	@Override
	public boolean canUse()
	{
		//1 = orb;
		//can't use if last summoned clone was orb;
		if(this.mob.getCloneId() == 1 || this.mob.getCloneCount() > 0)
		{
			return false;
		}
		return super.canUse();
	}
	
	@Override
	public void tick() 
	{
		super.tick();
		//make sure teleport is finished;
		if(this.mob.getAnimationTick() <= 100)
		{
			//last one was dash;
			if(this.mob.getCloneId() == 0 && this.mob.getPhase() == 2)
			{
    			if(this.mob.getTarget() != null)
    			{
    				this.mob.lookAtTarget();
    			}
    			
    			if(this.mob.getAnimationTick() % 2 == 0)
    			{
            		Vec3 start = this.mob.getEyePosition().subtract(0.0F, 0.5F, 0.0F);
            		Vec3 end = UnleashedUtil.getViewVector(start, this.mob.getXRot(), this.mob.getYHeadRot(), 0.0F, 0.0F, 3.0F);
            		
            		CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), this.mob.level);
            		orb.setDamage(this.mob.getOrbDamage());
            		orb.setSize(3.0F);
            		orb.setPos(start);
            		orb.setDeltaMovement(UnleashedUtil.getVectorTowards(start, end, 1.0F));
            		orb.setOwner(this.mob);
            		this.mob.level.addFreshEntity(orb);
    			}
				return;
			}
		}
		
		//make sure teleport is finished;
		if(this.getPassedTick() < this.getDelay() && this.getPassedTick() > 32)
		{
			this.mob.setOrbXRot(this.mob.getOrbXRot() + (5 * this.mob.getScaleDir()));
			this.mob.setOrbYRot(this.mob.getOrbYRot() + 5);
			this.mob.setOrbXRot(Mth.clamp(this.mob.getOrbXRot(), -45.0F, 65.0F));
			if(this.mob.getOrbXRot() >= 65.0F)
			{
				this.mob.setScaleDir(-1);
				this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_DASH.get(), 3.0F, 1.0F);
			}
			if(this.mob.getOrbXRot() <= -45.0F)
			{
				this.mob.setScaleDir(1);
				this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_DASH.get(), 3.0F, 1.0F);
			}
			for(float i = 22.5F; i <= 360; i += 22.5F)
			{
				int dir = 1;
				float index = i / 22.5F;
				if(index % 2 == 0)
				{
					dir = -1;
				}
				Vec3 lookPos = UnleashedUtil.getViewVector(this.mob.getEyePosition().subtract(0.0F, 0.5F, 0.0F), this.mob.getOrbXRot() * dir, i + (this.mob.getOrbYRot() * dir), 0, 0, 1);
				Vec3 motion = UnleashedUtil.getViewVector(this.mob.getEyePosition().subtract(0.0F, 0.5F, 0.0F), this.mob.getOrbXRot() * dir, i + (this.mob.getOrbYRot() * dir), 0, 0, 3);
				CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), this.mob.level);
				orb.setDamage(this.mob.getOrbDamage());
				orb.setSize(3.0F);
				orb.setPos(lookPos);
				orb.setDeltaMovement(UnleashedUtil.getVectorTowards(lookPos, motion, 0.8F));
				orb.setOwner(this.mob);
				this.mob.level.addFreshEntity(orb);
			}
		}
	}

	@Override
	public void run()
	{
		//clone mode;
		if(this.mob.getCloneId() == 0 && this.mob.getPhase() == 2)
		{
			return;
		}
		CameraShakeEntity.cameraShake(this.mob.level, this.mob.position(), 100.0F, 0.1F, 0, 20);
		this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_EXPLOSION.get(), 3.0F, 1.0F);
		this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_REWIND.get(), 3.0F, 1.0F);
		this.mob.setAnimationState(4);
	}
	
	@Override
	public void stop()
	{
		super.stop();
		//close distance due to short deal time;
		this.mob.setTeleportPos(this.mob.findTeleportPos(5, 10));
		this.mob.setDealTime(true);
	}

	@Override
	public int getDuration()
	{
		//delay + 80 tick (4 sec)
		return this.getDelay() + 80;
	}
	
	@Override
	public int getDelay() 
	{
		//150 tick + 32 tick (teleport time);
		return 182;
	}
	
	@Override
	public int getInterval()
	{
		return 400;
	}
}