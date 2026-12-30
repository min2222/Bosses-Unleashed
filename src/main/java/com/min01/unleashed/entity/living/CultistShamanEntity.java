package com.min01.unleashed.entity.living;

import com.min01.unleashed.api.ai.goal.LookAtTargetGoal;
import com.min01.unleashed.api.ai.goal.MoveToTargetGoal;
import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.entity.animatable.AbstractAnimatableMonster;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.entity.ai.goal.CultistShamanMeleeAttackGoal;
import com.min01.unleashed.entity.ai.goal.CultistShamanRangedAttackGoal;
import com.min01.unleashed.sound.UnleashedSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class CultistShamanEntity extends AbstractAnimatableMonster
{
	public final AdvancedAnimationState idleAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState walkAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState swingAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState shootAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState deathAnimationState = new AdvancedAnimationState(this);
	
	public CultistShamanEntity(EntityType<? extends Monster> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
	}
	
    public static AttributeSupplier.Builder createAttributes()
    {
        return Monster.createMonsterAttributes()
        		.add(Attributes.MAX_HEALTH, 50.0F)
        		.add(Attributes.ATTACK_DAMAGE, 8.0F)
        		.add(Attributes.FOLLOW_RANGE, 32.0F)
    			.add(Attributes.MOVEMENT_SPEED, 0.2F);
    }
    
    @Override
    public void registerGoals() 
    {
    	this.goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 1.0F));
    	this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
    	this.goalSelector.addGoal(1, new MoveToTargetGoal<>(this));
    	this.goalSelector.addGoal(1, new LookAtTargetGoal<>(this));
    	this.goalSelector.addGoal(0, new CultistShamanMeleeAttackGoal(this));
    	this.goalSelector.addGoal(0, new CultistShamanRangedAttackGoal(this));
    	this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
    	this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }
    
    @Override
    public void onAnimationTick()
    {
    	this.idleAnimationState.animateWhen(!this.isAnimationPlaying() && !this.walkAnimation.isMoving() && this.isAlive(), this.tickCount);
    	this.walkAnimationState.animateWhen(!this.isAnimationPlaying() && this.walkAnimation.isMoving() && this.isAlive(), this.tickCount);
    	
    	this.swingAnimationState.animateWhen(this.isAnimationPlaying(1) && this.isAlive(), this.tickCount);
    	this.shootAnimationState.animateWhen(this.isAnimationPlaying(2) && this.isAlive(), this.tickCount);
		this.deathAnimationState.animateWhen(!this.isAlive(), this.tickCount);
    }

    //copy of super method, increased from 2.0F -> 2.5F;
    @Override
    public double getMeleeAttackRangeSqr(LivingEntity pEntity)
    {
        return this.getBbWidth() * 2.5F * this.getBbWidth() * 2.5F + pEntity.getBbWidth();
    }
    
    @Override
    protected void tickDeath() 
    {
    	++this.deathTime;
    	if(this.deathTime == 15)
    	{
    		this.playSound(UnleashedSounds.CULTIST_DEATH.get());
    	}
    	if(this.deathTime >= CommonUtil.convertToTick(3.0F) && !this.level.isClientSide && !this.isRemoved())
    	{
    		this.level.broadcastEntityEvent(this, (byte) 60);
    		this.remove(Entity.RemovalReason.KILLED);
    	}
    }
    
    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource)
    {
    	return UnleashedSounds.CULTIST_HURT.get();
    }
}
