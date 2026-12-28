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

public class UpdateItemAnimationPacket 
{
	private final UUID entityUUID;
    private final ItemStack stack;
    
    private final int slot;
    private final int animationState;
    private final int animationTick;

	public UpdateItemAnimationPacket(UUID entityUUID, ItemStack stack, int slot, int animationState, int animationTick) 
	{
		this.entityUUID = entityUUID;
		this.stack = stack;
		this.slot = slot;
		this.animationState = animationState;
		this.animationTick = animationTick;
	}

	public static UpdateItemAnimationPacket read(FriendlyByteBuf buf)
	{
		return new UpdateItemAnimationPacket(buf.readUUID(), buf.readItem(), buf.readInt(), buf.readInt(), buf.readInt());
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		buf.writeItem(this.stack);
		buf.writeInt(this.slot);
		buf.writeInt(this.animationState);
		buf.writeInt(this.animationTick);
	}

	public static boolean handle(UpdateItemAnimationPacket message, Supplier<NetworkEvent.Context> supplier)
	{
		CommonUtil.handlePacket(supplier, ctx -> 
		{
			CommonUtil.getClientLevel(level -> 
			{
				Entity entity = CommonUtil.getEntityByUUID(level, message.entityUUID);
				if(entity instanceof LivingEntity living)
				{
					ItemStack stack = ItemAnimation.getItemStack(living, message.stack, message.slot);
					ItemAnimation.play(stack, message.animationState, message.animationTick);
				}
			});
		});
		return true;
	}
}