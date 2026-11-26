package com.min01.unleashed.api.entity;

import com.min01.unleashed.api.client.ModelPartPos;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.WalkAnimationState;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public abstract class AbstractAnimatableMonster extends Monster implements IAnimatable
{
	private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(AbstractAnimatableMonster.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ANIMATION_TICK = SynchedEntityData.defineId(AbstractAnimatableMonster.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> IS_TARGET_VALID = SynchedEntityData.defineId(AbstractAnimatableMonster.class, EntityDataSerializers.BOOLEAN);

	public final ModelPartPos modelPartPos = new ModelPartPos();
	
	public final WalkAnimationState animationState = new WalkAnimationState();
	public final WalkAnimationState deathState = new WalkAnimationState();
	
	public AbstractAnimatableMonster(EntityType<? extends Monster> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	protected void defineSynchedData() 
	{
		super.defineSynchedData();
		this.entityData.define(ANIMATION_STATE, 0);
		this.entityData.define(ANIMATION_TICK, 0);
		this.entityData.define(IS_TARGET_VALID, false);
	}
    
    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> pKey)
    {
    	super.onSyncedDataUpdated(pKey);
    	if(pKey.equals(ANIMATION_STATE))
    	{
    		this.onAnimationStart(this.getAnimationState());
    	}
    }
    
    @Override
    public void tick()
    {
    	super.tick();
    	
		if(!this.level.isClientSide)
		{
			this.setTargetValid(this.getTarget() != null && this.getTarget().isAlive());
		}
		
    	if(this.getAnimationTick() > 0)
    	{
    		this.setAnimationTick(this.getAnimationTick() - 1);
    	}
    	
    	if(this.getAnimationState() != 0 && this.getAnimationTick() <= 0)
		{
			if(this.onAnimationEnd(this.getAnimationState()))
			{
				this.setAnimationState(0);
			}
		}
    	this.updateAnimation(this.animationState, this.getAnimationTick());
    	this.updateAnimation(this.deathState, this.deathTime);
    }
    
    //same logic with LivingEntity#updateWalkAnimation;
    public void updateAnimation(WalkAnimationState state, float tick)
    {
        float speed = Math.min(tick * 4.0F, 1.0F);
        state.update(speed, 0.4F);
    }
	
    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) 
    {
    	super.readAdditionalSaveData(pCompound);
    	this.setAnimationTick(pCompound.getInt("AnimationTick"));
    	this.setAnimationState(pCompound.getInt("AnimationState"));
    }
    
    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) 
    {
    	super.addAdditionalSaveData(pCompound);
    	pCompound.putInt("AnimationTick", this.getAnimationTick());
    	pCompound.putInt("AnimationState", this.getAnimationState());
    }
	
	public void setTargetValid(boolean value)
	{
		this.entityData.set(IS_TARGET_VALID, value);
	}
	
	public boolean isTargetValid()
	{
		return this.entityData.get(IS_TARGET_VALID);
	}
	
	public boolean isAnimationPlaying(int state)
	{
		return this.getAnimationState() == state && this.isAnimationPlaying();
	}

	public void setAnimationState(int state)
	{
		this.entityData.set(ANIMATION_STATE, state);
	}
	
	public int getAnimationState()
	{
		return this.entityData.get(ANIMATION_STATE);
	}
	
	@Override
	public void setAnimationTick(int tick) 
	{
		this.entityData.set(ANIMATION_TICK, tick);
	}
	
	@Override
	public int getAnimationTick() 
	{
		return this.entityData.get(ANIMATION_TICK);
	}
	
	@Override
	public ModelPartPos getModelPartPos()
	{
		return this.modelPartPos;
	}
}