package com.min01.unleashed.api.sound;

import net.minecraft.world.entity.player.Player;

public interface IBossMusic 
{
	boolean canHear(Player player);
	
	BossMusic getBossMusic();
}
