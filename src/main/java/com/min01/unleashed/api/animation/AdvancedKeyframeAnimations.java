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
import net.minecraft.world.entity.AnimationState;

//for resolve conflict between animations;
//similar with HierarchicalModel#animateWalk and WalkAnimationState;
public class AdvancedKeyframeAnimations
{
	public static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();
	
	//from LivingEntityRenderer;
	//ageInTicks = partialTick + entity.tickCount;
	//speed = limbSwingAmount;
	//position = limbSwing;
	//position only need for loop;
	
	/*float partialTicks = ageInTicks - entity.tickCount;
	float speed = entity.animationState.speed(partialTicks);
	float position = entity.animationState.position(partialTicks);
	if(speed > 1.0F)
	{
		speed = 1.0F;
	}*/
	
	//death anim;
	//same with above, but use this.deathTime in updateAnimation;
	//float death = entity.deathState.speed(partialTicks);
	//float animSpeed = Math.max(speed - death, 0.0F);
	//use in speed param of AdvancedKeyframeAnimations#animate;
	
	//walk anim;
	//animSpeed if death, otherwise just speed;
	//float walkSpeed = Math.max(limbSwingAmount - speed, 0.0F);
	//use in limbSwingAmount param of HierarchicalModel#animateWalk;
	
	//idle anim;
	//prevent conflict between idle & other anims;
	//turn off idle and play other ones;
	//ignore AnimationState#ifStarted;
	//animationScaleFactor should be value of one that currently playing;
	
	//only with walk;
	/*float limb = Math.min(walkSpeed * animationScaleFactor, 1.0F);
	
	float weight = 1.0F - limb;*/
	
	//walk & other anims;
	//animSpeed if death, otherwise just speed;
	/*float anim = Math.min(speed * animationScaleFactor, 1.0F);
	float limb = Math.min(walkSpeed * animationScaleFactor, 1.0F);
	
	float weight = 1.0F - Math.max(anim, limb);*/
	public static void animateIdle(HierarchicalModel<?> model, AnimationState animationState, AnimationDefinition definition, float ageInTicks, float weight) 
	{
		animationState.updateTime(ageInTicks, 1.0F);
		KeyframeAnimations.animate(model, definition, animationState.getAccumulatedTime(), weight, ANIMATION_VECTOR_CACHE);
	}
	
	//looping;
	public static void animate(HierarchicalModel<?> model, AnimationState animationState, AnimationDefinition definition, float ageInTicks, float position, float speed, float maxAnimationSpeed, float animationScaleFactor) 
	{
		long time = (long) (position * 50.0F * maxAnimationSpeed);
		float scale = Math.min(speed * animationScaleFactor, 1.0F);
		animationState.updateTime(ageInTicks, 1.0F);
		animationState.ifStarted(t -> 
		{
			KeyframeAnimations.animate(model, definition, time, scale, ANIMATION_VECTOR_CACHE);
		});
	}
	
	//none looping;
	public static void animate(HierarchicalModel<?> model, AnimationState animationState, AnimationDefinition definition, float ageInTicks, float speed, float animationScaleFactor) 
	{
		float scale = Math.min(speed * animationScaleFactor, 1.0F);
		animationState.updateTime(ageInTicks, 1.0F);
		animationState.ifStarted(t -> 
		{
			KeyframeAnimations.animate(model, definition, animationState.getAccumulatedTime(), scale, ANIMATION_VECTOR_CACHE);
		});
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
}
