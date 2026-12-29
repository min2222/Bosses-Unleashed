package com.min01.unleashed.capabilities;

import javax.annotation.Nullable;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.item.UnleashedItems;
import com.min01.unleashed.item.animator.DestroyerAnimator;
import com.min01.unleashed.item.animator.HarvesterAnimator;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;

@AutoRegisterCapability
public class PlayerAnimationCapability implements INBTSerializable<CompoundTag>
{
	public static final ResourceLocation ID = BossesUnleashed.location("player_animation");

	private final AnimationStateHolder stateHolder = new AnimationStateHolder();
	private LivingEntity entity;
	
	private DestroyerAnimator destroyerAnimator;
	private HarvesterAnimator harvesterAnimator;

	@Override
	public CompoundTag serializeNBT() 
	{
		CompoundTag tag = new CompoundTag();
		PlayerAnimator animator = this.getAnimator();
		if(animator != null)
		{
			animator.write();
		}
		return tag;
	}

	@Override
	public void deserializeNBT(CompoundTag nbt)
	{
		PlayerAnimator animator = this.getAnimator();
		if(animator != null)
		{
			animator.read(nbt);
		}
	}
	
	public void setEntity(LivingEntity entity)
	{
		this.entity = entity;
		this.setAnimator(entity);
	}
	
	public void setAnimator(LivingEntity entity)
	{
		this.destroyerAnimator = new DestroyerAnimator(this.stateHolder, entity);
		this.harvesterAnimator = new HarvesterAnimator(this.stateHolder, entity);
	}
	
	public void tick()
	{
		PlayerAnimator animator = this.getAnimator();
		if(animator != null)
		{
			animator.tick();
		}
	}
	
	public void setAnimationState(int state) 
	{
		PlayerAnimator animator = this.getAnimator();
		if(animator != null)
		{
			animator.setAnimationState(state);
		}
	}
	
	public int getAnimationState() 
	{
		PlayerAnimator animator = this.getAnimator();
		return animator != null ? animator.getAnimationState() : 0;
	}
	
	public void setAnimationTick(int tick) 
	{
		PlayerAnimator animator = this.getAnimator();
		if(animator != null)
		{
			animator.setAnimationTick(tick);
		}
	}
	
	public int getAnimationTick() 
	{
		PlayerAnimator animator = this.getAnimator();
		return animator != null ? animator.getAnimationTick() : 0;
	}
	
	public boolean isAnimationPlaying()
	{
		PlayerAnimator animator = this.getAnimator();
		return animator != null ? animator.isAnimationPlaying() : false;
	}
	
	@Nullable
	public PlayerAnimator getAnimator()
	{
		if(this.entity.isHolding(UnleashedItems.DESTROYER.get()))
		{
			return this.destroyerAnimator;
		}
		else if(this.entity.isHolding(UnleashedItems.HARVESTER.get()))
		{
			return this.harvesterAnimator;
		}
		return null;
	}
}