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
	public static final Capability<IDashCapability> DASH = CapabilityManager.get(new CapabilityToken<>() {});
	public static final Capability<IJellyfishCapability> JELLYFISH = CapabilityManager.get(new CapabilityToken<>() {});
	
	public static final Capability<IItemAnimationCapability> ITEM_ANIMATION = CapabilityManager.get(new CapabilityToken<>() {});
	public static final Capability<IPlayerAnimationCapability> PLAYER_ANIMATION = CapabilityManager.get(new CapabilityToken<>() {});

	public static void onAttachItemStackCapabilities(AttachCapabilitiesEvent<ItemStack> event)
	{
		ItemStack stack = event.getObject();
		if(stack.getItem() instanceof IAnimatableItem)
		{
			event.addCapability(ItemAnimationCapabilityImpl.ID, new ICapabilitySerializable<CompoundTag>()
			{
				private final LazyOptional<IItemAnimationCapability> inst = LazyOptional.of(() ->
				{
					ItemAnimationCapabilityImpl impl = new ItemAnimationCapabilityImpl();
					impl.setItemStack(event.getObject());
					return impl;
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
			event.addCapability(PlayerAnimationCapabilityImpl.ID, new ICapabilitySerializable<CompoundTag>()
			{
				private final LazyOptional<IPlayerAnimationCapability> inst = LazyOptional.of(() ->
				{
					PlayerAnimationCapabilityImpl impl = new PlayerAnimationCapabilityImpl();
					impl.setEntity(player);
					return impl;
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
			event.addCapability(JellyfishCapabilityImpl.ID, new ICapabilitySerializable<CompoundTag>()
			{
				private final LazyOptional<IJellyfishCapability> inst = LazyOptional.of(() ->
				{
					JellyfishCapabilityImpl impl = new JellyfishCapabilityImpl();
					impl.setEntity(player);
					return impl;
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
			event.addCapability(DashCapabilityImpl.ID, new ICapabilitySerializable<CompoundTag>()
			{
				private final LazyOptional<IDashCapability> inst = LazyOptional.of(() -> 
				{
					DashCapabilityImpl impl = new DashCapabilityImpl();
					impl.setEntity(player);
					return impl;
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
