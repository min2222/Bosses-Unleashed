package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.api.util.CombatUtil;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.projectile.ArcanaFlamePillarEntity;
import com.min01.unleashed.sound.UnleashedSounds;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NoxSmashGoal extends AbstractAnimationGoal<NoxEntity>
{
	public NoxSmashGoal(NoxEntity mob)
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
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
		return super.canUse() && this.mob.getPhase() < 1 && this.mob.distanceTo(this.mob.getTarget()) <= 6.0F && this.mob.distanceTo(this.mob.getTarget()) > 2.5F;
	}
	
	@Override
	public void tick()
	{
		super.tick();
		CommonUtil.syncBodyToHead(this.mob);
		if(this.getPassedTick() < CommonUtil.convertToTick(0.5F))
		{
			if(this.mob.getTarget() != null)
			{
				this.mob.lookAtTarget();
			}
		}
		if(this.getPassedTick() == CommonUtil.convertToTick(0.2F))
		{
			double speed = 0.5F;
			if(this.mob.getTarget() != null)
			{
				speed = CommonUtil.getSpeedToward(this.mob, this.mob.position(), this.mob.getTarget().position());
			}
			CombatUtil.dashToward(this.mob, Math.min(speed, 1.0F), 0.0F);
			this.mob.setEmber(this.mob.getRandom().nextFloat() <= UnleashedConfig.noxEmberChance.get() / 100.0F);
		}
	}

	//required for lookAtTarget ig?
	@Override
	public boolean requiresUpdateEveryTick()
	{
		return true;
	}
	
	@Override
	public void run()
	{
		Vec3 pos = this.mob.getWeaponPos();
		AABB aabb = AABB.ofSize(pos, 4.0F, 2.5F, 4.0F);
		//debug;
		//CommonUtil.spawnDebugParticle(this.mob.level, aabb);
		
		List<LivingEntity> list = this.mob.level.getEntitiesOfClass(LivingEntity.class, aabb, t -> t != this.mob && !t.isAlliedTo(this.mob));
		list.forEach(t -> 
		{
			if(this.mob.doHurtTarget(t))
			{
				t.push(0.0F, 0.2F, 0.0F);
			}
		});
		
		if(this.mob.isEmber())
		{
			ArcanaFlamePillarEntity pillar = new ArcanaFlamePillarEntity(UnleashedEntities.ARCANA_FLAME_PILLAR.get(), this.mob.level);
			pillar.setPos(pos.subtract(0.0F, 0.5F, 0.0F));
			pillar.setDamage(UnleashedConfig.noxPillarDamage.get().floatValue());
			pillar.setMaxLifeTick(UnleashedConfig.noxPillarLifeTime.get());
			pillar.setFireSecond(UnleashedConfig.noxPillarFireDuration.get());
			pillar.setOwner(this.mob);
			this.mob.level.addFreshEntity(pillar);
		}
		
		CameraShakeEntity.cameraShake(this.mob.level, pos, 10.0F, 0.07F, 0, 10);
		this.mob.playSound(UnleashedSounds.NOX_SMASH.get(), 5.0F, 1.0F);
		this.mob.level.broadcastEntityEvent(this.mob, (byte) 98);
	}

	@Override
	public int getDuration()
	{
		return CommonUtil.convertToTick(1.875F);
	}
	
	@Override
	public int getDelay() 
	{
		return CommonUtil.convertToTick(0.7F);
	}

	@Override
	public int getInterval() 
	{
		return 30;
	}
}