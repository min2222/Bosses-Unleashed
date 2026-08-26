package com.min01.unleashed.world;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class UnleashedSavedData extends SavedData
{
	public static final String NAME = "unleashed_data";
	
	private boolean isStarfield;
	private boolean isJellyfishSpawned;
	
	private final Map<UUID, RespawnData> respawnData = new HashMap<>();
	
    public static UnleashedSavedData get(Level level)
    {
        if(level instanceof ServerLevel serverLevel) 
        {
            DimensionDataStorage storage = serverLevel.getDataStorage();
            UnleashedSavedData data = storage.computeIfAbsent(UnleashedSavedData::load, UnleashedSavedData::new, NAME);
            return data;
        }
        return null;
    }

    public static UnleashedSavedData load(CompoundTag nbt) 
    {
    	UnleashedSavedData data = new UnleashedSavedData();
    	data.setStarfield(nbt.getBoolean("isStarfield"));
    	data.setJellyfishSpawned(nbt.getBoolean("isJellyfishSpawned"));
        ListTag list = nbt.getList("RespawnData", Tag.TAG_COMPOUND);
        for(int i = 0; i < list.size(); ++i) 
        {
        	CompoundTag tag = list.getCompound(i);
        	UUID uuid = tag.getUUID("UUID");
        	CompoundTag respawnData = tag.getCompound("RespawnData");
        	data.setRespawnData(uuid, RespawnData.read(respawnData));
        }
        return data;
    }
	
	@Override
	public CompoundTag save(CompoundTag nbt)
	{
		nbt.putBoolean("isStarfield", this.isStarfield);
		nbt.putBoolean("isJellyfishSpawned", this.isJellyfishSpawned);
		ListTag list = new ListTag();
    	for(Map.Entry<UUID, RespawnData> entry : this.respawnData.entrySet())
    	{
    		CompoundTag tag = new CompoundTag();
    		tag.putUUID("UUID", entry.getKey());
    		tag.put("RespawnData", entry.getValue().write());
    		list.add(tag);
    	}
    	nbt.put("RespawnData", list);
		return nbt;
	}
	
	public void setStarfield(boolean value)
	{
		this.isStarfield = value;
		this.setDirty();
	}
	
	public boolean isStarfield()
	{
		return this.isStarfield;
	}
	
	public void setJellyfishSpawned(boolean value)
	{
		this.isJellyfishSpawned = value;
		this.setDirty();
	}
	
	public boolean isJellyfishSpawned()
	{
		return this.isJellyfishSpawned;
	}

	public void setRespawnData(UUID uuid, BlockPos prevPos, BlockPos respawnPos, ResourceKey<Level> prevDimension, ResourceKey<Level> respawnDimension)
	{
		RespawnData data = new RespawnData(prevPos, respawnPos == null ? BlockPos.ZERO : respawnPos, prevDimension, respawnDimension);
		this.setRespawnData(uuid, data);
	}
	
	public void setRespawnData(UUID uuid, RespawnData data)
	{
		this.respawnData.putIfAbsent(uuid, data);
		this.setDirty();
	}
	
	public RespawnData getRespawnData(UUID uuid)
	{
		return this.respawnData.get(uuid);
	}
	
	public void removeRespawnData(UUID uuid)
	{
		this.respawnData.keySet().remove(uuid);
	}
	
	public static record RespawnData(BlockPos prevPos, BlockPos respawnPos, ResourceKey<Level> prevDimension, ResourceKey<Level> respawnDimension)
	{
		public CompoundTag write()
		{
    		CompoundTag tag = new CompoundTag();
			tag.put("PrevPos", NbtUtils.writeBlockPos(this.prevPos));
			tag.put("RespawnPos", NbtUtils.writeBlockPos(this.respawnPos));
			tag.putString("PrevDimension", this.prevDimension.location().toString());
			tag.putString("RespawnDimension", this.respawnDimension.location().toString());
			return tag;
		}
		
		public static RespawnData read(CompoundTag tag)
		{
			CompoundTag prevPos = tag.getCompound("PrevPos");
			CompoundTag respawnPos = tag.getCompound("RespawnPos");
			ResourceKey<Level> prevDimension = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(tag.getString("PrevDimension")));
			ResourceKey<Level> respawnDimension = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(tag.getString("RespawnDimension")));
			return new RespawnData(NbtUtils.readBlockPos(prevPos), NbtUtils.readBlockPos(respawnPos), prevDimension, respawnDimension);
		}
	}
}
