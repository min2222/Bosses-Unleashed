package com.min01.unleashed.capabilities;

import java.util.Optional;
import java.util.UUID;

import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.MiniJellyfishEntity;
import com.min01.unleashed.misc.UnleashedArmorMaterials;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateJellyfishCapabilityPacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

public class JellyfishCapabilityImpl implements IJellyfishCapability
{
	private LivingEntity entity;
	private Optional<UUID> uuid = Optional.empty();
	
	@Override
	public void setEntity(LivingEntity entity)
	{
		this.entity = entity;
	}
	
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

	@Override
	public void tick() 
	{
		if(this.uuid.isPresent())
		{
			Entity entity = CommonUtil.getEntityByUUID(this.entity.level, this.uuid.get());
			if(entity == null || !entity.isAlive())
			{
				this.setJellyfishUUID(Optional.empty());
			}
		}
		else if(CommonUtil.isArmorFullset(this.entity, t -> t.getMaterial() == UnleashedArmorMaterials.CELESTIAL_JELLYFISH))
		{
			float yRot = this.entity.getRandom().nextFloat() * 360.0F;
			Vec3 lookPos = CommonUtil.getViewVector(this.entity.getEyePosition(), 0.0F, yRot, 2.5F);
			MiniJellyfishEntity jellyfish = new MiniJellyfishEntity(UnleashedEntities.MINI_JELLYFISH.get(), this.entity.level);
			jellyfish.setPos(lookPos);
			jellyfish.setOwner(this.entity);
			this.entity.level.addFreshEntity(jellyfish);
			this.setJellyfishUUID(Optional.of(jellyfish.getUUID()));
		}
	}
	
	@Override
	public void setJellyfishUUID(Optional<UUID> optional) 
	{
		this.uuid = optional;
		this.sendUpdatePacket();
	}
	
	@Override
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