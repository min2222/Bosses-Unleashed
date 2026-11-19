package com.min01.unleashed.particle;

import java.util.Locale;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

//https://github.com/Polarice3/Goety-2/blob/1.20/src/main/java/com/Polarice3/Goety/client/particles/GatherTrailParticle.java
public class GatherTrailParticle extends TextureSheetParticle
{
	private final float red, green, blue;
	public final Vec3 fromPos;
	public final Vec3 toPos;
	public final boolean reverse;

	protected GatherTrailParticle(ClientLevel world, double x, double y, double z, double xd, double yd, double zd, float red, float green, float blue, Vec3 end, boolean reverse, SpriteSet spriteSet)
	{
		super(world, x, y, z, 0.0D, 0.0D, 0.0D);
		this.fromPos = new Vec3(x, y, z);
		this.toPos = end;
		this.red = red;
		this.green = green;
		this.blue = blue;
		this.reverse = reverse;
		this.lifetime = Math.round(this.random.nextFloat() * 3.0F) + 5;
		this.pickSprite(spriteSet);
	}

	@Override
	public void tick()
	{
		if(this.age++ >= this.lifetime)
		{
			this.remove();
		}
	}

	@Override
	public ParticleRenderType getRenderType()
	{
		return ParticleRenderType.PARTICLE_SHEET_LIT;
	}

	@Override
	public void render(VertexConsumer consumer, Camera camera, float partialTick)
	{
		Vec3 camPos = camera.getPosition();
		PoseStack stack = new PoseStack();
		stack.pushPose();
		stack.translate(-camPos.x, -camPos.y, -camPos.z);
		double currentX = Mth.lerp(partialTick, this.xo, this.x);
		double currentY = Mth.lerp(partialTick, this.yo, this.y);
		double currentZ = Mth.lerp(partialTick, this.zo, this.z);
		Vec3 current = new Vec3(currentX, currentY, currentZ);
		Vec3 sight = camPos.subtract(current).reverse();
        Vec3 direction = this.toPos.subtract(this.fromPos);
        if(this.reverse)
        {
    		direction = this.fromPos.subtract(this.toPos);
    		current = this.toPos;
        }
        float f = Math.min(this.age + partialTick, this.lifetime) / this.lifetime;
		Vec3 start = current.add(direction.scale(Easing.IN_OUT_QUAD.interpolate(f, 0.0F, 1.0F)));
		Vec3 end = start.add(direction.scale(Easing.IN_OUT_QUAD.interpolate(Mth.abs(f - 0.5F) * 2.0F, 0.5F, 0.0F)));
		if(end.distanceTo(this.fromPos) > direction.length() && !this.reverse)
		{
			end = this.toPos;
		}
		Vec3 offset = end.subtract(start);
		Vec3 sideOffset = offset.cross(sight).normalize().scale(0.03F);
		PoseStack.Pose pose = stack.last();
		float u0 = this.getU0();
		float u1 = Easing.IN_OUT_QUAD.interpolate(Mth.abs(f - 0.5F) * 2.0F, this.getU1(), this.getU0());
		float v0 = this.getV0();
		float v1 = this.getV1();
		this.vertex(consumer, pose, start.add(sideOffset), u0, v0, LightTexture.FULL_BRIGHT);
		this.vertex(consumer, pose, start.add(sideOffset.reverse()), u0, v1, LightTexture.FULL_BRIGHT);
		this.vertex(consumer, pose, end.add(sideOffset.reverse()), u1, v1, LightTexture.FULL_BRIGHT);
		this.vertex(consumer, pose, end.add(sideOffset), u1, v0, LightTexture.FULL_BRIGHT);
		stack.popPose();
	}
	
	private void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 vec3, float u, float v, int light)
	{
		consumer.vertex(pose.pose(), (float) vec3.x(), (float) vec3.y(), (float) vec3.z()).uv(u, v).color(this.red, this.green, this.blue, this.alpha).uv2(light).endVertex();
	}

	//https://github.com/Polarice3/Goety-2/blob/1.20/src/main/java/com/Polarice3/Goety/utils/Easing.java
	@FunctionalInterface
	public static interface Easing 
	{
		float calculate(float f);

		default float interpolate(float f, float from, float to) 
		{
			return from + calculate(f) * (to - from);
		}

		Easing IN_OUT_QUAD = x -> (float) (x < 0.5 ? 2 * x * x : 1 - Math.pow(-2 * x + 2, 2) / 2);
	}
	
	//https://github.com/Polarice3/Goety-2/blob/1.20/src/main/java/com/Polarice3/Goety/client/particles/GatherTrailParticleOption.java
	public static class GatherTrailParticleOption implements ParticleOptions
	{
		public static final Codec<GatherTrailParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.FLOAT.fieldOf("red").forGetter(d -> d.red), 
				Codec.FLOAT.fieldOf("green").forGetter(d -> d.green), 
				Codec.FLOAT.fieldOf("blue").forGetter(d -> d.blue),
				Codec.FLOAT.fieldOf("endX").forGetter(d -> d.endX), 
				Codec.FLOAT.fieldOf("endY").forGetter(d -> d.endY), 
				Codec.FLOAT.fieldOf("endZ").forGetter(d -> d.endZ), 
				Codec.BOOL.fieldOf("reverse").forGetter(d -> d.reverse)).apply(instance, GatherTrailParticleOption::new));

		@SuppressWarnings("deprecation")
		public static final Deserializer<GatherTrailParticleOption> DESERIALIZER = new Deserializer<GatherTrailParticleOption>()
		{
			@Override
			public GatherTrailParticleOption fromCommand(ParticleType<GatherTrailParticleOption> particleTypeIn, StringReader reader) throws CommandSyntaxException
			{
				reader.expect(' ');
				float red = reader.readFloat();
				reader.expect(' ');
				float green = reader.readFloat();
				reader.expect(' ');
				float blue = reader.readFloat();
				reader.expect(' ');
				float endX = reader.readFloat();
				reader.expect(' ');
				float endY = reader.readFloat();
				reader.expect(' ');
				float endZ = reader.readFloat();
				reader.expect(' ');
				boolean reverse = reader.readBoolean();
				return new GatherTrailParticleOption(red, green, blue, endX, endY, endZ, reverse);
			}

			@Override
			public GatherTrailParticleOption fromNetwork(ParticleType<GatherTrailParticleOption> particleTypeIn, FriendlyByteBuf buffer)
			{
				return new GatherTrailParticleOption(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readBoolean());
			}
		};

		public final float red;
		public final float green;
		public final float blue;
		public final float endX;
		public final float endY;
		public final float endZ;
		public final boolean reverse;

		public GatherTrailParticleOption(float red, float green, float blue, Vec3 end, boolean reverse)
		{
			this.red = red;
			this.green = green;
			this.blue = blue;
			this.endX = (float) end.x;
			this.endY = (float) end.y;
			this.endZ = (float) end.z;
			this.reverse = reverse;
		}

		public GatherTrailParticleOption(float red, float green, float blue, float endX, float endY, float endZ, boolean reverse)
		{
			this.red = red;
			this.green = green;
			this.blue = blue;
			this.endX = endX;
			this.endY = endY;
			this.endZ = endZ;
			this.reverse = reverse;
		}

		@Override
		public void writeToNetwork(FriendlyByteBuf buffer)
		{
			buffer.writeFloat(this.red);
			buffer.writeFloat(this.green);
			buffer.writeFloat(this.blue);
			buffer.writeFloat(this.endX);
			buffer.writeFloat(this.endY);
			buffer.writeFloat(this.endZ);
			buffer.writeBoolean(this.reverse);
		}

		@Override
		public String writeToString()
		{
			return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.2f %.2f %.2f", ForgeRegistries.PARTICLE_TYPES.getKey(this.getType()), this.red, this.green, this.blue, this.endX, this.endY, this.endZ);
		}

		@Override
		public ParticleType<GatherTrailParticleOption> getType()
		{
			return UnleashedParticles.GATHER_TRAIL.get();
		}

		public float getRed()
		{
			return this.red;
		}

		public float getGreen()
		{
			return this.green;
		}

		public float getBlue()
		{
			return this.blue;
		}

		public float getEndX()
		{
			return this.endX;
		}

		public float getEndY()
		{
			return this.endY;
		}

		public float getEndZ()
		{
			return this.endZ;
		}
		
		public boolean isReverse()
		{
			return this.reverse;
		}
	}

	public static class Provider implements ParticleProvider<GatherTrailParticleOption>
	{
		private final SpriteSet sprites;

		public Provider(SpriteSet spriteSet)
		{
			this.sprites = spriteSet;
		}

		@Override
		public Particle createParticle(GatherTrailParticleOption pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed)
		{
			return new GatherTrailParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pType.getRed(), pType.getGreen(), pType.getBlue(), new Vec3(pType.getEndX(), pType.getEndY(), pType.getEndZ()), pType.isReverse(), this.sprites);
		}
	}
}