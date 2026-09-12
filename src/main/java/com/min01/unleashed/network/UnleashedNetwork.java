package com.min01.unleashed.network;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;

public class UnleashedNetwork 
{
	public static final String PROTOCOL_VERSION = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, BossesUnleashed.MODID), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
	
	public static void registerMessages()
	{
		int id = 0;
		CHANNEL.registerMessage(id++, UpdateAltarItemPacket.class, UpdateAltarItemPacket::write, UpdateAltarItemPacket::read, UpdateAltarItemPacket::handle);
		CHANNEL.registerMessage(id++, UpdateDashCapabilityPacket.class, UpdateDashCapabilityPacket::write, UpdateDashCapabilityPacket::read, UpdateDashCapabilityPacket::handle);
		CHANNEL.registerMessage(id++, UpdateJellyfishCapabilityPacket.class, UpdateJellyfishCapabilityPacket::write, UpdateJellyfishCapabilityPacket::read, UpdateJellyfishCapabilityPacket::handle);
		CHANNEL.registerMessage(id++, UpdateBossBarPacket.class, UpdateBossBarPacket::write, UpdateBossBarPacket::read, UpdateBossBarPacket::handle);
		CHANNEL.registerMessage(id++, UpdateModelPartPosPacket.class, UpdateModelPartPosPacket::write, UpdateModelPartPosPacket::read, UpdateModelPartPosPacket::handle);
		CHANNEL.registerMessage(id++, UpdateStarfieldPacket.class, UpdateStarfieldPacket::write, UpdateStarfieldPacket::read, UpdateStarfieldPacket::handle);
	}
	
    public static <MSG> void sendToServer(MSG message) 
    {
    	CHANNEL.sendToServer(message);
    }
    
    public static <MSG> void sendToAll(MSG message)
    {
    	for(ServerPlayer player : ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayers()) 
    	{
    		sendToPlayer(message, player);
    	}
    }
    
    public static <MSG> void sendToPlayer(MSG msg, ServerPlayer player) 
    {
        CHANNEL.sendTo(msg, player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
    }
}
