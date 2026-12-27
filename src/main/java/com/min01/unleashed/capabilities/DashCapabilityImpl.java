package com.min01.unleashed.capabilities;

import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateDashCapabilityPacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.PacketDistributor;

public class DashCapabilityImpl implements IDashCapability
{
	private LivingEntity entity;
	private int dashTick;
	
	@Override
	public void setEntity(LivingEntity entity)
	{
		this.entity = entity;
	}
	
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

	@Override
	public void setDashTick(int tick) 
	{
		this.dashTick = tick;
		this.sendUpdatePacket();
	}

	@Override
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
