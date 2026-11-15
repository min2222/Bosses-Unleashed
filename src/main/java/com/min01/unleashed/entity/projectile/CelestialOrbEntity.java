package com.min01.unleashed.entity.projectile;

import java.util.List;

import com.min01.unleashed.api.client.TrailEffect;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.particle.UnleashedParticles;
import com.min01.unleashed.util.UnleashedUtil;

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
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class CelestialOrbEntity extends GenericOrbEntity
{
    public final TrailEffect trail = new TrailEffect(0.4F, 3.0F);
	private static final EntityDataAccessor<Boolean> IS_REWIND = SynchedEntityData.defineId(CelestialOrbEntity.class, EntityDataSerializers.BOOLEAN);
	
	public CelestialOrbEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
		this.setNoGravity(true);
		this.noCulling = true;
	}

	@Override
	protected void defineSynchedData() 
	{
		super.defineSynchedData();
		this.entityData.define(IS_REWIND, false);
	}
	
	@Override
	public boolean shouldRenderAtSqrDistance(double pDistance) 
	{
		return true;
	}
	
	@Override
	protected void onHitEntity(EntityHitResult pResult) 
	{
		super.onHitEntity(pResult);
		if(this.canExplode(pResult.getEntity()))
		{
			this.explode();
		}
	}
	
	@Override
	public void tick() 
	{
		super.tick();
		if(this.level.isClientSide)
		{
            Vec3 oldPos = new Vec3(this.xOld, this.yOld + (this.getBbHeight() / 2), this.zOld);
            this.trail.update(oldPos);
		}
		if(this.getOwner() instanceof CelestialJellyfishEntity jellyfish)
		{
			int type = jellyfish.getSkillType();
			int tick = jellyfish.getAnimationTick();
			float dist = UnleashedUtil.horizontalDistanceTo(this, jellyfish);
			if(jellyfish.getPhase() == 1 && jellyfish.isAnimationPlaying(1))
			{
				this.setDeltaMovement(this.getDeltaMovement().scale(1.05F));
				if(dist <= 3.5F)
				{
					this.discard();
				}
			}
			else
			{
				if(type == 0)
				{
					if(this.isRewind())
					{
						this.setDeltaMovement(this.getDeltaMovement().scale(1.05F));
						if(dist <= 3.5F)
						{
							this.discard();
						}
					}
					else if(tick <= 100)
					{
						this.setDeltaMovement(this.getDeltaMovement().scale(-(dist * 0.05F)).scale(0.1F));
						this.setRewind(true);
					}
					if(this.tickCount >= 300 || this.touchingUnloadedChunk())
					{
						this.discard();
					}
				}
				else if(type == 1)
				{
					this.explode();
				}
			}
		}
		else
		{
			this.explode();
		}
		if(this.getOwner() == null || this.getOwner().isRemoved())
		{
			this.discard();
		}
	}
	
	public void explode()
	{
		if(this.tickCount == 38)
		{
			this.playSound(SoundEvents.GENERIC_EXPLODE);
			this.level.broadcastEntityEvent(this, (byte) 99);
			if(this.level instanceof ServerLevel serverLevel)
			{
				serverLevel.sendParticles(UnleashedParticles.CELESTIAL_EXPLOSION.get(), this.getX(), this.getY() + 0.5F, this.getZ(), 1, 0.0F, 0.0F, 0.0F, 0.0F);
			}
		}
		if(this.tickCount >= 40)
		{
			List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(this.getSize() * 1.5F), this::canExplode);
			list.forEach(t ->
			{
				t.hurt(this.damageSources().indirectMagic(this, this.getOwner()), this.getDamage());
			});
			this.discard();
		}
	}
	
	public boolean canExplode(Entity entity)
	{
		if(this.getOwner() != null)
		{
			return entity != this.getOwner() && !entity.isAlliedTo(this.getOwner());
		}
		return true;
	}
	
	@Override
	protected void addAdditionalSaveData(CompoundTag pCompound)
	{
		super.addAdditionalSaveData(pCompound);
		pCompound.putBoolean("isRewind", this.isRewind());
	}
	
	@Override
	protected void readAdditionalSaveData(CompoundTag pCompound) 
	{
		super.readAdditionalSaveData(pCompound);
		this.setRewind(pCompound.getBoolean("isRewind"));
	}
	
	public void setRewind(boolean value)
	{
		this.entityData.set(IS_REWIND, value);
	}
	
	public boolean isRewind()
	{
		return this.entityData.get(IS_REWIND);
	}
}