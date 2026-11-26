package com.min01.unleashed.event;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.util.ForceChunkManager;
import com.min01.unleashed.api.util.PositionTypes;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.effect.UnleashedMobEffects;
import com.min01.unleashed.entity.UnleashedEntities;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.entity.projectile.CelestialOrbEntity;
import com.min01.unleashed.misc.UnleashedTags;
import com.min01.unleashed.util.UnleashedUtil;
import com.min01.unleashed.world.UnleashedWorlds;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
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
	public static void onEntityLeaveLevel(EntityLeaveLevelEvent event)
	{
		Entity entity = event.getEntity();
		if(entity instanceof Player player)
		{
			UnleashedUtil.removeJellyfish(player);
		}
	}
	
	@SubscribeEvent
	public static void onLivingDeath(LivingDeathEvent event)
	{
		LivingEntity entity = event.getEntity();
		DamageSource source = event.getSource();
		if(entity instanceof Player player)
		{
			UnleashedUtil.removeJellyfish(player);
		}
		if(entity instanceof ServerPlayer player && player.level.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
		{
			//respawn in same position if killed by jellyfish in celestial field;
			if(source.getEntity() instanceof CelestialJellyfishEntity)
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
				orb.setDamage(UnleashedConfig.umbrellaOrbDamage.get().floatValue());
				orb.setSize(2.0F);
				orb.setPos(player.position());
				orb.setOwner(player);
				player.level.addFreshEntity(orb);
			}

			if(player.horizontalCollision && UnleashedConfig.umbrellaClimbMode.get())
			{
				Vec3 start = player.position();
				Vec3 end = UnleashedUtil.getViewVector(player.position(), 0.0F, player.getYHeadRot(), 0, 0, 1.0F);
				
				BlockPos groundPos = UnleashedUtil.getPosition(player.level, end, PositionTypes.GROUND).above();
				Vec3 ground = Vec3.atCenterOf(groundPos);
				Vec3 dir = ground.subtract(start);
				
				double dist = UnleashedUtil.getSpeedToward(start, end);
				double distY = Math.sqrt(dir.y * dir.y) / 2.2F;
				
				UnleashedUtil.dashToward(player, Math.min(dist, 1.0F), Math.min(distY, 0.1F));
				UnleashedUtil.setDashTick(player, tick + 1);
			}
		}
	}
}