package com.min01.unleashed.api.animation;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.joml.Vector3f;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.AnimationState;

//for animate non-entities (block, item etc);
public interface IAnimatableModel<T>
{
	public static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();
	
	ModelPart root();
	
	//ageInTicks in here is partialTick;
	default void setupAnim(T object, float pAgeInTicks)
	{
		this.setupAnim(object, 0, 0, pAgeInTicks, 0, 0);
	}
	
	default void setupAnim(T object, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch)
	{
		
	}
	
	//if advanced one doesn't needed;
	default void animate(AnimationState state, AnimationDefinition definition, float ageInTicks)
	{
		state.updateTime(ageInTicks, 1.0F);
		state.ifStarted(t ->
		{
			this.animate(definition, false, t.getAccumulatedTime(), 1.0F, ANIMATION_VECTOR_CACHE);
		});
	}

    //copied from AdvancedKeyframeAnimations;
	default void animate(AdvancedAnimationState state, AnimationDefinition definition, float ageInTicks) 
	{
		state.updateTime(ageInTicks, 1.0F);
		state.setDefinition(definition);
		
		AnimationStateHolder stateHolder = state.stateHolder();
		AdvancedAnimationState prevState = stateHolder.prevState();

		if(prevState == null)
		{
			//normal animating;
			state.ifStarted(t ->
			{
				this.animate(definition, state.normalizeAngle, t.getAccumulatedTime(), 1.0F, ANIMATION_VECTOR_CACHE);
			});
		}
		else if(state.isStarted())
		{
			AdvancedKeyframeAnimations.animate(null, this.root(), state, prevState, definition, state.getAccumulatedTime(), 1.0F);
		}
	}
	
	//copied from AdvancedKeyframeAnimations
	default void animate(AnimationDefinition pAnimationDefinition, boolean normalizeAngle, long pAccumulatedTime, float pScale, Vector3f pAnimationVecCache)
	{
		float elapsed = AdvancedKeyframeAnimations.getElapsedSeconds(pAnimationDefinition, pAccumulatedTime);
		for(Map.Entry<String, List<AnimationChannel>> entry : pAnimationDefinition.boneAnimations().entrySet())
		{
			Optional<ModelPart> optional = AdvancedKeyframeAnimations.getAnyDescendantWithName(this.root(), entry.getKey());
			List<AnimationChannel> list = entry.getValue();
			optional.ifPresent(part ->
			{
				AdvancedKeyframeAnimations.animate(part, list, normalizeAngle, elapsed, pScale, pAnimationVecCache);
			});
		}
	}
}
