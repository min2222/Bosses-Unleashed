package com.min01.unleashed.effect;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedMobEffects
{
	public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, BossesUnleashed.MOD_ID);
	
	public static final RegistryObject<MobEffect> CURSE_OF_EMBER = MOB_EFFECTS.register("curse_of_ember", () -> new BaseMobEffect(MobEffectCategory.HARMFUL, 0xff00d4));
}
