package com.min01.unleashed.capabilities;

import java.util.Optional;
import java.util.UUID;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

@AutoRegisterCapability
public interface IJellyfishCapability extends ICapabilitySerializable<CompoundTag>
{
	ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "jellyfish");
	
	void tick(Player player);
	
	void setJellyfishUUID(Optional<UUID> optional);

	void spawnJellyfish(Player player);
	
	void removeJellyfish(Player player);
}
