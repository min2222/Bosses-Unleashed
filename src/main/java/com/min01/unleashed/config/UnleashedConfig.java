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
    	spawnJellyfish = config.comment("whether natural spawning of jellyfish should be enabled in the celestial field.").define("spawnJellyfish", true);
    	wormholeLifeTime = config.comment("minimum lifetime in ticks before a wormhole disappears.").defineInRange("wormholeLifeTime", 200, 0, Integer.MAX_VALUE);
    	config.pop();
    	
    	config.push("Equipment");
    	
    	config.push("Celestial Jellyfish Armor");
    	miniJellyfishOrbDamage = config.comment("damage dealt by celestial orbs from the mini jellyfish.").defineInRange("miniJellyfishOrbDamage", 10.0F, 0.0F, Float.MAX_VALUE);
    	miniJellyfishDashPower = config.comment("dash power of the mini jellyfish.").defineInRange("miniJellyfishDashPower", 3.0F, 0.0F, Float.MAX_VALUE);
    	miniJellyfishCooldown = config.comment("cooldown in ticks for the mini jellyfish dash.").defineInRange("miniJellyfishCooldown", 30, 0, Integer.MAX_VALUE);
    	config.pop();

    	config.push("Celestial Jellyfish Umbrella");
    	umbrellaOrbDamage = config.comment("damage dealt by celestial orbs from the celestial umbrella dash.").defineInRange("umbrellaOrbDamage", 5.0F, 0.0F, Float.MAX_VALUE);
    	umbrellaDashPower = config.comment("dash power of the celestial umbrella.").defineInRange("umbrellaDashPower", 15.0F, 0.0F, Float.MAX_VALUE);
    	umbrellaFallingMultiplier = config.comment("slow falling multiplier while the umbrella is unfolded; lower values fall more slowly.").defineInRange("umbrellaFallingMultiplier", 0.3F, 0.0F, Float.MAX_VALUE);
    	umbrellaDashCooldown = config.comment("cooldown in ticks for the celestial umbrella dash.").defineInRange("umbrellaDashCooldown", 100, 0, Integer.MAX_VALUE);
    	umbrellaDashTick = config.comment("duration in ticks of the celestial umbrella dash.").defineInRange("umbrellaDashTick", 20, 0, Integer.MAX_VALUE);
    	umbrellaClimbMode = config.comment("whether to enable experimental climb mode for the celestial umbrella dash.").define("umbrellaClimbMode", false);
    	config.pop();

    	config.push("Destroyer");
    	destroyerDamage = config.comment("ability damage dealt by the destroyer.").defineInRange("destroyerDamage", 10.0F, 0.0F, Float.MAX_VALUE);
    	destroyerEmberDuration = config.comment("duration in seconds of the curse of ember effect applied by the destroyer.").defineInRange("destroyerEmberDuration", 30.0F, 0.0F, Float.MAX_VALUE);
    	destroyerCooldown = config.comment("cooldown in ticks for the destroyer ability.").defineInRange("destroyerCooldown", 200, 0, Integer.MAX_VALUE);
    	destroyerFireDuration = config.comment("fire duration in seconds for the destroyer.").defineInRange("destroyerFireDuration", 5, 0, Integer.MAX_VALUE);
    	destroyerMaxEmberStack = config.comment("maximum stack count for the curse of ember effect.").defineInRange("destroyerMaxEmberStack", 10, 0, Integer.MAX_VALUE);
    	config.pop();

    	config.push("Harvester");
    	harvesterDamage = config.comment("ability damage dealt by the harvester.").defineInRange("harvesterDamage", 4.0F, 0.0F, Float.MAX_VALUE);
    	harvesterEmberDuration = config.comment("duration in seconds of the curse of ember effect applied by the harvester.").defineInRange("harvesterEmberDuration", 10.0F, 0.0F, Float.MAX_VALUE);
    	harvesterCooldown = config.comment("cooldown in ticks for the harvester ability.").defineInRange("harvesterCooldown", 200, 0, Integer.MAX_VALUE);
    	harvesterUseDuration = config.comment("maximum duration in ticks for using the harvester ability.").defineInRange("harvesterUseDuration", 200, 0, Integer.MAX_VALUE);
    	harvesterFireDuration = config.comment("fire duration in seconds for the harvester.").defineInRange("harvesterFireDuration", 3, 0, Integer.MAX_VALUE);
    	harvesterMaxEmberStack = config.comment("maximum stack count for the curse of ember effect.").defineInRange("harvesterMaxEmberStack", 10, 0, Integer.MAX_VALUE);
    	config.pop();

    	config.push("Arcana Cannon");
    	cannonDamage = config.comment("damage dealt by ember fireballs from the arcana cannon.").defineInRange("cannonDamage", 8.0F, 0.0F, Float.MAX_VALUE);
    	cannonPillarDamage = config.comment("damage dealt by ember pillars.").defineInRange("cannonPillarDamage", 2.0F, 0.0F, Float.MAX_VALUE);
    	cannonCooldown = config.comment("cooldown in ticks for the arcana cannon.").defineInRange("cannonCooldown", 40, 0, Integer.MAX_VALUE);
    	cannonPillarLifeTime = config.comment("lifetime in ticks of ember pillars.").defineInRange("cannonPillarLifeTime", 200, 0, Integer.MAX_VALUE);
    	cannonPillarFireDuration = config.comment("fire duration in seconds for ember pillars.").defineInRange("cannonPillarFireDuration", 3, 0, Integer.MAX_VALUE);
    	cannonFireDuration = config.comment("fire duration in seconds for the arcana cannon.").defineInRange("cannonFireDuration", 3, 0, Integer.MAX_VALUE);
    	config.pop();
    	
    	config.pop();
    	
    	config.push("Bosses");

    	config.push("Celestial Jellyfish");
    	phase1StunDuration = config.comment("maximum stun duration in ticks during phase 1.").defineInRange("phase1StunDuration", 100, 0, Integer.MAX_VALUE);
    	phase2StunDuration = config.comment("maximum stun duration in ticks during phase 2.").defineInRange("phase2StunDuration", 60, 0, Integer.MAX_VALUE);
    	phase1DashCount = config.comment("maximum number of dashes during phase 1.").defineInRange("phase1DashCount", 3, 1, Integer.MAX_VALUE);
    	phase2DashCount = config.comment("maximum number of dashes during phase 2.").defineInRange("phase2DashCount", 5, 1, Integer.MAX_VALUE);
    	phase1OrbDamage = config.comment("damage dealt by celestial orbs during phase 1.").defineInRange("phase1OrbDamage", 20.0F, 0.0F, Float.MAX_VALUE);
    	phase2OrbDamage = config.comment("damage dealt by celestial orbs during phase 2.").defineInRange("phase2OrbDamage", 20.0F, 0.0F, Float.MAX_VALUE);
    	explosionTime = config.comment("minimum time in ticks before the jellyfish explodes in the final phase.").defineInRange("explosionTime", 200, 1, Integer.MAX_VALUE);
    	cloneCount = config.comment("maximum number of clones that can be summoned.").defineInRange("cloneCount", 4, 1, Integer.MAX_VALUE);
    	cloneDashCount = config.comment("maximum number of dashes for clones during phase 2.").defineInRange("cloneDashCount", 2, 1, Integer.MAX_VALUE);
        config.pop();
        
    	config.push("Nox");
    	noxPillarLifeTime = config.comment("lifetime in ticks of ember pillars summoned by nox.").defineInRange("noxPillarLifeTime", 200, 0, Integer.MAX_VALUE);
    	noxPillarFireDuration = config.comment("fire duration in seconds for ember pillars summoned by nox.").defineInRange("noxPillarFireDuration", 3, 0, Integer.MAX_VALUE);
    	noxBreathFireDuration = config.comment("fire duration in seconds for nox's breath attack.").defineInRange("noxBreathFireDuration", 2, 0, Integer.MAX_VALUE);
    	noxFireballFireDuration = config.comment("fire duration in seconds for ember fireballs.").defineInRange("noxFireballFireDuration", 3, 0, Integer.MAX_VALUE);
    	noxEmberFireDuration = config.comment("fire duration in seconds for nox's ember attack.").defineInRange("noxEmberFireDuration", 5, 0, Integer.MAX_VALUE);
    	noxMaxEmberStack = config.comment("maximum stack count for the curse of ember effect.").defineInRange("noxMaxEmberStack", 10, 0, Integer.MAX_VALUE);
    	noxShieldDisableDuration = config.comment("duration in ticks that shields remain disabled after nox's ember attack.").defineInRange("noxShieldDisableDuration", 100, 0, Integer.MAX_VALUE);
    	noxPillarDamage = config.comment("damage dealt by ember pillars summoned by ember fireballs from nox.").defineInRange("noxPillarDamage", 2.0F, 0.0F, Float.MAX_VALUE);
    	noxFireballDamage = config.comment("damage dealt by ember fireballs from nox.").defineInRange("noxFireballDamage", 8.0F, 0.0F, Float.MAX_VALUE);
    	noxBreathDamage = config.comment("damage dealt by nox's breath attack.").defineInRange("noxBreathDamage", 2.5F, 0.0F, Float.MAX_VALUE);
    	noxEmberDuration = config.comment("duration in seconds of the curse of ember effect applied by nox.").defineInRange("noxEmberDuration", 30.0F, 0.0F, Float.MAX_VALUE);
    	noxEmberChance = config.comment("chance in percent for nox to trigger an ember attack.").defineInRange("noxEmberChance", 35.0F, 0.0F, 100.0F);
    	config.pop();
        
    	config.pop();
        
        return config.build();
    }
}
