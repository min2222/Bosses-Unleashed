package com.min01.unleashed.entity;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.living.CultistEntity;
import com.min01.unleashed.entity.living.CultistShamanEntity;
import com.min01.unleashed.entity.living.MiniJellyfishEntity;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.projectile.ArcanaLaserEntity;
import com.min01.unleashed.entity.projectile.ArcanaOrbEntity;
import com.min01.unleashed.entity.projectile.CelestialBeamEntity;
import com.min01.unleashed.entity.projectile.CelestialExplosionEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class UnleashedEntities
{
	public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BossesUnleashed.MODID);
	
	public static final RegistryObject<EntityType<CameraShakeEntity>> CAMERA_SHAKE = registerEntity("camera_shake", EntityType.Builder.<CameraShakeEntity>of(CameraShakeEntity::new, MobCategory.MISC).sized(0.0F, 0.0F));

	public static final RegistryObject<EntityType<MiniJellyfishEntity>> MINI_JELLYFISH = registerEntity("mini_jellyfish", createBuilder(MiniJellyfishEntity::new, MobCategory.CREATURE).sized(0.875F, 0.5F).fireImmune());
	public static final RegistryObject<EntityType<CelestialJellyfishEntity>> CELESTIAL_JELLYFISH = registerEntity("celestial_jellyfish", createBuilder(CelestialJellyfishEntity::new, MobCategory.MONSTER).sized(0.875F, 0.5F).fireImmune());
	
	public static final RegistryObject<EntityType<CelestialOrbEntity>> CELESTIAL_ORB = registerEntity("celestial_orb", createBuilder(CelestialOrbEntity::new, MobCategory.MISC).fireImmune().sized(0.5F, 0.5F));
	public static final RegistryObject<EntityType<CelestialBeamEntity>> CELESTIAL_BEAM = registerEntity("celestial_beam", createBuilder(CelestialBeamEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).updateInterval(1));
	public static final RegistryObject<EntityType<CelestialExplosionEntity>> CELESTIAL_EXPLOSION = registerEntity("celestial_explosion", createBuilder(CelestialExplosionEntity::new, MobCategory.MISC).sized(5.0F, 5.0F));
	public static final RegistryObject<EntityType<WormholeEntity>> WORMHOLE = registerEntity("wormhole", createBuilder(WormholeEntity::new, MobCategory.MISC).sized(3.0F, 3.0F));
	
	//public static final RegistryObject<EntityType<MadLumberjackEntity>> MAD_LUMBERJACK = registerEntity("the_mad_lumberjack", createBuilder(MadLumberjackEntity::new, MobCategory.MONSTER).sized(2.75F, 4.875F));

	//public static final RegistryObject<EntityType<BearTrapEntity>> BEAR_TRAP = registerEntity("bear_trap", createBuilder(BearTrapEntity::new, MobCategory.MISC).noSummon().sized(2.875F, 0.25F));
	
	public static final RegistryObject<EntityType<NoxEntity>> NOX = registerEntity("nox", createBuilder(NoxEntity::new, MobCategory.MONSTER).fireImmune().sized(1.38F, 3.31F));
	public static final RegistryObject<EntityType<ArcanaOrbEntity>> ARCANA_ORB = registerEntity("arcana_orb", createBuilder(ArcanaOrbEntity::new, MobCategory.MISC).fireImmune().sized(0.5F, 0.5F).clientTrackingRange(100));
	public static final RegistryObject<EntityType<ArcanaLaserEntity>> ARCANA_LASER = registerEntity("arcana_laser", createBuilder(ArcanaLaserEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).updateInterval(1));
	
	public static final RegistryObject<EntityType<CultistEntity>> CULTIST = registerEntity("cultist", createBuilder(CultistEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F));
	public static final RegistryObject<EntityType<CultistShamanEntity>> CULTIST_SHAMAN = registerEntity("cultist_shaman", createBuilder(CultistShamanEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F));
	
	public static <T extends Entity> EntityType.Builder<T> createBuilder(EntityType.EntityFactory<T> factory, MobCategory category)
	{
		return EntityType.Builder.<T>of(factory, category);
	}
	
	public static <T extends Entity> RegistryObject<EntityType<T>> registerEntity(String name, EntityType.Builder<T> builder) 
	{
		return ENTITY_TYPES.register(name, () -> builder.build(ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, name).toString()));
	}
}
