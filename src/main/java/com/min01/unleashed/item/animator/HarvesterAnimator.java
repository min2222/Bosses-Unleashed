package com.min01.unleashed.item.animator;

import java.util.List;

import com.min01.unleashed.api.animation.AdvancedAnimationState;
import com.min01.unleashed.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.unleashed.api.animation.IAnimatableModel;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.api.util.CommonUtil;
import com.min01.unleashed.config.UnleashedConfig;
import com.min01.unleashed.effect.UnleashedMobEffects;
import com.min01.unleashed.item.UnleashedItems;
import com.min01.unleashed.item.animation.HarvesterAnimation;
import com.min01.unleashed.sound.UnleashedSounds;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class HarvesterAnimator extends PlayerAnimator
{
	private final AdvancedAnimationState idleAnimationState;
	private final AdvancedAnimationState comboAnimationState;
	private final AdvancedAnimationState tornadoAnimationState;
	
	public HarvesterAnimator(AnimationStateHolder stateHolder, LivingEntity entity)
	{
		super(stateHolder, entity);
		this.idleAnimationState = new AdvancedAnimationState(stateHolder);
		this.comboAnimationState = new AdvancedAnimationState(stateHolder);
		this.tornadoAnimationState = new AdvancedAnimationState(stateHolder);
	}
	
	@Override
	public void tick()
	{
		super.tick();
		if(this.entity instanceof Player player)
		{
			//tornado;
			if(this.isAnimationPlaying(2))
			{
				Level level = player.level;
	    		AABB aabb = AABB.ofSize(player.getEyePosition(), 1.5F, 1.5F, 1.5F);
				List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, aabb, t -> t != player && !t.isAlliedTo(player));
				list.forEach(t -> 
				{
					if(t.hurt(player.damageSources().playerAttack(player), UnleashedConfig.harvesterDamage.get().floatValue()))
					{
						t.setSecondsOnFire(UnleashedConfig.harvesterFireDuration.get());
						CommonUtil.inflictMobEffect(t, UnleashedMobEffects.CURSE_OF_EMBER.get(), CommonUtil.convertToTick(UnleashedConfig.harvesterEmberDuration.get().floatValue()), UnleashedConfig.harvesterMaxEmberStack.get());
					}
				});
	    		//debug;
	    		//CommonUtil.spawnDebugParticle(level, aabb);
				if(player.onGround())
				{
		    		CommonUtil.dashToward(player, 0.2F, 0);
				}
				if(player.tickCount % 5 == 0)
				{
					player.playSound(UnleashedSounds.NOX_SWING.get(), 5.0F, 1.0F);
				}
			}
		}
	}

	@Override
	public void onAnimationTick()
	{
		this.idleAnimationState.animateWhen(!this.isAnimationPlaying() && this.canUse(), this.entity.tickCount);
		this.comboAnimationState.animateWhen(this.isAnimationPlaying(1) && this.canUse(), this.entity.tickCount);
		this.tornadoAnimationState.animateWhen(this.isAnimationPlaying(2) && this.canUse(), this.entity.tickCount);
	}
	
	@Override
	public boolean onAnimationEnd(int state)
	{
		//prevent reset for tornado;
		if(state == 2)
		{
			return false;
		}
		return super.onAnimationEnd(state);
	}
	
	@Override
	public void animate(IAnimatableModel<?> model, float ageInTicks)
	{
		model.animate(this.idleAnimationState, HarvesterAnimation.IDLE, ageInTicks);
		model.animate(this.comboAnimationState, HarvesterAnimation.COMBO, ageInTicks);
		model.animate(this.tornadoAnimationState, HarvesterAnimation.TORNADO, ageInTicks);
	}
	
	@Override
	public void animate(PlayerModel<?> model, float ageInTicks)
	{
		PlayerAnimation.animate(model, this.idleAnimationState, HarvesterAnimation.IDLE, ageInTicks);
		PlayerAnimation.animate(model, this.comboAnimationState, HarvesterAnimation.COMBO, ageInTicks);
		PlayerAnimation.animate(model, this.tornadoAnimationState, HarvesterAnimation.TORNADO, ageInTicks);
	}
	
	@Override
	public boolean canUse()
	{
		return this.entity.getMainHandItem().is(UnleashedItems.HARVESTER.get()) && this.entity.getOffhandItem().isEmpty();
	}
	
	@Override
	public boolean preventSwing()
	{
		return true;
	}
}
