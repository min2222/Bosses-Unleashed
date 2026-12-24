package com.min01.unleashed.event;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.Animation;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.api.client.gui.BossBar;
import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.api.event.PlayerAnimationEvent;
import com.min01.unleashed.api.sound.BossMusicPlayer;
import com.min01.unleashed.item.animation.DestroyerPlayerAnimation;
import com.min01.unleashed.util.UnleashedUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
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
    public static void onClientPlayerLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) 
    {
    	BossMusicPlayer.clear();
    }
    
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) 
    {
    	Player player = event.getEntity();
    	float partialTick = event.getPartialTick();
    	if(UnleashedUtil.isDash(player))
    	{
    		PoseStack stack = event.getPoseStack();
    		float yRot = Mth.rotLerp(event.getPartialTick(), player.yBodyRotO, player.yBodyRot);
    		stack.mulPose(Axis.YP.rotationDegrees(180.0F - yRot));
    		stack.mulPose(Axis.XP.rotationDegrees(-90.0F - player.getXRot()));
    		stack.mulPose(Axis.YP.rotationDegrees((player.tickCount + partialTick) * -75.0F));
    	}
    }
    
    @SubscribeEvent
    public static void onInteractionKeyMappingTriggered(InputEvent.InteractionKeyMappingTriggered event)
    {
    	Minecraft minecraft = Minecraft.getInstance();
    	Animation animation = PlayerAnimator.getAnimation(minecraft.player);
    	if(animation instanceof DestroyerPlayerAnimation destroyer)
    	{
    		//prevent swing anim;
        	if(destroyer.isAnimationPlaying() || destroyer.idleAnimationState.isStarted())
        	{
            	event.setSwingHand(false);
        	}
    	}
    }
    
    @SubscribeEvent
    public static void onPlayerAnimation(PlayerAnimationEvent event)
    {
    	Animation animation = event.getAnimation();
    	animation.animate(event.getModel(), event.getAgeInTicks());
    }
    
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onBossEventProgress(CustomizeGuiOverlayEvent.BossEventProgress event)
    {
        BossBar.draw(event);
    }
}
