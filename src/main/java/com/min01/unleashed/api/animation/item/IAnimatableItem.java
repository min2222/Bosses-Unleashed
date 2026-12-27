package com.min01.unleashed.api.animation.item;

import com.min01.unleashed.api.animation.player.Animation;
import com.min01.unleashed.api.animation.player.PlayerAnimation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public interface IAnimatableItem 
{
	default boolean isFirstPersonAnim(ItemStack stack, Entity entity)
	{
		return false;
	}
	
	default Vec3 getFirstPersonOffset()
	{
		return Vec3.ZERO;
	}
	
	default boolean isTwoHanded()
	{
		return false;
	}

	//used in Item#inventoryTick;
    default void tick(Entity entity, ItemStack stack, int slot)
    {
		ItemAnimation.tick(entity, stack, slot);
		ItemAnimation.setAnimation(entity, stack, slot);
		PlayerAnimation.setAnimation(entity, stack);
    }
    
    default boolean isAnimationPlaying(Entity entity)
    {
    	return PlayerAnimation.isAnimationPlaying(entity);
    }
    
    default void play(Entity entity, ItemStack stack, int state, int tick)
    {
    	ItemAnimation.play(stack, state, tick);
        PlayerAnimation.play(entity, state, tick);
    }
	
	Animation getAnimation(ItemStack stack, LivingEntity entity);
}
