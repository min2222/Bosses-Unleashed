package com.min01.unleashed.event;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.api.event.PlayerAnimationEvent;
import com.min01.unleashed.util.UnleashedUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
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
    	float partialTick = event.getPartialTick();
    	
    	if(UnleashedUtil.isDash(player))
    	{
    		float yRot = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
    		stack.mulPose(Axis.YP.rotationDegrees(180.0F - yRot));
    		stack.mulPose(Axis.XP.rotationDegrees(-90.0F - player.getXRot()));
    		stack.mulPose(Axis.YP.rotationDegrees((player.tickCount + partialTick) * -75.0F));
    	}
    }
    
    @SubscribeEvent
    public static void onInteractionKeyMappingTriggered(InputEvent.InteractionKeyMappingTriggered event)
    {
    	Minecraft minecraft = Minecraft.getInstance();
    	PlayerAnimation animation = PlayerAnimator.getAnimation(minecraft.player);

		//prevent swing anim;
    	if(animation.preventSwing())
    	{
        	event.setSwingHand(false);
    	}
    }
    
    @SubscribeEvent
    public static void onPlayerAnimation(PlayerAnimationEvent event)
    {
    	PlayerAnimation animation = event.getAnimation();
    	animation.animate(event.getModel(), event.getAgeInTicks());
    }
}
