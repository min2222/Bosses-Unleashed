package com.min01.unleashed.entity.projectile;

import java.util.List;

import com.min01.unleashed.misc.UnleashedTags;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class ArcanaOrbEntity extends GenericOrbEntity
{
	public ArcanaOrbEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	protected void onHit(HitResult pResult) 
	{
		super.onHit(pResult);
		this.explode();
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
			/*for(int i = 0; i < 30; i++)
			{
				double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				
				double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				double motionZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				
				this.level.addAlwaysVisibleParticle(UnleashedParticles.ARCANA_FLAME.get(), this.getX() + offsetX, this.getY() + 0.5F, this.getZ() + offsetZ, motionX, 0.0F, motionZ);
			}*/
		}
	}
	
	public void explode()
	{
		this.playSound(SoundEvents.GENERIC_EXPLODE);
		this.playSound(SoundEvents.FIRECHARGE_USE);
		List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(this.getSize() / 2.0F), this::canExplode);
		list.forEach(t ->
		{
			t.hurt(this.damageSources().indirectMagic(this, this.getOwner()), this.getDamage());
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
}