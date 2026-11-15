package com.min01.unleashed.capabilities;

import java.util.Optional;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.MiniJellyfishEntity;
import com.min01.unleashed.misc.UnleashedArmorMaterials;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateJellyfishCapabilityPacket;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.network.PacketDistributor;

public class JellyfishCapabilityImpl implements IJellyfishCapability
{
	public static final Capability<IJellyfishCapability> JELLYFISH = CapabilityManager.get(new CapabilityToken<>() {});
	
	private Optional<UUID> uuid = Optional.empty();
	
	@Override
	public CompoundTag serializeNBT() 
	{
		CompoundTag nbt = new CompoundTag();
		if(this.uuid.isPresent())
		{
			nbt.putUUID("JellyfishUUID", this.uuid.get());
		}
		return nbt;
	}

	@Override
	public void deserializeNBT(CompoundTag nbt)
	{
		if(nbt.contains("JellyfishUUID"))
		{
			this.uuid = Optional.of(nbt.getUUID("JellyfishUUID"));
		}
	}

	@Override
	public void tick(Player player) 
	{
		if(this.uuid.isPresent())
		{
			Entity entity = UnleashedUtil.getEntityByUUID(player.level, this.uuid.get());
			if(entity == null || !entity.isAlive())
			{
				this.uuid = Optional.empty();
				this.send(player);
			}
		}
	}
	
	@Override
	public void removeJellyfish(Player player)
	{
		if(this.uuid.isPresent())
		{
			Entity entity = UnleashedUtil.getEntityByUUID(player.level, this.uuid.get());
			if(entity != null)
			{
				entity.discard();
				this.uuid = Optional.empty();
				this.send(player);
			}
		}
	}
	
	@Override
	public void spawnJellyfish(Player player)
	{
		if(!this.uuid.isPresent())
		{
			if(UnleashedUtil.isArmorFullset(player, t -> t.getMaterial() == UnleashedArmorMaterials.CELESTIAL_JELLYFISH))
			{
				float yRot = player.getRandom().nextFloat() * 360.0F;
				Vec3 lookPos = UnleashedUtil.getViewVector(player.getEyePosition(), 0.0F, yRot, 0, 0, 2.5F);
				MiniJellyfishEntity jellyfish = new MiniJellyfishEntity(UnleashedEntities.MINI_JELLYFISH.get(), player.level);
				jellyfish.setPos(lookPos);
				jellyfish.setOwner(player);
				player.level.addFreshEntity(jellyfish);
				this.uuid = Optional.of(jellyfish.getUUID());
				this.send(player);
			}
		}
	}
	
	public void send(Player player)
	{
		if(!player.level.isClientSide)
		{
			UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new UpdateJellyfishCapabilityPacket(player.getUUID(), this.uuid));
		}
	}
	
	@Override
	public void setJellyfishUUID(Optional<UUID> optional) 
	{
		this.uuid = optional;
	}

	@Override
	public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) 
	{
		return JELLYFISH.orEmpty(cap, LazyOptional.of(() -> this));
	}
}