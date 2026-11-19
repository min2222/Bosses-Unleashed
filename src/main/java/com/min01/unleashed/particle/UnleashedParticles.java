package com.min01.unleashed.particle;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.particle.GatherTrailParticle.GatherTrailParticleOption;
import com.mojang.serialization.Codec;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedParticles
{
	public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, BossesUnleashed.MODID);

	public static final RegistryObject<SimpleParticleType> CELESTIAL_EXPLOSION = PARTICLES.register("celestial_explosion", () -> new SimpleParticleType(false));
	public static final RegistryObject<SimpleParticleType> ARCANA_FLAME = PARTICLES.register("arcana_flame", () -> new SimpleParticleType(false));
	public static final RegistryObject<ParticleType<GatherTrailParticleOption>> GATHER_TRAIL = PARTICLES.register("gather_trail", () -> new ParticleType<>(false, GatherTrailParticleOption.DESERIALIZER)
	{
		@Override
		public Codec<GatherTrailParticleOption> codec()
		{
			return GatherTrailParticleOption.CODEC;
		}
	});
}
