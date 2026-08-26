package com.min01.unleashed.api.sound;

import java.util.ArrayList;
import java.util.List;

import com.min01.unleashed.config.UnleashedConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.LogicalSide;

//https://github.com/BobMowzie/MowziesMobs-Public/blob/1.20/src/main/java/com/bobmowzie/mowziesmobs/client/sound/BossMusicPlayer.java
public class BossMusicPlayer
{
	public static final List<BossMusic> BOSS_MUSICS = new ArrayList<>();
    public static BossMusic CURRENT;

    public static <T extends Mob & IBossMusic> void play(T entity)
    {
    	if(!UnleashedConfig.bossMusic.get())
    	{
    		return;
    	}
    	Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if(player != null && entity.isAlive())
        {
            BossMusic music = entity.getBossMusic();
            if(music != null)
            {
                if(CURRENT != null)
                {
                    float volume = minecraft.options.getSoundSourceVolume(SoundSource.RECORDS);
                    if(volume <= 0) 
                    {
                        CURRENT = null;
                    }
                    else if(CURRENT.getBoss() == entity && !entity.canHear(player)) 
                    {
                    	CURRENT.setBoss(null);
                    }
                    else if(CURRENT.getBoss() == null && CURRENT == music)
                    {
                    	CURRENT.setBoss(entity);
                    }
                    if(!CURRENT.isPlaying()) 
                    {
                    	CURRENT.play();
                    }
                }
                else if(entity.canHear(player))
                {
                    CURRENT = music;
                    CURRENT.setBoss(entity);
                }
            }
        }
    }
    public static void stop(Mob entity) 
    {
    	if(!UnleashedConfig.bossMusic.get())
    	{
    		return;
    	}
        if(CURRENT != null && CURRENT.getBoss() == entity)
        {
        	CURRENT.stop();
        }
    }

    public static void tick(TickEvent.LevelTickEvent event) 
    {
    	if(!UnleashedConfig.bossMusic.get())
    	{
    		return;
    	}
        if(event.side == LogicalSide.CLIENT && event.phase == TickEvent.Phase.END) 
        {
            for(BossMusic music : BOSS_MUSICS)
            {
                if(music.isPlaying()) 
                {
                    music.tick();
                }
            }
        }
    }
    
    public static void register(SoundEvent event)
    {
    	BOSS_MUSICS.add(new BossMusic(event));
    }
}