package com.github.maximuslotro.lotrrextended.common.inventory.container;

import com.github.maximuslotro.lotrrextended.common.init.ExtendedContainerTypes;
import com.github.maximuslotro.lotrrextended.common.utils.ExtendedCoinUtils;

import lotr.common.util.ExtendedTraderHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.IContainerListener;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class ExtendedCoinExchangeContainer extends Container implements IContainerListener {
	public static final ITextComponent CONTAINER_TITLE = new TranslationTextComponent("container.lotrextended.coin_exchange");
	public Slot inputSlot;
	public Slot convertDownVisualSlot;
	public Slot convertUpVisualSlot;
	public Slot convertDownOutputSlot;
	public Slot convertUpOutputSlot;
	public Inventory coinSlots = new Inventory(5);
	public final Entity trader;

	public ExtendedCoinExchangeContainer(int containerId, PlayerInventory inventory, PacketBuffer extraData) {
		super(ExtendedContainerTypes.COIN_TRADING.get(), containerId);
		this.trader = inventory.player.level.getEntity(extraData.readVarInt());

		inputSlot = addSlot(new ExtendedInputCoinSlot(this.coinSlots, 0, 80, 35) {
			@Override
			public void setChanged() {
				super.setChanged();
				reCheckVirtual();
			}
		});
		convertDownOutputSlot = addSlot(new ExtendedOutputCoinSlot(coinSlots, 1, 26, 35) {
			@Override
			public void setChanged() {
				super.setChanged();
				reCheckVirtual();
			}
		});
		convertUpOutputSlot = addSlot(new ExtendedOutputCoinSlot(coinSlots, 2, 134, 35) {
			@Override
			public void setChanged() {
				super.setChanged();
				reCheckVirtual();
			}
		});
		convertDownVisualSlot = addSlot(new ExtendedVisualCoinSlot(coinSlots, 3, 52, 25));
		convertUpVisualSlot = addSlot(new ExtendedVisualCoinSlot(coinSlots, 4, 104, 25));

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++)
				addSlot(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
		}
		for (int i = 0; i < 9; i++) {
			addSlot(new Slot(inventory, i, 8 + i * 18, 142));
		}

		// the slotChanged method is used to help recalculate the preview for the coin exchanges
		addSlotListener(this);
	}
	/**
	 * Calculates and exchanges coins according to which button was pressed
	 * @param convertDown True if converting down
	 * */
	public void handleExchange(boolean convertDown) {
		boolean converted = false;
		ItemStack inputStack = inputSlot.getItem();
		// Check for valid input item during exchange
		if(trader!=null && !trader.level.isClientSide() && ExtendedCoinUtils.isValidCoin(inputStack)) {
			if(convertDown) {
				Item lowerCoin = ExtendedCoinUtils.getNextLowerCoin(inputStack.getItem());
				if(lowerCoin != null) {
					converted = convertCurrencyDown(lowerCoin, false);
				}
			} else {
				Item higherCoin = ExtendedCoinUtils.getNextHigherCoin(inputStack.getItem());
				if (higherCoin != null) {
					converted = convertCurrencyUp(higherCoin, false);
				}
			}
			if(converted) {
				ExtendedTraderHelper.playTraderSound(trader);
			}
		}
	}

	/**
	 * Re-checks if virtual coins can be generated
	 * */
	public void reCheckVirtual() {
		// Check for valid input item during exchange
		ItemStack inputStack = inputSlot.getItem();
		convertUpVisualSlot.set(ItemStack.EMPTY);
		convertDownVisualSlot.set(ItemStack.EMPTY);
		if(inputStack.isEmpty() || !ExtendedCoinUtils.isValidCoin(inputStack)) {
			return;
		}
		int inputCount = inputStack.getCount();
		int inputValue = ExtendedCoinUtils.getValueFromItem(inputStack);
		if(inputValue <= 0 || inputCount <= 0) {
			return;
		}

		Item higherCoin = ExtendedCoinUtils.getNextHigherCoin(inputStack.getItem());
		if(higherCoin != null) {
			int higherValue = ExtendedCoinUtils.getValueFromItem(higherCoin);
			if(higherValue > inputValue && inputCount >= (higherValue / inputValue)) {
				convertCurrencyUp(higherCoin, true);
			}
		}

		Item lowerCoin = ExtendedCoinUtils.getNextLowerCoin(inputStack.getItem());
		if(lowerCoin != null) {
			int lowerValue = ExtendedCoinUtils.getValueFromItem(lowerCoin);
			if(lowerValue > 0 && lowerValue < inputValue) {
				convertCurrencyDown(lowerCoin, true);
			}
		}
	}

	/**
	 * Converts a higher denomination currency into a lower denomination currency
	 * @param toItem The Item to convert to
	 * @param virtual Should calculations only update the virtual slot
	 * @return True if currency was converted
	 * */
	public boolean convertCurrencyDown(Item toItem, boolean virtual){
		ItemStack inputStack = inputSlot.getItem();
		int fromValue = ExtendedCoinUtils.getValueFromItem(inputStack);
		int toValue = ExtendedCoinUtils.getValueFromItem(toItem);
		if(fromValue <= 0 || toValue <= 0 || fromValue <= toValue) {
			return false;
		}
		if (fromValue % toValue != 0) {
			return false;
		}
		int ratio = fromValue / toValue;
		int maxStackSize = Math.max(1, new ItemStack(toItem).getMaxStackSize());
		int maxHigherFromStackCap = maxStackSize / ratio;
		if(maxHigherFromStackCap <= 0) {
			// Even one coin can't be broken down
			return false;
		}

		int inputCount = inputStack.getCount();

		if(!virtual) {
			convertUpVisualSlot.set(ItemStack.EMPTY);
			convertDownVisualSlot.set(ItemStack.EMPTY);
		}

		ItemStack currentOutput = convertDownOutputSlot.getItem();

		if(currentOutput.isEmpty()) {
			int consumedHigher = Math.min(inputCount, maxHigherFromStackCap);
			int newLowerCoins = consumedHigher * ratio;
			if(newLowerCoins <= 0) {
				return false;
			}
			if(virtual) {
				convertDownVisualSlot.set(new ItemStack(toItem, newLowerCoins));
				return false;
			}
			convertDownOutputSlot.set(new ItemStack(toItem, newLowerCoins));
			inputStack.setCount(inputCount - consumedHigher);
			inputSlot.set(inputStack);
			return true;
		}else if(currentOutput.getItem() == toItem) {
			int effectiveMax = Math.min(maxStackSize, currentOutput.getMaxStackSize());
			int spaceRemaining = effectiveMax - currentOutput.getCount();
			if(spaceRemaining <= 0) {
				return false;
			}
			int maxHigherToConvert = Math.min(inputCount, spaceRemaining / ratio);
			int addedLowerCoins = maxHigherToConvert * ratio;
			if(addedLowerCoins <= 0) {
				return false;
			}
			if(virtual) {
				convertDownVisualSlot.set(new ItemStack(toItem, addedLowerCoins));
				return false;
			}
			currentOutput.grow(addedLowerCoins);
			convertDownOutputSlot.set(currentOutput);
			inputStack.setCount(inputCount - maxHigherToConvert);
			inputSlot.set(inputStack);
			return true;
		}
		return false;
	}
	/**
	 * Converts a lower denomination currency into a higher denomination currency
	 * @param toItem The Item to convert to
	 * @param virtual Should calculations only update the virtual slot
	 * @return True if currency was converted
	 * */
	public boolean convertCurrencyUp(Item toItem, boolean virtual){
		ItemStack inputStack = inputSlot.getItem();
		int fromValue = ExtendedCoinUtils.getValueFromItem(inputStack);
		int toValue = ExtendedCoinUtils.getValueFromItem(toItem);
		if(fromValue <= 0 || toValue <= 0 || toValue <= fromValue) {
			return false;
		}
		if (toValue % fromValue != 0) {
			return false;
		}
		int ratio = toValue / fromValue;
		int inputCount = inputStack.getCount();
		if(inputCount < ratio) {
			// There is not enough coins to convert up
			return false;
		}

		int maxHigherCoins = inputCount / ratio;
		int lowerCoinsRemainder = inputCount % ratio;
		int maxStackSize = Math.max(1, new ItemStack(toItem).getMaxStackSize());

		if(!virtual) {
			convertUpVisualSlot.set(ItemStack.EMPTY);
			convertDownVisualSlot.set(ItemStack.EMPTY);
		}

		ItemStack currentOutput = convertUpOutputSlot.getItem();

		if(currentOutput.isEmpty()) {
			int coinsToPlace = Math.min(maxHigherCoins, maxStackSize);
			if(coinsToPlace <= 0) {
				return false;
			}
			if(virtual) {
				convertUpVisualSlot.set(new ItemStack(toItem, coinsToPlace));
				return false;
			}
			int leftoverHigher = maxHigherCoins - coinsToPlace;
			convertUpOutputSlot.set(new ItemStack(toItem, coinsToPlace));
			inputStack.setCount((leftoverHigher * ratio) + lowerCoinsRemainder);
			inputSlot.set(inputStack);
			return true;
		}else if(currentOutput.getItem() == toItem) {
			int effectiveMax = Math.min(maxStackSize, currentOutput.getMaxStackSize());
			int spaceRemaining = effectiveMax - currentOutput.getCount();
			if (spaceRemaining <= 0) {
				return false;
			}
			int coinsToAdd = Math.min(maxHigherCoins, spaceRemaining);
			if (virtual) {
				convertUpVisualSlot.set(new ItemStack(toItem, coinsToAdd));
				return false;
			}
			int leftoverHigher = maxHigherCoins - coinsToAdd;
			currentOutput.grow(coinsToAdd);
			convertUpOutputSlot.set(currentOutput);
			inputStack.setCount((leftoverHigher * ratio) + lowerCoinsRemainder);
			inputSlot.set(inputStack);
			return true;
		}
		return false;
	}

	@Override
	public ItemStack quickMoveStack(PlayerEntity pPlayer, int pIndex) {
		ItemStack itemstack = ItemStack.EMPTY;
		Slot slot = this.slots.get(pIndex);
		if(slot != null && slot.hasItem()) {
			// 3 = leftVisualOutputSlot, 4 = rightVisualOutputSlot
			if(pIndex == 3 || pIndex == 4) {
				return ItemStack.EMPTY;
			}
			ItemStack itemstack1 = slot.getItem();
			itemstack = itemstack1.copy();
			// 1 = leftOutputSlot, 2 = rightOutputSlot
			if(pIndex == 1 || pIndex == 2) {
				if(!this.moveItemStackTo(itemstack1, 5, 41, true)) {
					return ItemStack.EMPTY;
				}
				slot.onQuickCraft(itemstack1, itemstack);
			} else if(pIndex == 0) { // 0 = inputSlot
				if(!this.moveItemStackTo(itemstack1, 5, 41, false)) {
					return ItemStack.EMPTY;
				}
			} else if(pIndex >= 5 && pIndex < 41) {
				if(!ExtendedCoinUtils.isValidCoin(itemstack1)) {
					return ItemStack.EMPTY;
				}
				if(!this.moveItemStackTo(itemstack1, 0, 1, false)) {
					return ItemStack.EMPTY;
				}
			}
			if(itemstack1.isEmpty()) {
				slot.set(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
			if(itemstack1.getCount() == itemstack.getCount()) {
				return ItemStack.EMPTY;
			}
			slot.onTake(pPlayer, itemstack1);
		}
		return itemstack;
	}

	@Override
	public boolean stillValid(PlayerEntity pPlayer) {
		return this.trader != null && this.trader.isAlive() && this.trader.distanceTo(pPlayer) < 8.0F;
	}

	public static void writeContainerInitData(PacketBuffer extraData, int entityId) {
		extraData.writeVarInt(entityId);
	}

	@Override
	public ItemStack clicked(int slot1, int slot2, ClickType click, PlayerEntity pPlayer) {
		if(slot1 == this.convertDownVisualSlot.index || slot1 == this.convertUpVisualSlot.index) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = super.clicked(slot1, slot2, click, pPlayer);
		reCheckVirtual();
		return stack;
	}

	@Override
	public void slotChanged(Container pContainerToSend, int pSlotInd, ItemStack pStack) {
		if(pSlotInd==this.convertDownVisualSlot.index || pSlotInd==this.convertUpVisualSlot.index) {
			return;
		}
		reCheckVirtual();
	}
	@Override
	public void setContainerData(Container p_71111_1_, int p_71112_2_, int p_71112_3_) {
		// This method is not needed
	}

	@Override
	public void refreshContainer(Container p_71110_1_, NonNullList<ItemStack> p_71110_2_) {
		// This method is not needed
	}

	@Override
	public void removed(PlayerEntity pPlayer) {
		super.removed(pPlayer);
		if (!convertDownOutputSlot.getItem().isEmpty()) {
			pPlayer.drop(convertDownOutputSlot.getItem(), false);
			convertDownOutputSlot.set(ItemStack.EMPTY);
		}
		if (!convertUpOutputSlot.getItem().isEmpty()) {
			pPlayer.drop(convertUpOutputSlot.getItem(), false);
			convertUpOutputSlot.set(ItemStack.EMPTY);
		}
		if (!inputSlot.getItem().isEmpty()) {
			pPlayer.drop(inputSlot.getItem(), false);
			inputSlot.set(ItemStack.EMPTY);
		}
	}

	public static class ExtendedVisualCoinSlot extends Slot {
		public ExtendedVisualCoinSlot(IInventory pContainer, int pIndex, int pX, int pY) {
			super(pContainer, pIndex, pX, pY);
		}

		@Override
		public boolean mayPlace(ItemStack pStack) {
			return false;
		}

		@Override
		public boolean mayPickup(PlayerEntity pPlayer) {
			return false;
		}

		@Override
		public ItemStack onTake(PlayerEntity pPlayer, ItemStack pStack) {
			return ItemStack.EMPTY;
		}

		@Override
		public void setChanged() {

		}
	}

	public static class ExtendedOutputCoinSlot extends Slot {
		public ExtendedOutputCoinSlot(IInventory pContainer, int pIndex, int pX, int pY) {
			super(pContainer, pIndex, pX, pY);
		}

		@Override
		public boolean mayPlace(ItemStack pStack) {
			return false;
		}
	}

	public static class ExtendedInputCoinSlot extends Slot {
		public ExtendedInputCoinSlot(IInventory pContainer, int pIndex, int pX, int pY) {
			super(pContainer, pIndex, pX, pY);
		}

		@Override
		public boolean mayPlace(ItemStack pStack) {
			return ExtendedCoinUtils.isValidCoin(pStack);
		}
	}


}
