package com.min01.unleashed.entity.living;

import java.util.List;
import java.util.function.BiPredicate;

import javax.annotation.Nullable;

import com.min01.unleashed.api.ai.goal.LookAtTargetGoal;
import com.min01.unleashed.api.ai.goal.MoveToTargetGoal;
import com.min01.unleashed.api.animation.LerpingAnimationState;
import com.min01.unleashed.api.client.ModdedBossEvent;
import com.min01.unleashed.api.entity.AbstractAnimatableMonster;
import com.min01.unleashed.entity.ai.goal.NoxDashGoal;
import com.min01.unleashed.entity.ai.goal.NoxPhase2Goal;
import com.min01.unleashed.entity.ai.goal.NoxShootLaserGoal;
import com.min01.unleashed.entity.ai.goal.NoxShootOrbGoal;
import com.min01.unleashed.entity.ai.goal.NoxSmashGoal;
import com.min01.unleashed.entity.ai.goal.NoxSwingGoal;
import com.min01.unleashed.entity.ai.goal.NoxTornadoGoal;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NoxEntity extends AbstractAnimatableMonster
{
	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(NoxEntity.class, EntityDataSerializers.INT);

	public final ModdedBossEvent bossEvent;
	
	public final LerpingAnimationState idleAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState moveAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState dashAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState swingAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState hitCombo2AnimationState = new LerpingAnimationState();
	public final LerpingAnimationState hitCombo3AnimationState = new LerpingAnimationState().snapRotation();
	public final LerpingAnimationState hitCombo4AnimationState = new LerpingAnimationState().snapRotation();
	public final LerpingAnimationState smashAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState orbShootAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState laserStartAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState laserShootingAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState laserEndAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState phase2AnimationState = new LerpingAnimationState();
	public final LerpingAnimationState tornadoStartAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState tornadoSpinningAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState deathAnimationState = new LerpingAnimationState();
	
	public NoxEntity(EntityType<? extends Monster> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
		this.setPathfindingMalus(BlockPathTypes.UNPASSABLE_RAIL, 0.0F);
		this.setPathfindingMalus(BlockPathTypes.POWDER_SNOW, 0.0F);
		this.setPathfindingMalus(BlockPathTypes.BLOCKED, 0.0F);
		this.idleAnimationState.snapFactor();
		this.bossEvent = new ModdedBossEvent(this);
		
		this.animationEntries.addWalkEntry(this.moveAnimationState, 2.5F);
		this.animationEntries.addExtraEntry(this.dashAnimationState);
		this.animationEntries.addExtraEntry(this.swingAnimationState);
		this.animationEntries.addExtraEntry(this.hitCombo2AnimationState);
		this.animationEntries.addExtraEntry(this.hitCombo3AnimationState);
		this.animationEntries.addExtraEntry(this.hitCombo4AnimationState);
		this.animationEntries.addExtraEntry(this.smashAnimationState);
		this.animationEntries.addExtraEntry(this.orbShootAnimationState);
		this.animationEntries.addExtraEntry(this.laserStartAnimationState);
		this.animationEntries.addExtraEntry(this.laserShootingAnimationState);
		this.animationEntries.addExtraEntry(this.laserEndAnimationState);
		this.animationEntries.addExtraEntry(this.phase2AnimationState);
		this.animationEntries.addExtraEntry(this.tornadoStartAnimationState);
		this.animationEntries.addExtraEntry(this.tornadoSpinningAnimationState);

		this.modelPartPos.addPos("weapon", Vec3.ZERO);
		this.modelPartPos.addPos("weapon2", Vec3.ZERO);
		this.modelPartPos.addPos("groin", Vec3.ZERO);
	}
	
    public static AttributeSupplier.Builder createAttributes()
    {
        return Monster.createMonsterAttributes()
        		.add(Attributes.MAX_HEALTH, 450.0F)
        		.add(Attributes.ATTACK_DAMAGE, 10.0F)
        		.add(Attributes.FOLLOW_RANGE, 150.0F)
        		.add(Attributes.ARMOR, 20.0F)
        		.add(Attributes.ARMOR_TOUGHNESS, 20.0F)
        		.add(Attributes.KNOCKBACK_RESISTANCE, 1.0F)
    			.add(Attributes.MOVEMENT_SPEED, 0.26F);
    }
    
    @Override
    protected void registerGoals()
    {
    	super.registerGoals();
    	this.goalSelector.addGoal(0, new MoveToTargetGoal<>(this));
    	this.goalSelector.addGoal(0, new LookAtTargetGoal<>(this));
    	this.goalSelector.addGoal(0, new NoxDashGoal(this));
    	this.goalSelector.addGoal(0, new NoxSwingGoal(this));
    	this.goalSelector.addGoal(0, new NoxSmashGoal(this));
    	this.goalSelector.addGoal(0, new NoxShootOrbGoal(this));
    	this.goalSelector.addGoal(0, new NoxShootLaserGoal(this));
    	this.goalSelector.addGoal(0, new NoxTornadoGoal(this));
    	this.goalSelector.addGoal(0, new NoxPhase2Goal(this));
    	this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
    	this.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }
    
    @Override
    protected void defineSynchedData() 
    {
    	super.defineSynchedData();
    	this.entityData.define(PHASE, 0);
    }
    
    @Override
    public void tick() 
    {
    	super.tick();
    	if(this.level.isClientSide)
    	{
    		this.idleAnimationState.updateWhen(this.getAnimationState() == 0 && this.isAlive(), this.tickCount);
    		this.moveAnimationState.updateWhen(this.isAlive(), this.tickCount);
    		this.dashAnimationState.updateWhen(this.isAnimationPlaying(1) && this.isAlive(), this.tickCount);
    		this.swingAnimationState.updateWhen(this.isAnimationPlaying(2) && this.isAlive(), this.tickCount);
    		this.hitCombo2AnimationState.updateWhen(this.isAnimationPlaying(3) && this.isAlive(), this.tickCount);
    		this.hitCombo3AnimationState.updateWhen(this.isAnimationPlaying(4) && this.isAlive(), this.tickCount);
    		this.hitCombo4AnimationState.updateWhen(this.isAnimationPlaying(13) && this.isAlive(), this.tickCount);
    		this.smashAnimationState.updateWhen(this.isAnimationPlaying(5) && this.isAlive(), this.tickCount);
    		this.orbShootAnimationState.updateWhen(this.isAnimationPlaying(6) && this.isAlive(), this.tickCount);
    		this.laserStartAnimationState.updateWhen(this.isAnimationPlaying(7) && this.isAlive(), this.tickCount);
    		this.laserShootingAnimationState.updateWhen(this.isAnimationPlaying(8) && this.isAlive(), this.tickCount);
    		this.laserEndAnimationState.updateWhen(this.isAnimationPlaying(9) && this.isAlive(), this.tickCount);
    		this.phase2AnimationState.updateWhen(this.isAnimationPlaying(10) && this.isAlive(), this.tickCount);
    		this.tornadoStartAnimationState.updateWhen(this.isAnimationPlaying(11) && this.isAlive(), this.tickCount);
    		this.tornadoSpinningAnimationState.updateWhen(this.isAnimationPlaying(12) && this.isAlive(), this.tickCount);
    		this.deathAnimationState.updateWhen(this.deathTime > 0, this.tickCount);
    	}
    	if(this.isAnimationPlaying())
    	{
			this.yBodyRot = this.yHeadRot;
    	}
    	if(this.isAnimationPlaying(12))
    	{
			Vec3 pos = this.modelPartPos.getPos("weapon2");
			float size = 2.5F;
			List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, new AABB(-size, -size, -size, size, size, size).move(pos), t -> t != this && !t.isAlliedTo(this));
			list.forEach(t -> 
			{
				this.doHurtTarget(t);
			});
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
    public void lookAtTarget() 
    {
    	if(this.isAnimationPlaying(8))
    	{
    		this.getLookControl().setLookAt(this.getTarget(), 0.5F, 0.5F);
    		return;
    	}
    	super.lookAtTarget();
    }
    
    @Override
    public boolean hurt(DamageSource pSource, float pAmount) 
    {
    	if(!UnleashedUtil.isMoving(this))
    	{
        	this.walkAnimation.setSpeed(0.0F);
    	}
    	if(!pSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
    	{
    		if(this.isAnimationPlaying(10))
    		{
        		return false;
    		}
    	}
    	return super.hurt(pSource, pAmount);
    }
    
    @Override
    public boolean onAnimationEnd(int animationState) 
    {
    	if(animationState == 8)
    	{
    		this.setAnimationState(9);
    		this.setAnimationTick(15);
    		return false;
    	}
    	return super.onAnimationEnd(animationState);
    }
    
    @Override
    protected void tickDeath() 
    {
    	++this.deathTime;
    	if(this.deathTime >= 20 && !this.level.isClientSide() && !this.isRemoved()) 
    	{
    		this.level.broadcastEntityEvent(this, (byte)60);
    		this.remove(Entity.RemovalReason.KILLED);
    	}
    }
    
    @Override
    public boolean isPushable()
    {
    	return false;
    }
    
    @Override
    public void push(Entity pEntity) 
    {
    	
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
        this.bossEvent.addPlayer(pServerPlayer);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer pServerPlayer)
    {
    	super.stopSeenByPlayer(pServerPlayer);
    	this.bossEvent.removePlayer(pServerPlayer);
    }
    
    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) 
    {
    	super.addAdditionalSaveData(pCompound);
    	pCompound.putInt("Phase", this.getPhase());
    }
    
    @Override
    public void readAdditionalSaveData(CompoundTag pCompound)
    {
    	super.readAdditionalSaveData(pCompound);
    	this.setPhase(pCompound.getInt("Phase"));
        if(this.hasCustomName()) 
        {
        	this.bossEvent.setName(this.getDisplayName());
        }
    }
    
    public void setPhase(int value)
    {
    	this.entityData.set(PHASE, value);
    }
    
    public int getPhase()
    {
    	return this.entityData.get(PHASE);
    }
    
    public static enum SwingType
    {
    	SINGLE(23, 20, 2, (animationTick, duration) -> 
    	{
    		return animationTick <= duration - 8 && animationTick >= duration - 10;
    	}),
    	COMBO2(80, 25, 3, (animationTick, duration) -> 
    	{
    		boolean hit1 = animationTick <= duration - 18 && animationTick >= duration - 20;
    		boolean hit2 = animationTick <= duration - 60 && animationTick >= duration - 62;
    		return hit1 || hit2;
    	}),
    	COMBO3(80, 25, 4, (animationTick, duration) -> 
    	{
    		boolean hit1 = animationTick <= duration - 14 && animationTick >= duration - 16;
    		boolean hit2 = animationTick <= duration - 30 && animationTick >= duration - 32;
    		boolean hit3 = animationTick <= duration - 52 && animationTick >= duration - 60;
    		return hit1 || hit2 || hit3;
    	}),
    	COMBO4(100, 30, 13, (animationTick, duration) -> 
    	{
    		boolean hit1 = animationTick <= duration - 14 && animationTick >= duration - 16;
    		boolean hit2 = animationTick <= duration - 30 && animationTick >= duration - 32;
    		boolean hit3 = animationTick <= duration - 52 && animationTick >= duration - 60;
    		boolean hit4 = animationTick <= duration - 80 && animationTick >= duration - 85;
    		return hit1 || hit2 || hit3 || hit4;
    	});
    	
    	private final int duration;
    	private final int interval;
    	private final int animationState;
    	private final BiPredicate<Integer, Integer> damagePredicate;
    	
    	private SwingType(int duration, int interval, int animationState, BiPredicate<Integer, Integer> damagePredicate)
    	{
    		this.duration = duration;
    		this.interval = interval;
    		this.animationState = animationState;
    		this.damagePredicate = damagePredicate;
		}
    	
    	public static SwingType getRandom(NoxEntity nox)
    	{
    		RandomSource random = nox.getRandom();
    		if(random.nextFloat() <= 0.3F)
    		{
    			return SINGLE;
    		}
    		else if(random.nextFloat() <= 0.2F)
    		{
    			return COMBO2;
    		}
    		else if(random.nextFloat() <= 0.2F)
    		{
    			return COMBO3;
    		}
    		else if(nox.getPhase() >= 1 && random.nextFloat() <= 0.3F)
    		{
    			return COMBO4;
    		}
    		return SINGLE;
    	}
    	
    	public int getDuration() 
    	{
			return this.duration;
		}
    	
    	public int getInterval()
    	{
    		return this.interval;
    	}
    	
    	public int getAnimationState()
    	{
    		return this.animationState;
    	}
    	
    	public boolean test(int animationTick, int duration)
    	{
			return this.damagePredicate.test(animationTick, duration);
		}
    }
}