package com.min01.unleashed.item;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.IGlowingArmor;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.MiniJellyfishEntity;
import com.min01.unleashed.item.model.CelestialJellyfishArmorModel;
import com.min01.unleashed.misc.UnleashedArmorMaterials;
import com.min01.unleashed.util.UnleashedUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class CelestialJellyfishArmorItem extends ArmorItem implements IGlowingArmor
{
	public CelestialJellyfishArmorItem(ArmorItem.Type type)
	{
		super(UnleashedArmorMaterials.CELESTIAL_JELLY, type, new Item.Properties().rarity(Rarity.EPIC).fireResistant());
	}

	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) 
	{
		consumer.accept(new IClientItemExtensions()
		{
			@Override
			@NotNull
			public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) 
			{
				Minecraft minecraft = Minecraft.getInstance();
				return new CelestialJellyfishArmorModel<>(minecraft.getEntityModels().bakeLayer(CelestialJellyfishArmorModel.LAYER_LOCATION));
			}
		});
	}
	
	@Override
	public void onInventoryTick(ItemStack stack, Level level, Player player, int slotIndex, int selectedIndex)
	{
		if(stack.is(UnleashedItems.CELESTIAL_JELLYFISH_CHESTPLATE.get()))
		{
			Optional<UUID> uuid = UnleashedUtil.getJellyfishUUID(player);
			if(uuid.isPresent())
			{
				Entity entity = CommonUtil.getEntityByUUID(level, uuid.get());
				if(entity == null || !entity.isAlive())
				{
					UnleashedUtil.setJellyfishUUID(player, Optional.empty());
				}
			}
			else if(CommonUtil.isArmorFullset(player, t -> t.getMaterial() == UnleashedArmorMaterials.CELESTIAL_JELLY))
			{
				float yRot = player.getRandom().nextFloat() * 360.0F;
				Vec3 lookPos = CommonUtil.getViewVector(player.getEyePosition(), 0.0F, yRot, 2.5F);
				MiniJellyfishEntity jellyfish = new MiniJellyfishEntity(UnleashedEntities.MINI_JELLYFISH.get(), level);
				jellyfish.setPos(lookPos);
				jellyfish.setOwner(player);
				level.addFreshEntity(jellyfish);
				UnleashedUtil.setJellyfishUUID(player, Optional.of(jellyfish.getUUID()));
			}
		}
	}
	
	@Override
	public void appendHoverText(ItemStack pStack, Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) 
	{
		pTooltipComponents.add(Component.translatable("item.bossesunleashed.celestial_jellyfish_armor.tooltip").withStyle(ChatFormatting.AQUA));
	}
	
	@Override
	public ResourceLocation getGlowingArmorTexture(boolean isLayer2) 
	{
		if(isLayer2)
		{
			return BossesUnleashed.location("textures/armor/celestial_jellyfish_armor_layer2.png");
		}
		return BossesUnleashed.location("textures/armor/celestial_jellyfish_armor_layer1.png");
	}
	
	@Override
	public float getColor() 
	{
		return 0.8F;
	}
	
	@Override
	@Nullable
	public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type)
	{
		return this.getGlowingArmorTexture(slot == EquipmentSlot.LEGS).toString();
	}
}
