package com.min01.unleashed.entity;

import java.util.List;
import java.util.Set;

import com.min01.unleashed.api.misc.ForceChunkManager;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.entity.living.CelestialJellyfishEntity;
import com.min01.unleashed.world.UnleashedSavedData;
import com.min01.unleashed.world.UnleashedSavedData.RespawnData;
import com.min01.unleashed.world.UnleashedWorlds;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class WormholeEntity extends Entity
{
	private static final EntityDataAccessor<Boolean> CAN_DISAPPEAR = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> LIFE_TIME = SynchedEntityData.defineId(WormholeEntity.class, EntityDataSerializers.INT);
	
	public WormholeEntity(EntityType<?> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
		this.noCulling = true;
	}

	@Override
	protected void defineSynchedData() 
	{
		this.entityData.define(CAN_DISAPPEAR, false);
		this.entityData.define(LIFE_TIME, 0);
	}
	
	@Override
	public void tick() 
	{
		super.tick();
		if(this.canDisappear())
		{
			this.setLifeTime(this.getLifeTime() + 1);
			if(this.getLifeTime() >= UnleashedConfig.wormholeLifeTime.get())
			{
				this.discard();
			}
		}
		MinecraftServer server = this.getServer();
		List<Player> players = this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(1.5F));
		if(server != null)
		{
			players.forEach(t ->
			{
				if(t instanceof ServerPlayer serverPlayer)
				{
					//always save data to overworld;
					UnleashedSavedData data = UnleashedSavedData.get(server.getLevel(Level.OVERWORLD));
					RespawnData respawnData = data.getRespawnData(serverPlayer.getUUID());
					if(this.level.dimension() == UnleashedWorlds.CELESTIAL_FIELD)
					{
						t.teleportTo(server.getLevel(respawnData.prevDimension()), respawnData.prevPos().getX(), respawnData.prevPos().getY(), respawnData.prevPos().getZ(), Set.of(), t.getYRot(), t.getXRot());
						serverPlayer.setRespawnPosition(respawnData.respawnDimension(), respawnData.respawnPos().equals(BlockPos.ZERO) ? null : respawnData.respawnPos(), serverPlayer.getRespawnAngle(), serverPlayer.isRespawnForced(), false);
					}
					else
					{
						data.setRespawnData(serverPlayer.getUUID(), serverPlayer.blockPosition(), serverPlayer.getRespawnPosition(), serverPlayer.level.dimension(), serverPlayer.getRespawnDimension());
						BlockPos blockPos = BlockPos.containing(0, 64, 0);
						ServerLevel serverLevel = server.getLevel(UnleashedWorlds.CELESTIAL_FIELD);
						t.teleportTo(serverLevel, blockPos.getX(), blockPos.getY(), blockPos.getZ(), Set.of(), t.getYRot(), t.getXRot());
						serverPlayer.setRespawnPosition(UnleashedWorlds.CELESTIAL_FIELD, blockPos, serverPlayer.getRespawnAngle(), serverPlayer.isRespawnForced(), false);
						//jellyfish spawning;
						if(UnleashedConfig.spawnJellyfish.get())
						{
							if(!data.isJellyfishSpawned())
							{
								CelestialJellyfishEntity jellyfish = new CelestialJellyfishEntity(UnleashedEntities.CELESTIAL_JELLYFISH.get(), serverLevel);
								float yRot = this.random.nextFloat() * 360.0F;
								Vec3 lookPos = CommonUtil.getViewVector(serverPlayer.position(), 0.0F, serverPlayer.getYHeadRot() + yRot, 0, 4.5F, this.random.nextInt(10, 20));
								jellyfish.setPos(lookPos);
								serverLevel.addFreshEntity(jellyfish);
								data.setJellyfishSpawned(true);
							}
						}
					}
					//if player is alone in dimension, discard immediately;
					if(this.level.players().isEmpty())
					{
						this.discard();
					}
					else
					{
						//otherwise mark wormhole as a disappear;
						this.setDisappear(true);
					}
					//prevent being unloaded for tick life time;
					ForceChunkManager.addForceChunk(this);
				}
			});
		}
	}
	
	@Override
	public boolean shouldRenderAtSqrDistance(double pDistance) 
	{
		return true;
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag pCompound) 
	{
		this.setDisappear(pCompound.getBoolean("CanDisappear"));
		this.setLifeTime(pCompound.getInt("LifeTime"));
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag pCompound) 
	{
		pCompound.putBoolean("CanDisappear", this.canDisappear());
		pCompound.putInt("LifeTime", this.getLifeTime());
	}
	
	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket()
	{
		return NetworkHooks.getEntitySpawningPacket(this);
	}
	
	public void setDisappear(boolean value)
	{
		this.entityData.set(CAN_DISAPPEAR, value);
	}
	
	public boolean canDisappear()
	{
		return this.entityData.get(CAN_DISAPPEAR);
	}
	
	public void setLifeTime(int value)
	{
		this.entityData.set(LIFE_TIME, value);
	}
	
	public int getLifeTime()
	{
		return this.entityData.get(LIFE_TIME);
	}
}
