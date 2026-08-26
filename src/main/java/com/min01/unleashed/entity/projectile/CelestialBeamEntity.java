package com.min01.unleashed.entity.projectile;

import com.min01.unleashed.api.util.Laser;
import com.min01.unleashed.api.util.Laser.LaserHitResult;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class CelestialBeamEntity extends GenericBeamEntity<CelestialJellyfishEntity>
{
	public CelestialBeamEntity(EntityType<?> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	public void tick() 
	{
		super.tick();
		LaserHitResult laserHit = Laser.raytrace(this.level, this.position(), this.calculateEndPos(30), 1.0F, t -> t != this.getOwner() && this.getOwner() != null && !t.isAlliedTo(this.getOwner()), true, this.getOwner());
		this.collidePos = laserHit.collidePos;
		this.direction = laserHit.blockHit.getDirection();
		laserHit.entities.forEach(t -> 
		{
			t.hurt(this.damageSources().indirectMagic(this, this.getOwner()), this.getDamage());
		});
		if(this.getOwner() == null || !this.getOwner().isAlive())
		{
			this.discard();
		}
	}
}
