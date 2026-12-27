package com.min01.unleashed.capabilities;

import java.util.Optional;
import java.util.UUID;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;

@AutoRegisterCapability
public interface IJellyfishCapability extends INBTSerializable<CompoundTag>
{
	ResourceLocation ID = BossesUnleashed.location("jellyfish");
	
	void setEntity(LivingEntity entity);
	
	void tick();

	void setJellyfishUUID(Optional<UUID> optional);
	
	Optional<UUID> getJellyfishUUID();
}
