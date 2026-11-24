package com.min01.unleashed.entity.projectile;

import java.util.List;

import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.misc.UnleashedDamageTypes;
import com.min01.unleashed.misc.UnleashedTags;
import com.min01.unleashed.particle.OverrideParticleOption;
import com.min01.unleashed.particle.UnleashedParticles;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class ArcanaFireballEntity extends GenericProjectileEntity
{
	private static final EntityDataAccessor<Boolean> SPAWN_PILLAR = SynchedEntityData.defineId(ArcanaFireballEntity.class, EntityDataSerializers.BOOLEAN);
	
	public ArcanaFireballEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	protected void defineSynchedData()
	{
		super.defineSynchedData();
		this.entityData.define(SPAWN_PILLAR, true);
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
	protected void addAdditionalSaveData(CompoundTag pCompound)
	{
		super.addAdditionalSaveData(pCompound);
		pCompound.putBoolean("SpawnPillar", this.spawnPillar());
	}
	
	@Override
	protected void readAdditionalSaveData(CompoundTag pCompound)
	{
		super.readAdditionalSaveData(pCompound);
		this.setSpawnPillar(pCompound.getBoolean("SpawnPillar"));
	}
	
	public void explode(HitResult pResult)
	{
		if(this.spawnPillar())
		{
			ArcanaFlamePillarEntity pillar = new ArcanaFlamePillarEntity(UnleashedEntities.ARCANA_FLAME_PILLAR.get(), this.level);
			pillar.setPos(pResult.getLocation());
			if(this.getOwner() != null)
			{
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
				
				serverLevel.sendParticles(new OverrideParticleOption(UnleashedParticles.ARCANA_FLAME.get(), this.getX() + offsetX, this.getY() + 0.1F, this.getZ() + offsetZ, motionX, 0.0F, motionZ), this.getX(), this.getY(), this.getZ(), 1, 0.1F, 0.1F, 0.1F, 0.1F);
			}
		}

		this.playSound(SoundEvents.GENERIC_EXPLODE);
		this.playSound(SoundEvents.FIRECHARGE_USE);
		List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(this.getSize() / 2.0F), this::canExplode);
		list.forEach(t ->
		{
			t.hurt(UnleashedDamageTypes.arcanaFlame(this.level.registryAccess()), this.getDamage());
		});
		this.discard();
	}
	
	public boolean canExplode(Entity entity)
	{
		boolean flag = !entity.getType().is(UnleashedTags.NOX_CULTISTS);
		if(this.getOwner() != null)
		{
			flag &= entity != this.getOwner() && !entity.isAlliedTo(this.getOwner());
		}
		return flag;
	}
	
	public boolean spawnPillar()
	{
		return this.entityData.get(SPAWN_PILLAR);
	}
	
	public void setSpawnPillar(boolean value)
	{
		this.entityData.set(SPAWN_PILLAR, value);
	}
}