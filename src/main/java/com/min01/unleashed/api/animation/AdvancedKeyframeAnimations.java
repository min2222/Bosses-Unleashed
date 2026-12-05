package com.min01.unleashed.api.animation;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.joml.Vector3f;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

//modified version of KeyframeAnimations;
public class AdvancedKeyframeAnimations
{
	public static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();

	public static final Vector3f ANIMATION_CURRENT_VECTOR_CACHE = new Vector3f();
	public static final Vector3f ANIMATION_PREV_VECTOR_CACHE = new Vector3f();

	public static final AnimationChannel.Target[] TARGETS = { AnimationChannel.Targets.POSITION, AnimationChannel.Targets.ROTATION, AnimationChannel.Targets.SCALE };

	public static void animate(HierarchicalModel<?> model, AdvancedAnimationState state, AnimationDefinition definition, float ageInTicks)
	{
		state.updateTime(ageInTicks, 1.0F);
		state.setDefinition(definition);

		AnimationStateHolder stateHolder = state.stateHolder();
		AdvancedAnimationState prevState = stateHolder.prevState();
		AdvancedAnimationState currentState = stateHolder.currentState();

		//prevent initial pose in first render;
		if(prevState == null)
		{
			state.onAnimationStart();
		}
		else if(currentState == state)
		{
			animate(model, null, state, prevState, definition, state.getAccumulatedTime(), 1.0F);
		}
	}

	public static void animateWalk(HierarchicalModel<?> model, AdvancedAnimationState state, AnimationDefinition definition, float ageInTicks, float limbSwing, float limbSwingAmount, float maxAnimationSpeed, float animationScaleFactor)
	{
		state.updateTime(ageInTicks, 1.0F);
		state.setDefinition(definition);

		AnimationStateHolder stateHolder = state.stateHolder();
		AdvancedAnimationState prevState = stateHolder.prevState();
		AdvancedAnimationState currentState = stateHolder.currentState();

		long swing = (long) (limbSwing * 50.0F * maxAnimationSpeed);
		float swingAmount = Math.min(limbSwingAmount * animationScaleFactor, 1.0F);

		if(prevState == null)
		{
			//normal animating;
			KeyframeAnimations.animate(model, definition, swing, swingAmount, ANIMATION_VECTOR_CACHE);
		}
		else if(currentState == state)
		{
			//keep update until stop;
			state.setLimbSwing(swing, swingAmount);
			animate(model, null, state, prevState, definition, swing, swingAmount);
		}
	}
	
	public static void animate(HierarchicalModel<?> model, ModelPart root, AdvancedAnimationState state, AdvancedAnimationState prevState, AnimationDefinition definition, long accumulatedTime, float scale)
	{
		AnimationDefinition prevDefinition = prevState.definition();
		//rare case;
		if(prevDefinition == null)
		{
			return;
		}
		Map<String, List<AnimationChannel>> boneAnimations = definition.boneAnimations();
		Map<String, List<AnimationChannel>> prevBoneAnimations = prevDefinition.boneAnimations();

		float time = Mth.clamp((state.getAccumulatedTime() / 1000.0F) / state.lerpSpeed, 0.0F, 1.0F);

		if(time >= 1.0F)
		{
			//lerp finished, normal animating;
			animate(model, definition, state.normalizeAngle, accumulatedTime, scale, ANIMATION_VECTOR_CACHE);
			return;
		}
		
	    float elapsed = getElapsedSeconds(definition, accumulatedTime);
	    float prevElapsed;
	    float prevScale;
	    
		//limbSwing and limbSwingAmount is greater than zero (default is -1);
	    if(prevState.isWalkAnim())
	    {
	        prevElapsed = getElapsedSeconds(prevDefinition, prevState.limbSwing());
	        prevScale = prevState.limbSwingAmount();
	    }
	    else
	    {
	        prevElapsed = getElapsedSeconds(prevDefinition, prevState.getAccumulatedTime());
	        prevScale = 1.0F;
	    }

		for(String name : boneAnimations.keySet()) 
		{
			//i believe you Embeddium;
			//https://github.com/FiniteReality/embeddium/blob/20.1/forge/src/main/java/me/jellysquid/mods/sodium/mixin/features/render/entity/remove_streams/HierarchicalModelMixin.java
			Optional<ModelPart> optional = model != null ? model.getAnyDescendantWithName(name) : getAnyDescendantWithName(root, name);
			if(optional.isEmpty())
			{
				continue;
			}
			animate(optional.get(), name, boneAnimations, prevBoneAnimations, state.lerpAngle, state.normalizeAngle, elapsed, prevElapsed, scale, prevScale, time);
		}

		for(String name : prevBoneAnimations.keySet())
		{
			//already done in first loop;
		    if(boneAnimations.containsKey(name)) 
		    {
		    	continue;
		    }
			//i believe you Embeddium;
			//https://github.com/FiniteReality/embeddium/blob/20.1/forge/src/main/java/me/jellysquid/mods/sodium/mixin/features/render/entity/remove_streams/HierarchicalModelMixin.java
			Optional<ModelPart> optional = model != null ? model.getAnyDescendantWithName(name) : getAnyDescendantWithName(root, name);
			if(optional.isEmpty())
			{
				continue;
			}
		    animate(optional.get(), name, boneAnimations, prevBoneAnimations, state.lerpAngle, state.normalizeAngle, elapsed, prevElapsed, scale, prevScale, time);
		}
	}
	
	//lerp from previous keyframe to current keyframe;
	public static void animate(ModelPart part, String name, Map<String, List<AnimationChannel>> boneAnimations, Map<String, List<AnimationChannel>> prevBoneAnimations, boolean lerpAngle, boolean normalizeAngle, float elapsed, float prevElapsed, float scale, float prevScale, float time)
	{
		List<AnimationChannel> list = boneAnimations.getOrDefault(name, List.of());
		List<AnimationChannel> prevList = prevBoneAnimations.getOrDefault(name, List.of());

		for(AnimationChannel.Target target : TARGETS)
		{
			AnimationChannel current = getChannel(list, target);
			AnimationChannel prev = getChannel(prevList, target);
			
			//no keyframes in this model part;
			if(current == null && prev == null)
			{
				continue;
			}

			//reset to zero;
			ANIMATION_CURRENT_VECTOR_CACHE.zero();
			ANIMATION_PREV_VECTOR_CACHE.zero();

			//find current one;
			if(current != null)
			{
				sample(current, normalizeAngle, elapsed, scale, ANIMATION_CURRENT_VECTOR_CACHE);
			}
			
			//find previous one;
			if(prev != null)
			{
				sample(prev, normalizeAngle, prevElapsed, prevScale, ANIMATION_PREV_VECTOR_CACHE);
			}

			//only for rotation
			if(target == AnimationChannel.Targets.ROTATION && lerpAngle)
			{
				lerpAngle(ANIMATION_PREV_VECTOR_CACHE, ANIMATION_CURRENT_VECTOR_CACHE, ANIMATION_PREV_VECTOR_CACHE, time);
			}
			else if(target == AnimationChannel.Targets.SCALE)
			{
				//KeyframeAnimations#scaleVec subtract 1 from input, so -1 = scale is zero;
				//no lerp if scale was zero for hide model part;
				if(ANIMATION_PREV_VECTOR_CACHE.x == -1.0F || ANIMATION_PREV_VECTOR_CACHE.y == -1.0F || ANIMATION_PREV_VECTOR_CACHE.z == -1.0F)
				{
					ANIMATION_PREV_VECTOR_CACHE.set(ANIMATION_CURRENT_VECTOR_CACHE);
				}
			}
			else
			{
			    ANIMATION_PREV_VECTOR_CACHE.lerp(ANIMATION_CURRENT_VECTOR_CACHE, time);
			}
			target.apply(part, ANIMATION_PREV_VECTOR_CACHE);
		}
	}
	
	public static void lerpAngle(Vector3f from, Vector3f to, Vector3f dest, float time)
	{
		float x = lerpAngle(from.x, to.x, time);
		float y = lerpAngle(from.y, to.y, time);
		float z = lerpAngle(from.z, to.z, time);
		dest.set(x, y, z);
	}

	//fix 360 degrees rotation issue;
	public static float lerpAngle(float from, float to, float time)
	{
	    float diff = (to - from) % Mth.TWO_PI;
	    if(diff > Mth.PI)
	    {
	    	diff -= Mth.TWO_PI;
	    }
	    else if(diff < -Mth.PI)
	    {
	    	diff += Mth.TWO_PI;
	    }
	    return from + diff * time;
	}

	//copied from KeyframeAnimations;
	public static void sample(AnimationChannel channel, boolean normalizeAngle, float elapsed, float scale, Vector3f dest)
	{
		Keyframe[] keyframes = channel.keyframes();
		int current = Math.max(0, Mth.binarySearch(0, keyframes.length, (index) ->
		{
			return elapsed <= keyframes[index].timestamp();
		}) - 1);
		int next = Math.min(keyframes.length - 1, current + 1);
		Keyframe start = keyframes[current];
		Keyframe end = keyframes[next];
		float delta = 0.0F;
		if(next != current)
		{
			float f = elapsed - start.timestamp();
			delta = Mth.clamp(f / (end.timestamp() - start.timestamp()), 0.0F, 1.0F);
		}
		if(channel.target() == AnimationChannel.Targets.ROTATION && normalizeAngle)
		{
			lerpAngle(start.target(), end.target(), dest, delta);
			return;
		}
		end.interpolation().apply(dest, delta, keyframes, current, next, scale);
	}

	//find matching one;
	public static AnimationChannel getChannel(List<AnimationChannel> list, AnimationChannel.Target target)
	{
		for(AnimationChannel channel : list)
		{
			if(channel.target() == target)
			{
				return channel;
			}
		}
		return null;
	}
	
	//copied from KeyframeAnimations;
	public static float getElapsedSeconds(AnimationDefinition definition, long accumulatedTime)
	{
		float seconds = accumulatedTime / 1000.0F;
		return definition.looping() ? seconds % definition.lengthInSeconds() : seconds;
	}
	
    //split version of KeyframeAnimations#animate;
	public static void animate(HierarchicalModel<?> model, AnimationDefinition pAnimationDefinition, boolean normalizeAngle, long pAccumulatedTime, float pScale, Vector3f pAnimationVecCache)
	{
		float elapsed = getElapsedSeconds(pAnimationDefinition, pAccumulatedTime);
		for(Map.Entry<String, List<AnimationChannel>> entry : pAnimationDefinition.boneAnimations().entrySet())
		{
			Optional<ModelPart> optional = model.getAnyDescendantWithName(entry.getKey());
			List<AnimationChannel> list = entry.getValue();
			optional.ifPresent(part ->
			{
				animate(part, list, normalizeAngle, elapsed, pScale, pAnimationVecCache);
			});
		}
	}
	
    //split version of KeyframeAnimations#animate;
	public static void animate(ModelPart part, List<AnimationChannel> list, boolean normalizeAngle, float elapsed, float pScale, Vector3f pAnimationVecCache)
	{
		list.forEach(channel ->
		{
			sample(channel, normalizeAngle, elapsed, pScale, pAnimationVecCache);
			channel.target().apply(part, pAnimationVecCache);
		});
	}

	//vanilla copy, doesn't receive patch from Embeddium but it's probably be fine;
	public static Optional<ModelPart> getAnyDescendantWithName(ModelPart root, String pName) 
	{
		if(root != null)
		{
			return root.getAllParts().filter(t -> 
			{
				return t.hasChild(pName);
			}).findFirst().map(t ->
			{
				return t.getChild(pName);
			});
		}
		return Optional.empty();
	}
	
	public static class AnimationStateHolder
	{
		protected AdvancedAnimationState currentState;
		protected AdvancedAnimationState prevState;

		public void setCurrentState(AdvancedAnimationState currentState)
		{
			this.currentState = currentState;
		}

		public AdvancedAnimationState currentState()
		{
			return this.currentState;
		}

		public void setPrevState(AdvancedAnimationState prevState)
		{
			this.prevState = prevState;
		}

		public AdvancedAnimationState prevState()
		{
			return this.prevState;
		}
	}
}
