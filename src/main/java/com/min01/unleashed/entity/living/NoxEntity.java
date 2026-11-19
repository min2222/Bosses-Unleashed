package com.min01.unleashed.entity.living;

import java.util.List;

import javax.annotation.Nullable;

import com.min01.unleashed.api.ai.goal.LookAtTargetGoal;
import com.min01.unleashed.api.ai.goal.MoveToTargetGoal;
import com.min01.unleashed.api.client.ModdedBossEvent;
import com.min01.unleashed.api.client.TrailEffect;
import com.min01.unleashed.api.entity.AbstractAnimatableMonster;
import com.min01.unleashed.api.sound.BossMusic;
import com.min01.unleashed.api.sound.BossMusicPlayer;
import com.min01.unleashed.api.sound.IBossMusic;
import com.min01.unleashed.entity.ai.goal.NoxSmashGoal;
import com.min01.unleashed.entity.ai.goal.NoxSwingGoal;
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
import net.minecraft.world.entity.AnimationState;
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

public class NoxEntity extends AbstractAnimatableMonster implements IBossMusic
{
	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(NoxEntity.class, EntityDataSerializers.INT);

	public final ModdedBossEvent bossEvent;
    public final TrailEffect trail = new TrailEffect(1.0F, 3.0F);
	
	public final AnimationState idleAnimationState = new AnimationState();
	public final AnimationState dashAnimationState = new AnimationState();
	public final AnimationState swingAnimationState = new AnimationState();
	public final AnimationState hitCombo2AnimationState = new AnimationState();
	public final AnimationState hitCombo3AnimationState = new AnimationState();
	public final AnimationState hitCombo4AnimationState = new AnimationState();
	public final AnimationState smashAnimationState = new AnimationState();
	public final AnimationState orbShootAnimationState = new AnimationState();
	public final AnimationState laserStartAnimationState = new AnimationState();
	public final AnimationState laserShootingAnimationState = new AnimationState();
	public final AnimationState laserEndAnimationState = new AnimationState();
	public final AnimationState phase2AnimationState = new AnimationState();
	public final AnimationState tornadoStartAnimationState = new AnimationState();
	public final AnimationState tornadoSpinningAnimationState = new AnimationState();
	public final AnimationState tornadoEndAnimationState = new AnimationState();
	public final AnimationState deathAnimationState = new AnimationState();
	
	public NoxEntity(EntityType<? extends Monster> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
		this.setPathfindingMalus(BlockPathTypes.UNPASSABLE_RAIL, 0.0F);
		this.setPathfindingMalus(BlockPathTypes.POWDER_SNOW, 0.0F);
		this.setPathfindingMalus(BlockPathTypes.BLOCKED, 0.0F);
		this.bossEvent = new ModdedBossEvent(this);

		this.modelPartPos.addPos("weapon", new Vec3(0.0F, 0.0F, -1.8F));
		this.modelPartPos.addPos("weapon2", new Vec3(0.0F, 0.0F, -2.25F));
		this.modelPartPos.addPos("groin", Vec3.ZERO);
		this.modelPartPos.addPos("eye", new Vec3(0.0F, -1.0F, 0.0F));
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
    			.add(Attributes.MOVEMENT_SPEED, 0.3F);
    }
    
    @Override
    protected void registerGoals()
    {
    	super.registerGoals();
    	this.goalSelector.addGoal(1, new MoveToTargetGoal<>(this));
    	this.goalSelector.addGoal(1, new LookAtTargetGoal<>(this));
    	//this.goalSelector.addGoal(0, new NoxDashGoal(this));
    	this.goalSelector.addGoal(0, new NoxSwingGoal(this));
    	this.goalSelector.addGoal(0, new NoxSmashGoal(this));
    	//this.goalSelector.addGoal(0, new NoxShootOrbGoal(this));
    	//this.goalSelector.addGoal(0, new NoxShootLaserGoal(this));
    	//this.goalSelector.addGoal(0, new NoxTornadoGoal(this));
    	//this.goalSelector.addGoal(0, new NoxPhase2Goal(this));
    	this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
    	this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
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
            Vec3 modelPos = this.modelPartPos.getPos("eye");
            this.trail.update(modelPos);
		}
		else
		{
			if(this.getTarget() instanceof Player)
			{
	            this.level.broadcastEntityEvent(this, (byte) 99);
			}
			else
			{
	            this.level.broadcastEntityEvent(this, (byte) 100);
			}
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
    public void onAnimationStart(int animationState)
    {
		this.stopAllAnimationStates();
    	if(animationState == -1)
    	{
    		this.idleAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 0)
    	{
    		this.idleAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 1)
    	{
    		this.dashAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 2)
    	{
    		this.swingAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 3)
    	{
    		this.hitCombo2AnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 4)
    	{
    		this.hitCombo3AnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 5)
    	{
    		this.smashAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 6)
    	{
    		this.orbShootAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 7)
    	{
    		this.laserStartAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 8)
    	{
    		this.laserShootingAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 9)
    	{
    		this.laserEndAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 10)
    	{
    		this.phase2AnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 11)
    	{
    		this.tornadoStartAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 12)
    	{
    		this.tornadoSpinningAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 13)
    	{
    		this.hitCombo4AnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 14)
    	{
    		this.tornadoEndAnimationState.startIfStopped(this.tickCount);
    	}
    }
    
    @Override
    public void stopAllAnimationStates()
    {
    	this.idleAnimationState.stop();
    	this.dashAnimationState.stop();
    	this.swingAnimationState.stop();
    	this.hitCombo2AnimationState.stop();
    	this.hitCombo3AnimationState.stop();
    	this.smashAnimationState.stop();
    	this.orbShootAnimationState.stop();
    	this.laserStartAnimationState.stop();
    	this.laserShootingAnimationState.stop();
    	this.laserEndAnimationState.stop();
    	this.phase2AnimationState.stop();
    	this.tornadoStartAnimationState.stop();
    	this.tornadoSpinningAnimationState.stop();
    	this.tornadoEndAnimationState.stop();
    	this.hitCombo4AnimationState.stop();
    }
    
    @Override
    public boolean onAnimationEnd(int animationState) 
    {
    	if(animationState == -1)
    	{
        	this.bossEvent.setVisible(true);
    		this.setNoAi(false);
    		return false;
    	}
    	if(animationState == 8)
    	{
    		this.setAnimationState(9);
    		this.setAnimationTick(15);
    		return false;
    	}
    	if(animationState == 11)
    	{
    		this.setAnimationState(12);
    		this.setAnimationTick(120);
    		return false;
    	}
    	if(animationState == 12)
    	{
    		this.setAnimationState(14);
    		this.setAnimationTick(6);
    		return false;
    	}
    	return super.onAnimationEnd(animationState);
    }
    
    @Override
    public void die(DamageSource pDamageSource)
    {
    	super.die(pDamageSource);
    	if(this.level.isClientSide)
    	{
    		this.stopAllAnimationStates();
    		this.deathAnimationState.startIfStopped(this.tickCount);
    	}
    }
    
    @Override
    public void onAddedToWorld()
    {
    	super.onAddedToWorld();
    	if(this.level.isClientSide)
    	{
    		this.idleAnimationState.startIfStopped(this.tickCount);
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
    public boolean hurt(DamageSource pSource, float pAmount) 
    {
    	UnleashedUtil.cancelWalkAnim(this);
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
    protected void tickDeath() 
    {
    	++this.deathTime;
    	if(this.deathTime >= 45 && !this.level.isClientSide() && !this.isRemoved()) 
    	{
    		this.level.broadcastEntityEvent(this, (byte)60);
    		this.remove(Entity.RemovalReason.KILLED);
    	}
    }
	
	@Override
	public BossMusic getBossMusic()
	{
		return BossMusicPlayer.NOX_MUSIC;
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
    
    public void spawn()
    {
    	this.setAnimationState(-1);
    	this.setAnimationTick(30);
    	this.bossEvent.setVisible(false);
    	this.setNoAi(true);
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
    	SINGLE(23, 20, 40, 2, new int[][] {{6, 2}}),
    	COMBO2(80, 25, 30, 3, new int[][] {{16, 2}, {60, 2}}),
    	COMBO3(80, 25, 25, 4, new int[][] {{14, 4}, {30, 4}, {52, 4}}),
    	COMBO4(100, 30, 20, 13, new int[][] {{14, 4}, {30, 4}, {52, 4}, {80, 4}});
    	
    	private final int duration;
    	private final int interval;
    	private final int weight;
    	private final int animationState;
    	private final int[][] tick;
    	
    	private SwingType(int duration, int interval, int weight, int animationState, int[][] tick)
    	{
    		this.duration = duration;
    		this.interval = interval;
    		this.weight = weight;
    		this.animationState = animationState;
    		this.tick = tick;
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
    	
    	public int[][] getTick()
    	{
    		return this.tick;
    	}
    	
    	//https://stackoverflow.com/questions/11250154/choosing-an-element-from-at-random-from-an-array-with-specific-probabilities-per
    	public static SwingType getRandom(NoxEntity nox)
    	{
    		RandomSource random = nox.getRandom();
    	    int totalWeight = 0;
    	    for(SwingType type : SwingType.values())
    	    {
    	    	totalWeight += type.weight;
    	    }
    	    int index = random.nextInt(totalWeight);
    	    for(SwingType type : SwingType.values())
    	    {
    	    	if(type == COMBO4 && nox.getPhase() < 1)
    	    	{
    	    		continue;
    	    	}
    	    	if(index < type.weight)
    	    	{
    	    		return type;
    	    	}
    	    	index -= type.weight;
    	    }
    		return SINGLE;
    	}
    }
}