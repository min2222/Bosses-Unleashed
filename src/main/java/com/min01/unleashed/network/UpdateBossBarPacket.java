package com.min01.unleashed.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.min01.unleashed.api.client.ModdedBossBar;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

public class UpdateBossBarPacket 
{
    private final UUID bossBarId;
    private final ResourceLocation entityName;
    private final boolean remove;
	
	public UpdateBossBarPacket(UUID bossBarId, ResourceLocation entityName, boolean remove) 
	{
		this.bossBarId = bossBarId;
		this.entityName = entityName;
		this.remove = remove;
	}

	public static UpdateBossBarPacket read(FriendlyByteBuf buf)
	{
		return new UpdateBossBarPacket(buf.readUUID(), buf.readResourceLocation(), buf.readBoolean());
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(this.bossBarId);
		buf.writeResourceLocation(this.entityName);
		buf.writeBoolean(this.remove);
	}
	
	public static boolean handle(UpdateBossBarPacket message, Supplier<NetworkEvent.Context> supplier) 
	{
		UnleashedUtil.handlePacket(supplier, LogicalSide.CLIENT, ctx ->
		{
			ModdedBossBar.addBoss(message.bossBarId, message.entityName, message.remove);
		});
		return true;
	}
}
