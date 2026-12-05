package com.min01.unleashed.api.client;

import com.min01.unleashed.api.client.gui.BossBar;
import com.min01.unleashed.api.entity.animatable.AbstractAnimatableMonster;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;

public interface IBoss 
{
	default AbstractAnimatableMonster boss()
	{
		return (AbstractAnimatableMonster) this;
	}
	
	default boolean canHear(Player player)
	{
		if(this.boss().isSilent())
		{
			return false;
		}
		return this.boss().distanceTo(player) < 2500.0F && this.boss().hasValidTarget();
	}
	
	default BossBar getBossBar()
	{
		return null;
	}
	
	default SoundEvent getBossMusic()
	{
		return null;
	}
}