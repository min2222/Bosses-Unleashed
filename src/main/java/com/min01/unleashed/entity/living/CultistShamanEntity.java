package com.min01.unleashed.entity.living;

import com.min01.unleashed.api.ai.goal.LookAtTargetGoal;
import com.min01.unleashed.api.ai.goal.MoveToTargetGoal;
import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.entity.AbstractAnimatableMonster;
import com.min01.unleashed.entity.ai.goal.CultistShamanMeleeAttackGoal;
import com.min01.unleashed.entity.ai.goal.CultistShamanRangedAttackGoal;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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
	public final AdvancedAnimationState idleAnimationState = new AdvancedAnimationState().idle();
	public final AdvancedAnimationState walkAnimationState = new AdvancedAnimationState().walk().factor(2.5F);
	public final AdvancedAnimationState swingAnimationState = new AdvancedAnimationState();
	public final AdvancedAnimationState shootAnimationState = new AdvancedAnimationState();
	public final AdvancedAnimationState deathAnimationState = new AdvancedAnimationState();
	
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
    public void onAnimationStart(int animationState)
    {
		this.stopAllAnimationStates();
    	if(animationState == 1)
    	{
    		this.swingAnimationState.startIfStopped(this.tickCount);
    	}
    	if(animationState == 2)
    	{
    		this.shootAnimationState.startIfStopped(this.tickCount);
    	}
    }
    
    @Override
    public void onAnimationTick()
    {
    	//update first;
    	this.idleAnimationState.update(this);
    	this.walkAnimationState.update(this);
    	
    	this.idleAnimationState.startIfStopped(this.tickCount);
    	this.walkAnimationState.startIfStopped(this.tickCount);
    	
    	this.swingAnimationState.update(this);
    	this.shootAnimationState.update(this);
    	this.deathAnimationState.update(this);
    }
    
    @Override
    public void stopAllAnimationStates()
    {
    	this.swingAnimationState.stop();
    	this.shootAnimationState.stop();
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
    protected void tickDeath() 
    {
    	++this.deathTime;
    	if(this.deathTime >= this.convertToTick(3.0F) && !this.level.isClientSide && !this.isRemoved())
    	{
    		this.level.broadcastEntityEvent(this, (byte) 60);
    		this.remove(Entity.RemovalReason.KILLED);
    	}
    }
}
