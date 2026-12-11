package com.github.maximuslotro.lotrrextended.client.gui.screen.inventory;

import java.util.ArrayList;
import java.util.List;

import com.github.maximuslotro.lotrrextended.client.gui.widget.button.ExtendedImageButton;
import com.github.maximuslotro.lotrrextended.common.inventory.container.ExtendedCoinExchangeContainer;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedCExchangeCoinsPacket;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedPacketHandler;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class ExtendedCoinExchangeScreen extends ExtendedContainerScreen<ExtendedCoinExchangeContainer> {
	private static final ResourceLocation GUI_TEXTURE = new ResourceLocation("lotrextended:textures/gui/container/coin_exchange.png");
	private ExtendedImageButton convertDownButton;
	private ExtendedImageButton convertUpButton;

	public ExtendedCoinExchangeScreen(ExtendedCoinExchangeContainer container, PlayerInventory pPlayerInventory, ITextComponent pTitle) {
		super(container, pPlayerInventory, pTitle);
	}

	@Override
	public void init() {
		super.init();
		this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
		this.titleLabelY = 7;
		convertDownButton = addButton(new ExtendedImageButton(leftPos + 45, topPos + 35, 30, 16, 176, 0, 16, GUI_TEXTURE, btn -> {attemptToExchange(true);}));
		convertUpButton = addButton(new ExtendedImageButton(leftPos + 101, topPos + 35, 30, 16, 206, 0, 16, GUI_TEXTURE, btn -> {attemptToExchange(false);}));
	}

	@Override
	public void tick() {
		super.tick();
		convertUpButton.active = this.menu.convertUpVisualSlot.hasItem();
		convertDownButton.active = this.menu.convertDownVisualSlot.hasItem();
	}

	@Override
	public boolean isHovering(Slot pSlot, double pMouseX, double pMouseY) {
		if(pSlot == this.getMenu().convertDownVisualSlot || pSlot == this.getMenu().convertUpVisualSlot) {
			return false;
		}
		return super.isHovering(pSlot, pMouseX, pMouseY);
	}

	@Override
	public void render(MatrixStack pMatrixStack, int pMouseX, int pMouseY, float pPartialTicks) {
		this.renderBackground(pMatrixStack);
		super.render(pMatrixStack, pMouseX, pMouseY, pPartialTicks);
		this.renderTooltip(pMatrixStack, pMouseX, pMouseY);
	}

	@Override
	protected void renderBg(MatrixStack pMatrixStack, float pPartialTicks, int pMouseX, int pMouseY) {
		RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
		this.minecraft.getTextureManager().bind(GUI_TEXTURE);
		this.blit(pMatrixStack, leftPos, topPos, 0, 0, this.imageWidth, this.imageHeight);
	}

	@Override
	protected void renderTooltip(MatrixStack stack, int x, int y) {
		super.renderTooltip(stack, x, y);
		if (this.convertUpButton.isHovered() ) {
			List<ITextComponent> tooltips = new ArrayList<>();
			tooltips.add(new TranslationTextComponent("gui.lotrextended.trading.coin_exchange.tooltip.up"));
			this.renderComponentTooltip(stack, tooltips, x, y);
		}
		if (this.convertDownButton.isHovered()) {
			List<ITextComponent> tooltips = new ArrayList<>();
			tooltips.add(new TranslationTextComponent("gui.lotrextended.trading.coin_exchange.tooltip.down"));
			this.renderComponentTooltip(stack, tooltips, x, y);
		}
	}

	private void attemptToExchange(boolean convertDown) {
		ExtendedPacketHandler.sendToServer(new ExtendedCExchangeCoinsPacket(convertDown));
	}
}