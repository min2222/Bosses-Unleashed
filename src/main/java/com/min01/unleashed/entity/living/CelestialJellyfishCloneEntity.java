package com.min01.unleashed.entity.living;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import com.min01.unleashed.api.entity.AbstractAnimatableMonster;
import com.min01.unleashed.api.util.PositionTypes;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.ai.goal.CelestialJellyfishCloneDashGoal;
import com.min01.unleashed.entity.ai.goal.CelestialJellyfishCloneOrbGoal;
import com.min01.unleashed.entity.ai.navigation.NoSpinFlyingPathNavigation;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity.JellyfishLookControl;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.misc.UnleashedEntityDataSerializers;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class CelestialJellyfishCloneEntity extends AbstractAnimatableMonster
{
	private static final EntityDataAccessor<Boolean> IS_VISIBLE = SynchedEntityData.defineId(CelestialJellyfishCloneEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> IS_VERTICAL = SynchedEntityData.defineId(CelestialJellyfishCloneEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DASH_COUNT = SynchedEntityData.defineId(CelestialJellyfishCloneEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> EFFECT_TICK = SynchedEntityData.defineId(CelestialJellyfishCloneEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SCALE_DIR = SynchedEntityData.defineId(CelestialJellyfishCloneEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> CLONE_ID = SynchedEntityData.defineId(CelestialJellyfishCloneEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Vec3> TELEPORT_POS = SynchedEntityData.defineId(CelestialJellyfishCloneEntity.class, UnleashedEntityDataSerializers.VEC3.get());
	private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(CelestialJellyfishCloneEntity.class, EntityDataSerializers.OPTIONAL_UUID);
	
	public int explosionTick;
	
	public final AnimationState swimAnimationState = new AnimationState();
	
	public CelestialJellyfishCloneEntity(EntityType<? extends AbstractAnimatableMonster> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
		this.moveControl = new FlyingMoveControl(this, 20, true);
		this.lookControl = new JellyfishLookControl(this);
		this.noCulling = true;
	}
	
    public static AttributeSupplier.Builder createAttributes()
    {
        return Monster.createMonsterAttributes()
        		.add(Attributes.MAX_HEALTH, 200.0F)
        		.add(Attributes.ATTACK_DAMAGE, 25.0F)
        		.add(Attributes.FOLLOW_RANGE, 200.0F)
        		.add(Attributes.ARMOR, 12.0F)
        		.add(Attributes.ARMOR_TOUGHNESS, 12.0F)
        		.add(Attributes.KNOCKBACK_RESISTANCE, 1.0F)
    			.add(Attributes.MOVEMENT_SPEED, 0.2F)
    			.add(Attributes.FLYING_SPEED, 0.2F);
    }
    
    @Override
    protected void defineSynchedData() 
    {
    	super.defineSynchedData();
    	this.entityData.define(IS_VISIBLE, true);
    	this.entityData.define(IS_VERTICAL, false);
    	this.entityData.define(DASH_COUNT, 0);
    	this.entityData.define(EFFECT_TICK, 0);
    	this.entityData.define(SCALE_DIR, 0);
    	this.entityData.define(CLONE_ID, 0);
    	this.entityData.define(TELEPORT_POS, Vec3.ZERO);
		this.entityData.define(OWNER_UUID, Optional.empty());
    }
    
    @Override
    protected void registerGoals() 
    {
    	this.goalSelector.addGoal(1, new WaterAvoidingRandomFlyingGoal(this, 1.0F));
    	this.goalSelector.addGoal(0, new CelestialJellyfishCloneDashGoal(this));
    	this.goalSelector.addGoal(0, new CelestialJellyfishCloneOrbGoal(this));
    	this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
    	this.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }
    
    @Override
    public void travel(Vec3 pTravelVector)
    {
    	if(this.isEffectiveAi())
    	{
    		this.moveRelative(0.1F, pTravelVector);
    		this.move(MoverType.SELF, this.getDeltaMovement());
    		this.setDeltaMovement(this.getDeltaMovement().scale(0.9F));
    	}
    	this.calculateEntityAnimation(true);
    }
    
    @Override
    protected PathNavigation createNavigation(Level pLevel)
    {
    	return new NoSpinFlyingPathNavigation(this, pLevel);
    }
    
	@Override
	public boolean shouldRenderAtSqrDistance(double pDistance) 
	{
		return true;
	}
    
    @Override
    public boolean displayFireAnimation() 
    {
    	return false;
    }
	
    @Override
    public void tick() 
    {
    	//always true;
		this.noPhysics = true;
    	super.tick();
		this.noPhysics = false;

    	this.refreshDimensions();
		this.tickTeleport();
		
    	if(this.level.isClientSide)
    	{
    		this.swimAnimationState.animateWhen(this.isAlive(), this.tickCount);
    	}
    	
    	if(this.explosionTick > 0)
    	{
    		this.explosionTick--;
    	}
    	
    	if(this.getScaleDir() == -1)
    	{
    		this.setEffectTick(this.getEffectTick() - 20);
    	}
    	
    	if(this.getScaleDir() == 1)
    	{
    		int amount = !this.getTeleportPos().equals(Vec3.ZERO) ? 20 : 1;
    		this.setEffectTick(this.getEffectTick() + amount);
    	}
    	
    	if(this.getOwner() == null || !this.getOwner().isAlive() || this.tickCount >= 600)
    	{
    		this.discard();
    	}
    	
    	//dash;
    	if(this.isAnimationPlaying(1))
    	{
    		if(this.getAnimationTick() <= 10)
    		{
    			UnleashedUtil.lookAtDirection(this, Anchor.EYES);
    			List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.75F), t -> !(t instanceof CelestialJellyfishCloneEntity) && !t.isAlliedTo(this));
    			list.forEach(t -> 
    			{
    				this.doHurtTarget(t);
    			});
				Vec3 lookPos = UnleashedUtil.getViewVector(this.position(), 0.0F, this.getYHeadRot(), 0, 0, -15.0F);
				CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), this.level);
				orb.setDamage(this.getOrbDamage());
				orb.setSize(3.0F);
				orb.setPos(lookPos);
				orb.setOwner(this);
				this.level.addFreshEntity(orb);
    		}
    		else if(this.getTarget() != null)
    		{
        		if(this.getAnimationTick() >= 20 && this.getAnimationTick() <= 40)
        		{
        			UnleashedUtil.syncBodyToHead(this);
        			this.lookAtTarget();
        		}
    		}
    	}
    	
    	//orb;
    	if(this.isAnimationPlaying(2))
    	{
    		//delay 1 sec from 120 tick;
    		if(this.getAnimationTick() <= 100)
    		{
    			if(this.getTarget() != null)
    			{
        			this.lookAtTarget();
    			}
    			
    			if(this.tickCount % 2 == 0)
    			{
            		Vec3 start = this.getEyePosition().subtract(0.0F, 0.5F, 0.0F);
            		Vec3 end = UnleashedUtil.getViewVector(start, this.getXRot(), this.getYHeadRot(), 0.0F, 0.0F, 3.0F);
            		
            		CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), this.level);
            		orb.setDamage(this.getOrbDamage());
            		orb.setSize(3.0F);
            		orb.setPos(start);
            		orb.setDeltaMovement(UnleashedUtil.getVectorTowards(start, end, 1.0F));
            		orb.setOwner(this);
            		this.level.addFreshEntity(orb);
    			}
    		}
    	}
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
    
    @Override
    public void move(MoverType pType, Vec3 pPos)
    {
    	if(this.isVertical() || !this.getTeleportPos().equals(Vec3.ZERO))
    	{
    		return;
    	}
    	super.move(pType, pPos);
    }
    
    @Override
    public void lookAtTarget()
    {
		//id 1 = orb;
    	//look target when orb;
    	if(this.getCloneId() == 1)
    	{
    		super.lookAtTarget();
    	}
    	//no xRot;
		this.lookAt(this.getTarget(), 30.0F, 0.0F);
		this.getLookControl().setLookAt(this.getTarget(), 30.0F, 0.0F);
    }
    
    @Override
    public boolean canCollideWith(Entity pEntity) 
    {
    	return false;
    }
    
    @Override
    public boolean isPushable()
    {
    	return false;
    }
    
    @Override
    public boolean removeWhenFarAway(double pDistanceToClosestPlayer)
    {
    	return false;
    }
    
    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) 
    {
    	return UnleashedSounds.CELESTIAL_JELLYFISH_HURT.get();
    }
    
    @Override
    protected SoundEvent getDeathSound() 
    {
    	return UnleashedSounds.CELESTIAL_JELLYFISH_HURT.get();
    }
    
    @Override
    protected float getSoundVolume() 
    {
    	return 1.5F;
    }

    public void tickTeleport()
    {
    	Vec3 pos = this.getTeleportPos();
    	if(!pos.equals(Vec3.ZERO))
    	{
    		int dir = this.getScaleDir();
    		int effectTick = this.getEffectTick();
    		if(dir == -1)
    		{
    			if(effectTick == 0)
    			{
    				//discard immediately;
            		if(this.isDashDone())
            		{
            			this.discard();
            		}
            		//id 1 = orb;
    				//discard immediately;
    				if(this.getCloneId() == 1)
    				{
    					this.discard();
    				}
    				this.setPos(pos);
            		this.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_EXPLOSION.get(), 3.0F, 1.0F);
            		//state 1 = dash;
            		if(this.isAnimationPlaying(1))
            		{
            			this.setXRot(0.0F);
            			this.setVertical(false);
            		}
    			}
    			if(effectTick < 0)
    			{
    				this.setTeleportPos(Vec3.ZERO);
    	    		this.setVisible(true);
    	    		this.explosionTick = 10;
    			}
    		}
    		if(dir == 1)
    		{
    			if(effectTick >= 320)
    			{
            		this.setScaleDir(-1);
            		this.setEffectTick(320);
    	    		this.setVisible(false);
    			}
    		}
    	}
    }
    
    public float getOrbDamage()
    {
    	int phase = 1;
    	if(this.getOwner() != null)
    	{
    		phase = this.getOwner().getPhase();
    	}
    	return phase == 2 ? UnleashedConfig.phase2OrbDamage.get().floatValue() : UnleashedConfig.phase1OrbDamage.get().floatValue();
    }
    
    public boolean isDashDone()
    {
		return this.getDashCount() >= UnleashedConfig.cloneDashCount.get();
    }
    
    @Override
    public EntityDimensions getDimensions(Pose pPose) 
    {
		if(this.isVertical())
		{
    		return EntityDimensions.scalable(3.0F, 7.875F);
		}
		return EntityDimensions.scalable(3.0F, 2.0F);
    }
    
    @Override
    public boolean canUse()
    {
		if(!this.getTeleportPos().equals(Vec3.ZERO) || this.getEffectTick() > 0)
		{
			return false;
		}
    	return true;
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
    public void readAdditionalSaveData(CompoundTag pCompound) 
    {
    	super.readAdditionalSaveData(pCompound);
    	this.setVisible(pCompound.getBoolean("isVisible"));
    	this.setVertical(pCompound.getBoolean("isVertical"));
    	this.setDashCount(pCompound.getInt("DashCount"));
    	this.setEffectTick(pCompound.getInt("EffectTick"));
    	this.setScaleDir(pCompound.getInt("ScaleDir"));
    	this.setCloneId(pCompound.getInt("CloneId"));
    	this.setTeleportPos(this.readVec3(pCompound.getCompound("TeleportPos")));
		if(pCompound.hasUUID("Owner"))
		{
			this.entityData.set(OWNER_UUID, Optional.of(pCompound.getUUID("Owner")));
		}
    }
    
    @Override
    public void addAdditionalSaveData(CompoundTag pCompound)
    {
    	super.addAdditionalSaveData(pCompound);
    	pCompound.putBoolean("isVisible", this.isVisible());
    	pCompound.putBoolean("isVertical", this.isVertical());
    	pCompound.putInt("DashCount", this.getDashCount());
    	pCompound.putInt("EffectTick", this.getEffectTick());
    	pCompound.putInt("ScaleDir", this.getScaleDir());
    	pCompound.putInt("CloneId", this.getCloneId());
    	this.writeVec3(this.getTeleportPos(), pCompound);
		if(this.entityData.get(OWNER_UUID).isPresent())
		{
			pCompound.putUUID("Owner", this.entityData.get(OWNER_UUID).get());
		}
    }
    
    public void writeVec3(Vec3 vec3, CompoundTag tag)
    {
    	CompoundTag nbt = new CompoundTag();
    	nbt.putDouble("X", vec3.x);
    	nbt.putDouble("Y", vec3.y);
    	nbt.putDouble("Z", vec3.z);
    	tag.put("TeleportPos", nbt);
    }
    
    public Vec3 readVec3(CompoundTag tag)
    {
    	return new Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z"));
    }
    
    public Vec3 findDashPos()
    {
		if(this.getTarget() != null)
		{
			float yRot = this.random.nextFloat() * 360.0F;
			BlockPos groundPos = UnleashedUtil.getPosition(this.level, this.getTarget().position(), PositionTypes.GROUND).above();
			Vec3 targetPos = Vec3.atCenterOf(groundPos);
			this.setScaleDir(1);
			this.setEffectTick(0);
			return UnleashedUtil.getViewVector(targetPos, 0.0F, this.getTarget().getYHeadRot() + yRot, 0, 0, this.getRandom().nextInt(10, 20));
		}
    	//fallback to current position if lost target during teleport;
		BlockPos groundPos = UnleashedUtil.getPosition(this.level, this.position(), PositionTypes.GROUND).above();
		return Vec3.atCenterOf(groundPos);
    }
    
    public Vec3 findTeleportPos()
    {
    	return this.findTeleportPos(10, 20);
    }
    
    public Vec3 findTeleportPos(int minDist, int maxDist)
    {
		if(this.getTarget() != null)
		{
			float yRot = this.random.nextFloat() * 360.0F;
			this.setScaleDir(1);
			this.setEffectTick(0);
			return UnleashedUtil.getViewVector(this.getTarget().position().add(0.0F, 4.5F, 0.0F), 0.0F, this.getTarget().getYHeadRot() + yRot, 0, 0, this.getRandom().nextInt(minDist, maxDist));
		}
    	//fallback to current position if lost target during teleport;
		return this.position().add(0.0F, 4.5F, 0.0F);
    }
    
	public void setOwner(CelestialJellyfishEntity owner)
	{
		this.entityData.set(OWNER_UUID, Optional.of(owner.getUUID()));
	}
	
	@Nullable
	public CelestialJellyfishEntity getOwner() 
	{
		if(this.entityData.get(OWNER_UUID).isPresent()) 
		{
			return (CelestialJellyfishEntity) UnleashedUtil.getEntityByUUID(this.level, this.entityData.get(OWNER_UUID).get());
		}
		return null;
	}
    
    public void setVisible(boolean value)
    {
    	this.entityData.set(IS_VISIBLE, value);
    }
    
    public boolean isVisible()
    {
    	return this.entityData.get(IS_VISIBLE);
    }
    
    public void setVertical(boolean value)
    {
    	this.entityData.set(IS_VERTICAL, value);
    }
    
    public boolean isVertical()
    {
    	//vertical when orb shooting;
    	return this.entityData.get(IS_VERTICAL);
    }
    
    public void setDashCount(int count)
    {
    	this.entityData.set(DASH_COUNT, count);
    }
    
    public int getDashCount()
    {
    	return this.entityData.get(DASH_COUNT);
    }
    
    public void setEffectTick(int tick)
    {
    	this.entityData.set(EFFECT_TICK, tick);
    }
    
    public int getEffectTick()
    {
    	return this.entityData.get(EFFECT_TICK);
    }
    
    public void setScaleDir(int dir)
    {
    	this.entityData.set(SCALE_DIR, dir);
    }
    
    public int getScaleDir()
    {
    	return this.entityData.get(SCALE_DIR);
    }
    
    //0 = dash, 1 = orb;
    public void setCloneId(int id)
    {
    	this.entityData.set(CLONE_ID, id);
    }
    
    public int getCloneId()
    {
    	return this.entityData.get(CLONE_ID);
    }
    
    public void setTeleportPos(Vec3 pos)
    {
    	this.entityData.set(TELEPORT_POS, pos);
    }
    
    public Vec3 getTeleportPos()
    {
    	return this.entityData.get(TELEPORT_POS);
    }
}