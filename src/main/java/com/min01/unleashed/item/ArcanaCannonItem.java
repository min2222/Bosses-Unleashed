package com.min01.unleashed.item;

import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.projectile.ArcanaOrbEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class ArcanaCannonItem extends TooltipItem
{
	public ArcanaCannonItem(Properties pProperties) 
	{
		super(pProperties, ChatFormatting.DARK_PURPLE);
	}
	
	@Override
	public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) 
	{
		ItemStack stack = pPlayer.getItemInHand(pUsedHand);
		pPlayer.startUsingItem(pUsedHand);
		return InteractionResultHolder.consume(stack);
	}
	
	@Override
	public void releaseUsing(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity, int pTimeCharged) 
	{
		int tick = this.getUseDuration(pStack) - pTimeCharged;
		float time = tick / 20.0F;
		
		ArcanaOrbEntity orb = new ArcanaOrbEntity(UnleashedEntities.ARCANA_ORB.get(), pLevel);
		orb.setOwner(pLivingEntity);
		orb.setDamage(Math.min(time * 2, 10.0F));
		orb.setSize(Math.min(time, 5.0F));
		orb.setPos(pLivingEntity.getEyePosition());
		orb.shootFromRotation(pLivingEntity, pLivingEntity.getXRot(), pLivingEntity.getYHeadRot(), 0.0F, 1.5F - Math.min(tick / 10.0F, 0.5F), 0.0F);
		pLevel.addFreshEntity(orb);
		if(pLivingEntity instanceof Player player)
		{
			player.getCooldowns().addCooldown(this, 40);
		}
	}
	
	@Override
	public UseAnim getUseAnimation(ItemStack pStack)
	{
		return UseAnim.BOW;
	}
	
	@Override
	public int getUseDuration(ItemStack pStack) 
	{
		return 72000;
	}
	
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) 
	{
		return newStack.getItem() != this;
	}
}
