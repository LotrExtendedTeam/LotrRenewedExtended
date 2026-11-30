package com.github.maximuslotro.lotrrextended.client.gui.screen.map;

import com.github.maximuslotro.lotrrextended.client.gui.screen.ExtendedAbstractBasicScreen;
import com.github.maximuslotro.lotrrextended.client.gui.widget.ExtendedSlider;
import com.github.maximuslotro.lotrrextended.client.gui.widget.button.ExtendedSimpleButton;
import com.github.maximuslotro.lotrrextended.common.config.ExtendedClientConfig;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedCServerControlledTeleportPacket;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedPacketHandler;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;

import lotr.client.LOTRKeyHandler;
import lotr.common.world.map.MapSettingsManager;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class ExtendedMapScreen extends ExtendedAbstractBasicScreen {
	public final static ResourceLocation MAP_ICONS = new ResourceLocation("lotrextended", "textures/gui/map_icons.png");
	public final static int MAP_TEX_SIZE = 512;
	public final static int CONQUEST_SQUARE_RED = 0x80FF0000;
	public final static int CONQUEST_SQUARE_GREEN = 0x8000FF00;
	public final static int CONQUEST_SQUARE_GRAY = 0x80808080;
	public final static int MAP_BACKGROUND = 0xFF024B75;
	private ResourceLocation MAP_TEXTURE;
	private ResourceLocation MAP_TEXTURE_OVERLAY;
	private final ExtendedConquestMapRenderer conquestRenderer;
	// Loaded map settings
	private int mapWidth; 
	private int mapHeight;
	private int mapOriginX;
	private int mapOriginZ;
	private int mapScale;
	// Zoom settings
	private float zoom = 1.0f;
	private float zoomOld = 1.0f;
	private float zoomStart = 1.0f;
	private float zoomTarget = 1.0f;
	private int zoomLevel = 0;
	private final int minZoomLevel = -3;
	private final int maxZoomLevel = 3;
	private final float minZoom = 0.125f;
	private final float maxZoom = 16.0f;
	private double zoomAnchorX;
	private double zoomAnchorY;
	private double zoomAnchorMapX;
	private double zoomAnchorMapZ;
	private static final int ZOOM_DURATION_TICKS = 8;
	private int zoomTick = 0;
	// Map render data
	private double offsetX = 0;
	private double offsetZ = 0;
	private boolean isDraggingMap = false;
	private double lastMouseXDragging;
	private double lastMouseYDragging;
	private double lastMouseXPosition;
	private double lastMouseYPosition;
	// Render toggles
	private boolean showDebug = false;
	private boolean showConquest = false;
	private boolean showMapOverlay = true;
	private boolean showGUI = true;
	private boolean unlockMapBounds = false;
	private int zoomType=1;
	// Buttons
	private ExtendedSlider factionSlider;
	private ExtendedSimpleButton regionButton;
	private ExtendedSimpleButton zoomButton;

	public ExtendedMapScreen(boolean pConquest) {
		super(StringTextComponent.EMPTY);
		showConquest = pConquest;
		conquestRenderer = new ExtendedConquestMapRenderer(this);
	}

	public FontRenderer getFont() {
		return this.font;
	}

	@Override
	protected void init() {
		super.init();
		MapSettingsManager mapSettings = MapSettingsManager.clientInstance();
		this.mapOriginX = mapSettings.getCurrentLoadedMap().getOriginX();
		this.mapOriginZ = mapSettings.getCurrentLoadedMap().getOriginZ();
		this.mapWidth = mapSettings.getCurrentLoadedMap().getWidth();
		this.mapHeight = mapSettings.getCurrentLoadedMap().getHeight();
		this.mapScale = 1 << mapSettings.getCurrentLoadedMap().getScalePower();
		this.MAP_TEXTURE = new ResourceLocation("lotr", "textures/map/loaded_map.png");
		ResourceLocation overlay = new ResourceLocation("lotrextended", "textures/map/middle_earth_overlay.png");
		if(getMinecraft().getResourceManager().hasResource(overlay)) {
			this.MAP_TEXTURE_OVERLAY = overlay;
		}
		if (this.minecraft != null && this.minecraft.player != null) {
			centerMapOnCords(this.minecraft.player.getX(), this.minecraft.player.getZ());
		}
		clampMapBoundaries();
		addButton(new ExtendedSimpleButton(width-100, 0, 100, 20, new StringTextComponent("GUI"), (button)-> showGUI=!showGUI));
		addButton(new ExtendedSimpleButton(width-100, 20, 100, 20, new StringTextComponent("MapOVERLAY"), (button)-> showMapOverlay=!showMapOverlay));
		zoomButton = addButton(new ExtendedSimpleButton(width-100, 40, 100, 20, new StringTextComponent("Zoom Type: 1"), (button)-> setZoomType()));
		if(ExtendedClientConfig.isDevMode()) {
			addButton(new ExtendedSimpleButton(width-100, 60, 100, 20, new StringTextComponent("Debug"), (button)-> showDebug=!showDebug));
			addButton(new ExtendedSimpleButton(width-100, 80, 100, 20, new StringTextComponent("Conquest"), (button)-> showConquest=!showConquest));
			addButton(new ExtendedSimpleButton(width-100, 100, 100, 20, new StringTextComponent("ConquestDEBUG"), (button)-> conquestRenderer.showConquestDEBUG=!conquestRenderer.showConquestDEBUG));
			addButton(new ExtendedSlider(width-100, 120, 100, 20, "Conquest Scale", 1, 5, 1, () -> conquestRenderer.conquestDebugScaleSize, (v)-> conquestRenderer.conquestDebugScaleSize =(int) v));
			addButton(new ExtendedSlider(width-100, 140, 100, 20, "Conquest Res", 0.1f, 1f, 0.01f, () -> conquestRenderer.minConquestOpacity, (v)-> conquestRenderer.minConquestOpacity = (float) v));
			addButton(new ExtendedSimpleButton(width-100, 160, 100, 20, new StringTextComponent("UnlockMap"), (button)-> unlockMapBounds=!unlockMapBounds));
		}

		factionSlider = addButton(new ExtendedSlider((this.width/2)-150, height-50, 300, 14, "", 0F, 1.0F, 0, () -> 0, conquestRenderer::handleFactionSlider)
			.setSliderTexture(MAP_ICONS, 16).setDrawBackground(false).setSliderTextureUV(0, 14).setTextureSize(MAP_TEX_SIZE, MAP_TEX_SIZE).disableMessage());
		regionButton = addButton(new ExtendedSimpleButton((this.width/2)-100, height-30, 200, 20, StringTextComponent.EMPTY, (button)-> conquestRenderer.rotateRegion()));
		factionSlider.visible=showConquest;
		regionButton.visible=showConquest;
		conquestRenderer.init();
	}

	private void setZoomType() {
		zoomType = (zoomType % 3) + 1;
		zoomButton.setMessage(new StringTextComponent("Zoom Type: "+zoomType));
	}

	private void centerMapOnCords(double x, double z) {
		float clampedZoom = MathHelper.clamp(this.zoomTarget, this.minZoom, this.maxZoom);
		this.zoom = clampedZoom;
		this.zoomOld = clampedZoom;
		this.zoomTarget = clampedZoom;
		this.offsetX = (this.width / 2) - (cordToMapPixelX(x) * zoom);
		this.offsetZ = (this.height / 2) - (cordToMapPixelZ(z) * zoom);
		clampMapBoundaries();
	}
	protected double mapPixelToScreenX(double mapPixelX) {
		return (mapPixelX * this.zoom) + this.offsetX;
	}
	protected double mapPixelToScreenZ(double mapPixelZ) {
		return (mapPixelZ * this.zoom) + this.offsetZ;
	}
	protected double screenToMapPixelX(double screenX) {
		return (screenX - this.offsetX) / this.zoom;
	}
	protected double screenToMapPixelZ(double screenZ) {
		return (screenZ - this.offsetZ) / this.zoom;
	}
	protected double screenToCordX(double screenX) {
		return mapPixelToCordX(screenToMapPixelX(screenX));
	}
	protected double screenToCordZ(double screenz) {
		return mapPixelToCordZ(screenToMapPixelZ(screenz));
	}
	protected double cordToMapPixelX(double cord) {
		return (cord / mapScale) + this.mapOriginX;
	}
	protected double cordToMapPixelZ(double cord) {
		return (cord / mapScale) + this.mapOriginZ;
	}
	protected double mapPixelToCordX(double mapPixel) {
		return (mapPixel - this.mapOriginX) * mapScale;
	}
	protected double mapPixelToCordZ(double mapPixel) {
		return (mapPixel - this.mapOriginZ) * mapScale;
	}
	private void clampMapBoundaries() {
		if(unlockMapBounds) {
			return;
		}
		double scaledWidth = getMapWidth() * zoom;
		double scaledHeight = getMapHeight() * zoom;
		double minOffsetX = this.width - scaledWidth;
		double minOffsetZ = this.height - scaledHeight;
		// Only care about right and bottom bounds
		if(offsetX < minOffsetX) {
			offsetX = minOffsetX;
		}
		if(offsetZ < minOffsetZ) {
			offsetZ = minOffsetZ;
		}
	}

	public int getMapHeight() {
		return mapHeight;
	}

	public int getMapWidth() {
		return mapWidth;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if(super.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}else if (button == 0) {
			this.isDraggingMap = true;
			this.lastMouseXDragging = mouseX;
			this.lastMouseYDragging = mouseY;
			return true;
		}else{
			return false;
		}
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if(super.mouseReleased(mouseX, mouseY, button)) {
			return true;
		}else if (button == 0) {
			this.isDraggingMap = false;
			this.lastMouseXDragging = mouseX;
			this.lastMouseYDragging = mouseY;
			return true;
		}else{
			return false;
		}
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		if(super.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
			return true;
		}else if (this.isDraggingMap) {
			this.offsetX += (mouseX - this.lastMouseXDragging);
			this.offsetZ += (mouseY - this.lastMouseYDragging);
			this.lastMouseXDragging = mouseX;
			this.lastMouseYDragging = mouseY;
			clampMapBoundaries();
			return true;
		}else {
			return false;
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
		if(super.mouseScrolled(mouseX, mouseY, delta)) {
			return true;
		}else {
			if (delta != 0) {
				return scrollByLevel(delta > 0 ? 1 : -1, mouseX, mouseY);
			}
			return false;
		}
	}

	public boolean scrollByLevel(int addition) {
		return scrollByLevel(addition, this.width / 2.0, this.height / 2.0);
	}

	public boolean scrollByLevel(int addition, double mouseX, double mouseY) {
		int newZoomLevel = MathHelper.clamp(this.zoomLevel + addition, this.minZoomLevel, this.maxZoomLevel);
		if(newZoomLevel == this.zoomLevel && this.zoomTick == 0) {
			return false;
		}
		float newTargetZoom = MathHelper.clamp((float) Math.pow(2.0, newZoomLevel), this.minZoom, this.maxZoom);
		if(Math.abs(newTargetZoom - this.zoomTarget) < 0.0001f && this.zoomTick > 0) {
			return true;
		}
		this.zoomStart = this.zoom;
		this.zoomLevel = newZoomLevel;
		this.zoomTarget = newTargetZoom;
		this.zoomAnchorX = mouseX;
		this.zoomAnchorY = mouseY;
		this.zoomAnchorMapX = screenToMapPixelX(mouseX);
		this.zoomAnchorMapZ = screenToMapPixelZ(mouseY);
		this.zoomTick = 1;
		return true;
	}

	@Override
	public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers) {
		if(LOTRKeyHandler.KEY_BIND_MAP_TELEPORT.matches(pKeyCode, pScanCode) && this.hasCheatsEnabled()) {
			int mouseWorldX = (int) screenToCordX(lastMouseXPosition);
			int mouseWorldZ = (int) screenToCordZ(lastMouseYPosition);
			ExtendedPacketHandler.sendToServer(new ExtendedCServerControlledTeleportPacket(mouseWorldX, mouseWorldZ));
			this.onClose();
			return true;
		}
		return super.keyPressed(pKeyCode, pScanCode, pModifiers);

	}

	@Override
	public void tick() {
		super.tick();
		if (this.zoomTick > 0) {
			if (this.zoomTick < ZOOM_DURATION_TICKS) {
				this.zoomTick++;
			} else {
				this.zoomTick = 0;
				if(zoomType==2) {
					this.zoom = this.zoomTarget;
					clearZoomAnchor();
				}
			}
		}
		if(conquestRenderer.selectedRegion!=null) {
			regionButton.setMessage(new TranslationTextComponent("gui.lotrextended.map.region_button", conquestRenderer.selectedRegion.getDisplayName()));
		}
		factionSlider.visible=showConquest;
		regionButton.visible=showConquest;
	}

	private void interpolateZoom(float partialTicks) {
		if(this.zoomTick <= 0) {
			return;
		}
		if(zoomType==1) {
			this.zoomOld = this.zoom;
			float zoomProgress = MathHelper.clamp(((this.zoomTick - 1) + partialTicks) / (float) ZOOM_DURATION_TICKS, 0.0f, 1.0f);
			// https://blog.febucci.com/2018/08/easing-functions/#formula-breakdown-for-common-easing-curves
			float interRef = 1.0f - zoomProgress;
			float easedCubic = 1.0f - (interRef * interRef * interRef);
			float nextZoom = MathHelper.lerp(easedCubic, this.zoomStart, this.zoomTarget);
			this.zoom = MathHelper.clamp(nextZoom, this.minZoom, this.maxZoom);
			if(this.zoom != this.zoomOld && this.zoomOld > 0.0f) {
				float ratio = this.zoom / this.zoomOld;
				this.offsetX = this.zoomAnchorX - (this.zoomAnchorX - this.offsetX) * ratio;
				this.offsetZ = this.zoomAnchorY - (this.zoomAnchorY - this.offsetZ) * ratio;
				clampMapBoundaries();
			}
			if(zoomProgress>=1) {
				this.zoom = this.zoomTarget;
				this.zoomTick = 0;
				clearZoomAnchor();
			}
		}else if(zoomType==2) {
			if(this.zoomTick <= 0) {
				return;
			}
			float progress = MathHelper.clamp(((this.zoomTick - 1) + partialTicks) / (float) ZOOM_DURATION_TICKS, 0.0f, 1.0f);
			float interRef = 1.0f - progress;
			float easedCubic = 1.0f - (interRef * interRef * interRef);
			this.zoom = MathHelper.clamp(MathHelper.lerp(easedCubic, this.zoomStart, this.zoomTarget), this.minZoom, this.maxZoom);
			if (progress >= 1.0f) {
				this.zoom = this.zoomTarget;
				this.zoomTick = 0;
			}
			this.offsetX = this.zoomAnchorX - (this.zoomAnchorMapX * this.zoom);
			this.offsetZ = this.zoomAnchorY - (this.zoomAnchorMapZ * this.zoom);
			clampMapBoundaries();
			return;
		}else if(zoomType==3) {
			float progress = MathHelper.clamp(((this.zoomTick - 1) + partialTicks) / (float) ZOOM_DURATION_TICKS, 0.0f, 1.0f);
			// https://blog.febucci.com/2018/08/easing-functions/#formula-breakdown-for-common-easing-curves
			float interRef = 1.0f - progress;
			float easedCubic = 1.0f - (interRef * interRef * interRef);

			float previousFrameZoom = this.zoom;
			float desiredZoom = MathHelper.clamp(MathHelper.lerp(easedCubic, this.zoomStart, this.zoomTarget), this.minZoom, this.maxZoom);
			if(progress >= 1.0f) {
				desiredZoom = this.zoomTarget;
			}
			if(previousFrameZoom > 0.0f && Math.abs(desiredZoom - previousFrameZoom) > 1e-6f) {
				float ratio = desiredZoom / previousFrameZoom;
				this.offsetX = this.zoomAnchorX - (this.zoomAnchorX - this.offsetX) * ratio;
				this.offsetZ = this.zoomAnchorY - (this.zoomAnchorY - this.offsetZ) * ratio;
				this.zoom = desiredZoom;
				clampMapBoundaries();
			} else {
				this.zoom = desiredZoom;
			}
			if(progress >= 1.0f) {
				this.zoomTick = 0;
				clearZoomAnchor();
			}
		}
	}

	private void clearZoomAnchor() {
		this.zoomAnchorX = this.width / 2.0;
		this.zoomAnchorY = this.height / 2.0;
	}

	@Override
	public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
		this.lastMouseXPosition = mouseX;
		this.lastMouseYPosition = mouseY;
		interpolateZoom(partialTicks);
		//renderBackground(matrixStack);
		fill(matrixStack, 0, 0, this.width, this.height, MAP_BACKGROUND);

		matrixStack.pushPose(); // Render movable map components inside pose
		// Render pose in map pixel space
		matrixStack.translate(this.offsetX, this.offsetZ, 0);
		// Handle zoom into map pixel space
		matrixStack.scale(this.zoom, this.zoom, 1.0f);
		this.minecraft.getTextureManager().bind(MAP_TEXTURE);
		RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
		blit(matrixStack, 0, 0, 0, 0, getMapWidth(), getMapHeight(), getMapWidth(), getMapHeight());
		if(showMapOverlay && MAP_TEXTURE_OVERLAY!=null) {
			this.minecraft.getTextureManager().bind(MAP_TEXTURE_OVERLAY);
			blit(matrixStack, 0, 0, 0, 0, getMapWidth(), getMapHeight(), getMapWidth(), getMapHeight());
		}
		// Render Conquest
		if(showConquest) {
			conquestRenderer.renderConquest(matrixStack, mouseX, mouseY);
		}
		renderPlayerPosition(matrixStack);
		matrixStack.popPose();// Pop scaled pose, render static non-zoomable/movable components

		// Render static components
		if(showGUI && !showConquest) {
			renderTeleportMessage(matrixStack);
		}
		if(showConquest) {
			conquestRenderer.renderConquestOverlay(matrixStack, mouseX, mouseY);
		}
		if(showDebug) {
			renderDebugInfo(matrixStack, mouseX, mouseY);
		}
		super.render(matrixStack, mouseX, mouseY, partialTicks);
	}

	private void renderDebugInfo(MatrixStack matrixStack, int mouseX, int mouseY) {
		double mouseMapPixelX = screenToMapPixelX(mouseX);
		double mouseMapPixelZ = screenToMapPixelZ(mouseY);
		double mouseWorldX = mapPixelToCordX(mouseMapPixelX);
		double mouseWorldZ = mapPixelToCordZ(mouseMapPixelZ);

		String[] debugLines = {
				"=== MAP DEBUG INFO ===",
				String.format("Mouse Position: X=%d, Y=%d", mouseX, mouseY),
				String.format("Mouse Image Cords: X=%.1f, Z=%.1f", mouseMapPixelX, mouseMapPixelZ),
				String.format("Mouse World Cords: X=%.1f, Z=%.1f", mouseWorldX, mouseWorldZ),
				String.format("Map Scale Factor: %d blocks/pixel", mapScale),
				String.format("Render Offset: X=%.2f, Z=%.2f", offsetX, offsetZ),
				String.format("Zoom Scale: %.3fx", zoom),
				String.format("Zoom Level: %d", zoomLevel),
				String.format("Is Dragging: %b", isDraggingMap),
				String.format("Map Dimensions: %dx%d", getMapWidth(), getMapHeight()),
				String.format("Map Origin: X=%d, Z=%d", mapOriginX, mapOriginZ),
				String.format("Texture Path: %s", MAP_TEXTURE != null ? MAP_TEXTURE.toString() : "NULL"),
				String.format("Conquest Scale: %d", conquestRenderer.conquestData.getConquestSizeInMapPixels()),
				String.format("Conquest Scale Debug: %.1f", Math.pow(2, conquestRenderer.conquestDebugScaleSize)),
				String.format("Selected Faction Region: %s", conquestRenderer.selectedRegion!=null ? conquestRenderer.selectedRegion.getName().toString() : "NULL"),
				String.format("Selected Faction: %s", conquestRenderer.selectedFaction!=null ? conquestRenderer.selectedFaction.getName().toString() : "NULL"),
				String.format("Loaded Conquest Regions: %d", conquestRenderer.conquestData.getConquestMap().size()),
				String.format("Min conquest res: %.2f", conquestRenderer.minConquestOpacity),
				String.format("Zoom Type: %d", zoomType),

		};
		for(int i = 0; i < debugLines.length; i++) {
			this.font.draw(matrixStack, debugLines[i], 10, 10 + (i * 11), 0xFFFFFF00);
		}
	}

	private void renderPlayerPosition(MatrixStack matrixStack) {
		if(this.minecraft == null || this.minecraft.player == null) {
			return;
		}
		double playerMapX = cordToMapPixelX(this.minecraft.player.getX());
		double playerMapZ = cordToMapPixelZ(this.minecraft.player.getZ());
		float size = 6.0F / this.zoom;
		float halfSize = size / 2.0F;
		float minX = (float) playerMapX - halfSize;
		float minZ = (float) playerMapZ - halfSize;
		float maxX = (float) playerMapX + halfSize;
		float maxZ = (float) playerMapZ + halfSize;
		fillFloat(matrixStack, minX - (1.0F / this.zoom), minZ - (1.0F / this.zoom), maxX + (1.0F / this.zoom), maxZ + (1.0F / this.zoom), 0xFFFFFFFF);
		fillFloat(matrixStack, minX, minZ, maxX, maxZ, 0xFF00FF00);
	}

	private void renderTeleportMessage(MatrixStack matrixStack) {
		if(this.hasCheatsEnabled()) {
			TranslationTextComponent teleport = new TranslationTextComponent("gui.lotrextended.map.teleport", LOTRKeyHandler.KEY_BIND_MAP_TELEPORT.getTranslatedKeyMessage());
			int textX = this.width-30 - this.font.width(teleport);
			int textY = this.height-30;
			this.font.draw(matrixStack, teleport, textX, textY, 16777215);
		}
	}
}
