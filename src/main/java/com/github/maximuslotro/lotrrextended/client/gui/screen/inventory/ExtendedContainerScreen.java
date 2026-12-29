package com.github.maximuslotro.lotrrextended.client.gui.screen.inventory;

import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

public abstract class ExtendedContainerScreen<T extends Container> extends ContainerScreen<T>{
	public static final ResourceLocation EXTENDED_WIDGETS = new ResourceLocation("lotrextended:textures/gui/extended_widgets.png");
	/** 
	 * Starting X position for the background.
	 */
	protected int leftPos;
	/** 
	 * Starting Y position for the background.
	 */
	protected int topPos;

	public ExtendedContainerScreen(T pMenu, PlayerInventory pPlayerInventory, ITextComponent pTitle) {
		super(pMenu, pPlayerInventory, pTitle);
	}

	@Override
	public void init() {
		super.init();
		this.leftPos = (this.width - imageWidth) / 2;
		this.topPos = (this.height - imageHeight) / 2;
	}

	public void drawScaled(MatrixStack pMatrixStack, ITextComponent pText, float pX, float pY, int pColor, float scale){
		pMatrixStack.pushPose();
		pMatrixStack.scale(scale, scale, scale);
		int scaledX = Math.round(pX / scale);
		int scaledY = Math.round(pY / scale);
		draw(pMatrixStack, pText, scaledX, scaledY, pColor);
		pMatrixStack.popPose();
	}

	public void draw(MatrixStack pMatrixStack, String pText, float pX, float pY, int pColor) {
		this.font.draw(pMatrixStack,pText, pX, pY, pColor);
	}

	public void draw(MatrixStack pMatrixStack, ITextComponent pText, float pX, float pY, int pColor) {
		this.font.draw(pMatrixStack,pText, pX, pY, pColor);
	}
}
