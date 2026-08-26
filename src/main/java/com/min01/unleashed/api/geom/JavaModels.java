package com.min01.unleashed.api.geom;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.client.model.geom.builders.LayerDefinition;

public class JavaModels
{
	private static final Map<String, Supplier<LayerDefinition>> LAYERS = new HashMap<>();
	
	public static void register(String name, Supplier<LayerDefinition> layer)
	{
		LAYERS.put(name, layer);
	}

	public static Supplier<LayerDefinition> getLayer(String name)
	{
		return LAYERS.get(name);
	}

	public static boolean hasLayer(String name)
	{
		return LAYERS.containsKey(name);
	}
}
