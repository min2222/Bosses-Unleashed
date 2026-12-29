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
	public static ForgeConfigSpec.DoubleValue miniJellyfishDashPower;
	public static ForgeConfigSpec.IntValue miniJellyfishCooldown;
	
	//umbrella;
	public static ForgeConfigSpec.DoubleValue umbrellaOrbDamage;
	public static ForgeConfigSpec.DoubleValue umbrellaDashPower;
	public static ForgeConfigSpec.DoubleValue umbrellaFallingMultiplier;
	public static ForgeConfigSpec.IntValue umbrellaDashCooldown;
	public static ForgeConfigSpec.IntValue umbrellaDashTick;
	public static ForgeConfigSpec.BooleanValue umbrellaClimbMode;
	
	//destroyer;
	public static ForgeConfigSpec.DoubleValue destroyerDamage;
	public static ForgeConfigSpec.DoubleValue destroyerEmberDuration;
	public static ForgeConfigSpec.IntValue destroyerCooldown;
	public static ForgeConfigSpec.IntValue destroyerFireDuration;
	public static ForgeConfigSpec.IntValue destroyerMaxEmberStack;
	
	//harvester;
	public static ForgeConfigSpec.DoubleValue harvesterDamage;
	public static ForgeConfigSpec.DoubleValue harvesterEmberDuration;
	public static ForgeConfigSpec.IntValue harvesterCooldown;
	public static ForgeConfigSpec.IntValue harvesterUseDuration;
	public static ForgeConfigSpec.IntValue harvesterFireDuration;
	public static ForgeConfigSpec.IntValue harvesterMaxEmberStack;
	
	//arcana cannon;
	public static ForgeConfigSpec.DoubleValue cannonDamage;
	public static ForgeConfigSpec.DoubleValue cannonPillarDamage;
	public static ForgeConfigSpec.IntValue cannonCooldown;
	public static ForgeConfigSpec.IntValue cannonPillarLifeTime;
	public static ForgeConfigSpec.IntValue cannonPillarFireDuration;
	public static ForgeConfigSpec.IntValue cannonFireDuration;
	
	//bosses;
	
	//celestial jellyfish;
	public static ForgeConfigSpec.IntValue phase1StunDuration;
	public static ForgeConfigSpec.IntValue phase2StunDuration;
	public static ForgeConfigSpec.IntValue phase1DashCount;
	public static ForgeConfigSpec.IntValue phase2DashCount;
	public static ForgeConfigSpec.DoubleValue phase1OrbDamage;
	public static ForgeConfigSpec.DoubleValue phase2OrbDamage;
	public static ForgeConfigSpec.IntValue explosionTime;
	public static ForgeConfigSpec.IntValue cloneCount;
	public static ForgeConfigSpec.IntValue cloneDashCount;
	
	//nox;
	public static ForgeConfigSpec.IntValue noxPillarLifeTime;
	public static ForgeConfigSpec.IntValue noxPillarFireDuration;
	public static ForgeConfigSpec.IntValue noxBreathFireDuration;
	public static ForgeConfigSpec.IntValue noxFireballFireDuration;
	public static ForgeConfigSpec.IntValue noxEmberFireDuration;
	public static ForgeConfigSpec.IntValue noxMaxEmberStack;
	public static ForgeConfigSpec.IntValue noxShieldDisableDuration;
	public static ForgeConfigSpec.DoubleValue noxPillarDamage;
	public static ForgeConfigSpec.DoubleValue noxFireballDamage;
	public static ForgeConfigSpec.DoubleValue noxBreathDamage;
	public static ForgeConfigSpec.DoubleValue noxEmberDuration;
	public static ForgeConfigSpec.DoubleValue noxEmberChance;
	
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
    	miniJellyfishDashPower = config.comment("dash power of mini jellyfish").defineInRange("miniJellyfishDashPower", 3.0F, 0.0F, Float.MAX_VALUE);
    	miniJellyfishCooldown = config.comment("cooldown (in ticks) of mini jellyfish dash").defineInRange("miniJellyfishCooldown", 30, 0, Integer.MAX_VALUE);
    	config.pop();

    	config.push("Celestial Jellyfish Umbrella");
    	umbrellaOrbDamage = config.comment("damage for celestial orb from celestial umbrella dash").defineInRange("umbrellaOrbDamage", 5.0F, 0.0F, Float.MAX_VALUE);
    	umbrellaDashPower = config.comment("dash power of celestial umbrella").defineInRange("umbrellaDashPower", 15.0F, 0.0F, Float.MAX_VALUE);
    	umbrellaFallingMultiplier = config.comment("slow falling multiplier of unfolded unbrella, lower value means slower fall").defineInRange("umbrellaFallingMultiplier", 0.3F, 0.0F, Float.MAX_VALUE);
    	umbrellaDashCooldown = config.comment("cooldown (in ticks) of celestial umbrella dash").defineInRange("umbrellaDashCooldown", 100, 0, Integer.MAX_VALUE);
    	umbrellaDashTick = config.comment("duration (in ticks) of celestial umbrella dash").defineInRange("umbrellaDashTick", 20, 0, Integer.MAX_VALUE);
    	umbrellaClimbMode = config.comment("enable experimental climb mode of celestial umbrella dash").define("umbrellaClimbMode", false);
    	config.pop();

    	config.push("Destroyer");
    	destroyerDamage = config.comment("ability damage of destroyer").defineInRange("destroyerDamage", 10.0F, 0.0F, Float.MAX_VALUE);
    	destroyerEmberDuration = config.comment("curse of ember effect duration (in seconds) for destroyer").defineInRange("destroyerEmberDuration", 30.0F, 0.0F, Float.MAX_VALUE);
    	destroyerCooldown = config.comment("cooldown (in ticks) of destroyer").defineInRange("destroyerCooldown", 200, 0, Integer.MAX_VALUE);
    	destroyerFireDuration = config.comment("fire duration (in seconds) of destroyer").defineInRange("destroyerFireDuration", 5, 0, Integer.MAX_VALUE);
    	destroyerMaxEmberStack = config.comment("max stack for curse of ember effect").defineInRange("destroyerMaxEmberStack", 10, 0, Integer.MAX_VALUE);
    	config.pop();

    	config.push("Harvester");
    	harvesterDamage = config.comment("ability damage of harvester").defineInRange("harvesterDamage", 4.0F, 0.0F, Float.MAX_VALUE);
    	harvesterEmberDuration = config.comment("curse of ember effect duration (in seconds) for harvester").defineInRange("harvesterEmberDuration", 10.0F, 0.0F, Float.MAX_VALUE);
    	harvesterCooldown = config.comment("cooldown (in ticks) of harvester").defineInRange("harvesterCooldown", 200, 0, Integer.MAX_VALUE);
    	harvesterUseDuration = config.comment("max ability use duration (in ticks) of harvester").defineInRange("harvesterUseDuration", 200, 0, Integer.MAX_VALUE);
    	harvesterFireDuration = config.comment("fire duration (in seconds) of harvester").defineInRange("harvesterFireDuration", 3, 0, Integer.MAX_VALUE);
    	harvesterMaxEmberStack = config.comment("max stack for curse of ember effect").defineInRange("harvesterMaxEmberStack", 10, 0, Integer.MAX_VALUE);
    	config.pop();

    	config.push("Arcana Cannon");
    	cannonDamage = config.comment("damage of ember fireball for arcana cannon").defineInRange("cannonDamage", 10.0F, 0.0F, Float.MAX_VALUE);
    	cannonPillarDamage = config.comment("damage of ember pillar").defineInRange("cannonPillarDamage", 2.0F, 0.0F, Float.MAX_VALUE);
    	cannonCooldown = config.comment("cooldown (in ticks) of arcana cannon").defineInRange("cannonCooldown", 40, 0, Integer.MAX_VALUE);
    	cannonPillarLifeTime = config.comment("life time (in ticks) of ember pillar").defineInRange("cannonPillarLifeTime", 200, 0, Integer.MAX_VALUE);
    	cannonPillarFireDuration = config.comment("fire duration (in seconds) of ember pillar").defineInRange("cannonPillarFireDuration", 3, 0, Integer.MAX_VALUE);
    	cannonFireDuration = config.comment("fire duration (in seconds) of arcana cannon").defineInRange("cannonFireDuration", 3, 0, Integer.MAX_VALUE);
    	config.pop();
    	
    	config.pop();
    	
    	config.push("Bosses");

    	config.push("Celestial Jellyfish");
    	phase1StunDuration = config.comment("max stun duration (in ticks) in phase 1").defineInRange("phase1StunDuration", 100, 0, Integer.MAX_VALUE);
    	phase2StunDuration = config.comment("max stun duration (in ticks) in phase 2").defineInRange("phase2StunDuration", 60, 0, Integer.MAX_VALUE);
    	phase1DashCount = config.comment("max dash count in phase 1").defineInRange("phase1DashCount", 3, 1, Integer.MAX_VALUE);
    	phase2DashCount = config.comment("max dash count in phase 2").defineInRange("phase2DashCount", 5, 1, Integer.MAX_VALUE);
    	phase1OrbDamage = config.comment("celestial orb damage in phase 1").defineInRange("phase1OrbDamage", 20.0F, 0.0F, Float.MAX_VALUE);
    	phase2OrbDamage = config.comment("celestial orb damage in phase 2").defineInRange("phase2OrbDamage", 20.0F, 0.0F, Float.MAX_VALUE);
    	explosionTime = config.comment("min tick before jellyfish explode in final phase").defineInRange("explosionTime", 200, 1, Integer.MAX_VALUE);
    	cloneCount = config.comment("max clone summon count").defineInRange("cloneCount", 4, 1, Integer.MAX_VALUE);
    	cloneDashCount = config.comment("max dash count of clones in phase 2").defineInRange("cloneDashCount", 2, 1, Integer.MAX_VALUE);
        config.pop();
        
    	config.push("Nox");
    	noxPillarLifeTime = config.comment("life time (in ticks) of ember pillar for nox").defineInRange("noxPillarLifeTime", 200, 0, Integer.MAX_VALUE);
    	noxPillarFireDuration = config.comment("fire duration (in seconds) of ember pillar for nox").defineInRange("noxPillarFireDuration", 3, 0, Integer.MAX_VALUE);
    	noxBreathFireDuration = config.comment("fire duration (in seconds) of nox breath").defineInRange("noxBreathFireDuration", 2, 0, Integer.MAX_VALUE);
    	noxFireballFireDuration = config.comment("fire duration (in seconds) of ember fireball").defineInRange("noxFireballFireDuration", 3, 0, Integer.MAX_VALUE);
    	noxEmberFireDuration = config.comment("fire duration (in seconds) of ember attack").defineInRange("noxEmberFireDuration", 5, 0, Integer.MAX_VALUE);
    	noxMaxEmberStack = config.comment("max stack for curse of ember effect").defineInRange("noxMaxEmberStack", 10, 0, Integer.MAX_VALUE);
    	noxShieldDisableDuration = config.comment("shield disable durtion (in ticks) of ember attack").defineInRange("noxShieldDisableDuration", 100, 0, Integer.MAX_VALUE);
    	noxPillarDamage = config.comment("damage of ember pillar for nox").defineInRange("noxPillarDamage", 2.0F, 0.0F, Float.MAX_VALUE);
    	noxFireballDamage = config.comment("damage of ember fireball for nox").defineInRange("noxFireballDamage", 10.0F, 0.0F, Float.MAX_VALUE);
    	noxBreathDamage = config.comment("damage of nox breath").defineInRange("noxBreathDamage", 2.5F, 0.0F, Float.MAX_VALUE);
    	noxEmberDuration = config.comment("curse of ember effect duration (in seconds) for nox").defineInRange("noxEmberDuration", 30.0F, 0.0F, Float.MAX_VALUE);
    	noxEmberChance = config.comment("ember attack chance for nox").defineInRange("noxEmberChance", 35.0F, 0.0F, 100.0F);
    	config.pop();
        
    	config.pop();
        
        return config.build();
    }
}
