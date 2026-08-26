package com.min01.unleashed.api.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import com.min01.unleashed.BossesUnleashed;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.registries.ForgeRegistries;

//https://github.com/BobMowzie/MowziesMobs-Public/blob/main/src/main/java/com/bobmowzie/mowziesmobs/client/gui/CustomBossBar.java
public class ModdedBossBar 
{
    private static final Map<ResourceLocation, ModdedBossBar> BOSS_BARS = new HashMap<>();
    private static final Map<UUID, ResourceLocation> BOSSES = new HashMap<>();
    
    private final ResourceLocation baseTexture;
    private final ResourceLocation overlayTexture;

    private final int textureWidth;
    private final int textureHeight;
    
    private final int xOffset;
    private final int yOffset;

    private final int verticalIncrement;
    private final float progressScaled;

    private final ChatFormatting textColor;
    
    private final boolean drawOverlayFirst;

    public ModdedBossBar(ResourceLocation baseTexture, ResourceLocation overlayTexture, boolean drawOverlayFirst, int textureWidth, int textureHeight, int xOffset, int yOffset, int verticalIncrement, float progressScaled, ChatFormatting textColor)
    {
        this.baseTexture = baseTexture;
        this.overlayTexture = overlayTexture;
        this.drawOverlayFirst = drawOverlayFirst;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.xOffset = xOffset;
        this.yOffset = yOffset;
        this.verticalIncrement = verticalIncrement;
        this.progressScaled = progressScaled;
        this.textColor = textColor;
    }
    
    public static void register(Supplier<EntityType<?>> supplier, String baseTexture, String overlayTexture, int textureWidth, int textureHeight, int xOffset, int yOffset, int verticalIncrement, float progressScaled, ChatFormatting textColor)
    {
    	register(supplier, baseTexture, overlayTexture, true, textureWidth, textureHeight, xOffset, yOffset, verticalIncrement, progressScaled, textColor);
    }
    
    public static void register(Supplier<EntityType<?>> supplier, String baseTexture, String overlayTexture, boolean drawOverlayFirst, int textureWidth, int textureHeight, int xOffset, int yOffset, int verticalIncrement, float progressScaled, ChatFormatting textColor)
    {
    	ResourceLocation base = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/gui/" + baseTexture + ".png");
    	ResourceLocation overlay = ResourceLocation.fromNamespaceAndPath(BossesUnleashed.MODID, "textures/gui/" + overlayTexture + ".png");
    	BOSS_BARS.put(ForgeRegistries.ENTITY_TYPES.getKey(supplier.get()), new ModdedBossBar(base, overlay, drawOverlayFirst, textureWidth, textureHeight, xOffset, yOffset, verticalIncrement, progressScaled, textColor));
    }
    
    public static void addBoss(UUID bossBarId, ResourceLocation entityName, boolean remove)
    {
    	if(remove)
    	{
        	BOSSES.remove(bossBarId, entityName);
    	}
    	else
    	{
        	BOSSES.put(bossBarId, entityName);
    	}
    }
    
    public static void draw(CustomizeGuiOverlayEvent.BossEventProgress event)
    {
        LerpingBossEvent bossEvent = event.getBossEvent();
        ResourceLocation location = BOSSES.get(bossEvent.getId());
        ModdedBossBar bossBar = BOSS_BARS.get(location);
        if(bossBar != null)
        {
            event.setCanceled(true);
            bossBar.drawBar(event);
        }
    }

    public void drawBar(CustomizeGuiOverlayEvent.BossEventProgress event)
    {
    	Minecraft minecraft = Minecraft.getInstance();
    	Window window = minecraft.getWindow();
    	
        GuiGraphics guiGraphics = event.getGuiGraphics();
        LerpingBossEvent bossEvent = event.getBossEvent();
        Component name = bossEvent.getName();
        Component component = name.copy().withStyle(this.textColor);
        
        int guiWidth = window.getGuiScaledWidth();
        int fontWidth = minecraft.font.width(component);
        int x = event.getX();
        int y = event.getY();

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, this.baseTexture);
        
        this.draw(guiGraphics, x + 1 + this.xOffset, y + this.yOffset, bossEvent);
        guiGraphics.drawString(minecraft.font, component, guiWidth / 2 - fontWidth / 2, y - 9, 16777215);

        event.setIncrement(event.getIncrement() + this.verticalIncrement);
    }

    public void draw(GuiGraphics guiGraphics, int x, int y, BossEvent event) 
    {
    	if(this.drawOverlayFirst)
    	{
            guiGraphics.blit(this.overlayTexture, x, y, 0, 0, this.textureWidth, this.textureHeight, this.textureWidth, this.textureHeight);
    	}
        int progressScaled = (int)(event.getProgress() * this.progressScaled);
        if(progressScaled > 0)
        {
            guiGraphics.blit(this.baseTexture, x, y, 0, 0, progressScaled, this.textureHeight, this.textureWidth, this.textureHeight);
        }
    	if(!this.drawOverlayFirst)
    	{
            guiGraphics.blit(this.overlayTexture, x, y, 0, 0, this.textureWidth, this.textureHeight, this.textureWidth, this.textureHeight);
    	}
    }
}
