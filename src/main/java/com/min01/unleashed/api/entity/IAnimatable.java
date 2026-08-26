package com.min01.unleashed.api.entity;

import com.min01.unleashed.api.client.ModelPartPos;
import com.min01.unleashed.api.entity.MoveProperty.MoveState;

import net.minecraft.world.entity.Mob;

public interface IAnimatable
{
	default Mob mob()
	{
		return (Mob) this;
	}
	
	default boolean resetXRotOnTick()
	{
		return this.getMoveState() == MoveState.WALK;
	}
	
	default boolean onAnimationEnd(int animationState)
    {
    	return true;
    }
	
	default boolean isAnimationPlaying()
	{
		return this.getAnimationTick() > 0;
	}
	
	default boolean canMove()
	{
		return !this.isAnimationPlaying();
	}
	
	default boolean canMoveAround()
	{
		return this.canMove() && !this.isAnimationPlaying() && (this.mob().getTarget() == null || !this.mob().getTarget().isAlive());
	}
	
	default boolean canLook()
	{
		return true;
	}
	
	default boolean canLookAround()
	{
		if(this.getMobClass() == MobClass.WATER || this.mob().getNavigation().isInProgress())
		{
			return false;
		}
		return this.canLook() && !this.isAnimationPlaying() && (this.mob().getTarget() == null || !this.mob().getTarget().isAlive());
	}

	void setAnimationTick(int tick);

	void setMoveState(MoveState state);
	
	int getAnimationTick();
	
	MoveState getMoveState();
	
	MoveProperty getMoveProperty();
	
	ModelPartPos getModelPartPos();
	
	default void moveToTarget()
	{
		this.mob().getNavigation().moveTo(this.mob().getTarget(), 1.0F);
	}

	default void lookAtTarget()
	{
		this.mob().getLookControl().setLookAt(this.mob().getTarget(), 30.0F, 30.0F);
	}
	
	default MoveProperty createMoveProperty()
	{
		return new MoveProperty.Builder().build();
	}
	
	default MobClass getMobClass()
	{
		return MobClass.LAND;
	}
}
