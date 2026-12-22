package com.min01.unleashed.capabilities;

import com.min01.unleashed.api.animation.item.IAnimatableItem;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AttachCapabilitiesEvent;

public class UnleashedCapabilities
{
	public static void onAttachItemStackCapabilities(AttachCapabilitiesEvent<ItemStack> event)
	{
    	ItemStack stack = event.getObject();
    	if(stack.getItem() instanceof IAnimatableItem)
    	{
    		event.addCapability(ItemAnimationCapabilityImpl.ID, new ItemAnimationCapabilityImpl());
    	}
	}
	
	public static void onAttachEntityCapabilities(AttachCapabilitiesEvent<Entity> event)
	{
    	Entity entity = event.getObject();
		if(entity instanceof Player)
		{
			event.addCapability(PlayerAnimationCapabilityImpl.ID, new PlayerAnimationCapabilityImpl());
			event.addCapability(JellyfishCapabilityImpl.ID, new JellyfishCapabilityImpl());
			event.addCapability(DashCapabilityImpl.ID, new DashCapabilityImpl());
		}
	}
}
