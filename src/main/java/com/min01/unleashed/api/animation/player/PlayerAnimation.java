package com.min01.unleashed.api.animation.player;

import java.util.Optional;

import org.apache.commons.lang3.ArrayUtils;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations;
import com.min01.unleashed.capabilities.PlayerAnimationCapability;
import com.min01.unleashed.capabilities.UnleashedCapabilities;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BossesUnleashed.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerAnimation 
{
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent event)
    {
    	if(event.phase == Phase.END)
    	{
    		tick(event.player);
    	}
    }
    
    public static void tick(Entity entity)
    {
    	entity.getCapability(UnleashedCapabilities.PLAYER_ANIMATION).ifPresent(cap -> 
    	{
			cap.tick();
    	});
    }
    
    public static void play(Entity entity, int state, int tick)
    {
    	entity.getCapability(UnleashedCapabilities.PLAYER_ANIMATION).ifPresent(cap -> 
    	{
            cap.setAnimationState(state);
            cap.setAnimationTick(tick);
    	});
    }
    
    public static boolean isAnimationPlaying(Entity entity)
    {
    	return entity.getCapability(UnleashedCapabilities.PLAYER_ANIMATION).map(PlayerAnimationCapability::isAnimationPlaying).orElse(false);
    }

	@OnlyIn(Dist.CLIENT)
	public static ModelPart[] getPlayerModelPart(PlayerModel<?> model, String... name)
	{
		ModelPart[] part = null;
		for(String partName : name)
		{
			part = ArrayUtils.addAll(part, getPlayerModelPart(model, partName));
		}
		return part;
	}

	@OnlyIn(Dist.CLIENT)
	public static ModelPart[] getPlayerModelPart(PlayerModel<?> model, String name)
	{
		//root;
		if(name.equals("Player"))
		{
	    	IPlayerModel playerModel = (IPlayerModel) model;
			return new ModelPart[] { playerModel.bossesunleashed$root() };
		}
		if(name.equals("Head"))
		{
			return new ModelPart[] { model.head, model.hat };
		}
		if(name.equals("Body"))
		{
			return new ModelPart[] { model.body, model.jacket };
		}
		if(name.equals("LeftArm"))
		{
			return new ModelPart[] { model.leftArm, model.leftSleeve };
		}
		if(name.equals("RightArm"))
		{
			return new ModelPart[] { model.rightArm, model.rightSleeve };
		}
		if(name.equals("LeftLeg"))
		{
			return new ModelPart[] { model.leftLeg, model.leftPants };
		}
		if(name.equals("RightLeg"))
		{
			return new ModelPart[] { model.rightLeg, model.rightPants };
		}
		return new ModelPart[] {};
	}
    
	@OnlyIn(Dist.CLIENT)
	public static void resetPose(PlayerModel<?> model)
	{
    	IPlayerModel playerModel = (IPlayerModel) model;
    	ModelPart root = playerModel.bossesunleashed$root();
    	root.getAllParts().forEach(ModelPart::resetPose);
	}

	@OnlyIn(Dist.CLIENT)
	public static void animate(PlayerModel<?> model, AdvancedAnimationState state, AnimationDefinition definition, float ageInTicks)
    {
        AdvancedKeyframeAnimations.animate(t -> 
        {
        	ModelPart[] part = getPlayerModelPart(model, t);
        	return part.length > 0 ? Optional.of(part[0]): Optional.empty();
        }, state, definition, ageInTicks);
        //overlay;
        AdvancedKeyframeAnimations.animate(t -> 
        {
        	ModelPart[] part = getPlayerModelPart(model, t);
        	return part.length > 1 ? Optional.of(part[1]): Optional.empty();
        }, state, definition, ageInTicks);
    }
}
