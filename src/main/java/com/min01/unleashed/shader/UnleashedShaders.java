package com.min01.unleashed.shader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.PostChain;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public class UnleashedShaders implements ResourceManagerReloadListener 
{
	private static final List<ExtendedPostChain> SHADERS = new ArrayList<>();
	
	private static ExtendedPostChain GALAXY;
	private static ExtendedPostChain STARFIELD;
	private static ExtendedPostChain WORMHOLE;

	@Override
	public void onResourceManagerReload(ResourceManager manager)
	{
		this.clear();
		try
		{
			init(manager);
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}

	public static void init(ResourceManager manager) throws IOException
	{
		GALAXY = add(new ExtendedPostChain("galaxy"));
		STARFIELD = add(new ExtendedPostChain("starfield"));
		WORMHOLE = add(new ExtendedPostChain("wormhole"));
	}

	public void clear()
	{
		SHADERS.forEach(PostChain::close);
		SHADERS.clear();
	}

	public static ExtendedPostChain add(ExtendedPostChain shader)
	{
		SHADERS.add(shader);
		return shader;
	}
	
	public static ExtendedPostChain getGalaxy() 
	{
		return GALAXY;
	}
	
	public static ExtendedPostChain getStarfield() 
	{
		return STARFIELD;
	}
	
	public static ExtendedPostChain getWormhole() 
	{
		return WORMHOLE;
	}
}