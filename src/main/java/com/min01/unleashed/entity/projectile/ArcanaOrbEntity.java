package com.min01.unleashed.entity.projectile;

import java.util.List;

import com.min01.unleashed.api.client.TrailEffect;
import com.min01.unleashed.misc.UnleashedTags;
import com.min01.unleashed.particle.UnleashedParticles;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ArcanaOrbEntity extends GenericOrbEntity
{
    public final TrailEffect trail = new TrailEffect(0.5F, 3.0F);
    
	public ArcanaOrbEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	protected float getGravity()
	{
		return 0.01F;
	}
	
	@Override
	protected void onHit(HitResult pResult) 
	{
		super.onHit(pResult);
		this.explode();
	}
	
    @Override
    public void tick() 
    {
    	super.tick();
		if(this.level.isClientSide)
		{
            Vec3 oldPos = new Vec3(this.xOld, this.yOld + (this.getBbHeight() / 2), this.zOld);
            this.trail.update(oldPos);
            this.trail.setWidth(this.getSize() * 0.5F);
		}
    }
	
	public void explode()
	{
		this.playSound(SoundEvents.GENERIC_EXPLODE);
		if(this.level instanceof ServerLevel serverLevel)
		{
			float size = this.getSize();
			for(int i = 0; i < this.random.nextInt(20, 40) * size; i++)
			{
				double x = this.random.nextGaussian() * 0.05D * size;
				double y = this.random.nextGaussian() * 0.05D * size;
				double z = this.random.nextGaussian() * 0.05D * size;
				serverLevel.sendParticles(UnleashedParticles.ARCANA_FLAME.get(), this.getX() + x, this.getY() + y, this.getZ() + z, 1, x, y, z, 0.1);
			}
		}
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