package com.min01.unleashed.api.util;

import java.util.Iterator;

import org.joml.Math;

import com.google.common.base.Predicate;

import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class CombatUtil
{
	public static boolean isArmorFullset(Player player, Predicate<ArmorItem> predicate)
	{
		Iterator<ItemStack> iterator = player.getArmorSlots().iterator();
		int i = 0;
		while(iterator.hasNext())
		{
			ItemStack stack = iterator.next();
			if(stack.getItem() instanceof ArmorItem armor && predicate.test(armor))
			{
				i++;
			}
		}
		return i >= 4;
	}
	
	//for dash like stuffs, need to call every tick;
	public static void lookAtDirection(Entity entity, Anchor anchor)
	{
		entity.lookAt(anchor, entity.position().add(entity.getDeltaMovement().scale(100.0F)));
	}
	
	public static void dashToward(Entity entity, double scale)
	{
		dashToward(entity, scale, 0);
	}
	
	public static void dashToward(Entity entity, double xz, double y)
	{
		dash(entity, entity.getYHeadRot(), 90.0D, xz, y);
	}
	
	public static void dashBackward(Entity entity, double scale)
	{
		dashBackward(entity, scale, 0);
	}
	
	public static void dashBackward(Entity entity, double xz, double y)
	{
		dash(entity, entity.getYHeadRot(), -90.0D, xz, y);
	}
	
	public static void dash(Entity entity, double yRot, double degrees, double xz, double y)
	{
		double x = Math.cos(Math.toRadians(yRot + degrees));
        double z = Math.sin(Math.toRadians(yRot + degrees));
        entity.push(xz * x, y, xz * z);
	}
	
    //copied from LivingEntity;
	public static boolean isDamageSourceBlocked(DamageSource source, LivingEntity living, Predicate<Entity> predicate, Predicate<Item> itemPredicate) 
	{
		Entity entity = source.getDirectEntity();
		if(entity instanceof AbstractArrow arrow && arrow.getPierceLevel() > 0) 
		{
			return false;
		}
		if(predicate.test(entity) && !source.is(DamageTypeTags.BYPASSES_SHIELD) && isBlocking(living, itemPredicate))
		{
			Vec3 sourcePosition = source.getSourcePosition();
			if(sourcePosition != null)
			{
				Vec3 view = living.getViewVector(1.0F);
				Vec3 to = sourcePosition.vectorTo(living.position()).normalize();
				to = new Vec3(to.x, 0.0D, to.z);
				if(to.dot(view) < 0.0D)
				{
					return true;
				}
			}
		}
		return false;
	}
    
    //copied from LivingEntity;
	public static boolean isBlocking(LivingEntity living, Predicate<Item> predicate)
	{
		ItemStack stack = living.getUseItem();
		if(living.isUsingItem() && !stack.isEmpty()) 
		{
			Item item = stack.getItem();
			if(!predicate.test(item)) 
			{
				return false;
			}
			else
			{
				return item.getUseDuration(stack) - living.getUseItemRemainingTicks() >= 5;
			}
		}
		else
		{
			return false;
		}
	}
	
    public static void disableShield(LivingEntity entity, DamageSource source, int ticks)
    {
    	if(entity.isDamageSourceBlocked(source))
    	{
        	if(entity instanceof Player player)
        	{
        		player.disableShield(true);
        	}
        	else
        	{
        		entity.stopUsingItem();
        		entity.level.broadcastEntityEvent(entity, (byte) 30);
        	}
    	}
    }
}
