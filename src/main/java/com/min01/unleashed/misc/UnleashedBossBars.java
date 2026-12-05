package com.min01.unleashed.misc;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.gui.BossBar;

import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;

public class UnleashedBossBars
{
	public static final BossBar CELESTIAL_JELLYFISH = new BossBar(ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MOD_ID, "textures/gui/celestial_jellyfish_bossbar.png"), 140, 30, 15, 0, 39, 135.0F, ChatFormatting.AQUA);
	public static final BossBar NOX = new BossBar(ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MOD_ID, "textures/gui/nox_bossbar.png"), 141, 25, 22, 0, 34, 131.0F, ChatFormatting.RED);
}
