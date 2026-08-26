package com.min01.unleashed.entity.projectile;

import java.util.Optional;
import java.util.UUID;

import com.min01.unleashed.entity.ITrail;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;

public class GenericOrbEntity extends ThrowableProjectile implements ITrail
{
	private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(GenericOrbEntity.class, EntityDataSerializers.OPTIONAL_UUID);
	private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(GenericOrbEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(GenericOrbEntity.class, EntityDataSerializers.FLOAT);
	
	public GenericOrbEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
	}

	@Override
	protected void defineSynchedData() 
	{
		this.entityData.define(OWNER_UUID, Optional.empty());
		this.entityData.define(DAMAGE, 1.0F);
		this.entityData.define(SIZE, 1.0F);
	}
	
	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> pKey)
	{
		if(SIZE.equals(pKey))
		{
			this.refreshDimensions();
		}
		super.onSyncedDataUpdated(pKey);
	}
	
	@Override
	public EntityDimensions getDimensions(Pose pPose)
	{
		return super.getDimensions(pPose).scale(this.getSize());
	}
	
	@Override
	public boolean displayFireAnimation() 
	{
		return false;
	}
	
	@Override
	public boolean isInWater() 
	{
		return false;
	}
	
	@Override
	protected void addAdditionalSaveData(CompoundTag pCompound)
	{
		super.addAdditionalSaveData(pCompound);
		if(this.entityData.get(OWNER_UUID).isPresent())
		{
			pCompound.putUUID("Owner", this.entityData.get(OWNER_UUID).get());
		}
		pCompound.putFloat("Damage", this.getDamage());
		pCompound.putFloat("Size", this.getSize());
	}
	
	@Override
	protected void readAdditionalSaveData(CompoundTag pCompound) 
	{
		super.readAdditionalSaveData(pCompound);
		if(pCompound.hasUUID("Owner")) 
		{
			this.entityData.set(OWNER_UUID, Optional.of(pCompound.getUUID("Owner")));
		}
		if(pCompound.contains("Damage"))
		{
			this.setDamage(pCompound.getFloat("Damage"));
		}
		if(pCompound.contains("Size"))
		{
			this.setSize(pCompound.getFloat("Size"));
		}
	}
	
	@Override
	public void setOwner(Entity owner)
	{
		if(owner == null)
		{
			this.entityData.set(OWNER_UUID, Optional.empty());
		}
		else
		{
			this.entityData.set(OWNER_UUID, Optional.of(owner.getUUID()));
		}
	}
	
	@Override
	public Entity getOwner() 
	{
		if(this.entityData.get(OWNER_UUID).isPresent()) 
		{
			return UnleashedUtil.getEntityByUUID(this.level, this.entityData.get(OWNER_UUID).get());
		}
		return null;
	}
	
	public void setDamage(float damage)
	{
		this.entityData.set(DAMAGE, damage);
	}
	
	public float getDamage()
	{
		return this.entityData.get(DAMAGE);
	}
	
	public void setSize(float size)
	{
		this.entityData.set(SIZE, size);
	}
	
	public float getSize()
	{
		return this.entityData.get(SIZE);
	}
}