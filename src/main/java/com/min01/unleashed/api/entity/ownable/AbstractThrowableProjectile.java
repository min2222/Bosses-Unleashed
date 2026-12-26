package com.min01.unleashed.api.entity.ownable;

import java.util.Optional;
import java.util.UUID;

import com.min01.unleashed.api.util.CommonUtil;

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

public abstract class AbstractThrowableProjectile extends ThrowableProjectile
{
	private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(AbstractThrowableProjectile.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ANIMATION_TICK = SynchedEntityData.defineId(AbstractThrowableProjectile.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(AbstractThrowableProjectile.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(AbstractThrowableProjectile.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(AbstractThrowableProjectile.class, EntityDataSerializers.OPTIONAL_UUID);
	
	public AbstractThrowableProjectile(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	protected void defineSynchedData() 
	{
		this.entityData.define(ANIMATION_STATE, 0);
		this.entityData.define(ANIMATION_TICK, 0);
		this.entityData.define(DAMAGE, 1.0F);
		this.entityData.define(SCALE, 1.0F);
		this.entityData.define(OWNER_UUID, Optional.empty());
	}
	
	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> pKey)
	{
		super.onSyncedDataUpdated(pKey);
		if(SCALE.equals(pKey))
		{
			this.refreshDimensions();
		}
	}
	
	public boolean canHit(Entity entity)
	{
		Entity owner = this.getOwner();
		if(owner != null)
		{
			//owner -> other;
			if(owner.isAlliedTo(entity) || entity == owner)
			{
				return false;
			}
		}
		return true;
	}
	
	@Override
	public EntityDimensions getDimensions(Pose pPose)
	{
		return super.getDimensions(pPose).scale(this.getScale());
	}
	
	@Override
	public boolean displayFireAnimation() 
	{
		return false;
	}
	
	//override for client side;
	@Override
	public void setOwner(Entity pOwner)
	{
		UUID uuid = null;
		if(pOwner != null)
		{
			uuid = pOwner.getUUID();
		}
		this.entityData.set(OWNER_UUID, Optional.ofNullable(uuid));
	}

	//override for client side;
	@Override
	public Entity getOwner()
	{
		Optional<UUID> optional = this.entityData.get(OWNER_UUID);
		if(optional.isPresent()) 
		{
			return CommonUtil.getEntityByUUID(this.level, optional.get());
		}
		return null;
	}
	
    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) 
    {
    	super.addAdditionalSaveData(pCompound);
    	pCompound.putInt("AnimationTick", this.getAnimationTick());
    	pCompound.putInt("AnimationState", this.getAnimationState());
		pCompound.putFloat("Damage", this.getDamage());
		pCompound.putFloat("Scale", this.getScale());
		Optional<UUID> optional = this.entityData.get(OWNER_UUID);
		if(optional.isPresent())
		{
			pCompound.putUUID("Owner", optional.get());
		}
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) 
    {
    	super.readAdditionalSaveData(pCompound);
    	this.setAnimationTick(pCompound.getInt("AnimationTick"));
    	this.setAnimationState(pCompound.getInt("AnimationState"));
		if(pCompound.contains("Damage"))
		{
			this.setDamage(pCompound.getFloat("Damage"));
		}
    	//getFloat return 0 if not contains;
		if(pCompound.contains("Scale"))
		{
			this.setScale(pCompound.getFloat("Scale"));
		}
		if(pCompound.hasUUID("Owner")) 
		{
			this.entityData.set(OWNER_UUID, Optional.of(pCompound.getUUID("Owner")));
		}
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
	
	public void setDamage(float damage)
	{
		this.entityData.set(DAMAGE, damage);
	}
	
	public float getDamage()
	{
		return this.entityData.get(DAMAGE);
	}
	
	public void setScale(float scale)
	{
		this.entityData.set(SCALE, scale);
	}
	
	public float getScale()
	{
		return this.entityData.get(SCALE);
	}
}
