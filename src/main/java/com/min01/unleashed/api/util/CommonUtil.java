package com.min01.unleashed.api.util;

import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.joml.Math;

import com.min01.unleashed.mixin.LevelInvoker;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.LogicalSidedProvider;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkDirection;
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
	
	public static void handlePacket(Supplier<NetworkEvent.Context> supplier, LogicalSide side, Consumer<NetworkEvent.Context> consumer)
	{
		NetworkEvent.Context ctx = supplier.get();
		ctx.enqueueWork(() ->
		{
			NetworkDirection direction = ctx.getDirection();
			LogicalSide receptionSide = direction.getReceptionSide();
			if(side.isClient() && !receptionSide.isClient())
			{
				return;
			}
			if(side.isServer() && !receptionSide.isServer())
			{
				return;
			}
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
	public static void spawnDebugParticle(Level level, AABB aabb, ParticleOptions particle, float offset)
	{
		if(level instanceof ServerLevel serverLevel)
		{
			for(double x = aabb.minX; x < aabb.maxX; x += offset)
			{
				serverLevel.sendParticles(particle, x, aabb.minY, aabb.minZ, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, x, aabb.minY, aabb.maxZ, 1, 0.0, 0.0, 0.0, 0.0);
				
				serverLevel.sendParticles(particle, x, aabb.maxY, aabb.minZ, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, x, aabb.maxY, aabb.maxZ, 1, 0.0, 0.0, 0.0, 0.0);
			}
			
			for(double y = aabb.minY; y < aabb.maxY; y += offset)
			{
				serverLevel.sendParticles(particle, aabb.minX, y, aabb.minZ, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, aabb.maxX, y, aabb.maxZ, 1, 0.0, 0.0, 0.0, 0.0);
				
				serverLevel.sendParticles(particle, aabb.maxX, y, aabb.minZ, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, aabb.minX, y, aabb.maxZ, 1, 0.0, 0.0, 0.0, 0.0);
			}
			
			for(double z = aabb.minZ; z < aabb.maxZ; z += offset)
			{
				serverLevel.sendParticles(particle, aabb.minX, aabb.minY, z, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, aabb.maxX, aabb.minY, z, 1, 0.0, 0.0, 0.0, 0.0);
				
				serverLevel.sendParticles(particle, aabb.minX, aabb.maxY, z, 1, 0.0, 0.0, 0.0, 0.0);
				serverLevel.sendParticles(particle, aabb.maxX, aabb.maxY, z, 1, 0.0, 0.0, 0.0, 0.0);
			}
		}
	}
	
	//helper method for convert animation length;
	public static int convertToTick(float seconds)
	{
    	return (int) Math.ceil(seconds * 20);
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
    
    //copied from Mob, cause private;
    public static float rotlerp(float pAngle, float pTargetAngle, float pMaxIncrease) 
    {
        float f = Mth.wrapDegrees(pTargetAngle - pAngle);
        if(f > pMaxIncrease)
        {
        	f = pMaxIncrease;
        }
        if(f < -pMaxIncrease) 
        {
        	f = -pMaxIncrease;
        }
        return pAngle + f;
    }
	
	public static boolean isDone(ServerPlayer player, String name)
	{
		Advancement advancement = player.server.getAdvancements().getAdvancement(ResourceLocation.parse(name));
		AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
		return progress.isDone();
	}
	
	public static void awardAdvancement(ServerPlayer player, String name)
	{
		Advancement advancement = player.server.getAdvancements().getAdvancement(ResourceLocation.parse(name));
		AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
		if(!progress.isDone())
		{
			progress.getRemainingCriteria().forEach(t ->
			{
				player.getAdvancements().award(advancement, t);
			});
		}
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
	
	public static double percent(double baseValue, double percent)
	{
		return baseValue * percent / 100.0D;
	}
	
	public static boolean isModLoaded(String modid)
	{
		return ModList.get().isLoaded(modid);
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
	
	//copied from Entity#calculateViewVector, cause protected;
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
}
