package com.min01.unleashed.api.client.gui;

import java.util.UUID;

import com.min01.unleashed.BossesUnleashed;
import com.min01.unleashed.api.client.IBoss;
import com.min01.unleashed.api.util.CommonUtil;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

//https://github.com/BobMowzie/MowziesMobs-Public/blob/1.20/src/main/java/com/bobmowzie/mowziesmobs/client/gui/CustomBossBar.java
@Mod.EventBusSubscriber(modid = BossesUnleashed.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class BossBar
{
	private final ResourceLocation texture;

	private final int width;
	private final int height;
	private final int offsetX;
	private final int offsetY;

	private final int verticalIncrement;
	
	private final float progressScaled;

	private final ChatFormatting textColor;

	public BossBar(ResourceLocation texture, int width, int height, int offsetX, int offsetY, int verticalIncrement, float progressScaled, ChatFormatting textColor)
	{
		this.texture = texture;
		this.width = width;
		this.height = height;
		this.offsetX = offsetX;
		this.offsetY = offsetY;
		this.verticalIncrement = verticalIncrement;
		this.progressScaled = progressScaled;
		this.textColor = textColor;
	}

	public ResourceLocation getTexture()
	{
		return this.texture;
	}

	public int getHeight()
	{
		return this.height;
	}

	public int getWidth()
	{
		return this.width;
	}

	public int getOffsetX()
	{
		return this.offsetX;
	}

	public int getOffsetY()
	{
		return this.offsetY;
	}

	public int getVerticalIncrement()
	{
		return this.verticalIncrement;
	}
	
	private float getProgressScaled()
	{
		return this.progressScaled;
	}

	public ChatFormatting getTextColor()
	{
		return this.textColor;
	}

	public void drawBar(CustomizeGuiOverlayEvent.BossEventProgress event)
	{
		Minecraft minecraft = Minecraft.getInstance();
		Window window = minecraft.getWindow();
		ProfilerFiller profiler = minecraft.getProfiler();

		GuiGraphics guiGraphics = event.getGuiGraphics();
		LerpingBossEvent bossEvent = event.getBossEvent();
		Component name = bossEvent.getName();

		int x = event.getX();
		int y = event.getY();

		int width = window.getGuiScaledWidth();
		
		profiler.push("bossBar");
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.setShaderTexture(0, this.getTexture());
		this.drawBar(guiGraphics, x, y, bossEvent.getProgress());
		profiler.pop();

		this.drawName(guiGraphics, name, minecraft.font, width, x, y);

		//distance between above bossbar;
		//bossbar height + 9 (inside drawName);
		event.setIncrement(this.getVerticalIncrement());
	}
	
	public void drawName(GuiGraphics guiGraphics, Component name, Font font, int width, int x, int y)
	{
		Component component = name.copy().withStyle(this.getTextColor());
		int fontWidth = font.width(component);
		int fontX = width / 2 - fontWidth / 2;
		int fontY = y - 9;
		//16777215 = white;
		guiGraphics.drawString(font, component, fontX, fontY, 16777215);
	}
	
	//texture order (from top to bottom) filled bar -> empty bar -> bar frame;
	public void drawBar(GuiGraphics guiGraphics, int x, int y, float progress)
	{
		int progressScaled = (int) (progress * this.getProgressScaled());
		int barX = x + 1 + this.getOffsetX();
		int barY = y + 1 + this.getOffsetY();
		//total texture size;
		int height = this.getHeight() * 3;
		
		//bar frame;
		guiGraphics.blit(this.getTexture(), barX, barY, 0, this.getHeight() * 2, this.getWidth(), this.getHeight(), this.getWidth(), height);
		
		//empty bar;
		guiGraphics.blit(this.getTexture(), barX, barY, 0, this.getHeight(), this.getWidth(), this.getHeight(), this.getWidth(), height);
		if(progressScaled > 0)
		{
			//filled bar;
			guiGraphics.blit(this.getTexture(), barX, barY, 0, 0, progressScaled, this.getHeight(), this.getWidth(), height);
		}
	}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onBossEventProgress(CustomizeGuiOverlayEvent.BossEventProgress event)
	{
		Minecraft minecraft = Minecraft.getInstance();
		LerpingBossEvent bossEvent = event.getBossEvent();
		UUID uuid = bossEvent.getId();
		Entity entity = CommonUtil.getEntityByUUID(minecraft.level, uuid);
		if(entity instanceof IBoss boss)
		{
			BossBar bossBar = boss.getBossBar();
			if(bossBar != null)
			{
				event.setCanceled(true);
				bossBar.drawBar(event);
			}
		}
	}
}
