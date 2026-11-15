package com.min01.unleashed.api.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Mob;

//https://github.com/BobMowzie/MowziesMobs-Public/blob/1.20/src/main/java/com/bobmowzie/mowziesmobs/client/sound/BossMusic.java
public class BossMusic
{
    protected Mob boss;
    protected final SoundEvent soundEvent;
    protected BossMusicSound sound;
    protected final VolumeControl volumeControl = new VolumeControl(40);
    
    protected boolean isPlaying;
    protected int ticksPlaying = 0;
    protected int timeUntilFade = 80;

    public BossMusic(SoundEvent soundEvent) 
    {
        this.soundEvent = soundEvent;
        this.volumeControl.setTimer(20);
    }

    public void tick() 
    {
        if(this.boss == null || !this.boss.isAlive() || this.boss.isSilent() || this.boss.isRemoved())
        {
            if(this.boss != null && !this.boss.isAlive())
            {
            	 this.timeUntilFade = 0;
            }
            this.boss = null;
            if(this.timeUntilFade > 0)
            {
            	this.timeUntilFade--;
            }
            else
            {
            	this.volumeControl.decreaseTimer();
            }
        }
        else 
        {
        	this.volumeControl.increaseTimer();
            this.timeUntilFade = 60;
        }
        
        if(this.volumeControl.getVolumeFraction() < 0.025F) 
        {
        	this.stop();
        }

        if(this.ticksPlaying % 100 == 0)
        {
        	Minecraft.getInstance().getMusicManager().stopPlaying();
        }
        this.ticksPlaying++;
    }

    public void play() 
    {
    	this.volumeControl.setTimer(20);
        this.isPlaying = true;
        this.ticksPlaying = 0;
    	this.sound = new BossMusicSound(this.soundEvent, this.getBoss(), this);
        Minecraft.getInstance().getSoundManager().play(this.sound);
    }

    public void stop()
    {
    	if(this.sound != null)
    	{
        	this.sound.doStop();
    	}
        this.isPlaying = false;
        this.ticksPlaying = 0;
        this.sound = null;
        BossMusicPlayer.CURRENT = null;
    }

    public boolean isPlaying()
    {
        return this.isPlaying;
    }

    public Mob getBoss()
    {
        return this.boss;
    }
    
    public void setBoss(Mob boss)
    {
    	this.boss = boss;
    }

    public SoundEvent getSoundEvent() 
    {
        return this.soundEvent;
    }
}