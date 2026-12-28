package com.min01.unleashed.capabilities;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateDashCapabilityPacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.network.PacketDistributor;

@AutoRegisterCapability
public class DashCapability implements INBTSerializable<CompoundTag>
{
	public static final ResourceLocation ID = BossesUnleashed.location("dash");
	
	private int dashTick;
	private LivingEntity entity;
	
	@Override
	public CompoundTag serializeNBT() 
	{
		CompoundTag nbt = new CompoundTag();
		nbt.putInt("DashTick", this.dashTick);
		return nbt;
	}

	@Override
	public void deserializeNBT(CompoundTag nbt)
	{
		this.dashTick = nbt.getInt("DashTick");
	}
	
	public void setEntity(LivingEntity entity)
	{
		this.entity = entity;
	}

	public void setDashTick(int tick) 
	{
		this.dashTick = tick;
		this.sendUpdatePacket();
	}

	public int getDashTick() 
	{
		return this.dashTick;
	}
	
	private void sendUpdatePacket()
	{
		if(!this.entity.level.isClientSide)
		{
			UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> this.entity), new UpdateDashCapabilityPacket(this.entity.getUUID(), this.dashTick));
		}
	}
}
