package com.github.maximuslotro.lotrrextended.client.gui.screen.inventory;

import java.util.ArrayList;
import java.util.List;

import com.github.maximuslotro.lotrrextended.common.inventory.container.ExtendedCoinExchangeContainer;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedCExchangeCoinsPacket;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedPacketHandler;
import com.github.maximuslotro.lotrrextended.common.utils.ExtendedCoinUtils;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.widget.button.ImageButton;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * @author RichardB122
 */
public class ExtendedCoinExchangeScreen extends ExtendedContainerScreen<ExtendedCoinExchangeContainer> {

	public static final ResourceLocation GUI_TEXTURE = new ResourceLocation("lotrextended:gui/container/coin_exchange.png");

	ExtendedCoinExchangeContainer container;

	PlayerEntity player;

	ImageButton convertDownButton;
	ImageButton convertUpButton;

	public ExtendedCoinExchangeScreen(ExtendedCoinExchangeContainer container, PlayerInventory p_i51105_2_, ITextComponent title) {
		super(container, p_i51105_2_, title);

		this.container = container;
		this.player = p_i51105_2_.player;
		this.imageHeight = 188;
		this.imageWidth = 176;
	}

	@Override
	public void init() {
		super.init();
		this.imageHeight = 176;
		this.imageWidth = 166;

		this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
		this.titleLabelY = 7;
		this.inventoryLabelY = this.imageHeight - 95;

		int i = (this.width - this.imageWidth) / 2;
		int j = ((this.height - this.imageHeight) / 2);

		convertDownButton = addButton(new ImageButton(i + 45,  j + 35, 30, 16, 176, 0, 16, GUI_TEXTURE, btn -> {attemptToExchange(true);}));
		convertUpButton = addButton(new ImageButton(i + 101,  j + 35, 30, 16, 206, 0, 16, GUI_TEXTURE, btn -> {attemptToExchange(false);}));
	}

	@Override
	public void render(MatrixStack p_98418_, int p_98419_, int p_98420_, float p_98421_) {
		this.renderBackground(p_98418_);
		super.render(p_98418_, p_98419_, p_98420_, p_98421_);
		this.renderTooltip(p_98418_, p_98419_, p_98420_);
	}

	@Override
	protected void renderBg(MatrixStack matrix, float p_230450_2_, int p_230450_3_, int p_230450_4_) {
		RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
		this.minecraft.getTextureManager().bind(GUI_TEXTURE);
		int i = (this.width - this.imageWidth) / 2;
		int j = ((this.height - this.imageHeight) / 2);
		this.blit(matrix, i, j, 0, 0, this.imageWidth, this.imageHeight);

		if (!this.menu.leftOutputSlot.getItem().isEmpty()) {
			this.blit(matrix, i + 21, j + 41, 176, 51, 26, 26);
		}

		if (!this.menu.rightOutputSlot.getItem().isEmpty()) {
			this.blit(matrix, i + 129, j + 41, 176, 51, 26, 26);
		}
	}

	@Override
	protected void renderLabels(MatrixStack matrix, int p_230451_2_, int p_230451_3_) {
		super.renderLabels(matrix, p_230451_2_, p_230451_3_);
		// render coin amount in inventory
		fill(matrix, 180, 105, 180 + 19 + this.font.width(String.valueOf(ExtendedCoinUtils.totalValueInInventory(player.inventory))), 120, 0x99000000);
		this.minecraft.getTextureManager().bind(GUI_TEXTURE);
		blit(matrix, 179, 104, 176, 77, 18, 18);
		this.font.draw(matrix, String.valueOf(ExtendedCoinUtils.totalValueInInventory(player.inventory)), 196, 109, 0xFFFFFFFF);
	}

	@Override
	protected void renderTooltip(MatrixStack stack, int x, int y) {
		super.renderTooltip(stack, x, y);
		if (this.convertUpButton.isHovered() && !this.menu.rightOutputSlot.hasItem()) {
			List<ITextComponent> tooltips = new ArrayList<>();
			tooltips.add(new TranslationTextComponent("gui.lotrextended.trading.coin_exchange.tooltip.up"));
			this.renderComponentTooltip(stack, tooltips, x, y);
		}
		if (this.convertDownButton.isHovered() && !this.menu.leftOutputSlot.hasItem()) {
			List<ITextComponent> tooltips = new ArrayList<>();
			tooltips.add(new TranslationTextComponent("gui.lotrextended.trading.coin_exchange.tooltip.down"));
			this.renderComponentTooltip(stack, tooltips, x, y);
		}
	}

	private void attemptToExchange(boolean convertDown) {
		ExtendedPacketHandler.sendToServer(new ExtendedCExchangeCoinsPacket(convertDown));
	}
}