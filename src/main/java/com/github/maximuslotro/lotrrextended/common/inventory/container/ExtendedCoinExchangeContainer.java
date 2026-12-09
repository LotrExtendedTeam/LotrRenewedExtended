package com.github.maximuslotro.lotrrextended.common.inventory.container;

import java.util.List;

import com.github.maximuslotro.lotrextended.api.registries.ExtendedCoinRegistry;
import com.github.maximuslotro.lotrrextended.common.init.ExtendedContainerTypes;
import com.github.maximuslotro.lotrrextended.common.inventory.container.ExtendedCoinExchangeSlots.ExtendedInputCoinSlot;
import com.github.maximuslotro.lotrrextended.common.inventory.container.ExtendedCoinExchangeSlots.ExtendedOutputCoinSlot;
import com.github.maximuslotro.lotrrextended.common.inventory.container.ExtendedCoinExchangeSlots.ExtendedVisualCoinSlot;
import com.github.maximuslotro.lotrrextended.common.utils.ExtendedCoinUtils;
import com.github.maximuslotro.lotrrextended.common.utils.ExtendedItemStackUtils;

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

/**
 * @author RichardB122
 * @author maximuslotro
 */
public class ExtendedCoinExchangeContainer extends Container implements IContainerListener {
	public static final ITextComponent CONTAINER_TITLE = new TranslationTextComponent("container.lotrextended.coin_exchange");

	public Slot inputSlot;
	public Slot leftVisualOutputSlot;
	public Slot rightVisualOutputSlot;
	public Slot leftOutputSlot;
	public Slot rightOutputSlot;

	// 0->Input, 1-> Left Visual Output, 2-> Right Visual Output, 3-> Left output, 4-> Right output
	public Inventory coinSlots = new Inventory(5);

	public final Entity trader;

	public ExtendedCoinExchangeContainer(int containerId, PlayerInventory inventory, PacketBuffer extraData) {
		super(ExtendedContainerTypes.COIN_TRADING.get(), containerId);

		this.trader = inventory.player.level.getEntity(extraData.readVarInt());

		inputSlot = addSlot(new ExtendedInputCoinSlot(this.coinSlots, 0, 80, 46) {
			@Override
			public void setChanged() {
				super.setChanged();
				reCheckVirtual();
			}
			@Override
			public ItemStack onTake(PlayerEntity player, ItemStack stack) {
				reCheckVirtual();
				return super.onTake(player, stack);
			}
		});
		leftOutputSlot = addSlot(new ExtendedOutputCoinSlot(coinSlots, 3, 26, 46) {
			@Override
			public void setChanged() {
				super.setChanged();
				reCheckVirtual();
			}
			@Override
			public ItemStack onTake(PlayerEntity player, ItemStack stack) {
				reCheckVirtual();
				return super.onTake(player, stack);
			}
		});
		rightOutputSlot = addSlot(new ExtendedOutputCoinSlot(coinSlots, 4, 134, 46) {
			@Override
			public void setChanged() {
				super.setChanged();
				reCheckVirtual();
			}
			@Override
			public ItemStack onTake(PlayerEntity player, ItemStack stack) {
				reCheckVirtual();
				return super.onTake(player, stack);
			}
		});
		leftVisualOutputSlot = addSlot(new ExtendedVisualCoinSlot(coinSlots, 1, 26, 46));
		rightVisualOutputSlot = addSlot(new ExtendedVisualCoinSlot(coinSlots, 2, 134, 46));

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++)
				addSlot(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 106 + i * 18));
		}
		for (int i = 0; i < 9; i++) {
			addSlot(new Slot(inventory, i, 8 + i * 18, 164));
		}

		// the slotChanged method is used to help recalculate the preview for the coin exchanges
		addSlotListener(this);
	}
	/**
	 * Finds the next lower-value registered coin item below {@code currentItem}, or {@code null} if none exists.
	 * @param currentItem Current coin value
	 * @return Lower coin value
	 */
	private Item getNextLowerCoin(Item currentItem) {
		List<Item> ascending = ExtendedCoinRegistry.getCoinsAscending();
		int idx = ascending.indexOf(currentItem);
		return idx > 0 ? ascending.get(idx - 1) : null;
	}

	/**
	 * Finds the next higher-value registered coin item above {@code currentItem}, or {@code null} if none exists.
	 * @param currentItem Current coin value
	 * @return Higher coin value
	 */
	private Item getNextHigherCoin(Item currentItem) {
		List<Item> ascending = ExtendedCoinRegistry.getCoinsAscending();
		int idx = ascending.indexOf(currentItem);
		return (idx >= 0 && idx < ascending.size() - 1) ? ascending.get(idx + 1) : null;
	}
	/**
	 * Calculates and exchanges coins according to which button was pressed
	 * @param convertDown True if converting down
	 * */
	public void handleExchange(boolean convertDown) {
		boolean converted = false;
		ItemStack inputStack = inputSlot.getItem();
		// Check for valid input item during exchange
		if(!trader.level.isClientSide() && ExtendedCoinUtils.isValidCoin(inputStack)) {
			if(convertDown) {
				Item lowerCoin = getNextLowerCoin(inputStack.getItem());
				if(lowerCoin != null) {
					converted = convertCurrencyDown(lowerCoin, false);
				}
			} else {
				Item higherCoin = getNextHigherCoin(inputStack.getItem());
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
		rightVisualOutputSlot.set(ItemStack.EMPTY);
		leftVisualOutputSlot.set(ItemStack.EMPTY);
		if(inputStack.isEmpty() || !ExtendedCoinUtils.isValidCoin(inputStack)) {
			return;
		}
		int inputCount = inputStack.getCount();
		int inputValue = ExtendedCoinUtils.getValueFromItem(inputStack);
		if(inputValue <= 0 || inputCount <= 0) {
			return;
		}

		Item higherCoin = getNextHigherCoin(inputStack.getItem());
		if(higherCoin != null) {
			int higherValue = ExtendedCoinUtils.getValueFromItem(higherCoin);
			if(higherValue > inputValue && inputCount >= (higherValue / inputValue)) {
				convertCurrencyUp(higherCoin, true);
			}
		}

		Item lowerCoin = getNextLowerCoin(inputStack.getItem());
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

		int ratio = fromValue / toValue;
		int maxStackSize = Math.max(1, new ItemStack(toItem).getMaxStackSize());
		int maxHigherFromStackCap = maxStackSize / ratio;
		if(maxHigherFromStackCap <= 0) {
			// Even one coin can't be broken down
			return false;
		}

		int inputCount = inputStack.getCount();

		if(!virtual) {
			rightVisualOutputSlot.set(ItemStack.EMPTY);
			leftVisualOutputSlot.set(ItemStack.EMPTY);
		}

		if(leftOutputSlot.getItem().isEmpty()) {
			int consumedHigher = Math.min(inputCount, maxHigherFromStackCap);
			int newLowerCoins = consumedHigher * ratio;
			if(virtual) {
				if(newLowerCoins > 0) {
					leftVisualOutputSlot.set(new ItemStack(toItem, newLowerCoins));
				}
				return false;
			}
			if(newLowerCoins <= 0) {
				return false;
			}
			leftOutputSlot.set(new ItemStack(toItem, newLowerCoins));
			inputStack.setCount(inputCount - consumedHigher);
			inputSlot.set(inputStack);
			return true;
		}else if(!virtual) {
			ItemStack existingOutput = leftOutputSlot.getItem();
			if(!existingOutput.isEmpty() && existingOutput.getItem() == toItem) {
				int currentLowerCoinCount = existingOutput.getCount();
				int stackSizeRemaining = maxStackSize - currentLowerCoinCount;
				int maxHigherToRemove = Math.min(inputCount, stackSizeRemaining / ratio);

				if(maxHigherToRemove > 0) {
					leftOutputSlot.set(new ItemStack(toItem, currentLowerCoinCount + (maxHigherToRemove * ratio)));
					inputStack.setCount(inputCount - maxHigherToRemove);
					inputSlot.set(inputStack);
					return true;
				}
			}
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
			rightVisualOutputSlot.set(ItemStack.EMPTY);
			leftVisualOutputSlot.set(ItemStack.EMPTY);
		}

		if(rightOutputSlot.getItem().isEmpty()) {
			int coinsToPlace = Math.min(maxHigherCoins, maxStackSize);
			int leftoverHigher = maxHigherCoins - coinsToPlace;
			if(virtual) {
				rightVisualOutputSlot.set(new ItemStack(toItem, coinsToPlace));
				return false;
			}
			rightOutputSlot.set(new ItemStack(toItem, coinsToPlace));
			inputStack.setCount((leftoverHigher * ratio) + lowerCoinsRemainder);
			inputSlot.set(inputStack);
			return true;
		}else if(!virtual) {
			ItemStack existingOutput = rightOutputSlot.getItem();
			if(!existingOutput.isEmpty() && existingOutput.getItem() == toItem) {
				if(existingOutput.getCount() >= maxStackSize) {
					return false;
				}
				int addedHigherCoinsCount = maxHigherCoins + existingOutput.getCount();
				if(addedHigherCoinsCount > maxStackSize) {
					rightOutputSlot.set(new ItemStack(toItem, maxStackSize));
					inputStack.setCount((addedHigherCoinsCount - maxStackSize) * ratio + lowerCoinsRemainder);
					inputSlot.set(inputStack);
					return true;
				} else {
					rightOutputSlot.set(new ItemStack(toItem, addedHigherCoinsCount));
					inputStack.setCount(lowerCoinsRemainder);
					inputSlot.set(inputStack);
					return true;
				}
			}

		}
		return false;
	}

	@Override
	public ItemStack quickMoveStack(PlayerEntity player, int slotId) {
		Slot slot = this.slots.get(slotId);
		// From slot item
		ItemStack itemstack = slot.getItem();
		// Moving from input slot
		if (slot == inputSlot) {
			if (player.inventory.add(inputSlot.getItem())) {
				inputSlot.set(ItemStack.EMPTY);
				slotsChanged(player.inventory);
			}
			return ItemStack.EMPTY;
		}

		// Moving from lower output slot
		if (slot == leftOutputSlot) {
			if (player.inventory.add(leftOutputSlot.getItem())) {
				leftOutputSlot.set(ItemStack.EMPTY);
				slotsChanged(player.inventory);
			}
			return ItemStack.EMPTY;
		}

		// Moving from higher output slot
		if (slot == rightOutputSlot) {
			if (player.inventory.add(rightOutputSlot.getItem())) {
				rightOutputSlot.set(ItemStack.EMPTY);
				slotsChanged(player.inventory);
			}
			return ItemStack.EMPTY;
		}

		// Disable shifting from visual slots
		if (slot == leftVisualOutputSlot || slot == rightVisualOutputSlot) {
			return ItemStack.EMPTY;
		}


		// verify the shifted item is a coin
		if (!(ExtendedCoinUtils.isValidCoin(itemstack))) {
			return ItemStack.EMPTY;
		}

		// handle moving from any other (probably inventory) slot into input slot if matching items
		if (ExtendedItemStackUtils.isSameItemStackItemAndTag(itemstack, inputSlot.getItem()) && Math.min(64, inputSlot.getItem().getMaxStackSize())<64) {
			int newAmount = inputSlot.getItem().getCount() + itemstack.getCount();
			if (newAmount > 64) {
				itemstack.setCount(newAmount - 64);
				inputSlot.set(new ItemStack(inputSlot.getItem().getItem(), 64));
				slot.set(itemstack);
				return ItemStack.EMPTY;
			} else {
				inputSlot.set(new ItemStack(inputSlot.getItem().getItem(), newAmount));
				slot.set(ItemStack.EMPTY);
				return ItemStack.EMPTY;
			}
		} else if (!inputSlot.getItem().isEmpty() && !ExtendedItemStackUtils.isSameItemStackItemAndTag(inputSlot.getItem(), itemstack)) {
			// We need to return ItemStack.EMPTY if the item cannot be put in this slot or it will infinitely loop
			return ItemStack.EMPTY;
		} else if (inputSlot.getItem().isEmpty()) {
			// Directly place item in input slot since it is empty and we already validated it as a coin
			inputSlot.set(itemstack);
			slot.set(ItemStack.EMPTY);
			return ItemStack.EMPTY;
		}
		return itemstack;
	}

	@Override
	public boolean stillValid(PlayerEntity p_75145_1_) {
		return true;
	}

	public static void writeContainerInitData(PacketBuffer extraData, int entityId) {
		extraData.writeVarInt(entityId);
	}

	@Override
	public ItemStack clicked(int slot1, int slot2, ClickType click, PlayerEntity player) {
		if(slot1==this.leftVisualOutputSlot.index || slot1==this.rightVisualOutputSlot.index) {
			return super.clicked(slot1, slot2, click, player);
		}
		ItemStack stack = super.clicked(slot1, slot2, click, player);
		reCheckVirtual();
		if(player.inventory.getCarried()==this.inputSlot.getItem() || inputSlot.getItem().isEmpty()) {
			rightVisualOutputSlot.set(ItemStack.EMPTY);
			leftVisualOutputSlot.set(ItemStack.EMPTY);
		}
		return stack;
	}

	@Override
	public void slotChanged(Container pContainerToSend, int pSlotInd, ItemStack pStack) {
		if(pSlotInd==this.leftVisualOutputSlot.index || pSlotInd==this.rightVisualOutputSlot.index) {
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
		if (!leftOutputSlot.getItem().isEmpty()) {
			pPlayer.drop(leftOutputSlot.getItem(), false);
		}
		if (!rightOutputSlot.getItem().isEmpty()) {
			pPlayer.drop(rightOutputSlot.getItem(), false);
		}
		if (!inputSlot.getItem().isEmpty()) {
			pPlayer.drop(inputSlot.getItem(), false);
		}
	}

	@Override
	public void slotsChanged(IInventory pInventory) {
		super.slotsChanged(pInventory);
	}
}
