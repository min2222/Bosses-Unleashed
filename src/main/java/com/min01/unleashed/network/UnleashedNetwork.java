package com.min01.unleashed.network;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class UnleashedNetwork 
{
	private static final String PROTOCOL_VERSION = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(BossesUnleashed.location("main"), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
	
	public static void registerMessages()
	{
		int id = 0;
		CHANNEL.registerMessage(id++, SetItemAnimationPacket.class, SetItemAnimationPacket::write, SetItemAnimationPacket::read, SetItemAnimationPacket::handle);
		CHANNEL.registerMessage(id++, SetPlayerAnimationPacket.class, SetPlayerAnimationPacket::write, SetPlayerAnimationPacket::read, SetPlayerAnimationPacket::handle);
		CHANNEL.registerMessage(id++, UpdateItemAnimationPacket.class, UpdateItemAnimationPacket::write, UpdateItemAnimationPacket::read, UpdateItemAnimationPacket::handle);
		CHANNEL.registerMessage(id++, UpdatePlayerAnimationPacket.class, UpdatePlayerAnimationPacket::write, UpdatePlayerAnimationPacket::read, UpdatePlayerAnimationPacket::handle);
		CHANNEL.registerMessage(id++, UpdateModelPartPosPacket.class, UpdateModelPartPosPacket::write, UpdateModelPartPosPacket::read, UpdateModelPartPosPacket::handle);
		CHANNEL.registerMessage(id++, UpdateDashCapabilityPacket.class, UpdateDashCapabilityPacket::write, UpdateDashCapabilityPacket::read, UpdateDashCapabilityPacket::handle);
		CHANNEL.registerMessage(id++, UpdateJellyfishCapabilityPacket.class, UpdateJellyfishCapabilityPacket::write, UpdateJellyfishCapabilityPacket::read, UpdateJellyfishCapabilityPacket::handle);
	}
	
    public static <MSG> void sendToServer(MSG message) 
    {
    	CHANNEL.sendToServer(message);
    }
    
    public static <MSG> void sendToAll(Level level, MSG message)
    {
    	if(level instanceof ServerLevel serverLevel)
    	{
        	for(ServerPlayer player : serverLevel.players()) 
        	{
        		sendToPlayer(message, player);
        	}
    	}
    }
    
    public static <MSG> void sendToPlayer(MSG msg, ServerPlayer player) 
    {
        CHANNEL.sendTo(msg, player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
    }
}
