package com.min01.unleashed.api.animation;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

//modified version of KeyframeAnimations;
//same logic with HierarchicalModel#animateWalk and WalkAnimationState;
public class AdvancedKeyframeAnimations
{
	public static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();
	
	//modified version of AnimationChannel.Interpolation LINEAR;
	//fix 360 degrees rotation issue;
	//use on only 1 keyframe at end of animation;
	public static final AnimationChannel.Interpolation NLERP = (dest, delta, keyframes, startIdx, endIdx, scale) -> 
	{
	    Vector3f start = keyframes[startIdx].target();
	    Vector3f end = keyframes[endIdx].target();

	    Quaternionf qStart = new Quaternionf().rotationZYX(start.z, start.y, start.x);
	    Quaternionf qEnd = new Quaternionf().rotationZYX(end.z, end.y, end.x);

	    qStart.nlerp(qEnd, delta).getEulerAnglesZYX(dest);

	    return dest.mul(scale);
	};

	//same logic with HierarchicalModel#animateWalk
	public static void animate(HierarchicalModel<?> model, AdvancedAnimationState animationState, AnimationDefinition definition, float ageInTicks) 
	{
		float speed = animationState.speed(getPartialTick());
		float position = animationState.position(getPartialTick());
		float scaleFactor = animationState.getScaleFactor();
		float maxSpeed = animationState.getMaxSpeed();
		
		long time = definition.looping() ? getPosition(position, maxSpeed) : animationState.getAccumulatedTime();
		
		float elapsed = getElapsedSeconds(definition, animationState.getAccumulatedTime());
		animationState.updateTime(ageInTicks, 1.0F);
		
		if(isPlaying(elapsed, definition.lengthInSeconds()))
		{
			KeyframeAnimations.animate(model, definition, time, getScale(speed, scaleFactor), ANIMATION_VECTOR_CACHE);
		}
	}
	
	//for idle;
	public static void animateIdle(HierarchicalModel<?> model, AdvancedAnimationState animationState, AnimationDefinition definition, float ageInTicks, float limbSwingAmount, CurrentAnimationState currentState) 
	{
		float speed = animationState.speed(getPartialTick());
		float position = animationState.position(getPartialTick());
		float scaleFactor = animationState.getScaleFactor();
		float maxSpeed = animationState.getMaxSpeed();
		float scale = getScale(speed, scaleFactor);
		
		AdvancedAnimationState current = currentState.getCurrentState();
		AdvancedAnimationState walk = currentState.getWalkState();

		float currentScale = getScale(current.speed(getPartialTick()), current.getScaleFactor());
		float limbScale = getScale(limbSwingAmount, walk.getScaleFactor());
		
		float currentElapsed = current.getAccumulatedTime() / 1000.0F;
		float elapsed = getElapsedSeconds(definition, animationState.getAccumulatedTime());
		animationState.updateTime(ageInTicks, 1.0F);
		
		if(current.hold && isPlaying(currentElapsed, current.getAnimationLength() / 20.0F))
		{
			return;
		}
		if(isPlaying(elapsed, definition.lengthInSeconds()))
		{
			KeyframeAnimations.animate(model, definition, getPosition(position, maxSpeed), getWeight(scale, Math.max(limbScale, currentScale)), ANIMATION_VECTOR_CACHE);
		}
	}
	
	//for walk;
	public static void animateWalk(HierarchicalModel<?> model, AdvancedAnimationState animationState, AnimationDefinition definition, float limbSwing, float limbSwingAmount, CurrentAnimationState currentState)
	{
		float scaleFactor = animationState.getScaleFactor();
		float maxSpeed = animationState.getMaxSpeed();
		float scale = getScale(limbSwingAmount, scaleFactor);
		
		AdvancedAnimationState current = currentState.getCurrentState();
		
		float currentScale = getScale(current.speed(getPartialTick()), current.getScaleFactor());
		float currentElapsed = current.getAccumulatedTime() / 1000.0F;
		
		if(current.hold && isPlaying(currentElapsed, current.getAnimationLength() / 20.0F))
		{
			return;
		}
		KeyframeAnimations.animate(model, definition, getPosition(limbSwing, maxSpeed), getWeight(scale, currentScale), ANIMATION_VECTOR_CACHE);
	}

	//same logic with HierarchicalModel#animateWalk
	public static float getScale(float speed, float scaleFactor)
	{
		return Math.min(speed * scaleFactor, 1.0F);
	}
	
	//same logic with HierarchicalModel#animateWalk
	public static long getPosition(float position, float maxSpeed)
	{
		return (long) (position * 50.0F * maxSpeed);
	}
	
	//turn off first if second is playing;
	public static float getWeight(float first, float second)
	{
		return Math.max(first - second, 0.0F);
	}
	
	public static boolean isPlaying(float elapsed, float lengthInSeconds)
	{
		return elapsed > 0.0F && elapsed < lengthInSeconds + 1;
	}
	
	public static float getPartialTick()
	{
		//Minecraft#getFrameTime ignore game paused;
		//and cause jittering on esc screen;
		return Minecraft.getInstance().getPartialTick();
	}
	
    //split version of KeyframeAnimations;
	public static void animate(HierarchicalModel<?> pModel, AnimationDefinition pAnimationDefinition, long pAccumulatedTime, float pScale, Vector3f pAnimationVecCache)
	{
		for(Map.Entry<String, List<AnimationChannel>> entry : pAnimationDefinition.boneAnimations().entrySet())
		{
			Optional<ModelPart> optional = pModel.getAnyDescendantWithName(entry.getKey());
			animate(entry, optional, pAnimationDefinition, pAccumulatedTime, pScale, pAnimationVecCache);
		}
	}

	public static void animate(Map.Entry<String, List<AnimationChannel>> entry, Optional<ModelPart> optional, AnimationDefinition pAnimationDefinition, long pAccumulatedTime, float pScale, Vector3f pAnimationVecCache)
	{
		float elapsed = getElapsedSeconds(pAnimationDefinition, pAccumulatedTime);
		List<AnimationChannel> list = entry.getValue();
		optional.ifPresent(part ->
		{
			list.forEach(channel ->
			{
				Keyframe[] akeyframe = channel.keyframes();
				int i = Math.max(0, Mth.binarySearch(0, akeyframe.length, (index) ->
				{
					return elapsed <= akeyframe[index].timestamp();
				}) - 1);
				int j = Math.min(akeyframe.length - 1, i + 1);
				Keyframe keyframe = akeyframe[i];
				Keyframe keyframe1 = akeyframe[j];
				float f1 = elapsed - keyframe.timestamp();
				float f2 = 0.0F;
				if(j != i)
				{
					f2 = Mth.clamp(f1 / (keyframe1.timestamp() - keyframe.timestamp()), 0.0F, 1.0F);
				}
				keyframe1.interpolation().apply(pAnimationVecCache, f2, akeyframe, i, j, pScale);
				channel.target().apply(part, pAnimationVecCache);
			});
		});
	}

	public static float getElapsedSeconds(AnimationDefinition definition, long accumulatedTime)
	{
		float seconds = accumulatedTime / 1000.0F;
		return definition.looping() ? seconds % definition.lengthInSeconds() : seconds;
	}
	
	//class for hold current states;
	public static class CurrentAnimationState
	{
		protected AdvancedAnimationState currentState = new AdvancedAnimationState();
		protected AdvancedAnimationState walkState = new AdvancedAnimationState();
		protected AdvancedAnimationState idleState = new AdvancedAnimationState();
		
		public void setCurrentState(AdvancedAnimationState currentState)
		{
			this.currentState = currentState;
		}
		
		public void setWalkState(AdvancedAnimationState walkState)
		{
			this.walkState = walkState;
		}
		
		public void setIdleState(AdvancedAnimationState idleState)
		{
			this.idleState = idleState;
		}

		public AdvancedAnimationState getCurrentState()
		{
			return this.currentState;
		}
		
		public AdvancedAnimationState getWalkState()
		{
			return this.walkState;
		}
		
		public AdvancedAnimationState getIdleState()
		{
			return this.idleState;
		}
	}
}
