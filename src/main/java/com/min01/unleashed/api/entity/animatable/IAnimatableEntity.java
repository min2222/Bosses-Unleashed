package com.min01.unleashed.api.entity.animatable;

import com.min01.unleashed.api.animation.IAnimatable;

import net.minecraft.world.entity.Mob;

public interface IAnimatableEntity extends IAnimatable
{
	default Mob mob()
	{
		return (Mob) this;
	}
	
	default boolean canUse()
	{
		return true;
	}
	
	default boolean canMoveToTarget()
	{
		return true;
	}
	
	default boolean canLookAtTarget()
	{
		return true;
	}
	
	default void moveToTarget()
	{
		this.mob().getNavigation().moveTo(this.mob().getTarget(), 1.0F);
	}

	default void lookAtTarget()
	{
		this.mob().lookAt(this.mob().getTarget(), 30.0F, 30.0F);
		this.mob().getLookControl().setLookAt(this.mob().getTarget(), 30.0F, 30.0F);
	}
}
