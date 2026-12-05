package com.min01.unleashed.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.capabilities.DashCapabilityImpl;
import com.min01.unleashed.capabilities.IDashCapability;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

public class UpdateDashCapabilityPacket 
{
	private final UUID entityUUID;
	private final int dashTick;
	
	public UpdateDashCapabilityPacket(UUID entityUUID, int dashTick) 
	{
		this.entityUUID = entityUUID;
		this.dashTick = dashTick;
	}

	public static UpdateDashCapabilityPacket read(FriendlyByteBuf buf)
	{
		return new UpdateDashCapabilityPacket(buf.readUUID(), buf.readInt());
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		buf.writeInt(this.dashTick);
	}
	
	public static boolean handle(UpdateDashCapabilityPacket message, Supplier<NetworkEvent.Context> supplier) 
	{
		CommonUtil.handlePacket(supplier, LogicalSide.CLIENT, ctx ->
		{
			CommonUtil.getClientLevel(level -> 
			{
				Entity entity = CommonUtil.getEntityByUUID(level, message.entityUUID);
				IDashCapability cap = entity.getCapability(DashCapabilityImpl.DASH).orElse(new DashCapabilityImpl());
				cap.setDashTick(message.dashTick);
			});
		});
		return true;
	}
}
