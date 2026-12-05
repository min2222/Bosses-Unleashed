package com.min01.unleashed.api.entity.ownable;

import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import com.min01.unleashed.api.entity.animatable.AbstractAnimatableCreature;
import com.min01.unleashed.api.util.CommonUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public abstract class AbstractOwnableCreature<T extends Entity> extends AbstractAnimatableCreature
{
	private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(AbstractOwnableCreature.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ANIMATION_TICK = SynchedEntityData.defineId(AbstractOwnableCreature.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(AbstractOwnableCreature.class, EntityDataSerializers.OPTIONAL_UUID);
	
	public AbstractOwnableCreature(EntityType<? extends PathfinderMob> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	protected void defineSynchedData()
	{
		super.defineSynchedData();
		this.entityData.define(ANIMATION_STATE, 0);
		this.entityData.define(ANIMATION_TICK, 0);
		this.entityData.define(OWNER_UUID, Optional.empty());
	}
	
	@Override
	public void readAdditionalSaveData(CompoundTag pCompound) 
	{
		super.readAdditionalSaveData(pCompound);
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
		super.addAdditionalSaveData(pCompound);
    	pCompound.putInt("AnimationTick", this.getAnimationTick());
    	pCompound.putInt("AnimationState", this.getAnimationState());
		Optional<UUID> optional = this.entityData.get(OWNER_UUID);
		if(optional.isPresent())
		{
			pCompound.putUUID("Owner", optional.get());
		}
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