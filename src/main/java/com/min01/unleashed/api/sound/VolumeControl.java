package com.min01.unleashed.api.sound;

//https://github.com/BobMowzie/MowziesMobs-Public/blob/1.20/src/main/java/com/ilexiconn/llibrary/client/model/tools/ControlledAnimation.java
public class VolumeControl 
{
    private int timer;
    private int duration;

    public VolumeControl(int duration) 
    {
        this.timer = 0;
        this.duration = duration;
    }
    
    public void setTimer(int time)
    {
        this.timer = time;
        if(this.timer > this.duration)
        {
            this.timer = this.duration;
        } 
        else if(this.timer < 0)
        {
            this.timer = 0;
        }
    }

    public void increaseTimer() 
    {
        if(this.timer < this.duration) 
        {
            this.timer++;
        }
    }

    public void decreaseTimer()
    {
        if(this.timer > 0.0D) 
        {
            this.timer--;
        }
    }
    
    public float getVolumeFraction() 
    {
        return this.timer / (float) this.duration;
    }
}
