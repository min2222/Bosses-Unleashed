package com.min01.unleashed.api.animation.player;

import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.ArrayUtils;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations;
import com.min01.unleashed.capabilities.PlayerAnimationCapability;
import com.min01.unleashed.capabilities.UnleashedCapabilities;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BossesUnleashed.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerAnimation 
{
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent event)
    {
    	if(event.phase == Phase.END)
    	{
    		Player player = event.player;
    		if(canAnimate(player))
    		{
        		tick(player);
    		}
    		else
    		{
    			reset(player);
    		}
    	}
    }
    
    public static void tick(Entity entity)
    {
    	entity.getCapability(UnleashedCapabilities.PLAYER_ANIMATION).ifPresent(cap -> 
    	{
			cap.tick();
    	});
    }
    
    public static void reset(Entity entity)
    {
    	entity.getCapability(UnleashedCapabilities.PLAYER_ANIMATION).ifPresent(cap -> 
    	{
			cap.reset();
    	});
    }
    
    public static void play(Entity entity, int state, int tick)
    {
    	entity.getCapability(UnleashedCapabilities.PLAYER_ANIMATION).ifPresent(cap -> 
    	{
            cap.setAnimationState(state);
            cap.setAnimationTick(tick);
    	});
    }
    
    public static boolean isAnimationPlaying(Entity entity)
    {
    	return entity.getCapability(UnleashedCapabilities.PLAYER_ANIMATION).map(PlayerAnimationCapability::isAnimationPlaying).orElse(false);
    }
    
    public static boolean canAnimate(Entity entity)
	{
    	return getAnimator(entity) != null;
	}

    public static List<PlayerAnimator> getAnimators(Entity entity)
    {
    	return entity.getCapability(UnleashedCapabilities.PLAYER_ANIMATION).map(PlayerAnimationCapability::getAnimators).orElse(List.of());
    }
    
    public static PlayerAnimator getAnimator(Entity entity)
    {
    	Optional<PlayerAnimationCapability> optional = entity.getCapability(UnleashedCapabilities.PLAYER_ANIMATION).resolve();
    	if(optional.isPresent())
    	{
    		PlayerAnimationCapability cap = optional.get();
    		return cap.getAnimator();
    	}
    	return null;
    }
    
	@OnlyIn(Dist.CLIENT)
	public static ModelPart[] getPlayerModelPart(PlayerModel<?> model, String... name)
	{
		ModelPart[] part = null;
		for(String partName : name)
		{
			part = ArrayUtils.addAll(part, getPlayerModelPart(model, partName));
		}
		return part;
	}

	@OnlyIn(Dist.CLIENT)
	public static ModelPart[] getPlayerModelPart(PlayerModel<?> model, String name)
	{
		//root;
		if(name.equals("Player"))
		{
	    	IPlayerModel playerModel = (IPlayerModel) model;
			return new ModelPart[] { playerModel.bossesunleashed$root() };
		}
		if(name.equals("Head"))
		{
			return new ModelPart[] { model.head, model.hat };
		}
		if(name.equals("Body"))
		{
			return new ModelPart[] { model.body, model.jacket };
		}
		if(name.equals("LeftArm"))
		{
			return new ModelPart[] { model.leftArm, model.leftSleeve };
		}
		if(name.equals("RightArm"))
		{
			return new ModelPart[] { model.rightArm, model.rightSleeve };
		}
		if(name.equals("LeftLeg"))
		{
			return new ModelPart[] { model.leftLeg, model.leftPants };
		}
		if(name.equals("RightLeg"))
		{
			return new ModelPart[] { model.rightLeg, model.rightPants };
		}
		return new ModelPart[] {};
	}
    
	@OnlyIn(Dist.CLIENT)
	public static void resetPose(PlayerModel<?> model)
	{
    	IPlayerModel playerModel = (IPlayerModel) model;
    	ModelPart root = playerModel.bossesunleashed$root();
    	root.getAllParts().forEach(ModelPart::resetPose);
	}

	@OnlyIn(Dist.CLIENT)
	public static void animate(PlayerModel<?> model, AdvancedAnimationState state, AnimationDefinition definition, float ageInTicks)
    {
        AdvancedKeyframeAnimations.animate(t -> 
        {
        	ModelPart[] part = getPlayerModelPart(model, t);
        	return part.length > 0 ? Optional.of(part[0]): Optional.empty();
        }, state, definition, ageInTicks);
        //overlay;
        AdvancedKeyframeAnimations.animate(t -> 
        {
        	ModelPart[] part = getPlayerModelPart(model, t);
        	return part.length > 1 ? Optional.of(part[1]): Optional.empty();
        }, state, definition, ageInTicks);
    }

	@OnlyIn(Dist.CLIENT)
	public static void animate(LivingEntity entity, PlayerModel<?> model, float ageInTicks)
	{
		if(canAnimate(entity))
		{
	    	for(PlayerAnimator animator : getAnimators(entity))
	    	{
				//prevent swing anim;
				if(animator.canUse() && animator.preventSwing())
				{
					model.rightArm.xRot = 0.0F;
					model.rightArm.yRot = 0.0F;
					model.rightArm.zRot = 0.0F;
					model.rightSleeve.xRot = 0.0F;
					model.rightSleeve.yRot = 0.0F;
					model.rightSleeve.zRot = 0.0F;
					model.leftArm.xRot = 0.0F;
					model.leftArm.yRot = 0.0F;
					model.leftArm.zRot = 0.0F;
					model.leftSleeve.xRot = 0.0F;
					model.leftSleeve.yRot = 0.0F;
					model.leftSleeve.zRot = 0.0F;
				}
				animator.animate(model, ageInTicks);
	    	}
		}
	}

	@OnlyIn(Dist.CLIENT)
	public static void onMovementInputUpdate(MovementInputUpdateEvent event)
	{
		Player player = event.getEntity();
		Input input = event.getInput();
    	PlayerAnimator animator = getAnimator(player);
    	if(animator != null)
    	{
    		animator.onMovementInputUpdate(input);
    	}
	}
	
	@OnlyIn(Dist.CLIENT)
	public static void animateFirstPerson(RenderHandEvent event)
	{
        Minecraft minecraft = Minecraft.getInstance();
    	LocalPlayer player = minecraft.player;
    	
		PoseStack poseStack = event.getPoseStack();
		MultiBufferSource bufferSource = event.getMultiBufferSource();
		
		int packedLight = event.getPackedLight();
		float partialTick = event.getPartialTick();
		
		ItemStack stack = player.getMainHandItem();
		
    	if(canAnimate(player))
    	{
			renderPlayerArm(player, poseStack, bufferSource, stack, Vec3.ZERO, HumanoidArm.RIGHT, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, packedLight, partialTick);
			event.setCanceled(true);
    	}
	}
	
	@OnlyIn(Dist.CLIENT)
	public static void renderPlayerArm(LocalPlayer player, PoseStack poseStack, MultiBufferSource bufferSource, ItemStack stack, Vec3 offset, HumanoidArm arm, ItemDisplayContext ctx, int packedLight, float partialTicks)
	{
        Minecraft minecraft = Minecraft.getInstance();
        
		EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
		ItemInHandRenderer itemRenderer = dispatcher.getItemInHandRenderer();

		PlayerRenderer renderer = (PlayerRenderer) dispatcher.getRenderer(player);
		PlayerModel<?> model = renderer.getModel();

		ResourceLocation skin = player.getSkinTextureLocation();

		poseStack.pushPose();
		
		poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
		poseStack.translate(offset.x / 16.0F, offset.y / 16.0F, offset.z / 16.0F);

		poseStack.pushPose();
		model.translateToHand(arm, poseStack);
		poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
		float x = arm == HumanoidArm.LEFT ? -1 : 1;
		poseStack.translate(x / 16.0F, 0.125F, -0.625F);
		itemRenderer.renderItem(player, stack, ctx, false, poseStack, bufferSource, packedLight);
		poseStack.popPose();

    	resetPose(model);
		animate(player, model, player.tickCount + partialTicks);

		poseStack.pushPose();
		model.rightArm.render(poseStack, bufferSource.getBuffer(RenderType.entitySolid(skin)), packedLight, OverlayTexture.NO_OVERLAY);
		model.rightSleeve.render(poseStack, bufferSource.getBuffer(RenderType.entityTranslucent(skin)), packedLight, OverlayTexture.NO_OVERLAY);
		model.leftArm.render(poseStack, bufferSource.getBuffer(RenderType.entitySolid(skin)), packedLight, OverlayTexture.NO_OVERLAY);
		model.leftSleeve.render(poseStack, bufferSource.getBuffer(RenderType.entityTranslucent(skin)), packedLight, OverlayTexture.NO_OVERLAY);
		poseStack.popPose();
		
		poseStack.popPose();
	}
}
