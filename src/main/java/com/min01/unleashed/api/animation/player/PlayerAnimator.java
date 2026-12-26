package com.min01.unleashed.api.animation.player;

import java.util.Optional;

import org.apache.commons.lang3.ArrayUtils;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations;
import com.min01.unleashed.api.animation.item.IAnimatableItem;
import com.min01.unleashed.api.animation.item.ItemAnimator;
import com.min01.unleashed.api.event.PlayerAnimationEvent;
import com.min01.unleashed.capabilities.IPlayerAnimationCapability;
import com.min01.unleashed.capabilities.PlayerAnimationCapabilityImpl;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdatePlayerAnimationPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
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
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = BossesUnleashed.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerAnimator 
{
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent event)
    {
    	if(event.phase == Phase.END)
    	{
    		Player player = event.player;
    		tick(player);
			ItemAnimator.tick(player);
    	}
    }
    
    public static void tick(LivingEntity entity)
    {
    	IPlayerAnimationCapability cap = getPlayerAnimationCapability(entity);
		PlayerAnimation animation = cap.getAnimation();
		
		//only when animation is set;
		if(animation.getItem() != null)
		{
			cap.tick(entity, ItemStack.EMPTY);
	       	send(entity, cap);
		}
    }
    
    public static void play(Entity player, int state, int tick)
    {
    	IPlayerAnimationCapability cap = getPlayerAnimationCapability(player);
        cap.setAnimationState(state);
        cap.setAnimationTick(tick);
        send(player, cap);
    }
    
    public static IPlayerAnimationCapability getPlayerAnimationCapability(Entity player)
    {
    	return player.getCapability(PlayerAnimationCapabilityImpl.PLAYER_ANIMATION).orElse(new PlayerAnimationCapabilityImpl());
    }
    
    public static void setAnimation(Entity player, PlayerAnimation animation)
    {
    	IPlayerAnimationCapability cap = getPlayerAnimationCapability(player);
    	if(cap.getAnimation().getItem() != animation.getItem())
    	{
        	cap.setAnimation(animation);
    	}
    }
    
    public static PlayerAnimation getAnimation(Entity player)
    {
    	IPlayerAnimationCapability cap = getPlayerAnimationCapability(player);
    	return cap.getAnimation();
    }
    
    public static boolean isAnimationPlaying(Entity player)
    {
    	PlayerAnimation animation = getAnimation(player);
    	return animation.isAnimationPlaying();
    }
    
    public static void send(Entity player, IPlayerAnimationCapability cap)
    {
        if(!player.level.isClientSide)
        {
            UnleashedNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new UpdatePlayerAnimationPacket(player.getUUID(), cap.getAnimationState(), cap.getAnimationTick()));
        }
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
	public static void animateFirstPerson(RenderHandEvent event)
	{
        Minecraft minecraft = Minecraft.getInstance();
    	LocalPlayer player = minecraft.player;
		PoseStack poseStack = event.getPoseStack();
		MultiBufferSource bufferSource = event.getMultiBufferSource();
		float partialTick = event.getPartialTick();
		
		ItemStack stack1 = player.getMainHandItem();
		ItemStack stack2 = player.getOffhandItem();
		if(stack1.getItem() instanceof IAnimatableItem item && item.isFirstPersonAnim(stack1, player))
		{
			Vec3 offset = item.getFirstPersonOffset();
			renderPlayerArm(player, poseStack, bufferSource, stack1, offset, HumanoidArm.RIGHT, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, partialTick);
			event.setCanceled(true);
		}
		else if(stack2.getItem() instanceof IAnimatableItem item && item.isFirstPersonAnim(stack2, player))
		{
			HumanoidArm arm = HumanoidArm.LEFT;
			ItemDisplayContext ctx = ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
			Vec3 offset = item.getFirstPersonOffset();
			if(item.isTwoHanded())
			{
				arm = HumanoidArm.RIGHT;
				ctx = ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
			}
			renderPlayerArm(player, poseStack, bufferSource, stack2, offset, arm, ctx, partialTick);
			event.setCanceled(true);
		}
	}
	
	@OnlyIn(Dist.CLIENT)
	public static void renderPlayerArm(LocalPlayer player, PoseStack poseStack, MultiBufferSource bufferSource, ItemStack stack, Vec3 offset, HumanoidArm arm, ItemDisplayContext ctx, float partialTicks)
	{
		poseStack.pushPose();
        Minecraft minecraft = Minecraft.getInstance();
		EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
		ItemInHandRenderer itemRenderer = dispatcher.getItemInHandRenderer();
		PlayerRenderer renderer = (PlayerRenderer) dispatcher.getRenderer(player);
		PlayerModel<AbstractClientPlayer> model = renderer.getModel();
		ResourceLocation skin = player.getSkinTextureLocation();
		int packedLight = renderer.getPackedLightCoords(player, partialTicks);
		
		poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
		poseStack.translate(offset.x / 16.0F, offset.y / 16.0F, offset.z / 16.0F);

		poseStack.pushPose();
		model.translateToHand(arm, poseStack);
		poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
		float x = 1 / 16.0F;
		if(arm == HumanoidArm.LEFT)
		{
			x *= -1;
		}
		poseStack.translate(x, 0.125F, -0.625F);
		itemRenderer.renderItem(player, stack, ctx, false, poseStack, bufferSource, packedLight);
		poseStack.popPose();

    	resetPose(model);
    	MinecraftForge.EVENT_BUS.post(new PlayerAnimationEvent(true, model, player.tickCount + partialTicks, player));

		poseStack.pushPose();
		model.rightArm.render(poseStack, bufferSource.getBuffer(RenderType.entitySolid(skin)), packedLight, OverlayTexture.NO_OVERLAY);
		model.rightSleeve.render(poseStack, bufferSource.getBuffer(RenderType.entityTranslucent(skin)), packedLight, OverlayTexture.NO_OVERLAY);
		model.leftArm.render(poseStack, bufferSource.getBuffer(RenderType.entitySolid(skin)), packedLight, OverlayTexture.NO_OVERLAY);
		model.leftSleeve.render(poseStack, bufferSource.getBuffer(RenderType.entityTranslucent(skin)), packedLight, OverlayTexture.NO_OVERLAY);
		poseStack.popPose();
		
		poseStack.popPose();
	}
}
