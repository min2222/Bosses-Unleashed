package com.min01.unleashed.api.geom;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;

import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.client.model.IModelBuilder;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.SimpleUnbakedGeometry;
import net.minecraftforge.client.model.pipeline.QuadBakingVertexConsumer;

//for use none json model to item or block via json;
public class ModelPartUnbakedGeometry extends SimpleUnbakedGeometry<ModelPartUnbakedGeometry>
{
	//copied from EntityModelSet;
	//directly using Minecraft.getInstance().getEntityModels() doesn't work and throw IllegalArgumentException;
	//not sure why but seems like order issue;
	private Map<ModelLayerLocation, LayerDefinition> roots = ImmutableMap.of();
	private final ModelLayerLocation layerLocation;

	public ModelPartUnbakedGeometry(String modelName)
	{
		this.roots = ImmutableMap.copyOf(LayerDefinitions.createRoots());
		this.layerLocation = new ModelLayerLocation(ResourceLocation.parse(modelName), "main");
	}

	@Override
	protected void addQuads(IGeometryBakingContext context, IModelBuilder<?> modelBuilder, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ResourceLocation modelLocation)
	{
		LayerDefinition layerDefinition = this.roots.get(this.layerLocation);
		TextureAtlasSprite sprite = spriteGetter.apply(context.getMaterial("texture"));
		for(BakedQuad quad : bake(layerDefinition.bakeRoot(), sprite, modelState))
		{
			modelBuilder.addUnculledFace(quad);
		}
	}
	
	public static List<BakedQuad> bake(ModelPart root, TextureAtlasSprite sprite)
	{
		return bake(root, sprite, BlockModelRotation.X0_Y0);
	}

	public static List<BakedQuad> bake(ModelPart root, TextureAtlasSprite sprite, ModelState state)
	{
		List<BakedQuad> quad = new ArrayList<>();
		PoseStack poseStack = new PoseStack();
		Transformation rotation = state.getRotation();

		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.mulPoseMatrix(rotation.getMatrix());
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.translate(0.0F, -1.0F, 0.0F);

		ExtendedQuadBakingVertexConsumer consumer = new ExtendedQuadBakingVertexConsumer(quad::add, sprite);
		consumer.setSprite(sprite);
		root.visit(poseStack, (pose, path, index, cube) -> cube.compile(pose, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F));

		return quad;
	}
	
	public static class ExtendedQuadBakingVertexConsumer extends QuadBakingVertexConsumer
	{
		//sprite field is private inside QuadBakingVertexConsumer;
	    private final TextureAtlasSprite sprite;
		
		public ExtendedQuadBakingVertexConsumer(Consumer<BakedQuad> quadConsumer, TextureAtlasSprite sprite)
		{
			super(quadConsumer);
			this.sprite = sprite;
		}

		@Override
		public void vertex(float pX, float pY, float pZ, float pRed, float pGreen, float pBlue, float pAlpha, float pTexU, float pTexV, int pOverlayUV, int pLightmapUV, float pNormalX, float pNormalY, float pNormalZ)
		{
			super.vertex(pX, pY, pZ, pRed, pGreen, pBlue, pAlpha, this.sprite.getU(pTexU * 16.0D), this.sprite.getV(pTexV * 16.0D), pOverlayUV, pLightmapUV, pNormalX, pNormalY, pNormalZ);
		}
	}

	public static final class Loader implements IGeometryLoader<ModelPartUnbakedGeometry>
	{
		public static final Loader INSTANCE = new Loader();

		@Override
		public ModelPartUnbakedGeometry read(JsonObject jsonObject, JsonDeserializationContext deserializationContext) throws JsonParseException
		{
			if(!jsonObject.has("model"))
			{
				throw new JsonParseException("Must have a \"model\" member.");
			}
			return new ModelPartUnbakedGeometry(GsonHelper.getAsString(jsonObject, "model"));
		}
	}
}
