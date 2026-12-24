package com.min01.unleashed.particle;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.particle.OverrideParticleOption;
import com.mojang.serialization.Codec;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedParticles
{
	public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, BossesUnleashed.MOD_ID);

	public static final RegistryObject<SimpleParticleType> CELESTIAL_EXPLOSION = PARTICLES.register("celestial_explosion", () -> new SimpleParticleType(false));
	
	public static final RegistryObject<SimpleParticleType> SHOCKWAVE = PARTICLES.register("shockwave", () -> new SimpleParticleType(false));
	public static final RegistryObject<SimpleParticleType> CRACK = PARTICLES.register("crack", () -> new SimpleParticleType(false));
	
	public static final RegistryObject<ParticleType<OverrideParticleOption>> ARCANA_FLAME = PARTICLES.register("arcana_flame", () -> new ParticleType<OverrideParticleOption>(false, OverrideParticleOption.DESERIALIZER) 
	{
        @Override
        public Codec<OverrideParticleOption> codec()
        {
            return OverrideParticleOption.codec(ARCANA_FLAME.get());
        }
    });
	public static final RegistryObject<ParticleType<BlockParticleOption>> DUST_PILLAR = PARTICLES.register("dust_pillar", () -> new ParticleType<BlockParticleOption>(false, BlockParticleOption.DESERIALIZER) 
	{
        @Override
        public Codec<BlockParticleOption> codec()
        {
            return BlockParticleOption.codec(DUST_PILLAR.get());
        }
    });
}
