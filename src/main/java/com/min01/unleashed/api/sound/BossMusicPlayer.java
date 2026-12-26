package com.min01.unleashed.api.sound;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.IBoss;
import com.min01.unleashed.config.UnleashedConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BossesUnleashed.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class BossMusicPlayer
{
	public static BossMusicSoundInstance<?> INSTANCE;
	
    public static <T extends Mob & IBoss> void play(T entity)
    {
    	if(!UnleashedConfig.bossMusic.get())
    	{
    		return;
    	}
    	
    	Minecraft minecraft = Minecraft.getInstance();
    	SoundManager manager = minecraft.getSoundManager();
		BossMusicSoundInstance<T> instance = new BossMusicSoundInstance<>(entity);
        
		//don't play if same music is already playing;
    	if(INSTANCE == null || INSTANCE.isStopped() || INSTANCE.soundEvent != instance.soundEvent)
    	{
    		manager.play(instance);
    		INSTANCE = instance;
    	}
    }
    
    @SubscribeEvent
    public static void onClientPlayerLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) 
    {
    	//clear data;
    	INSTANCE = null;
    }
}