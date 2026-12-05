package com.min01.unleashed.api.entity.ownable;

import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import com.min01.unleashed.api.util.CommonUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

public abstract class AbstractOwnableEntity<T extends Entity> extends Entity
{
	private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(AbstractOwnableEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ANIMATION_TICK = SynchedEntityData.defineId(AbstractOwnableEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(AbstractOwnableEntity.class, EntityDataSerializers.OPTIONAL_UUID);
	
	public AbstractOwnableEntity(EntityType<?> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	protected void defineSynchedData()
	{
		this.entityData.define(ANIMATION_STATE, 0);
		this.entityData.define(ANIMATION_TICK, 0);
		this.entityData.define(OWNER_UUID, Optional.empty());
	}
	
	@Override
	public void readAdditionalSaveData(CompoundTag pCompound) 
	{
    	this.setAnimationTick(pCompound.getInt("AnimationTick"));
    	this.setAnimationState(pCompound.getInt("AnimationState"));
		if(pCompound.hasUUID("Owner")) 
		{
			this.entityData.set(OWNER_UUID, Optional.of(pCompound.getUUID("Owner")));
		}
	}
	
	@Override
	public void addAdditionalSaveData(CompoundTag pCompound) 
	{
    	pCompound.putInt("AnimationTick", this.getAnimationTick());
    	pCompound.putInt("AnimationState", this.getAnimationState());
		Optional<UUID> optional = this.entityData.get(OWNER_UUID);
		if(optional.isPresent())
		{
			pCompound.putUUID("Owner", optional.get());
		}
	}
	
	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket()
	{
		return NetworkHooks.getEntitySpawningPacket(this);
	}
	
	public void setOwner(T owner)
	{
		UUID uuid = null;
		if(owner != null)
		{
			uuid = owner.getUUID();
		}
		this.entityData.set(OWNER_UUID, Optional.ofNullable(uuid));
	}
	
	@SuppressWarnings("unchecked")
	@Nullable
	public T getOwner() 
	{
		Optional<UUID> optional = this.entityData.get(OWNER_UUID);
		if(optional.isPresent()) 
		{
			return (T) CommonUtil.getEntityByUUID(this.level, optional.get());
		}
		return null;
	}
	
	public void setAnimationState(int state)
	{
		this.entityData.set(ANIMATION_STATE, state);
	}
	
	public int getAnimationState()
	{
		return this.entityData.get(ANIMATION_STATE);
	}
	
	public void setAnimationTick(int tick) 
	{
		this.entityData.set(ANIMATION_TICK, tick);
	}
	
	public int getAnimationTick() 
	{
		return this.entityData.get(ANIMATION_TICK);
	}
}