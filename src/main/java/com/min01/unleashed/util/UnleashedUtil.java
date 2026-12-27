package com.min01.unleashed.util;

import java.util.Optional;
import java.util.UUID;

import com.min01.unleashed.capabilities.IDashCapability;
import com.min01.unleashed.capabilities.IJellyfishCapability;
import com.min01.unleashed.capabilities.UnleashedCapabilities;

import net.minecraft.world.entity.LivingEntity;

public class UnleashedUtil
{
	public static void tickJellyfish(LivingEntity entity)
	{
		entity.getCapability(UnleashedCapabilities.JELLYFISH).ifPresent(cap -> 
		{
			cap.tick();
		});
	}
	
	public static Optional<UUID> getJellyfishUUID(LivingEntity entity)
	{
		return entity.getCapability(UnleashedCapabilities.JELLYFISH).map(IJellyfishCapability::getJellyfishUUID).orElse(Optional.empty());
	}
	
	public static void setDashTick(LivingEntity entity, int tick)
	{
		entity.getCapability(UnleashedCapabilities.DASH).ifPresent(cap -> 
		{
			cap.setDashTick(tick);
		});
	}
	
	public static int getDashTick(LivingEntity entity)
	{
		return entity.getCapability(UnleashedCapabilities.DASH).map(IDashCapability::getDashTick).orElse(0);
	}
	
	public static boolean isDash(LivingEntity entity)
	{
		return getDashTick(entity) > 0;
	}
}
