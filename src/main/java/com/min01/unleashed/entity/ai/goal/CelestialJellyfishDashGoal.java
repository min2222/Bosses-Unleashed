package com.min01.unleashed.entity.ai.goal;

import java.util.List;

import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class CelestialJellyfishDashGoal extends AbstractCelestialJellyfishGoal
{
	public CelestialJellyfishDashGoal(CelestialJellyfishEntity mob)
	{
		super(mob);
	}
	
	@Override
	public void start() 
	{
		super.start();
	}
	
	@Override
	public boolean canUse() 
	{
		return super.canUse() && this.mob.getSkillType() == 1;
	}
	
	@Override
	public void tick()
	{
		super.tick();
		if(this.mob.getAnimationTick() <= this.getDuration() - this.getDelay())
		{
			this.mob.lookAt(Anchor.EYES, this.mob.position().add(this.mob.getDeltaMovement().scale(100)));
			List<LivingEntity> list = this.mob.level.getEntitiesOfClass(LivingEntity.class, this.mob.getBoundingBox().inflate(1.85F), t -> !(t instanceof CelestialJellyfishEntity) && !t.isAlliedTo(this.mob));
			list.forEach(t -> 
			{
				this.mob.doHurtTarget(t);
			});
			if(this.mob.getAnimationTick() % 2 == 0)
			{
				Vec3 lookPos = UnleashedUtil.getViewVector(this.mob.position(), 0.0F, this.mob.getYHeadRot(), 0, 0, -15);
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
		super.stop();
		this.mob.setTeleportPos(this.mob.findTeleportPos());
	}

	@Override
	public int getDuration()
	{
		return 20;
	}
	
	@Override
	public int getDelay() 
	{
		return 10;
	}

	@Override
	public int getInterval() 
	{
		return 20;
	}
}