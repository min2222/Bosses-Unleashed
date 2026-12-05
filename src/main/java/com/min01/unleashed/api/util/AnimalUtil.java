package com.min01.unleashed.api.util;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class AnimalUtil
{
	//basic traveling for swimming & flying mobs;
    public static void travel(Mob mob, Vec3 pTravelVector, float speedModifier)
    {
    	if(mob.isEffectiveAi())
    	{
    		mob.moveRelative(speedModifier, pTravelVector);
    		mob.move(MoverType.SELF, mob.getDeltaMovement());
    		mob.setDeltaMovement(mob.getDeltaMovement().scale(0.9F));
    	}
    	//includeHeight is true;
    	mob.calculateEntityAnimation(true);
    }
    
	//copied from WaterAnimal;
	public static void handleAirSupply(Mob mob, int airSupply) 
	{
		if(mob.isAlive() && !mob.isInWaterOrBubble())
		{
			mob.setAirSupply(airSupply - 1);
			if(mob.getAirSupply() == -20)
			{
				mob.setAirSupply(0);
				mob.hurt(mob.damageSources().drown(), 2.0F);
			}
		} 
		else 
		{
			mob.setAirSupply(mob.getMaxAirSupply());
		}
	}
	
	public static void flop(LivingEntity entity)
	{
		flop(entity, SoundEvents.COD_FLOP, 1.0F, entity.getVoicePitch(), 0.5F);
	}
	
	//copied from AbstractFish
	public static void flop(LivingEntity entity, SoundEvent sound, float volume, float pitch, float yMotion)
	{
        if(!entity.isInWater() && entity.onGround() && entity.verticalCollision) 
        {
        	RandomSource random = entity.getRandom();
        	Vec3 motion = new Vec3((random.nextFloat() * 2.0F - 1.0F) * 0.05F, yMotion, (random.nextFloat() * 2.0F - 1.0F) * 0.05F);
        	entity.addDeltaMovement(motion);
        	entity.setOnGround(false);
        	entity.hasImpulse = true;
        	entity.playSound(sound, volume, pitch);
        }
	}
	
    public static void runAway(PathfinderMob mob, Vec3 pos)
    {
    	runAway(mob, pos, DefaultRandomPos.getPosAway(mob, 16, 7, pos), 2.0F, mob instanceof TamableAnimal animal ? !animal.isInSittingPose() : true);
    }
	
    //alex's caves method;
    public static void runAway(PathfinderMob mob, Vec3 pos, Vec3 awayPos, float speed, boolean canRun)
    {
    	if(canRun)
    	{
            mob.setTarget(null);
            mob.setLastHurtByMob(null);
            if(awayPos != null)
            {
                mob.getNavigation().moveTo(awayPos.x, awayPos.y, awayPos.z, speed);
            }
    	}
    }
    
	//copied from WaterAnimal;
	public static boolean checkWaterSpawnRules(EntityType<?> pType, ServerLevelAccessor pServerLevel, MobSpawnType pSpawnType, BlockPos pPos, RandomSource pRandom) 
    {
		return pServerLevel.getBlockState(pPos.below()).is(Blocks.WATER) && pServerLevel.getBlockState(pPos.above()).is(Blocks.WATER);
    }
}
