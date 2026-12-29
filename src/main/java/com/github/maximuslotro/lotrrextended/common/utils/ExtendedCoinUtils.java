package com.github.maximuslotro.lotrrextended.common.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.github.maximuslotro.lotrextended.api.items.ExtendedICoinItem;
import com.github.maximuslotro.lotrextended.api.registries.ExtendedCoinRegistry;

import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ExtendedCoinUtils {
	/**
	 * Calculates the total currency value of a single {@link ItemStack}.
	 *
	 * @param stack the stack to evaluate
	 * @return the unit coin value multiplied by {@link ItemStack#getCount()}, or {@code 0} if not a valid coin
	 */
	public static int getStackValue(ItemStack stack) {
		return getValueFromItem(stack) * stack.getCount();
	}
	/**
	 * Returns the base currency value of a single unit of the given {@link ItemStack}.
	 *
	 * @param pItemStack the itemStack to query
	 * @return the single-coin value if {@code item} is a registered {@link ExtendedICoinItem}, or {@code 0} otherwise
	 */
	public static int getValueFromItem(ItemStack pItemStack) {
		if(pItemStack.isEmpty()) {
			return 0;
		}
		return getValueFromItem(pItemStack.getItem());
	}
	/**
	 * Returns the base currency value of a single unit of the given {@link Item}.
	 *
	 * @param item the item to query
	 * @return the single-coin value if {@code item} is a registered {@link ExtendedICoinItem}, or {@code 0} otherwise
	 */
	public static int getValueFromItem(Item item) {
		if(!isValidCoinItem(item)) {
			return 0;
		}
		return Math.max(0, ((ExtendedICoinItem) item).getCoinValue());
	}
	/**
	 * Checks whether the given {@link ItemStack} represents a valid, registered coin.
	 *
	 * @param stack the stack to inspect
	 * @return {@code true} if {@code stack} is non-empty and matches a registered coin item;
	 *         {@code false} otherwise
	 */
	public static boolean isValidCoin(ItemStack stack) {
		if(stack.isEmpty()) {
			return false;
		}
		return isValidCoinItem(stack.getItem());
	}
	/**
	 * Checks whether the given {@link Item} reference is present in {@link ExtendedCoinRegistry}
	 *
	 * @param item the item to check
	 * @return {@code true} if {@code item} is registered in {@link ExtendedCoinRegistry}, {@code false} otherwise
	 */
	private static boolean isValidCoinItem(Item item) {
		if(!(item instanceof ExtendedICoinItem)) {
			return false;
		}
		return ExtendedCoinRegistry.getAllRegisteredCoins().contains(item);
	}
	/**
	 * Calculates the total currency value of all valid coins in an {@link IInventory}.
	 *
	 * <p>Safe to invoke on both the logical client and server.
	 *
	 * @param inventory the inventory instance to inspect
	 * @return the total coin value contained in {@code inventory}
	 */
	public static int totalValueInInventory(IInventory inventory) {
		int totalValue = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			totalValue += getStackValue(inventory.getItem(i));
		}
		return totalValue;
	}
	/**
	 * Converts a numeric change amount into registered coins (largest denominations first)
	 * and grants them to the player.
	 *
	 * @param player the player receiving change
	 * @param amount the currency value to return as change
	 */
	public static void addOrDropAmount(PlayerEntity player, int amount) {
		if(amount <= 0) {
			return;
		}
		// {@link convertAmountIntoCoins} already handles stack size checks
		for(ItemStack changeStack : convertAmountIntoCoins(amount)) {
			if(!player.inventory.add(changeStack)) {
				if(player instanceof ServerPlayerEntity) {
					((ServerPlayerEntity) player).refreshContainer(player.inventoryMenu);
				}
				ItemEntity itemEntity = new ItemEntity(player.level, player.getX(), player.getY(), player.getZ(), changeStack);
				itemEntity.setDefaultPickUpDelay();
				player.level.addFreshEntity(itemEntity);
			}
		}
	}
	/**
	 * Removes a specific quantity of a single coin item from the player's inventory across
	 * one or more matching slots, synchronizing the container if on the server.
	 *
	 * @param inventory   the player inventory that is modified
	 * @param coinItem the coin item to remove
	 * @param amount   the exact number of items to remove
	 * @return {@code true} if the full {@code amount} was removed; {@code false} if insufficient coins existed
	 */

	private static boolean removeItemStacks(PlayerInventory inventory, Item coinItem, int amount) {
		int remaining = amount;
		ItemStack targetStack = new ItemStack(coinItem);
		int maxStackSize = Math.max(1, targetStack.getMaxStackSize());
		while(remaining > 0) {
			int toRemoveFromSlot = Math.min(remaining, maxStackSize);
			int slotToRemoveFrom = -1;
			for(int i = 0; i < inventory.getContainerSize(); ++i) {
				ItemStack slotStack = inventory.getItem(i);
				if(!slotStack.isEmpty() && slotStack.getItem() == coinItem) {
					slotToRemoveFrom = i;
					break;
				}
			}
			if(slotToRemoveFrom > -1) {
				ItemStack removedStack = inventory.removeItem(slotToRemoveFrom, toRemoveFromSlot);
				remaining -= removedStack.getCount();
			} else {
				return false;
			}
		}
		return true;
	}

	private static void syncPlayerContainer(PlayerEntity player) {
		if(player instanceof ServerPlayerEntity) {
			((ServerPlayerEntity) player).refreshContainer(player.inventoryMenu);
		}
	}

	public static boolean removeCoins(PlayerEntity player, PlayerInventory inventory, int amount) {
		if(amount <= 0) {
			return true;
		}
		if(totalValueInInventory(inventory) < amount) {
			return false;
		}
		List<Item> ascendingCoins = ExtendedCoinRegistry.getCoinsAscending();
		int[] coinValues = new int[ascendingCoins.size()];
		for(int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if(isValidCoin(stack)) {
				int coinIndex = ascendingCoins.indexOf(stack.getItem());
				if(coinIndex>=0) {
					coinValues[coinIndex] += stack.getCount();
				}
			}
		}
		// Attempt to pay directly from a single denomination first (smallest first)
		for(int i = 0; i < ascendingCoins.size(); i++) {
			Item coinItem = ascendingCoins.get(i);
			int coinValue = getValueFromItem(coinItem);
			int coinCount = coinValues[i];
			if(coinValue <= 0 || coinCount <= 0 || ((long) coinValue * coinCount) < amount) {
				continue;
			}

			int coinsToConsume = (amount + coinValue - 1) / coinValue;
			long changeLong = ((long) coinsToConsume * coinValue) - amount;
			if(!removeItemStacks(inventory, coinItem, coinsToConsume)) {
				syncPlayerContainer(player);
				return false;
			}else if(changeLong > 0 && changeLong <= Integer.MAX_VALUE) {
				addOrDropAmount(player, (int) changeLong);
			}
			syncPlayerContainer(player);
			return true;
		}

		// Otherwise combine denominations up to the target amount
		int amountLeft = amount;
		for(int i = 0; i < ascendingCoins.size() && amountLeft>0; i++) {
			Item coinItem = ascendingCoins.get(i);
			int coinValue = getValueFromItem(coinItem);
			int coinCount = coinValues[i];
			if(coinValue <= 0 || coinCount <= 0) {
				continue;
			}
			long maxValueFromCoin = (long)coinValue * coinCount;
			int coinsToConsume;
			long valueCovered;
			long changeLong = 0;

			if(maxValueFromCoin <= amountLeft) {
				coinsToConsume = coinCount;
				valueCovered = maxValueFromCoin;
			} else {
				coinsToConsume = (amountLeft + coinValue - 1) / coinValue;
				valueCovered = amountLeft;
				changeLong = ((long) coinsToConsume * coinValue) - amountLeft;
			}

			if(!removeItemStacks(inventory, coinItem, coinsToConsume)) {
				syncPlayerContainer(player);
				return false;
			}else if(changeLong > 0 && changeLong <= Integer.MAX_VALUE) {
				addOrDropAmount(player, (int) changeLong);
			}
			amountLeft -= valueCovered;
		}
		syncPlayerContainer(player);
		return amountLeft == 0;
	}
	/**
	 * Breaks a numeric currency value down into a list of {@link ItemStack}s using
	 * registered denominations ordered from highest value to lowest value.
	 *
	 *
	 * <p>Handles stack size checks internally
	 * 
	 * @param amount the total currency value to convert
	 * @return a {@link List} of {@link ItemStack}s representing the converted coins, or an empty list
	 */
	public static List<ItemStack> convertAmountIntoCoins(final int amount) {
		if(amount <= 0) {
			return Collections.emptyList();
		}
		List<ItemStack> itemsToGive = new ArrayList<>();
		int remaining = amount;
		for(Item coinItem : ExtendedCoinRegistry.getCoinsDescending()) {
			int unitValue = getValueFromItem(coinItem);
			if (unitValue <= 0) {
				continue;
			}
			// Perform int devision to ignore the remainder, since it will be calculated later
			int count = remaining / unitValue;
			if(count > 0) {
				// Calculate remainder
				remaining -= count * unitValue;
				// Find ItemStack specific stack size
				ItemStack probeStack = new ItemStack(coinItem);
				int maxStackSize = Math.min(64, probeStack.getMaxStackSize());
				while(count > 0) {
					// Build stacks split by max stack size
					int stackCount = Math.min(count, maxStackSize);
					itemsToGive.add(new ItemStack(coinItem, stackCount));
					count -= stackCount;
				}
			}
		}

		return itemsToGive;
	}
	/**
	 * Finds the next lower-value registered coin item below {@code currentItem}, or {@code null} if none exists.
	 * @param currentItem Current coin value
	 * @return Lower coin value
	 */
	public static Item getNextLowerCoin(Item currentItem) {
		int currentValue = getValueFromItem(currentItem);
		if (currentValue <= 0) {
			return null;
		}
		List<Item> ascending = ExtendedCoinRegistry.getCoinsAscending();
		for (int i = ascending.size() - 1; i >= 0; i--) {
			Item candidate = ascending.get(i);
			if (getValueFromItem(candidate) < currentValue) {
				return candidate;
			}
		}
		return null;
	}
	/**
	 * Finds the next higher-value registered coin item above {@code currentItem}, or {@code null} if none exists.
	 * @param currentItem Current coin value
	 * @return Higher coin value
	 */
	public static Item getNextHigherCoin(Item currentItem) {
		int currentValue = getValueFromItem(currentItem);
		if (currentValue <= 0) {
			return null;
		}
		List<Item> ascending = ExtendedCoinRegistry.getCoinsAscending();
		for (Item candidate : ascending) {
			if (getValueFromItem(candidate) > currentValue) {
				return candidate;
			}
		}
		return null;
	}
}