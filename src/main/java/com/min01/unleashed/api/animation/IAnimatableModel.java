package com.min01.unleashed.api.animation;

import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.AnimationState;

//for animate non-entities (block, item etc);
public interface IAnimatableModel<T>
{
	ModelPart root();
	
	default void setupAnim(T object, float partialTick)
	{
		
	}
	
	//vanilla copy, doesn't receive patch from Embeddium but it's probably be fine;
	default Optional<ModelPart> getAnyDescendantWithName(String name) 
	{
		if(name.equals("root"))
		{
			return Optional.of(this.root());
		}
		return root().getAllParts().filter(t -> 
		{
			return t.hasChild(name);
		}).findFirst().map(t ->
		{
			return t.getChild(name);
		});
	}
	
    //simple one;
    default void animate(AnimationState state, AnimationDefinition definition, float ageInTicks)
    {
		state.updateTime(ageInTicks, 1.0F);
		state.ifStarted(t ->
		{
	        AdvancedKeyframeAnimations.animate(name -> this.getAnyDescendantWithName(name), definition, false, t.getAccumulatedTime(), 1.0F, AdvancedKeyframeAnimations.ANIMATION_VECTOR_CACHE);
		});
    }
    
    //use with BlockEntityWithoutLevelRenderer;
    default void animate(AdvancedAnimationState state, AnimationDefinition definition, float partialTick)
    {
        Minecraft minecraft = Minecraft.getInstance();
        AdvancedKeyframeAnimations.animate(t -> this.getAnyDescendantWithName(t), state, definition, minecraft.player.tickCount + partialTick);
    }
}
