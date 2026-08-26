package com.min01.unleashed.entity.projectile;

import org.joml.Vector2f;

import com.min01.unleashed.api.entity.AbstractOwnableEntity;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class GenericBeamEntity<T extends Entity> extends AbstractOwnableEntity<T>
{
	private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(GenericBeamEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(GenericBeamEntity.class, EntityDataSerializers.FLOAT);

	public final Vector2f prevRotation = new Vector2f();
	public final Vector2f rotation = new Vector2f();
	public Vec3 collidePos = Vec3.ZERO;
	public Direction direction = Direction.DOWN;
	
	public GenericBeamEntity(EntityType<?> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
		this.noCulling = true;
	}
	
	@Override
	protected void defineSynchedData() 
	{
		super.defineSynchedData();
		this.entityData.define(DAMAGE, 1.0F);
		this.entityData.define(SIZE, 1.0F);
	}
	
    @Override
    public boolean shouldRenderAtSqrDistance(double distance)
    {
        return true;
    }
	
	@Override
	public void addAdditionalSaveData(CompoundTag pCompound) 
	{
		super.addAdditionalSaveData(pCompound);
		pCompound.putFloat("Damage", this.getDamage());
		pCompound.putFloat("Size", this.getSize());
	}
	
	@Override
	public void readAdditionalSaveData(CompoundTag pCompound)
	{
		super.readAdditionalSaveData(pCompound);
		this.setDamage(pCompound.getFloat("Damage"));
		this.setSize(pCompound.getFloat("Size"));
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
	
    public Vec3 calculateEndPos(double radius)
    {
        return this.position().add(radius * Math.cos(this.rotation.y) * Math.cos(this.rotation.x), radius * Math.sin(this.rotation.x), radius * Math.sin(this.rotation.y) * Math.cos(this.rotation.x));
    }
}
