package com.min01.unleashed.event;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.misc.ForceChunkManager;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CelestialJellyfishCloneEntity;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.living.CultistEntity;
import com.min01.unleashed.entity.living.CultistShamanEntity;
import com.min01.unleashed.entity.living.MiniJellyfishEntity;
import com.min01.unleashed.entity.living.NoxEntity;

import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = BossesUnleashed.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class EventHandler 
{
	@SubscribeEvent
	public static void onFMLCommonSetup(FMLCommonSetupEvent event)
	{
		event.enqueueWork(() -> 
		{
			ForgeChunkManager.setForcedChunkLoadingCallback(BossesUnleashed.MOD_ID, ForceChunkManager::removeAllTickets);
		});
	}
	
    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) 
    {
    	event.put(UnleashedEntities.CELESTIAL_JELLYFISH.get(), CelestialJellyfishEntity.createAttributes().build());
    	event.put(UnleashedEntities.CELESTIAL_JELLYFISH_CLONE.get(), CelestialJellyfishCloneEntity.createAttributes().build());
    	event.put(UnleashedEntities.MINI_JELLYFISH.get(), MiniJellyfishEntity.createAttributes().build());
    	
    	event.put(UnleashedEntities.NOX.get(), NoxEntity.createAttributes().build());
    	event.put(UnleashedEntities.CULTIST.get(), CultistEntity.createAttributes().build());
    	event.put(UnleashedEntities.CULTIST_SHAMAN.get(), CultistShamanEntity.createAttributes().build());
    }
    
    @SubscribeEvent
    public static void onSpawnPlacementRegister(SpawnPlacementRegisterEvent event)
    {
    	event.register(UnleashedEntities.CULTIST.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CultistEntity::checkCultistSpawnRules, Operation.AND);
    	event.register(UnleashedEntities.CULTIST_SHAMAN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CultistEntity::checkCultistSpawnRules, Operation.AND);
    }
}
