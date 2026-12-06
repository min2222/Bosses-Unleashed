package com.min01.unleashed.api.client;

import java.util.HashMap;
import java.util.Map;

import com.min01.unleashed.api.util.ClientUtil;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateModelPartPosPacket;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ModelPartPos
{
	protected final Map<String, Vec3> partPos = new HashMap<>();
	
	public Vec3 getPos(String name)
	{
		Vec3 pos = this.partPos.get(name);
		return pos == null ? Vec3.ZERO : pos;
	}
	
	@OnlyIn(Dist.CLIENT)
	public void setPos(LivingEntity entity, ModelPart root, String name, String[] partName)
	{
		this.setPos(entity, root, name, partName, entity.yBodyRot, 0.0F, 0.0F, 0.0F);
	}
	
	@OnlyIn(Dist.CLIENT)
	public void setPos(Entity entity, ModelPart root, String name, String[] partName, float yBodyRot, float offsetX, float offsetY, float offsetZ)
	{
		Vec3 pos = ClientUtil.getWorldPosition(entity, root, partName, yBodyRot, offsetX, offsetY, offsetZ);
		//set value in client side too;
		this.partPos.put(name, pos);
		//send to server;
		UnleashedNetwork.sendToServer(new UpdateModelPartPosPacket(entity.getUUID(), name, pos));
	}
	
	public void setPos(String name, Vec3 pos)
	{
		this.partPos.put(name, pos);
	}
}
