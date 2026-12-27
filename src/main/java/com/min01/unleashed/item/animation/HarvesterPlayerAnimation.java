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

public class HarvesterPlayerAnimation extends Animation
{
	public final AdvancedAnimationState idleAnimationState = new AdvancedAnimationState(this).idle();
	public final AdvancedAnimationState comboAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState tornadoAnimationState = new AdvancedAnimationState(this);
	
	public HarvesterPlayerAnimation(ItemStack stack, LivingEntity entity)
	{
		super(stack, entity);
	}
	
	@Override
	public void onAnimationTick()
	{
		this.animateWhen(this.idleAnimationState, !this.isAnimationPlaying(), this.entity.tickCount);
		this.animateWhen(this.comboAnimationState, this.isAnimationPlaying(1), this.entity.tickCount);
		this.animateWhen(this.tornadoAnimationState, this.isAnimationPlaying(2), this.entity.tickCount);
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public void animate(IAnimatableModel<ItemStack> model, float ageInTicks)
	{
		model.animate(this.idleAnimationState, HarvesterAnimation.IDLE, ageInTicks);
		model.animate(this.comboAnimationState, HarvesterAnimation.COMBO, ageInTicks);
		model.animate(this.tornadoAnimationState, HarvesterAnimation.TORNADO, ageInTicks);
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
    	
    	PlayerAnimation.animate(model, this.idleAnimationState, HarvesterAnimation.IDLE, ageInTicks);
    	PlayerAnimation.animate(model, this.comboAnimationState, HarvesterAnimation.COMBO, ageInTicks);
    	PlayerAnimation.animate(model, this.tornadoAnimationState, HarvesterAnimation.TORNADO, ageInTicks);
	}
	
	@Override
	public boolean preventSwing()
	{
		return this.isHolding();
	}
}