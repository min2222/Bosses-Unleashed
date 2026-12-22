package com.min01.unleashed.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.capabilities.PlayerAnimationCapabilityImpl;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

public class UpdatePlayerAnimationPacket 
{
	private final UUID entityUUID;
	private final int animationState;
	private final int animationTick;

	public UpdatePlayerAnimationPacket(UUID entityUUID, int animationState, int animationTick) 
	{
		this.entityUUID = entityUUID;
		this.animationState = animationState;
		this.animationTick = animationTick;
	}

	public static UpdatePlayerAnimationPacket read(FriendlyByteBuf buf)
	{
		return new UpdatePlayerAnimationPacket(buf.readUUID(), buf.readInt(), buf.readInt());
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		buf.writeInt(this.animationState);
		buf.writeInt(this.animationTick);
	}

	public static boolean handle(UpdatePlayerAnimationPacket message, Supplier<NetworkEvent.Context> supplier)
	{
		CommonUtil.handlePacket(supplier, LogicalSide.CLIENT, ctx -> 
		{
			CommonUtil.getClientLevel(level -> 
			{
				Entity entity = CommonUtil.getEntityByUUID(level, message.entityUUID);
				if(entity instanceof Player player)
				{
					player.getCapability(PlayerAnimationCapabilityImpl.PLAYER_ANIMATION).ifPresent(t -> 
					{
						t.setAnimationState(message.animationState);
						t.setAnimationTick(message.animationTick);
					});
				}
			});
		});
		return true;
	}
}