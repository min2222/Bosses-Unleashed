package com.min01.unleashed.api.util;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class ClientUtil
{
	public static final Matrix4f INVERSE_MAT = new Matrix4f();
    
	//shader stuff;
	public static Matrix4f getInverseTransformMatrix(Matrix4f modelView)
    {
		return INVERSE_MAT.identity().mul(RenderSystem.getProjectionMatrix()).mul(modelView).invert();
    }
    
	//flat quad;
    public static void drawQuad(PoseStack stack, VertexConsumer consumer, float xSize, float ySize, float red, float green, float blue, float alpha, int light) 
    {
        float minU = 0;
        float minV = 0;
        float maxU = 1;
        float maxV = 1;
        PoseStack.Pose pose = stack.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        consumer.vertex(matrix4f, xSize, ySize, 0).color(red, green, blue, alpha).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, xSize, -ySize, 0).color(red, green, blue, alpha).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, -xSize, -ySize, 0).color(red, green, blue, alpha).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, -xSize, ySize, 0).color(red, green, blue, alpha).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
    }
    
	//https://github.com/EEEAB/EEEABsMobs/blob/master/src/main/java/com/eeeab/animate/client/util/ModelPartUtils.java#L57
    public static Vec3 getWorldPosition(Entity entity, ModelPart root, String[] partName, float yBodyRot, float offsetX, float offsetY, float offsetZ)
    {
        Minecraft minecraft = Minecraft.getInstance();
        PoseStack poseStack = new PoseStack();
        Quaternionf quat = new Quaternionf().rotateXYZ(0.0F, (float) Math.toRadians(-yBodyRot + 180.0F), 0.0F);
        
        float partialTick = minecraft.getPartialTick();
        double x = Mth.lerp(partialTick, entity.xOld, entity.getX());
        double y = Mth.lerp(partialTick, entity.yOld, entity.getY());
        double z = Mth.lerp(partialTick, entity.zOld, entity.getZ());
        
    	poseStack.translate(x, y, z);
        poseStack.mulPose(quat);
        poseStack.scale(-1.0F, -1.0F, 1.0F);

        ModelPart current = root;
        for(String name : partName)
        {
        	current = current.getChild(name);
        	current.translateAndRotate(poseStack);
        }
        
        poseStack.translate(offsetX, offsetY, offsetZ);
        PoseStack.Pose last = poseStack.last();
        Matrix4f matrix4f = last.pose();
        Vector4f vector4f = new Vector4f(0, 0, 0, 1);
        vector4f.mul(matrix4f);
        return new Vec3(vector4f.x(), vector4f.y(), vector4f.z());
    }
    
	public static void animateHead(ModelPart head, float netHeadYaw, float headPitch)
	{
		head.yRot += Math.toRadians(netHeadYaw);
		head.xRot += Math.toRadians(headPitch);
	}
}
