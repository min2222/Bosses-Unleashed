package com.min01.unleashed.entity.ai.goal;

import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class CelestialJellyfishShootOrbGoal extends AbstractCelestialJellyfishGoal
{
	public float xRot;
	public float yRot;
	public int dir = 1;
	
	public CelestialJellyfishShootOrbGoal(CelestialJellyfishEntity mob) 
	{
		super(mob);
	}
	
	@Override
	public void start()
	{
		super.start();
		this.mob.setTeleportPos(this.mob.findTeleportPos());
		this.mob.setAnimationState(3);
	}
	
	@Override
	public void tick() 
	{
		super.tick();
		//TODO direct shoot
		/*Vec3 lookPos = UnleashedUtil.getViewVector(this.mob.getEyePosition().subtract(0.0F, 0.5F, 0.0F), this.mob.getXRot(), this.mob.getYHeadRot(), 0, 0, 1);
		Vec3 motion = UnleashedUtil.getViewVector(this.mob.getEyePosition().subtract(0.0F, 0.5F, 0.0F), this.mob.getXRot(), this.mob.getYHeadRot(), 0, 0, 3);
		CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), this.mob.level);
		orb.setDamage(35.0F);
		orb.setSize(3.0F);
		orb.setPos(lookPos);
		orb.setDeltaMovement(UnleashedUtil.getVectorTowards(lookPos, motion, 1.0F));
		orb.setOwner(this.mob);
		this.mob.level.addFreshEntity(orb);*/
		//make sure teleport is finished;
		//TODO remove manual variables;
		if(this.getPassedTick() < this.getDelay() && this.getPassedTick() > 32)
		{
			this.xRot += 5 * this.dir;
			this.yRot += 5;
			this.xRot = Mth.clamp(this.xRot, -45.0F, 65.0F);
			if(this.xRot >= 65.0F)
			{
				this.dir = -1;
				this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_DASH.get(), 1.5F, 1.0F);
			}
			if(this.xRot <= -45.0F)
			{
				this.dir = 1;
				this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_DASH.get(), 1.5F, 1.0F);
			}
			for(float i = 22.5F; i <= 360; i += 22.5F)
			{
				int dir = 1;
				float index = i / 22.5F;
				if(index % 2 == 0)
				{
					dir = -1;
				}
				Vec3 lookPos = UnleashedUtil.getViewVector(this.mob.getEyePosition().subtract(0.0F, 0.5F, 0.0F), this.xRot * dir, i + (this.yRot * dir), 0, 0, 1);
				Vec3 motion = UnleashedUtil.getViewVector(this.mob.getEyePosition().subtract(0.0F, 0.5F, 0.0F), this.xRot * dir, i + (this.yRot * dir), 0, 0, 3);
				CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), this.mob.level);
				orb.setDamage(35.0F);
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
		CameraShakeEntity.cameraShake(this.mob.level, this.mob.position(), 100.0F, 0.1F, 0, 20);
		this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_EXPLOSION.get(), 2.0F, 1.0F);
		this.mob.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_REWIND.get(), 2.0F, 1.0F);
		this.mob.setAnimationState(4);
	}
	
	@Override
	public void stop()
	{
		super.stop();
		this.xRot = 0.0F;
		this.yRot = 0.0F;
		this.dir = 1;
		//close distance due to short deal time;
		this.mob.setTeleportPos(this.mob.findTeleportPos(5, 10));
		this.mob.setDealTime(true);
	}

	@Override
	public int getDuration()
	{
		//182 tick + 80 tick (4 sec)
		return 262;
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
		return 20;
	}
}