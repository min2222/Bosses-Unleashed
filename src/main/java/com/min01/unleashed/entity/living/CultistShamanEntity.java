package com.min01.unleashed.entity.living;

import com.min01.unleashed.api.ai.goal.LookAtTargetGoal;
import com.min01.unleashed.api.ai.goal.MoveToTargetGoal;
import com.min01.unleashed.api.entity.AbstractAnimatableMonster;
import com.min01.unleashed.entity.ai.goal.CultistShamanMeleeAttackGoal;
import com.min01.unleashed.entity.ai.goal.CultistShamanRangedAttackGoal;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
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
	public final AnimationState idleAnimationState = new AnimationState();
	public final AnimationState swingAnimationState = new AnimationState();
	public final AnimationState shootAnimationState = new AnimationState();
	public final AnimationState deathAnimationState = new AnimationState();
	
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
    	this.goalSelector.addGoal(1, new MoveToTargetGoal<>(this));
    	this.goalSelector.addGoal(1, new LookAtTargetGoal<>(this));
    	this.goalSelector.addGoal(0, new CultistShamanMeleeAttackGoal(this));
    	this.goalSelector.addGoal(0, new CultistShamanRangedAttackGoal(this));
    	this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
    	this.goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 1.0F));
    	this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
    	this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }
    
    @Override
    public void onAnimationStart(int animationState)
    {
		this.stopAllAnimationStates();
    	if(animationState == 0)
    	{
    		this.idleAnimationState.startIfStopped(this.tickCount);
    	}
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
    public boolean onAnimationEnd(int animationState)
    {
    	if(!this.isAlive())
    	{
    		if(this.level.isClientSide)
    		{
        		this.stopAllAnimationStates();
        		this.deathAnimationState.startIfStopped(this.tickCount);
    		}
    	}
    	return super.onAnimationEnd(animationState);
    }
    
    @Override
    public void stopAllAnimationStates()
    {
    	this.idleAnimationState.stop();
    	this.swingAnimationState.stop();
    	this.shootAnimationState.stop();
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
    public void die(DamageSource pDamageSource)
    {
    	super.die(pDamageSource);
    	if(this.level.isClientSide && !this.isAnimationPlaying())
    	{
    		this.stopAllAnimationStates();
    		this.deathAnimationState.startIfStopped(this.tickCount);
    	}
    }
    
    @Override
    protected void tickDeath() 
    {
    	++this.deathTime;
    	if(this.deathTime >= 60 && !this.level.isClientSide() && !this.isRemoved())
    	{
    		this.level.broadcastEntityEvent(this, (byte)60);
    		this.remove(Entity.RemovalReason.KILLED);
    	}
    }
}
