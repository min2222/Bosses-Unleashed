package com.min01.unleashed.entity.living;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import com.min01.unleashed.api.ai.goal.LookAtTargetGoal;
import com.min01.unleashed.api.animation.LerpingAnimationState;
import com.min01.unleashed.api.client.ModdedBossEvent;
import com.min01.unleashed.api.entity.AbstractAnimatableMonster;
import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.api.entity.MobClass;
import com.min01.unleashed.api.sound.BossMusic;
import com.min01.unleashed.api.sound.BossMusicPlayer;
import com.min01.unleashed.api.sound.IBossMusic;
import com.min01.unleashed.api.util.PositionTypes;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.WormholeEntity;
import com.min01.unleashed.entity.ai.goal.CelestialJellyfishCloneGoal;
import com.min01.unleashed.entity.ai.goal.CelestialJellyfishDashGoal;
import com.min01.unleashed.entity.ai.goal.CelestialJellyfishShootOrbGoal;
import com.min01.unleashed.entity.projectile.CelestialBeamEntity;
import com.min01.unleashed.entity.projectile.CelestialExplosionEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.misc.UnleashedEntityDataSerializers;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateStarfieldPacket;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;
import com.min01.unleashed.world.UnleashedSavedData;
import com.min01.unleashed.world.UnleashedWorlds;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CelestialJellyfishEntity extends AbstractAnimatableMonster implements IBossMusic
{
	private static final EntityDataAccessor<Boolean> SHOW_EFFECT = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> SHOW_WARNING = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> IS_VISIBLE = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> IS_CLONE = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DASH_COUNT = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SKILL_TYPE = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Vec3> TELEPORT_POS = SynchedEntityData.defineId(CelestialJellyfishEntity.class, UnleashedEntityDataSerializers.VEC3.get());
	private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.OPTIONAL_UUID);
	
	public int deathTick;
	public int effectScaleDir = 1;
	
	public float effectScale;
	
	public final LerpingAnimationState swimAnimationState = new LerpingAnimationState();
	public final ModdedBossEvent bossEvent;
	   
	public CelestialJellyfishEntity(EntityType<? extends AbstractAnimatableMonster> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
		this.bossEvent = new ModdedBossEvent(this);
    	this.bossEvent.setVisible(false);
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
    protected void registerGoals() 
    {
    	super.registerGoals();
    	this.goalSelector.addGoal(0, new LookAtTargetGoal<>(this));
    	this.goalSelector.addGoal(0, new CelestialJellyfishDashGoal(this));
    	this.goalSelector.addGoal(0, new CelestialJellyfishShootOrbGoal(this));
    	this.goalSelector.addGoal(0, new CelestialJellyfishCloneGoal(this));
    	this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
    	this.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, false)
    	{
    		@Override
    		protected AABB getTargetSearchArea(double pTargetDistance) 
    		{
    			return this.mob.getBoundingBox().inflate(pTargetDistance, pTargetDistance, pTargetDistance);
    		}
    	});
    }
    
    @Override
    protected void defineSynchedData() 
    {
    	super.defineSynchedData();
    	this.entityData.define(SHOW_EFFECT, false);
    	this.entityData.define(SHOW_WARNING, false);
    	this.entityData.define(IS_VISIBLE, true);
    	this.entityData.define(IS_CLONE, false);
    	this.entityData.define(PHASE, 0);
    	this.entityData.define(DASH_COUNT, 0);
    	this.entityData.define(SKILL_TYPE, -1); // -1 = deal time, 0 = orb rewind, 1 = dash, 2 = orb shoot
    	this.entityData.define(TELEPORT_POS, Vec3.ZERO);
		this.entityData.define(OWNER_UUID, Optional.empty());
    }
    
	@Override
	public boolean shouldRenderAtSqrDistance(double pDistance) 
	{
		return true;
	}
	
    @Override
    public void tick() 
    {
    	super.tick();
    	this.refreshDimensions();
    	if(this.level.isClientSide)
    	{
    		this.swimAnimationState.updateWhen(this.isAlive(), this.tickCount);
    	}

		if(this.getAnimationState() == 1)
		{
			CameraShakeEntity.cameraShake(this.level, this.position(), 30.0F, 0.01F, 0, 10);
			List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(this.effectScale * 0.1F), EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(t -> !(t instanceof CelestialJellyfishEntity) && !t.isAlliedTo(this)));
			list.forEach(t -> 
			{
				Vec3 motion = UnleashedUtil.getVectorTowards(this.position(), t.position(), 0.05F);
				t.push(motion.x, motion.y, motion.z);
			});
			
			if(this.getAnimationTick() == 20)
			{
				this.setPhase(this.getPhase() + 1);
			}
			
			if(this.getAnimationTick() <= 20)
			{
				this.effectScale -= 20.0F;
			}
			else
			{
				this.effectScale += 1.0F;
			}
			
			if(this.getPhase() == 1 && !this.isAlive() && this.getAnimationTick() > 70)
			{
    			Vec3 spreadPos = UnleashedUtil.getRandomPosition(this.random, this.position(), new Vec3(50, 15, 50));
				CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), this.level);
				orb.setPos(spreadPos);
				orb.setDeltaMovement(UnleashedUtil.getVectorTowards(spreadPos, this.position(), 1.0F));
				orb.setOwner(this);
				this.level.addFreshEntity(orb);
			}
		}
		
    	if(this.getPhase() >= 1)
    	{
            this.level.broadcastEntityEvent(this, (byte) 99);
			this.tickFinalPhase();
			this.tickTeleport();
			
    		if(this.isClone() && this.getOwner() == null)
    		{
				this.discard();
    		}
    		
    		if(this.isVertical())
    		{
    			this.setYBodyRot(0.0F);
    			this.setYHeadRot(0.0F);
    			this.setYRot(0.0F);
    		}
    	}
    	else
    	{
    		BlockPos groundPos = UnleashedUtil.getPosition(this.level, this.position().add(0, 2, 0), PositionTypes.GROUND);
    		if(this.getY() <= groundPos.getY() + 5)
    		{
    			this.addDeltaMovement(new Vec3(0.0F, 0.005F, 0.0F));
    		}
    	}
    }
    
    @Override
    public MobClass getMobClass() 
    {
    	return MobClass.AIR;
    }
    
    @Override
    protected void customServerAiStep()
    {
    	super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        if(!this.hasCustomName())
        {
        	this.bossEvent.setName(this.getTypeName());
        }
    }
    
    @Override
    public boolean onAnimationEnd(int animationState) 
    {
    	if(animationState == 1)
    	{
    		if(this.effectScale > 0)
    		{
                return false;
    		}
    		this.setShowEffect(false);
    		this.setStarfield(true);
            this.bossEvent.setVisible(true);
        	this.bossEvent.setName(this.getDisplayName());
            this.setTeleportPos(this.findTeleportPos());
			this.setHealth(this.getMaxHealth());
    	}
    	if(animationState == 2)
    	{
    		this.setTeleportPos(this.findTeleportPos());
    	}
    	return super.onAnimationEnd(animationState);
    }
    
    @Override
    public boolean canCollideWith(Entity pEntity) 
    {
    	return false;
    }
    
    @Override
    protected void doPush(Entity pEntity) 
    {
    	
    }
    
    @Override
    public void push(Entity pEntity) 
    {
    	
    }
    
    @Override
    public boolean isPushable()
    {
    	return false;
    }
    
    //FIXME broken ahh;
    public void tickTeleport()
    {
    	if(!this.getTeleportPos().equals(Vec3.ZERO))
    	{
    		this.effectScale += (20.0F * this.effectScaleDir);
    		this.effectScale = Mth.clamp(this.effectScale, 0.0F, 200.0F);
    		if(this.effectScaleDir == 1)
    		{
    			if(this.effectScale == 180.0F)
    			{
    	    		this.setVisible(!this.isVisible());
    			}
    			else if(this.effectScale >= 200.0F)
    			{
    				this.effectScaleDir = -1;
    			}
    		}
    		else
    		{
    			if(!this.isVisible())
    			{
    				if(this.effectScale == 60.0F)
    				{
    					this.setShowEffect(false);
    				}
    				if(this.effectScale == 40.0F)
    				{
        	    		if(this.getHealth() > 1.0F)
        	    		{
        	    			if(this.getSkillType() < 0)
        	    			{
            	        		//TODO
            	        		this.setSkillType(this.random.nextInt(0, 2));
        	    			}
        	    			else
        	    			{
        	    				int count = UnleashedConfig.phase1DashCount.get();
        	    				int dealTime = UnleashedConfig.phase1DealTime.get();
        	    				if(this.getPhase() > 1)
        	    				{
        	    					count = UnleashedConfig.phase2DashCount.get();
        	    					dealTime = UnleashedConfig.phase2DealTime.get();
        	    				}
        	    				if(this.getSkillType() == 1 && this.getDashCount() < count)
        	    				{
        	    					return;
        	    				}
            	    			this.setSkillType(-1);
            					this.setDashCount(0);
            	    			this.setAnimationState(2);
            					this.setAnimationTick(dealTime);
        	    			}
        	    		}
    					if(this.isClone() && this.getSkillType() == 2)
    					{
    						this.discard();
    					}
    					Vec3 pos = this.getTeleportPos();
    					if(this.getSkillType() != 1)
    					{
    						pos = pos.add(0, 4.5F, 0);
    					}
    					this.setPos(pos);
    				}
        			if(this.effectScale <= 0.0F)
        			{
        				this.setShowEffect(true);
        				this.effectScaleDir = 1;
        			}
    			}
    			else if(this.effectScale <= 0.0F)
    			{
    				this.effectScaleDir = 1;
    				this.setTeleportPos(Vec3.ZERO);
    				this.setShowEffect(false);
    				if(this.getSkillType() == 1)
    				{
    					this.setShowWarning(true);
    				}
    		    	if(this.getPhase() == 2 && this.getHealth() <= 1.0F)
    		    	{
		    			this.setPhase(3);
    		    	}
    			}
    		}
    	}
    }
    
    public void tickFinalPhase()
    {
    	if(this.getPhase() >= 3)
    	{
    		int tick = this.getAnimationTick();
			float strength = 500 - tick;
    		int tick1 = Math.max(tick / 20, 1);
    		if(this.tickCount % tick1 == 0)
    		{
    			CameraShakeEntity.cameraShake(this.level, this.position(), Math.max(strength * 0.1F, 30.0F), Math.max(strength * 0.0001F, 0.0F), 0, 20);
    			CelestialBeamEntity beam = new CelestialBeamEntity(UnleashedEntities.CELESTIAL_BEAM.get(), this.level);
    			beam.setPos(this.getEyePosition());
    			beam.setOwner(this);
    			beam.setDamage(6.0F);
    			beam.prevRotation.set(this.random.nextFloat() * 45.0F, this.random.nextFloat() * 360.0F);
    			beam.rotation.set(this.random.nextFloat() * 45.0F, this.random.nextFloat() * 360.0F);
    			this.level.addFreshEntity(beam);
    		}
			List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(15.0F), t -> !(t instanceof CelestialJellyfishEntity) && !t.isAlliedTo(this));
			list.forEach(t -> 
			{
				Vec3 motion = UnleashedUtil.getVectorTowards(this.position(), t.position(), 0.6F);
				t.push(motion.x, motion.y, motion.z);
			});
			if(!this.level.isClientSide)
			{
	    		if(this.hurtTime > 0)
	    		{
	    			this.level.explode(this, this.getX(), this.getEyeY(), this.getZ(), 5.0F, ExplosionInteraction.NONE);
	    		}
	    		else if(this.getAnimationTick() <= 0)
	    		{
	    			this.playSound(SoundEvents.GENERIC_EXPLODE);
	    			CelestialExplosionEntity explosion = new CelestialExplosionEntity(UnleashedEntities.CELESTIAL_EXPLOSION.get(), this.level);
	    			explosion.setPos(this.position());
	    			this.level.addFreshEntity(explosion);
	    		}
    			CameraShakeEntity.cameraShake(this.level, this.position(), 100.0F, 0.1F, 0, 10);
    			this.spawnWormhole();
    			this.dropAllDeathLoot(this.damageSources().generic());
    			this.discard();
			}
    	}
    }
    
    @Override
    public void move(MoverType pType, Vec3 pPos)
    {
    	if(this.isVertical() || !this.getTeleportPos().equals(Vec3.ZERO) || this.getAnimationState() == 1)
    	{
    		return;
    	}
    	super.move(pType, pPos);
    }
    
    public boolean isVertical()
    {
    	if(this.getPhase() < 1 || this.getAnimationState() == 1 || !this.isAlive())
    	{
    		return false;
    	}
    	return this.getPhase() >= 3 || (this.isAnimationPlaying() && this.getSkillType() != 1);
    }
    
    public void spawnWormhole()
    {
    	if(this.level.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
    	{
			float yRot = this.getRandom().nextFloat() * 360.0F;
			Vec3 lookPos = UnleashedUtil.getViewVector(this.position(), 0.0F, this.getYHeadRot() + yRot, 0, 0, this.getRandom().nextInt(10, 20));
        	WormholeEntity wormhole = new WormholeEntity(UnleashedEntities.WORMHOLE.get(), this.level);
        	wormhole.setPos(lookPos);
        	this.level.addFreshEntity(wormhole);
    	}
    }
    
    @Override
    public void handleEntityEvent(byte pId)
    {
    	super.handleEntityEvent(pId);
    	if(pId == 99)
    	{
            BossMusicPlayer.play(this);
    	}
    	if(pId == 100)
    	{
            BossMusicPlayer.stop(this);
    	}
    }
    
    @Override
    public void die(DamageSource pDamageSource)
    {
    	if(!this.isClone())
    	{
    		this.setStarfield(false);
    	}
    	if(this.getPhase() >= 3 || this.isClone())
    	{
        	super.die(pDamageSource);
    	}
    }
    
    @Override
    public void remove(RemovalReason pReason)
    {
    	if(!this.isClone() && pReason.shouldDestroy())
    	{
    		this.setStarfield(false);
    		this.setJellyfishSpawned(false);
    	}
    	super.remove(pReason);
    }
    
    @Override
    public boolean removeWhenFarAway(double pDistanceToClosestPlayer)
    {
    	return false;
    }
    
    @Override
    protected void tickDeath()
    {
    	if(this.getPhase() >= 3 || this.isClone())
    	{
    		super.tickDeath();
    	}
    	else if(this.getPhase() == 1 && !this.isAnimationPlaying(1) && !this.isClone())
    	{
    		this.deathTick++;
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.08D, 0.0D));
            this.bossEvent.setVisible(false);
    		if(this.deathTick == 200)
    		{
    			this.setAnimationState(1);
    			this.setAnimationTick(320);
    			this.setShowEffect(true);
        		this.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_TRANSFORM.get(), 2.0F, 1.0F);
    		}
    	}
    }
    
    public void setJellyfishSpawned(boolean value)
    {
		if(!this.level.isClientSide && this.level.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
		{
			UnleashedSavedData data = UnleashedSavedData.get(this.level);
			if(data != null)
			{
				data.setJellyfishSpawned(value);
			}
		}
    }
    
    public void setStarfield(boolean value)
    {
		if(!this.level.isClientSide && this.level.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
		{
			UnleashedSavedData data = UnleashedSavedData.get(this.level);
			if(data != null)
			{
				data.setStarfield(value);
				UnleashedNetwork.sendToAll(new UpdateStarfieldPacket(value));	
			}
		}
    }
    
    public Vec3 findTeleportPos()
    {
		if(this.getTarget() != null)
		{
			float yRot = this.random.nextFloat() * 360.0F;
			Vec3 targetPos = this.getTarget().position();
			if(targetPos.y < this.getY())
			{
				BlockPos groundPos = UnleashedUtil.getPosition(this.level, this.position(), PositionTypes.GROUND).above();
				targetPos = Vec3.atBottomCenterOf(groundPos);
			}
			return UnleashedUtil.getViewVector(targetPos, 0.0F, this.getTarget().getYHeadRot() + yRot, 0, 0, this.getRandom().nextInt(10, 20));
		}
		return Vec3.ZERO;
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
    
    @Override
    public boolean hurt(DamageSource pSource, float pAmount)
    {
    	if(pSource.is(DamageTypeTags.IS_EXPLOSION))
    	{
    		return false;
    	}
    	if(!pSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
    	{
    		if(this.isClone() || !this.getTeleportPos().equals(Vec3.ZERO) || this.getSkillType() >= 0)
    		{
    			return false;
    		}
    		if(pSource.getDirectEntity() != null)
    		{
    			if(this.getPhase() <= 0) 
    			{
        			if(this.getAnimationState() == 0)
        			{
                		this.setAnimationState(1);
                		this.setAnimationTick(320);
                		this.setShowEffect(true);
                		this.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_TRANSFORM.get(), 2.0F, 1.0F);
        			}
            		return false;
    			}
        		if(this.getPhase() == 2 && this.getHealth() - pAmount <= 1.0F)
        		{
        			this.setHealth(1.0F);
        			this.setTeleportPos(this.findTeleportPos());
        			return false;
        		}
    		}
    	}
    	return super.hurt(pSource, pAmount);
    }
    
    @Override
    public boolean canLook()
    {
    	if(this.getPhase() <= 0)
    	{
    		return false;
    	}
    	return super.canLook();
    }
    
    @Override
    public boolean canMoveAround()
    {
    	return this.getPhase() <= 0 && this.getAnimationState() == 0;
    }
    
    @Override
    public boolean canLookAround() 
    {
    	return this.getPhase() <= 0 && this.getAnimationState() == 0;
    }
    
    @Override
    public EntityDimensions getDimensions(Pose pPose) 
    {
    	if(this.getPhase() > 0)
    	{
    		if(this.isVertical())
    		{
        		return EntityDimensions.scalable(3.0F, 7.875F);
    		}
    		return EntityDimensions.scalable(3.0F, 2.0F);
    	}
    	return super.getDimensions(pPose);
    }
    
    @Override
    public Component getTypeName() 
    {
    	if(this.getPhase() <= 0)
    	{
    		return Component.translatable("entity.bossesunleashed.jellyfish");
    	}
    	return super.getTypeName();
    }
    
    @Override
    public boolean displayFireAnimation() 
    {
    	return false;
    }
     
    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) 
    {
    	super.readAdditionalSaveData(pCompound);
    	this.setShowEffect(pCompound.getBoolean("ShowEffect"));
    	this.setShowWarning(pCompound.getBoolean("ShowWarning"));
    	this.setVisible(pCompound.getBoolean("isVisible"));
    	this.setClone(pCompound.getBoolean("isClone"));
    	this.setPhase(pCompound.getInt("Phase"));
    	this.setDashCount(pCompound.getInt("DashCount"));
    	this.setSkillType(pCompound.getInt("SkillType"));
    	this.setTeleportPos(this.readVec3(pCompound.getCompound("TeleportPos")));
		if(pCompound.hasUUID("Owner"))
		{
			this.entityData.set(OWNER_UUID, Optional.of(pCompound.getUUID("Owner")));
		}
		this.bossEvent.setVisible(pCompound.getInt("Phase") > 0);
        if(this.hasCustomName()) 
        {
        	this.bossEvent.setName(this.getDisplayName());
        }
    }
    
    @Override
    public void addAdditionalSaveData(CompoundTag pCompound)
    {
    	super.addAdditionalSaveData(pCompound);
    	pCompound.putBoolean("ShowWarning", this.showWarning());
    	pCompound.putBoolean("isVisible", this.isVisible());
    	pCompound.putBoolean("isClone", this.isClone());
    	pCompound.putInt("Phase", this.getPhase());
    	pCompound.putInt("DashCount", this.getDashCount());
    	pCompound.putInt("SkillType", this.getSkillType());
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
    
    @Override
    public void setCustomName(@Nullable Component pName) 
    {
    	super.setCustomName(pName);
    	this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer pServerPlayer)
    {
        super.startSeenByPlayer(pServerPlayer);
        if(!this.isClone())
        {
            this.bossEvent.addPlayer(pServerPlayer);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer pServerPlayer)
    {
    	super.stopSeenByPlayer(pServerPlayer);
    	this.bossEvent.removePlayer(pServerPlayer);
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
	
	@Override
	public boolean canHear(Player player)
	{
		if(this.getPhase() <= 0)
		{
			return false;
		}
        return player != null && this.canAttack(player) && this.distanceTo(player) < 2500;
	}
	
	@Override
	public BossMusic getBossMusic()
	{
		return BossMusicPlayer.BOSS_MUSICS.get(0);
	}
    
    public void setShowEffect(boolean value)
    {
    	this.entityData.set(SHOW_EFFECT, value);
    }
    
    public void setShowWarning(boolean value)
    {
    	this.entityData.set(SHOW_WARNING, value);
    }
    
    public boolean showWarning()
    {
    	return this.entityData.get(SHOW_WARNING);
    }
    
    public void setVisible(boolean value)
    {
    	this.entityData.set(IS_VISIBLE, value);
    }
    
    public boolean isVisible()
    {
    	return this.entityData.get(IS_VISIBLE);
    }
    
    public void setClone(boolean value)
    {
    	this.entityData.set(IS_CLONE, value);
    }
    
    public boolean isClone()
    {
    	return this.entityData.get(IS_CLONE);
    }
    
    public void setPhase(int phase)
    {
    	this.entityData.set(PHASE, phase);
    }
    
    public int getPhase()
    {
    	return this.entityData.get(PHASE);
    }
    
    public void setDashCount(int count)
    {
    	this.entityData.set(DASH_COUNT, count);
    }
    
    public int getDashCount()
    {
    	return this.entityData.get(DASH_COUNT);
    }
	
	public void setSkillType(int value)
	{
		this.entityData.set(SKILL_TYPE, value);
	}
	
	public int getSkillType()
	{
		return this.entityData.get(SKILL_TYPE);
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
