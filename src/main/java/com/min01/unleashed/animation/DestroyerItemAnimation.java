package com.min01.unleashed.animation;

import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.Animation;
import com.min01.unleashed.item.UnleashedItems;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class DestroyerItemAnimation extends Animation
{
	public final AdvancedAnimationState idleAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState swingAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState smashAnimationState = new AdvancedAnimationState(this);
	
	@Override
	protected void animate(LivingEntity entity, ItemStack stack)
	{
		this.animateWhen(this.idleAnimationState, !this.isAnimationPlaying(), UnleashedItems.DESTROYER.get(), stack, entity.tickCount);
		this.animateWhen(this.swingAnimationState, this.isAnimationPlaying(1), UnleashedItems.DESTROYER.get(), stack, entity.tickCount);
		this.animateWhen(this.smashAnimationState, this.isAnimationPlaying(2), UnleashedItems.DESTROYER.get(), stack, entity.tickCount);
	}
}
