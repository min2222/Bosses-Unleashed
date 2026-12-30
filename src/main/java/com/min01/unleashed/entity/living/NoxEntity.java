package com.min01.unleashed.entity.living;

import java.util.List;

import com.min01.unleashed.api.ai.goal.LookAtTargetGoal;
import com.min01.unleashed.api.ai.goal.MoveToTargetGoal;
import com.min01.unleashed.api.ai.navigation.AdvancedGroundPathNavigation;
import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.client.IBoss;
import com.min01.unleashed.api.client.IModelPartPos;
import com.min01.unleashed.api.client.ModelPartPos;
import com.min01.unleashed.api.client.gui.BossBar;
import com.min01.unleashed.api.client.gui.ExtendedBossEvent;
import com.min01.unleashed.api.entity.animatable.AbstractAnimatableMonster;
import com.min01.unleashed.api.misc.Raytrace;
import com.min01.unleashed.api.misc.Raytrace.RayHitResult;
import com.min01.unleashed.api.particle.OverrideParticleOption;
import com.min01.unleashed.api.sound.BossMusicPlayer;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.effect.UnleashedMobEffects;
import com.min01.unleashed.entity.ai.goal.NoxFireBreathGoal;
import com.min01.unleashed.entity.ai.goal.NoxFireballGoal;
import com.min01.unleashed.entity.ai.goal.NoxSmashGoal;
import com.min01.unleashed.entity.ai.goal.NoxSwingGoal;
import com.min01.unleashed.entity.ai.goal.NoxTornadoGoal;
import com.min01.unleashed.misc.UnleashedBossBars;
import com.min01.unleashed.misc.UnleashedDamageTypes;
import com.min01.unleashed.particle.UnleashedParticles;
import com.min01.unleashed.sound.UnleashedSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NoxEntity extends AbstractAnimatableMonster implements IBoss, IModelPartPos
{
	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(NoxEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> IS_EMBER = SynchedEntityData.defineId(NoxEntity.class, EntityDataSerializers.BOOLEAN);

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
	
	protected final ExtendedBossEvent bossEvent;
	protected final ModelPartPos modelPartPos = new ModelPartPos();
	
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
        
		this.bossEvent = new ExtendedBossEvent(this);
	}
	
    public static AttributeSupplier.Builder createAttributes()
    {
        return Monster.createMonsterAttributes()
        		.add(Attributes.MAX_HEALTH, 450.0F)
        		.add(Attributes.ATTACK_DAMAGE, 8.0F)
        		.add(Attributes.FOLLOW_RANGE, 150.0F)
        		.add(Attributes.ARMOR, 10.0F)
        		.add(Attributes.ARMOR_TOUGHNESS, 10.0F)
        		.add(Attributes.KNOCKBACK_RESISTANCE, 1.0F)
    			.add(Attributes.MOVEMENT_SPEED, 0.36F);
    }
    
    @Override
    protected void defineSynchedData() 
    {
    	super.defineSynchedData();
    	this.entityData.define(PHASE, 0);
    	this.entityData.define(IS_EMBER, false);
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
    public void tick() 
    {
    	super.tick();
		if(this.getTarget() instanceof Player)
		{
            this.level.broadcastEntityEvent(this, (byte) 99);
		}
		//ember state;
		if(this.isEmber())
		{
			if(this.level.isClientSide)
			{
				Vec3 pos = this.modelPartPos.getPos("weapon");
				int count = 5;
				float radius = 0.3F;
				
				if(this.getPhase() > 0)
				{
					pos = this.modelPartPos.getPos("weapon2");
					count = 10;
					radius = 0.5F;
				}
				
				for(int i = 0; i < count; i++)
				{
					double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * radius;
					double offsetY = (this.random.nextDouble() - this.random.nextDouble()) * radius;
					double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * radius;
					
					double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.1F;
					double motionY = this.random.nextDouble() * 0.3F;
					double motionZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.1F;
					
					this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.EMBER.get(), 6), pos.x + offsetX, pos.y + offsetY, pos.z + offsetZ, motionX, motionY, motionZ);
				}
			}
		}
		if(this.isAlive())
		{
			//phase2 transition;
			if(!this.isAnimationPlaying(10))
			{
				if(this.getPhase() < 1 && this.getHealth() <= this.getMaxHealth() / 2.0F)
				{
					//clamp health;
					this.setHealth(this.getMaxHealth() / 2.0F);
					this.setAnimationState(10);
					this.setAnimationTick(CommonUtil.convertToTick(7.0F));
				}
			}
			else
			{
				int passedTick = this.getPassedTick(CommonUtil.convertToTick(7.0F));
				if(passedTick == 20)
				{
					this.playSound(UnleashedSounds.NOX_PHASE2.get(), 5.0F, 1.0F);
				}
				if(passedTick == CommonUtil.convertToTick(4.3F))
				{
					if(this.level.isClientSide)
					{
			       		Vec3 pos = this.modelPartPos.getPos("groin");
						for(int i = 0; i < 30; i++)
						{
							double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
							double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
							
							double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.1F;
							double motionY = this.random.nextDouble() * 0.3F;
							double motionZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.1F;
							
							this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.EMBER.get()), pos.x + offsetX, pos.y, pos.z + offsetZ, motionX, motionY, motionZ);
						}
					}
					this.setPhase(1);
					this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(14.0D);
				}
			}
			//fireball;
			if(this.isAnimationPlaying(6))
			{
				if(this.getPassedTick(CommonUtil.convertToTick(1.75F)) <= CommonUtil.convertToTick(0.75F))
				{
					if(this.level.isClientSide)
					{
			       		Vec3 pos = this.modelPartPos.getPos("breath");
						for(int i = 0; i < 30; i++)
						{
							double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 1.5F;
							double offsetY = (this.random.nextDouble() - this.random.nextDouble()) * 1.5F;
							double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 1.5F;

							Vec3 start = pos.add(offsetX, offsetY, offsetZ);
							Vec3 motion = CommonUtil.getVectorToward(start, pos, 0.2F);
							
							this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.EMBER.get(), 4), start.x, start.y, start.z, motion.x, motion.y, motion.z);
						}
					}
				}
			}
			//breath start;
			if(this.isAnimationPlaying(7))
			{
				if(this.level.isClientSide)
				{
		       		Vec3 pos = this.modelPartPos.getPos("breath");
					for(int i = 0; i < 15; i++)
					{
						double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 1.25F;
						double offsetY = (this.random.nextDouble() - this.random.nextDouble()) * 1.25F;
						double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 1.25F;

						Vec3 start = pos.add(offsetX, offsetY, offsetZ);
						Vec3 motion = CommonUtil.getVectorToward(start, pos, 0.2F);
						
						this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.EMBER.get(), 4), start.x, start.y, start.z, motion.x, motion.y, motion.z);
					}
				}
			}
			//breath attack;
			if(this.isAnimationPlaying(8))
			{
	    		CommonUtil.syncBodyToHead(this);
	       		Vec3 start = this.modelPartPos.getPos("groin");
	       		RayHitResult rayHit = Raytrace.raytrace(this.level, start, this.getXRot(), this.getYHeadRot(), 30.0F, 0.1F, t -> t != this && !t.isAlliedTo(this), this);
	       		rayHit.entities.forEach(t ->
	       		{
	       			if(t.hurt(UnleashedDamageTypes.ember(this.level.registryAccess()), UnleashedConfig.noxBreathDamage.get().floatValue()))
	       			{
	       				t.setSecondsOnFire(UnleashedConfig.noxBreathFireDuration.get());
	       			}
	       		});
				if(this.level.isClientSide)
				{
					float yRot = (float) Math.toRadians(-this.yBodyRot + 180.0F);
					//start;
					for(int i = 0; i < 10; i++)
					{
						double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
						double offsetY = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
						double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;

						double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
						double motionY = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
						double motionZ = this.random.nextDouble() * 0.2F;
						
						Vec3 offset = new Vec3(offsetX, offsetY + 0.5F, offsetZ - 0.5F).yRot(yRot);
						Vec3 motion = new Vec3(motionX, motionY, motionZ).yRot(yRot);

						this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.EMBER.get()), start.x + offset.x, start.y + offset.y, start.z + offset.z, motion.x, motion.y, motion.z);
					}

					Vec3 collidePos = rayHit.collidePos;
					Vec3 direction = CommonUtil.getVectorToward(start, collidePos, 1.0F);
					
					float spacing = 0.5F;
					
					//ray;
			        for(float dist = spacing; dist <= start.distanceTo(collidePos); dist += spacing)
			        {
			        	Vec3 pos = start.add(direction.scale(dist));
						for(int i = 0; i < 10; i++)
						{
							double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
							double offsetY = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
							double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.35F;
							
							double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.25F;
							double motionY = (this.random.nextDouble() - this.random.nextDouble()) * 0.25F;
							double motionZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.25F;

							Vec3 offset = new Vec3(offsetX, offsetY + 0.5F, offsetZ + 0.25F).yRot(yRot);
							Vec3 motion = new Vec3(motionX, motionY, motionZ - 0.7F).yRot(yRot);
				        	
				        	this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.EMBER.get()), pos.x + offset.x, pos.y + offset.y, pos.z + offset.z, motion.x, motion.y, motion.z);	
						}
			        }
				}
				if(this.tickCount % 40 == 0)
				{
					this.playSound(UnleashedSounds.NOX_BREATH.get(), 5.0F, 1.0F);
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
	    				speed = CommonUtil.getSpeedToward(this, this.position(), this.getTarget().position());
	    			}
	        		CommonUtil.dashToward(this, Math.min(speed, 0.6F), 0);
	    		}
	    		AABB aabb = AABB.ofSize(this.getEyePosition().subtract(0.0F, 1.0F, 0.0F), 3.5F, 3.5F, 3.5F);
	    		//debug
	    		//CommonUtil.spawnDebugParticle(this.level, aabb);
				List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, aabb, t -> t != this && !t.isAlliedTo(this));
				list.forEach(t -> 
				{
					this.doHurtTarget(t);
				});
				
				if(this.tickCount % 5 == 0)
				{
					this.playSound(UnleashedSounds.NOX_SWING.get(), 5.0F, 1.0F);
				}
	    	}
		}
    }
    
    @Override
    public void onAnimationTick()
    {
    	double threshold = 2.5000003E-2D;
    	this.idleAnimationState.animateWhen((!this.isAnimationPlaying() || this.isAnimationPlaying(-1)) && !CommonUtil.isMoving(this, threshold) && this.isAlive(), this.tickCount);
    	this.moveAnimationState.animateWhen(!this.isAnimationPlaying() && CommonUtil.isMoving(this, threshold) && this.isAlive(), this.tickCount);
    	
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
    	//reset ember flag;
    	this.setEmber(false);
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
    		this.setAnimationTick(CommonUtil.convertToTick(6.25F));
    		return false;
    	}
    	//breath end;
    	if(animationState == 8)
    	{
    		this.setAnimationState(9);
    		this.setAnimationTick(CommonUtil.convertToTick(0.75F));
    		return false;
    	}
    	//tornado start;
    	if(animationState == 11)
    	{
    		this.setAnimationState(12);
    		this.setAnimationTick(CommonUtil.convertToTick(6.0F));
    		return false;
    	}
    	return super.onAnimationEnd(animationState);
    }
    
    @Override
    public boolean hurt(DamageSource pSource, float pAmount) 
    {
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
    public boolean doHurtTarget(Entity pEntity)
    {
    	boolean flag = super.doHurtTarget(pEntity);
		if(pEntity instanceof LivingEntity living && this.isEmber() && flag)
		{
    		living.setSecondsOnFire(UnleashedConfig.noxEmberFireDuration.get());
			CommonUtil.inflictMobEffect(living, UnleashedMobEffects.CURSE_OF_EMBER.get(), CommonUtil.convertToTick(UnleashedConfig.noxEmberDuration.get().floatValue()), UnleashedConfig.noxMaxEmberStack.get());
		}
    	return flag;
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
    	if(this.deathTime == 30)
    	{
    		this.playSound(SoundEvents.FIRECHARGE_USE, 3.0F, 1.0F);
    	}
    	if(this.deathTime >= 30)
    	{
			for(int i = 0; i < 60; i++)
			{
				double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 0.8F;
				double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.8F;
				
				double motionX = (this.random.nextDouble() - this.random.nextDouble()) * 0.05F;
				double motionY = this.random.nextDouble() * 0.5F;
				double motionZ = (this.random.nextDouble() - this.random.nextDouble()) * 0.05F;
				
				this.level.addAlwaysVisibleParticle(new OverrideParticleOption(UnleashedParticles.EMBER.get()), this.getX() + offsetX, this.getY() + 1.5F, this.getZ() + offsetZ, motionX, motionY, motionZ);
			}
    	}
    	if(this.deathTime >= CommonUtil.convertToTick(2.25F) && !this.level.isClientSide && !this.isRemoved()) 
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
    public boolean canMoveToTarget()
    {
    	if(this.isAnimationPlaying())
    	{
    		return false;
    	}
    	return super.canMoveToTarget();
    }
    
    @Override
    public boolean canLookAtTarget()
    {
    	if(this.isAnimationPlaying(10))
    	{
    		return false;
    	}
    	return super.canLookAtTarget();
    }
    
    @Override
    public void lookAtTarget()
    {
    	//slow rotation for breath;
		if(this.isAnimationPlaying(8))
		{
			float maxRot = 0.5F;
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
        this.bossEvent.update();
    }
    
	@Override
    public void handleEntityEvent(byte pId)
    {
    	super.handleEntityEvent(pId);
    	//smash attack and last hit of combo 4;
       	if(pId == 98)
    	{
    		Vec3 pos = this.getWeaponPos();
			BlockPos blockPos = this.getOnPos(0.2F);
			BlockState blockState = this.level.getBlockState(blockPos);
			for(int i = 0; i < 100; i++)
			{
				double offsetX = (this.random.nextDouble() - this.random.nextDouble()) * 1.5F;
				double offsetZ = (this.random.nextDouble() - this.random.nextDouble()) * 1.5F;

				this.level.addAlwaysVisibleParticle(new BlockParticleOption(UnleashedParticles.DUST_PILLAR.get(), blockState), pos.x + offsetX, this.getY() + 0.5F, pos.z + offsetZ, 0.0F, 0.0F, 0.0F);
			}
			ParticleOptions particle = UnleashedParticles.SHOCKWAVE.get();
			if(this.getPhase() > 0)
			{
				particle = UnleashedParticles.CRACK.get();
			}
			this.level.addAlwaysVisibleParticle(particle, pos.x, this.getY() + 0.05F, pos.z, 0.0F, 0.0F, 0.0F);
    	}
    	if(pId == 99)
    	{
            BossMusicPlayer.play(this);
    	}
    }
	
	@Override
	public ModelPartPos getModelPartPos()
	{
		return this.modelPartPos;
	}
	
	@Override
	public BossBar getBossBar()
	{
		return UnleashedBossBars.NOX;
	}
	
	@Override
	public SoundEvent getBossMusic()
	{
		return UnleashedSounds.BLASPHEMY.get();
	}
	
	@Override
	protected SoundEvent getHurtSound(DamageSource pDamageSource)
	{
		return UnleashedSounds.NOX_HURT.get();
	}
	
	@Override
	protected SoundEvent getDeathSound()
	{
		return UnleashedSounds.NOX_DEATH.get();
	}
	
	@Override
	protected PathNavigation createNavigation(Level pLevel)
	{
		return new AdvancedGroundPathNavigation(this, pLevel);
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
    	pCompound.putBoolean("isEmber", this.isEmber());
    }
    
    @Override
    public void readAdditionalSaveData(CompoundTag pCompound)
    {
    	super.readAdditionalSaveData(pCompound);
    	this.setPhase(pCompound.getInt("Phase"));
    	this.setEmber(pCompound.getBoolean("isEmber"));
        if(this.hasCustomName()) 
        {
        	this.bossEvent.setName(this.getDisplayName());
        }
    }
    
    public Vec3 getWeaponPos()
    {
    	if(this.getPhase() > 0)
    	{
    		return this.modelPartPos.getPos("weapon2");
    	}
    	return this.modelPartPos.getPos("eye");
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
    
    public void setEmber(boolean value)
    {
    	this.entityData.set(IS_EMBER, value);
    }
    
    public boolean isEmber()
    {
    	return this.entityData.get(IS_EMBER);
    }
}