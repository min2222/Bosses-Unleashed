package com.min01.unleashed.entity;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.entity.living.CelestialJellyfishCloneEntity;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.living.CultistEntity;
import com.min01.unleashed.entity.living.CultistShamanEntity;
import com.min01.unleashed.entity.living.MiniJellyfishEntity;
import com.min01.unleashed.entity.living.NoxEntity;
import com.min01.unleashed.entity.projectile.ArcanaFireballEntity;
import com.min01.unleashed.entity.projectile.ArcanaFlamePillarEntity;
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

	public static final RegistryObject<EntityType<CelestialJellyfishEntity>> CELESTIAL_JELLYFISH = registerEntity("celestial_jellyfish", createBuilder(CelestialJellyfishEntity::new, MobCategory.MONSTER).sized(0.875F, 0.5F).fireImmune().clientTrackingRange(100));
	public static final RegistryObject<EntityType<CelestialJellyfishCloneEntity>> CELESTIAL_JELLYFISH_CLONE = registerEntity("celestial_jellyfish_clone", createBuilder(CelestialJellyfishCloneEntity::new, MobCategory.MONSTER).sized(0.875F, 0.5F).fireImmune().clientTrackingRange(100));
	public static final RegistryObject<EntityType<MiniJellyfishEntity>> MINI_JELLYFISH = registerEntity("mini_jellyfish", createBuilder(MiniJellyfishEntity::new, MobCategory.CREATURE).sized(0.875F, 0.5F).fireImmune());
	
	public static final RegistryObject<EntityType<CelestialOrbEntity>> CELESTIAL_ORB = registerEntity("celestial_orb", createBuilder(CelestialOrbEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).fireImmune().clientTrackingRange(100));
	public static final RegistryObject<EntityType<CelestialExplosionEntity>> CELESTIAL_EXPLOSION = registerEntity("celestial_explosion", createBuilder(CelestialExplosionEntity::new, MobCategory.MISC).sized(5.0F, 5.0F).clientTrackingRange(100));
	public static final RegistryObject<EntityType<WormholeEntity>> WORMHOLE = registerEntity("wormhole", createBuilder(WormholeEntity::new, MobCategory.MISC).sized(3.0F, 3.0F).clientTrackingRange(100));
	
	public static final RegistryObject<EntityType<NoxEntity>> NOX = registerEntity("nox", createBuilder(NoxEntity::new, MobCategory.MONSTER).sized(1.38F, 3.31F).fireImmune());
	public static final RegistryObject<EntityType<ArcanaFireballEntity>> ARCANA_FIREBALL = registerEntity("arcana_fireball", createBuilder(ArcanaFireballEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).fireImmune());
	public static final RegistryObject<EntityType<ArcanaFlamePillarEntity>> ARCANA_FLAME_PILLAR = registerEntity("arcana_flame_pillar", createBuilder(ArcanaFlamePillarEntity::new, MobCategory.MISC).sized(1.5F, 0.1F).fireImmune().clientTrackingRange(100));
	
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
