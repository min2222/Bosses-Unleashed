package com.min01.unleashed.api.entity;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.CurrentAnimationState;
import com.min01.unleashed.api.client.ModelPartPos;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public abstract class AbstractAnimatableCreature extends PathfinderMob implements IAnimatable
{
	private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(AbstractAnimatableCreature.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ANIMATION_TICK = SynchedEntityData.defineId(AbstractAnimatableCreature.class, EntityDataSerializers.INT);

	protected final CurrentAnimationState currentState = new CurrentAnimationState();
	public final ModelPartPos modelPartPos = new ModelPartPos();
	
	public AbstractAnimatableCreature(EntityType<? extends PathfinderMob> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	protected void defineSynchedData() 
	{
		super.defineSynchedData();
		this.entityData.define(ANIMATION_STATE, 0);
		this.entityData.define(ANIMATION_TICK, 0);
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
		
    	if(this.getAnimationTick() > 0)
    	{
    		this.setAnimationTick(this.getAnimationTick() - 1);
    	}
    	
    	if(this.level.isClientSide)
    	{
    		this.onAnimationTick();
    	}
    	
    	if(this.getAnimationState() != 0 && this.getAnimationTick() <= 0)
		{
    		//return false to prevent state reset;
			if(this.onAnimationEnd(this.getAnimationState()))
			{
				this.setAnimationState(0);
			}
		}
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
	
    //server side only;
	public boolean hasValidTarget()
	{
		return this.getTarget() != null && this.getTarget().isAlive();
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
    public CurrentAnimationState getCurrentAnimation()
    {
    	return this.currentState;
    }
    
	@Override
	public ModelPartPos getModelPartPos()
	{
		return this.modelPartPos;
	}
}