package com.min01.unleashed.api.animation.item;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import com.google.common.collect.Sets;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.capabilities.IItemAnimationCapability;
import com.min01.unleashed.capabilities.ItemAnimationCapabilityImpl;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateItemAnimationPacket;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;

//most of the time player animation and item animation is connected;
public class ItemAnimator 
{
    public static void tick(LivingEntity entity)
    {
	    for(ItemStack stack : getInventoryItems(entity))
	    {
	    	if(!(stack.getItem() instanceof IAnimatableItem item))
	    	{
	    		continue;
	    	}
	    	
	        IItemAnimationCapability cap = getItemAnimationCapability(stack);
	    	PlayerAnimation animation = cap.getAnimation();
	    	PlayerAnimation itemAnimation = item.getAnimation();
	    	
	    	if(itemAnimation.isHolding(entity))
	    	{
	        	setAnimation(stack, itemAnimation);
	        	PlayerAnimator.setAnimation(entity, itemAnimation);
	    	}
	    	
    		//only when animation is set;
	    	if(animation.getItem() != null)
	    	{
	            cap.tick(entity, stack);
               	send(entity, stack, cap);
	    	}
	    }
    }
    
    public static void play(Entity entity, ItemStack stack, int state, int tick)
    {
        IItemAnimationCapability cap = getItemAnimationCapability(stack);
        cap.setAnimationState(state);
        cap.setAnimationTick(tick);
        send(entity, stack, cap);
        //play player animation;
        PlayerAnimator.play(entity, state, tick);
    }
    
    public static IItemAnimationCapability getItemAnimationCapability(ItemStack stack)
    {
    	return stack.getCapability(ItemAnimationCapabilityImpl.ITEM_ANIMATION).orElse(new ItemAnimationCapabilityImpl());
    }
    
    public static void setAnimation(ItemStack stack, PlayerAnimation animation)
    {
        IItemAnimationCapability cap = getItemAnimationCapability(stack);
    	if(cap.getAnimation().getItem() != animation.getItem())
    	{
        	cap.setAnimation(animation);
    	}
    }
    
    public static PlayerAnimation getAnimation(ItemStack stack)
    {
        IItemAnimationCapability cap = getItemAnimationCapability(stack);
        return cap.getAnimation();
    }
    
    public static boolean isAnimationPlaying(ItemStack stack)
    {
    	PlayerAnimation animation = getAnimation(stack);
    	return animation.isAnimationPlaying();
    }
    
	public static ItemStack getItemStack(LivingEntity entity, ItemStack other)
	{
	    for(ItemStack stack : getInventoryItems(entity))
	    {
	        if(ItemStack.isSameItemSameTags(stack, other))
	        {
	            return stack;
	        }
	    }
	    return ItemStack.EMPTY;
	}

	public static Collection<ItemStack> getInventoryItems(Entity entity)
	{
		if(entity instanceof Player player)
		{
			Inventory inventory = player.getInventory();
			int size = inventory.items.size() + inventory.armor.size() + inventory.offhand.size();
			Set<ItemStack> items = Sets.newHashSetWithExpectedSize(size);
			items.addAll(inventory.items);
			items.addAll(inventory.armor);
			items.addAll(inventory.offhand);
			return items;
		}
		return List.of();
	}
    
    public static void send(Entity entity, ItemStack stack, IItemAnimationCapability cap)
    {
        if(!entity.level.isClientSide)
        {
            UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), new UpdateItemAnimationPacket(entity.getUUID(), stack, cap.getAnimationState(), cap.getAnimationTick()));
        }
    }
}
