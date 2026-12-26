package com.min01.unleashed.api.animation.item;

import com.min01.unleashed.api.animation.player.PlayerAnimation;

import net.minecraft.world.entity.Entity;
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
	
	PlayerAnimation getAnimation();
}
