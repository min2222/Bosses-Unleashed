package com.min01.unleashed.event;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.WormholeEntity;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.misc.UnleashedTags;
import com.min01.unleashed.misc.WormholeSpawnGroupData;
import com.min01.unleashed.network.UnleashedNetwork;
import com.min01.unleashed.network.UpdateStarfieldPacket;
import com.min01.unleashed.util.UnleashedUtil;
import com.min01.unleashed.world.UnleashedSavedData;
import com.min01.unleashed.world.UnleashedWorlds;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BossesUnleashed.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class EventHandlerForge 
{
	@SubscribeEvent
	public static void onExplostionDetonate(ExplosionEvent.Detonate event)
	{
		event.getAffectedEntities().removeIf(t -> t instanceof ItemEntity itemEntity && itemEntity.getItem().is(UnleashedTags.EXPLOSION_IMMUNE));
	}
	
	@SubscribeEvent
	public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event)
	{
		Mob entity = event.getEntity();
		MobSpawnType type = event.getSpawnType();
		ServerLevelAccessor accessor = event.getLevel();
		ServerLevel level = accessor.getLevel();
		DifficultyInstance difficulty = event.getDifficulty();
		SpawnGroupData data = event.getSpawnData();
		BlockPos blockPos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
		if(!UnleashedConfig.spawnWormhole.get())
		{
			return;
		}
		if(difficulty.getDifficulty() != Difficulty.PEACEFUL && level.dimension() == Level.END && type == MobSpawnType.NATURAL && data == null)
		{
			if(entity instanceof EnderMan enderMan && level.getBiome(blockPos).is(UnleashedTags.WORMHOLE_SPAWNABLE))
			{
				if(enderMan.getRandom().nextFloat() <= UnleashedConfig.wormholeSpawnChance.get() / 100.0F)
				{
					WormholeEntity wormhole = new WormholeEntity(UnleashedEntities.WORMHOLE.get(), enderMan.level);
					wormhole.setPos(enderMan.position());
					level.addFreshEntity(wormhole);
					event.setSpawnCancelled(true);
					event.setSpawnData(new WormholeSpawnGroupData());
				}
			}
		}
	}
	
	@SubscribeEvent
	public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event)
	{
		Player player = event.getEntity();
		Level level = player.level;
		ResourceKey<Level> dimension = event.getTo();
		if(dimension == UnleashedWorlds.CELESTIAL_FIELD && UnleashedConfig.spawnJellyfish.get())
		{
			UnleashedSavedData data = UnleashedSavedData.get(level);
			if(data != null && !data.isJellyfishSpawned())
			{
				CelestialJellyfishEntity jellyfish = new CelestialJellyfishEntity(UnleashedEntities.CELESTIAL_JELLYFISH.get(), level);
				float yRot = player.getRandom().nextFloat() * 360.0F;
				Vec3 lookPos = UnleashedUtil.getViewVector(player.position(), 0.0F, player.getYHeadRot() + yRot, 0, 4.5F, player.getRandom().nextInt(10, 20));
				jellyfish.setPos(lookPos);
				level.addFreshEntity(jellyfish);
				data.setJellyfishSpawned(true);
			}
		}
	}
	
	@SubscribeEvent
	public static void onPlayerLoggedIn(PlayerLoggedInEvent event)
	{
		Player player = event.getEntity();
		Level level = player.level;
		UnleashedSavedData data = UnleashedSavedData.get(level);
		if(!level.isClientSide && data != null)
		{
			UnleashedNetwork.sendToAll(new UpdateStarfieldPacket(data.isStarfield()));	
		}
	}
	
	
    @SubscribeEvent
    public static void onEntityPlaceBlock(BlockEvent.EntityPlaceEvent event)
    {
    	Entity entity = event.getEntity();
    	Level level = entity.level;
    	if(level.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
    	{
    		boolean flag = true;
    		if(entity instanceof Player player)
    		{
    			flag = !player.getAbilities().instabuild;
    		}
    		if(flag)
    		{
        		event.setCanceled(true);
    		}
    	}
    }
	
	@SubscribeEvent
	public static void onLivingDeath(LivingDeathEvent event)
	{
		LivingEntity entity = event.getEntity();
		if(entity instanceof ServerPlayer player && player.level.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
		{
			UnleashedSavedData data = UnleashedSavedData.get(player.level);
			if(data != null && data.isJellyfishSpawned() && event.getSource().getEntity() instanceof CelestialJellyfishEntity)
			{
				player.setRespawnPosition(UnleashedWorlds.CELESTIAL_FIELD, player.blockPosition(), player.getRespawnAngle(), player.isRespawnForced(), false);
			}
		}
	}
	
	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent event)
	{
		Player player = event.player;
		UnleashedUtil.tickDash(player);
		UnleashedUtil.tickJellyfish(player);
		if(UnleashedUtil.isDash(player))
		{
			int tick = UnleashedUtil.getDashTick(player);
			if(tick % 2 == 0)
			{
				CelestialOrbEntity orb = new CelestialOrbEntity(UnleashedEntities.CELESTIAL_ORB.get(), player.level);
				orb.setDamage(15.0F);
				orb.setSize(2.0F);
				orb.setPos(player.position());
				orb.setOwner(player);
				player.level.addFreshEntity(orb);
			}
		}
	}
}