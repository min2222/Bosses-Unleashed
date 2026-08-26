package com.min01.unleashed.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class UnleashedConfig 
{
	public static final ForgeConfigSpec CONFIG_SPEC = build();

	public static ForgeConfigSpec.BooleanValue cameraShakes;
	public static ForgeConfigSpec.BooleanValue bossMusic;
	public static ForgeConfigSpec.BooleanValue shaderEffects;
	
	public static ForgeConfigSpec.BooleanValue spawnJellyfish;
	public static ForgeConfigSpec.BooleanValue spawnWormhole;
	public static ForgeConfigSpec.DoubleValue wormholeSpawnChance;
	public static ForgeConfigSpec.IntValue wormholeLifeTick;
	public static ForgeConfigSpec.IntValue phase1DealTime;
	public static ForgeConfigSpec.IntValue phase2DealTime;
	public static ForgeConfigSpec.IntValue phase1DashCount;
	public static ForgeConfigSpec.IntValue phase2DashCount;
	
    public static ForgeConfigSpec build() 
    {
    	ForgeConfigSpec.Builder config = new ForgeConfigSpec.Builder();
    	
    	config.push("Client Settings");
    	cameraShakes = config.comment("whether camera shaking effects should be enabled in various situations.").define("cameraShakes", true);
    	bossMusic = config.comment("whether to play custom music during boss fights.").define("bossMusic", true);
        config.pop();
        
    	config.push("Celestial Jellyfish Settings");
    	shaderEffects = config.comment("whether shader effects should be enabled for jellyfish.").define("shaderEffects", true);
    	spawnJellyfish = config.comment("whether natrual spawning of jellyfish should be enabled in celestial field.").define("spawnJellyfish", true);
    	spawnWormhole = config.comment("whether natural spawning of wormhole should be enabled in end dimension.").define("spawnWormhole", true);
    	wormholeSpawnChance = config.comment("chance for wormhole spawning in end dimension.").defineInRange("wormholeSpawnChance", 1.0F, 0.0F, 100.0F);
    	wormholeLifeTick = config.comment("maximum tick before wormhole disappear.").defineInRange("wormholeLifeTick", 200, 0, Integer.MAX_VALUE);
    	phase1DealTime = config.comment("maximum tick of deal time in phase 1 of jellyfish.").defineInRange("phase1DealTime", 100, 0, Integer.MAX_VALUE);
    	phase2DealTime = config.comment("maximum tick of deal time in phase 2 of jellyfish.").defineInRange("phase2DealTime", 60, 0, Integer.MAX_VALUE);
    	phase1DashCount = config.comment("maximum count of dash in phase 1 of jellyfish.").defineInRange("phase1DashCount", 3, 1, Integer.MAX_VALUE);
    	phase2DashCount = config.comment("maximum count of dash in phase 2 of jellyfish.").defineInRange("phase2DashCount", 5, 1, Integer.MAX_VALUE);
        config.pop();

    	config.push("Nox Settings");
    	config.pop();
        
        return config.build();
    }
}
