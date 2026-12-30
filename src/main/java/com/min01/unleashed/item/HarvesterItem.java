package com.min01.unleashed.item;

import java.util.List;
import java.util.function.Consumer;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.min01.unleashed.api.animation.item.AnimatableItemRenderer;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.renderer.NoxRenderer;
import com.min01.unleashed.item.model.HarvesterModel;
import com.min01.unleashed.misc.UnleashedTiers;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class HarvesterItem extends SwordItem
{
	private final Multimap<Attribute, AttributeModifier> attributeModifiers;
	
	public HarvesterItem(Item.Properties pProperties) 
	{
		super(UnleashedTiers.DARK_MATTER, 0, 0.0F, pProperties);
		ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
		builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Harvester Attack Damage", 8.0F, AttributeModifier.Operation.ADDITION));
		builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Harvester Attack Speed", -2.0F, AttributeModifier.Operation.ADDITION));
		this.attributeModifiers = builder.build();
	}
	
	@Override
	public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand)
	{
		ItemStack stack = pPlayer.getItemInHand(pUsedHand);
		if(pUsedHand == InteractionHand.MAIN_HAND && pPlayer.getOffhandItem().isEmpty())
		{
			pPlayer.startUsingItem(pUsedHand);
			return InteractionResultHolder.consume(stack);
		}
		return InteractionResultHolder.pass(stack);
	}
	
	@Override
	public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration)
	{
		//tornado;
		PlayerAnimation.play(pLivingEntity, 2, 10);
	}
	
	@Override
	public void onStopUsing(ItemStack stack, LivingEntity entity, int count)
	{
		PlayerAnimation.play(entity, 0, 0);
		if(entity instanceof Player player)
		{
			player.getCooldowns().addCooldown(this, UnleashedConfig.harvesterCooldown.get());
		}
	}
	
	@Override
	public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity)
	{
		return player.getMainHandItem().is(this) && player.getOffhandItem().isEmpty();
	}
	
	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity)
	{
		if(!PlayerAnimation.isAnimationPlaying(entity))
		{
			//combo;
			//PlayerAnimation.play(entity, 1, CommonUtil.convertToTick(2.125F));
		}
		return entity.getMainHandItem().is(this) && entity.getOffhandItem().isEmpty();
	}
	
	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer)
	{
		consumer.accept(new IClientItemExtensions()
		{
			@Override
			public BlockEntityWithoutLevelRenderer getCustomRenderer()
			{
				Minecraft minecraft = Minecraft.getInstance();
				EntityModelSet entityModel = minecraft.getEntityModels();
				return new AnimatableItemRenderer<>(minecraft.getBlockEntityRenderDispatcher(), entityModel, new HarvesterModel(entityModel.bakeLayer(HarvesterModel.LAYER_LOCATION)), NoxRenderer.PHASE2_TEXTURE);
			}
		});
	}
	
	@Override
	public void appendHoverText(ItemStack pStack, Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) 
	{
		pTooltipComponents.add(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.DARK_PURPLE));
	}
	
	@Override
	public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot pEquipmentSlot)
	{
		return pEquipmentSlot == EquipmentSlot.MAINHAND ? this.attributeModifiers : super.getDefaultAttributeModifiers(pEquipmentSlot);
	}
	
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) 
	{
		return newStack.getItem() != this;
	}
	
	@Override
	public int getUseDuration(ItemStack pStack)
	{
		return UnleashedConfig.harvesterUseDuration.get();
	}
}
