package com.min01.unleashed.entity.living;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import com.min01.unleashed.api.client.ModdedBossEvent;
import com.min01.unleashed.api.entity.AbstractAnimatableMonster;
import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.api.sound.BossMusic;
import com.min01.unleashed.api.sound.BossMusicPlayer;
import com.min01.unleashed.api.sound.IBossMusic;
import com.min01.unleashed.api.util.PositionTypes;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.WormholeEntity;
import com.min01.unleashed.entity.ai.goal.CelestialJellyfishDashGoal;
import com.min01.unleashed.entity.ai.goal.CelestialJellyfishShootOrbGoal;
import com.min01.unleashed.entity.ai.navigation.NoSpinFlyingPathNavigation;
import com.min01.unleashed.entity.projectile.CelestialExplosionEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.misc.UnleashedEntityDataSerializers;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;
import com.min01.unleashed.world.UnleashedWorlds;

import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CelestialJellyfishEntity extends AbstractAnimatableMonster implements IBossMusic
{
	private static final EntityDataAccessor<Boolean> IS_VISIBLE = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> IS_CLONE = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> IS_VERTICAL = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> IS_DEAL_TIME = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DASH_COUNT = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> EFFECT_TICK = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SCALE_DIR = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Vec3> TELEPORT_POS = SynchedEntityData.defineId(CelestialJellyfishEntity.class, UnleashedEntityDataSerializers.VEC3.get());
	private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(CelestialJellyfishEntity.class, EntityDataSerializers.OPTIONAL_UUID);
	
	public int deathTick;
	public int explosionTick;
	
	public final AnimationState swimAnimationState = new AnimationState();
	public final ModdedBossEvent bossEvent;
	
	public CelestialJellyfishEntity(EntityType<? extends AbstractAnimatableMonster> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
		this.noCulling = true;
		this.moveControl = new FlyingMoveControl(this, 20, true);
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
    	this.goalSelector.addGoal(1, new WaterAvoidingRandomFlyingGoal(this, 1.0F));
    	this.goalSelector.addGoal(0, new CelestialJellyfishDashGoal(this));
    	this.goalSelector.addGoal(0, new CelestialJellyfishShootOrbGoal(this));
    	//this.goalSelector.addGoal(0, new CelestialJellyfishCloneGoal(this));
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
    	this.entityData.define(IS_VISIBLE, true);
    	this.entityData.define(IS_CLONE, false);
    	this.entityData.define(IS_VERTICAL, false);
    	this.entityData.define(IS_DEAL_TIME, false);
    	this.entityData.define(PHASE, 0);
    	this.entityData.define(DASH_COUNT, 0);
    	this.entityData.define(EFFECT_TICK, 0);
    	this.entityData.define(SCALE_DIR, 0);
    	this.entityData.define(TELEPORT_POS, Vec3.ZERO);
		this.entityData.define(OWNER_UUID, Optional.empty());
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
    public void tick() 
    {
		this.noPhysics = true;
    	super.tick();
		this.noPhysics = false;
    	this.refreshDimensions();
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

    	//transforming;
		if(this.isAnimationPlaying(1))
		{
			CameraShakeEntity.cameraShake(this.level, this.position(), 30.0F, 0.01F, 0, 10);
			List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(this.getEffectTick() * 0.1F), EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(t -> !(t instanceof CelestialJellyfishEntity) && !t.isAlliedTo(this)));
			list.forEach(t -> 
			{
				Vec3 motion = UnleashedUtil.getVectorTowards(this.position(), t.position(), 0.1F);
				t.push(motion.x, motion.y, motion.z);
			});
		}
    	
    	//dash;
    	if(this.isAnimationPlaying(2))
    	{
    		if(this.getAnimationTick() <= 10)
    		{
    			UnleashedUtil.lookAtDirection(this, Anchor.EYES);
    			List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.75F), t -> !(t instanceof CelestialJellyfishEntity) && !t.isAlliedTo(this));
    			list.forEach(t -> 
    			{
    				this.doHurtTarget(t);
    			});
				Vec3 lookPos = UnleashedUtil.getViewVector(this.position(), 0.0F, this.getYHeadRot(), 0, 0, -15.0F);
				CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), this.level);
				orb.setDamage(35.0F);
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
		
		if(this.getTarget() instanceof Player && this.getPhase() > 0)
		{
            this.level.broadcastEntityEvent(this, (byte) 99);
		}
		else
		{
            this.level.broadcastEntityEvent(this, (byte) 100);
		}
		
    	if(this.getPhase() > 0)
    	{
			this.tickTeleport();
			this.tickFinalPhase();
			
    		if(this.isClone())
    		{
    			if(this.getOwner() == null || !this.getOwner().isAlive() || this.tickCount >= 600)
    			{
    				this.discard();
    			}
    		}
    		
    		if(this.isDealTime())
    		{
    			this.setYBodyRot(0.0F);
    			this.setYHeadRot(0.0F);
    			this.setYRot(0.0F);
    			this.setXRot(0.0F);
    		}
    	}
    	else
    	{
    		BlockPos groundPos = UnleashedUtil.getPosition(this.level, this.position(), PositionTypes.GROUND);
    		if(this.getY() <= groundPos.getY() + 2)
    		{
    			this.addDeltaMovement(new Vec3(0.0F, 0.001F, 0.0F));
    		}
    	}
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
            this.bossEvent.setVisible(true);
        	this.bossEvent.setName(this.getDisplayName());
        	this.setPhase(1);
        	this.setScaleDir(-1);
			this.setHealth(this.getMaxHealth());
    		this.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_EXPLOSION.get(), 2.0F, 1.0F);
    	}
    	return super.onAnimationEnd(animationState);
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
    		if(pSource.getDirectEntity() != null)
    		{
    			if(this.getPhase() <= 0)
    			{
        			if(this.getAnimationState() == 0)
        			{
                		this.setAnimationState(1);
                		this.setAnimationTick(320);
                		this.setScaleDir(1);
                		//TODO change to AbstractTickableSoundInstance;
                		this.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_TRANSFORM.get(), 2.0F, 1.0F);
        			}
            		return false;
    			}
    			//TODO final death phase;
        		if(this.getPhase() == 2 && this.getHealth() - pAmount <= 1.0F)
        		{
        			this.setHealth(1.0F);
        			this.setTeleportPos(this.findTeleportPos());
        			return false;
        		}
    		}
    		if(!this.isAnimationPlaying(-1))
    		{
    			return false;
    		}
    	}
    	return super.hurt(pSource, pAmount);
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
    
    @Override
    public void lookAtTarget()
    {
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
    				this.setPos(pos);
            		this.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_EXPLOSION.get(), 2.0F, 1.0F);
            		//state 3 = orb;
    				if(this.isAnimationPlaying(3))
    				{
        	    		this.setVertical(true);
    				}
    				else
    				{
        	    		this.setVertical(false);
    				}
            		if(this.isDashDone())
            		{
            			this.setDashCount(0);
            		}
            		if(this.isDealTime())
            		{
            			this.setDealTime();
            			this.setDealTime(false);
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
    
    //TODO creeper swell (high strength) rendering instead of celestial beam;
    //also short duration;
    public void tickFinalPhase()
    {
    	if(this.getPhase() >= 3)
    	{
			List<Projectile> list = this.level.getEntitiesOfClass(Projectile.class, this.getBoundingBox().inflate(15.0F), t -> t.getOwner() == null || !t.getOwner().isAlliedTo(this));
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
    
    public void setDealTime()
    {
		int dealTime = this.getPhase() == 2 ? UnleashedConfig.phase2DealTime.get() : UnleashedConfig.phase1DealTime.get();
		this.setAnimationState(-1);
		this.setAnimationTick(dealTime);
		this.setVertical(true);
    }
    
    public boolean isDashDone()
    {
		int dashCount = this.getPhase() == 2 ? UnleashedConfig.phase2DashCount.get() : UnleashedConfig.phase1DashCount.get();
		return this.getDashCount() >= dashCount;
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
    
    @Override
    public void die(DamageSource pDamageSource)
    {
    	if(this.getPhase() >= 3 || this.isClone())
    	{
        	super.die(pDamageSource);
    	}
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
        		this.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_TRANSFORM.get(), 2.0F, 1.0F);
    		}
    	}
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
    	this.setClone(pCompound.getBoolean("isClone"));
    	this.setVertical(pCompound.getBoolean("isVertical"));
    	this.setDealTime(pCompound.getBoolean("isDealTime"));
    	this.setPhase(pCompound.getInt("Phase"));
    	this.setDashCount(pCompound.getInt("DashCount"));
    	this.setEffectTick(pCompound.getInt("EffectTick"));
    	this.setScaleDir(pCompound.getInt("ScaleDir"));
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
    	pCompound.putBoolean("isVisible", this.isVisible());
    	pCompound.putBoolean("isClone", this.isClone());
    	pCompound.putBoolean("isVertical", this.isVertical());
    	pCompound.putBoolean("isDealTime", this.isDealTime());
    	pCompound.putInt("Phase", this.getPhase());
    	pCompound.putInt("DashCount", this.getDashCount());
    	pCompound.putInt("EffectTick", this.getEffectTick());
    	pCompound.putInt("ScaleDir", this.getScaleDir());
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
	public boolean canHear(Player player)
	{
		if(this.getPhase() <= 0)
		{
			return false;
		}
        return IBossMusic.super.canHear(player);
	}
	
	@Override
	public BossMusic getBossMusic()
	{
		return BossMusicPlayer.CELESTIAL_JELLYFISH_MUSIC;
	}
    
    public Vec3 findDashPos()
    {
		if(this.getTarget() != null)
		{
			this.setScaleDir(1);
			this.setEffectTick(0);
			float yRot = this.random.nextFloat() * 360.0F;
			BlockPos groundPos = UnleashedUtil.getPosition(this.level, this.getTarget().position(), PositionTypes.GROUND).above();
			Vec3 targetPos = Vec3.atCenterOf(groundPos);
			return UnleashedUtil.getViewVector(targetPos, 0.0F, this.getTarget().getYHeadRot() + yRot, 0, 0, this.getRandom().nextInt(10, 20));
		}
		return Vec3.ZERO;
    }
    
    public Vec3 findTeleportPos()
    {
    	return this.findTeleportPos(10, 20);
    }
    
    public Vec3 findTeleportPos(int minDist, int maxDist)
    {
		if(this.getTarget() != null)
		{
			this.setScaleDir(1);
			this.setEffectTick(0);
			float yRot = this.random.nextFloat() * 360.0F;
			return UnleashedUtil.getViewVector(this.getTarget().position().add(0.0F, 4.5F, 0.0F), 0.0F, this.getTarget().getYHeadRot() + yRot, 0, 0, this.getRandom().nextInt(minDist, maxDist));
		}
		return Vec3.ZERO;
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
    
    public void setClone(boolean value)
    {
    	this.entityData.set(IS_CLONE, value);
    }
    
    public boolean isClone()
    {
    	return this.entityData.get(IS_CLONE);
    }
    
    public void setVertical(boolean value)
    {
    	this.entityData.set(IS_VERTICAL, value);
    }
    
    public boolean isVertical()
    {
    	//vertical when: phase 3 death, deal time, orb shoot, clone summon;
    	return this.entityData.get(IS_VERTICAL);
    }
    
    public void setDealTime(boolean value)
    {
    	this.entityData.set(IS_DEAL_TIME, value);
    }
    
    public boolean isDealTime()
    {
    	return this.entityData.get(IS_DEAL_TIME);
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
    
    public void setTeleportPos(Vec3 pos)
    {
    	this.entityData.set(TELEPORT_POS, pos);
    }
    
    public Vec3 getTeleportPos()
    {
    	return this.entityData.get(TELEPORT_POS);
    }
}