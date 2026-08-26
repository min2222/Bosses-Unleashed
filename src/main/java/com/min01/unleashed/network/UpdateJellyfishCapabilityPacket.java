package com.min01.unleashed.network;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import com.min01.unleashed.capabilities.IJellyfishCapability;
import com.min01.unleashed.capabilities.JellyfishCapabilityImpl;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

public class UpdateJellyfishCapabilityPacket 
{
	private final UUID entityUUID;
	private final Optional<UUID> jellyfishUUID;
	
	public UpdateJellyfishCapabilityPacket(UUID entityUUID, Optional<UUID> jellyfishUUID) 
	{
		this.entityUUID = entityUUID;
		this.jellyfishUUID = jellyfishUUID;
	}

	public static UpdateJellyfishCapabilityPacket read(FriendlyByteBuf buf)
	{
		return new UpdateJellyfishCapabilityPacket(buf.readUUID(), buf.readOptional(FriendlyByteBuf::readUUID));
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		buf.writeOptional(this.jellyfishUUID, FriendlyByteBuf::writeUUID);
	}
	
	public static boolean handle(UpdateJellyfishCapabilityPacket message, Supplier<NetworkEvent.Context> supplier) 
	{
		UnleashedUtil.handlePacket(supplier, LogicalSide.CLIENT, ctx ->
		{
			UnleashedUtil.getClientLevel(level -> 
			{
				Entity entity = UnleashedUtil.getEntityByUUID(level, message.entityUUID);
				IJellyfishCapability cap = entity.getCapability(JellyfishCapabilityImpl.JELLYFISH).orElse(new JellyfishCapabilityImpl());
				cap.setJellyfishUUID(message.jellyfishUUID);
			});
		});
		return true;
	}
}
