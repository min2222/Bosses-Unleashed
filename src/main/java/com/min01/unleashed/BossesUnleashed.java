package com.min01.unleashed;

import com.min01.unleashed.block.UnleashedBlocks;
import com.min01.unleashed.block.entity.UnleashedBlockEntities;
import com.min01.unleashed.capabilities.UnleashedCapabilities;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.effect.UnleashedMobEffects;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.item.UnleashedItems;
import com.min01.unleashed.misc.UnleashedCreativeModeTabs;
import com.min01.unleashed.misc.UnleashedEntityDataSerializers;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.particle.UnleashedParticles;
import com.min01.unleashed.sound.UnleashedSounds;
import com.min01.unleashed.world.UnleashedPlacementModifierType;
import com.min01.unleashed.world.UnleashedStructures;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BossesUnleashed.MOD_ID)
public class BossesUnleashed
{
	public static final String MOD_ID = "bossesunleashed";
	
	public BossesUnleashed(FMLJavaModLoadingContext ctx) 
	{
		IEventBus bus = ctx.getModEventBus();

		UnleashedItems.ITEMS.register(bus);
		UnleashedBlocks.BLOCKS.register(bus);
		UnleashedBlockEntities.BLOCK_ENTITY_TYPES.register(bus);
		UnleashedEntities.ENTITY_TYPES.register(bus);
		UnleashedCreativeModeTabs.CREATIVE_MODE_TABS.register(bus);
		UnleashedSounds.SOUNDS.register(bus);
		UnleashedMobEffects.MOB_EFFECTS.register(bus);
		UnleashedParticles.PARTICLES.register(bus);
		UnleashedEntityDataSerializers.ENTITY_DATA_SERIALIZERS.register(bus);
		UnleashedStructures.STRUCTURE_TYPES.register(bus);
		UnleashedStructures.STRUCTURE_PIECE_TYPES.register(bus);
		UnleashedPlacementModifierType.PLACEMENT_MODIFIER_TYPES.register(bus);
		
		UnleashedNetwork.registerMessages();
		ctx.registerConfig(Type.COMMON, UnleashedConfig.CONFIG_SPEC, "bosses-unleashed.toml");
		MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class, UnleashedCapabilities::onAttachItemStackCapabilities);
		MinecraftForge.EVENT_BUS.addGenericListener(Entity.class, UnleashedCapabilities::onAttachEntityCapabilities);
	}
	
	public static ResourceLocation location(String path)
	{
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
