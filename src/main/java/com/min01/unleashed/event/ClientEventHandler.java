package com.min01.unleashed.event;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.ModdedBossBar;
import com.min01.unleashed.api.geom.JavaModelUnbakedGeometry;
import com.min01.unleashed.block.UnleashedBlocks;
import com.min01.unleashed.blockentity.renderer.EmberAltarRenderer;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.model.CelestialJellyfishCloneModel;
import com.min01.unleashed.entity.model.CelestialJellyfishModel;
import com.min01.unleashed.entity.model.CubeModel;
import com.min01.unleashed.entity.model.CultistModel;
import com.min01.unleashed.entity.model.CultistShamanModel;
import com.min01.unleashed.entity.model.JellyfishModel;
import com.min01.unleashed.entity.model.MaskModel;
import com.min01.unleashed.entity.model.MiniJellyfishModel;
import com.min01.unleashed.entity.model.NoxModel;
import com.min01.unleashed.entity.renderer.ArcanaFireballRenderer;
import com.min01.unleashed.entity.renderer.CelestialExplosionRenderer;
import com.min01.unleashed.entity.renderer.CelestialJellyfishCloneRenderer;
import com.min01.unleashed.entity.renderer.CelestialJellyfishRenderer;
import com.min01.unleashed.entity.renderer.CelestialOrbRenderer;
import com.min01.unleashed.entity.renderer.CultistRenderer;
import com.min01.unleashed.entity.renderer.CultistShamanRenderer;
import com.min01.unleashed.entity.renderer.MiniJellyfishRenderer;
import com.min01.unleashed.entity.renderer.NoneRenderer;
import com.min01.unleashed.entity.renderer.NoxRenderer;
import com.min01.unleashed.entity.renderer.WormholeRenderer;
import com.min01.unleashed.item.CelestialJellyfishUmbrellaItem;
import com.min01.unleashed.item.UnleashedItems;
import com.min01.unleashed.item.model.CelestialJellyfishArmorModel;
import com.min01.unleashed.item.model.DestroyerModel;
import com.min01.unleashed.item.model.HarvesterModel;
import com.min01.unleashed.misc.UnleashedArmPoses;
import com.min01.unleashed.particle.ArcanaFlameParticle;
import com.min01.unleashed.particle.CelestialExplosionParticle;
import com.min01.unleashed.particle.DustPillarParticle;
import com.min01.unleashed.particle.ShockwaveParticle;
import com.min01.unleashed.particle.UnleashedParticles;
import com.min01.unleashed.shader.UnleashedShaders;
import com.min01.unleashed.world.effects.CelestialFieldDimensionSpecialEffects;

import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = BossesUnleashed.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEventHandler 
{
	@SubscribeEvent
	public static void onFMLClientSetup(FMLClientSetupEvent event)
	{
		event.enqueueWork(() ->
		{
	        ItemProperties.register(UnleashedItems.CELESTIAL_JELLYFISH_UMBRELLA.get(), ResourceLocation.parse("folded"), (pStack, pLevel, pEntity, pSeed) ->
	        {
	        	return CelestialJellyfishUmbrellaItem.isUnfolded(pStack) ? 0.0F : 1.0F;
	        });
			UnleashedArmPoses.registerArmPoses();
	    	ModdedBossBar.register(() -> UnleashedEntities.CELESTIAL_JELLYFISH.get(), "celestial_jellyfish_bossbar", "celestial_jellyfish_bossbar_frame", 140, 32, 15, 0, 7, 135.0F, ChatFormatting.AQUA);
	    	ModdedBossBar.register(() -> UnleashedEntities.NOX.get(), "nox_bossbar", "nox_bossbar_frame", 141, 25, 22, 0, 7, 131.0F, ChatFormatting.RED);
		});
	}
	
    @SubscribeEvent
    public static void onRegisterDimensionSpecialEffects(RegisterDimensionSpecialEffectsEvent event)
    {
    	event.register(ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "celestial_field"), new CelestialFieldDimensionSpecialEffects());
    }
    
	@SubscribeEvent
	public static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders event)
	{
		event.register("java_model", JavaModelUnbakedGeometry.Loader.INSTANCE);
	}
	
	@SubscribeEvent
	public static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event)
	{
		event.registerReloadListener(new UnleashedShaders());
	}
	
	@SubscribeEvent
	public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event)
	{
		event.registerSpriteSet(UnleashedParticles.CELESTIAL_EXPLOSION.get(), CelestialExplosionParticle.Provider::new);
		event.registerSpriteSet(UnleashedParticles.ARCANA_FLAME.get(), ArcanaFlameParticle.Provider::new);
		event.registerSpecial(UnleashedParticles.DUST_PILLAR.get(), new DustPillarParticle.Provider());
		event.registerSpriteSet(UnleashedParticles.SHOCKWAVE.get(), ShockwaveParticle.Provider::new);
	}
	
    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event)
    {
    	event.registerLayerDefinition(CubeModel.LAYER_LOCATION, CubeModel::createBodyLayer);

    	event.registerLayerDefinition(JellyfishModel.LAYER_LOCATION, JellyfishModel::createBodyLayer);
    	event.registerLayerDefinition(MiniJellyfishModel.LAYER_LOCATION, MiniJellyfishModel::createBodyLayer);
    	event.registerLayerDefinition(CelestialJellyfishModel.LAYER_LOCATION, CelestialJellyfishModel::createBodyLayer);
    	event.registerLayerDefinition(CelestialJellyfishCloneModel.LAYER_LOCATION, CelestialJellyfishCloneModel::createBodyLayer);
    	event.registerLayerDefinition(CelestialJellyfishArmorModel.LAYER_LOCATION, CelestialJellyfishArmorModel::createBodyLayer);

    	event.registerLayerDefinition(NoxModel.LAYER_LOCATION, NoxModel::createBodyLayer);
    	event.registerLayerDefinition(MaskModel.LAYER_LOCATION, MaskModel::createBodyLayer);
    	event.registerLayerDefinition(CultistModel.LAYER_LOCATION, CultistModel::createBodyLayer);
    	event.registerLayerDefinition(CultistShamanModel.LAYER_LOCATION, CultistShamanModel::createBodyLayer);
    	event.registerLayerDefinition(HarvesterModel.LAYER_LOCATION, HarvesterModel::createBodyLayer);
    	event.registerLayerDefinition(DestroyerModel.LAYER_LOCATION, DestroyerModel::createBodyLayer);
    }
    
    @SubscribeEvent
    public static void onRegisterBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerBlockEntityRenderer(UnleashedBlocks.EMBER_ALTAR_BLOCK_ENTITY.get(), EmberAltarRenderer::new);
    }
    
    @SubscribeEvent
    public static void onRegisterEntityRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
    	event.registerEntityRenderer(UnleashedEntities.CAMERA_SHAKE.get(), NoneRenderer::new);

    	event.registerEntityRenderer(UnleashedEntities.WORMHOLE.get(), WormholeRenderer::new);
    	event.registerEntityRenderer(UnleashedEntities.CELESTIAL_JELLYFISH.get(), CelestialJellyfishRenderer::new);
    	event.registerEntityRenderer(UnleashedEntities.CELESTIAL_JELLYFISH_CLONE.get(), CelestialJellyfishCloneRenderer::new);
    	event.registerEntityRenderer(UnleashedEntities.MINI_JELLYFISH.get(), MiniJellyfishRenderer::new);
    	event.registerEntityRenderer(UnleashedEntities.CELESTIAL_ORB.get(), CelestialOrbRenderer::new);
    	event.registerEntityRenderer(UnleashedEntities.CELESTIAL_EXPLOSION.get(), CelestialExplosionRenderer::new);
    	
    	event.registerEntityRenderer(UnleashedEntities.NOX.get(), NoxRenderer::new);
    	event.registerEntityRenderer(UnleashedEntities.ARCANA_FIREBALL.get(), ArcanaFireballRenderer::new);
    	event.registerEntityRenderer(UnleashedEntities.ARCANA_FLAME_PILLAR.get(), NoneRenderer::new);
    	event.registerEntityRenderer(UnleashedEntities.CULTIST.get(), CultistRenderer::new);
    	event.registerEntityRenderer(UnleashedEntities.CULTIST_SHAMAN.get(), CultistShamanRenderer::new);
    }
}
