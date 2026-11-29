package com.min01.unleashed.entity.living;

import java.util.List;

import javax.annotation.Nullable;

import org.joml.Quaternionf;

import com.min01.unleashed.api.ai.goal.LookAtTargetGoal;
import com.min01.unleashed.api.ai.goal.MoveToTargetGoal;
import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.client.ModdedBossEvent;
import com.min01.unleashed.api.entity.AbstractAnimatableMonster;
import com.min01.unleashed.api.sound.BossMusic;
import com.min01.unleashed.api.sound.BossMusicPlayer;
import com.min01.unleashed.api.sound.IBossMusic;
import com.min01.unleashed.api.util.Laser;
import com.min01.unleashed.api.util.Laser.LaserHitResult;
import com.min01.unleashed.entity.ai.goal.NoxFireBreathGoal;
import com.min01.unleashed.entity.ai.goal.NoxFireballGoal;
import com.min01.unleashed.entity.ai.goal.NoxSmashGoal;
import com.min01.unleashed.entity.ai.goal.NoxSwingGoal;
import com.min01.unleashed.entity.ai.goal.NoxTornadoGoal;
import com.min01.unleashed.entity.ai.navigation.NoSpinGroundPathNavigation;
import com.min01.unleashed.misc.UnleashedDamageTypes;
import com.min01.unleashed.particle.OverrideParticleOption;
import com.min01.unleashed.particle.UnleashedParticles;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class NoxEntity extends AbstractAnimatableMonster implements IBossMusic
{
	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(NoxEntity.class, EntityDataSerializers.INT);

	public final ModdedBossEvent bossEvent;
	
	public final AdvancedAnimationState idleAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState moveAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState swingAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState hitCombo2AnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState hitCombo3AnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState hitCombo4AnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState smashAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState orbShootAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState laserStartAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState laserShootingAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState laserEndAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState phase2AnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState tornadoStartAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState tornadoSpinningAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState deathAnimationState = new AdvancedAnimationState(this);
	
	public NoxEntity(EntityType<? extends Monster> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
        this.setPathfindingMalus(BlockPathTypes.LAVA, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_OTHER, 8.0F);
        this.setPathfindingMalus(BlockPathTypes.POWDER_SNOW, 8.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.UNPASSABLE_RAIL, 0.0F);
        this.setMaxUpStep(1.5F);
        
		this.bossEvent = new ModdedBossEvent(this);

		this.modelPartPos.addPos("groin", Vec3.ZERO);
		this.modelPartPos.addPos("eye", Vec3.ZERO);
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
    			.add(Attributes.MOVEMENT_SPEED, 0.36F);
    }
    
    @Override
    protected void registerGoals()
    {
    	this.goalSelector.addGoal(1, new MoveToTargetGoal<>(this));
    	this.goalSelector.addGoal(1, new LookAtTargetGoal<>(this));
    	this.goalSelector.addGoal(0, new NoxSwingGoal(this));
    	this.goalSelector.addGoal(0, new NoxSmashGoal(this));
    	this.goalSelector.addGoal(0, new NoxFireballGoal(this));
    	this.goalSelector.addGoal(0, new NoxFireBreathGoal(this));
    	this.goalSelector.addGoal(0, new NoxTornadoGoal(this));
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
		if(!this.level.isClientSide)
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
		//phase2 transition;
		if(!this.isAnimationPlaying(10))
		{
			if(this.getPhase() < 1 && this.getHealth() <= this.getMaxHealth() / 2.0F)
			{
				this.setHealth(this.getMaxHealth() / 2.0F);
				this.setAnimationState(10);
				this.setAnimationTick(this.convertToTick(7.0F));
			}
		}
		else if(this.getAnimationTick() == 55)
		{
			this.setPhase(1);
			this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(14.0D);
		}
		//breath attack;
		if(this.isAnimationPlaying(8))
		{
    		UnleashedUtil.syncBodyToHead(this);
       		Vec3 start = this.modelPartPos.getPos("groin");
       		LaserHitResult laserHit = Laser.raytrace(this.level, start, this.getXRot(), this.getYHeadRot(), 30.0F, 1.5F, t -> t != this && !t.isAlliedTo(this), this);
       		laserHit.entities.forEach(t ->
       		{
       			if(t.hurt(UnleashedDamageTypes.arcanaFlame(this.level.registryAccess()), 2.5F))
       			{
       				t.setSecondsOnFire(2);
       			}
       		});
       		//TODO improvement;
			if(this.level.isClientSide)
			{
				Vec3 collidePos = laserHit.collidePos;
				BlockHitResult blockHit = laserHit.blockHit;
				Direction direction = blockHit.getDirection();
				Quaternionf rotation = direction.getRotation();
				float xRot = (float) Math.toRadians(rotation.x);
				float yRot = (float) Math.toRadians(rotation.y);
				float zRot = (float) Math.toRadians(rotation.z);
				
				for(int i = 0; i < 30; i++)
				{
					this.spawnParticleRay(start, collidePos.subtract(start).normalize(), start.distanceTo(collidePos), 0.1F, 0.25F, 0.15F);
				}
				
				if(this.tickCount % 5 == 0)
				{
					for(int i = 0; i < 30; i++)
					{
						double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
						double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
						
						double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
						double motionZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
						
						Vec3 motion = new Vec3(motionX, 0.0F, motionZ).zRot(zRot).yRot(yRot).xRot(xRot);
						Vec3 offset = new Vec3(offsetX, 0, offsetZ);
						this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.ARCANA_FLAME.get()), collidePos.x + offset.x, collidePos.y + 0.1F + offset.y, collidePos.z + offset.z, motion.x, motion.y, motion.z);
					}
				}
			}
		}
    	//tornado attack;
    	if(this.isAnimationPlaying(12))
    	{
    		if(this.tickCount % 5 == 0)
    		{
    			double speed = 0.1F;
    			if(this.getTarget() != null)
    			{
    				speed = UnleashedUtil.getSpeedToward(this, this.position(), this.getTarget().position());
    			}
        		UnleashedUtil.dashToward(this, Math.min(speed, 0.75F), 0);
    		}
    		AABB aabb = AABB.ofSize(this.getEyePosition().subtract(0.0F, 1.0F, 0.0F), 3.5F, 3.5F, 3.5F);
    		//debug
    		//UnleashedUtil.spawnDebugParticle(this.level, aabb);
			List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, aabb, t -> t != this && !t.isAlliedTo(this));
			list.forEach(t -> 
			{
				this.doHurtTarget(t);
			});
    	}
    }
    
    //https://github.com/Binaris00/ElectroblobsWizardryRedux/blob/master/common/src/main/java/com/binaris/wizardry/content/spell/abstr/RaySpell.java#L270
    protected void spawnParticleRay(Vec3 origin, Vec3 direction, double distance, float particleSpacing, float particleJitter, float particleVelocity) 
    {
        Vec3 velocity = direction.scale(particleVelocity);
        for(double d = particleSpacing; d <= distance; d += particleSpacing)
        {
        	double x = origin.x + d * direction.x + particleJitter * (this.level.random.nextDouble() * 2 - 1);
        	double y = origin.y + d * direction.y + particleJitter * (this.level.random.nextDouble() * 2 - 1);
        	double z = origin.z + d * direction.z + particleJitter * (this.level.random.nextDouble() * 2 - 1);
        	this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.ARCANA_FLAME.get()), x, y, z, velocity.x, velocity.y, velocity.z);
        }
    }
    
    @Override
    public void onAnimationTick()
    {
    	float threshold = 2.5000003E-2F;
    	this.idleAnimationState.animateWhen((!this.isAnimationPlaying() || this.isAnimationPlaying(-1)) && !UnleashedUtil.isMoving(this, threshold) && this.isAlive(), this.tickCount);
    	this.moveAnimationState.animateWhen(!this.isAnimationPlaying() && UnleashedUtil.isMoving(this, threshold) && this.isAlive(), this.tickCount);
    	
    	this.swingAnimationState.animateWhen(this.isAnimationPlaying(1) && this.isAlive(), this.tickCount);
    	this.hitCombo2AnimationState.animateWhen(this.isAnimationPlaying(2) && this.isAlive(), this.tickCount);
    	this.hitCombo3AnimationState.animateWhen(this.isAnimationPlaying(3) && this.isAlive(), this.tickCount);
    	this.hitCombo4AnimationState.animateWhen(this.isAnimationPlaying(4) && this.isAlive(), this.tickCount);
    	this.smashAnimationState.animateWhen(this.isAnimationPlaying(5) && this.isAlive(), this.tickCount);
    	this.orbShootAnimationState.animateWhen(this.isAnimationPlaying(6) && this.isAlive(), this.tickCount);
    	this.laserStartAnimationState.animateWhen(this.isAnimationPlaying(7) && this.isAlive(), this.tickCount);
    	this.laserShootingAnimationState.animateWhen(this.isAnimationPlaying(8) && this.isAlive(), this.tickCount);
    	this.laserEndAnimationState.animateWhen(this.isAnimationPlaying(9) && this.isAlive(), this.tickCount);
    	this.phase2AnimationState.animateWhen(this.isAnimationPlaying(10) && this.isAlive(), this.tickCount);
    	this.tornadoStartAnimationState.animateWhen(this.isAnimationPlaying(11) && this.isAlive(), this.tickCount);
    	this.tornadoSpinningAnimationState.animateWhen(this.isAnimationPlaying(12) && this.isAlive(), this.tickCount);
    	this.deathAnimationState.animateWhen(!this.isAlive(), this.tickCount);
    }
    
    @Override
    public boolean onAnimationEnd(int animationState) 
    {
    	//spawning;
    	if(animationState == -1)
    	{
        	this.bossEvent.setVisible(true);
    		this.setNoAi(false);
    	}
    	//breath start;
    	if(animationState == 7)
    	{
    		this.setAnimationState(8);
    		this.setAnimationTick(this.convertToTick(6.25F));
    		return false;
    	}
    	//breath end;
    	if(animationState == 8)
    	{
    		this.setAnimationState(9);
    		this.setAnimationTick(this.convertToTick(0.75F));
    		return false;
    	}
    	//tornado start;
    	if(animationState == 11)
    	{
    		this.setAnimationState(12);
    		this.setAnimationTick(this.convertToTick(6.0F));
    		return false;
    	}
    	return super.onAnimationEnd(animationState);
    }
    
    @Override
    public boolean hurt(DamageSource pSource, float pAmount) 
    {
    	UnleashedUtil.cancelWalkAnim(this);
    	if(!pSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
    	{
    		//phase2;
    		if(this.isAnimationPlaying(10))
    		{
        		return false;
    		}
    	}
    	return super.hurt(pSource, pAmount);
    }
    
    @Override
    public boolean canUse()
    {
		//phase2;
		if(this.isAnimationPlaying(10))
		{
    		return false;
		}
    	return super.canUse();
    }
    
    @Override
    protected void tickDeath()
    {
    	++this.deathTime;
    	if(this.deathTime >= this.convertToTick(2.25F) && !this.level.isClientSide && !this.isRemoved()) 
    	{
    		this.level.broadcastEntityEvent(this, (byte) 60);
    		this.remove(Entity.RemovalReason.KILLED);
    	}
    }
    
    @Override
    public boolean removeWhenFarAway(double pDistanceToClosestPlayer)
    {
    	return false;
    }
    
    @Override
    public boolean canMove()
    {
    	if(this.isAnimationPlaying())
    	{
    		return false;
    	}
    	return super.canMove();
    }
    
    @Override
    public boolean canLook()
    {
    	if(this.isAnimationPlaying(10))
    	{
    		return false;
    	}
    	return super.canLook();
    }
    
    @Override
    public void lookAtTarget()
    {
		if(this.isAnimationPlaying(8))
		{
			float maxRot = 1.0F;
			this.lookAt(this.getTarget(), maxRot, maxRot);
			this.getLookControl().setLookAt(this.getTarget(), maxRot, maxRot);
			return;
		}
    	super.lookAtTarget();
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
    public void handleEntityEvent(byte pId)
    {
    	super.handleEntityEvent(pId);
    	//smash attack;
       	if(pId == 98)
    	{
    		Vec3 pos = this.modelPartPos.getPos("eye");
			for(int i = 0; i < 100; i++)
			{
				double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 1.5F;
				double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 1.5F;

				this.level.addAlwaysVisibleParticle(new BlockParticleOption(UnleashedParticles.DUST_PILLAR.get(), this.level.getBlockState(BlockPos.containing(pos).below())), pos.x + offsetX, this.getY() + 0.5F, pos.z + offsetZ, 0.0F, 0.0F, 0.0F);
			}
			
			for(int i = 0; i < 30; i++)
			{
				double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				
				double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				double motionZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.3F;
				
				this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.ARCANA_FLAME.get()), pos.x + offsetX, this.getY() + 0.5F, pos.z + offsetZ, motionX, 0.0F, motionZ);
			}
    	}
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
	public BossMusic getBossMusic()
	{
		return BossMusicPlayer.NOX_MUSIC;
	}
	
	@Override
	protected PathNavigation createNavigation(Level pLevel)
	{
		return new NoSpinGroundPathNavigation(this, pLevel);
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
    	this.setAnimationTick(120);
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
    	SINGLE(30, 15, 50, 1, new int[][] {{14, 2}}),
    	COMBO2(80, 15, 45, 2, new int[][] {{16, 2}, {60, 2}}),
    	COMBO3(80, 15, 35, 3, new int[][] {{14, 2}, {30, 2}, {52, 2}}),
    	COMBO4(100, 15, 25, 4, new int[][] {{14, 2}, {30, 2}, {52, 2}, {80, 2}});
    	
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