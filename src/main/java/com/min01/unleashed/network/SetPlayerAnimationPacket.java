package com.min01.unleashed.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.api.util.CommonUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

public class SetPlayerAnimationPacket 
{
	private final UUID entityUUID;
    private final ItemStack stack;

	public SetPlayerAnimationPacket(UUID entityUUID, ItemStack stack) 
	{
		this.entityUUID = entityUUID;
		this.stack = stack;
	}

	public static SetPlayerAnimationPacket read(FriendlyByteBuf buf)
	{
		return new SetPlayerAnimationPacket(buf.readUUID(), buf.readItem());
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		buf.writeItem(this.stack);
	}

	public static boolean handle(SetPlayerAnimationPacket message, Supplier<NetworkEvent.Context> supplier)
	{
		CommonUtil.handlePacket(supplier, LogicalSide.CLIENT, ctx -> 
		{
			CommonUtil.getClientLevel(level -> 
			{
				Entity entity = CommonUtil.getEntityByUUID(level, message.entityUUID);
				PlayerAnimation.setAnimation(entity, message.stack);
			});
		});
		return true;
	}
}