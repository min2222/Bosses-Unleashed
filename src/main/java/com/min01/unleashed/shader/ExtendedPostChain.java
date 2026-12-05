package com.min01.unleashed.shader;

import java.io.IOException;

import com.google.gson.JsonSyntaxException;
import com.min01.unleashed.BossesUnleashed;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

//https://github.com/MercurialPony/Lost-In-The-Mist/blob/1.17.1/src/main/java/melonslise/spook/client/renderer/shader/ExtendedPostChain.java
public class ExtendedPostChain extends PostChain
{
	public ExtendedPostChain(TextureManager pTextureManager, ResourceManager pResourceManager, RenderTarget pScreenTarget, ResourceLocation pName) throws IOException, JsonSyntaxException
	{
		super(pTextureManager, pResourceManager, pScreenTarget, pName);
	}

	public ExtendedPostChain(String name) throws JsonSyntaxException, IOException
	{
		this(Minecraft.getInstance().getTextureManager(), Minecraft.getInstance().getResourceManager(), Minecraft.getInstance().getMainRenderTarget(), ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MOD_ID, "shaders/post/" + name + ".json"));
		Minecraft minecraft = Minecraft.getInstance();
		Window window = minecraft.getWindow();
		this.resize(window.getWidth(), window.getHeight());
	}

	public EffectInstance getMainShader()
	{
		return this.passes.get(0).getEffect();
	}

	@Override
	public void process(float pPartialTicks)
	{
		Minecraft minecraft = Minecraft.getInstance();
		Window window = minecraft.getWindow();
		if(this.screenWidth != window.getWidth() || this.screenHeight != window.getHeight())
		{
			this.resize(window.getWidth(), window.getHeight());
		}
		super.process(pPartialTicks);
	}
}
