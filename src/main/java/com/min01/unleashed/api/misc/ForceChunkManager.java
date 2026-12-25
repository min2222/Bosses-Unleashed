package com.min01.unleashed.api.misc;

import com.min01.unleashed.BossesUnleashed;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BossesUnleashed.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForceChunkManager
{
	public static final Object2ObjectOpenHashMap<ChunkPos, ForceChunk> CHUNKS = new Object2ObjectOpenHashMap<>();
	
	public static record ForceChunk(Entity entity, ChunkPos chunkPos)
	{
	    public boolean isValid()
	    {
	        if(!this.entity.isAlive()) 
	        {
	            return false;
	        }
	        return this.chunkPos.equals(this.entity.chunkPosition());
	    }
	}

    @SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event)
	{
    	Phase phase = event.phase;
    	if(phase == Phase.END)
    	{
    		CHUNKS.values().removeIf(chunk -> 
    		{
    	        if(!chunk.isValid()) 
    	        {
    	            forceChunk(chunk.entity, chunk.chunkPos, false);
    	            return true;
    	        }
    	        return false;
    	    });
    	}
	}
	
	public static void addForceChunk(Entity entity)
	{
		addForceChunk(entity, entity.chunkPosition());
	}
	
	public static void addForceChunk(Entity entity, ChunkPos pos)
	{
		if(CHUNKS.containsKey(pos)) 
	    {
	        return;
	    }
		CHUNKS.put(pos, new ForceChunk(entity, pos));
		forceChunk(entity, pos, true);
	}
	
	public static void forceChunk(Entity entity, ChunkPos pos, boolean add)
	{
		if(entity.level instanceof ServerLevel serverLevel)
		{
			ForgeChunkManager.forceChunk(serverLevel, BossesUnleashed.MOD_ID, entity, pos.x, pos.z, add, true);
		}
	}

	//need to call ForgeChunkManager#setForcedChunkLoadingCallback in FMLCommonSetupEvent;
    public static void removeAllTickets(ServerLevel serverLevel, ForgeChunkManager.TicketHelper ticketHelper) 
    {
    	ticketHelper.getEntityTickets().keySet().forEach(ticketHelper::removeAllTickets);
    	ticketHelper.getBlockTickets().keySet().forEach(ticketHelper::removeAllTickets);
    }
}
