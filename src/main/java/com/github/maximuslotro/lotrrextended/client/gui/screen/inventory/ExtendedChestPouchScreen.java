package com.github.maximuslotro.lotrrextended.client.gui.screen.inventory;

import com.github.maximuslotro.lotrrextended.common.inventory.container.ExtendedChestPouchContainer;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.MainWindow;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

/**
 * Draws a chest GUI with the pouch between the chest and the player's inventory, pieced together from the vanilla chest
 * texture.
 *
 * <p>With a double chest this can be taller than the window, in which case the GUI scale is lowered while it is open.</p>
 */
public class ExtendedChestPouchScreen extends ExtendedContainerScreen<ExtendedChestPouchContainer> {
	private static final ResourceLocation CONTAINER_BACKGROUND = new ResourceLocation("textures/gui/container/generic_54.png");
	private static final int CHEST_WIDTH = 176;
	private static final int HEADER_HEIGHT = 17;
	private static final int LABEL_HEIGHT = 13;
	/** Texture position of the player's inventory section, which starts with the strip behind its label. */
	private static final int PLAYER_SECTION_V = 126;
	private static final int PLAYER_SECTION_HEIGHT = 96;
	/** Space to leave free in the window, above and below the GUI combined. */
	private static final int WINDOW_MARGIN = 4;

	private final int chestRows;
	private final int pouchRows;
	private boolean loweredGuiScale;

	public ExtendedChestPouchScreen(ExtendedChestPouchContainer menu, PlayerInventory playerInventory, ITextComponent title) {
		super(menu, playerInventory, title);
		this.passEvents = false;
		this.chestRows = menu.getChestRows();
		this.pouchRows = menu.getPouchRows();
		this.imageHeight = HEADER_HEIGHT + this.chestRows * 18 + menu.getPouchSectionHeight() + PLAYER_SECTION_HEIGHT;
		this.inventoryLabelY = this.imageHeight - 93;
	}

	/**
	 * Shrinks the GUI to the largest size that fits, but never enlarges it beyond the player's own GUI scale.
	 *
	 * <p>Also called when the window is resized, after the game has set the GUI scale back to normal.</p>
	 */
	@Override
	public void init(Minecraft minecraft, int width, int height) {
		int neededHeight = this.imageHeight + WINDOW_MARGIN;
		if (height < neededHeight) {
			MainWindow window = minecraft.getWindow();
			window.setGuiScale((double) window.getHeight() / neededHeight);
			this.loweredGuiScale = true;
			width = window.getGuiScaledWidth();
			height = window.getGuiScaledHeight();
		}
		super.init(minecraft, width, height);
	}

	@Override
	public void removed() {
		super.removed();
		if (this.loweredGuiScale) {
			MainWindow window = this.minecraft.getWindow();
			window.setGuiScale(window.calculateScale(this.minecraft.options.guiScale, this.minecraft.isEnforceUnicode()));
			this.loweredGuiScale = false;
		}
	}

	@Override
	public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
		this.renderBackground(matrixStack);
		super.render(matrixStack, mouseX, mouseY, partialTicks);
		this.renderTooltip(matrixStack, mouseX, mouseY);
	}

	@Override
	protected void renderLabels(MatrixStack matrixStack, int mouseX, int mouseY) {
		this.font.draw(matrixStack, this.menu.getPouchDisplayName(), 8, HEADER_HEIGHT + this.chestRows * 18 + 3, 4210752);
		super.renderLabels(matrixStack, mouseX, mouseY);
	}

	@Override
	protected void renderBg(MatrixStack matrixStack, float partialTicks, int mouseX, int mouseY) {
		RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
		this.minecraft.getTextureManager().bind(CONTAINER_BACKGROUND);
		int y = this.topPos;
		this.blit(matrixStack, this.leftPos, y, 0, 0, CHEST_WIDTH, HEADER_HEIGHT + this.chestRows * 18);
		y += HEADER_HEIGHT + this.chestRows * 18;
		this.renderPouchSection(matrixStack, y);
		y += this.menu.getPouchSectionHeight();
		this.blit(matrixStack, this.leftPos, y, 0, PLAYER_SECTION_V, CHEST_WIDTH, PLAYER_SECTION_HEIGHT);
	}

	private void renderPouchSection(MatrixStack matrixStack, int y) {
		this.blit(matrixStack, this.leftPos, y, 0, PLAYER_SECTION_V, CHEST_WIDTH, LABEL_HEIGHT);
		this.blit(matrixStack, this.leftPos, y + LABEL_HEIGHT, 0, HEADER_HEIGHT, CHEST_WIDTH, this.pouchRows * 18);
	}
}
