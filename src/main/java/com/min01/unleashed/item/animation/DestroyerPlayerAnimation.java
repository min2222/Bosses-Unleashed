package com.min01.unleashed.item.animation;

import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.IAnimatableModel;
import com.min01.unleashed.api.animation.player.Animation;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.item.UnleashedItems;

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
	
	public DestroyerPlayerAnimation()
	{
		super(UnleashedItems.DESTROYER.get());
	}
	
	@Override
	protected void tick(LivingEntity entity, ItemStack stack)
	{
		
	}

	@Override
	protected void animate(LivingEntity entity, ItemStack stack)
	{
		this.animateWhen(this.idleAnimationState, !this.isAnimationPlaying(), entity, entity.tickCount);
		this.animateWhen(this.swingAnimationState, this.isAnimationPlaying(1), entity, entity.tickCount);
		this.animateWhen(this.smashAnimationState, this.isAnimationPlaying(2), entity, entity.tickCount);
		this.animateWhen(this.comboAnimationState, this.isAnimationPlaying(3), entity, entity.tickCount);
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public void animate(IAnimatableModel<ItemStack> model, float partialTicks)
	{
		model.animate(this.idleAnimationState, DestroyerAnimation.IDLE, partialTicks);
		model.animate(this.swingAnimationState, DestroyerAnimation.SWING, partialTicks);
		model.animate(this.smashAnimationState, DestroyerAnimation.SMASH, partialTicks);
		model.animate(this.comboAnimationState, DestroyerAnimation.COMBO, partialTicks);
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
		return true;
	}
}