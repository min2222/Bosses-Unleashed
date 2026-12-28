package com.min01.unleashed.util;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

public class UnleashedClientUtil
{
	//https://www.songho.ca/opengl/gl_sphere.html#sphere
    public static void drawSphere(PoseStack poseStack, VertexConsumer consumer, float radius, float red, float green, float blue, float alpha, int light) 
    {
    	PoseStack.Pose pose = poseStack.last();
        Matrix3f matrix3f = pose.normal();
        Matrix4f matrix4f = pose.pose();

        RenderSystem.enableCull();
        poseStack.pushPose();
		
        int sectorCount = Mth.clamp((int) (36 * Mth.sqrt(radius)), 16, 128);
        int stackCount = sectorCount / 2;

		float lengthInv = 1.0F / radius;
        
		float sectorStep = Mth.TWO_PI / sectorCount;
		float stackStep = Mth.PI / stackCount;

		for(int i = 0; i < stackCount; ++i)
		{
		    float stackAngle1 = Mth.HALF_PI - i * stackStep;
		    float stackAngle2 = Mth.HALF_PI - (i + 1) * stackStep;
		    
		    float xy1 = radius * Mth.cos(stackAngle1);
		    float xy2 = radius * Mth.cos(stackAngle2);
		    
		    float z1 = radius * Mth.sin(stackAngle1);
		    float z2 = radius * Mth.sin(stackAngle2);

		    for(int j = 0; j < sectorCount; ++j)
		    {
		        float sectorAngle1 = j * sectorStep;
		        float sectorAngle2 = (j + 1) * sectorStep;

		        float x1 = Mth.cos(sectorAngle1);
		        float x2 = Mth.cos(sectorAngle2);
		        
		        float y1 = Mth.sin(sectorAngle1);
		        float y2 = Mth.sin(sectorAngle2);
		        
		        float u1 = (float) j / sectorCount;
		        float u2 = (float) (j + 1) / sectorCount;
		        
		        float v1 = (float) i / stackCount;
		        float v2 = (float) (i + 1) / stackCount;
		        
		        consumer.vertex(matrix4f, xy1 * x1, xy1 * y1, z1).color(red, green, blue, alpha).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(matrix3f, xy1 * x1 * lengthInv, xy1 * y1 * lengthInv, z1 * lengthInv).endVertex();
		        consumer.vertex(matrix4f, xy2 * x1, xy2 * y1, z2).color(red, green, blue, alpha).uv(u1, v2).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(matrix3f, xy2 * x1 * lengthInv, xy2 * y1 * lengthInv, z2 * lengthInv).endVertex();
		        consumer.vertex(matrix4f, xy2 * x2, xy2 * y2, z2).color(red, green, blue, alpha).uv(u2, v2).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(matrix3f, xy2 * x2 * lengthInv, xy2 * y2 * lengthInv, z2 * lengthInv).endVertex();
		        consumer.vertex(matrix4f, xy1 * x2, xy1 * y2, z1).color(red, green, blue, alpha).uv(u2, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(matrix3f, xy1 * x2 * lengthInv, xy1 * y2 * lengthInv, z1 * lengthInv).endVertex();
		    }
		}
		
        poseStack.popPose();
        RenderSystem.disableCull();
    }
    
    //glowing ver;
    public static void drawSphere(PoseStack poseStack, MultiBufferSource buffer, float radius, float red, float green, float blue, float alpha) 
    {
    	VertexConsumer consumer = buffer.getBuffer(RenderType.lightning());
    	
    	PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();

        RenderSystem.enableCull();
        poseStack.pushPose();
		
        int sectorCount = Mth.clamp((int) (36 * Mth.sqrt(radius)), 16, 128);
        int stackCount = sectorCount / 2;
        
		float sectorStep = Mth.TWO_PI / sectorCount;
		float stackStep = Mth.PI / stackCount;

		for(int i = 0; i < stackCount; ++i)
		{
		    float stackAngle1 = Mth.HALF_PI - i * stackStep;
		    float stackAngle2 = Mth.HALF_PI - (i + 1) * stackStep;
		    
		    float xy1 = radius * Mth.cos(stackAngle1);
		    float xy2 = radius * Mth.cos(stackAngle2);
		    
		    float z1 = radius * Mth.sin(stackAngle1);
		    float z2 = radius * Mth.sin(stackAngle2);

		    for(int j = 0; j < sectorCount; ++j)
		    {
		        float sectorAngle1 = j * sectorStep;
		        float sectorAngle2 = (j + 1) * sectorStep;

		        float x1 = Mth.cos(sectorAngle1);
		        float x2 = Mth.cos(sectorAngle2);
		        
		        float y1 = Mth.sin(sectorAngle1);
		        float y2 = Mth.sin(sectorAngle2);
		        
		        float u1 = (float) j / sectorCount;
		        float u2 = (float) (j + 1) / sectorCount;
		        
		        float v1 = (float) i / stackCount;
		        float v2 = (float) (i + 1) / stackCount;
		        
		        consumer.vertex(matrix4f, xy1 * x1, xy1 * y1, z1).color(red, green, blue, alpha).uv(u1, v1).endVertex();
		        consumer.vertex(matrix4f, xy2 * x1, xy2 * y1, z2).color(red, green, blue, alpha).uv(u1, v2).endVertex();
		        consumer.vertex(matrix4f, xy2 * x2, xy2 * y2, z2).color(red, green, blue, alpha).uv(u2, v2).endVertex();
		        consumer.vertex(matrix4f, xy1 * x2, xy1 * y2, z1).color(red, green, blue, alpha).uv(u2, v1).endVertex();
		    }
		}
		
        poseStack.popPose();
        RenderSystem.disableCull();
    }
}
