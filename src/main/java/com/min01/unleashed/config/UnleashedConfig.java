package com.min01.unleashed.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class UnleashedConfig 
{
	public static final ForgeConfigSpec CONFIG_SPEC = build();

	//client;
	public static ForgeConfigSpec.BooleanValue cameraShakes;
	public static ForgeConfigSpec.BooleanValue bossMusic;

	//common;
	public static ForgeConfigSpec.BooleanValue spawnJellyfish;
	public static ForgeConfigSpec.IntValue wormholeLifeTime;
	
	//equipment;
	
	//armor;
	public static ForgeConfigSpec.DoubleValue miniJellyfishOrbDamage;
	public static ForgeConfigSpec.DoubleValue miniJellyfishDashDist;
	public static ForgeConfigSpec.IntValue miniJellyfishCooldown;
	
	//umbrella;
	public static ForgeConfigSpec.DoubleValue umbrellaOrbDamage;
	public static ForgeConfigSpec.DoubleValue umbrellaDistance;
	public static ForgeConfigSpec.DoubleValue umbrellaYDistance;
	public static ForgeConfigSpec.DoubleValue umbrellaFallingMultiplier;
	public static ForgeConfigSpec.IntValue umbrellaDashCooldown;
	public static ForgeConfigSpec.IntValue umbrellaDashTick;
	public static ForgeConfigSpec.BooleanValue umbrellaClimbMode;
	
	//arcana cannon;
	public static ForgeConfigSpec.IntValue arcanaCannonCooldown;
	public static ForgeConfigSpec.IntValue arcanaCannonLifeTime;
	public static ForgeConfigSpec.IntValue arcanaCannonFireDuration;
	public static ForgeConfigSpec.DoubleValue arcanaCannonDamage;
	
	//bosses;
	
	//celestial jellyfish;
	public static ForgeConfigSpec.IntValue explosionTime;
	public static ForgeConfigSpec.IntValue phase1DamagePhase;
	public static ForgeConfigSpec.IntValue phase2DamagePhase;
	public static ForgeConfigSpec.IntValue phase1DashCount;
	public static ForgeConfigSpec.IntValue phase2DashCount;
	public static ForgeConfigSpec.IntValue cloneDashCount;
	public static ForgeConfigSpec.IntValue cloneCount;
	public static ForgeConfigSpec.DoubleValue phase1OrbDamage;
	public static ForgeConfigSpec.DoubleValue phase2OrbDamage;
	
	//nox;
	public static ForgeConfigSpec.IntValue flamePillarLifeTime;
	public static ForgeConfigSpec.IntValue breathFireDuration;
	
    public static ForgeConfigSpec build() 
    {
    	ForgeConfigSpec.Builder config = new ForgeConfigSpec.Builder();
    	
    	config.push("Client");
    	cameraShakes = config.comment("whether camera shaking effects should be enabled in various situations.").define("cameraShakes", true);
    	bossMusic = config.comment("whether to play custom music during boss fights.").define("bossMusic", true);
        config.pop();
        
    	config.push("Common");
    	spawnJellyfish = config.comment("whether natrual spawning of jellyfish should be enabled in celestial field").define("spawnJellyfish", true);
    	wormholeLifeTime = config.comment("min tick until wormhole disappear").defineInRange("wormholeLifeTime", 200, 0, Integer.MAX_VALUE);
    	config.pop();
    	
    	config.push("Equipment");
    	
    	config.push("Celestial Jellyfish Armor");
    	miniJellyfishOrbDamage = config.comment("celestial orb damage of mini jellyfish").defineInRange("miniJellyfishOrbDamage", 10.0F, 0.0F, Float.MAX_VALUE);
    	miniJellyfishDashDist = config.comment("max dash distance of mini jellyfish").defineInRange("miniJellyfishDashDist", 3.0F, 0.0F, Float.MAX_VALUE);
    	miniJellyfishCooldown = config.comment("cooldown (in ticks) of mini jellyfish dash").defineInRange("miniJellyfishCooldown", 30, 0, Integer.MAX_VALUE);
    	config.pop();

    	config.push("Celestial Jellyfish Umbrella");
    	umbrellaOrbDamage = config.comment("celestial orb damage of umbrella dash").defineInRange("umbrellaOrbDamage", 5.0F, 0.0F, Float.MAX_VALUE);
    	umbrellaDistance = config.comment("horizontal distance of umbrella dash").defineInRange("umbrellaDistance", 15.0F, 0.0F, Float.MAX_VALUE);
    	umbrellaYDistance = config.comment("vertical distance of umbrella dash").defineInRange("umbrellaYDistance", 0.5F, 0.0F, Float.MAX_VALUE);
    	umbrellaFallingMultiplier = config.comment("slow falling multiplier of unfolded unbrella, lower value means slower fall").defineInRange("umbrellaFallingMultiplier", 0.3F, 0.0F, Float.MAX_VALUE);
    	umbrellaDashCooldown = config.comment("cooldown (in ticks) of umbrella dash").defineInRange("umbrellaDashCooldown", 100, 0, Integer.MAX_VALUE);
    	umbrellaDashTick = config.comment("duration (in ticks) of umbrella dash").defineInRange("umbrellaDashTick", 20, 0, Integer.MAX_VALUE);
    	umbrellaClimbMode = config.comment("enable experimental climb mode of umbrella dash").define("umbrellaClimbMode", false);
    	config.pop();

    	config.push("Destroyer");
    	config.pop();

    	config.push("Harvester");
    	config.pop();

    	config.push("Arcana Cannon");
    	arcanaCannonCooldown = config.comment("cooldown (in ticks) of arcana cannon").defineInRange("arcanaCannonCooldown", 40, 0, Integer.MAX_VALUE);
    	arcanaCannonLifeTime = config.comment("life time (in ticks) of arcana flame pillar").defineInRange("arcanaCannonLifeTime", 100, 0, Integer.MAX_VALUE);
    	arcanaCannonFireDuration = config.comment("fire duration (in seconds) of arcana flame pillar").defineInRange("arcanaCannonFireDuration", 3, 0, Integer.MAX_VALUE);
    	arcanaCannonDamage = config.comment("fireball damage of arcana cannon").defineInRange("arcanaCannonDamage", 10.0F, 0.0F, Float.MAX_VALUE);
    	config.pop();
    	
    	config.pop();
    	
    	config.push("Bosses");

    	config.push("Celestial Jellyfish");
    	explosionTime = config.comment("min tick before jellyfish explode in final phase").defineInRange("explosionTime", 200, 1, Integer.MAX_VALUE);
    	phase1DamagePhase = config.comment("max duration (in ticks) of damage phase in phase 1").defineInRange("phase1DamagePhase", 100, 0, Integer.MAX_VALUE);
    	phase2DamagePhase = config.comment("max duration (in ticks) of damage phase in phase 2").defineInRange("phase2DamagePhase", 60, 0, Integer.MAX_VALUE);
    	phase1DashCount = config.comment("max dash count in phase 1").defineInRange("phase1DashCount", 3, 1, Integer.MAX_VALUE);
    	phase2DashCount = config.comment("max dash count in phase 2").defineInRange("phase2DashCount", 5, 1, Integer.MAX_VALUE);
    	cloneDashCount = config.comment("max dash count of clones in phase 2").defineInRange("cloneDashCount", 2, 1, Integer.MAX_VALUE);
    	cloneCount = config.comment("max clone summon count").defineInRange("cloneCount", 4, 1, Integer.MAX_VALUE);
    	phase1OrbDamage = config.comment("celestial orb damage in phase 1").defineInRange("phase1OrbDamage", 20.0F, 0.0F, Float.MAX_VALUE);
    	phase2OrbDamage = config.comment("celestial orb damage in phase 2").defineInRange("phase2OrbDamage", 20.0F, 0.0F, Float.MAX_VALUE);
        config.pop();
        
    	config.push("Nox");
    	config.pop();
        
    	config.pop();
        
        return config.build();
    }
}
