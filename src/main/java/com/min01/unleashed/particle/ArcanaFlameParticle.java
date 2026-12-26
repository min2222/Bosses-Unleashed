package com.min01.unleashed.particle;

import com.min01.unleashed.api.particle.OverrideParticleOption;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.RisingParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ArcanaFlameParticle extends RisingParticle
{
	private final SpriteSet sprites;

	public ArcanaFlameParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, int lifeTime, SpriteSet sprites)
	{
		super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed);
		this.sprites = sprites;
		this.lifetime = lifeTime;
		this.quadSize = 0.5F;
		this.setSpriteFromAge(sprites);
	}

	@Override
	public void tick()
	{
		super.tick();
		this.setSpriteFromAge(this.sprites);
	}

	@Override
	public ParticleRenderType getRenderType()
	{
		return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
	}

	//copied from FlameParticle;
	@Override
	public void move(double pX, double pY, double pZ)
	{
		this.setBoundingBox(this.getBoundingBox().move(pX, pY, pZ));
		this.setLocationFromBoundingbox();
	}
	
	//copied from FlameParticle;
	@Override
	public float getQuadSize(float pScaleFactor) 
	{
		float factor = (this.age + pScaleFactor) / this.lifetime;
		return this.quadSize * (1.0F - factor * factor * 0.7F);
	}

	//copied from FlameParticle;
	@Override
	public int getLightColor(float pPartialTick)
	{
		float f = ((float) this.age + pPartialTick) / (float) this.lifetime;
		f = Mth.clamp(f, 0.0F, 1.0F);
		int i = super.getLightColor(pPartialTick);
		int j = i & 255;
		int k = i >> 16 & 255;
		j += (int) (f * 15.0F * 16.0F);
		if(j > 240)
		{
			j = 240;
		}
		return j | k << 16;
	}

	@OnlyIn(Dist.CLIENT)
	public static class Provider implements ParticleProvider<OverrideParticleOption>
	{
		private final SpriteSet sprite;

		public Provider(SpriteSet pSprites)
		{
			this.sprite = pSprites;
		}

		@Override
		public Particle createParticle(OverrideParticleOption pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed)
		{
			switch (pType.getOverrideType())
			{
			case NO_OVERRIDE:
				return new ArcanaFlameParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, 15, this.sprite);
			case ONLY_LIFE_TIME:
				return new ArcanaFlameParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pType.getLifeTime(), this.sprite);
			case ONLY_POS_AND_MOTION:
				return new ArcanaFlameParticle(pLevel, pType.getXPos(), pType.getYPos(), pType.getZPos(), pType.getXSpeed(), pType.getYSpeed(), pType.getZSpeed(), 15, this.sprite);
			case FULL_OVERRIDE:
				return new ArcanaFlameParticle(pLevel, pType.getXPos(), pType.getYPos(), pType.getZPos(), pType.getXSpeed(), pType.getYSpeed(), pType.getZSpeed(), pType.getLifeTime(), this.sprite);
			default:
				return new ArcanaFlameParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, 15, this.sprite);
			}
		}
	}
}