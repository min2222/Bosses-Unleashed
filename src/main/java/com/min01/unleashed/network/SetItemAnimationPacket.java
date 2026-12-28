package com.min01.unleashed.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.min01.unleashed.api.animation.item.ItemAnimation;
import com.min01.unleashed.api.util.CommonUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public class SetItemAnimationPacket 
{
	private final UUID entityUUID;
    private final ItemStack stack;
    private final int slot;

	public SetItemAnimationPacket(UUID entityUUID, ItemStack stack, int slot) 
	{
		this.entityUUID = entityUUID;
		this.stack = stack;
		this.slot = slot;
	}

	public static SetItemAnimationPacket read(FriendlyByteBuf buf)
	{
		return new SetItemAnimationPacket(buf.readUUID(), buf.readItem(), buf.readInt());
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		buf.writeItem(this.stack);
		buf.writeInt(this.slot);
	}

	public static boolean handle(SetItemAnimationPacket message, Supplier<NetworkEvent.Context> supplier)
	{
		CommonUtil.handlePacket(supplier, ctx -> 
		{
			CommonUtil.getClientLevel(level -> 
			{
				Entity entity = CommonUtil.getEntityByUUID(level, message.entityUUID);
				if(entity instanceof LivingEntity living)
				{
					ItemStack stack = ItemAnimation.getItemStack(living, message.stack, message.slot);
					ItemAnimation.setAnimation(entity, stack, 0);
				}
			});
		});
		return true;
	}
}