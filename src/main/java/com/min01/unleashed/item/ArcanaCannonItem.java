package com.min01.unleashed.item;

import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.projectile.EmberFireballEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class ArcanaCannonItem extends TooltipItem
{
	public ArcanaCannonItem(Item.Properties pProperties)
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
		EmberFireballEntity fireball = new EmberFireballEntity(UnleashedEntities.EMBER_FIREBALL.get(), pLevel);
		fireball.setOwner(pLivingEntity);
		fireball.setDamage(UnleashedConfig.cannonDamage.get().floatValue());
		fireball.setFireSecond(UnleashedConfig.cannonFireDuration.get());
		fireball.setScale(2.0F);
		fireball.setPos(pLivingEntity.getEyePosition());
		fireball.shootFromRotation(pLivingEntity, pLivingEntity.getXRot(), pLivingEntity.getYHeadRot(), 0.0F, 0.5F, 0.0F);
		pLevel.addFreshEntity(fireball);
		pLevel.playSound(null, pLivingEntity.getX(), pLivingEntity.getY(), pLivingEntity.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 2.0F, 1.0F);
		if(pLivingEntity instanceof Player player)
		{
			player.getCooldowns().addCooldown(this, UnleashedConfig.cannonCooldown.get());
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
}