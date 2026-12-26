package com.min01.unleashed.api.entity;

import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.network.NetworkHooks;

//https://github.com/BobMowzie/MowziesMobs-Public/blob/1.20/src/main/java/com/bobmowzie/mowziesmobs/server/entity/effects/EntityCameraShake.java
public class CameraShakeEntity extends Entity 
{
	private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(CameraShakeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> MAGNITUDE = SynchedEntityData.defineId(CameraShakeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(CameraShakeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FADE_DURATION = SynchedEntityData.defineId(CameraShakeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TICK_COUNT = SynchedEntityData.defineId(CameraShakeEntity.class, EntityDataSerializers.INT);

    public CameraShakeEntity(EntityType<?> type, Level world) 
    {
        super(type, world);
    }

    public CameraShakeEntity(Level level, Vec3 pos, float radius, float magnitude, int duration, int fadeDuration) 
    {
        super(UnleashedEntities.CAMERA_SHAKE.get(), level);
        this.setPos(pos);
        this.setRadius(radius);
        this.setMagnitude(magnitude);
        this.setDuration(duration);
        this.setFadeDuration(fadeDuration);
    }

    @Override
    protected void defineSynchedData()
    {
        this.entityData.define(RADIUS, 0.0F);
        this.entityData.define(MAGNITUDE, 0.0F);
        this.entityData.define(DURATION, 0);
        this.entityData.define(FADE_DURATION, 0);
        this.entityData.define(TICK_COUNT, 0);
    }

    @Override
    public void tick() 
    {
        super.tick();
        this.setTickCount(this.getTickCount() + 1);
        if(this.getTickCount() > this.getDuration() + this.getFadeDuration()) 
        {
        	this.discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag pCompound) 
    {
        this.setRadius(pCompound.getFloat("Radius"));
        this.setMagnitude(pCompound.getFloat("Magnitude"));
        this.setDuration(pCompound.getInt("Duration"));
        this.setFadeDuration(pCompound.getInt("FadeDuration"));
        this.setTickCount(pCompound.getInt("TickCount"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag pCompound)
    {
    	pCompound.putFloat("Radius", this.getRadius());
        pCompound.putFloat("Magnitude", this.getMagnitude());
        pCompound.putInt("Duration", this.getDuration());
        pCompound.putInt("FadeDuration", this.getFadeDuration());
        pCompound.putInt("TickCount", this.getTickCount());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() 
    {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public void setRadius(float radius)
    {
        this.entityData.set(RADIUS, radius);
    }

    public float getRadius() 
    {
        return this.entityData.get(RADIUS);
    }

    public void setMagnitude(float magnitude) 
    {
        this.entityData.set(MAGNITUDE, magnitude);
    }

    public float getMagnitude() 
    {
        return this.entityData.get(MAGNITUDE);
    }

    public void setDuration(int duration)
    {
        this.entityData.set(DURATION, duration);
    }

    public int getDuration() 
    {
        return this.entityData.get(DURATION);
    }

    public void setFadeDuration(int fadeDuration) 
    {
        this.entityData.set(FADE_DURATION, fadeDuration);
    }

    public int getFadeDuration()
    {
        return this.entityData.get(FADE_DURATION);
    }

    public void setTickCount(int tickCount) 
    {
        this.entityData.set(TICK_COUNT, tickCount);
    }

    public int getTickCount()
    {
        return this.entityData.get(TICK_COUNT);
    }

    public float getShakeAmount(Player player, float partialTick) 
    {
        float tick = this.getTickCount() + partialTick;
        float timeFraction = 1.0F - (tick - this.getDuration()) / (this.getFadeDuration() + 1.0F);
        float amount = tick < this.getDuration() ? this.getMagnitude() : timeFraction * timeFraction * this.getMagnitude();
        float distFraction = (float) (1.0F - Mth.clamp(this.position().distanceTo(player.getEyePosition(partialTick)) / this.getRadius(), 0, 1));
        return amount * distFraction * distFraction;
    }

    public static void cameraShake(Level level, Vec3 pos, float radius, float magnitude, int duration, int fadeDuration)
    {
    	if(!UnleashedConfig.cameraShakes.get())
    	{
    		return;
    	}
        if(!level.isClientSide) 
        {
            CameraShakeEntity cameraShake = new CameraShakeEntity(level, pos, radius, magnitude, duration, fadeDuration);
            level.addFreshEntity(cameraShake);
        }
    }

    @OnlyIn(Dist.CLIENT)
	public static void cameraShake(ViewportEvent.ComputeCameraAngles event)
	{
    	if(!UnleashedConfig.cameraShakes.get())
    	{
    		return;
    	}
		Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        float partialTick = minecraft.getPartialTick();
        float tick = player.tickCount + partialTick;
        if(player != null)
        {
            float amplitude = 0.0F;
            for(CameraShakeEntity cameraShake : player.level.getEntitiesOfClass(CameraShakeEntity.class, player.getBoundingBox().inflate(100.0F), t -> t.distanceTo(player) < t.getRadius())) 
            {
            	amplitude += cameraShake.getShakeAmount(player, partialTick);
            }
            amplitude = Math.min(amplitude, 1.0F);
            
            float pitch = event.getPitch();
            float yaw = event.getYaw();
            float roll = event.getRoll();
            
            event.setPitch((float) (pitch + amplitude * Math.cos(tick * 3.0F + 2.0F) * 25.0F));
            event.setYaw((float) (yaw + amplitude * Math.cos(tick * 5.0F + 1.0F) * 25.0F));
            event.setRoll((float) (roll + amplitude * Math.cos(tick * 4.0F) * 25.0F));
        }
	}
}
