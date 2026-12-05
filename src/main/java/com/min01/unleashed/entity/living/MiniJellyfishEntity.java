package com.min01.unleashed.entity.living;

import java.util.Optional;
import java.util.UUID;

import com.min01.unleashed.api.entity.ownable.AbstractOwnableCreature;
import com.min01.unleashed.api.util.CombatUtil;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.ai.goal.MiniJellyfishDashGoal;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.misc.UnleashedArmorMaterials;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class MiniJellyfishEntity extends AbstractOwnableCreature<Player>
{
	public final AnimationState swimAnimationState = new AnimationState();
	
	public MiniJellyfishEntity(EntityType<? extends PathfinderMob> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
		this.moveControl = new FlyingMoveControl(this, 20, true);
		this.noPhysics = true;
	}
	
    public static AttributeSupplier.Builder createAttributes()
    {
        return Mob.createMobAttributes()
        		.add(Attributes.MAX_HEALTH, 15.0F)
        		.add(Attributes.KNOCKBACK_RESISTANCE, 1.0F)
    			.add(Attributes.MOVEMENT_SPEED, 0.2F)
    			.add(Attributes.FLYING_SPEED, 0.2F);
    }
    
    @Override
    protected void registerGoals() 
    {
    	this.goalSelector.addGoal(0, new MiniJellyfishDashGoal(this));
    }
    
    @Override
    public void travel(Vec3 pTravelVector)
    {
    	if(this.isEffectiveAi())
    	{
    		this.moveRelative(1.0F, pTravelVector);
    		this.move(MoverType.SELF, this.getDeltaMovement());
    		this.setDeltaMovement(this.getDeltaMovement().scale(0.9F));
    	}
    	this.calculateEntityAnimation(true);
    }
    
	@Override
	protected void checkFallDamage(double pY, boolean pOnGround, BlockState pState, BlockPos pPos)
	{

	}
    
	@Override
	public boolean onClimbable()
	{
		return false;
	}
    
    @Override
    public boolean isPickable() 
    {
    	return false;
    }

	@Override
	public boolean displayFireAnimation()
	{
		return false;
	}

	@Override
	public void tick()
	{
		super.tick();
		if(this.level.isClientSide)
		{
			this.swimAnimationState.startIfStopped(this.tickCount);
		}
		Player player = this.getOwner();
		if(player == null || !player.isAlive() || !CombatUtil.isArmorFullset(player, t -> t.getMaterial() == UnleashedArmorMaterials.CELESTIAL_JELLYFISH))
		{
			this.discard();
		}
		else
		{
			//fix dupe bug;
			Optional<UUID> uuid = UnleashedUtil.getJellyfishUUID(player);
			if(uuid.isPresent() && !uuid.get().equals(this.getUUID()))
			{
				this.discard();
				return;
			}
			
			LivingEntity lastHurtMob = player.getLastHurtMob();
			LivingEntity lastHurtByMob = player.getLastHurtByMob();
			if(lastHurtMob != null && lastHurtMob.isAlive())
			{
				this.setTarget(lastHurtMob);
			}
			if(lastHurtByMob != null && lastHurtByMob.isAlive())
			{
				this.setTarget(lastHurtByMob);
			}
			if(this.getTarget() != null)
			{
				//don't target creative players;
				if(!this.getTarget().isAlive() || !EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(this.getTarget()))
				{
					this.setTarget(null);
					return;
				}
				if(this.isAnimationPlaying())
				{
					if(this.getAnimationTick() % 2 == 0)
					{
						CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), this.level);
						orb.setDamage(UnleashedConfig.miniJellyfishOrbDamage.get().floatValue());
						orb.setScale(1.5F);
						orb.setPos(this.position().add(0.0F, 0.5F, 0.0F));
						orb.setOwner(this);
						this.level.addFreshEntity(orb);
					}
				}
			}
			else if(this.distanceTo(player) >= 3.0F)
			{
				Vec3 motion = CommonUtil.getVectorToward(this.position(), player.getEyePosition(), this.distanceTo(player) * 0.1F);
				this.setDeltaMovement(motion);
			}
		}
	}
	
	@Override
	public boolean isAlliedTo(Entity pEntity) 
	{
		if(this.getOwner() != null && pEntity == this.getOwner())
		{
			return true;
		}
		return super.isAlliedTo(pEntity);
	}
	
	@Override
	public boolean hurt(DamageSource pSource, float pAmount) 
	{
		if(!pSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
		{
			return false;
		}
		return super.hurt(pSource, pAmount);
	}
}
