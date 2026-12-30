package com.min01.unleashed.item.animator;

import java.util.List;

import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.animation.IAnimatableModel;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.api.entity.CameraShakeEntity;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.effect.UnleashedMobEffects;
import com.min01.unleashed.item.UnleashedItems;
import com.min01.unleashed.item.animation.DestroyerAnimation;
import com.min01.unleashed.particle.UnleashedParticles;
import com.min01.unleashed.sound.UnleashedSounds;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.Input;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DestroyerAnimator extends PlayerAnimator
{
	private final AdvancedAnimationState idleAnimationState;
	private final AdvancedAnimationState swingAnimationState;
	private final AdvancedAnimationState smashAnimationState;
	private final AdvancedAnimationState comboAnimationState;
	
	public DestroyerAnimator(AnimationStateHolder stateHolder, LivingEntity entity)
	{
		super(stateHolder, entity);
		this.idleAnimationState = new AdvancedAnimationState(stateHolder);
		this.swingAnimationState = new AdvancedAnimationState(stateHolder);
		this.smashAnimationState = new AdvancedAnimationState(stateHolder);
		this.comboAnimationState = new AdvancedAnimationState(stateHolder);
	}
	
	@SuppressWarnings("deprecation")
	@Override
	public void tick()
	{
		super.tick();
		if(this.entity instanceof Player player)
		{
			//smash;
			if(this.isAnimationPlaying(2) && this.getPassedTick(CommonUtil.convertToTick(1.5F)) == CommonUtil.convertToTick(0.63F))
			{
				Level level = player.level;
				RandomSource random = player.getRandom();
				BlockPos blockPos = player.getOnPosLegacy();
				BlockState state = level.getBlockState(blockPos);

				Vec3 pos = CommonUtil.getViewVector(player.position(), 0.0F, player.yBodyRot, 3.5F);
				AABB aabb = AABB.ofSize(pos, 4.0F, 0.5F, 4.0F);
				
				List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, aabb, t -> t != player && !t.isAlliedTo(player));
				list.forEach(t -> 
				{
					if(t.hurt(player.damageSources().playerAttack(player), UnleashedConfig.destroyerDamage.get().floatValue()))
					{
						t.setSecondsOnFire(UnleashedConfig.destroyerFireDuration.get());
						t.push(0.0F, 0.2F, 0.0F);
						CommonUtil.inflictMobEffect(t, UnleashedMobEffects.CURSE_OF_EMBER.get(), CommonUtil.convertToTick(UnleashedConfig.destroyerEmberDuration.get().floatValue()), UnleashedConfig.destroyerMaxEmberStack.get());
					}
				});

				for(int i = 0; i < 100; i++)
				{
					double offsetX = (random.nextDouble() - random.nextDouble()) * 1.5F;
					double offsetZ = (random.nextDouble() - random.nextDouble()) * 1.5F;

					level.addAlwaysVisibleParticle(new BlockParticleOption(UnleashedParticles.DUST_PILLAR.get(), state), pos.x + offsetX, player.getY() + 0.5F, pos.z + offsetZ, 0.0F, 0.0F, 0.0F);
				}
				level.addAlwaysVisibleParticle(UnleashedParticles.SHOCKWAVE.get(), pos.x, player.getY() + 0.05F, pos.z, 0.0F, 0.0F, 0.0F);

				//debug;
				//CommonUtil.spawnDebugParticle(level, aabb);
				CameraShakeEntity.cameraShake(level, pos, 10.0F, 0.07F, 0, 10);
				player.playSound(UnleashedSounds.NOX_SMASH.get(), 5.0F, 1.0F);
			}
		}
	}

	@Override
	public void onAnimationTick()
	{
		this.idleAnimationState.animateWhen(!this.isAnimationPlaying() && this.canUse(), this.entity.tickCount);
		this.swingAnimationState.animateWhen(this.isAnimationPlaying(1) && this.canUse(), this.entity.tickCount);
		this.smashAnimationState.animateWhen(this.isAnimationPlaying(2) && this.canUse(), this.entity.tickCount);
		this.comboAnimationState.animateWhen(this.isAnimationPlaying(3) && this.canUse(), this.entity.tickCount);
	}
	
	@Override
	public void animate(IAnimatableModel<?> model, float ageInTicks)
	{
		model.animate(this.idleAnimationState, DestroyerAnimation.IDLE, ageInTicks);
		model.animate(this.swingAnimationState, DestroyerAnimation.SWING, ageInTicks);
		model.animate(this.smashAnimationState, DestroyerAnimation.SMASH, ageInTicks);
		model.animate(this.comboAnimationState, DestroyerAnimation.COMBO, ageInTicks);
	}
	
	@Override
	public void animate(PlayerModel<?> model, float ageInTicks)
	{
		PlayerAnimation.animate(model, this.idleAnimationState, DestroyerAnimation.IDLE, ageInTicks);
		PlayerAnimation.animate(model, this.swingAnimationState, DestroyerAnimation.SWING, ageInTicks);
		PlayerAnimation.animate(model, this.smashAnimationState, DestroyerAnimation.SMASH, ageInTicks);
		PlayerAnimation.animate(model, this.comboAnimationState, DestroyerAnimation.COMBO, ageInTicks);
	}
	
	@Override
	public boolean canUse()
	{
		return this.entity.getMainHandItem().is(UnleashedItems.DESTROYER.get()) && this.entity.getOffhandItem().isEmpty();
	}
	
	@Override
	public void onMovementInputUpdate(Input input)
	{
		if(this.isAnimationPlaying(2))
		{
			input.up = false;
			input.down = false;
			input.left = false;
			input.right = false;
			input.forwardImpulse = 0.0F;
			input.leftImpulse = 0.0F;
		}
	}
	
	@Override
	public boolean preventSwing()
	{
		return true;
	}
}
