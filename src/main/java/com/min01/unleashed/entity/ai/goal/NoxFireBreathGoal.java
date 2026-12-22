package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.particle.OverrideParticleOption;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.particle.UnleashedParticles;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

public class NoxFireBreathGoal extends AbstractAnimationGoal<NoxEntity>
{
	public NoxFireBreathGoal(NoxEntity mob) 
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(7);
	}
	
	@Override
	public boolean canUse() 
	{
		return super.canUse() && this.mob.distanceTo(this.mob.getTarget()) <= 20.0F && this.mob.distanceTo(this.mob.getTarget()) >= 10.0F;
	}
	
	@Override
	public void tick()
	{
		super.tick();
   		Vec3 pos = this.mob.getModelPartPos().getPos("groin");
   		RandomSource random = this.mob.getRandom();
   		//goal is server side only;
   		ServerLevel serverLevel = (ServerLevel) this.mob.level;
   		
		for(int i = 0; i < 15; i++)
		{
			double offsetX = (random.nextDouble() - random.nextDouble()) * 3.0F;
			double offsetY = (random.nextDouble() - random.nextDouble()) * 3.0F;
			double offsetZ = (random.nextDouble() - random.nextDouble()) * 3.0F;

			Vec3 start = pos.add(offsetX, offsetY, offsetZ);
			Vec3 motion = CommonUtil.getVectorToward(start, pos, 0.35F);
			
			serverLevel.sendParticles(new OverrideParticleOption(UnleashedParticles.ARCANA_FLAME.get(), start.x, start.y, start.z, motion.x, motion.y, motion.z, 4), this.mob.getX(), this.mob.getY(), this.mob.getZ(), 1, 0.1F, 0.1F, 0.1F, 0.1F);
		}
	}

	@Override
	public int getDuration() 
	{
		return CommonUtil.convertToTick(1.5F);
	}
	
	@Override
	public int getInterval()
	{
		return 400;
	}
}
