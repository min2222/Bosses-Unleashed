package com.min01.unleashed.api.sound;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public interface IBossMusic 
{
	default Mob boss()
	{
		return (Mob) this;
	}
	
	default boolean canHear(Player player)
	{
		return player != null && this.boss().canAttack(player) && this.boss().distanceTo(player) < 2500;
	}
	
	BossMusic getBossMusic();
}
