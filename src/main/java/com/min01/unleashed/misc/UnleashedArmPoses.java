package com.min01.unleashed.misc;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.IArmPoseTransformer;

public class UnleashedArmPoses
{
	public static HumanoidModel.ArmPose CELESTIAL_UMBRELLA;
	
	public static void registerArmPoses()
	{
		CELESTIAL_UMBRELLA = HumanoidModel.ArmPose.create("CELESTIAL_UMBRELLA", false, new CelestialUmbrellaArmPoseTransformer());
	}
	
	public static class CelestialUmbrellaArmPoseTransformer implements IArmPoseTransformer
	{
		@Override
		public void applyTransform(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm)
		{
			ModelPart armPart = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
			//prevent walk swing;
			armPart.xRot = 0.0F;
			armPart.xRot += Math.toRadians(-80.0F);
		}
	}
}