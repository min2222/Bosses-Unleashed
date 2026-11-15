package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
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
		return super.canUse() && this.mob.getPhase() < 1 && this.mob.distanceTo(this.mob.getTarget()) <= 5.0F && this.mob.distanceTo(this.mob.getTarget()) > 2.5F;
	}
	
	@Override
	public void tick()
	{
		super.tick();
		if(this.getPassedTick() < 8)
		{
			if(this.mob.getTarget() != null)
			{
				this.mob.lookAt(Anchor.EYES, this.mob.getTarget().getEyePosition());
			}
		}
	}
	
	@Override
	public boolean requiresUpdateEveryTick()
	{
		return true;
	}
	
	@Override
	public void run()
	{
		UnleashedUtil.dashToward(this.mob, 0.5F, 0.0F);
		this.mob.playSound(UnleashedSounds.NOX_SMASH.get(), 5.0F, 1.0F);

		Vec3 pos = this.mob.modelPartPos.getPos("weapon");
		AABB aabb = new AABB(-2.0F, 0, -2.0F, 2.0F, 0.5F, 2.0F).move(pos);
		
		List<LivingEntity> list = this.mob.level.getEntitiesOfClass(LivingEntity.class, aabb, t -> t != this.mob && !t.isAlliedTo(this.mob));
		list.forEach(t -> 
		{
			if(this.mob.doHurtTarget(t))
			{
				t.push(0, 0.2F, 0);
			}
		});

		//TODO particle effect;
		/*if(this.mob.level instanceof ServerLevel serverLevel)
		{
			serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, serverLevel.getBlockState(this.mob.blockPosition().below())), pos.x, this.mob.getY() - 0.5F, pos.z, 150, 0.2, 0.5, 0.2, 5.0);
			serverLevel.sendParticles(UnleashedParticles.ARCANA_FLAME.get(), pos.x, this.mob.getY() - 0.5F, pos.z, 120, 0.5, 0.6, 0.5, 0.0);
		}*/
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