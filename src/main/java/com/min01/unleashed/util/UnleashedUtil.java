package com.min01.unleashed.util;

import java.util.Optional;
import java.util.UUID;

import com.min01.unleashed.capabilities.DashCapabilityImpl;
import com.min01.unleashed.capabilities.IDashCapability;
import com.min01.unleashed.capabilities.IJellyfishCapability;
import com.min01.unleashed.capabilities.JellyfishCapabilityImpl;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class UnleashedUtil
{
	public static void tickDash(LivingEntity entity)
	{
		IDashCapability cap = entity.getCapability(DashCapabilityImpl.DASH).orElse(new DashCapabilityImpl());
		cap.tick(entity);
	}
	
	public static void tickJellyfish(Player entity)
	{
		IJellyfishCapability cap = entity.getCapability(JellyfishCapabilityImpl.JELLYFISH).orElse(new JellyfishCapabilityImpl());
		cap.tick(entity);
	}
	
	public static Optional<UUID> getJellyfishUUID(Player entity)
	{
		IJellyfishCapability cap = entity.getCapability(JellyfishCapabilityImpl.JELLYFISH).orElse(new JellyfishCapabilityImpl());
		return cap.getJellyfishUUID();
	}
	
	public static void setDashTick(LivingEntity entity, int tick)
	{
		IDashCapability cap = entity.getCapability(DashCapabilityImpl.DASH).orElse(new DashCapabilityImpl());
		cap.setDashTick(tick);
	}
	
	public static int getDashTick(LivingEntity entity)
	{
		IDashCapability cap = entity.getCapability(DashCapabilityImpl.DASH).orElse(new DashCapabilityImpl());
		return cap.getDashTick();
	}
	
	public static boolean isDash(LivingEntity entity)
	{
		return getDashTick(entity) > 0;
	}
}
