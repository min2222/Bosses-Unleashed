package com.min01.unleashed.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.min01.unleashed.api.animation.player.PlayerAnimator;
import com.min01.unleashed.api.event.PlayerAnimationEvent;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;

@Mixin(PlayerModel.class)
public abstract class MixinPlayerModel<T extends LivingEntity> extends HumanoidModel<T>
{
    public MixinPlayerModel(ModelPart pRoot)
	{
		super(pRoot);
	}

	@WrapMethod(method = "setupAnim")
    private void bossesunleashed$setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, Operation<Void> original)
    {
    	PlayerModel<?> model = (PlayerModel<?>) (Object) this;
    	PlayerAnimator.resetPose(model);
    	original.call(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    	if(entity instanceof Player player)
    	{
    		MinecraftForge.EVENT_BUS.post(new PlayerAnimationEvent(false, model, ageInTicks, player));
    	}
    }
}
