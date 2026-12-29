package com.min01.unleashed.event;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.util.UnleashedUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BossesUnleashed.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEventHandlerForge
{
    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) 
    {
    	CameraShakeEntity.cameraShake(event);
    }
    
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) 
    {
    	Player player = event.getEntity();
		PoseStack stack = event.getPoseStack();
    	PlayerRenderer renderer = event.getRenderer();
    	float partialTick = event.getPartialTick();
    	
    	if(UnleashedUtil.isDash(player))
    	{
    		float yRot = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
    		stack.mulPose(Axis.YP.rotationDegrees(180.0F - yRot));
    		stack.mulPose(Axis.XP.rotationDegrees(-90.0F - player.getXRot()));
    		stack.mulPose(Axis.YP.rotationDegrees((player.tickCount + partialTick) * -75.0F));
    	}
    	
		PlayerAnimation.resetPose(renderer.getModel());
    }
    
    //@SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) 
    {
    	PlayerRenderer renderer = event.getRenderer();
    	PlayerModel<?> model = renderer.getModel();
    	Player player = event.getEntity();
    	
    	float partialTick = event.getPartialTick();
    	float ageInTicks = player.tickCount + partialTick;
    	
    	PlayerAnimation.animate(model, null, null, ageInTicks);
    }
    
    @SubscribeEvent
    public static void onInteractionKeyMappingTriggered(InputEvent.InteractionKeyMappingTriggered event)
    {
    	
    }
}
