package com.min01.unleashed.entity.living;

import com.min01.unleashed.api.ai.goal.LookAtTargetGoal;
import com.min01.unleashed.api.ai.goal.MoveToTargetGoal;
import com.min01.unleashed.api.animation.LerpingAnimationState;
import com.min01.unleashed.api.entity.AbstractAnimatableMonster;
import com.min01.unleashed.entity.ai.goal.CultistShamanMeleeAttackGoal;
import com.min01.unleashed.entity.ai.goal.CultistShamanRangedAttackGoal;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class CultistShamanEntity extends AbstractAnimatableMonster
{
	public final LerpingAnimationState idleAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState walkingAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState swingAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState shootAnimationState = new LerpingAnimationState();
	public final LerpingAnimationState deathAnimationState = new LerpingAnimationState();
	
	public CultistShamanEntity(EntityType<? extends Monster> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
		this.animationEntries.addWalkEntry(this.walkingAnimationState, 2.5F);
		this.animationEntries.addExtraEntry(this.swingAnimationState);
		this.animationEntries.addExtraEntry(this.shootAnimationState);
		this.animationEntries.addExtraEntry(this.deathAnimationState);
	}
	
    public static AttributeSupplier.Builder createAttributes()
    {
        return Monster.createMonsterAttributes()
        		.add(Attributes.MAX_HEALTH, 50.0F)
        		.add(Attributes.ATTACK_DAMAGE, 8.0F)
        		.add(Attributes.FOLLOW_RANGE, 32.0F)
    			.add(Attributes.MOVEMENT_SPEED, 0.24F);
    }
    
    @Override
    public void registerGoals() 
    {
    	super.registerGoals();
    	this.goalSelector.addGoal(0, new MoveToTargetGoal<>(this));
    	this.goalSelector.addGoal(0, new LookAtTargetGoal<>(this));
    	this.goalSelector.addGoal(0, new CultistShamanMeleeAttackGoal(this));
    	this.goalSelector.addGoal(0, new CultistShamanRangedAttackGoal(this));
    	this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
    	this.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }
    
    @Override
    public void tick() 
    {
    	super.tick();
    	if(this.level.isClientSide)
    	{
    		this.idleAnimationState.updateWhen(this.getAnimationState() == 0 && this.isAlive(), this.tickCount);
    		this.walkingAnimationState.updateWhen(this.isAlive(), this.tickCount);
    		this.swingAnimationState.updateWhen(this.isAnimationPlaying(1) && this.isAlive(), this.tickCount);
    		this.shootAnimationState.updateWhen(this.isAnimationPlaying(2) && this.isAlive(), this.tickCount);
    		this.deathAnimationState.updateWhen(this.deathTime > 0, this.tickCount);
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
