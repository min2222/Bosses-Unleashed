package com.min01.unleashed.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.min01.unleashed.api.animation.player.IPlayerModel;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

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
	
	@Override
	public ModelPart bossesunleashed$root()
	{
		return this.bossesunleashed$root;
	}
}
