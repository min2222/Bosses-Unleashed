package com.min01.unleashed.util;

import java.util.Optional;
import java.util.UUID;

import com.min01.unleashed.capabilities.DashCapability;
import com.min01.unleashed.capabilities.JellyfishCapability;
import com.min01.unleashed.capabilities.UnleashedCapabilities;

import net.minecraft.world.entity.LivingEntity;

public class UnleashedUtil
{
	public static void setJellyfishUUID(LivingEntity entity, Optional<UUID> optional)
	{
		entity.getCapability(UnleashedCapabilities.JELLYFISH).ifPresent(cap -> 
		{
			cap.setJellyfishUUID(optional);
		});
	}
	
	public static Optional<UUID> getJellyfishUUID(LivingEntity entity)
	{
		return entity.getCapability(UnleashedCapabilities.JELLYFISH).map(JellyfishCapability::getJellyfishUUID).orElse(Optional.empty());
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
		return entity.getCapability(UnleashedCapabilities.DASH).map(DashCapability::getDashTick).orElse(0);
	}
	
	public static boolean isDash(LivingEntity entity)
	{
		return getDashTick(entity) > 0;
	}
}
