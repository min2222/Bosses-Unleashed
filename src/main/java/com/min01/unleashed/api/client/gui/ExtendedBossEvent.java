package com.min01.unleashed.api.client.gui;

import java.util.UUID;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.LivingEntity;

public class ExtendedBossEvent extends ServerBossEvent
{
	private final LivingEntity entity;
	
	public ExtendedBossEvent(LivingEntity entity)
	{
		super(entity.getDisplayName(), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
		this.entity = entity;
	}
	
	//override to entity uuid;
	@Override
	public UUID getId()
	{
		return this.entity.getUUID();
	}
	
    public void update()
    {
        this.setProgress(this.entity.getHealth() / this.entity.getMaxHealth());
        this.setName(this.entity.getDisplayName());
    }
}
