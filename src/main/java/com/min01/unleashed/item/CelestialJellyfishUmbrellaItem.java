package com.min01.unleashed.item;

import java.util.List;
import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.misc.UnleashedArmPoses;
import com.min01.unleashed.misc.UnleashedTiers;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

public class CelestialJellyfishUmbrellaItem extends SwordItem
{
	private final Multimap<Attribute, AttributeModifier> attributeModifiers;
	
	public CelestialJellyfishUmbrellaItem(Item.Properties pProperties)
	{
		super(UnleashedTiers.CELESTIAL_JELLYFISH_UMBRELLA, 0, 0, pProperties);
		ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
		builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Umbrella Attack Damage", 7.0F, AttributeModifier.Operation.ADDITION));
		builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Umbrella Attack Speed", -3.0F, AttributeModifier.Operation.ADDITION));
		this.attributeModifiers = builder.build();
	}
	
	@Override
	public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected)
	{
		if(pIsSelected)
		{
			if(isFalling(pEntity, pStack))
			{
				pEntity.setDeltaMovement(pEntity.getDeltaMovement().multiply(1.0F, UnleashedConfig.umbrellaFallingMultiplier.get(), 1.0F));
			}
			pEntity.resetFallDistance();
		}
	}
	
	@Override
	public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) 
	{
		ItemStack stack = pPlayer.getItemInHand(pUsedHand);
		boolean isUnfolded = isUnfolded(stack);
		if(pPlayer.isShiftKeyDown())
		{
			setUnfolded(stack, !isUnfolded);
			return InteractionResultHolder.consume(stack);
		}
		else if(pPlayer.onGround())
		{
			Vec3 start = pPlayer.position();
			Vec3 end = CommonUtil.getViewVector(start, 0.0F, pPlayer.getYHeadRot(), UnleashedConfig.umbrellaDashPower.get());
			double dist = CommonUtil.getSpeedToward(pPlayer, start, end);
			
			CommonUtil.dashToward(pPlayer, dist, 0.5F);
			UnleashedUtil.setDashTick(pPlayer, UnleashedConfig.umbrellaDashTick.get());
			
			pPlayer.playSound(UnleashedSounds.CELESTIAL_JELLYFISH_DASH.get(), 3.0F, 1.0F);
			pPlayer.getCooldowns().addCooldown(this, UnleashedConfig.umbrellaDashCooldown.get());
			return InteractionResultHolder.consume(stack);
		}
		return InteractionResultHolder.pass(stack);
	}
	
	@Override
	public void appendHoverText(ItemStack pStack, Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) 
	{
		pTooltipComponents.add(Component.translatable(this.getDescriptionId() + ".tooltip1").withStyle(ChatFormatting.AQUA));
		pTooltipComponents.add(Component.translatable(this.getDescriptionId() + ".tooltip2").withStyle(ChatFormatting.AQUA));
		pTooltipComponents.add(Component.translatable(this.getDescriptionId() + ".tooltip3").withStyle(ChatFormatting.AQUA));
	}
	
	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) 
	{
		consumer.accept(new IClientItemExtensions() 
		{
			@Nullable
			@Override
			public ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) 
			{
				return isFalling(entityLiving, itemStack) ? UnleashedArmPoses.CELESTIAL_UMBRELLA : null;
			}
		});
	}
	
	@Override
	public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot pEquipmentSlot)
	{
		return pEquipmentSlot == EquipmentSlot.MAINHAND ? this.attributeModifiers : super.getDefaultAttributeModifiers(pEquipmentSlot);
	}
	
	@Override
	public boolean canPerformAction(ItemStack stack, ToolAction toolAction) 
	{
		return super.canPerformAction(stack, toolAction) && toolAction != ToolActions.SWORD_SWEEP;
	}
	
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) 
	{
		return newStack.getItem() != this;
	}
	
	//FIXME entity.getDeltaMovement().y 0.0F is false on client side, which cause desync on multiplayer environment;
	public static boolean isFalling(Entity entity, ItemStack stack)
	{
		return entity.getDeltaMovement().y < 0.0F && isUnfolded(stack) && (!(entity instanceof Player player) || !player.getAbilities().flying);
	}
	
    public static boolean isUnfolded(ItemStack stack)
    {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getBoolean("isUnfold") : false;
    }

    public static void setUnfolded(ItemStack stack, boolean value)
    {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean("isUnfold", value);
    }
}
