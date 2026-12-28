package com.min01.unleashed.capabilities;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.player.Animation;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdatePlayerAnimationPacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.network.PacketDistributor;

@AutoRegisterCapability
public class PlayerAnimationCapability implements INBTSerializable<CompoundTag>
{
	public static final ResourceLocation ID = BossesUnleashed.location("player_animation");
	
	private Animation animation = new Animation();
	private LivingEntity entity;
	
	@Override
	public CompoundTag serializeNBT() 
	{
		return this.animation.write();
	}

	@Override
	public void deserializeNBT(CompoundTag nbt)
	{
		this.animation.read(nbt);
	}
	
	public void setEntity(LivingEntity entity)
	{
		this.entity = entity;
	}
	
	public void tick()
	{
		if(this.animation.canUpdate())
		{
		    this.animation.tick();
		    this.sendUpdatePacket();
		}
	}

	public void setAnimationState(int state) 
	{
		this.animation.setAnimationState(state);
	}

	public int getAnimationState() 
	{
		return this.animation.getAnimationState();
	}
	
	public void setAnimationTick(int tick) 
	{
		this.animation.setAnimationTick(tick);
	}
	
	public int getAnimationTick() 
	{
		return this.animation.getAnimationTick();
	}
	
	public void setAnimation(Animation animation)
	{
		this.animation = animation;
	}
	
	public Animation getAnimation()
	{
		return this.animation;
	}
	
	private void sendUpdatePacket()
	{
		if(!this.entity.level.isClientSide)
		{
			UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> this.entity), new UpdatePlayerAnimationPacket(this.entity.getUUID(), this.getAnimationState(), this.getAnimationTick()));
		}
	}
}
