package com.min01.unleashed.capabilities;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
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
	
	private final List<PlayerAnimator> animators = new ArrayList<>();
	private final AnimationStateHolder stateHolder = new AnimationStateHolder();
	private LivingEntity entity;
	
	@Override
	public CompoundTag serializeNBT() 
	{
		CompoundTag tag = new CompoundTag();
		PlayerAnimator animator = this.getAnimator();
		if(animator != null)
		{
			animator.write(tag);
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
	}
	
	public void setAnimators()
	{
		this.addAnimator(new DestroyerAnimator(this.stateHolder, this.entity));
		this.addAnimator(new HarvesterAnimator(this.stateHolder, this.entity));
	}
	
	public void addAnimator(PlayerAnimator animator)
	{
		this.animators.add(animator);
	}
	
	public void tick()
	{
		this.animators.forEach(PlayerAnimator::tick);
	}
	
	public void reset()
	{
		this.animators.forEach(PlayerAnimator::reset);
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

	public List<PlayerAnimator> getAnimators()
	{
		return this.animators;
	}
	
	@Nullable
	public PlayerAnimator getAnimator()
	{
		for(PlayerAnimator animator : this.animators)
		{
			if(animator.canUse())
			{
				return animator;
			}
		}
		return null;
	}
}