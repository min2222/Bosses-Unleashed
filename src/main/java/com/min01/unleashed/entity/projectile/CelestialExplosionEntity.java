package com.min01.unleashed.entity.projectile;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

public class CelestialExplosionEntity extends Entity
{
	public CelestialExplosionEntity(EntityType<?> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
		this.noCulling = true;
	}

	@Override
	protected void defineSynchedData() 
	{
		
	}
	
	@Override
	public void tick() 
	{
		super.tick();
		if(this.tickCount == 20)
		{
			List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(100.0F));
			list.forEach(t -> 
			{
				t.hurt(this.damageSources().magic(), 1000.0F);
			});
		}
		if(this.tickCount >= 30)
		{
			this.discard();
		}
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag pCompound)
	{
		
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag pCompound)
	{
		
	}
	
	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket()
	{
		return NetworkHooks.getEntitySpawningPacket(this);
	}
}
