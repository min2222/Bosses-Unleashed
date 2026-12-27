package com.min01.unleashed.api.animation.item;

import com.min01.unleashed.api.animation.player.Animation;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.capabilities.IItemAnimationCapability;
import com.min01.unleashed.capabilities.UnleashedCapabilities;
import com.min01.unleashed.network.SetItemAnimationPacket;
import com.min01.unleashed.network.UnleashedNetwork;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;

//most of the time player animation and item animation is connected;
public class ItemAnimation 
{
    public static void tick(Entity entity, ItemStack stack, int slot)
    {
    	stack.getCapability(UnleashedCapabilities.ITEM_ANIMATION).ifPresent(cap -> 
    	{
			cap.tick(entity, stack, slot);
    	});
    }
    
    public static void play(ItemStack stack, int state, int tick)
    {
    	stack.getCapability(UnleashedCapabilities.ITEM_ANIMATION).ifPresent(cap -> 
    	{
            cap.setAnimationState(state);
            cap.setAnimationTick(tick);
    	});
    }
    
    public static void setAnimation(Entity entity, ItemStack stack, int slot)
    {
    	if(entity instanceof LivingEntity living && stack.getItem() instanceof IAnimatableItem item)
    	{
        	Animation animation = getAnimation(stack);
        	if(!animation.canUpdate())
        	{
        		setAnimation(stack, item.getAnimation(stack, living));
        		//different instance with item;
        		PlayerAnimation.setAnimation(entity, item.getAnimation(stack, living));
        		//sync to client;
                if(!entity.level.isClientSide)
                {
                    UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), new SetItemAnimationPacket(entity.getUUID(), stack, slot));
                }
        	}
    	}
    }
    
    public static void setAnimation(ItemStack stack, Animation animation)
    {
    	stack.getCapability(UnleashedCapabilities.ITEM_ANIMATION).ifPresent(cap -> 
    	{
            cap.setAnimation(animation);
    	});
    }
    
    public static Animation getAnimation(ItemStack stack)
    {
		return stack.getCapability(UnleashedCapabilities.ITEM_ANIMATION).map(IItemAnimationCapability::getAnimation).orElse(new Animation());
    }
    
    public static boolean isAnimationPlaying(ItemStack stack)
    {
    	Animation animation = getAnimation(stack);
    	return animation.isAnimationPlaying();
    }
    
	public static ItemStack getItemStack(Entity entity, int slot, ItemStack other)
	{
		if(entity instanceof Player player)
		{
			Inventory inventory = player.getInventory();
			ItemStack stack = inventory.getItem(slot);
	        if(ItemStack.isSameItemSameTags(stack, other))
	        {
	            return stack;
	        }
		}
	    return ItemStack.EMPTY;
	}
}
