package com.min01.unleashed.item;

import java.util.function.Supplier;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.block.UnleashedBlocks;
import com.min01.unleashed.entity.UnleashedEntities;

import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedItems
{
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, BossesUnleashed.MODID);
	
	public static final RegistryObject<Item> CELESTIAL_CORE = ITEMS.register("celestial_core", () -> new TooltipItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant(), ChatFormatting.AQUA));
	public static final RegistryObject<Item> CELESTIAL_JELLY = ITEMS.register("celestial_jelly", () -> new TooltipItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().food(new FoodProperties.Builder().nutrition(20).saturationMod(0.1F).alwaysEat().fast().build()), ChatFormatting.AQUA));
	public static final RegistryObject<Item> CELESTIAL_JELLYFISH_UMBRELLA = ITEMS.register("celestial_jellyfish_umbrella", () -> new CelestialJellyfishUmbrellaItem());
	
	public static final RegistryObject<Item> CELESTIAL_JELLYFISH_MASK = ITEMS.register("celestial_jellyfish_mask", () -> new CelestialJellyfishArmorItem(Type.HELMET));
	public static final RegistryObject<Item> CELESTIAL_JELLYFISH_CHESTPLATE = ITEMS.register("celestial_jellyfish_chestplate", () -> new CelestialJellyfishArmorItem(Type.CHESTPLATE));
	public static final RegistryObject<Item> CELESTIAL_JELLYFISH_LEGGINGS = ITEMS.register("celestial_jellyfish_leggings", () -> new CelestialJellyfishArmorItem(Type.LEGGINGS));
	public static final RegistryObject<Item> CELESTIAL_JELLYFISH_BOOTS = ITEMS.register("celestial_jellyfish_boots", () -> new CelestialJellyfishArmorItem(Type.BOOTS));
	
	public static final RegistryObject<Item> CELESTIAL_JELLYFISH_SPAWN_EGG = registerSpawnEgg("celestial_jellyfish_spawn_egg", () -> UnleashedEntities.CELESTIAL_JELLYFISH.get(), 9757695, 10841311);
	
	/*public static final RegistryObject<Item> GIANT_AXE_HEAD = ITEMS.register("giant_axe_head", () -> new Item(new Item.Properties().fireResistant()));
	public static final RegistryObject<Item> HEAVY_GUN_BARREL = ITEMS.register("heavy_gun_barrel", () -> new Item(new Item.Properties().fireResistant()));
	public static final RegistryObject<Item> OLD_LOG = ITEMS.register("old_log", () -> new Item(new Item.Properties().fireResistant()));
	public static final RegistryObject<Item> RUSTY_BEAR_TRAP_PART = ITEMS.register("rusty_bear_trap_part", () -> new Item(new Item.Properties().fireResistant()));
	public static final RegistryObject<Item> SOAKED_CLOTH = ITEMS.register("soaked_cloth", () -> new Item(new Item.Properties().fireResistant()));
	
	public static final RegistryObject<Item> MAD_LUMBERJACK_SPAWN_EGG = registerSpawnEgg("the_mad_lumberjack_spawn_egg", () -> UnleashedEntities.MAD_LUMBERJACK.get(), 6496538, 3804425);*/

	public static final RegistryObject<Item> MASK_OF_BLASPHEMY = ITEMS.register("mask_of_blasphemy", () -> new TooltipItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1), ChatFormatting.DARK_PURPLE));
	public static final RegistryObject<Item> DARK_MATTER = ITEMS.register("dark_matter", () -> new TooltipItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant(), ChatFormatting.DARK_PURPLE));

	public static final RegistryObject<Item> SILVER_DAGGER = ITEMS.register("silver_dagger", () -> new SwordItem(Tiers.STONE, 3, -2.0F, new Item.Properties()));
	
	public static final RegistryObject<Item> EMBER_ALTAR = registerBlockItem("ember_altar", () -> UnleashedBlocks.EMBER_ALTAR.get(), new Item.Properties());
	
	public static final RegistryObject<Item> ARCANA_CANNON = ITEMS.register("arcana_cannon", () -> new ArcanaCannonItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1)));
	public static final RegistryObject<Item> HARVESTER = ITEMS.register("harvester", () -> new HarvesterItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1)));
	public static final RegistryObject<Item> DESTROYER = ITEMS.register("destroyer", () -> new DestroyerItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1)));
	
	public static final RegistryObject<Item> NOX_SPAWN_EGG = registerSpawnEgg("nox_spawn_egg", () -> UnleashedEntities.NOX.get(), 0xd2bdce, 0x191718);
	public static final RegistryObject<Item> CULTIST_SPAWN_EGG = registerSpawnEgg("cultist_spawn_egg", () -> UnleashedEntities.CULTIST.get(), 0x1d0f25, 0xff00d4);
	public static final RegistryObject<Item> CULTIST_SHAMAN_SPAWN_EGG = registerSpawnEgg("cultist_shaman_spawn_egg", () -> UnleashedEntities.CULTIST_SHAMAN.get(), 0x1d0f25, 0xff00d4);
	
	public static RegistryObject<Item> registerBlockItem(String name, Supplier<Block> block, Item.Properties properties)
	{
		return ITEMS.register(name, () -> new BlockItem(block.get(), properties));
	}
	
	public static <T extends Mob> RegistryObject<Item> registerSpawnEgg(String name, Supplier<EntityType<T>> entity, int color1, int color2) 
	{
		return ITEMS.register(name, () -> new ForgeSpawnEggItem(entity, color1, color2, new Item.Properties()));
	}
}
