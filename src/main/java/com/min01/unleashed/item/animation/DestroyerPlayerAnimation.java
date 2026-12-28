package com.min01.unleashed.item.animation;

import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.IAnimatableModel;
import com.min01.unleashed.api.animation.player.Animation;
import com.min01.unleashed.api.animation.player.PlayerAnimation;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class DestroyerPlayerAnimation extends Animation
{
	public final AdvancedAnimationState idleAnimationState = new AdvancedAnimationState(this).idle();
	public final AdvancedAnimationState swingAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState smashAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState comboAnimationState = new AdvancedAnimationState(this);
	
	public DestroyerPlayerAnimation(ItemStack stack, LivingEntity entity)
	{
		super(stack, entity);
	}
	
	@Override
	public void tick()
	{
		super.tick();
		
		if(this.isAnimationPlaying(1))
		{
			
		}
	}

	@Override
	public void onAnimationTick()
	{
		this.animateWhen(this.idleAnimationState, !this.isAnimationPlaying(), this.entity.tickCount);
		this.animateWhen(this.swingAnimationState, this.isAnimationPlaying(1), this.entity.tickCount);
		this.animateWhen(this.smashAnimationState, this.isAnimationPlaying(2), this.entity.tickCount);
		this.animateWhen(this.comboAnimationState, this.isAnimationPlaying(3), this.entity.tickCount);
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public void animate(IAnimatableModel<ItemStack> model, float ageInTicks)
	{
		model.animate(this.idleAnimationState, DestroyerAnimation.IDLE, ageInTicks);
		model.animate(this.swingAnimationState, DestroyerAnimation.SWING, ageInTicks);
		model.animate(this.smashAnimationState, DestroyerAnimation.SMASH, ageInTicks);
		model.animate(this.comboAnimationState, DestroyerAnimation.COMBO, ageInTicks);
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public void animate(PlayerModel<?> model, float ageInTicks)
	{
		//prevent swing anim;
		for(ModelPart part : PlayerAnimation.getPlayerModelPart(model, "RightArm", "LeftArm"))
		{
			part.xRot = 0.0F;
			part.yRot = 0.0F;
			part.zRot = 0.0F;
		}
    	
    	PlayerAnimation.animate(model, this.idleAnimationState, DestroyerAnimation.IDLE, ageInTicks);
    	PlayerAnimation.animate(model, this.swingAnimationState, DestroyerAnimation.SWING, ageInTicks);
    	PlayerAnimation.animate(model, this.smashAnimationState, DestroyerAnimation.SMASH, ageInTicks);
    	PlayerAnimation.animate(model, this.comboAnimationState, DestroyerAnimation.COMBO, ageInTicks);
	}
	
	@Override
	public boolean preventSwing()
	{
		return this.isHolding();
	}
}