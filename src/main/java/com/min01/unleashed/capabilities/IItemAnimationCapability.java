package com.min01.unleashed.capabilities;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.player.Animation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;

@AutoRegisterCapability
public interface IItemAnimationCapability extends INBTSerializable<CompoundTag>
{
	ResourceLocation ID = BossesUnleashed.location("item_animation");

    void setItemStack(ItemStack stack);
    
    void tick(Entity entity, int slot);
    
	void setAnimationState(int state);
	
	int getAnimationState();
	
	void setAnimationTick(int tick);
	
	int getAnimationTick();

    void setAnimation(Animation animation);
    
    Animation getAnimation();
}
