package com.github.maximuslotro.lotrrextended.client.render;

import com.github.maximuslotro.lotrrextended.LotrExtendedMod;
import com.github.maximuslotro.lotrrextended.common.utils.ExtendedCoinUtils;
import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class ExtendedGUICoinRenderer {
	private static final ResourceLocation COIN_TEXTURE = new ResourceLocation(LotrExtendedMod.MODID, "textures/item/silver_coin_one.png");

	public static void renderLabelPlayer(ContainerScreen<?> screen, MatrixStack matrix) {
		renderLabelPlayer(screen, matrix, screen.imageWidth, screen.inventoryLabelY);
	}

	public static void renderLabelPlayer(ContainerScreen<?> screen, MatrixStack matrix, int yOffset) {
		renderLabelPlayer(screen, matrix, screen.imageWidth, yOffset);
	}

	public static void renderLabelPlayer(ContainerScreen<?> screen, MatrixStack matrix, int xOffset, int yOffset) {
		Minecraft mc = screen.getMinecraft();
		if(mc.player!=null) {
			renderLabelInventory(screen, matrix, mc.player.inventory, xOffset, yOffset);
		}
	}

	public static void renderLabelInventory(ContainerScreen<?> screen, MatrixStack matrix, IInventory inventory, int yOffset) {
		renderLabelInventory(screen, matrix, inventory, screen.imageWidth, yOffset);
	}

	public static void renderLabelInventory(ContainerScreen<?> screen, MatrixStack matrix, IInventory inventory, int xOffset, int yOffset) {
		renderLabelsBase(screen, matrix, ExtendedCoinUtils.totalValueInInventory(inventory), xOffset, yOffset);
	}

	public static void renderLabelStack(ContainerScreen<?> screen, MatrixStack matrix, ItemStack pStack, int yOffset) {
		renderLabelsBase(screen, matrix, ExtendedCoinUtils.getStackValue(pStack), screen.imageWidth, yOffset);
	}

	private static void renderLabelsBase(ContainerScreen<?> screen, MatrixStack matrix, int value, int xOffset, int yOffset) {
		if(value>0) {
			String coinStr = String.valueOf(value);
			// render coin amount in inventory
			Minecraft mc = screen.getMinecraft();
			AbstractGui.fill(matrix, xOffset, yOffset, xOffset + 17 + mc.font.width(coinStr), yOffset+15, 0x99000000);
			mc.getTextureManager().bind(COIN_TEXTURE);
			AbstractGui.blit(matrix, xOffset, yOffset, screen.getBlitOffset(), 0, 0, 16, 16, 16, 16);
			mc.font.draw(matrix, coinStr, xOffset+16, yOffset+4, 0xFFFFFFFF);
		}
	}
}

