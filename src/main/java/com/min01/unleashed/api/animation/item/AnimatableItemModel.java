package com.min01.unleashed.api.animation.item;

import java.util.function.Function;

import com.min01.unleashed.api.animation.IAnimatableModel;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public abstract class AnimatableItemModel extends Model implements IAnimatableModel<ItemStack>
{
	public AnimatableItemModel(Function<ResourceLocation, RenderType> pRenderType)
	{
		super(pRenderType);
	}
}
