package com.min01.unleashed.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.RisingParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

//copy of FlameParticle, cause constructor is private;
public class ArcanaFlameParticle extends RisingParticle
{
	private final SpriteSet sprites;

	public ArcanaFlameParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, int lifeTime, SpriteSet sprites)
	{
		super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed);
		this.sprites = sprites;
		// lifeTime = -1 means no override;
		if(lifeTime > 0)
		{
			this.lifetime = lifeTime;
		}
		this.setSpriteFromAge(sprites);
		//TODO particle size;
		this.quadSize = 0.3F;
	}

	@Override
	public ParticleRenderType getRenderType()
	{
		return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
	}

	@Override
	public void tick()
	{
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		//TODO animation speed;
		this.age += 2;
		if(this.age >= this.lifetime)
		{
			this.remove();
		}
		else
		{
			this.yd -= 0.04D * (double) this.gravity;
			this.move(this.xd, this.yd, this.zd);
		}
		this.setSpriteFromAge(this.sprites);
	}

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
				return new ArcanaFlameParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, -1, this.sprite);
			case ONLY_LIFE_TIME:
				return new ArcanaFlameParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pType.getLifeTime(), this.sprite);
			case ONLY_POS_AND_MOTION:
				return new ArcanaFlameParticle(pLevel, pType.getXPos(), pType.getYPos(), pType.getZPos(), pType.getXSpeed(), pType.getYSpeed(), pType.getZSpeed(), -1, this.sprite);
			case FULL_OVERRIDE:
				return new ArcanaFlameParticle(pLevel, pType.getXPos(), pType.getYPos(), pType.getZPos(), pType.getXSpeed(), pType.getYSpeed(), pType.getZSpeed(), pType.getLifeTime(), this.sprite);
			default:
				return new ArcanaFlameParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, -1, this.sprite);
			}
		}
	}
}