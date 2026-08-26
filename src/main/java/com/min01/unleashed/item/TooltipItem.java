package com.min01.unleashed.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class TooltipItem extends Item
{
	public final ChatFormatting chatFormatting;
	
	public TooltipItem(Item.Properties pProperties, ChatFormatting chatFormatting) 
	{
		super(pProperties);
		this.chatFormatting = chatFormatting;
	}

	@Override
	public void appendHoverText(ItemStack pStack, Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) 
	{
		pTooltipComponents.add(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(this.chatFormatting));
	}
}
