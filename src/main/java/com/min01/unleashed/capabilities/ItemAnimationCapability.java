package com.min01.unleashed.capabilities;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.player.Animation;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateItemAnimationPacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.network.PacketDistributor;

@AutoRegisterCapability
public class ItemAnimationCapability implements INBTSerializable<CompoundTag>
{
	public static final ResourceLocation ID = BossesUnleashed.location("item_animation");
	
	private Animation animation = new Animation();
	private ItemStack stack;
	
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
	
	public void setItemStack(ItemStack stack)
	{
		this.stack = stack;
	}

	public void tick(Entity entity, int slot)
	{
		if(this.animation.canUpdate())
		{
		    this.animation.tick();
		    this.sendUpdatePacket(entity, slot);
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
    
    private void sendUpdatePacket(Entity entity, int slot)
    {
        if(!entity.level.isClientSide)
        {
            UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), new UpdateItemAnimationPacket(entity.getUUID(), this.stack, slot, this.getAnimationState(), this.getAnimationTick()));
        }
    }
}