package com.min01.unleashed.capabilities;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.player.PlayerAnimation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

@AutoRegisterCapability
public interface IPlayerAnimationCapability extends ICapabilitySerializable<CompoundTag>
{
	ResourceLocation ID = BossesUnleashed.location("player_animation");

    void tick(LivingEntity entity, ItemStack stack);
    
	void setAnimationState(int state);
	
	int getAnimationState();
	
	void setAnimationTick(int tick);
	
	int getAnimationTick();

    void setAnimation(PlayerAnimation animation);
    
	PlayerAnimation getAnimation();
}
