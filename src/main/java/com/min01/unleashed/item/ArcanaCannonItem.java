package com.min01.unleashed.item;

import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.projectile.ArcanaOrbEntity;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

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
	public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration)
	{
		if(pLevel instanceof ServerLevel serverLevel)
		{
			float offset = pLivingEntity.getUsedItemHand() == InteractionHand.MAIN_HAND ? -0.2F : 0.2F;
			Vec3 color = Vec3.fromRGB24(0xff00d4);
			Vec3 endPos = UnleashedUtil.getViewVector(pLivingEntity.getEyePosition(), pLivingEntity.getXRot(), pLivingEntity.yHeadRot, offset, -0.2F, 1.5F);
			//serverLevel.sendParticles(new GatherTrailParticleOption((float) color.x, (float) color.y, (float) color.z, endPos, false), endPos.x, endPos.y, endPos.z, 3, 0.5F, 0.5F, 0.5F, 0.5F);
		}
	}

	@Override
	public void releaseUsing(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity, int pTimeCharged)
	{
		ArcanaOrbEntity orb = new ArcanaOrbEntity(UnleashedEntities.ARCANA_ORB.get(), pLevel);
		orb.setOwner(pLivingEntity);
		orb.setDamage(10.0F);
		orb.setSize(1.0F);
		orb.setPos(pLivingEntity.getEyePosition());
		orb.shootFromRotation(pLivingEntity, pLivingEntity.getXRot(), pLivingEntity.getYHeadRot(), 0.0F, 0.5F, 0.0F);
		pLevel.addFreshEntity(orb);
		if(pLivingEntity instanceof Player player)
		{
			//player.getCooldowns().addCooldown(this, 40);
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