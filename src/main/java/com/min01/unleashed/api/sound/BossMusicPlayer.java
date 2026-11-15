package com.min01.unleashed.api.sound;

import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.sound.UnleashedSounds;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.LogicalSide;

//https://github.com/BobMowzie/MowziesMobs-Public/blob/1.20/src/main/java/com/bobmowzie/mowziesmobs/client/sound/BossMusicPlayer.java
public class BossMusicPlayer
{
    public static final BossMusic CELESTIAL_JELLYFISH_MUSIC = new BossMusic(UnleashedSounds.LUMINESCENCE.get());
    public static final BossMusic NOX_MUSIC = new BossMusic(UnleashedSounds.BLASPHEMY.get());
	private static final BossMusic[] BOSS_MUSICS = new BossMusic[] { CELESTIAL_JELLYFISH_MUSIC, NOX_MUSIC };
	
    public static BossMusic CURRENT;

    public static <T extends Mob & IBossMusic> void play(T entity)
    {
    	if(!UnleashedConfig.bossMusic.get())
    	{
    		return;
    	}
        BossMusic music = entity.getBossMusic();
        if(music != null && entity.isAlive())
        {
        	Minecraft minecraft = Minecraft.getInstance();
            Player player = minecraft.player;
            if(player != null && CURRENT != null)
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
            }
            else if(entity.canHear(player))
            {
                CURRENT = music;
                CURRENT.setBoss(entity);
            }

            if(CURRENT != null && !CURRENT.isPlaying())
            {
            	CURRENT.play();
            }

            //fix music not playing when rejoin world;
            if(CURRENT != null && CURRENT.getBoss() != entity)
            {
                CURRENT.setBoss(entity);
            	CURRENT.play();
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
        	CURRENT.setBoss(null);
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
}