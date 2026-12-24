package com.min01.unleashed.item.animation;

import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.Animation;
import com.min01.unleashed.api.animation.IAnimatableModel;
import com.min01.unleashed.api.animation.item.ItemAnimator;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.item.UnleashedItems;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class HarvesterPlayerAnimation extends Animation
{
	public final AdvancedAnimationState idleAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState comboAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState tornadoAnimationState = new AdvancedAnimationState(this);
	
	public HarvesterPlayerAnimation()
	{
		super(UnleashedItems.HARVESTER.get());
	}
	
	@Override
	protected void tick(LivingEntity entity, ItemStack stack)
	{
		
	}

	@Override
	protected void animate(LivingEntity entity, ItemStack stack)
	{
		this.animateWhen(this.idleAnimationState, !this.isAnimationPlaying(), entity, entity.tickCount);
		this.animateWhen(this.comboAnimationState, this.isAnimationPlaying(1), entity, entity.tickCount);
		this.animateWhen(this.tornadoAnimationState, this.isAnimationPlaying(2), entity, entity.tickCount);
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public void animate(IAnimatableModel<ItemStack> model, float partialTicks)
	{
		ItemAnimator.animate(model, this.idleAnimationState, HarvesterAnimation.IDLE, partialTicks);
		ItemAnimator.animate(model, this.comboAnimationState, HarvesterAnimation.COMBO, partialTicks);
		ItemAnimator.animate(model, this.tornadoAnimationState, HarvesterAnimation.TORNADO, partialTicks);
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public void animate(PlayerModel<?> model, float ageInTicks)
	{
		//prevent swing anim;
    	if(this.preventSwing())
    	{
    		for(ModelPart part : PlayerAnimator.getPlayerModelPart(model, "RightArm", "LeftArm"))
    		{
    			part.xRot = 0.0F;
    			part.yRot = 0.0F;
    			part.zRot = 0.0F;
    		}
    	}
    	
    	PlayerAnimator.animate(model, this.idleAnimationState, HarvesterAnimation.IDLE, ageInTicks);
    	PlayerAnimator.animate(model, this.comboAnimationState, HarvesterAnimation.COMBO, ageInTicks);
    	PlayerAnimator.animate(model, this.tornadoAnimationState, HarvesterAnimation.TORNADO, ageInTicks);
	}
	
	@Override
	public boolean preventSwing()
	{
		return this.isAnimationPlaying() || this.idleAnimationState.isStarted();
	}
}