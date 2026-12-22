package com.min01.unleashed.animation;

import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.Animation;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.api.event.PlayerAnimationEvent;
import com.min01.unleashed.item.UnleashedItems;
import com.min01.unleashed.item.animation.DestroyerAnimation;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class DestroyerPlayerAnimation extends Animation
{
	public final AdvancedAnimationState idleAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState swingAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState smashAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState comboAnimationState = new AdvancedAnimationState(this);

	@Override
	protected void animate(LivingEntity entity, ItemStack stack)
	{
		this.animateWhen(this.idleAnimationState, !this.isAnimationPlaying(), UnleashedItems.DESTROYER.get(), entity, entity.tickCount);
		this.animateWhen(this.swingAnimationState, this.isAnimationPlaying(1), UnleashedItems.DESTROYER.get(), entity, entity.tickCount);
		this.animateWhen(this.smashAnimationState, this.isAnimationPlaying(2), UnleashedItems.DESTROYER.get(), entity, entity.tickCount);
		this.animateWhen(this.comboAnimationState, this.isAnimationPlaying(3), UnleashedItems.DESTROYER.get(), entity, entity.tickCount);
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public void animate(PlayerAnimationEvent event)
	{
		PlayerModel<?> model = event.getModel();
		
		//prevent limbSwing anim;
    	if(this.isAnimationPlaying() || this.idleAnimationState.isStarted())
    	{
    		for(ModelPart part : PlayerAnimator.getPlayerModelPart(model, "RightArm", "LeftArm", "Body"))
    		{
    			part.resetPose();
    		}
    	}
    	
    	event.animate(this.idleAnimationState, DestroyerAnimation.IDLE);
    	event.animate(this.swingAnimationState, DestroyerAnimation.SWING);
    	event.animate(this.smashAnimationState, DestroyerAnimation.SMASH);
    	event.animate(this.comboAnimationState, DestroyerAnimation.COMBO);
	}
}