package com.min01.unleashed.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;

import com.min01.unleashed.api.ai.goal.AbstractAnimationGoal;
import com.min01.unleashed.api.util.CombatUtil;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.sound.UnleashedSounds;

import net.minecraft.util.RandomSource;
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

    public static enum SwingType
    {
    	SINGLE(30, 15, 30, 1, new int[][] {{14, 2}}),
    	COMBO2(80, 15, 30, 2, new int[][] {{16, 2}, {60, 2}}),
    	COMBO3(80, 15, 20, 3, new int[][] {{14, 2}, {30, 2}, {52, 2}}),
    	COMBO4(100, 15, 20, 4, new int[][] {{14, 2}, {30, 2}, {52, 2}, {80, 2}});
    	
    	private final int duration;
    	private final int interval;
    	private final int weight;
    	private final int animationState;
    	private final int[][] tick;
    	
    	private SwingType(int duration, int interval, int weight, int animationState, int[][] tick)
    	{
    		this.duration = duration;
    		this.interval = interval;
    		this.weight = weight;
    		this.animationState = animationState;
    		this.tick = tick;
		}
    	
    	public int getDuration() 
    	{
			return this.duration;
		}
    	
    	public int getInterval()
    	{
    		return this.interval;
    	}
    	
    	public int getAnimationState()
    	{
    		return this.animationState;
    	}
    	
    	public int[][] getTick()
    	{
    		return this.tick;
    	}
    	
    	//https://stackoverflow.com/questions/11250154/choosing-an-element-from-at-random-from-an-array-with-specific-probabilities-per
    	public static SwingType getRandom(NoxEntity nox)
    	{
    		RandomSource random = nox.getRandom();
    	    int totalWeight = 0;
    	    for(SwingType type : SwingType.values())
    	    {
    	    	totalWeight += type.weight;
    	    }
    	    int index = random.nextInt(totalWeight);
    	    for(SwingType type : SwingType.values())
    	    {
    	    	if(type == COMBO4 && nox.getPhase() < 1)
    	    	{
    	    		continue;
    	    	}
    	    	if(index < type.weight)
    	    	{
    	    		return type;
    	    	}
    	    	index -= type.weight;
    	    }
    		return SINGLE;
    	}
    }
}