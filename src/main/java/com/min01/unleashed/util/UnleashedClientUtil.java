package com.min01.unleashed.util;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.util.Mth;

public class UnleashedClientUtil
{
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
}
