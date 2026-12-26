package com.min01.unleashed.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.min01.unleashed.api.animation.player.IPlayerModel;
import com.min01.unleashed.api.animation.player.PlayerAnimation;
import com.min01.unleashed.api.event.PlayerAnimationEvent;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;

@Mixin(PlayerModel.class)
public class MixinPlayerModel<T extends LivingEntity> implements IPlayerModel
{
	@Unique
	private ModelPart bossesunleashed$root;
	
	@Inject(method = "<init>", at = @At("TAIL"))
	private void bossesunleashed$init(ModelPart pRoot, boolean pSlim, CallbackInfo ci)
	{
		this.bossesunleashed$root = pRoot;
	}

	@WrapMethod(method = "setupAnim")
	private void bossesunleashed$setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, Operation<Void> original)
	{
		PlayerModel<?> model = (PlayerModel<?>) (Object) this;
		PlayerAnimation.resetPose(model);
		original.call(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
		if(entity instanceof Player player)
		{
			MinecraftForge.EVENT_BUS.post(new PlayerAnimationEvent(false, model, ageInTicks, player));
		}
	}
	
	@Override
	public ModelPart bossesunleashed$root()
	{
		return this.bossesunleashed$root;
	}
}
