package com.min01.unleashed.capabilities;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateDashCapabilityPacket;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.network.PacketDistributor;

public class DashCapabilityImpl implements IDashCapability
{
	public static final Capability<IDashCapability> DASH = CapabilityManager.get(new CapabilityToken<>() {});
	
	private int dashTick;
	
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
	public void tick(Entity entity) 
	{
		int prevTick = this.dashTick;
		this.dashTick--;
		if(this.dashTick != prevTick || entity.tickCount <= 4)
		{
			if(!entity.level.isClientSide)
			{
				UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), new UpdateDashCapabilityPacket(entity.getUUID(), this.dashTick));
			}
		}
	}

	@Override
	public void setDashTick(int tick) 
	{
		this.dashTick = tick;
	}

	@Override
	public int getDashTick() 
	{
		return this.dashTick;
	}
	
	@Override
	public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) 
	{
		return DASH.orEmpty(cap, LazyOptional.of(() -> this));
	}
}
