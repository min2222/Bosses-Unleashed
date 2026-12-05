package com.min01.unleashed.api.particle;

import java.util.Locale;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.StringRepresentable;
import net.minecraftforge.registries.ForgeRegistries;

//for override parameters when using ServerLevel#sendParticles, it's use RandomSource#nextGaussian and there is no way to change it;
public class OverrideParticleOption implements ParticleOptions
{
	@SuppressWarnings("deprecation")
	public static final Deserializer<OverrideParticleOption> DESERIALIZER = new Deserializer<OverrideParticleOption>()
	{
		@Override
		public OverrideParticleOption fromCommand(ParticleType<OverrideParticleOption> pParticleType, StringReader pReader) throws CommandSyntaxException
		{
			pReader.expect(' ');
			double xPos = pReader.readDouble();
			pReader.expect(' ');
			double yPos = pReader.readDouble();
			pReader.expect(' ');
			double zPos = pReader.readDouble();
			pReader.expect(' ');
			double xSpeed = pReader.readDouble();
			pReader.expect(' ');
			double ySpeed = pReader.readDouble();
			pReader.expect(' ');
			double zSpeed = pReader.readDouble();
			pReader.expect(' ');
			int lifeTime = pReader.readInt();
			pReader.expect(' ');
			String overrideType = pReader.readString();
			return new OverrideParticleOption(pParticleType, xPos, yPos, zPos, xSpeed, ySpeed, zSpeed, lifeTime, OverrideType.fromName(overrideType));
		}

		@Override
		public OverrideParticleOption fromNetwork(ParticleType<OverrideParticleOption> pParticleType, FriendlyByteBuf pBuffer)
		{
			return new OverrideParticleOption(pParticleType, pBuffer.readDouble(), pBuffer.readDouble(), pBuffer.readDouble(), pBuffer.readDouble(), pBuffer.readDouble(), pBuffer.readDouble(), pBuffer.readInt(), OverrideType.fromId(pBuffer.readInt()));
		}
	};

	public static Codec<OverrideParticleOption> codec(ParticleType<OverrideParticleOption> pType)
	{
		return RecordCodecBuilder.create(instance -> instance.group(
				Codec.DOUBLE.fieldOf("xPos").forGetter(t -> t.xPos), 
				Codec.DOUBLE.fieldOf("yPos").forGetter(t -> t.yPos), 
				Codec.DOUBLE.fieldOf("zPos").forGetter(t -> t.zPos),
				Codec.DOUBLE.fieldOf("xSpeed").forGetter(t -> t.xSpeed), 
				Codec.DOUBLE.fieldOf("ySpeed").forGetter(t -> t.ySpeed), 
				Codec.DOUBLE.fieldOf("zSpeed").forGetter(t -> t.zSpeed), 
				Codec.INT.fieldOf("lifeTime").forGetter(t -> t.lifeTime), 
				Codec.INT.fieldOf("overrideType").forGetter(t -> t.overrideType.ordinal())).apply(instance, (t1, t2, t3, t4, t5, t6, t7, t8) -> new OverrideParticleOption(pType, t1, t2, t3, t4, t5, t6, t7, OverrideType.fromId(t8))));
	}
	
	public final ParticleType<OverrideParticleOption> type;
	   
	public final double xPos;
	public final double yPos;
	public final double zPos;
	
	public final double xSpeed;
	public final double ySpeed;
	public final double zSpeed;
	
	public final int lifeTime;

	public final OverrideType overrideType;
	
	public OverrideParticleOption(ParticleType<OverrideParticleOption> type)
	{
		this(type, 0, 0, 0, 0, 0, 0, 0, OverrideType.NO_OVERRIDE);
    }
	
	public OverrideParticleOption(ParticleType<OverrideParticleOption> type, int lifeTime)
	{
		this(type, 0, 0, 0, 0, 0, 0, lifeTime, OverrideType.ONLY_LIFE_TIME);
    }
	
	public OverrideParticleOption(ParticleType<OverrideParticleOption> type, double xPos, double yPos, double zPos, double xSpeed, double ySpeed, double zSpeed)
	{
		this(type, xPos, yPos, zPos, xSpeed, ySpeed, zSpeed, 0, OverrideType.ONLY_POS_AND_MOTION);
    }
	
	public OverrideParticleOption(ParticleType<OverrideParticleOption> type, double xPos, double yPos, double zPos, double xSpeed, double ySpeed, double zSpeed, int lifeTime)
	{
		this(type, xPos, yPos, zPos, xSpeed, ySpeed, zSpeed, lifeTime, OverrideType.FULL_OVERRIDE);
    }
	
	public OverrideParticleOption(ParticleType<OverrideParticleOption> type, double xPos, double yPos, double zPos, double xSpeed, double ySpeed, double zSpeed, int lifeTime, OverrideType overrideType)
	{
		this.type = type;
        this.xPos = xPos;
        this.yPos = yPos;
        this.zPos = zPos;
        this.xSpeed = xSpeed;
        this.ySpeed = ySpeed;
        this.zSpeed = zSpeed;
        this.lifeTime = lifeTime;
        this.overrideType = overrideType;
    }

	@Override
	public void writeToNetwork(FriendlyByteBuf pBuffer)
	{
		pBuffer.writeDouble(this.xPos);
		pBuffer.writeDouble(this.yPos);
		pBuffer.writeDouble(this.zPos);
		pBuffer.writeDouble(this.xSpeed);
		pBuffer.writeDouble(this.ySpeed);
		pBuffer.writeDouble(this.zSpeed);
		pBuffer.writeInt(this.lifeTime);
		pBuffer.writeInt(this.overrideType.ordinal());
	}

	@Override
	public String writeToString()
	{
		return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.2f %.2f %.2f %d %d", ForgeRegistries.PARTICLE_TYPES.getKey(this.getType()), this.xPos, this.yPos, this.zPos, this.xSpeed, this.ySpeed, this.zSpeed, this.lifeTime, this.overrideType.ordinal());
	}

	@Override
	public ParticleType<OverrideParticleOption> getType()
	{
		return this.type;
	}
	
	public double getXPos()
	{
		return this.xPos;
	}
	
	public double getYPos()
	{
		return this.yPos;
	}
	
	public double getZPos()
	{
		return this.zPos;
	}
	
	public double getXSpeed()
	{
		return this.xSpeed;
	}
	
	public double getYSpeed()
	{
		return this.ySpeed;
	}
	
	public double getZSpeed()
	{
		return this.zSpeed;
	}
	
	public int getLifeTime()
	{
		return this.lifeTime;
	}
	
	public OverrideType getOverrideType()
	{
		return this.overrideType;
	}
	
	public static enum OverrideType implements StringRepresentable
	{
		NO_OVERRIDE("no_override"),
		ONLY_LIFE_TIME("only_life_time"),
		ONLY_POS_AND_MOTION("only_pos_and_motion"),
		FULL_OVERRIDE("full_override");
		
		private String name;
		
		private OverrideType(String name)
		{
			this.name = name;
		}
		
		public static OverrideType fromId(int id)
		{
			return OverrideType.values()[id];
		}
		
		public static OverrideType fromName(String name)
		{
			for(OverrideType type : OverrideType.values())
			{
				if(type.name.equals(name))
				{
					return type;
				}
			}
			return NO_OVERRIDE;
		}

		@Override
		public String getSerializedName()
		{
			return this.name;
		}
	}
}
