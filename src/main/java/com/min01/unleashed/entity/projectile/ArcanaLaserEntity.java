package com.min01.unleashed.entity.projectile;

import com.min01.unleashed.api.util.Laser;
import com.min01.unleashed.api.util.Laser.LaserHitResult;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.misc.UnleashedTags;
import com.min01.unleashed.particle.UnleashedParticles;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class ArcanaLaserEntity extends GenericBeamEntity<NoxEntity>
{
	public ArcanaLaserEntity(EntityType<?> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	public void tick() 
	{
		super.tick();
		LaserHitResult laserHit = Laser.raytrace(this.level, this.position(), this.calculateEndPos(50), 0.35F, this::canHurt, this.getOwner());
		this.collidePos = laserHit.collidePos;
		this.direction = laserHit.blockHit.getDirection();
		laserHit.entities.forEach(t -> 
		{
			t.hurt(this.damageSources().indirectMagic(this, this.getOwner()), this.getDamage());
		});
		if(this.getOwner() != null)
		{
			NoxEntity nox = this.getOwner();
			this.setPos(nox.modelPartPos.getPos("groin"));
			this.prevRotation.set(this.rotation);
			this.rotation.set(Math.toRadians(-nox.getXRot()), Math.toRadians(nox.yHeadRot + 90.0F));
			for(int i = 0; i < this.random.nextInt(20, 40); i++)
			{
				double x = this.random.nextGaussian() * 0.1D;
				double y = this.random.nextGaussian() * 0.1D;
				double z = this.random.nextGaussian() * 0.1D;
				this.level.addAlwaysVisibleParticle(UnleashedParticles.ARCANA_FLAME.get(), this.collidePos.x + x, this.collidePos.y + y, this.collidePos.z + z, x, y, z);
			}
			if(nox.isAnimationPlaying(9))
			{
				this.discard();
			}
		}
		if(this.getOwner() == null || !this.getOwner().isAlive())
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
}
