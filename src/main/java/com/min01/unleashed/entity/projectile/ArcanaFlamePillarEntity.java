package com.min01.unleashed.entity.projectile;

import java.util.List;

import com.min01.unleashed.api.entity.AbstractOwnableEntity;
import com.min01.unleashed.misc.UnleashedDamageTypes;
import com.min01.unleashed.misc.UnleashedTags;
import com.min01.unleashed.particle.OverrideParticleOption;
import com.min01.unleashed.particle.UnleashedParticles;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class ArcanaFlamePillarEntity extends AbstractOwnableEntity<Entity>
{
	private static final EntityDataAccessor<Integer> MAX_LIFE_TICK = SynchedEntityData.defineId(ArcanaFlamePillarEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> FIRE_SECOND = SynchedEntityData.defineId(ArcanaFlamePillarEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(ArcanaFlamePillarEntity.class, EntityDataSerializers.FLOAT);
	
	public ArcanaFlamePillarEntity(EntityType<?> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	protected void defineSynchedData()
	{
		super.defineSynchedData();
		this.entityData.define(MAX_LIFE_TICK, 100);
		this.entityData.define(FIRE_SECOND, 3);
		this.entityData.define(DAMAGE, 2.0F);
	}
	
	@Override
	public void tick()
	{
		super.tick();
		if(this.level.isClientSide)
		{
			if(this.tickCount % 5 == 0)
			{
				for(int i = 0; i < 30; i++)
				{
					double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
					double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
					
					double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
					double motionZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
					
					this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.ARCANA_FLAME.get()), this.getX() + offsetX, this.getY() + 0.1F, this.getZ() + offsetZ, motionX, 0.0F, motionZ);
				}
			}
			for(int i = 0; i < 60; i++)
			{
				double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 0.5F;
				double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.5F;
				
				double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.05F;
				double motionY = this.random.nextDouble() * 0.5F;
				double motionZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.05F;
				this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.ARCANA_FLAME.get()), this.getX() + offsetX, this.getY(), this.getZ() + offsetZ, motionX, motionY, motionZ);
			}
		}
		if(this.getOwner() != null)
		{
			List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.25F), this::canHurt);
			list.forEach(t ->
			{
				if(t.hurt(UnleashedDamageTypes.arcanaFlame(this.level.registryAccess()), this.getDamage()))
				{
					t.setSecondsOnFire(this.getFireSecond());
				}
			});
		}
		if(this.getOwner() == null || !this.getOwner().isAlive())
		{
			this.discard();
		}
		if(this.tickCount >= this.getMaxLifeTick())
		{
			this.discard();
		}
	}
	
	public boolean canHurt(Entity entity)
	{
		boolean flag = !entity.getType().is(UnleashedTags.NOX_CULTISTS);
		if(this.getOwner() != null)
		{
			flag &= entity != this.getOwner() && !entity.isAlliedTo(this.getOwner());
		}
		return flag;
	}
	
	@Override
	public void readAdditionalSaveData(CompoundTag pCompound)
	{
		super.readAdditionalSaveData(pCompound);
		this.setMaxLifeTick(pCompound.getInt("MaxLifeTick"));
		this.setFireSecond(pCompound.getInt("FireSecond"));
		this.setDamage(pCompound.getFloat("Damage"));
	}
	
	@Override
	public void addAdditionalSaveData(CompoundTag pCompound)
	{
		super.addAdditionalSaveData(pCompound);
		pCompound.putInt("MaxLifeTick", this.getMaxLifeTick());
		pCompound.putInt("FireSecond", this.getFireSecond());
		pCompound.putFloat("Damage", this.getDamage());
	}
	
	public void setMaxLifeTick(int tick)
	{
		this.entityData.set(MAX_LIFE_TICK, tick);
	}
	
	public int getMaxLifeTick()
	{
		return this.entityData.get(MAX_LIFE_TICK);
	}
	
	public void setFireSecond(int second)
	{
		this.entityData.set(FIRE_SECOND, second);
	}
	
	public int getFireSecond()
	{
		return this.entityData.get(FIRE_SECOND);
	}
	
	public void setDamage(float damage)
	{
		this.entityData.set(DAMAGE, damage);
	}
	
	public float getDamage()
	{
		return this.entityData.get(DAMAGE);
	}
}