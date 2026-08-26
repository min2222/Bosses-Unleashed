package com.min01.unleashed.network;

import java.util.function.Supplier;

import com.min01.unleashed.blockentity.EmberAltarBlockEntity;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

public class UpdateAltarItemPacket 
{
	public final ItemStack stack;
	public final BlockPos pos;

	public UpdateAltarItemPacket(ItemStack stack, BlockPos pos) 
	{
		this.stack = stack;
		this.pos = pos;
	}

	public static UpdateAltarItemPacket read(FriendlyByteBuf buf)
	{
		return new UpdateAltarItemPacket(buf.readItem(), buf.readBlockPos());
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeItem(this.stack);
		buf.writeBlockPos(this.pos);
	}

	public static boolean handle(UpdateAltarItemPacket message, Supplier<NetworkEvent.Context> supplier)
	{
		UnleashedUtil.handlePacket(supplier, LogicalSide.CLIENT, ctx ->
		{
			UnleashedUtil.getClientLevel(level -> 
			{
				if(level.getBlockEntity(message.pos) instanceof EmberAltarBlockEntity altar)
				{
					altar.setItem(message.stack);
				}
			});
		});
		return true;
	}
}
