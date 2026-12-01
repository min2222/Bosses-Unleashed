package com.min01.unleashed.api.sound;

import com.min01.unleashed.api.client.IBoss;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

//https://github.com/BobMowzie/MowziesMobs-Public/blob/1.20/src/main/java/com/bobmowzie/mowziesmobs/client/sound/BossMusicSound.java
public class BossMusicSoundInstance<T extends Mob & IBoss> extends AbstractTickableSoundInstance
{
	protected final Minecraft minecraft = Minecraft.getInstance();
	protected final T boss;
	protected final SoundEvent soundEvent;
    
    protected int timer;
    protected int duration = 40;
    
    public BossMusicSoundInstance(T boss) 
    {
        this(boss, true);
    }

    public BossMusicSoundInstance(T boss, boolean looping) 
    {
        super(boss.getBossMusic(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.boss = boss;
        this.soundEvent = boss.getBossMusic();
        this.looping = looping;
        this.attenuation = Attenuation.NONE;
        this.delay = 0;
        
        this.x = boss.getX();
        this.y = boss.getY();
        this.z = boss.getZ();
        
        this.setTimer(20);
    }

    //always true;
    @Override
    public boolean canPlaySound() 
    {
        return true;
    }
    
    //ignore distance based volume;
    @Override
    public boolean canStartSilent()
    {
        return true;
    }

    @Override
    public void tick() 
    {
    	if(!this.boss.isAlive() || this.boss.isRemoved() || !this.boss.canHear(this.minecraft.player)) 
    	{
            if(this.timer > 0) 
            {
                this.timer--;
            }
    	}
    	else if(this.timer < this.duration) 
    	{
            this.timer++;
    	}

        if(this.getFraction() < 0.025F) 
        {
        	this.stop();
        }
        
        this.volume = this.getFraction();
    }
    
    public boolean isPlaying()
    {
    	return this.timer > 0;
    }
    
    public void setTimer(int time)
    {
        this.timer = Mth.clamp(time, 0, this.duration);
    }
    
    public float getFraction() 
    {
        return this.timer / (float) this.duration;
    }
}