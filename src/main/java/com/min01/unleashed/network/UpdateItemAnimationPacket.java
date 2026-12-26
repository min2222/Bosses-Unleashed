package com.min01.unleashed.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.min01.unleashed.api.animation.item.ItemAnimation;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.capabilities.ItemAnimationCapabilityImpl;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

public class UpdateItemAnimationPacket 
{
	private final UUID entityUUID;
    private final ItemStack stack;
    private final int animationState;
    private final int animationTick;

	public UpdateItemAnimationPacket(UUID entityUUID, ItemStack stack, int animationState, int animationTick) 
	{
		this.entityUUID = entityUUID;
		this.stack = stack;
		this.animationState = animationState;
		this.animationTick = animationTick;
	}

	public static UpdateItemAnimationPacket read(FriendlyByteBuf buf)
	{
		return new UpdateItemAnimationPacket(buf.readUUID(), buf.readItem(), buf.readInt(), buf.readInt());
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.entityUUID);
		buf.writeItem(this.stack);
		buf.writeInt(this.animationState);
		buf.writeInt(this.animationTick);
	}

	public static boolean handle(UpdateItemAnimationPacket message, Supplier<NetworkEvent.Context> supplier)
	{
		CommonUtil.handlePacket(supplier, LogicalSide.CLIENT, ctx -> 
		{
			CommonUtil.getClientLevel(level -> 
			{
				Entity entity = CommonUtil.getEntityByUUID(level, message.entityUUID);
				if(entity instanceof LivingEntity living) 
				{
					ItemStack stack = ItemAnimation.getItemStack(living, message.stack);
					if(!stack.isEmpty())
					{
					    stack.getCapability(ItemAnimationCapabilityImpl.ITEM_ANIMATION).ifPresent(t ->
					    {
					    	t.setAnimationState(message.animationState);
					    	t.setAnimationTick(message.animationTick);
					    });
					}
				}
			});
		});
		return true;
	}
}