package com.min01.unleashed.api.sound;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;

//https://github.com/BobMowzie/MowziesMobs-Public/blob/1.20/src/main/java/com/bobmowzie/mowziesmobs/client/sound/BossMusicSound.java
public class BossMusicSound extends AbstractTickableSoundInstance
{
    private Mob boss;
    private BossMusic music;

    private final SoundEvent soundEvent;
    private final VolumeControl volumeControl = new VolumeControl(5);

    private boolean shouldPlay;

    public BossMusicSound(SoundEvent sound, Mob boss, BossMusic music) 
    {
        this(sound, boss, music, true);
    }

    public BossMusicSound(SoundEvent sound, Mob boss, BossMusic music, boolean looping) 
    {
        super(sound, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.soundEvent = sound;
        this.boss = boss;
        this.music = music;
        this.attenuation = Attenuation.NONE;
        this.looping = looping;
        this.delay = 0;
        
        this.x = boss.getX();
        this.y = boss.getY();
        this.z = boss.getZ();

        this.volumeControl.setTimer(3);
        this.volume = this.volumeControl.getVolumeFraction() * music.volumeControl.getVolumeFraction();

        this.shouldPlay = true;
    }

    @Override
    public boolean canPlaySound() 
    {
        return true;
    }
    
    @Override
    public boolean canStartSilent()
    {
        return true;
    }

    @Override
    public void tick() 
    {
        if(this.shouldPlay) 
        {
        	this.volumeControl.increaseTimer();
        }
        else 
        {
        	this.volumeControl.decreaseTimer();
        }

        if(this.volume < 0.025F)
        {
        	this.stop();
        }

        this.volume = this.volumeControl.getVolumeFraction() * this.music.volumeControl.getVolumeFraction();
    }

    public void setBoss(Mob boss) 
    {
        this.boss = boss;
    }

    public Mob getBoss() 
    {
        return this.boss;
    }

    public SoundEvent getSoundEvent() 
    {
        return this.soundEvent;
    }

    public void doStop() 
    {
        this.stop();
    }

    public void fadeOut()
    {
    	this.shouldPlay = false;
    }

    public void fadeIn() 
    {
    	this.shouldPlay = true;
    }

    public void cutIn() 
    {
    	this.shouldPlay = true;
        this.volumeControl.setTimer(40);
    }

    public void cutOut()
    {
        this.shouldPlay = false;
        this.volumeControl.setTimer(0);
    }
}