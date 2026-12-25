package com.min01.unleashed.entity.projectile;

import java.util.List;

import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.api.entity.ownable.AbstractThrowableProjectile;
import com.min01.unleashed.api.particle.OverrideParticleOption;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.misc.UnleashedDamageTypes;
import com.min01.unleashed.particle.UnleashedParticles;
import com.min01.unleashed.tags.UnleashedEntityTypeTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class ArcanaFireballEntity extends AbstractThrowableProjectile
{
	private static final EntityDataAccessor<Boolean> SPAWN_PILLAR = SynchedEntityData.defineId(ArcanaFireballEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> FIRE_SECOND = SynchedEntityData.defineId(ArcanaFireballEntity.class, EntityDataSerializers.INT);
	
	public ArcanaFireballEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	protected void defineSynchedData()
	{
		super.defineSynchedData();
		this.entityData.define(SPAWN_PILLAR, true);
		this.entityData.define(FIRE_SECOND, 3);
	}
	
	@Override
	protected void onHit(HitResult pResult) 
	{
		super.onHit(pResult);
		this.explode(pResult);
	}
	
	@Override
	protected float getGravity()
	{
		return 0.01F;
	}
	
	@Override
	public void tick()
	{
		super.tick();
		if(this.level.isClientSide)
		{
			for(int i = 0; i < 15; i++)
			{
				double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
				double offsetY = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
				double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
				
				double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.2F;
				double motionY = (this.random.nextDouble() - this.random.nextDouble()) * 0.2F;
				double motionZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.2F;

				this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.ARCANA_FLAME.get()), this.getX() + offsetX, this.getY() + offsetY, this.getZ() + offsetZ, motionX, motionY, motionZ);
			}
		}
	}
	
	public void explode(HitResult pResult)
	{
		CameraShakeEntity.cameraShake(this.level, pResult.getLocation(), 10.0F, 0.07F, 0, 10);
		
		if(pResult instanceof EntityHitResult entityHit && !this.canHit(entityHit.getEntity()))
		{
			return;
		}
		
		if(this.spawnPillar())
		{
			Entity owner = this.getOwner();
			ArcanaFlamePillarEntity pillar = new ArcanaFlamePillarEntity(UnleashedEntities.ARCANA_FLAME_PILLAR.get(), this.level);
			pillar.setPos(pResult.getLocation());
			if(owner instanceof NoxEntity)
			{
				pillar.setDamage(UnleashedConfig.noxPillarDamage.get().floatValue());
				pillar.setMaxLifeTick(UnleashedConfig.noxPillarLifeTime.get());
				pillar.setFireSecond(UnleashedConfig.noxPillarFireDuration.get());
				pillar.setOwner(this.getOwner());
			}
			else if(owner instanceof Player)
			{
				pillar.setDamage(UnleashedConfig.cannonPillarDamage.get().floatValue());
				pillar.setMaxLifeTick(UnleashedConfig.cannonPillarLifeTime.get());
				pillar.setFireSecond(UnleashedConfig.cannonPillarFireDuration.get());
				pillar.setOwner(this.getOwner());
			}
			this.level.addFreshEntity(pillar);
		}
		
		if(this.level instanceof ServerLevel serverLevel)
		{
			for(int i = 0; i < 30; i++)
			{
				double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				
				double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				double motionZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				
				serverLevel.sendParticles(new OverrideParticleOption(UnleashedParticles.ARCANA_FLAME.get(), this.getX() + offsetX, this.getY() + 0.25F, this.getZ() + offsetZ, motionX, 0.0F, motionZ), this.getX(), this.getY(), this.getZ(), 1, 0.1F, 0.1F, 0.1F, 0.1F);
			}
		}

		List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(this.getScale() / 2.0F), this::canHit);
		list.forEach(t ->
		{
			if(t.hurt(UnleashedDamageTypes.arcanaFlame(this.level.registryAccess()), this.getDamage()))
			{
				t.setSecondsOnFire(this.getFireSecond());
			}
		});
		
		this.playSound(SoundEvents.GENERIC_EXPLODE);
		this.playSound(SoundEvents.FIRECHARGE_USE);
		this.discard();
	}
	
	@Override
	public boolean canHit(Entity entity)
	{
		Entity owner = this.getOwner();
		if(owner != null)
		{
			//cultist doesn't take damage from other cultist;
			if(entity.getType().is(UnleashedEntityTypeTags.NOX_CULTISTS) && owner.getType().is(UnleashedEntityTypeTags.NOX_CULTISTS))
			{
				return false;
			}
		}
		return super.canHit(entity);
	}
	
	@Override
	public void addAdditionalSaveData(CompoundTag pCompound)
	{
		super.addAdditionalSaveData(pCompound);
		pCompound.putBoolean("SpawnPillar", this.spawnPillar());
		pCompound.putInt("FireSecond", this.getFireSecond());
	}
	
	@Override
	public void readAdditionalSaveData(CompoundTag pCompound)
	{
		super.readAdditionalSaveData(pCompound);
		this.setSpawnPillar(pCompound.getBoolean("SpawnPillar"));
		this.setFireSecond(pCompound.getInt("FireSecond"));
	}
	
	public boolean spawnPillar()
	{
		return this.entityData.get(SPAWN_PILLAR);
	}
	
	public void setSpawnPillar(boolean value)
	{
		this.entityData.set(SPAWN_PILLAR, value);
	}
	
	public void setFireSecond(int second)
	{
		this.entityData.set(FIRE_SECOND, second);
	}
	
	public int getFireSecond()
	{
		return this.entityData.get(FIRE_SECOND);
	}
}