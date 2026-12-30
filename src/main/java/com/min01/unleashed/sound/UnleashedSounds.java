package com.min01.unleashed.sound;

import com.min01.unleashed.BossesUnleashed;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedSounds 
{
	public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, BossesUnleashed.MOD_ID);

	public static final RegistryObject<SoundEvent> CELESTIAL_JELLYFISH_HURT = registerSound("celestial_jellyfish_hurt");
	public static final RegistryObject<SoundEvent> CELESTIAL_JELLYFISH_DASH = registerSound("celestial_jellyfish_dash");
	public static final RegistryObject<SoundEvent> CELESTIAL_JELLYFISH_TRANSFORM = registerSound("celestial_jellyfish_transform");
	public static final RegistryObject<SoundEvent> CELESTIAL_JELLYFISH_EXPLOSION = registerSound("celestial_jellyfish_explosion");
	public static final RegistryObject<SoundEvent> CELESTIAL_JELLYFISH_REWIND = registerSound("celestial_jellyfish_rewind");

	public static final RegistryObject<SoundEvent> CULTIST_HURT = registerSound("cultist_hurt");
	public static final RegistryObject<SoundEvent> CULTIST_DEATH = registerSound("cultist_death");
	
	public static final RegistryObject<SoundEvent> NOX_SMASH = registerSound("nox_smash");
	public static final RegistryObject<SoundEvent> NOX_SWING = registerSound("nox_swing");
	public static final RegistryObject<SoundEvent> NOX_PHASE2 = registerSound("nox_phase2");
	public static final RegistryObject<SoundEvent> NOX_BREATH = registerSound("nox_breath");
	public static final RegistryObject<SoundEvent> NOX_HURT = registerSound("nox_hurt");
	public static final RegistryObject<SoundEvent> NOX_DEATH = registerSound("nox_death");
	public static final RegistryObject<SoundEvent> MASK_OFFERING = registerSound("mask_offering");
	
	public static final RegistryObject<SoundEvent> LUMINESCENCE = registerSound("luminescence");
	public static final RegistryObject<SoundEvent> BLASPHEMY = registerSound("blasphemy");
	
	public static RegistryObject<SoundEvent> registerSound(String name) 
	{
		return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(BossesUnleashed.location(name)));
    }
}
