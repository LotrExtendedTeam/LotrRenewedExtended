package com.github.maximuslotro.lotrextended.mixins.net.minecraft.client.gui.screen.inventory;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.maximuslotro.lotrrextended.client.gui.screen.inventory.ExtendedChestPouchScreen;
import com.github.maximuslotro.lotrrextended.client.gui.screen.inventory.ExtendedHiredUnitOverviewScreen;
import com.github.maximuslotro.lotrrextended.client.render.ExtendedGUICoinRenderer;
import com.github.maximuslotro.lotrrextended.common.inventory.container.ExtendedChestPouchContainer;
import com.github.maximuslotro.lotrrextended.common.inventory.container.ExtendedHiredUnitOverviewContainer;
import com.mojang.blaze3d.matrix.MatrixStack;

import lotr.client.gui.inv.AlloyForgeScreen;
import lotr.client.gui.inv.PouchScreen;
import lotr.common.inv.PouchContainer;
import net.minecraft.client.gui.IHasContainer;
import net.minecraft.client.gui.screen.EnchantmentScreen;
import net.minecraft.client.gui.screen.HopperScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.ChestScreen;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.inventory.CreativeScreen;
import net.minecraft.client.gui.screen.inventory.DispenserScreen;
import net.minecraft.client.gui.screen.inventory.ShulkerBoxScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.DispenserContainer;
import net.minecraft.inventory.container.EnchantmentContainer;
import net.minecraft.inventory.container.HopperContainer;
import net.minecraft.inventory.container.ShulkerBoxContainer;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.text.ITextComponent;

/**
 * Mixin for {@link ContainerScreen} to render the total coin display on the screen.
 *
 * @param <T> the container type associated with the screen
 */
@Mixin(ContainerScreen.class)
public abstract class MixinContainerScreen<T extends Container> extends Screen implements IHasContainer<T> {

	/**
	 * Dummy constructor required when a mixin class extends another class; stripped at runtime.
	 *
	 * @param pMenu            the container menu instance
	 * @param pPlayerInventory the player's inventory
	 * @param pTitle           the screen title component
	 */
	public MixinContainerScreen(T pMenu, PlayerInventory pPlayerInventory, ITextComponent pTitle) {
		super(pTitle);
	}
	/**
	 * Renders the player and container coin totals at the end of {@code renderLabels}.
	 *
	 * @reason Adding a total coins display to the inventory
	 * @param pMatrixStack the matrix stack used for rendering
	 * @param pX           the mouse X coordinate
	 * @param pY           the mouse Y coordinate
	 * @param info         the mixin callback info
	 * @inject (method = "renderLabels(Lcom/mojang/blaze3d/matrix/MatrixStack;II)V", at = @At("TAIL"))
	 */
	@Inject(method = "renderLabels(Lcom/mojang/blaze3d/matrix/MatrixStack;II)V", at = @At("TAIL"))
	protected void renderLabels(MatrixStack pMatrixStack, int pX, int pY, CallbackInfo info) {
		@SuppressWarnings("unchecked")
		ContainerScreen<T> thisScreen = (ContainerScreen<T>)(Object)this;
		if(thisScreen instanceof PouchScreen) {
			PouchContainer container = ((PouchContainer)thisScreen.getMenu());
			ExtendedGUICoinRenderer.renderLabelInventory(thisScreen, pMatrixStack, container.getPouchInventory(), 14);
			ExtendedGUICoinRenderer.renderLabelPlayer(thisScreen, pMatrixStack, 19+(18*(container.getPouchCapacity() / 9)));
		}else if(thisScreen instanceof AlloyForgeScreen) {
			ExtendedGUICoinRenderer.renderLabelPlayer(thisScreen, pMatrixStack, 139); // Hardcodes a different inventory label value
		}else if(thisScreen instanceof ChestScreen) {
			ChestContainer container = ((ChestContainer)thisScreen.getMenu());
			ExtendedGUICoinRenderer.renderLabelInventory(thisScreen, pMatrixStack, container.getContainer(), 180, 14);
			ExtendedGUICoinRenderer.renderLabelPlayer(thisScreen, pMatrixStack, 19+(18 * (container.getRowCount() + 1)));
		}else if(thisScreen instanceof ExtendedChestPouchScreen) {
			ExtendedChestPouchContainer container = ((ExtendedChestPouchContainer)thisScreen.getMenu());
			int belowChest = 19+(18 * (container.getChestRows() + 1));
			ExtendedGUICoinRenderer.renderLabelInventory(thisScreen, pMatrixStack, container.getContainer(), 180, 14);
			ExtendedGUICoinRenderer.renderLabelInventory(thisScreen, pMatrixStack, container.getPouchInventory(), 180, belowChest);
			ExtendedGUICoinRenderer.renderLabelPlayer(thisScreen, pMatrixStack, belowChest + container.getPouchSectionHeight());
		}else if(thisScreen instanceof CreativeScreen) {
			CreativeScreen creativeScreen = ((CreativeScreen)thisScreen);
			if(creativeScreen.getSelectedTab()==ItemGroup.TAB_INVENTORY.getId()) {
				ExtendedGUICoinRenderer.renderLabelPlayer(thisScreen, pMatrixStack, 34);
			}
		}else if(thisScreen instanceof EnchantmentScreen) {
			EnchantmentContainer container = ((EnchantmentContainer)thisScreen.getMenu());
			//Slot 0 is the enchantment table input slot
			ExtendedGUICoinRenderer.renderLabelStack(thisScreen, pMatrixStack, container.getSlot(0).getItem(), 14);
			ExtendedGUICoinRenderer.renderLabelPlayer(thisScreen, pMatrixStack);
		}else if(thisScreen instanceof HopperScreen) {
			HopperContainer container = ((HopperContainer)thisScreen.getMenu());
			//Slot 0's container is the 5-slot hopper inventory
			ExtendedGUICoinRenderer.renderLabelInventory(thisScreen, pMatrixStack, container.getSlot(0).container, 14);
			ExtendedGUICoinRenderer.renderLabelPlayer(thisScreen, pMatrixStack);
		}else if(thisScreen instanceof DispenserScreen) {
			DispenserContainer container = ((DispenserContainer)thisScreen.getMenu());
			//Slot 0's container is the 9-slot dispenser inventory
			ExtendedGUICoinRenderer.renderLabelInventory(thisScreen, pMatrixStack, container.getSlot(0).container, 180, 14);
			ExtendedGUICoinRenderer.renderLabelPlayer(thisScreen, pMatrixStack);
		}else if(thisScreen instanceof ShulkerBoxScreen) {
			ShulkerBoxContainer container = ((ShulkerBoxContainer)thisScreen.getMenu());
			//Slot 0's container is the 27-slot shulker inventory
			ExtendedGUICoinRenderer.renderLabelInventory(thisScreen, pMatrixStack, container.getSlot(0).container, 180, 14);
			ExtendedGUICoinRenderer.renderLabelPlayer(thisScreen, pMatrixStack);
		}else if(thisScreen instanceof ExtendedHiredUnitOverviewScreen) {
			ExtendedHiredUnitOverviewContainer container = ((ExtendedHiredUnitOverviewContainer)thisScreen.getMenu());
			// TODO cleanup unit inventory management so that just the first 9 slots can be obtained
			//ExtendedGUICoinRenderer.renderLabelInventory(thisScreen, pMatrixStack, container.getSlot(0).container, 180, 14);
			ExtendedGUICoinRenderer.renderLabelPlayer(thisScreen, pMatrixStack);
		}else {
			ExtendedGUICoinRenderer.renderLabelPlayer(thisScreen, pMatrixStack);
		}
	}
}
