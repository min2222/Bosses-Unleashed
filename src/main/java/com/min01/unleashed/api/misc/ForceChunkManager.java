package com.min01.unleashed.api.misc;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.min01.unleashed.BossesUnleashed;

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
	public static final Set<ForceChunk> CHUNKS = new HashSet<>();
	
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
	    
	    public boolean remove()
	    {
	    	if(!this.isValid())
	    	{
	            forceChunk(this.entity, this.chunkPos, false);
		    	return true;
	    	}
	    	return false;
	    }
	    
	    @Override
	    public boolean equals(Object object)
	    {
	    	if(this == object)
	    	{
	    		return true;
	    	}
	    	if(!(object instanceof ForceChunk chunk))
	    	{
	    		return false;
	    	}
	    	return this.entity.equals(chunk.entity) && this.chunkPos.equals(chunk.chunkPos);
	    }
	    
	    @Override
	    public int hashCode()
	    {
	    	return Objects.hash(this.entity, this.chunkPos);
	    }
	}

    @SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event)
	{
    	Phase phase = event.phase;
    	if(phase == Phase.END)
    	{
    		CHUNKS.removeIf(ForceChunk::remove);
    	}
	}
	
	public static void addForceChunk(Entity entity)
	{
		addForceChunk(entity, entity.chunkPosition());
	}
	
	public static void addForceChunk(Entity entity, ChunkPos pos)
	{
		if(CHUNKS.add(new ForceChunk(entity, pos)))
		{
			forceChunk(entity, pos, true);
		}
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
