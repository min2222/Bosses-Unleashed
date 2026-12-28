package com.min01.unleashed.capabilities;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.min01.unleashed.api.animation.item.IAnimatableItem;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;

public class UnleashedCapabilities
{
	public static final Capability<DashCapability> DASH = CapabilityManager.get(new CapabilityToken<>() {});
	public static final Capability<JellyfishCapability> JELLYFISH = CapabilityManager.get(new CapabilityToken<>() {});
	
	public static final Capability<ItemAnimationCapability> ITEM_ANIMATION = CapabilityManager.get(new CapabilityToken<>() {});
	public static final Capability<PlayerAnimationCapability> PLAYER_ANIMATION = CapabilityManager.get(new CapabilityToken<>() {});

	public static void onAttachItemStackCapabilities(AttachCapabilitiesEvent<ItemStack> event)
	{
		ItemStack stack = event.getObject();
		if(stack.getItem() instanceof IAnimatableItem)
		{
			event.addCapability(ItemAnimationCapability.ID, new ICapabilitySerializable<CompoundTag>()
			{
				private final LazyOptional<ItemAnimationCapability> inst = LazyOptional.of(() ->
				{
					ItemAnimationCapability cap = new ItemAnimationCapability();
					cap.setItemStack(event.getObject());
					return cap;
				});

				@NotNull
				@Override
				public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side)
				{
					return ITEM_ANIMATION.orEmpty(cap, this.inst.cast());
				}

				@Override
				public CompoundTag serializeNBT()
				{
					return this.inst.orElseThrow(NullPointerException::new).serializeNBT();
				}

				@Override
				public void deserializeNBT(CompoundTag nbt)
				{
					this.inst.orElseThrow(NullPointerException::new).deserializeNBT(nbt);
				}
			});
		}
	}

	public static void onAttachEntityCapabilities(AttachCapabilitiesEvent<Entity> event)
	{
		Entity entity = event.getObject();
		if(entity instanceof Player player)
		{
			event.addCapability(PlayerAnimationCapability.ID, new ICapabilitySerializable<CompoundTag>()
			{
				private final LazyOptional<PlayerAnimationCapability> inst = LazyOptional.of(() ->
				{
					PlayerAnimationCapability cap = new PlayerAnimationCapability();
					cap.setEntity(player);
					return cap;
				});

				@NotNull
				@Override
				public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side)
				{
					return PLAYER_ANIMATION.orEmpty(cap, this.inst.cast());
				}

				@Override
				public CompoundTag serializeNBT()
				{
					return this.inst.orElseThrow(NullPointerException::new).serializeNBT();
				}

				@Override
				public void deserializeNBT(CompoundTag nbt)
				{
					this.inst.orElseThrow(NullPointerException::new).deserializeNBT(nbt);
				}
			});
			event.addCapability(JellyfishCapability.ID, new ICapabilitySerializable<CompoundTag>()
			{
				private final LazyOptional<JellyfishCapability> inst = LazyOptional.of(() ->
				{
					JellyfishCapability cap = new JellyfishCapability();
					cap.setEntity(player);
					return cap;
				});

				@NotNull
				@Override
				public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side)
				{
					return JELLYFISH.orEmpty(cap, this.inst.cast());
				}

				@Override
				public CompoundTag serializeNBT()
				{
					return this.inst.orElseThrow(NullPointerException::new).serializeNBT();
				}

				@Override
				public void deserializeNBT(CompoundTag nbt)
				{
					this.inst.orElseThrow(NullPointerException::new).deserializeNBT(nbt);
				}
			});
			event.addCapability(DashCapability.ID, new ICapabilitySerializable<CompoundTag>()
			{
				private final LazyOptional<DashCapability> inst = LazyOptional.of(() -> 
				{
					DashCapability cap = new DashCapability();
					cap.setEntity(player);
					return cap;
				});

				@NotNull
				@Override
				public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side)
				{
					return DASH.orEmpty(cap, this.inst.cast());
				}

				@Override
				public CompoundTag serializeNBT()
				{
					return this.inst.orElseThrow(NullPointerException::new).serializeNBT();
				}

				@Override
				public void deserializeNBT(CompoundTag nbt)
				{
					this.inst.orElseThrow(NullPointerException::new).deserializeNBT(nbt);
				}
			});
		}
	}
}
