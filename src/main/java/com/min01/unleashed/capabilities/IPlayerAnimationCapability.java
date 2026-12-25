package com.min01.unleashed.capabilities;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.Animation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

@AutoRegisterCapability
public interface IPlayerAnimationCapability extends ICapabilitySerializable<CompoundTag>
{
	ResourceLocation ID = BossesUnleashed.location("player_animation");

	void setAnimationState(int state);
	
	int getAnimationState();
	
	void setAnimationTick(int tick);
	
	int getAnimationTick();

    void setAnimation(Animation animation);
    
	Animation getAnimation();
}
