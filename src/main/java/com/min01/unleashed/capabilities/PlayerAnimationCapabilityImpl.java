package com.min01.unleashed.capabilities;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.api.animation.IAnimatable;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.util.LazyOptional;

public class PlayerAnimationCapabilityImpl implements IPlayerAnimationCapability, IAnimatable
{
	public static final Capability<IPlayerAnimationCapability> PLAYER_ANIMATION = CapabilityManager.get(new CapabilityToken<>() {});

	private PlayerAnimation animation = new PlayerAnimation();
	
	@Override
	public CompoundTag serializeNBT() 
	{
		return this.animation.write();
	}

	@Override
	public void deserializeNBT(CompoundTag nbt)
	{
		this.animation.read(nbt);
	}
	
	@Override
	public void tick(LivingEntity entity, ItemStack stack)
	{
	    this.animation.onAnimationTick(entity, stack);
	}

	@Override
	public void setAnimationState(int state) 
	{
		this.animation.setAnimationState(state);
	}

	@Override
	public int getAnimationState() 
	{
		return this.animation.getAnimationState();
	}
	
	@Override
	public void setAnimationTick(int tick) 
	{
		this.animation.setAnimationTick(tick);
	}
	
	@Override
	public int getAnimationTick() 
	{
		return this.animation.getAnimationTick();
	}

	@Override
	public AnimationStateHolder getStateHolder()
	{
		return this.animation.getStateHolder();
	}
	
	@Override
	public void setAnimation(PlayerAnimation animation)
	{
		this.animation = animation;
	}
	
	@Override
	public PlayerAnimation getAnimation()
	{
		return this.animation;
	}
	
	@Override
	public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) 
	{
		return PLAYER_ANIMATION.orEmpty(cap, LazyOptional.of(() -> this));
	}
}
