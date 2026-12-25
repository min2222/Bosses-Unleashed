package com.min01.unleashed.api.animation.item;

import com.google.common.collect.Iterables;
import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.Animation;
import com.min01.unleashed.api.animation.IAnimatableModel;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.capabilities.IItemAnimationCapability;
import com.min01.unleashed.capabilities.ItemAnimationCapabilityImpl;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateItemAnimationPacket;

import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = BossesUnleashed.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ItemAnimator 
{
    public static void play(Entity entity, ItemStack stack, int state, int tick)
    {
        IItemAnimationCapability cap = getItemAnimationCapability(stack);
        cap.setAnimationState(state);
        cap.setAnimationTick(tick);
        send(entity, stack, cap);
        //play player animation;
        PlayerAnimator.play(entity, state, tick);
    }
    
    public static void stop(Entity entity, ItemStack stack)
    {
    	play(entity, stack, 0, 0);
    }
    
    public static IItemAnimationCapability getItemAnimationCapability(ItemStack stack)
    {
    	return stack.getCapability(ItemAnimationCapabilityImpl.ITEM_ANIMATION).orElse(new ItemAnimationCapabilityImpl());
    }

    //usually player animation is played through specific item;
    public static void setAnimations(Entity entity, ItemStack stack, Animation animation)
    {
    	setAnimation(stack, animation);
    	PlayerAnimator.setAnimation(entity, animation);
    }
    
    //use with Item#inventoryTick;
    public static void setAnimation(ItemStack stack, Animation animation)
    {
        IItemAnimationCapability cap = getItemAnimationCapability(stack);
    	if(cap.getAnimation().getItem() != animation.getItem())
    	{
        	cap.setAnimation(animation);
    	}
    }
    
    public static Animation getAnimation(ItemStack stack)
    {
        IItemAnimationCapability cap = getItemAnimationCapability(stack);
        return cap.getAnimation();
    }
    
    public static boolean isAnimationPlaying(ItemStack stack)
    {
    	Animation animation = getAnimation(stack);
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
	
	public static Iterable<ItemStack> getInventoryItems(Entity entity)
	{
		Iterable<ItemStack> iterable = entity.getAllSlots();
		if(entity instanceof Player player)
		{
			iterable = Iterables.concat(iterable, player.getInventory().items);
		}
		return iterable;
	}
    
    public static void send(Entity entity, ItemStack stack, IItemAnimationCapability cap)
    {
        if(!entity.level.isClientSide)
        {
            UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), new UpdateItemAnimationPacket(entity.getUUID(), stack, cap.getAnimationState(), cap.getAnimationTick()));
        }
    }
    
    @SubscribeEvent
    public static void onLivingTick(LivingTickEvent event)
    {
		LivingEntity entity = event.getEntity();
	    for(ItemStack stack : getInventoryItems(entity))
	    {
	    	if(!(stack.getItem() instanceof IAnimatableItem))
	    	{
	    		continue;
	    	}
	        IItemAnimationCapability cap = getItemAnimationCapability(stack);
            int prevTick = cap.getAnimationTick();
            int prevState = cap.getAnimationState();
            cap.tick(entity, stack);
            if(cap.getAnimationTick() != prevTick || cap.getAnimationState() != prevState)
            {
               	send(entity, stack, cap);
            }
	    }
    }
    
    //use with IAnimatableModel and BlockEntityWithoutLevelRenderer
    @OnlyIn(Dist.CLIENT)
    public static void animate(IAnimatableModel<ItemStack> model, AdvancedAnimationState state, AnimationDefinition definition, float partialTick)
    {
        Minecraft minecraft = Minecraft.getInstance();
        model.animate(state, definition, minecraft.player.tickCount + partialTick);
    }
}
