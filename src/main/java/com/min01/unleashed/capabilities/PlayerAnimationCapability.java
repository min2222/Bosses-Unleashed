package com.min01.unleashed.capabilities;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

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
import net.minecraft.world.item.Item;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;

@AutoRegisterCapability
public class PlayerAnimationCapability implements INBTSerializable<CompoundTag>
{
	public static final ResourceLocation ID = BossesUnleashed.location("player_animation");
	
	private final Map<Item, PlayerAnimator> animators = new HashMap<>();
	private final AnimationStateHolder stateHolder = new AnimationStateHolder();
	private LivingEntity entity;
	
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
	}
	
	public void setAnimators()
	{
		this.addAnimator(UnleashedItems.DESTROYER.get(), new DestroyerAnimator(this.stateHolder, this.entity));
		this.addAnimator(UnleashedItems.HARVESTER.get(), new HarvesterAnimator(this.stateHolder, this.entity));
	}
	
	public void addAnimator(Item item, PlayerAnimator animator)
	{
		this.animators.put(item, animator);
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
		for(Entry<Item, PlayerAnimator> entry : this.animators.entrySet())
		{
			Item item = entry.getKey();
			PlayerAnimator animator = entry.getValue();
			if(this.entity.isHolding(item))
			{
				return animator;
			}
			else
			{
				animator.reset();
			}
		}
		return null;
	}
}