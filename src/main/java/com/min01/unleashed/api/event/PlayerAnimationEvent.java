package com.min01.unleashed.api.event;

import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.Animation;
import com.min01.unleashed.api.animation.player.PlayerAnimator;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;

//use with ClientEventHandlerForge;
public class PlayerAnimationEvent extends PlayerEvent
{
	protected final boolean isFirstPerson;
	protected final PlayerModel<?> model;
	protected final float ageInTicks;
	
	public PlayerAnimationEvent(boolean isFirstPerson, PlayerModel<?> model, float ageInTicks, Player player)
	{
		super(player);
		this.isFirstPerson = isFirstPerson;
		this.model = model;
		this.ageInTicks = ageInTicks;
	}
	
	public boolean isFirstPerson()
	{
		return this.isFirstPerson;
	}
	
	public PlayerModel<?> getModel()
	{
		return this.model;
	}
	
	public float getAgeInTicks()
	{
		return this.ageInTicks;
	}
	
	public Animation getAnimation()
	{
		return PlayerAnimator.getAnimation(this.getEntity());
	}
	
	public void animate(AdvancedAnimationState state, AnimationDefinition definition)
	{
		PlayerAnimator.animate(this.model, state, definition, this.ageInTicks);
	}
}
