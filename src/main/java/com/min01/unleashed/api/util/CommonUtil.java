package com.min01.unleashed.api.util;

import java.util.Iterator;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.joml.Math;

import com.min01.unleashed.mixin.LevelInvoker;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.LogicalSidedProvider;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkEvent;

public class CommonUtil
{
	public static void getClientLevel(Consumer<Level> consumer)
	{
		LogicalSidedProvider.CLIENTWORLD.get(LogicalSide.CLIENT).filter(ClientLevel.class::isInstance).ifPresent(level -> 
		{
			consumer.accept(level);
		});
	}
	
	public static void handlePacket(Supplier<NetworkEvent.Context> supplier, Consumer<NetworkEvent.Context> consumer)
	{
		NetworkEvent.Context ctx = supplier.get();
		ctx.enqueueWork(() ->
		{
			consumer.accept(ctx);
		});
		ctx.setPacketHandled(true);
	}

	public static LevelEntityGetter<Entity> getEntityGetter(Level level)
	{
		return ((LevelInvoker) level).bossesunleashed$invoke_getEntities();
	}

	//for get entity by uuid in client side;
	public static Entity getEntityByUUID(Level level, UUID uuid)
	{
		LevelEntityGetter<Entity> getter = getEntityGetter(level);
		return getter.get(uuid);
	}
	
	public static void spawnDebugParticle(Level level, AABB aabb)
	{
		//0.625 = 10 / 16 (block size);
		spawnDebugParticle(level, aabb, ParticleTypes.FLAME, 0.625F);
	}

	//for visualize AABB;
	public static void spawnDebugParticle(Level level, AABB aabb, ParticleOptions particle, float spacing)
	{
		if(level instanceof ServerLevel serverLevel)
		{
			for(double x = aabb.minX; x < aabb.maxX; x += spacing)
			{
				serverLevel.sendParticles(particle, x, aabb.minY, aabb.minZ, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, x, aabb.minY, aabb.maxZ, 1, 0.0, 0.0, 0.0, 0.0);
				
				serverLevel.sendParticles(particle, x, aabb.maxY, aabb.minZ, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, x, aabb.maxY, aabb.maxZ, 1, 0.0, 0.0, 0.0, 0.0);
			}
			
			for(double y = aabb.minY; y < aabb.maxY; y += spacing)
			{
				serverLevel.sendParticles(particle, aabb.minX, y, aabb.minZ, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, aabb.maxX, y, aabb.maxZ, 1, 0.0, 0.0, 0.0, 0.0);
				
				serverLevel.sendParticles(particle, aabb.maxX, y, aabb.minZ, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, aabb.minX, y, aabb.maxZ, 1, 0.0, 0.0, 0.0, 0.0);
			}
			
			for(double z = aabb.minZ; z < aabb.maxZ; z += spacing)
			{
				serverLevel.sendParticles(particle, aabb.minX, aabb.minY, z, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, aabb.maxX, aabb.minY, z, 1, 0.0, 0.0, 0.0, 0.0);
				
				serverLevel.sendParticles(particle, aabb.minX, aabb.maxY, z, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, aabb.maxX, aabb.maxY, z, 1, 0.0, 0.0, 0.0, 0.0);
			}
		}
	}

	public static void inflictMobEffect(LivingEntity entity, MobEffect effect, int durationInTicks, int maxAmplifier)
	{
		int amplifier = 0;
		if(entity.hasEffect(effect))
		{
			MobEffectInstance instance = entity.getEffect(effect);
			amplifier = instance.getAmplifier() + 1;
		}
		entity.addEffect(new MobEffectInstance(effect, durationInTicks, Math.min(amplifier, maxAmplifier)));
	}
	
	public static Vec3 getRandomPosition(RandomSource random, Vec3 start, double range)
	{
		return getRandomPosition(random, start, range, range, range);
	}
	
	//copied from BaseSpawner;
	public static Vec3 getRandomPosition(RandomSource random, Vec3 start, double xRange, double yRange, double zRange)
	{
        double x = start.x + (random.nextDouble() - random.nextDouble()) * xRange + 0.5D;
        double y = start.y + (random.nextDouble() - random.nextDouble()) * yRange + 0.5D;
        double z = start.z + (random.nextDouble() - random.nextDouble()) * zRange + 0.5D;
        return new Vec3(x, y, z);
	}
	
	public static Vec3 getRandomPositionAABB(AABB box, RandomSource random, double radius) 
	{
		double x = Mth.lerp(random.nextDouble(), box.minX, box.maxX) + (random.nextDouble() - 0.5D) * radius;
		double y = Mth.lerp(random.nextDouble(), box.minY, box.maxY) + (random.nextDouble() - 0.5D) * radius;
		double z = Mth.lerp(random.nextDouble(), box.minZ, box.maxZ) + (random.nextDouble() - 0.5D) * radius;
		return new Vec3(x, y, z);
	}
	
	public static void syncBodyToHead(LivingEntity entity)
	{
		entity.yBodyRot = entity.yHeadRot;
	}
	
    //copied from WalkAnimationState;
    public static boolean isMoving(LivingEntity entity, float threshold) 
    {
    	return entity.walkAnimation.speed() > threshold;
    }
	
    public static boolean isMoving(Entity entity)
    {
    	return isMoving(entity, 2.5000003E-7D);
    }
    
    //copied from BodyRotationControl;
    public static boolean isMoving(Entity entity, double threshold)
    {
    	double x = entity.getX() - entity.xo;
    	double z = entity.getZ() - entity.zo;
    	return x * x + z * z > threshold;
    }
    
    public static boolean isNight(LevelAccessor level)
    {
    	return level.dayTime() % 24000L >= 13000L;
    }
	
	public static boolean isModLoaded(String modId)
	{
		return ModList.get().isLoaded(modId);
	}
	
	public static boolean isDone(ServerPlayer player, String name)
	{
		Advancement advancement = getAdvancement(player, name);
		PlayerAdvancements advancements = player.getAdvancements();
		AdvancementProgress progress = advancements.getOrStartProgress(advancement);
		return progress.isDone();
	}
	
	public static void awardAdvancement(ServerPlayer player, String name)
	{
		Advancement advancement = getAdvancement(player, name);
		PlayerAdvancements advancements = player.getAdvancements();
		AdvancementProgress progress = advancements.getOrStartProgress(advancement);
		if(!progress.isDone())
		{
			progress.getRemainingCriteria().forEach(t -> advancements.award(advancement, t));
		}
	}
	
	public static Advancement getAdvancement(ServerPlayer player, String name) 
	{
		MinecraftServer server = player.server;
		ServerAdvancementManager manager = server.getAdvancements();
		return manager.getAdvancement(ResourceLocation.parse(name));
	}
	
	public static boolean isArmorFullset(Entity entity, Predicate<ArmorItem> predicate)
	{
		Iterator<ItemStack> iterator = entity.getArmorSlots().iterator();
		int i = 0;
		while(iterator.hasNext())
		{
			ItemStack stack = iterator.next();
			if(!(stack.getItem() instanceof ArmorItem armor) || !predicate.test(armor))
			{
				continue;
			}
			i++;
		}
		return i >= 4;
	}
	
	//lock rotation of entity, need to call every tick;
	public static void lookAtDirection(Entity entity, Anchor anchor)
	{
		entity.lookAt(anchor, entity.position().add(entity.getDeltaMovement().scale(100.0F)));
	}
	
	public static void dashToward(Entity entity, double scale)
	{
		dashToward(entity, scale, 0);
	}
	
	public static void dashToward(Entity entity, double xz, double y)
	{
		dash(entity, entity.getYHeadRot(), 90.0D, xz, y);
	}
	
	public static void dashBackward(Entity entity, double scale)
	{
		dashBackward(entity, scale, 0);
	}
	
	public static void dashBackward(Entity entity, double xz, double y)
	{
		dash(entity, entity.getYHeadRot(), -90.0D, xz, y);
	}
	
	public static void dash(Entity entity, double yRot, double degrees, double xz, double y)
	{
		double x = Math.cos(Math.toRadians(yRot + degrees));
        double z = Math.sin(Math.toRadians(yRot + degrees));
        entity.push(xz * x, y, xz * z);
	}
	
    //copied from LivingEntity;
	public static boolean isDamageSourceBlocked(DamageSource source, LivingEntity living, Predicate<Entity> predicate, Predicate<Item> itemPredicate) 
	{
		Entity entity = source.getDirectEntity();
		if(entity instanceof AbstractArrow arrow && arrow.getPierceLevel() > 0) 
		{
			return false;
		}
		if(predicate.test(entity) && !source.is(DamageTypeTags.BYPASSES_SHIELD) && isBlocking(living, itemPredicate))
		{
			Vec3 sourcePosition = source.getSourcePosition();
			if(sourcePosition != null)
			{
				Vec3 view = living.getViewVector(1.0F);
				Vec3 to = sourcePosition.vectorTo(living.position()).normalize();
				to = new Vec3(to.x, 0.0D, to.z);
				if(to.dot(view) < 0.0D)
				{
					return true;
				}
			}
		}
		return false;
	}
    
    //copied from LivingEntity;
	public static boolean isBlocking(LivingEntity living, Predicate<Item> predicate)
	{
		ItemStack stack = living.getUseItem();
		if(living.isUsingItem() && !stack.isEmpty()) 
		{
			Item item = stack.getItem();
			if(!predicate.test(item)) 
			{
				return false;
			}
			else
			{
				return item.getUseDuration(stack) - living.getUseItemRemainingTicks() >= 5;
			}
		}
		else
		{
			return false;
		}
	}
	
	//copied from Player;
    public static void disableShield(LivingEntity entity, DamageSource source, int tick)
    {
    	if(entity.isDamageSourceBlocked(source))
    	{
        	if(entity instanceof Player player)
        	{
        		player.getCooldowns().addCooldown(entity.getUseItem().getItem(), tick);
        	}
            entity.stopUsingItem();
            entity.level.broadcastEntityEvent(entity, (byte) 30);
    	}
    }
    
	//basic traveling for swimming & flying mobs;
    public static void travel(Mob mob, Vec3 travelVector, float speedModifier)
    {
    	if(mob.isEffectiveAi())
    	{
    		mob.moveRelative(speedModifier, travelVector);
    		mob.move(MoverType.SELF, mob.getDeltaMovement());
    		mob.setDeltaMovement(mob.getDeltaMovement().scale(0.9F));
    	}
    	//includeHeight is true;
    	mob.calculateEntityAnimation(true);
    }
    
	//copied from WaterAnimal;
	public static void handleAirSupply(Mob mob, int airSupply) 
	{
		if(mob.isAlive() && !mob.isInWaterOrBubble())
		{
			mob.setAirSupply(airSupply - 1);
			if(mob.getAirSupply() == -20)
			{
				mob.setAirSupply(0);
				mob.hurt(mob.damageSources().drown(), 2.0F);
			}
		} 
		else 
		{
			mob.setAirSupply(mob.getMaxAirSupply());
		}
	}
	
	public static void flop(LivingEntity entity)
	{
		flop(entity, SoundEvents.COD_FLOP, 1.0F, entity.getVoicePitch(), 0.5F);
	}
	
	//copied from AbstractFish
	public static void flop(LivingEntity entity, SoundEvent sound, float volume, float pitch, float yMotion)
	{
        if(!entity.isInWater() && entity.onGround() && entity.verticalCollision) 
        {
        	RandomSource random = entity.getRandom();
        	Vec3 motion = new Vec3((random.nextFloat() * 2.0F - 1.0F) * 0.05F, yMotion, (random.nextFloat() * 2.0F - 1.0F) * 0.05F);
        	entity.addDeltaMovement(motion);
        	entity.setOnGround(false);
        	entity.hasImpulse = true;
        	entity.playSound(sound, volume, pitch);
        }
	}
	
    public static void runAway(PathfinderMob mob, Vec3 pos)
    {
    	runAway(mob, DefaultRandomPos.getPosAway(mob, 16, 7, pos), 2.0F, !(mob instanceof TamableAnimal animal) || !animal.isInSittingPose());
    }
	
    public static void runAway(PathfinderMob mob, Vec3 pos, float speed, boolean canRun)
    {
    	if(canRun && pos != null)
    	{
            mob.setTarget(null);
            mob.getNavigation().moveTo(pos.x, pos.y, pos.z, speed);
    	}
    }
    
	//copied from WaterAnimal;
	public static boolean checkWaterSpawnRules(EntityType<?> type, ServerLevelAccessor serverLevel, MobSpawnType spawnType, BlockPos pos, RandomSource random) 
    {
		return serverLevel.getBlockState(pos.below()).is(Blocks.WATER) && serverLevel.getBlockState(pos.above()).is(Blocks.WATER);
    }
	
	//helper method for convert animation length;
	public static int convertToTick(float seconds)
	{
    	return (int) Math.floor(seconds * 20);
	}
    
    //copied from Mob;
    public static float rotlerp(float angle, float targetAngle, float maxIncrease) 
    {
        float f = Mth.wrapDegrees(targetAngle - angle);
        if(f > maxIncrease)
        {
        	f = maxIncrease;
        }
        if(f < -maxIncrease) 
        {
        	f = -maxIncrease;
        }
        return angle + f;
    }
    
    public static float horizontalDistanceTo(Entity entity, Entity target)
    {
    	return horizontalDistanceTo(entity.getX(), entity.getZ(), target.getX(), target.getZ());
    }
    
    public static float verticalDistanceTo(Entity entity, Entity target)
    {
    	return verticalDistanceTo(entity.getY(), target.getY());
    }
    
	public static float horizontalDistanceTo(double startX, double startZ, double endX, double endZ)
	{
		double lenX = startX - endX;
		double lenZ = startZ - endZ;
		return Mth.sqrt((float) (lenX * lenX + lenZ * lenZ));
	}
	
	public static float verticalDistanceTo(double startY, double endY)
	{
		double length = startY - endY;
		return Mth.sqrt((float) (length * length));
	}
    
	public static float distanceTo(Entity entity, Vec3 pos)
	{
		double x = entity.getX() - pos.x;
		double y = entity.getY() - pos.y;
		double z = entity.getZ() - pos.z;
		return Mth.sqrt((float) (x * x + y * y + z * z));
	}
	
	public static double percent(double baseValue, double percent)
	{
		return baseValue * percent / 100.0D;
	}
	
	//copied from Entity#lookAt;
	public static Vec2 lookAt(Vec3 start, Vec3 end)
	{
		double x = end.x - start.x;
		double y = end.y - start.y;
		double z = end.z - start.z;
		double root = Math.sqrt(x * x + z * z);
		double xRot = Mth.wrapDegrees((-(Mth.atan2(y, root) * (180.0F / Math.PI))));
		double yRot = Mth.wrapDegrees((Mth.atan2(z, x) * (180.0F / Math.PI)) - 90.0F);
	    return new Vec2((float) xRot, (float) yRot);
	}

	//simplified version;
	public static Vec3 getViewVector(Vec3 start, float xRot, float yRot, double dist)
	{
		return getViewVector(start, xRot, yRot, 0.0F, 0.0F, dist);
	}

	public static Vec3 getViewVector(Vec3 start, float xRot, float yRot, double l, double u, double f)
	{
		Vec3 forward = calculateViewVector(xRot, yRot);
		Vec3 up = calculateViewVector(xRot - 90.0F, yRot);
	    Vec3 left = forward.cross(up).scale(-1.0D);
		
		Vec3 offset = forward.scale(f).add(up.scale(u)).add(left.scale(l));
		return start.add(offset);
	}
	
	//copied from Entity#calculateViewVector;
	public static Vec3 calculateViewVector(float xRot, float yRot) 
	{
		float x = xRot * ((float) Math.PI / 180.0F);
		float y = -yRot * ((float) Math.PI / 180.0F);
		return new Vec3(Mth.sin(y) * Mth.cos(x), -Mth.sin(x), Mth.cos(y) * Mth.cos(x));
	}
	
	//originally Entity#getBlockPosBelowThatAffectsMyMovement, but it's protected;
	public static double getSpeedToward(Entity entity, Vec3 start, Vec3 end)
	{
		return getSpeedToward(entity, entity.blockPosition().below(), start, end);
	}
	
	public static double getSpeedToward(Entity entity, BlockPos belowPos, Vec3 start, Vec3 end)
	{
		float friction = entity.level.getBlockState(belowPos).getFriction(entity.level, belowPos, entity);
		//default friction if not on ground;
		return getSpeedToward(start, end, !entity.onGround() ? 0.6F : friction);
	}

	public static double getSpeedToward(Vec3 start, Vec3 end, float friction)
	{
		//0.91F = fixed value inside LivingEntity#travel;
		Vec3 dir = end.subtract(start);
		return dir.horizontalDistance() * (1.0F - friction * 0.91F);
	}
	
	public static Vec3 getVectorToward(Vec3 start, Vec3 end, double speed)
	{
		return end.subtract(start).normalize().scale(speed);
	}
	
	//for entity data serializers;
	public static void writeVec3(FriendlyByteBuf buf, Vec3 vec3)
	{
		buf.writeDouble(vec3.x);
		buf.writeDouble(vec3.y);
		buf.writeDouble(vec3.z);
	}
	
	public static Vec3 readVec3(FriendlyByteBuf buf)
	{
		return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
	}
	
	//CompoundTag version;
	public static CompoundTag writeVec3(Vec3 vec3)
	{
		CompoundTag tag = new CompoundTag();
		tag.putDouble("X", vec3.x);
		tag.putDouble("Y", vec3.y);
		tag.putDouble("Z", vec3.z);
		return tag;
	}
	
	public static Vec3 readVec3(CompoundTag tag)
	{
		return new Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z"));
	}
}