package com.min01.unleashed.item.animator;

import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.item.animation.HarvesterAnimation;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;

public class HarvesterAnimator extends PlayerAnimator
{
	private final AdvancedAnimationState idleAnimationState;
	private final AdvancedAnimationState comboAnimationState;
	private final AdvancedAnimationState tornadoAnimationState;
	
	public HarvesterAnimator(AnimationStateHolder stateHolder, LivingEntity entity)
	{
		super(stateHolder, entity);
		this.idleAnimationState = new AdvancedAnimationState(stateHolder);
		this.comboAnimationState = new AdvancedAnimationState(stateHolder);
		this.tornadoAnimationState = new AdvancedAnimationState(stateHolder);
	}

	@Override
	public void onAnimationTick()
	{
		this.idleAnimationState.animateWhen(!this.isAnimationPlaying(), this.entity.tickCount);
		this.comboAnimationState.animateWhen(this.isAnimationPlaying(1), this.entity.tickCount);
		this.tornadoAnimationState.animateWhen(this.isAnimationPlaying(2), this.entity.tickCount);
	}
	
	@Override
	public void animate(PlayerModel<?> model, float ageInTicks)
	{
		PlayerAnimation.animate(model, this.idleAnimationState, HarvesterAnimation.IDLE, ageInTicks);
		PlayerAnimation.animate(model, this.comboAnimationState, HarvesterAnimation.COMBO, ageInTicks);
		PlayerAnimation.animate(model, this.tornadoAnimationState, HarvesterAnimation.TORNADO, ageInTicks);
	}
	
	@Override
	public boolean preventSwing()
	{
		return true;
	}
}
