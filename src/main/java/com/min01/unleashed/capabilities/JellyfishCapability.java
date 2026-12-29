package com.min01.unleashed.capabilities;

import java.util.Optional;
import java.util.UUID;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateJellyfishCapabilityPacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.network.PacketDistributor;

@AutoRegisterCapability
public class JellyfishCapability implements INBTSerializable<CompoundTag>
{
	public static final ResourceLocation ID = BossesUnleashed.location("jellyfish");
	
	private Optional<UUID> uuid = Optional.empty();
	private LivingEntity entity;
	
	@Override
	public CompoundTag serializeNBT() 
	{
		CompoundTag nbt = new CompoundTag();
		if(this.uuid.isPresent())
		{
			nbt.putUUID("JellyfishUUID", this.uuid.get());
		}
		return nbt;
	}

	@Override
	public void deserializeNBT(CompoundTag nbt)
	{
		if(nbt.contains("JellyfishUUID"))
		{
			this.uuid = Optional.of(nbt.getUUID("JellyfishUUID"));
		}
	}
	
	public void setEntity(LivingEntity entity)
	{
		this.entity = entity;
	}
	
	public void setJellyfishUUID(Optional<UUID> optional) 
	{
		this.uuid = optional;
		this.sendUpdatePacket();
	}
	
	public Optional<UUID> getJellyfishUUID()
	{
		return this.uuid;
	}
	
	private void sendUpdatePacket()
	{
		if(!this.entity.level.isClientSide)
		{
			UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> this.entity), new UpdateJellyfishCapabilityPacket(this.entity.getUUID(), this.uuid));
		}
	}
}