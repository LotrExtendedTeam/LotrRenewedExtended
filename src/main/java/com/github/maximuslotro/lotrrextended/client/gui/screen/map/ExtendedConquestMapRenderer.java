package com.github.maximuslotro.lotrrextended.client.gui.screen.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.github.maximuslotro.lotrrextended.client.render.utils.ExtendedColorUtil;
import com.github.maximuslotro.lotrrextended.common.data.ExtendedConquestDataHolder;
import com.github.maximuslotro.lotrrextended.common.data.ExtendedLevelData;
import com.github.maximuslotro.lotrrextended.common.map.conquest.ExtendedConquestPos;
import com.github.maximuslotro.lotrrextended.common.map.conquest.ExtendedConquestRegion;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedCRequestConquestDataPacket;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedPacketHandler;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;

import lotr.common.data.LOTRLevelData;
import lotr.common.data.LOTRPlayerData;
import lotr.common.fac.Faction;
import lotr.common.fac.FactionRegion;
import lotr.common.fac.FactionSettings;
import lotr.common.fac.FactionSettingsManager;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

public class ExtendedConquestMapRenderer {
	public final static ResourceLocation MAP_CONQUEST_OVERLAY = new ResourceLocation("lotrextended", "textures/gui/map_overlay_conquest.png");
	public final static ResourceLocation MAP_CONQUEST_OVERLAY_BOTTOM = new ResourceLocation("lotrextended", "textures/gui/map_overlay_conquest_bottom.png");
	private static final long CONQUEST_REQUEST_COOLDOWN = 5L * 60L * 1000L; // 5 Minutes between re-checking
	private static long lastConquestRequestTime = 0L;
	private ExtendedMapScreen mapScreen;
	// Factions
	protected @Nullable Faction selectedFaction;
	protected @Nullable FactionRegion selectedRegion;
	private @Nonnull List<Faction> regionFactions = new ArrayList<>();
	private final FactionSettings factionSettings;
	// Conquest
	protected final ExtendedConquestDataHolder conquestData;
	private @Nullable Entry<ExtendedConquestPos, ExtendedConquestRegion> hoveredConquestEntry = null;
	private float hoveredConquestLevel;
	private float highestConquestlevel;
	private float lowestConquestlevel;
	// Debug Settings
	public float minConquestOpacity = 0.20f;
	public boolean showConquestDEBUG = false;
	public int conquestDebugScaleSize = 3;

	public ExtendedConquestMapRenderer(ExtendedMapScreen pMapScreen) {
		this.mapScreen = pMapScreen;
		this.factionSettings = FactionSettingsManager.clientInstance().getCurrentLoadedFactions();
		this.conquestData = ExtendedLevelData.clientInstance().getConquestData();
	}

	public void init() {
		rotateRegion();
		sendRequestPacket();
	}

	public boolean isPledged() {
		Minecraft mc = mapScreen.getMinecraft();
		LOTRPlayerData pd = LOTRLevelData.clientInstance().getData(mc.player);
		return pd.getAlignmentData().getPledgeFaction()!=null;
	}

	public void handleFactionSlider(double percent) {
		if(regionFactions.isEmpty()) {
			return;
		}
		int index = Math.round((float)percent * (regionFactions.size() - 1));
		setSelectedFaction(regionFactions.get(index));
	}

	public void setSelectedFaction(Faction pFaction) {
		Faction oldFaction = selectedFaction;
		this.selectedFaction = pFaction;
		if(selectedFaction!=null && oldFaction!=selectedFaction) {
			sendRequestPacket();
		}
	}

	public void sendRequestPacket() {
		long now = System.currentTimeMillis();
		if (now - lastConquestRequestTime >= CONQUEST_REQUEST_COOLDOWN) {
			lastConquestRequestTime = now;
			ExtendedPacketHandler.sendToServer(new ExtendedCRequestConquestDataPacket());
		}
	}

	public void rotateRegion() {
		Minecraft mc = mapScreen.getMinecraft();
		List<FactionRegion> regions = factionSettings.getRegionsForDimension(mc.level.dimension());
		if(regions!=null && !regions.isEmpty()) {
			if(selectedRegion==null) {
				selectedRegion= regions.get(0);
			}else {
				int index = regions.indexOf(selectedRegion);
				if(index!=-1) {
					int nextIndex = (index + 1) % regions.size();
					selectedRegion= regions.get(nextIndex);
				}else{
					selectedRegion= regions.get(0);
				}
			}
			List<Faction> factions = factionSettings.getFactionsForRegion(selectedRegion);
			regionFactions = factions;
			if(factions!=null && !factions.isEmpty()) {
				setSelectedFaction(factions.get(0));
			}else {
				setSelectedFaction(null);
			}
		}
	}

	public void renderConquest(MatrixStack matrixStack, int mouseX, int mouseY) {
		if(selectedFaction==null || conquestData.isConquestMapEmpty() || !isPledged()) {
			return;
		}
		matrixStack.pushPose();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		this.hoveredConquestEntry = null;
		this.highestConquestlevel = 1.0f;
		this.lowestConquestlevel = 0.0f;
		int conquestPixels = conquestData.getConquestSizeInMapPixels();
		double minVisibleMapX = mapScreen.screenToMapPixelX(0);
		double maxVisibleMapX = mapScreen.screenToMapPixelX(mapScreen.width);
		double minVisibleMapZ = mapScreen.screenToMapPixelZ(0);
		double maxVisibleMapZ = mapScreen.screenToMapPixelZ(mapScreen.height);

		float maxVisibleConquest = 0.0f;
		float minVisibleConquest = Float.MAX_VALUE;
		Map<ExtendedConquestPos, ExtendedConquestRegion> conquestMap = conquestData.getConquestMap();
		for(Entry<ExtendedConquestPos, ExtendedConquestRegion> entry : conquestMap.entrySet()) {
			int mapPixelX = conquestData.convertConquestToMapPixelX(entry.getKey().getPosX());
			int mapPixelZ = conquestData.convertConquestToMapPixelZ(entry.getKey().getPosZ());
			if (mapPixelX + conquestPixels >= minVisibleMapX && mapPixelX <= maxVisibleMapX && mapPixelZ + conquestPixels >= minVisibleMapZ && mapPixelZ <= maxVisibleMapZ) {
				float levelFaction = entry.getValue().getConquestRaw(selectedFaction.getName());
				if(levelFaction > maxVisibleConquest) {
					maxVisibleConquest = levelFaction;
				}
				if(levelFaction < minVisibleConquest) {
					minVisibleConquest = levelFaction;
				}
			}
		}
		if(maxVisibleConquest <= 0.0f) {
			maxVisibleConquest = 1.0f;
		}
		if(minVisibleConquest != Float.MAX_VALUE) {
			lowestConquestlevel = minVisibleConquest;
		}
		highestConquestlevel = maxVisibleConquest;
		double mouseMapPixelX = mapScreen.screenToMapPixelX(mouseX);
		double mouseMapPixelZ = mapScreen.screenToMapPixelZ(mouseY);

		float conquestRange = highestConquestlevel - lowestConquestlevel;

		for(Entry<ExtendedConquestPos, ExtendedConquestRegion> region : conquestMap.entrySet()) {
			float levelFaction = region.getValue().getConquestRaw(selectedFaction.getName());
			if(levelFaction>0) {
				int mapPixelX = conquestData.convertConquestToMapPixelX(region.getKey().getPosX());
				int mapPixelZ = conquestData.convertConquestToMapPixelZ(region.getKey().getPosZ());
				if(mapPixelX + conquestPixels < minVisibleMapX || mapPixelX > maxVisibleMapX || mapPixelZ + conquestPixels < minVisibleMapZ || mapPixelZ > maxVisibleMapZ) {
					continue;
				}
				if(mouseMapPixelX >= mapPixelX && mouseMapPixelX < (mapPixelX + conquestPixels) && mouseMapPixelZ >= mapPixelZ && mouseMapPixelZ < (mapPixelZ + conquestPixels)) {
					this.hoveredConquestEntry = region;
					this.hoveredConquestLevel = levelFaction;
				}
				float normalized = (conquestRange > 0.0f) ? (levelFaction - lowestConquestlevel) / conquestRange : 1.0f;
				float alphaFactor = minConquestOpacity + normalized * (1.0f - minConquestOpacity);
				int percent = (int) (Math.max(0.0f, Math.min(1.0f, alphaFactor)) * 255.0f);
				int scaledRed = (percent << 24) | 0x00FF0000;
				renderMapSquare(matrixStack, mapPixelX, mapPixelZ, conquestData.getConquestSizeInMapPixels(), scaledRed);
			}
		}
		if(showConquestDEBUG) {
			int scale = 1 << conquestDebugScaleSize;
			for(int x = 0; x < mapScreen.getMapWidth(); x += scale) {
				for(int z = 0; z < mapScreen.getMapHeight(); z += scale) {
					if(((x / scale) + (z / scale)) % 2 == 0) {
						renderMapSquare(matrixStack, x, z, scale, ExtendedMapScreen.CONQUEST_SQUARE_RED);
					}
				}
			}
		}
		RenderSystem.disableBlend();
		matrixStack.popPose();
	}

	private void renderMapSquare(MatrixStack matrixStack, float mapPixelX, float mapPixelZ, int scaleSize, int colorARGB) {
		ExtendedMapScreen.fillFloat(matrixStack, mapPixelX, mapPixelZ, (mapPixelX + scaleSize), (mapPixelZ + scaleSize), colorARGB);
	}

	public void renderConquestOverlay(MatrixStack matrixStack, int mouseX, int mouseY) {
		if(!isPledged()) {
			renderNotPledgedOverlay(matrixStack);
			return;
		}
		if(selectedFaction==null) {
			return;
		}
		matrixStack.pushPose();
		renderSelectedFaction(matrixStack);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
		mapScreen.getMinecraft().getTextureManager().bind(MAP_CONQUEST_OVERLAY);
		ExtendedMapScreen.blit(matrixStack, 0, 0, mapScreen.width, mapScreen.height - 60, 0.0F, 0.0F, 854, 420, 854, 420);
		int factionColor = ExtendedColorUtil.applyAlpha(selectedFaction.getColor(), 255);
		ExtendedMapScreen.fill(matrixStack, 0, mapScreen.height - 60, mapScreen.width, mapScreen.height, factionColor);
		mapScreen.getMinecraft().getTextureManager().bind(MAP_CONQUEST_OVERLAY_BOTTOM);
		ExtendedMapScreen.blit(matrixStack, 0, mapScreen.height - 60, mapScreen.width, 60, 0.0F, 0.0F, 854, 60, 854, 60);
		RenderSystem.disableBlend();
		renderFactionScrollBar(matrixStack);
		renderConquestVisualizer(matrixStack);
		renderConquestTooltip(matrixStack, mouseX, mouseY);
		matrixStack.popPose();
	}

	private void renderNotPledgedOverlay(MatrixStack matrixStack) {
		matrixStack.pushPose();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		ExtendedMapScreen.fill(matrixStack, 0, 0, mapScreen.width, mapScreen.height, 0x80FFFFFF);
		RenderSystem.disableBlend();
		ITextComponent message = new TranslationTextComponent("gui.lotrextended.map.conquest.not_pledged");
		int textWidth = mapScreen.getFont().width(message);
		int textHeight = mapScreen.getFont().lineHeight;
		int paddingX = 16;
		int paddingY = 10;
		int boxWidth = textWidth + (paddingX * 2);
		int boxHeight = textHeight + (paddingY * 2);
		int boxLeft = (mapScreen.width - boxWidth) / 2;
		int boxTop = (mapScreen.height - boxHeight) / 2;
		int boxRight = boxLeft + boxWidth;
		int boxBottom = boxTop + boxHeight;
		ExtendedMapScreen.fill(matrixStack, boxLeft - 1, boxTop - 1, boxRight + 1, boxBottom + 1, 0xFFFFFFFF);
		ExtendedMapScreen.fill(matrixStack, boxLeft, boxTop, boxRight, boxBottom, 0xE01A1A1A);
		int textX = boxLeft + paddingX;
		int textY = boxTop + paddingY + 1;
		mapScreen.getFont().drawShadow(matrixStack, message, textX, textY, 16777215);
		matrixStack.popPose();
	}

	private void renderSelectedFaction(MatrixStack matrixStack) {
		IFormattableTextComponent faction = selectedFaction.getDisplayName();
		int textWidth = mapScreen.getFont().width(faction);
		int boxHeight = 30;
		int bodyTop = 0;
		float centerX = mapScreen.width / 2.0F;
		float halfTextWidth = textWidth / 2.0F;
		float bodyLeft = centerX - halfTextWidth - 12;
		float bodyRight = centerX + halfTextWidth + 12;
		int borderColor = 0xFF000000;
		float borderSize = 2.0F;
		ExtendedMapScreen.fillFloat(matrixStack, bodyLeft, bodyTop, bodyRight, boxHeight+borderSize, borderColor);
		ExtendedMapScreen.fillCircleArc(matrixStack, bodyLeft, 0, boxHeight + borderSize, Math.PI / 2, Math.PI, borderColor);
		ExtendedMapScreen.fillCircleArc(matrixStack, bodyRight, 0, boxHeight + borderSize, 0, Math.PI / 2, borderColor);
		int factionColor = ExtendedColorUtil.applyAlpha(selectedFaction.getColor(), 255);
		ExtendedMapScreen.fillFloat(matrixStack, bodyLeft, bodyTop, bodyRight, boxHeight, factionColor);
		ExtendedMapScreen.fillCircleArc(matrixStack, bodyLeft, 0, boxHeight, Math.PI / 2, Math.PI, factionColor);
		ExtendedMapScreen.fillCircleArc(matrixStack, bodyRight, 0, boxHeight, 0, Math.PI / 2, factionColor);
		float textX = centerX - halfTextWidth;
		float textY = bodyTop + 12;
		mapScreen.getFont().drawShadow(matrixStack, faction, textX, textY, 0xFFFFFFFF);
	}

	private void renderFactionScrollBar(MatrixStack matrixStack) {
		mapScreen.getMinecraft().getTextureManager().bind(ExtendedMapScreen.MAP_ICONS);
		RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
		int scrollBarLeft = (mapScreen.width / 2) - 150;
		int scrollBarTop = mapScreen.height - 50;
		mapScreen.blitFloat(matrixStack, scrollBarLeft, scrollBarTop, 0, 0, 300, 14, ExtendedMapScreen.MAP_TEX_SIZE, ExtendedMapScreen.MAP_TEX_SIZE);
		if(regionFactions.isEmpty()) {
			return;
		}
		float factionRenderWidth = 298.0F / regionFactions.size();
		for(Faction faction : regionFactions) {
			int factionIndex = regionFactions.indexOf(faction);
			float renderFactionLeft = scrollBarLeft + 1 + (factionIndex * factionRenderWidth);
			ExtendedMapScreen.fillFloat(matrixStack, renderFactionLeft, scrollBarTop + 1, renderFactionLeft + factionRenderWidth, scrollBarTop + 13, ExtendedColorUtil.applyAlpha(faction.getColor(), 200));
		}
	}

	private void renderConquestVisualizer(MatrixStack matrixStack) {
		int barWidth = (int) (mapScreen.width * 0.75F);
		int barHeight = 12;
		int barLeft = (mapScreen.width - barWidth) / 2;
		int barTop = mapScreen.height - 100;
		int startAlpha = Math.min(255, Math.max(0, (int) (minConquestOpacity * 255.0f)));
		int startColor = (startAlpha << 24) | 0x00FF0000;
		mapScreen.fillGradientHorizontal(matrixStack, barLeft, barTop, barLeft + barWidth, barTop + barHeight, startColor, 0xFFFF0000);
		ExtendedMapScreen.fillFloat(matrixStack, barLeft - 1, barTop - 1, barLeft + barWidth + 1, barTop, 0xFFFFFFFF);
		ExtendedMapScreen.fillFloat(matrixStack, barLeft - 1, barTop + barHeight, barLeft + barWidth + 1, barTop + barHeight + 1, 0xFFFFFFFF);
		ExtendedMapScreen.fillFloat(matrixStack, barLeft - 1, barTop, barLeft, barTop + barHeight, 0xFFFFFFFF);
		ExtendedMapScreen.fillFloat(matrixStack, barLeft + barWidth, barTop, barLeft + barWidth + 1, barTop + barHeight, 0xFFFFFFFF);

		float minVal = lowestConquestlevel;
		float midVal = (lowestConquestlevel + highestConquestlevel) / 2.0f;
		float maxVal = highestConquestlevel;
		String minStr = String.format("%.1f", minVal);
		String midStr = String.format("%.1f", midVal);
		String maxStr = String.format("%.1f", maxVal);
		int textY = barTop + (barHeight - 8) / 2;
		float minX = barLeft + 3;
		float midX = barLeft + (barWidth / 2.0F) - (mapScreen.getFont().width(midStr) / 2.0F);
		float maxX = barLeft + barWidth - mapScreen.getFont().width(maxStr) - 3;
		mapScreen.getFont().draw(matrixStack, minStr, minX, textY, 0xFFFFFFFF);
		mapScreen.getFont().draw(matrixStack, midStr, midX, textY, 0xFFFFFFFF);
		mapScreen.getFont().draw(matrixStack, maxStr, maxX, textY, 0xFFFFFFFF);
	}

	private void renderConquestTooltip(MatrixStack matrixStack, int mouseX, int mouseY) {
		if (hoveredConquestEntry != null && hoveredConquestLevel > 0) {
			List<ITextComponent> tooltips = new ArrayList<>();
			tooltips.add(new TranslationTextComponent("gui.lotrextended.map.conquest.strength", String.format("%.2f", hoveredConquestLevel)));
			if(hoveredConquestLevel>1) {
				//TODO change rendering to take into account spawning of friendly and non-friendly factions
				//tooltips.add(new TranslationTextComponent("gui.lotrextended.map.conquest.benefit.low").withStyle(TextFormatting.GRAY));
				//tooltips.add(new TranslationTextComponent("gui.lotrextended.map.conquest.benefit.spawning", 100).withStyle(TextFormatting.GRAY));
				if(hoveredConquestLevel>750) {
					tooltips.add(new TranslationTextComponent("gui.lotrextended.map.conquest.benefit.crafting", 750).withStyle(TextFormatting.GRAY));
				}
			}else {
				tooltips.add(new TranslationTextComponent("gui.lotrextended.map.conquest.benefit.none").withStyle(TextFormatting.GRAY));
			}
			mapScreen.renderComponentTooltip(matrixStack, tooltips,  mouseX, mouseY);
		}
	}
}
