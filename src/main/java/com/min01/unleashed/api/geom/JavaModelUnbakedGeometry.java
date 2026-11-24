package com.min01.unleashed.api.geom;

import java.util.Map;
import java.util.function.Function;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.client.model.IModelBuilder;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.SimpleUnbakedGeometry;

public class JavaModelUnbakedGeometry extends SimpleUnbakedGeometry<JavaModelUnbakedGeometry>
{
	//copied from EntityModelSet;
	//directly using Minecraft.getInstance().getEntityModels() doesn't work and throw IllegalArgumentException;
	//not sure why but seems like order issue;
	private Map<ModelLayerLocation, LayerDefinition> roots = ImmutableMap.of();
	private final ModelLayerLocation layerLocation;

	public JavaModelUnbakedGeometry(String modelName)
	{
		this.roots = ImmutableMap.copyOf(LayerDefinitions.createRoots());
		this.layerLocation = new ModelLayerLocation(ResourceLocation.parse(modelName), "main");
	}

	@Override
	protected void addQuads(IGeometryBakingContext context, IModelBuilder<?> modelBuilder, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ResourceLocation modelLocation)
	{
		LayerDefinition layerDefinition = this.roots.get(this.layerLocation);
		TextureAtlasSprite sprite = spriteGetter.apply(context.getMaterial("texture"));
		for(BakedQuad quad : JavaModelBaker.bake(layerDefinition.bakeRoot(), sprite, modelState))
		{
			modelBuilder.addUnculledFace(quad);
		}
	}

	public static final class Loader implements IGeometryLoader<JavaModelUnbakedGeometry>
	{
		public static final Loader INSTANCE = new Loader();

		@Override
		public JavaModelUnbakedGeometry read(JsonObject jsonObject, JsonDeserializationContext deserializationContext) throws JsonParseException
		{
			if(!jsonObject.has("model"))
			{
				throw new JsonParseException("A java_model model must have a \"model\" member.");
			}
			return new JavaModelUnbakedGeometry(GsonHelper.getAsString(jsonObject, "model"));
		}
	}
}
