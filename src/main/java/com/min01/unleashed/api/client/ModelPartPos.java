package com.min01.unleashed.api.client;

import java.util.HashMap;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateModelPartPosPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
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
	public void setPos(LivingEntity entity, ModelPart root, String name, String[] partName, float yBodyRot)
	{
		this.setPos(entity, root, name, partName, yBodyRot, 0.0F, 0.0F, 0.0F);
	}
	
	@OnlyIn(Dist.CLIENT)
	public void setPos(Entity entity, ModelPart root, String name, String[] partName, float yBodyRot, float offsetX, float offsetY, float offsetZ)
	{
		Vec3 pos = getWorldPosition(entity, root, partName, yBodyRot, offsetX, offsetY, offsetZ);
		//set value in client side too;
		this.partPos.put(name, pos);
		//send to server;
		UnleashedNetwork.sendToServer(new UpdateModelPartPosPacket(entity.getUUID(), name, pos));
	}
	
	public void setPos(String name, Vec3 pos)
	{
		this.partPos.put(name, pos);
	}

	@OnlyIn(Dist.CLIENT)
    public static Vec3 getWorldPosition(Entity entity, ModelPart root, String[] partName, float yBodyRot, float offsetX, float offsetY, float offsetZ)
    {
        Minecraft minecraft = Minecraft.getInstance();
        PoseStack poseStack = new PoseStack();
        Quaternionf quaternion = Axis.YP.rotationDegrees(-yBodyRot + 180.0F);
        
        float partialTick = minecraft.getPartialTick();
        double x = Mth.lerp(partialTick, entity.xOld, entity.getX());
        double y = Mth.lerp(partialTick, entity.yOld, entity.getY());
        double z = Mth.lerp(partialTick, entity.zOld, entity.getZ());
        
    	poseStack.translate(x, y, z);
        poseStack.mulPose(quaternion);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        
        ModelPart current = root;
        for(String name : partName)
        {
        	current = current.getChild(name);
        	current.translateAndRotate(poseStack);
        }
        
        PoseStack.Pose last = poseStack.last();
        Matrix4f matrix4f = last.pose();
        Vector4f vector4f = new Vector4f(offsetX, offsetY, offsetZ, 1.0F).mul(matrix4f);
        return new Vec3(vector4f.x, vector4f.y, vector4f.z);
    }
}
