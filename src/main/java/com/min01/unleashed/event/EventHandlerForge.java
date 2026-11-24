package com.min01.unleashed.event;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.util.ForceChunkManager;
import com.min01.unleashed.effect.UnleashedMobEffects;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.misc.UnleashedTags;
import com.min01.unleashed.util.UnleashedUtil;
import com.min01.unleashed.world.UnleashedWorlds;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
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
	
	//TODO change spawning method;
	//and instead of manual field set, use similar system with BossMusicPlayer;
	/*@SubscribeEvent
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
	}*/
	
    @SubscribeEvent
    public static void onLivingEquipmentChange(LivingEquipmentChangeEvent event) 
    {
        LivingEntity entity = event.getEntity();
        if(entity instanceof Player player)
        {
        	UnleashedUtil.spawnJellyfish(player);
        }
    }
    
    //FIXME dupe bug on rejoin;
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerLoggedOutEvent event) 
    {
    	Player player = event.getEntity();
    	UnleashedUtil.removeJellyfish(player);
    }
    
    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) 
    {
    	Entity entity = event.getEntity();
        if(entity instanceof Player player)
        {
        	UnleashedUtil.removeJellyfish(player);
        }
    }
    
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event)
    {
    	ForceChunkManager.tick(event);
    }
	
    @SubscribeEvent
    public static void onEntityPlaceBlock(BlockEvent.EntityPlaceEvent event)
    {
    	Entity entity = event.getEntity();
    	Level level = entity.level;
    	if(level.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
    	{
    		if(!(entity instanceof Player player) || !player.getAbilities().instabuild)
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
			//TODO
			if(/*data != null && data.isJellyfishSpawned() && */event.getSource().getEntity() instanceof CelestialJellyfishEntity)
			{
				player.setRespawnPosition(UnleashedWorlds.CELESTIAL_FIELD, player.blockPosition(), player.getRespawnAngle(), player.isRespawnForced(), false);
			}
		}
	}
	
	@SubscribeEvent
	public static void onLivingHurt(LivingHurtEvent event)
	{
		LivingEntity entity = event.getEntity();
		DamageSource source = event.getSource();
		float amount = event.getAmount();
		if(source.is(DamageTypeTags.IS_FIRE))
		{
			if(entity.hasEffect(UnleashedMobEffects.CURSE_OF_EMBER.get()))
			{
				MobEffectInstance instance = entity.getEffect(UnleashedMobEffects.CURSE_OF_EMBER.get());
				//+ 1 since mob effect start from 0;
				int amplifier = instance.getAmplifier() + 1;
				//base amount + 10% of base amount per amplifier;
				event.setAmount((float) (amount + UnleashedUtil.percent(amount, amplifier * 10.0F)));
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