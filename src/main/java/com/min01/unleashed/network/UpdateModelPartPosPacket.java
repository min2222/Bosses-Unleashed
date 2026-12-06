package com.min01.unleashed.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.min01.unleashed.api.client.IModelPartPos;
import com.min01.unleashed.api.client.ModelPartPos;
import com.min01.unleashed.api.util.CommonUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

public class UpdateModelPartPosPacket 
{
	private final UUID entityUUID;
	private final String name;
	private final Vec3 pos;
	
	public UpdateModelPartPosPacket(UUID entityUUID, String name, Vec3 pos) 
	{
		this.entityUUID = entityUUID;
		this.name = name;
		this.pos = pos;
	}

	public static UpdateModelPartPosPacket read(FriendlyByteBuf buf)
	{
		return new UpdateModelPartPosPacket(buf.readUUID(), buf.readUtf(), CommonUtil.readVec3(buf));
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		buf.writeUtf(this.name);
		CommonUtil.writeVec3(buf, this.pos);
	}
	
	public static boolean handle(UpdateModelPartPosPacket message, Supplier<NetworkEvent.Context> supplier) 
	{
		CommonUtil.handlePacket(supplier, LogicalSide.SERVER, ctx ->
		{
			ServerPlayer sender = ctx.getSender();
			Entity entity = CommonUtil.getEntityByUUID(sender.level, message.entityUUID);
			if(entity instanceof IModelPartPos partPos)
			{
				ModelPartPos modelPartPos = partPos.getModelPartPos();
				modelPartPos.setPos(message.name, message.pos);
			}
		});
		return true;
	}
}
