package com.min01.unleashed.api.client;

import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateBossBarPacket;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.registries.ForgeRegistries;

public class ModdedBossEvent extends ServerBossEvent
{
	private final Entity entity;
	
	public ModdedBossEvent(Entity entity)
	{
		super(entity.getDisplayName(), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
		this.entity = entity;
	}
	
	@Override
    public void addPlayer(ServerPlayer serverPlayer) 
    {
    	UnleashedNetwork.sendToPlayer(new UpdateBossBarPacket(this.getId(), ForgeRegistries.ENTITY_TYPES.getKey(this.entity.getType()), false), serverPlayer);
        super.addPlayer(serverPlayer);
    }

    @Override
    public void removePlayer(ServerPlayer serverPlayer) 
    {
    	UnleashedNetwork.sendToPlayer(new UpdateBossBarPacket(this.getId(), ForgeRegistries.ENTITY_TYPES.getKey(this.entity.getType()), true), serverPlayer);
        super.removePlayer(serverPlayer);
    }
}
