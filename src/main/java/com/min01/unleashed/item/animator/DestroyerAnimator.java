package com.min01.unleashed.item.animator;

import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.item.animation.DestroyerAnimation;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;

public class DestroyerAnimator extends PlayerAnimator
{
	private final AdvancedAnimationState idleAnimationState;
	private final AdvancedAnimationState swingAnimationState;
	private final AdvancedAnimationState smashAnimationState;
	private final AdvancedAnimationState comboAnimationState;
	
	public DestroyerAnimator(AnimationStateHolder stateHolder, LivingEntity entity)
	{
		super(stateHolder, entity);
		this.idleAnimationState = new AdvancedAnimationState(stateHolder);
		this.swingAnimationState = new AdvancedAnimationState(stateHolder);
		this.smashAnimationState = new AdvancedAnimationState(stateHolder);
		this.comboAnimationState = new AdvancedAnimationState(stateHolder);
	}
	
	@Override
	public void tick()
	{
		super.tick();
	}

	@Override
	public void onAnimationTick()
	{
		this.idleAnimationState.animateWhen(!this.isAnimationPlaying(), this.entity.tickCount);
		this.swingAnimationState.animateWhen(this.isAnimationPlaying(1), this.entity.tickCount);
		this.smashAnimationState.animateWhen(this.isAnimationPlaying(2), this.entity.tickCount);
		this.comboAnimationState.animateWhen(this.isAnimationPlaying(3), this.entity.tickCount);
	}
	
	@Override
	public void animate(PlayerModel<?> model, float ageInTicks)
	{
		PlayerAnimation.animate(model, this.idleAnimationState, DestroyerAnimation.IDLE, ageInTicks);
		PlayerAnimation.animate(model, this.swingAnimationState, DestroyerAnimation.SWING, ageInTicks);
		PlayerAnimation.animate(model, this.smashAnimationState, DestroyerAnimation.SMASH, ageInTicks);
		PlayerAnimation.animate(model, this.comboAnimationState, DestroyerAnimation.COMBO, ageInTicks);
	}
	
	@Override
	public boolean preventSwing()
	{
		return true;
	}
}
