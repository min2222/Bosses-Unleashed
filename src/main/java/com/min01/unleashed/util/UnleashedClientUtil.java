package com.min01.unleashed.util;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

public class UnleashedClientUtil 
{
	public static final Matrix4f INVERSE_MAT = new Matrix4f();
    
	public static Matrix4f getInverseTransformMatrix(Matrix4f modelView)
    {
		return INVERSE_MAT.identity().mul(RenderSystem.getProjectionMatrix()).mul(modelView).invert();
    }
	
	//https://github.com/Binaris00/ElectroblobsWizardryRedux/blob/master/common/src/main/java/com/binaris/wizardry/client/particle/ParticleSphere.java
    public static void drawSphere(PoseStack stack, BufferBuilder buffer, float radius, float latStep, float longStep, boolean inside, float r, float g, float b, float a) 
    {
        buffer.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        
        boolean goingUp = inside;
        
        buffer.vertex(stack.last().pose(), 0, goingUp ? -radius : radius, 0).color(r, g, b, a).endVertex();
        
        for(float longitude = -(float) Math.PI; longitude <= (float) Math.PI; longitude += longStep) 
        {
            for(float theta = (float) Math.PI / 2 - latStep; theta >= -(float) Math.PI / 2 + latStep; theta -= latStep)
            {
                float latitude = goingUp ? -theta : theta;

                float hRadius = radius * Mth.cos(latitude);
                float vy = radius * Mth.sin(latitude);
                float vx = hRadius * Mth.sin(longitude);
                float vz = hRadius * Mth.cos(longitude);

                buffer.vertex(stack.last().pose(), vx, vy, vz).color(r, g, b, a).endVertex();

                vx = hRadius * Mth.sin(longitude + longStep);
                vz = hRadius * Mth.cos(longitude + longStep);

                buffer.vertex(stack.last().pose(), vx, vy, vz).color(r, g, b, a).endVertex();
            }

            buffer.vertex(stack.last().pose(), 0, goingUp ? radius : -radius, 0).color(r, g, b, a).endVertex();

            goingUp = !goingUp;
        }

        BufferUploader.drawWithShader(buffer.end());
    }
    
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
    
	public static void animateHead(ModelPart head, float netHeadYaw, float headPitch)
	{
		head.yRot += Math.toRadians(netHeadYaw);
		head.xRot += Math.toRadians(headPitch);
	}
}
